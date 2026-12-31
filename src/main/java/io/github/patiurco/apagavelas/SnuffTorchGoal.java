package io.github.patiurco.apagavelas;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Busca antorchas cercanas y las arranca. Respeta la regla mobGriefing. */
public class SnuffTorchGoal extends Goal {
    private final Apagavelas mob;
    private BlockPos torch;
    private int nextSearch;
    private int timeLeft;

    public SnuffTorchGoal(Apagavelas mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean playerIsClose() {
        LivingEntity target = mob.getTarget();
        return target != null && mob.distanceToSqr(target) < 36.0;
    }

    private boolean isTorch(BlockPos pos) {
        BlockState state = mob.level().getBlockState(pos);
        return state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)
                || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH);
    }

    @Override
    public boolean canUse() {
        if (mob.tickCount < nextSearch || playerIsClose() || !EventHooks.canEntityGrief(mob.level(), mob)) {
            return false;
        }
        nextSearch = mob.tickCount + 30;
        torch = BlockPos.findClosestMatch(mob.blockPosition(), 8, 4, this::isTorch).orElse(null);
        return torch != null;
    }

    @Override
    public boolean canContinueToUse() {
        return torch != null && timeLeft > 0 && !playerIsClose() && isTorch(torch);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        timeLeft = 160;
    }

    @Override
    public void tick() {
        if (torch == null) {
            return; // ya arrancada: el objetivo se detiene en el siguiente ciclo
        }
        timeLeft--;
        Vec3 center = Vec3.atCenterOf(torch);
        mob.getLookControl().setLookAt(center.x, center.y, center.z);
        if (mob.position().distanceToSqr(center) < 4.0 || mob.getEyePosition().distanceToSqr(center) < 4.0) {
            boolean soul = mob.level().getBlockState(torch).is(Blocks.SOUL_TORCH)
                    || mob.level().getBlockState(torch).is(Blocks.SOUL_WALL_TORCH);
            if (mob.level().destroyBlock(torch, false, mob)) {
                mob.stealTorch(soul);
                mob.playSound(SoundEvents.CANDLE_EXTINGUISH, 1.0F, 1.0F);
            }
            torch = null;
        } else if (timeLeft % 20 == 0 || mob.getNavigation().isDone()) {
            mob.getNavigation().moveTo(center.x, torch.getY(), center.z, 1.0);
        }
    }

    @Override
    public void stop() {
        torch = null;
        mob.getNavigation().stop();
    }
}
