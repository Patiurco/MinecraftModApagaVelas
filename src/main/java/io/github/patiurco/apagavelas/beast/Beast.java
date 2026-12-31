package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Base de las criaturas: ataques anunciados, aturdimiento y versión mayor. */
public abstract class Beast extends Monster {
    public static final int IDLE = 0;
    public static final int STUNNED = -1;

    private static final EntityDataAccessor<Integer> MOVE =
            SynchedEntityData.defineId(Beast.class, EntityDataSerializers.INT);

    /** Un ataque: duración, rango de uso y lo que ocurre en cada tick. */
    public record Move(int length, double min, double max, boolean needsSight, Step step) {
    }

    @FunctionalInterface
    public interface Step {
        void tick(int t, LivingEntity target);
    }

    private MoveGoal moveGoal; // sin inicializador: se asigna en registerGoals
    private int stunTicks;
    private int moveStart;

    protected Beast(EntityType<? extends Beast> type, Level level) {
        super(type, level);
        this.xpReward = isElder() ? 35 : 12;
    }

    public boolean isElder() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath().endsWith("_mayor");
    }

    /** Los dos primeros son de todas las formas; la mayor agrega dos. */
    protected abstract List<Move> moves();

    protected abstract void addMovementGoals();

    protected abstract void addTargetGoals();

    protected boolean isFlyer() {
        return false;
    }

    protected boolean canUseMoves() {
        return true;
    }

    @Override
    protected void registerGoals() {
        moveGoal = new MoveGoal();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, moveGoal);
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        addMovementGoals();
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        addTargetGoals();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MOVE, IDLE);
    }

    /** 0 quieto, -1 aturdido, n = ataque n. */
    public int getMove() {
        return entityData.get(MOVE);
    }

    protected void setMove(int move) {
        entityData.set(MOVE, move);
    }

    /** Ticks desde que empezó el estado actual (para las animaciones). */
    public float moveTime(float age) {
        return age - moveStart;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (MOVE.equals(key)) {
            moveStart = tickCount;
        }
    }

    public void stun(int ticks) {
        stunTicks = ticks;
        setMove(STUNNED);
        getNavigation().stop();
        setNoGravity(false);
        setDeltaMovement(Vec3.ZERO);
        playSound(SoundEvents.SHIELD_BREAK, 1.0F, 0.7F);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || getMove() == STUNNED;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && getMove() == STUNNED && --stunTicks <= 0) {
            setMove(IDLE);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, getMove() == STUNNED ? amount * 1.5F : amount);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    public float getVoicePitch() {
        return isElder() ? 0.5F : 0.85F;
    }

    /** Usado por las pruebas automáticas. */
    public void forceMove(int index) {
        moveGoal.forced = index;
    }

    // ---- Utilidades para los ataques ----

    protected float power(float base) {
        return isElder() ? base * 1.35F : base;
    }

    protected boolean strike(LivingEntity victim, float damage) {
        return victim.hurt(damageSources().mobAttack(this), power(damage));
    }

    protected List<LivingEntity> victims(Vec3 center, double radius) {
        return level().getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(center, center).inflate(radius, 3.0, radius),
                e -> e.isAlive() && !(e instanceof Monster) && e.position().distanceTo(center) <= radius);
    }

    protected void particles(ParticleOptions type, Vec3 at, int count, double spread) {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(type, at.x, at.y + 0.2, at.z, count, spread, 0.15, spread, 0.02);
        }
    }

    protected void ring(ParticleOptions type, Vec3 center, double radius) {
        int points = Math.max(8, (int) (radius * 7));
        for (int i = 0; i < points; i++) {
            double angle = i * Math.PI * 2.0 / points;
            particles(type, center.add(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius), 1, 0.0);
        }
    }

    protected boolean hasGroundBelow(LivingEntity e) {
        return e.getDeltaMovement().y <= 0.1 && !level().noCollision(e, e.getBoundingBox().move(0.0, -0.25, 0.0));
    }

    protected BlockPos feet() {
        return blockPosition();
    }

    private class MoveGoal extends Goal {
        private List<Move> list;
        private int forced = -1;
        private int index;
        private int last = -1;
        private int t;
        private int nextUse;

        MoveGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getTarget();
            if (target == null || !target.isAlive() || getMove() == STUNNED || !canUseMoves()
                    || (!isFlyer() && !onGround())) {
                return false;
            }
            if (list == null) {
                list = moves();
            }
            if (forced >= 0) {
                index = forced;
                forced = -1;
                return true;
            }
            // Turnos: solo una criatura de la misma especie ataca a la vez.
            if (tickCount < nextUse || !level().getEntitiesOfClass(Beast.this.getClass(),
                    getBoundingBox().inflate(10.0), o -> o != Beast.this && o.getMove() > 0).isEmpty()) {
                return false;
            }
            double distance = distanceTo(target);
            boolean sight = hasLineOfSight(target);
            List<Integer> options = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                Move m = list.get(i);
                if (distance >= m.min() && distance <= m.max() && (sight || !m.needsSight())) {
                    options.add(i);
                }
            }
            if (options.size() > 1) {
                options.remove(Integer.valueOf(last));
            }
            if (options.isEmpty()) {
                return false;
            }
            index = options.get(random.nextInt(options.size()));
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = getTarget();
            return target != null && target.isAlive() && getMove() == index + 1 && t < list.get(index).length();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            t = 0;
            last = index;
            getNavigation().stop();
            setMove(index + 1);
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target != null && getMove() == index + 1 && t < list.get(index).length()) {
                list.get(index).step().tick(t++, target);
            }
        }

        @Override
        public void stop() {
            if (getMove() != STUNNED) {
                setMove(IDLE);
            }
            nextUse = tickCount + (getHealth() < getMaxHealth() / 2 ? 30 : 55);
        }
    }
}
