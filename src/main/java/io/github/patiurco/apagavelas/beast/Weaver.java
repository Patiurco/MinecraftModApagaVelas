package io.github.patiurco.apagavelas.beast;

import java.util.ArrayList;
import java.util.List;

import io.github.patiurco.apagavelas.dodge.Dodge;
import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Tejedora del Velo: ata a su presa con un hilo y teje sellos en el suelo. */
public class Weaver extends SpiderKin {
    private static final double LEASH = 5.0;

    private static final EntityDataAccessor<Integer> TETHER =
            SynchedEntityData.defineId(Weaver.class, EntityDataSerializers.INT);

    private record Sigil(Vec3 at, int expires) {
    }

    private final List<Sigil> sigils = new ArrayList<>();
    private int tetherTicks;
    private boolean hit;
    private Vec3 aim = Vec3.ZERO;

    public Weaver(EntityType<? extends Weaver> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes(boolean elder) {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, elder ? 110 : 30)
                .add(Attributes.ARMOR, elder ? 10 : 2)
                .add(Attributes.ATTACK_DAMAGE, elder ? 7 : 4)
                .add(Attributes.MOVEMENT_SPEED, elder ? 0.27 : 0.3)
                .add(Attributes.KNOCKBACK_RESISTANCE, elder ? 0.9 : 0.2)
                .add(Attributes.STEP_HEIGHT, elder ? 1.5 : 1.0)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TETHER, -1);
    }

    /** Id de la víctima atada, o -1. */
    public int tethered() {
        return entityData.get(TETHER);
    }

    @Override
    protected List<Move> moves() {
        List<Move> list = new ArrayList<>();
        list.add(new Move(30, 300, 3, 12, true, this::thread));
        list.add(new Move(45, 120, 2, 10, true, this::pounce));
        if (isElder()) {
            list.add(new Move(36, 320, 0, 14, true, this::loom));
            list.add(new Move(40, 500, 0, 16, false, this::brood));
        }
        return list;
    }

    private void thread(int t, LivingEntity target) {
        if (t == 0) {
            playSound(SoundEvents.SPIDER_AMBIENT, 2.0F, 0.5F);
        }
        face(target.position());
        Vec3 line = target.position().add(0, 1, 0).subtract(position().add(0, 1, 0));
        if (t < 16) {
            particles(Fx.THREAD.get(), position().add(0, getBbHeight(), 0), 3, 0.4);
        } else if (t == 20 && hasLineOfSight(target)) {
            for (double d = 0.05; d < 1; d += 0.05) {
                particles(Fx.THREAD.get(), position().add(0, 0.8, 0).add(line.scale(d)), 1, 0.0);
            }
            if (strike(target, 2) && Fx.claimControl(target)) {
                entityData.set(TETHER, target.getId());
                tetherTicks = 100;
                Fx.afflict(target, Fx.SILK, 60, this);
            }
        }
    }

    private void updateTether() {
        int id = tethered();
        if (id < 0) {
            return;
        }
        Entity entity = level().getEntity(id);
        if (!(entity instanceof LivingEntity victim) || !victim.isAlive() || --tetherTicks <= 0
                || getMove() == STUNNED || Dodge.isDodging(victim) || distanceTo(victim) > 20) {
            cut();
            return;
        }
        double distance = distanceTo(victim);
        if (distance > LEASH) {
            Vec3 pull = position().subtract(victim.position()).normalize()
                    .scale(Math.min(0.14, (distance - LEASH) * 0.05));
            victim.setDeltaMovement(victim.getDeltaMovement().add(pull));
            victim.hurtMarked = true;
        }
    }

    private void cut() {
        entityData.set(TETHER, -1);
        playSound(SoundEvents.LEASH_KNOT_BREAK, 1.5F, 1.2F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        // Un golpe cuerpo a cuerpo corta el hilo.
        if (result && !level().isClientSide && tethered() >= 0 && source.isDirect()) {
            cut();
        }
        return result;
    }

    private void pounce(int t, LivingEntity target) {
        if (t == 0) {
            hit = false;
            aim = target.position();
        }
        if (t < 18) {
            face(target.position());
            aim = target.position();
            mark(aim, 1.8);
        } else if (t == 18) {
            Vec3 to = aim.subtract(position());
            setDeltaMovement(to.x * 0.14, 0.65, to.z * 0.14);
            hasImpulse = true;
            playSound(SoundEvents.SPIDER_STEP, 2.0F, 0.5F);
        } else if (!hit && getBoundingBox().inflate(0.7).intersects(target.getBoundingBox())) {
            hit = true;
            if (strike(target, 6)) {
                mark(target);
            }
        }
        if (t > 24 && onGround()) {
            clearMark();
            particles(Fx.THREAD.get(), position(), 30, getBbWidth());
            setMove(IDLE);
        }
        fallDistance = 0;
    }

    /** Sello de la tejedora: al segundo mordisco en 15 s te deja atrapado. */
    private void mark(LivingEntity victim) {
        long now = level().getGameTime();
        if (now < victim.getPersistentData().getLong("apaga_sello") && Fx.claimControl(victim)) {
            Fx.afflict(victim, Fx.ROOTED, 30, this);
            victim.getPersistentData().putLong("apaga_sello", 0);
        } else {
            victim.getPersistentData().putLong("apaga_sello", now + 300);
            particles(Fx.RUNE.get(), victim.position().add(0, 1, 0), 20, 0.5);
        }
    }

    private void loom(int t, LivingEntity target) {
        face(target.position());
        particles(Fx.RUNE.get(), position().add(0, getBbHeight(), 0), 5, 1.0);
        if (t == 0) {
            playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 2.0F, 0.6F);
            sigils.clear();
        }
        if (t == 20) {
            sigils.add(new Sigil(target.position(), tickCount + 240));
            for (int i = 0; i < 3; i++) {
                double angle = i * Math.PI * 2 / 3 + random.nextDouble();
                sigils.add(new Sigil(target.position().add(Math.cos(angle) * 3.5, 0, Math.sin(angle) * 3.5),
                        tickCount + 240));
            }
        }
    }

    private void updateSigils() {
        sigils.removeIf(s -> tickCount > s.expires());
        List<Sigil> used = new ArrayList<>();
        for (Sigil sigil : sigils) {
            if (tickCount % 4 == 0) {
                ring(Fx.RUNE.get(), sigil.at(), 1.2);
                particles(Fx.THREAD.get(), sigil.at(), 2, 0.6);
            }
            for (LivingEntity victim : victims(sigil.at(), 1.2)) {
                if (!Dodge.isDodging(victim) && strike(victim, 3)) {
                    if (Fx.claimControl(victim)) {
                        Fx.afflict(victim, Fx.ROOTED, 30, this);
                    }
                    used.add(sigil);
                    break;
                }
            }
        }
        sigils.removeAll(used);
    }

    private void brood(int t, LivingEntity target) {
        particles(Fx.THREAD.get(), position().add(0, 1, 0), 4, 1.2);
        if (t == 0) {
            playSound(SoundEvents.SNIFFER_EGG_CRACK, 2.0F, 0.6F);
        }
        if (t == 24) {
            int alive = level().getEntitiesOfClass(Broodling.class, getBoundingBox().inflate(16)).size();
            for (int i = alive; i < 4; i++) {
                Broodling child = ApagavelasBeasts.BROODLING.get().create(level());
                if (child == null) {
                    continue;
                }
                child.moveTo(getX() + random.nextDouble() * 2 - 1, getY() + 0.5, getZ() + random.nextDouble() * 2 - 1,
                        getYRot(), 0);
                child.setTarget(target);
                level().addFreshEntity(child);
            }
            playSound(SoundEvents.SNIFFER_EGG_HATCH, 2.0F, 0.6F);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive()) {
            updateTether();
            updateSigils();
        }
    }
}
