package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.List;

import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Sapo oráculo: te arrebata lo que empuñas y lo lanza lejos. Después queda agotado. */
public class Toad extends Beast {
    public static final int THEFT_COOLDOWN = 600;
    public static final int FLING_TICK = 40;

    private static final EntityDataAccessor<ItemStack> HELD =
            SynchedEntityData.defineId(Toad.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Float> REACH =
            SynchedEntityData.defineId(Toad.class, EntityDataSerializers.FLOAT);

    private long nextTheft;
    private Player victim;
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
        builder.define(HELD, ItemStack.EMPTY);
        builder.define(REACH, 4.0F);
    }

    /** Objeto que trae pegado a la lengua. */
    public ItemStack held() {
        return entityData.get(HELD);
    }

    /** Largo actual de la lengua, en bloques. */
    public float tongueLength(float age) {
        if (getMove() != 1) {
            return 0;
        }
        float t = moveTime(age);
        float out = t < 14 ? 0 : t < 18 ? (t - 14) / 4.0F : t < 22 ? 1 : t < 30 ? 1 - (t - 22) / 8.0F : 0;
        return out * entityData.get(REACH);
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
    protected SoundEvent alertSound() {
        return SoundEvents.FROG_AMBIENT;
    }

    @Override
    protected List<Move> moves() {
        List<Move> list = new ArrayList<>();
        list.add(new Move(58, 140, 2, 11, true, this::tongue));
        list.add(new Move(45, 160, 2, 9, true, this::slam));
        if (isElder()) {
            list.add(new Move(34, 260, 0, 9, true, this::croak));
            list.add(new Move(40, 300, 3, 16, false, this::bile));
        }
        return list;
    }

    private void tongue(int t, LivingEntity target) {
        if (t == 0) {
            victim = null;
            playSound(SoundEvents.FROG_AMBIENT, 2.0F, 0.6F);
        }
        if (t < 16) {
            face(target.position());
            entityData.set(REACH, (float) Math.min(11, distanceTo(target)));
        }
        if (t == 18) {
            playSound(SoundEvents.FROG_TONGUE, 2.0F, 0.8F);
            particles(Fx.GLOB.get(), target.position().add(0, 1, 0), 12, 0.3);
            if (hasLineOfSight(target) && distanceTo(target) < 12 && strike(target, 3)) {
                grab(target);
            }
        }
        if (held().isEmpty()) {
            if (t >= 32) {
                setMove(IDLE);
            }
            return;
        }
        // Con el botín en la boca: se yergue y lo escupe lejos.
        particles(Fx.GLOB.get(), position().add(0, getBbHeight(), 0), 2, 0.4);
        if (t == 30) {
            playSound(SoundEvents.FROG_EAT, 2.0F, 0.6F);
        }
        if (t == FLING_TICK) {
            fling();
        }
        if (t >= 52) {
            setMove(IDLE);
            stun(70);
        }
    }

    private void grab(LivingEntity target) {
        long now = level().getGameTime();
        if (target instanceof Player player && !player.getAbilities().instabuild && now >= nextTheft
                && !player.getMainHandItem().isEmpty() && Fx.claimControl(player)) {
            victim = player;
            nextTheft = now + THEFT_COOLDOWN;
            entityData.set(HELD, player.getMainHandItem().copy());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            setPersistenceRequired();
        } else {
            Fx.afflict(target, Fx.SLIME, 50, this);
        }
    }

    private void fling() {
        ItemStack stack = held();
        if (stack.isEmpty()) {
            return;
        }
        LivingEntity from = victim != null ? victim : this;
        Vec3 landing = findLanding(from);
        FlungItem flung = new FlungItem(ApagavelasBeasts.FLUNG_ITEM.get(), level());
        flung.launch(stack, position().add(0, getBbHeight() + 0.4, 0), landing,
                victim != null ? victim.getUUID() : null);
        level().addFreshEntity(flung);
        entityData.set(HELD, ItemStack.EMPTY);
        playSound(SoundEvents.PLAYER_BURP, 2.0F, 1.2F);
    }

    /** Un punto a unos 20 bloques del jugador: con suelo firme, sin líquidos ni lava cerca. */
    public Vec3 findLanding(LivingEntity from) {
        BlockPos origin = from.blockPosition();
        for (int attempt = 0; attempt < 90; attempt++) {
            double distance = attempt < 60 ? 20 : Math.max(4, 20 - (attempt - 60) * 0.55);
            double angle = random.nextDouble() * Math.PI * 2;
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * distance);
            for (int dy = 6; dy >= -8; dy--) {
                BlockPos pos = new BlockPos(x, origin.getY() + dy, z);
                if (!isSafeSpot(pos)) {
                    continue;
                }
                // Los primeros intentos exigen además que se pueda llegar caminando.
                if (attempt < 30) {
                    Path path = getNavigation().createPath(pos, 1);
                    if (path == null || !path.canReach()) {
                        break;
                    }
                }
                return Vec3.atBottomCenterOf(pos);
            }
        }
        return from.position();
    }

