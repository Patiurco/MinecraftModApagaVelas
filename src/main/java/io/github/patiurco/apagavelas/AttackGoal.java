package io.github.patiurco.apagavelas;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Elige y ejecuta los ataques especiales. Todos se anuncian antes de hacer daño. */
public class AttackGoal extends Goal {
    public enum Attack { LEAP, WAX, VIGIL, BLACKOUT }

    private final Apagavelas mob;
    private Attack current;
    private Attack forced;
    private Attack last;
    private int ticks;
    private int nextUse;
    private boolean released;
    private boolean hit;
    private boolean done;

    public AttackGoal(Apagavelas mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    public void force(Attack attack) {
        forced = attack;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive() || mob.getState() == Apagavelas.STUNNED) {
            return false;
        }
        if (forced != null) {
            if (!mob.onGround()) {
                return false;
            }
            current = forced;
            forced = null;
            return true;
        }
        if (mob.tickCount < nextUse || !mob.onGround()) {
            return false;
        }
        // Turnos: solo un Apagavelas cercano ataca a la vez.
        if (!mob.level().getEntitiesOfClass(Apagavelas.class, mob.getBoundingBox().inflate(10.0),
                other -> other != mob && other.getState() != Apagavelas.NORMAL
                        && other.getState() != Apagavelas.STUNNED).isEmpty()) {
            return false;
        }
        double distance = mob.distanceTo(target);
        boolean sight = mob.hasLineOfSight(target);
        List<Attack> options = new ArrayList<>();
        if (sight && !mob.isCandleOut()) {
            if (distance >= 3.0 && distance <= 12.0) {
                options.add(Attack.LEAP);
            }
            if (distance >= 4.0 && distance <= 16.0) {
                options.add(Attack.WAX);
            }
            if (mob.isElder() && distance <= 12.0) {
                options.add(Attack.VIGIL);
            }
        }
        // El apagón no necesita verte: es su respuesta a quien se esconde.
        if (mob.isElder() && !mob.isCandleOut() && distance <= 20.0) {
            options.add(Attack.BLACKOUT);
        }
        if (options.size() > 1) {
            options.remove(last);
        }
        if (options.isEmpty()) {
            return false;
        }
        current = options.get(mob.getRandom().nextInt(options.size()));
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = mob.getTarget();
        return !done && target != null && target.isAlive() && mob.getState() != Apagavelas.STUNNED;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        ticks = 0;
        released = false;
        hit = false;
        done = false;
        last = current;
        mob.getNavigation().stop();
        switch (current) {
            case LEAP -> {
                mob.setState(Apagavelas.WINDUP);
                mob.playSound(SoundEvents.VEX_CHARGE, 1.5F, 0.6F);
            }
            case WAX -> {
                mob.setState(Apagavelas.CAST);
                mob.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 2.0F, 0.6F);
            }
            case VIGIL -> {
                mob.setState(Apagavelas.VIGIL);
                mob.playSound(SoundEvents.BELL_RESONATE, 1.5F, 0.7F);
            }
            case BLACKOUT -> {
                mob.setState(Apagavelas.BLACKOUT);
                mob.playSound(SoundEvents.WARDEN_HEARTBEAT, 3.0F, 0.8F);
            }
        }
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (done || target == null || mob.getState() == Apagavelas.STUNNED) {
            return;
        }
        ticks++;
        if (!released) {
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        switch (current) {
            case LEAP -> leap(target);
            case WAX -> wax(target);
            case VIGIL -> vigil(target);
            case BLACKOUT -> blackout(target);
        }
    }

    /** Salto largo que corrige su rumbo durante la primera mitad del vuelo. */
    private void leap(LivingEntity target) {
        int windup = mob.isEnraged() ? 12 : 16;
        if (ticks < windup) {
            return;
        }
        if (!released) {
            released = true;
            mob.setState(Apagavelas.LUNGE);
            steer(target, 12);
            mob.setDeltaMovement(mob.getDeltaMovement().x, 0.55, mob.getDeltaMovement().z);
            mob.hasImpulse = true;
            return;
        }
        int air = ticks - windup;
        if (air <= 9 && !hit) {
            steer(target, Math.max(2, 11 - air));
        }
        mob.fallDistance = 0.0F;
        if (!hit && mob.getBoundingBox().inflate(0.5).intersects(target.getBoundingBox())) {
            hit = true;
            boolean hurt = target.hurt(mob.damageSources().mobAttack(mob), mob.leapDamage());
            if (hurt && mob.isElder()) {
                target.igniteForSeconds(3.0F);
            }
        }
        if (air > 6 && (mob.onGround() || air > 30)) {
            if (mob.isElder()) {
                burst(ParticleTypes.SOUL_FIRE_FLAME, mob.position(), 40);
                mob.playSound(SoundEvents.FIRECHARGE_USE, 1.5F, 0.7F);
            }
            done = true;
        }
    }

