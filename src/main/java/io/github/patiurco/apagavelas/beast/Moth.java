package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.patiurco.apagavelas.dodge.Dodge;
import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Polilla del luto: una vigía. Solo te ataca si llenas su medidor dentro de su mirada. */
public class Moth extends Beast {
    private static final EntityDataAccessor<Float> METER =
            SynchedEntityData.defineId(Moth.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> GAZE =
            SynchedEntityData.defineId(Moth.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> MIRAGE =
            SynchedEntityData.defineId(Moth.class, EntityDataSerializers.BOOLEAN);

    private int mirageLife;
    private int unseen;
    private boolean hit;
    private Vec3 aim = Vec3.ZERO;
    private float sweepFrom;
    private final Set<Integer> caught = new HashSet<>();

    public Moth(EntityType<? extends Moth> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder attributes(boolean elder) {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, elder ? 60 : 22)
                .add(Attributes.ARMOR, elder ? 4 : 0)
                .add(Attributes.ATTACK_DAMAGE, elder ? 5 : 3)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(METER, 0.0F);
        builder.define(GAZE, 0.0F);
        builder.define(MIRAGE, false);
    }

    /** Nivel de alerta, de 0 a 100. */
    public float meter() {
        return entityData.get(METER);
    }

    /** Dirección (yaw) hacia la que mira su cono. */
    public float gaze() {
        return entityData.get(GAZE);
    }

    public boolean isMirage() {
        return entityData.get(MIRAGE);
    }

    public double sightRange() {
        return isElder() ? 16 : 12;
    }

    public float sightHalfAngle() {
        return isElder() ? 40 : 32;
    }

    public boolean inGaze(LivingEntity e, float yaw) {
        Vec3 to = e.position().subtract(position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        if (flat > sightRange() || Math.abs(to.y) > 8) {
            return false;
        }
        float angle = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0F;
        return Math.abs(Mth.wrapDegrees(angle - yaw)) <= sightHalfAngle() && hasLineOfSight(e);
    }

    public static boolean holdsLight(LivingEntity e) {
        return isLight(e.getMainHandItem()) || isLight(e.getOffhandItem());
    }

    private static boolean isLight(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().getLightEmission() > 0;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    protected boolean isFlyer() {
        return true;
    }

    @Override
    protected boolean canUseMoves() {
        return !isMirage();
    }

    @Override
    protected void addMovementGoals() {
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.6));
    }

    @Override
    protected void addTargetGoals() {
        // Sin objetivo automático: solo el medidor de alerta (o un golpe) la despierta.
    }

    @Override
    protected SoundEvent alertSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected List<Move> moves() {
        List<Move> list = new ArrayList<>();
        list.add(new Move(45, 100, 3, 14, true, this::dive));
        list.add(new Move(80, 240, 0, 12, true, this::dust));
        if (isElder()) {
            list.add(new Move(25, 600, 0, 16, true, this::mirages));
            list.add(new Move(90, 400, 0, 15, false, this::lanternGaze));
        }
        return list;
    }

    private void watch() {
        if (getTarget() != null) {
            LivingEntity target = getTarget();
            entityData.set(METER, 100.0F);
            if (getMove() != 4) {
                entityData.set(GAZE, getYRot());
            }
            unseen = hasLineOfSight(target) ? 0 : unseen + 1;
            if (unseen > 100) {
                setTarget(null);
                entityData.set(METER, 45.0F);
            }
            return;
        }
        float yaw = yBodyRot + Mth.sin(tickCount * 0.035F) * 55.0F;
        entityData.set(GAZE, yaw);
        Player seen = null;
        float gain = -1.2F;
        for (Player player : level().players()) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative() || !inGaze(player, yaw)) {
                continue;
            }
            float rate = distanceTo(player) < sightRange() / 2 ? 3.0F : 1.6F;
            if (player.isCrouching()) {
                rate *= 0.4F;
            }
            if (player.isSprinting()) {
                rate *= 1.6F;
            }
            if (holdsLight(player)) {
                rate *= 1.8F;
            }
            if (rate > gain) {
                gain = rate;
                seen = player;
            }
        }
        float meter = Mth.clamp(meter() + gain, 0, 100);
        entityData.set(METER, meter);
        if (seen != null && tickCount % 10 == 0) {
            playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.0F, 0.5F + meter / 70.0F);
        }
        if (seen != null && meter >= 100) {
            setTarget(seen);
        }
    }

    private void dive(int t, LivingEntity target) {
        getLookControl().setLookAt(target, 30, 30);
        if (t == 0) {
            hit = false;
            playSound(SoundEvents.PHANTOM_SWOOP, 2.0F, 1.3F);
        }
        if (t < 18) {
            face(target.position());
            setDeltaMovement(0, 0.14, 0);
            mark(target.position(), 1.4);
            particles(Fx.DUST.get(), position(), 3, 0.7);
        } else if (!hit) {
            Vec3 to = target.getEyePosition().subtract(position()).normalize().scale(0.8);
            setDeltaMovement(to);
            particles(Fx.DUST.get(), position(), 6, 0.3);
            if (getBoundingBox().inflate(0.6).intersects(target.getBoundingBox())) {
                hit = true;
                clearMark();
                strike(target, 6);
            }
        } else {
            setDeltaMovement(0, 0.25, 0);
        }
    }

    /** Nube que queda en el suelo: cada víctima sufre solo una vez. */
    private void dust(int t, LivingEntity target) {
        getLookControl().setLookAt(target, 30, 30);
        if (t == 0) {
            aim = target.position();
            caught.clear();
            mark(aim, 3);
            playSound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.5F);
        }
        if (t >= 20) {
            particles(Fx.DUST.get(), aim.add(0, 0.8, 0), 14, 1.4);
            for (LivingEntity victim : victims(aim, 3)) {
                if (!Dodge.isDodging(victim) && caught.add(victim.getId()) && strike(victim, 3)) {
                    Fx.afflict(victim, Fx.GRIEF, 80, this);
                }
            }
        }
    }

    /** Reflejos frágiles: un golpe los deshace. */
    private void mirages(int t, LivingEntity target) {
        particles(Fx.RUNE.get(), position(), 10, 0.8);
        if (t == 18) {
            for (int i = 0; i < 3; i++) {
                Moth copy = (Moth) ApagavelasBeasts.MOTH.get().create(level());
                if (copy == null) {
                    continue;
                }
                copy.moveTo(getX() + random.nextInt(5) - 2, getY() + random.nextInt(2), getZ() + random.nextInt(5) - 2,
                        getYRot(), 0);
                copy.makeMirage();
                copy.setTarget(target);
                level().addFreshEntity(copy);
            }
            playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 2.0F, 1.0F);
        }
    }

    private void makeMirage() {
        entityData.set(MIRAGE, true);
        mirageLife = 200;
        xpReward = 0;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(1);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1);
        setHealth(1);
    }

    /** Su mirada se vuelve un faro que barre el terreno: cúbrete tras un bloque o esquiva. */
    private void lanternGaze(int t, LivingEntity target) {
        setDeltaMovement(0, t < 20 ? 0.06 : 0, 0);
        if (t == 0) {
            face(target.position());
            sweepFrom = getYRot() - 100;
            caught.clear();
            entityData.set(GAZE, sweepFrom);
            playSound(SoundEvents.BEACON_POWER_SELECT, 2.0F, 0.5F);
        }
        particles(Fx.RUNE.get(), position(), 4, 0.5);
        if (t < 25) {
            return;
        }
        float yaw = sweepFrom + (t - 25) * 3.2F;
        entityData.set(GAZE, yaw);
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(sightRange()),
                e -> e.isAlive() && !(e instanceof net.minecraft.world.entity.monster.Monster))) {
            if (inGaze(victim, yaw) && !Dodge.isDodging(victim) && caught.add(victim.getId())
                    && strike(victim, 5) && Fx.claimControl(victim)) {
                Fx.afflict(victim, Fx.ROOTED, 30, this);
            }
        }
    }

    @Override
    protected void blockedByShield(LivingEntity defender) {
        super.blockedByShield(defender);
        if (getMove() == 1) {
            stun(60);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (random.nextInt(4) == 0) {
                level().addParticle(Fx.DUST.get(), getRandomX(1.5), getRandomY(), getRandomZ(1.5), 0, -0.02, 0);
            }
            return;
        }
        if (isMirage() && --mirageLife <= 0) {
            discard();
            return;
        }
        if (!isMirage() && isAlive() && getMove() != STUNNED) {
            watch();
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return !isMirage() && super.shouldDropLoot();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Mirage", isMirage());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Mirage")) {
            makeMirage();
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }
}
