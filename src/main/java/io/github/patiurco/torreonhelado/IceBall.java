package io.github.patiurco.torreonhelado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Bola de hielo. Lanzada con el báculo acumula hielo: más grande y fuerte cuanto más viaja. */
public class IceBall extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> CHARGED =
            SynchedEntityData.defineId(IceBall.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> TRAVEL =
            SynchedEntityData.defineId(IceBall.class, EntityDataSerializers.FLOAT);

    public IceBall(EntityType<? extends IceBall> type, Level level) {
        super(type, level);
    }

    public IceBall(Level level, LivingEntity owner, boolean charged) {
        super(TorreonMod.ICE_BALL.get(), owner, level);
        entityData.set(CHARGED, charged);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGED, false);
        builder.define(TRAVEL, 0.0F);
    }

    @Override
    protected Item getDefaultItem() {
        return TorreonMod.ICE_BALL_ITEM.get();
    }

    public boolean charged() {
        return entityData.get(CHARGED);
    }

    public float size() {
        return charged() ? Math.min(3.0F, 1.0F + entityData.get(TRAVEL) / 10.0F) : 1.0F;
    }

    /** Daño según la distancia recorrida. */
    public static float damageFor(boolean charged, float travel) {
        return charged ? Math.min(14.0F, 4.0F + travel * 0.35F) : 2.0F;
    }

    /** Radio en el que caen los carámbanos. */
    public static int radiusFor(float travel) {
        return Math.min(8, 2 + (int) (travel / 5.0F));
    }

    @Override
    protected double getDefaultGravity() {
        return charged() ? 0.008 : 0.03;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            for (int i = 0; i < (charged() ? 3 : 1); i++) {
                level().addParticle(ParticleTypes.SNOWFLAKE, getRandomX(size()), getRandomY(), getRandomZ(size()), 0, 0, 0);
            }
            return;
        }
        entityData.set(TRAVEL, entityData.get(TRAVEL) + (float) getDeltaMovement().length());
        // Los carámbanos son finos: basta con pasar junto a uno.
        if (charged() && level() instanceof ServerLevel server) {
            for (BlockPos pos : BlockPos.betweenClosed(blockPosition().offset(-1, -1, -1), blockPosition().offset(1, 1, 1))) {
                if (server.getBlockState(pos).is(TorreonMod.ICICLE.get())) {
                    shatter(pos.immutable());
                    return;
                }
            }
        }
        if (tickCount > 100) {
            discard();
        }
    }

    private void shatter(BlockPos at) {
        if (level() instanceof ServerLevel server) {
            IcicleBlock.shatterAround(server, at, radiusFor(entityData.get(TRAVEL)),
                    getOwner() == null ? null : getOwner().getUUID());
            playSound(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide) {
            return;
        }
        float damage = damageFor(charged(), entityData.get(TRAVEL));
        if (result.getEntity().hurt(damageSources().thrown(this, getOwner()), damage)
                && result.getEntity() instanceof LivingEntity victim) {
            FreezingEffect.freeze(victim, charged() ? 100 : 40, this);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!level().isClientSide && charged() && level().getBlockState(result.getBlockPos()).is(TorreonMod.ICICLE.get())) {
            shatter(result.getBlockPos());
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel server && !isRemoved()) {
            server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), (int) (14 * size()), 0.2, 0.2, 0.2, 0.1);
            playSound(SoundEvents.SNOW_BREAK, 1.0F, 0.8F);
            discard();
        }
    }
}
