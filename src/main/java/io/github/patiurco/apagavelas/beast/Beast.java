package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Base de las criaturas: aviso al descubrirte, ataques anunciados y aturdimiento. */
public abstract class Beast extends Monster {
    public static final int IDLE = 0;
    public static final int STUNNED = -1;
    public static final int ALERTED = -2;
    public static final int ALERT_TICKS = 30;

    private static final EntityDataAccessor<Integer> MOVE =
            SynchedEntityData.defineId(Beast.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> MARK =
            SynchedEntityData.defineId(Beast.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> MARK_RADIUS =
            SynchedEntityData.defineId(Beast.class, EntityDataSerializers.FLOAT);

    /** Un ataque: duración, enfriamiento propio, rango de uso y lo que ocurre en cada tick. */
    public record Move(int length, int cooldown, double min, double max, boolean needsSight, Step step) {
    }

    @FunctionalInterface
    public interface Step {
        void tick(int t, LivingEntity target);
    }

    private MoveGoal moveGoal; // sin inicializador: se asigna en registerGoals
    private int stunTicks;
    private int alertTicks;
    private int calmTicks;
    private boolean alerted;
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
        builder.define(MARK, new Vector3f());
        builder.define(MARK_RADIUS, 0.0F);
    }

    /** 0 quieto, -1 aturdido, -2 te acaba de descubrir, n = ataque n. */
    public int getMove() {
        return entityData.get(MOVE);
    }

    protected void setMove(int move) {
        entityData.set(MOVE, move);
        if (move <= 0) {
            clearMark();
        }
    }

    /** Círculo rúnico que avisa dónde va a caer un ataque. */
    protected void mark(Vec3 at, double radius) {
        entityData.set(MARK, at.toVector3f());
        entityData.set(MARK_RADIUS, (float) radius);
    }

    protected void clearMark() {
        entityData.set(MARK_RADIUS, 0.0F);
    }

    public Vector3f markPosition() {
        return entityData.get(MARK);
    }

    public float markRadius() {
        return entityData.get(MARK_RADIUS);
    }

    /** Ticks desde que empezó el estado actual (para las animaciones). */
    public float moveTime(float age) {
        return Math.max(0, age - moveStart);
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
        return super.isImmobile() || getMove() == STUNNED || getMove() == ALERTED;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) {
            return;
        }
        if (getMove() == STUNNED && --stunTicks <= 0) {
            setMove(IDLE);
        }
        LivingEntity target = getTarget();
        if (target == null) {
            if (++calmTicks > 200) {
                alerted = false;
            }
            if (getMove() == ALERTED) {
                setMove(IDLE);
            }
            return;
        }
        calmTicks = 0;
        if (!alerted && getMove() == IDLE) {
            alerted = true;
            alertTicks = ALERT_TICKS;
            setMove(ALERTED);
            getNavigation().stop();
            playSound(alertSound(), 2.0F, isElder() ? 0.6F : 1.1F);
            particles(Fx.ALERT.get(), position().add(0, getBbHeight() + 0.6, 0), 1, 0.0);
            particles(Fx.RUNE.get(), position().add(0, getBbHeight() / 2, 0), 24, getBbWidth());
        }
        if (getMove() == ALERTED) {
            face(target.position());
            if (--alertTicks <= 0) {
                setMove(IDLE);
            }
        }
    }

    protected SoundEvent alertSound() {
        return SoundEvents.WARDEN_TENDRIL_CLICKS;
    }

    protected void face(Vec3 at) {
        float yaw = (float) (Mth.atan2(at.z - getZ(), at.x - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        setYRot(yaw);
        yBodyRot = yaw;
        yHeadRot = yaw;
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

    /** Usado por las pruebas automáticas: salta el aviso y fuerza un ataque. */
    public void forceMove(int index) {
        alerted = true;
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
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius, 3.0, radius),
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

    private class MoveGoal extends Goal {
        private List<Move> list;
        private long[] ready;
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
            if (target == null || !target.isAlive() || getMove() != IDLE || !canUseMoves()
                    || (!isFlyer() && !onGround())) {
                return false;
            }
            if (list == null) {
                list = moves();
                ready = new long[list.size()];
            }
            if (forced >= 0) {
                index = forced;
                forced = -1;
                return true;
            }
            // Turnos: solo una criatura de la misma especie ataca a la vez.
            if (!alerted || tickCount < nextUse || !level().getEntitiesOfClass(Beast.this.getClass(),
                    getBoundingBox().inflate(10.0), o -> o != Beast.this && o.getMove() > 0).isEmpty()) {
                return false;
            }
            double distance = distanceTo(target);
            boolean sight = hasLineOfSight(target);
            List<Integer> options = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                Move m = list.get(i);
                if (tickCount >= ready[i] && distance >= m.min() && distance <= m.max() && (sight || !m.needsSight())) {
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
            ready[index] = tickCount + list.get(index).cooldown();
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
            if (getMove() > 0) {
                setMove(IDLE);
            }
            // Ventana para contraatacar entre un ataque y otro.
            nextUse = tickCount + (getHealth() < getMaxHealth() / 2 ? 40 : 60);
        }
    }
}
