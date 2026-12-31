package io.github.patiurco.apagavelas;

import java.util.EnumSet;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/** Salto anunciado: se prepara, salta y, si lo bloqueas con escudo, queda aturdido. */
public class LungeGoal extends Goal {
    private final Apagavelas mob;
    private int timer;
    private int nextUse;
    private boolean hit;

    public LungeGoal(Apagavelas mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive() || mob.tickCount < nextUse || mob.isCandleOut() || !mob.onGround()) {
            return false;
        }
        double distance = mob.distanceTo(target);
        if (distance < 2.5 || distance > 7.0 || !mob.hasLineOfSight(target)) {
            return false;
        }
        // Turnos de ataque: solo un Apagavelas cercano salta a la vez.
        return mob.level().getEntitiesOfClass(Apagavelas.class, mob.getBoundingBox().inflate(10.0),
                other -> other != mob && (other.getState() == Apagavelas.WINDUP
                        || other.getState() == Apagavelas.LUNGE)).isEmpty();
    }

    @Override
    public boolean canContinueToUse() {
        int state = mob.getState();
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive() && timer > 0
                && (state == Apagavelas.WINDUP || state == Apagavelas.LUNGE);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        timer = mob.isEnraged() ? 14 : 20;
        hit = false;
        mob.getNavigation().stop();
        mob.setState(Apagavelas.WINDUP);
        mob.playSound(SoundEvents.VEX_CHARGE, 1.5F, 0.6F);
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) {
            return;
        }
        timer--;
        if (mob.getState() == Apagavelas.WINDUP) {
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (timer <= 0) {
                Vec3 direction = new Vec3(target.getX() - mob.getX(), 0.0, target.getZ() - mob.getZ()).normalize();
                mob.setDeltaMovement(direction.x * 0.9, 0.38, direction.z * 0.9);
                mob.hasImpulse = true;
                mob.setState(Apagavelas.LUNGE);
                timer = 14;
            }
        } else if (mob.getState() == Apagavelas.LUNGE) {
            if (!hit && mob.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
                hit = true;
                target.hurt(mob.damageSources().mobAttack(mob), Apagavelas.LUNGE_DAMAGE);
            }
            if (timer < 8 && mob.onGround()) {
                timer = 0;
            }
        }
    }

    @Override
    public void stop() {
        if (mob.getState() != Apagavelas.STUNNED) {
            mob.setState(Apagavelas.NORMAL);
        }
        nextUse = mob.tickCount + (mob.isEnraged() ? 60 : 100);
    }
}
