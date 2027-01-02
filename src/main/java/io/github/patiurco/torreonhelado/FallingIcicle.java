package io.github.patiurco.torreonhelado;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.level.Level;

/** Carámbano que crece (aviso) y después se precipita. */
public class FallingIcicle extends Entity {
    private static final EntityDataAccessor<Integer> DELAY =
            SynchedEntityData.defineId(FallingIcicle.class, EntityDataSerializers.INT);

    private float damage = 6.0F;
    private UUID owner;
    private final Set<Integer> hit = new HashSet<>();

    public FallingIcicle(EntityType<? extends FallingIcicle> type, Level level) {
        super(type, level);
    }

    public static FallingIcicle spawn(Level level, double x, double y, double z, int delay, float damage, UUID owner) {
        FallingIcicle icicle = new FallingIcicle(TorreonMod.FALLING_ICICLE.get(), level);
        icicle.setPos(x, y, z);
        icicle.entityData.set(DELAY, delay);
        icicle.damage = damage;
        icicle.owner = owner;
        level.addFreshEntity(icicle);
        return icicle;
    }

    /** De 0 a 1: tamaño mientras crece. */
    public float growth(float partialTick) {
        int delay = entityData.get(DELAY);
        return delay <= 0 ? 1.0F : Math.min(1.0F, 0.2F + 0.8F * (tickCount + partialTick) / delay);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DELAY, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount < entityData.get(DELAY)) {
            return;
        }
        setDeltaMovement(getDeltaMovement().add(0, -0.06, 0).scale(0.98));
        move(MoverType.SELF, getDeltaMovement());
        if (level() instanceof ServerLevel server) {
            for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.15))) {
                boolean friendly = owner != null && (victim.getUUID().equals(owner)
                        || level().getPlayerByUUID(owner) == null && (victim instanceof AbstractIllager
                        || victim instanceof IceGolem));
                if (!friendly && hit.add(victim.getId()) && victim.hurt(damageSources().fallingStalactite(this), damage)) {
                    FreezingEffect.freeze(victim, 60, this);
                }
            }
            if (onGround() || tickCount > 200) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,
                        TorreonMod.ICICLE.get().defaultBlockState()), getX(), getY() + 0.2, getZ(), 18, 0.2, 0.2, 0.2, 0.1);
                playSound(SoundEvents.GLASS_BREAK, 0.8F, 1.4F);
                discard();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        // No tiene sentido conservar un carámbano a medio caer.
        discard();
    }
}
