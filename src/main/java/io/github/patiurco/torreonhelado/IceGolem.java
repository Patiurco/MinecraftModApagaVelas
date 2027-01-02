package io.github.patiurco.torreonhelado;

import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Gólem de nieve corrompido. Al morir su amo queda libre y defiende tu casa. */
public class IceGolem extends AbstractGolem implements RangedAttackMob {
    private static final EntityDataAccessor<Boolean> EVIL =
            SynchedEntityData.defineId(IceGolem.class, EntityDataSerializers.BOOLEAN);

    private UUID master;

    public IceGolem(EntityType<? extends IceGolem> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RangedAttackGoal(this, 1.1, 35, 14.0F));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, AbstractIllager.class, IceGolem.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                p -> isEvil()));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                m -> !isEvil() && m instanceof Enemy && !(m instanceof Creeper)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EVIL, false);
    }

    public boolean isEvil() {
        return entityData.get(EVIL);
    }

    public UUID master() {
        return master;
    }

    public void serve(Iceologer owner) {
        master = owner.getUUID();
        entityData.set(EVIL, true);
        emerge();
    }

    public void free() {
        master = null;
        entityData.set(EVIL, false);
        setTarget(null);
        setLastHurtByMob(null);
        setPersistenceRequired();
        if (level() instanceof net.minecraft.server.level.ServerLevel server) {
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1, getZ(), 12, 0.4, 0.6, 0.4, 0);
        }
    }

    private void emerge() {
        if (level() instanceof net.minecraft.server.level.ServerLevel server) {
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 0.3, getZ(), 50, 0.4, 0.4, 0.4, 0.06);
        }
        playSound(SoundEvents.SNOW_BREAK, 1.5F, 0.6F);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        IceBall ball = new IceBall(level(), this, false);
        double dx = target.getX() - getX();
        double dy = target.getEyeY() - 1.1 - ball.getY();
        double dz = target.getZ() - getZ();
        ball.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.4F, 5.0F);
        playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.8F);
        level().addFreshEntity(ball);
    }

    /** Su base de hielo resbala: un golpe lo lanza lejos. */
    @Override
    public void knockback(double strength, double x, double z) {
        super.knockback(strength * 3.0, x, z);
    }

    @Override
    public boolean canBeLeashed() {
        return !isEvil() && super.canBeLeashed();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity other) {
        return super.isAlliedTo(other) || isEvil() && (other instanceof AbstractIllager || other instanceof IceGolem g && g.isEvil());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (master != null) {
            tag.putUUID("Master", master);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        master = tag.hasUUID("Master") ? tag.getUUID("Master") : null;
        entityData.set(EVIL, master != null);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SNOW_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SNOW_GOLEM_DEATH;
    }
}
