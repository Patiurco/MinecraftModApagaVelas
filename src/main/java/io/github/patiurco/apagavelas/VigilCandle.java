package io.github.patiurco.apagavelas;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Vela del velorio: un golpe la apaga; si se consume, estalla sin romper bloques. */
public class VigilCandle extends Entity {
    private static final int FUSE = 60;
    private Apagavelas owner;

    public VigilCandle(EntityType<? extends VigilCandle> type, Level level) {
        super(type, level);
    }

    public void setOwner(Apagavelas owner) {
        this.owner = owner;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && source.getEntity() instanceof Player) {
            playSound(SoundEvents.CANDLE_EXTINGUISH, 1.0F, 1.2F);
            discard();
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SMALL_FLAME, getX(), getY() + 0.8, getZ(), 0.0, 0.02, 0.0);
            return;
        }
        if (owner == null || !owner.isAlive()) {
            discard();
            return;
        }
        if (tickCount % 10 == 0) {
            playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.0F, 0.6F + tickCount / 60.0F);
        }
        if (tickCount >= FUSE) {
            for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.8),
                    other -> !(other instanceof Apagavelas))) {
                living.hurt(damageSources().mobAttack(owner), 7.0F);
            }
            ((ServerLevel) level()).sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.4, getZ(), 1, 0, 0, 0, 0);
            playSound(SoundEvents.FIRECHARGE_USE, 1.5F, 1.2F);
            discard();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
