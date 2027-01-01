package io.github.patiurco.apagavelas.beast;

import java.util.UUID;

import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** El objeto robado volando en arco hasta su destino; allí queda brillando. */
public class FlungItem extends Entity {
    public static final int FLIGHT = 30;

    private static final EntityDataAccessor<ItemStack> STACK =
            SynchedEntityData.defineId(FlungItem.class, EntityDataSerializers.ITEM_STACK);

    private Vec3 from;
    private Vec3 to;
    private UUID owner;
    private int flight;

    public FlungItem(EntityType<? extends FlungItem> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void launch(ItemStack stack, Vec3 start, Vec3 end, UUID owner) {
        entityData.set(STACK, stack.copy());
        this.from = start;
        this.to = end;
        this.owner = owner;
        setPos(start);
    }

    public ItemStack stack() {
        return entityData.get(STACK);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STACK, ItemStack.EMPTY);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(Fx.GLOB.get(), getX(), getY() + 0.2, getZ(), 0, 0, 0);
            level().addParticle(Fx.RUNE.get(), getX(), getY() + 0.2, getZ(), 0, 0, 0);
            return;
        }
        if (from == null || to == null) {
            land(position());
            return;
        }
        flight++;
        double p = Math.min(1.0, (double) flight / FLIGHT);
        Vec3 at = from.lerp(to, p).add(0, Math.sin(p * Math.PI) * 6.0, 0);
        setPos(at);
        if (flight >= FLIGHT) {
            land(to.add(0, 0.2, 0));
        }
    }

    private void land(Vec3 at) {
        if (!stack().isEmpty()) {
            ItemEntity item = new ItemEntity(level(), at.x, at.y, at.z, stack().copy());
            item.setDeltaMovement(Vec3.ZERO);
            item.setUnlimitedLifetime();
            item.setInvulnerable(true);
            item.setGlowingTag(true);
            if (owner != null) {
                item.setTarget(owner);
            }
            level().addFreshEntity(item);
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.8F);
        }
        discard();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96 * 96;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (!stack().isEmpty()) {
            tag.put("Item", stack().save(registryAccess()));
        }
        if (to != null) {
            Vector3f end = to.toVector3f();
            tag.putFloat("X", end.x);
            tag.putFloat("Y", end.y);
            tag.putFloat("Z", end.z);
        }
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(STACK, ItemStack.parseOptional(registryAccess(), tag.getCompound("Item")));
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        // Si se guardó en pleno vuelo, cae directamente en su destino.
        if (tag.contains("X")) {
            setPos(tag.getFloat("X"), tag.getFloat("Y"), tag.getFloat("Z"));
        }
        from = null;
    }
}
