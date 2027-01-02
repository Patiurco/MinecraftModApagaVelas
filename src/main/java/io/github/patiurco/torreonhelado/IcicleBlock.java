package io.github.patiurco.torreonhelado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Carámbano colgante. Si pierde su techo o le dan con una bola de hielo, cae. */
public class IcicleBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(4, 2, 4, 12, 16, 12);

    public IcicleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP && !canSurvive(state, level, pos)) {
            level.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            drop(level, pos, 0, null);
        }
    }

    /** Convierte el bloque en un carámbano que cae tras temblar unos ticks. */
    public static void drop(ServerLevel level, BlockPos pos, int delay, java.util.UUID owner) {
        if (!level.getBlockState(pos).is(TorreonMod.ICICLE.get())) {
            return;
        }
        level.removeBlock(pos, false);
        FallingIcicle.spawn(level, pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, delay, 6.0F, owner);
    }

    /** Hace llover todos los carámbanos dentro del radio (en horizontal). */
    public static int shatterAround(ServerLevel level, BlockPos center, int radius, java.util.UUID owner) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -4, -radius), center.offset(radius, 4, radius))) {
            double dx = pos.getX() - center.getX();
            double dz = pos.getZ() - center.getZ();
            if (dx * dx + dz * dz <= radius * radius && level.getBlockState(pos).is(TorreonMod.ICICLE.get())) {
                drop(level, pos.immutable(), 10 + level.random.nextInt(8), owner);
                count++;
            }
        }
        return count;
    }
}
