package io.github.patiurco.torreonhelado;

import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;

/** El contrapunto del Evocador: ataca desde arriba. */
public class Iceologer extends AbstractIllager {
    public static final int CLOUD = 0;
    public static final int GOLEMS = 1;
    public static final int CEILING = 2;
    public static final int SHEEP = 3;

    private static final EntityDataAccessor<Boolean> CASTING =
            SynchedEntityData.defineId(Iceologer.class, EntityDataSerializers.BOOLEAN);

    private int forced = -1;

    public Iceologer(EntityType<? extends Iceologer> type, Level level) {
        super(type, level);
        xpReward = 20;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.MOVEMENT_SPEED, 0.45)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Cast(CLOUD, 40, 260));
        goalSelector.addGoal(1, new Cast(GOLEMS, 60, 500));
        goalSelector.addGoal(1, new Cast(CEILING, 30, 200));
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7.0F, 0.6, 0.9));
        goalSelector.addGoal(5, new Wololo());
        goalSelector.addGoal(8, new RandomStrollGoal(this, 0.5));
        goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 10.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, false));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CASTING, false);
    }

    public boolean casting() {
        return entityData.get(CASTING);
    }

    @Override
    public IllagerArmPose getArmPose() {
        return casting() ? IllagerArmPose.SPELLCASTING : IllagerArmPose.CROSSED;
    }

    /** Para pruebas. */
    public void forceSpell(int spell) {
        forced = spell;
    }

    private List<IceGolem> minions() {
        return level().getEntitiesOfClass(IceGolem.class, getBoundingBox().inflate(32),
                g -> getUUID().equals(g.master()));
    }

    /** El techo de carámbanos más cercano sobre la víctima. */
    private BlockPos icicleAbove(LivingEntity victim) {
        BlockPos center = victim.blockPosition();
        for (BlockPos pos : BlockPos.withinManhattan(center.above(6), 4, 5, 4)) {
            if (pos.getY() > center.getY() + 2 && level().getBlockState(pos).is(TorreonMod.ICICLE.get())) {
                return pos.immutable();
            }
        }
        return null;
    }

    private boolean ready(int spell) {
        LivingEntity target = getTarget();
        if (spell == SHEEP) {
            return false;
        }
        if (target == null || !target.isAlive()) {
            return false;
        }
        return switch (spell) {
            case CLOUD -> level().getEntitiesOfClass(IceCloud.class, target.getBoundingBox().inflate(8)).isEmpty();
            case GOLEMS -> minions().size() < 3;
            default -> getHealth() < getMaxHealth() / 2 && icicleAbove(target) != null;
        };
    }

    private void release(int spell, LivingEntity target) {
        ServerLevel server = (ServerLevel) level();
        if (spell == CLOUD) {
            IceCloud cloud = new IceCloud(TorreonMod.ICE_CLOUD.get(), server);
            cloud.follow(target, getUUID());
            server.addFreshEntity(cloud);
        } else if (spell == GOLEMS) {
            for (int i = minions().size(); i < 3; i++) {
                IceGolem golem = TorreonMod.ICE_GOLEM.get().create(server);
                if (golem == null) {
                    continue;
                }
                golem.moveTo(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, getYRot(), 0);
                if (!server.noCollision(golem)) {
                    golem.moveTo(getX(), getY(), getZ());
                }
                golem.serve(this);
                golem.setTarget(target);
                server.addFreshEntity(golem);
            }
        } else {
            BlockPos ceiling = icicleAbove(target);
            if (ceiling != null) {
                // Dispara al techo: la bola desata el derrumbe al llegar.
                IceBall ball = new IceBall(server, this, true);
                double dx = ceiling.getX() + 0.5 - getX();
                double dy = ceiling.getY() + 0.5 - ball.getY();
                double dz = ceiling.getZ() + 0.5 - getZ();
                ball.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.02, dz, 1.8F, 0.2F);
                server.addFreshEntity(ball);
            }
        }
        playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.2F);
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource source) {
        if (!level().isClientSide) {
            minions().forEach(IceGolem::free);
        }
        super.die(source);
    }

    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity other) {
        return super.isAlliedTo(other) || other instanceof IceGolem golem && golem.master() != null
                || other instanceof AbstractIllager && getTeam() == null && other.getTeam() == null;
    }

    private class Cast extends Goal {
        private final int spell;
        private final int warmup;
        private final int cooldown;
        private int ticks;
        private int next;

        Cast(int spell, int warmup, int cooldown) {
            this.spell = spell;
            this.warmup = warmup;
            this.cooldown = cooldown;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (casting()) {
                return false;
            }
            if (forced >= 0) {
                return forced == spell && getTarget() != null;
            }
            return tickCount >= next && ready(spell) && hasLineOfSight(getTarget());
        }

        @Override
        public boolean canContinueToUse() {
            return ticks > 0 && getTarget() != null && getTarget().isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            forced = -1;
            ticks = warmup;
            getNavigation().stop();
            entityData.set(CASTING, true);
            playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.0F, 1.3F);
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) {
                return;
            }
            getLookControl().setLookAt(target, 30, 30);
            if (level() instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 2.1, getZ(), 3, 0.4, 0.1, 0.4, 0.01);
            }
            if (--ticks == 0) {
                release(spell, target);
            }
        }

        @Override
        public void stop() {
            entityData.set(CASTING, false);
            next = tickCount + cooldown;
        }
    }

    /** Devuelve al azul las ovejas rojas, porque no soporta al Evocador. */
    private class Wololo extends Goal {
        private Sheep sheep;
        private int ticks;
        private int next;

        Wololo() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (getTarget() != null || casting() || tickCount < next) {
                return false;
            }
            List<Sheep> red = level().getEntitiesOfClass(Sheep.class, getBoundingBox().inflate(16, 4, 16),
                    s -> s.isAlive() && s.getColor() == DyeColor.RED);
            if (red.isEmpty()) {
                return false;
            }
            sheep = red.get(random.nextInt(red.size()));
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return ticks > 0 && sheep.isAlive() && getTarget() == null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            ticks = 40;
            getNavigation().stop();
            entityData.set(CASTING, true);
            playSound(SoundEvents.EVOKER_PREPARE_WOLOLO, 1.0F, 1.3F);
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(sheep, 30, 30);
            if (--ticks == 0) {
                sheep.setColor(DyeColor.BLUE);
            }
        }

        @Override
        public void stop() {
            entityData.set(CASTING, false);
            next = tickCount + 140;
        }
    }

    @Override
    public boolean canJoinRaid() {
        return false;
    }

    @Override
    public void applyRaidBuffs(ServerLevel level, int wave, boolean unused) {
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.EVOKER_CELEBRATE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}
