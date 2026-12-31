package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Polilla del luto: la atrae la luz que llevas en la mano. */
public class Moth extends Beast {
    private boolean mirage;
    private int mirageLife;
    private float healthAtStart;
    private boolean hit;
    private Vec3 aim = Vec3.ZERO;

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
                .add(Attributes.FLYING_SPEED, 0.55)
                .add(Attributes.FOLLOW_RANGE, 32);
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
        return !mirage;
    }

    @Override
    protected void addMovementGoals() {
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.9));
    }

    @Override
    protected void addTargetGoals() {
        // Sin luz en la mano solo te nota de cerca.
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                p -> holdsLight(p) || distanceTo(p) < 9));
    }

    @Override
    protected List<Move> moves() {
        List<Move> list = new ArrayList<>();
        list.add(new Move(45, 3, 14, true, this::dive));
        list.add(new Move(30, 0, 12, true, this::dust));
        if (isElder()) {
            list.add(new Move(25, 0, 16, true, this::mirages));
            list.add(new Move(55, 0, 14, false, this::eclipse));
        }
        return list;
    }

    private void dive(int t, LivingEntity target) {
        getLookControl().setLookAt(target, 30, 30);
        if (t == 0) {
            hit = false;
            playSound(SoundEvents.PHANTOM_SWOOP, 2.0F, 1.3F);
        }
        if (t < 16) {
            setDeltaMovement(0, 0.14, 0);
        } else if (!hit) {
            Vec3 to = target.getEyePosition().subtract(position()).normalize().scale(0.8);
            setDeltaMovement(to);
            if (getBoundingBox().inflate(0.6).intersects(target.getBoundingBox())) {
                hit = true;
                strike(target, holdsLight(target) ? 7 : 5);
            }
        } else {
            setDeltaMovement(0, 0.25, 0);
        }
    }

    private void dust(int t, LivingEntity target) {
        getLookControl().setLookAt(target, 30, 30);
        if (t == 0) {
            aim = target.position();
            playSound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.5F);
        }
        if (t < 20) {
            ring(ParticleTypes.WITCH, aim, 2.5);
        } else if (t == 20) {
            particles(ParticleTypes.WHITE_ASH, aim.add(0, 1, 0), 150, 1.2);
            for (LivingEntity victim : victims(aim, 2.5)) {
                if (strike(victim, 3)) {
                    victim.addEffect(new MobEffectInstance(MobEffects.POISON, 60), this);
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
                }
            }
        }
    }

    /** Reflejos frágiles: un golpe los deshace. */
    private void mirages(int t, LivingEntity target) {
        particles(ParticleTypes.PORTAL, position(), 8, 0.6);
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
        mirage = true;
        mirageLife = 200;
        xpReward = 0;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(1);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1);
        setHealth(1);
    }

    /** Bebe luz y sana. Si le haces suficiente daño mientras tanto, cae aturdida. */
    private void eclipse(int t, LivingEntity target) {
        if (t == 0) {
            healthAtStart = getHealth();
            playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 1.2F);
        }
        setDeltaMovement(0, t < 20 ? 0.08 : 0, 0);
        ring(ParticleTypes.SQUID_INK, position(), 4.0 - (t % 10) * 0.35);
        if (healthAtStart - getHealth() >= 8) {
            stun(80);
            return;
        }
        if (t % 5 == 0) {
            heal(1);
            healthAtStart += 1;
        }
        if (t == 50) {
            for (LivingEntity victim : victims(position(), 9)) {
                victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100), this);
                strike(victim, 5);
            }
            if (EventHooks.canEntityGrief(level(), this)) {
                for (BlockPos pos : BlockPos.betweenClosed(feet().offset(-6, -4, -6), feet().offset(6, 3, 6))) {
                    BlockState state = level().getBlockState(pos);
                    if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)) {
                        level().destroyBlock(pos, true, this);
                    }
                }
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
        if (!level().isClientSide && mirage && --mirageLife <= 0) {
            discard();
        }
        if (level().isClientSide && random.nextInt(5) == 0) {
            level().addParticle(ParticleTypes.WHITE_ASH, getRandomX(1), getRandomY(), getRandomZ(1), 0, 0, 0);
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return !mirage && super.shouldDropLoot();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Mirage", mirage);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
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
