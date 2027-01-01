package io.github.patiurco.apagavelas.beast;

import java.util.List;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Cría de tejedora: pequeña, frágil y efímera. */
public class Broodling extends SpiderKin {
    public Broodling(EntityType<? extends Broodling> type, Level level) {
        super(type, level);
        this.xpReward = 1;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 6)
                .add(Attributes.ATTACK_DAMAGE, 2)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    protected List<Move> moves() {
        return List.of();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && tickCount > 600) {
            discard();
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }
}
