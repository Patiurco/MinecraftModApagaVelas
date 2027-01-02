package io.github.patiurco.torreonhelado;

import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Nube que persigue a su víctima desde arriba y deja caer carámbanos. */
public class IceCloud extends Entity {
    public static final int LIFE = 160;
    private static final double SPEED = 0.16;

    private LivingEntity target;
    private UUID owner;

    public IceCloud(EntityType<? extends IceCloud> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void follow(LivingEntity target, UUID owner) {
        this.target = target;
        this.owner = owner;
        setPos(above(target));
    }

    /** Hasta 5 bloques sobre la cabeza, sin atravesar el techo. */
    private Vec3 above(LivingEntity victim) {
        Vec3 head = victim.getEyePosition();
        Vec3 top = head.add(0, 5, 0);
        Vec3 hit = level().clip(new ClipContext(head, top, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, victim))
                .getLocation();
        return new Vec3(head.x, Math.max(head.y + 0.8, hit.y - 1.0), head.z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            for (int i = 0; i < 6; i++) {
                level().addParticle(ParticleTypes.CLOUD, getRandomX(2.6), getY() + random.nextDouble() * 0.3,
                        getRandomZ(2.6), 0, 0, 0);
            }
            level().addParticle(ParticleTypes.SNOWFLAKE, getRandomX(2.0), getY() - 0.2, getRandomZ(2.0), 0, -0.05, 0);
            return;
        }
        if (target == null || !target.isAlive() || tickCount > LIFE) {
            discard();
            return;
        }
        // Va más lenta que un jugador corriendo: hay que seguir moviéndose.
        Vec3 to = above(target).subtract(position());
        setPos(position().add(to.length() > SPEED ? to.normalize().scale(SPEED) : to));
        if (tickCount % 22 == 12) {
            FallingIcicle.spawn(level(), getX(), getY() - 0.9, getZ(), 16, 6.0F, owner);
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.6F);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        discard();
    }
}