    private void steer(LivingEntity target, int ticksLeft) {
        Vec3 offset = new Vec3(target.getX() - mob.getX(), 0.0, target.getZ() - mob.getZ());
        double speed = Math.min(1.1, offset.length() / ticksLeft * 1.15);
        Vec3 velocity = offset.normalize().scale(speed);
        mob.setDeltaMovement(velocity.x, mob.getDeltaMovement().y, velocity.z);
        mob.setYRot((float) (Math.atan2(velocity.z, velocity.x) * 180.0 / Math.PI) - 90.0F);
        mob.yBodyRot = mob.getYRot();
    }

    /** Aprendiz: un goterón. Cerero: tres en abanico. */
    private void wax(LivingEntity target) {
        if (ticks < 18) {
            return;
        }
        released = true;
        double dx = target.getX() - mob.getX();
        double dz = target.getZ() - mob.getZ();
        double dy = target.getY(0.5) - (mob.getEyeY() - 0.1);
        double flat = Math.sqrt(dx * dx + dz * dz);
        int side = mob.isElder() ? 1 : 0;
        for (int i = -side; i <= side; i++) {
            double angle = i * 0.25;
            WaxBlob blob = new WaxBlob(mob.level(), mob);
            blob.shoot(dx * Math.cos(angle) - dz * Math.sin(angle), dy + flat * 0.08,
                    dx * Math.sin(angle) + dz * Math.cos(angle), 1.1F, 1.0F);
            mob.level().addFreshEntity(blob);
        }
        mob.playSound(SoundEvents.SLIME_SQUISH, 1.5F, 0.7F);
        done = true;
    }

    /** Velas rituales alrededor del objetivo: estallan si no se apagan a golpes. */
    private void vigil(LivingEntity target) {
        if (ticks < 20) {
            return;
        }
        double start = mob.getRandom().nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 4; i++) {
            double angle = start + i * Math.PI / 2.0;
            VigilCandle candle = new VigilCandle(ApagavelasMod.VIGIL_CANDLE.get(), mob.level());
            candle.setPos(target.getX() + Math.cos(angle) * 1.8, target.getY(), target.getZ() + Math.sin(angle) * 1.8);
            candle.setOwner(mob);
            mob.level().addFreshEntity(candle);
        }
        mob.playSound(SoundEvents.FLINTANDSTEEL_USE, 2.0F, 0.6F);
        done = true;
    }

    /** Apaga las luces, ciega, aparece a tu espalda y golpea tras un instante. */
    private void blackout(LivingEntity target) {
        if (ticks == 20) {
            released = true;
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), mob);
            snuffAround(target.blockPosition());
            burst(ParticleTypes.LARGE_SMOKE, mob.position(), 30);
            Vec3 look = Vec3.directionFromRotation(0.0F, target.getYRot());
            mob.randomTeleport(target.getX() - look.x * 2.0, target.getY() + 1.0, target.getZ() - look.z * 2.0, false);
            mob.playSound(SoundEvents.CANDLE_EXTINGUISH, 2.0F, 0.5F);
        } else if (ticks == 24) {
            mob.playSound(SoundEvents.VEX_CHARGE, 1.5F, 0.4F);
        } else if (ticks >= 38) {
            mob.getLookControl().setLookAt(target, 180.0F, 90.0F);
            if (mob.distanceToSqr(target) < 10.0) {
                mob.swing(mob.getUsedItemHand());
                target.hurt(mob.damageSources().mobAttack(mob), 7.0F);
            }
            done = true;
        }
    }

    private void snuffAround(BlockPos center) {
        if (!EventHooks.canEntityGrief(mob.level(), mob)) {
            return;
        }
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -3, -6), center.offset(6, 3, 6))) {
            BlockState state = mob.level().getBlockState(pos);
            boolean soul = state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH);
            if ((soul || state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH))
                    && mob.level().destroyBlock(pos, false, mob)) {
                mob.stealTorch(soul);
            }
        }
    }

    private void burst(net.minecraft.core.particles.SimpleParticleType type, Vec3 at, int count) {
        if (mob.level() instanceof ServerLevel server) {
            server.sendParticles(type, at.x, at.y + 0.5, at.z, count, 0.8, 0.4, 0.8, 0.03);
        }
    }

    @Override
    public void stop() {
        if (mob.getState() != Apagavelas.STUNNED) {
            mob.setState(Apagavelas.NORMAL);
        }
        int cooldown = mob.isElder() ? 60 : 50;
        nextUse = mob.tickCount + (mob.isEnraged() ? cooldown / 2 : cooldown);
    }
}
