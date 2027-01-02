package io.github.patiurco.torreonhelado;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Racimos de carámbanos en los techos de cuevas bajo biomas helados. */
public class IcicleFeature extends Feature<NoneFeatureConfiguration> {
    public IcicleFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        var random = context.random();
        boolean placed = false;
        for (int i = 0; i < 40; i++) {
            BlockPos.MutableBlockPos pos = context.origin().offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4).mutable();
            for (int up = 0; up < 8; up++, pos.move(0, 1, 0)) {
                var state = TorreonMod.ICICLE.get().defaultBlockState();
                if (level.isEmptyBlock(pos) && !level.canSeeSky(pos) && state.canSurvive(level, pos)) {
                    level.setBlock(pos, state, 2);
                    placed = true;
                    break;
                }
            }
        }
        return placed;
    }
}
