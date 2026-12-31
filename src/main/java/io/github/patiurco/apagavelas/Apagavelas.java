package io.github.patiurco.apagavelas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class Apagavelas extends Monster {
    public static final int NORMAL = 0;
    public static final int WINDUP = 1;
    public static final int LUNGE = 2;
    public static final int STUNNED = 3;

    public static final int CAST = 4;
    public static final int VIGIL = 5;
    public static final int BLACKOUT = 6;

    private AttackGoal attacks; // sin inicializador: se asigna en registerGoals

    private static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(Apagavelas.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLIMBING =
            SynchedEntityData.defineId(Apagavelas.class, EntityDataSerializers.BOOLEAN);

    private int stunTicks;
    private int torches;
    private int soulTorches;

    public Apagavelas(EntityType<? extends Apagavelas> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 28.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    /** 2% de armadura ignorada por punto de dureza, con tope de 15%. */
    public static float piercingFor(double toughness) {
        return (float) Math.min(0.15, Math.max(0.0, toughness) * 0.02);
    }

    /** Verdadero solo para El Cerero. */
    public boolean isElder() {
        return false;
    }

    public float leapDamage() {
        return 6.0F;
    }

    protected int stunDuration() {
        return 60;
    }

    /** Usado por las pruebas automáticas para obligar un ataque concreto. */
    public void forceAttack(AttackGoal.Attack attack) {
        attacks.force(attack);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        attacks = new AttackGoal(this);
        goalSelector.addGoal(2, attacks);
        goalSelector.addGoal(3, new SnuffTorchGoal(this));
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, NORMAL);
        builder.define(CLIMBING, false);
    }

    public int getState() {
        return entityData.get(STATE);
    }

    public void setState(int state) {
        entityData.set(STATE, state);
    }

    public boolean isEnraged() {
        return getHealth() < getMaxHealth() * 0.5F;
    }

    /** Aturdido o mojado: la vela se apaga, no puede saltar y es más vulnerable. */
    public boolean isCandleOut() {
        return getState() == STUNNED || isInWaterRainOrBubble();
    }

    @Override
    public boolean onClimbable() {
        return entityData.get(CLIMBING);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || getState() == STUNNED;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            entityData.set(CLIMBING, horizontalCollision && getTarget() != null && getState() != STUNNED);
        } else if (!isCandleOut() && random.nextInt(4) == 0) {
            level().addParticle(isEnraged() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE,
                    getX(), getY() + 2.0, getZ(), 0.0, 0.01, 0.0);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && getState() == STUNNED && --stunTicks <= 0) {
            setState(NORMAL);
            playSound(SoundEvents.FLINTANDSTEEL_USE, 1.0F, 1.2F);
        }
    }

    @Override
    protected void blockedByShield(LivingEntity defender) {
        super.blockedByShield(defender);
        if (getState() == LUNGE) {
            stunTicks = stunDuration();
            setState(STUNNED);
            getNavigation().stop();
            setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
            playSound(SoundEvents.CANDLE_EXTINGUISH, 1.5F, 0.8F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (getState() == STUNNED) {
            amount *= 1.5F;
        } else if (isCandleOut()) {
            amount *= 1.25F;
        }
        return super.hurt(source, amount);
    }

    public void stealTorch(boolean soul) {
        if (soul) {
            soulTorches++;
        } else {
            torches++;
        }
        setPersistenceRequired();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        while (torches > 0) {
            int amount = Math.min(64, torches);
            spawnAtLocation(new ItemStack(Items.TORCH, amount));
            torches -= amount;
        }
        while (soulTorches > 0) {
            int amount = Math.min(64, soulTorches);
            spawnAtLocation(new ItemStack(Items.SOUL_TORCH, amount));
            soulTorches -= amount;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Torches", torches);
        tag.putInt("SoulTorches", soulTorches);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        torches = tag.getInt("Torches");
        soulTorches = tag.getInt("SoulTorches");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F + random.nextFloat() * 0.1F;
    }
}