    public boolean isSafeSpot(BlockPos pos) {
        Level level = level();
        if (!level.isLoaded(pos) || pos.getY() <= level.getMinBuildHeight() + 1) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        if (!below.isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) {
            return false;
        }
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (level.getFluidState(near).is(FluidTags.LAVA)
                    || level.getBlockState(near).is(net.minecraft.world.level.block.Blocks.FIRE)) {
                return false;
            }
        }
        for (BlockPos space : List.of(pos, pos.above())) {
            if (!level.getFluidState(space).isEmpty()
                    || !level.getBlockState(space).getCollisionShape(level, space).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void slam(int t, LivingEntity target) {
        if (t == 0) {
            aim = target.position();
            mark(aim, 3.2);
            playSound(SoundEvents.FROG_LONG_JUMP, 2.0F, 0.5F);
        }
        if (t < 18) {
            face(aim);
        } else if (t == 18) {
            Vec3 to = aim.subtract(position());
            setDeltaMovement(to.x * 0.1, 0.8, to.z * 0.1);
            hasImpulse = true;
        } else if (t > 24 && onGround() || t == 44) {
            for (LivingEntity v : victims(position(), 3.4)) {
                if (strike(v, 6)) {
                    v.knockback(1.0, getX() - v.getX(), getZ() - v.getZ());
                    v.hurtMarked = true;
                }
            }
            for (double r = 1; r <= 3.4; r += 0.8) {
                ring(Fx.GLOB.get(), position(), r);
            }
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
        face(aim);
        Vec3 dir = aim.subtract(position()).multiply(1, 0, 1).normalize();
        if (t < 24) {
            for (int i = 2; i <= 8; i += 2) {
                particles(Fx.RUNE.get(), position().add(dir.scale(i)), 2, i * 0.15);
            }
        } else if (t == 24) {
            playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0F, 0.7F);
            for (LivingEntity v : victims(position(), 9)) {
                Vec3 to = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                if (to.dot(dir) > 0.7 && strike(v, 5)) {
                    v.knockback(1.6, -dir.x, -dir.z);
                    v.hurtMarked = true;
                    Fx.afflict(v, Fx.DREAD, 100, this);
                }
            }
            for (int i = 1; i <= 8; i++) {
                particles(net.minecraft.core.particles.ParticleTypes.SONIC_BOOM,
                        position().add(dir.scale(i)).add(0, 1, 0), 1, 0.0);
            }
        }
    }

    private void bile(int t, LivingEntity target) {
        face(target.position());
        if (t == 0) {
            playSound(SoundEvents.FROG_LAY_SPAWN, 2.0F, 0.5F);
            pools[0] = target.position();
            for (int i = 1; i < 3; i++) {
                pools[i] = target.position().add(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
            }
            mark(pools[0], 2);
        }
        for (Vec3 pool : pools) {
            if (t < 30) {
                ring(Fx.GLOB.get(), pool, 2.0);
            } else if (t == 30) {
                particles(Fx.GLOB.get(), pool.add(0, 0.5, 0), 50, 0.9);
                for (LivingEntity v : victims(pool, 2.0)) {
                    if (strike(v, 4)) {
                        Fx.afflict(v, Fx.CORROSION, 100, this);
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

    private void giveBack() {
        if (!held().isEmpty()) {
            spawnAtLocation(held());
            entityData.set(HELD, ItemStack.EMPTY);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        giveBack();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && reason == RemovalReason.DISCARDED) {
            giveBack();
        }
        super.remove(reason);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // Si algo interrumpió el ataque, suelta el objeto en vez de quedárselo.
        if (!level().isClientSide && isAlive() && getMove() != 1 && !held().isEmpty()) {
            giveBack();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!held().isEmpty()) {
            tag.put("Held", held().save(registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Held")) {
            entityData.set(HELD, ItemStack.parseOptional(registryAccess(), tag.getCompound("Held")));
        }
        // Mundos de la 1.2: el primer objeto de la panza queda pendiente de devolverse.
        ListTag old = tag.getList("Belly", Tag.TAG_COMPOUND);
        for (Tag entry : old) {
            ItemStack stack = ItemStack.parseOptional(registryAccess(), (CompoundTag) entry);
            if (!stack.isEmpty() && !level().isClientSide) {
                spawnAtLocation(stack);
            }
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FROG_DEATH;
    }
}
