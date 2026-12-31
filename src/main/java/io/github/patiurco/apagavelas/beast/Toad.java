package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Sapo oráculo: traga objetos, engorda con ellos y te los devuelve al morir. */
public class Toad extends Beast {
    private static final EntityDataAccessor<Integer> FED =
            SynchedEntityData.defineId(Toad.class, EntityDataSerializers.INT);

    private final List<ItemStack> belly = new ArrayList<>();
    private ItemStack lastStolen = ItemStack.EMPTY;
    private float damageSinceTheft;
    private Vec3 aim = Vec3.ZERO;
    private final Vec3[] pools = new Vec3[3];

    public Toad(EntityType<? extends Toad> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes(boolean elder) {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, elder ? 90 : 34)
                .add(Attributes.ARMOR, elder ? 8 : 3)
                .add(Attributes.ATTACK_DAMAGE, elder ? 6 : 4)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.KNOCKBACK_RESISTANCE, elder ? 0.9 : 0.5)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FED, 0);
    }

    public int fed() {
        return entityData.get(FED);
    }

    @Override
    protected void addMovementGoals() {
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
    }

    @Override
    protected void addTargetGoals() {
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected List<Move> moves() {
        List<Move> list = new ArrayList<>();
        list.add(new Move(28, 3, 11, true, this::tongue));
        list.add(new Move(45, 2, 9, true, this::slam));
        if (isElder()) {
            list.add(new Move(34, 0, 9, true, this::croak));
            list.add(new Move(40, 3, 16, false, this::bile));
        }
        return list;
    }

    private void swallow(ItemStack stack) {
        belly.add(stack);
        entityData.set(FED, Math.min(8, belly.size()));
        setPersistenceRequired();
    }

    private void tongue(int t, LivingEntity target) {
        getLookControl().setLookAt(target, 40, 40);
        if (t == 0) {
            playSound(SoundEvents.FROG_AMBIENT, 2.0F, 0.6F);
        }
        if (t == 18) {
            playSound(SoundEvents.FROG_TONGUE, 2.0F, 0.8F);
            Vec3 line = target.position().subtract(position());
            for (double d = 0.1; d < 1.0; d += 0.08) {
                particles(ParticleTypes.ITEM_SLIME, position().add(line.scale(d)).add(0, 0.8, 0), 1, 0.0);
            }
            if (hasLineOfSight(target) && strike(target, 4)) {
                Vec3 pull = position().subtract(target.position()).normalize().scale(1.1);
                target.setDeltaMovement(pull.x, 0.35, pull.z);
                target.hurtMarked = true;
                if (target instanceof Player player && !player.getAbilities().instabuild
                        && !player.getMainHandItem().isEmpty() && belly.size() < 8) {
                    lastStolen = player.getMainHandItem().copy();
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    swallow(lastStolen);
                    damageSinceTheft = 0;
                }
            }
        }
    }

    private void slam(int t, LivingEntity target) {
        if (t == 0) {
            aim = target.position();
            playSound(SoundEvents.FROG_LONG_JUMP, 2.0F, 0.5F);
        }
        getLookControl().setLookAt(aim.x, aim.y, aim.z);
        if (t < 16) {
            ring(ParticleTypes.CRIT, aim, 3.0);
        } else if (t == 16) {
            Vec3 to = aim.subtract(position());
            setDeltaMovement(to.x * 0.1, 0.75, to.z * 0.1);
            hasImpulse = true;
        } else if (t > 22 && onGround() || t == 44) {
            for (LivingEntity victim : victims(position(), 3.2)) {
                if (strike(victim, 6)) {
                    victim.knockback(1.0, getX() - victim.getX(), getZ() - victim.getZ());
                    victim.hurtMarked = true;
                }
            }
            particles(ParticleTypes.SPLASH, position(), 80, 1.6);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.8F);
            setMove(IDLE);
        }
        fallDistance = 0;
    }

    private void croak(int t, LivingEntity target) {
        if (t == 0) {
            aim = target.position();
            playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 1.0F);
        }
        getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        Vec3 dir = aim.subtract(position()).multiply(1, 0, 1).normalize();
        if (t < 24) {
            for (int i = 2; i <= 8; i += 2) {
                particles(ParticleTypes.BUBBLE_POP, position().add(dir.scale(i)), 2, i * 0.15);
            }
        } else if (t == 24) {
            playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.7F);
            for (LivingEntity victim : victims(position(), 9)) {
                Vec3 to = victim.position().subtract(position()).multiply(1, 0, 1).normalize();
                if (to.dot(dir) > 0.7 && strike(victim, 5)) {
                    victim.knockback(1.6, -dir.x, -dir.z);
                    victim.hurtMarked = true;
                    victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100), this);
                }
            }
            for (int i = 1; i <= 8; i++) {
                particles(ParticleTypes.SONIC_BOOM, position().add(dir.scale(i)).add(0, 1, 0), 1, 0.0);
            }
        }
    }

    private void bile(int t, LivingEntity target) {
        getLookControl().setLookAt(target, 30, 30);
        if (t == 0) {
            playSound(SoundEvents.FROG_LAY_SPAWN, 2.0F, 0.5F);
            pools[0] = target.position();
            for (int i = 1; i < 3; i++) {
                pools[i] = target.position().add(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
            }
        }
        for (Vec3 pool : pools) {
            if (t < 30) {
                ring(ParticleTypes.ITEM_SLIME, pool, 2.0);
            } else if (t == 30 && level() instanceof ServerLevel) {
                particles(ParticleTypes.SNEEZE, pool, 40, 0.9);
                for (LivingEntity victim : victims(pool, 2.0)) {
                    if (strike(victim, 4)) {
                        victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80), this);
                    }
                }
            }
        }
    }

    /** Un escudo detiene la lengua y el aplastón, y lo deja aturdido. */
    @Override
    protected void blockedByShield(LivingEntity defender) {
        super.blockedByShield(defender);
        if (getMove() == 1 || getMove() == 2) {
            stun(60);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        // Diez puntos de daño le hacen escupir lo último que robó.
        if (result && !level().isClientSide && !lastStolen.isEmpty() && isAlive()) {
            damageSinceTheft += amount;
            if (damageSinceTheft >= 10 && belly.remove(lastStolen)) {
                spawnAtLocation(lastStolen, 0.8F);
                lastStolen = ItemStack.EMPTY;
                entityData.set(FED, Math.min(8, belly.size()));
                playSound(SoundEvents.PLAYER_BURP, 2.0F, 0.6F);
            }
        }
        return result;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && tickCount % 20 == 0 && belly.size() < 8) {
            for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(2.0),
                    i -> i.isAlive() && i.getAge() > 60)) {
                if (belly.size() >= 8) {
                    break;
                }
                swallow(item.getItem().copy());
                item.discard();
                heal(4);
                playSound(SoundEvents.FROG_EAT, 1.0F, 0.7F);
            }
        }
    }

    private void empty() {
        belly.forEach(this::spawnAtLocation);
        belly.clear();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        empty();
    }

    @Override
    public void remove(RemovalReason reason) {
        // Si desaparece (p. ej. modo pacífico) no se pierde lo robado.
        if (!level().isClientSide && reason == RemovalReason.DISCARDED) {
            empty();
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag list = new ListTag();
        belly.forEach(stack -> list.add(stack.save(registryAccess())));
        tag.put("Belly", list);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        belly.clear();
        for (Tag entry : tag.getList("Belly", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.parseOptional(registryAccess(), (CompoundTag) entry);
            if (!stack.isEmpty()) {
                belly.add(stack);
            }
        }
        entityData.set(FED, Math.min(8, belly.size()));
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }
}
