package io.github.patiurco.apagavelas;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Pruebas automáticas que GitHub ejecuta en un servidor sin gráficos. */
@GameTestHolder(ApagavelasMod.MODID)
@PrefixGameTestTemplate(false)
public class ApagavelasTests {
    @GameTest(template = "empty")
    public static void spawnsWithExpectedStats(GameTestHelper helper) {
        Apagavelas mob = helper.spawn(ApagavelasMod.APAGAVELAS.get(), new BlockPos(2, 2, 2));
        helper.assertTrue(mob.getMaxHealth() == 28.0F, "La vida no es 28");
        helper.assertTrue(Apagavelas.piercingFor(8.0) > Apagavelas.piercingFor(0.0), "Penetracion incorrecta");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void snuffsTorches(GameTestHelper helper) {
        BlockPos torch = new BlockPos(5, 2, 5);
        for (int x = 0; x < 7; x++) {
            for (int z = 0; z < 7; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        helper.setBlock(torch, Blocks.TORCH);
        helper.spawn(ApagavelasMod.APAGAVELAS.get(), new BlockPos(2, 2, 2));
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.AIR, torch));
    }
}
