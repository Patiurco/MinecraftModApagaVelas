package io.github.patiurco.torreonhelado;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Usa la congelación de vanilla: el cuero la evita y estar en llamas la quita.
 */
public class FreezingEffect extends MobEffect {
    public FreezingEffect() {
        super(MobEffectCategory.HARMFUL, 0x9FDBFF);
    }

    public static void freeze(LivingEntity victim, int ticks, Entity source) {
        if (victim.canFreeze() && !victim.isOnFire()) {
            victim.addEffect(new MobEffectInstance(TorreonMod.FREEZING, ticks), source);
            victim.setTicksFrozen(Math.min(victim.getTicksRequiredToFreeze() + 20, victim.getTicksFrozen() + 60));
        }
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.isOnFire() || !entity.canFreeze()) {
            entity.setTicksFrozen(0);
            return false;
        }
        // Vanilla descongela 2 por tick; sumamos 6 para que avance.
        entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 20, entity.getTicksFrozen() + 6));
        return true;
    }
}
