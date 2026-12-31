package io.github.patiurco.apagavelas;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Goterón de cera hirviente: daña y frena. El escudo lo detiene. */
public class WaxBlob extends ThrowableItemProjectile {
    public WaxBlob(EntityType<? extends WaxBlob> type, Level level) {
        super(type, level);
    }

    public WaxBlob(Level level, LivingEntity owner) {
        super(ApagavelasMod.WAX_BLOB.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.HONEYCOMB;
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !(entity instanceof Apagavelas) && !(entity instanceof VigilCandle) && super.canHitEntity(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (target.hurt(damageSources().thrown(this, getOwner()), 4.0F) && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.HONEYCOMB)),
                    getX(), getY(), getZ(), 12, 0.2, 0.2, 0.2, 0.05);
            playSound(SoundEvents.HONEY_BLOCK_BREAK, 1.0F, 1.0F);
            discard();
        }
    }
}
