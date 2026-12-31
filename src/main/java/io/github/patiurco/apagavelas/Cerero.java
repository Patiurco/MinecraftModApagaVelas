package io.github.patiurco.apagavelas;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** El maestro cerero: más grande, más duro y con cuatro ataques. */
public class Cerero extends Apagavelas {
    public Cerero(EntityType<? extends Cerero> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createCereroAttributes() {
        return Apagavelas.createAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 28.0);
    }

    @Override
    public boolean isElder() {
        return true;
    }

    @Override
    public float leapDamage() {
        return 8.0F;
    }

    @Override
    protected int stunDuration() {
        return 40;
    }

    @Override
    public float getVoicePitch() {
        return 0.4F;
    }
}
