package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Gusano del augurio: ciego, caza por vibración. Agachado no te encuentra. */
public class Worm extends Beast {
    private int silence;
    private int arrived;
    private Vec3 aim = Vec3.ZERO;

    public Worm(EntityType<? extends Worm> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes(boolean elder) {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, elder ? 80 : 30)
                .add(Attributes.ARMOR, elder ? 8 : 4)
                .add(Attributes.ATTACK_DAMAGE, elder ? 6 : 4)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.KNOCKBACK_RESISTANCE, elder ? 0.8 : 0.3)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected void addMovementGoals() {
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
    }

    @Override
    protected void addTargetGoals() {
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                p -> !p.isCrouching()));
    }

    @Override
    protected List<Move> moves() {
        List<Move> list = new ArrayList<>();
        list.add(new Move(90, 3, 18, false, this::emerge));
        list.add(new Move(28, 0, 7, true, this::sandSpit));
        if (isElder()) {
            list.add(new Move(70, 0, 9, false, this::sinkhole));
            list.add(new Move(36, 0, 10, false, this::echo));
        }
        return list;
    }

    public boolean isBurrowed() {
        return getMove() == 1;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Bajo tierra no se le puede golpear.
        return !isBurrowed() && super.hurt(source, amount);
    }

    private BlockParticleOption sand() {
        return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
    }

    private void emerge(int t, LivingEntity target) {
        if (t == 0) {
            arrived = -1;
            playSound(SoundEvents.SAND_BREAK, 2.0F, 0.5F);
        }
        particles(sand(), position(), 6, 0.5);
        if (arrived < 0) {
            if (t % 5 == 0) {
                getNavigation().moveTo(target, 1.9);
            }
            if (t > 8 && (distanceTo(target) < 2.2 || t >= 60)) {
                arrived = t;
                getNavigation().stop();
                playSound(SoundEvents.WARDEN_HEARTBEAT, 2.0F, 1.2F);
            }
            return;
        }
        // Aviso: aro donde va a brotar.
        if (t < arrived + 16) {
            ring(ParticleTypes.CRIT, position(), 2.4);
        } else if (t == arrived + 16) {
            setMove(IDLE);
            for (LivingEntity victim : victims(position(), 2.6)) {
                if (strike(victim, 6)) {
                    victim.setDeltaMovement(victim.getDeltaMovement().add(0, 0.8, 0));
                    victim.hurtMarked = true;
                }
            }
            particles(sand(), position(), 60, 1.2);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.4F);
        }
    }

    private void sandSpit(int t, LivingEntity target) {
        if (t == 0) {
            aim = target.position();
            playSound(SoundEvents.SAND_PLACE, 2.0F, 0.6F);
        }
        getLookControl().setLookAt(aim.x, aim.y + 1, aim.z);
        Vec3 dir = aim.subtract(position()).multiply(1, 0, 1).normalize();
        if (t >= 16 && t < 26) {
            for (int i = 1; i <= 7; i++) {
                particles(sand(), position().add(dir.scale(i)).add(0, 0.8, 0), 5, i * 0.12);
            }
        }
        if (t == 18) {
            for (LivingEntity victim : victims(position(), 7.5)) {
                Vec3 to = victim.position().subtract(position()).multiply(1, 0, 1).normalize();
                if (to.dot(dir) > 0.8 && strike(victim, 3)) {
                    victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50), this);
                }
            }
        }
    }

    private void sinkhole(int t, LivingEntity target) {
        if (t == 0) {
            playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.6F);
        }
        ring(sand(), position(), 9.0 - (t % 15) * 0.5);
        if (t > 14) {
            for (LivingEntity victim : victims(position(), 9)) {
                Vec3 pull = position().subtract(victim.position()).multiply(1, 0, 1).normalize().scale(0.07);
                victim.setDeltaMovement(victim.getDeltaMovement().add(pull));
                victim.hurtMarked = true;
                if (t % 20 == 0) {
                    strike(victim, 2);
                }
            }
        }
        if (t == 68) {
            victims(position(), 3.2).forEach(v -> strike(v, 6));
            playSound(SoundEvents.PHANTOM_BITE, 2.0F, 0.5F);
        }
    }

    private void echo(int t, LivingEntity target) {
        if (t == 0) {
            playSound(SoundEvents.BELL_RESONATE, 2.0F, 0.5F);
        }
        if (t < 14) {
            particles(ParticleTypes.ENCHANT, position().add(0, 1.5, 0), 12, 0.8);
            return;
        }
        double radius = (t - 14) * 0.5 + 1.0;
        ring(ParticleTypes.SOUL_FIRE_FLAME, position(), radius);
        // La onda recorre el suelo: se salta por encima.
        for (LivingEntity victim : victims(position(), radius + 0.5)) {
            if (victim.position().distanceTo(position()) > radius - 0.5 && hasGroundBelow(victim)) {
                strike(victim, 5);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && getTarget() instanceof Player player) {
            silence = player.isCrouching() && distanceTo(player) > 3 ? silence + 1 : 0;
            if (silence > 40) {
                setTarget(null);
                silence = 0;
            }
        }
    }
}
