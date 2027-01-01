package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.List;

import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Gusano del augurio: ciego, caza por vibración y te puede tragar entero. */
public class Worm extends Beast {
    private static final int SWALLOW = 2;
    private static final int STRUGGLE_NEEDED = 12;

    private int silence;
    private int arrived;
    private Vec3 aim = Vec3.ZERO;
    private LivingEntity swallowed;
    private float struggled;

    public Worm(EntityType<? extends Worm> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes(boolean elder) {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, elder ? 80 : 30)
                .add(Attributes.ARMOR, elder ? 8 : 4)
                .add(Attributes.ATTACK_DAMAGE, elder ? 6 : 4)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.KNOCKBACK_RESISTANCE, elder ? 0.8 : 0.3)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected void addMovementGoals() {
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
    }

    @Override
    protected void addTargetGoals() {
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                p -> !p.isCrouching()));
    }

    @Override
    protected List<Move> moves() {
        List<Move> list = new ArrayList<>();
        list.add(new Move(90, 160, 3, 18, false, this::emerge));
        list.add(new Move(150, 600, 0, 4.5, true, this::swallow));
        if (isElder()) {
            list.add(new Move(70, 300, 0, 9, false, this::sinkhole));
            list.add(new Move(36, 220, 0, 8, true, this::sandstorm));
        }
        return list;
    }

    public boolean isBurrowed() {
        return getMove() == 1;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Bajo tierra no se le puede golpear.
        if (isBurrowed()) {
            return false;
        }
        boolean result = super.hurt(source, amount);
        if (result && source.getEntity() != null && source.getEntity() == swallowed) {
            struggle(swallowed, amount);
        }
        return result;
    }

    private BlockParticleOption dirt() {
        return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
    }

    private void emerge(int t, LivingEntity target) {
        if (t == 0) {
            arrived = -1;
            playSound(SoundEvents.SAND_BREAK, 2.0F, 0.5F);
        }
        particles(dirt(), position(), 8, 0.5);
        particles(Fx.SAND.get(), position(), 3, 0.7);
        if (arrived < 0) {
            if (t % 5 == 0) {
                getNavigation().moveTo(target, 1.9);
            }
            if (t > 8 && (distanceTo(target) < 2.2 || t >= 60)) {
                arrived = t;
                getNavigation().stop();
                mark(position(), 2.6);
                playSound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 1.2F);
            }
            return;
        }
        if (t == arrived + 18) {
            setMove(IDLE);
            for (LivingEntity victim : victims(position(), 2.6)) {
                if (strike(victim, 6)) {
                    victim.setDeltaMovement(victim.getDeltaMovement().add(0, 0.85, 0));
                    victim.hurtMarked = true;
                }
            }
            particles(dirt(), position(), 90, 1.4);
            particles(Fx.SAND.get(), position().add(0, 1, 0), 60, 1.2);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.4F);
        }
    }

    /** Abre las fauces, embiste y engulle. Golpéalo desde dentro o forcejea con la tecla de esquiva. */
    private void swallow(int t, LivingEntity target) {
        if (t == 0) {
            aim = target.position();
            playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.8F);
        }
        if (swallowed == null) {
            if (t < 24) {
                face(target.position());
                aim = target.position();
                mark(aim, 1.8);
                particles(Fx.SAND.get(), position().add(0, 1.5, 0), 4, 0.8);
            } else if (t == 24) {
                Vec3 to = aim.subtract(position());
                setDeltaMovement(to.x * 0.22, 0.35, to.z * 0.22);
                hasImpulse = true;
            } else if (t <= 34) {
                if (getBoundingBox().inflate(1.1).intersects(target.getBoundingBox())) {
                    engulf(target);
                }
            } else {
                // Falló: queda expuesto.
                stun(40);
            }
            return;
        }
        if (!swallowed.isAlive() || swallowed.getVehicle() != this) {
            release(false);
            setMove(IDLE);
            return;
        }
        if (t % 25 == 0) {
            strike(swallowed, 2);
            playSound(SoundEvents.PLAYER_BURP, 1.0F, 0.4F);
        }
        if (t >= 148) {
            strike(swallowed, 3);
            release(true);
            setMove(IDLE);
        }
    }

    private void engulf(LivingEntity target) {
        clearMark();
        if (!Fx.claimControl(target) || !strike(target, 3)) {
            return;
        }
        struggled = 0;
        if (target.startRiding(this, true)) {
            swallowed = target;
            playSound(SoundEvents.PHANTOM_BITE, 2.0F, 0.4F);
        }
    }

    public boolean holds(Entity entity) {
        return swallowed == entity && isAlive() && entity.isAlive();
    }

    public void struggle(LivingEntity victim, float amount) {
        if (victim != swallowed) {
            return;
        }
        struggled += amount;
        particles(Fx.SAND.get(), position().add(0, 1.2, 0), 12, 0.6);
        if (struggled >= STRUGGLE_NEEDED) {
            release(true);
            stun(80);
        }
    }

    private void release(boolean launch) {
        LivingEntity victim = swallowed;
        swallowed = null;
        if (victim == null) {
            return;
        }
        victim.stopRiding();
        if (launch && victim.isAlive()) {
            Vec3 out = Vec3.directionFromRotation(0, getYRot()).scale(0.8);
            victim.teleportTo(getX(), getY() + getBbHeight() + 0.3, getZ());
            victim.setDeltaMovement(out.x, 0.8, out.z);
            victim.hurtMarked = true;
            victim.resetFallDistance();
            Fx.afflict(victim, Fx.SLIME, 60, this);
            particles(Fx.GLOB.get(), position().add(0, 1.5, 0), 40, 0.8);
            playSound(SoundEvents.PLAYER_BURP, 2.0F, 0.6F);
        }
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        move.accept(passenger, getX(), getY() + 0.25, getZ());
    }

    @Override
    public boolean canRiderInteract() {
        return true;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide) {
            release(false);
        }
        super.remove(reason);
    }

    @Override
    public void die(DamageSource source) {
        release(false);
        super.die(source);
    }

    private void sinkhole(int t, LivingEntity target) {
        if (t == 0) {
            mark(position(), 9);
            playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.6F);
        }
        ring(dirt(), position(), 9.0 - (t % 15) * 0.5);
        if (t > 14) {
            for (LivingEntity victim : victims(position(), 9)) {
                Vec3 pull = position().subtract(victim.position()).multiply(1, 0, 1).normalize().scale(0.07);
                victim.setDeltaMovement(victim.getDeltaMovement().add(pull));
                victim.hurtMarked = true;
                if (t % 20 == 0) {
                    strike(victim, 2);
                }
            }
        }
        if (t == 68) {
            victims(position(), 3.2).forEach(v -> strike(v, 6));
            playSound(SoundEvents.PHANTOM_BITE, 2.0F, 0.5F);
        }
    }

    private void sandstorm(int t, LivingEntity target) {
        if (t == 0) {
            aim = target.position();
            playSound(SoundEvents.SAND_PLACE, 2.0F, 0.6F);
        }
        face(aim);
        Vec3 dir = aim.subtract(position()).multiply(1, 0, 1).normalize();
        if (t >= 14) {
            for (int i = 1; i <= 8; i++) {
                particles(Fx.SAND.get(), position().add(dir.scale(i)).add(0, 1.0, 0), 4, i * 0.14);
            }
        }
        if (t == 20) {
            for (LivingEntity victim : victims(position(), 8.5)) {
                Vec3 to = victim.position().subtract(position()).multiply(1, 0, 1).normalize();
                if (to.dot(dir) > 0.8 && strike(victim, 3)) {
                    Fx.afflict(victim, Fx.SILT, 60, this);
                }
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            return;
        }
        if (swallowed != null && getMove() != SWALLOW) {
            release(true);
        }
        if (getTarget() instanceof Player player) {
            silence = player.isCrouching() && distanceTo(player) > 3 ? silence + 1 : 0;
            if (silence > 40) {
                setTarget(null);
                silence = 0;
            }
        }
    }
}
