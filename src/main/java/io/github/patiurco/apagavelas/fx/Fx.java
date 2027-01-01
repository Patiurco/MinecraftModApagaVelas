package io.github.patiurco.apagavelas.fx;

import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Efectos y partículas propios, con enfriamiento para que nunca se encadenen. */
public final class Fx {
    private static final String ID = "apagavelas";
    /** Descanso tras terminar un efecto antes de poder recibirlo otra vez (10 s). */
    private static final int REST = 200;
    /** Descanso común entre controles fuertes: atrapar, tragar, atar, robar (12 s). */
    private static final int CONTROL_REST = 240;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);
    private static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, ID);

    public static final Holder<MobEffect> SILT = effect("arena_en_los_ojos", 0xC9A45C);
    public static final Holder<MobEffect> SLIME = effect("babas", 0x6FBF6A, e -> e
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("babas_paso"), -0.2, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, id("babas_salto"), -0.35, Operation.ADD_MULTIPLIED_TOTAL));
    public static final Holder<MobEffect> CORROSION = effect("bilis_corrosiva", 0x9ADB3A, e -> e
            .addAttributeModifier(Attributes.ARMOR, id("bilis"), -4.0, Operation.ADD_VALUE));
    public static final Holder<MobEffect> DREAD = effect("presagio", 0x49D6B5, e -> e
            .addAttributeModifier(Attributes.ATTACK_DAMAGE, id("presagio"), -0.25, Operation.ADD_MULTIPLIED_TOTAL));
    public static final Holder<MobEffect> GRIEF = effect("polvo_de_luto", 0x8A4FD0);
    public static final Holder<MobEffect> SILK = effect("seda_ritual", 0xD8D4E8, e -> e
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("seda"), -0.3, Operation.ADD_MULTIPLIED_TOTAL));
    public static final Holder<MobEffect> ROOTED = effect("atrapado", 0xB03060, e -> e
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("atrapado_paso"), -0.9, Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, id("atrapado_salto"), -1.0, Operation.ADD_MULTIPLIED_TOTAL));
    public static final Holder<MobEffect> WAX = effect("cera_caliente", 0xF2B44C, e -> e
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("cera"), -0.25, Operation.ADD_MULTIPLIED_TOTAL));

    public static final Supplier<SimpleParticleType> RUNE = particle("runa");
    public static final Supplier<SimpleParticleType> DUST = particle("polvo");
    public static final Supplier<SimpleParticleType> THREAD = particle("seda");
    public static final Supplier<SimpleParticleType> GLOB = particle("baba");
    public static final Supplier<SimpleParticleType> SAND = particle("arena");
    public static final Supplier<SimpleParticleType> ALERT = particle("alerta");

    private Fx() {
    }

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
        PARTICLES.register(bus);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    private static Holder<MobEffect> effect(String name, int color) {
        return effect(name, color, e -> e);
    }

    private static Holder<MobEffect> effect(String name, int color, java.util.function.UnaryOperator<MobEffect> setup) {
        DeferredHolder<MobEffect, MobEffect> holder = EFFECTS.register(name, () -> setup.apply(new Curse(color)));
        return holder;
    }

    private static Supplier<SimpleParticleType> particle(String name) {
        return PARTICLES.register(name, () -> new SimpleParticleType(false));
    }

    private static class Curse extends MobEffect {
        Curse(int color) {
            super(MobEffectCategory.HARMFUL, color);
        }
    }

    /** Aplica el efecto solo si la víctima ya descansó de él. */
    public static boolean afflict(LivingEntity victim, Holder<MobEffect> effect, int duration, Entity source) {
        String key = "apaga_fx_" + effect.getRegisteredName();
        long now = victim.level().getGameTime();
        if (now < victim.getPersistentData().getLong(key)) {
            return false;
        }
        victim.getPersistentData().putLong(key, now + duration + REST);
        return victim.addEffect(new MobEffectInstance(effect, duration), source);
    }

    /** Reserva el turno de control fuerte; falso si la víctima acaba de sufrir uno. */
    public static boolean claimControl(LivingEntity victim) {
        long now = victim.level().getGameTime();
        if (now < victim.getPersistentData().getLong("apaga_control")) {
            return false;
        }
        victim.getPersistentData().putLong("apaga_control", now + CONTROL_REST);
        return true;
    }
}
