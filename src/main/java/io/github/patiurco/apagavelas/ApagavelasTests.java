package io.github.patiurco.apagavelas;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Pruebas automáticas que GitHub ejecuta en un servidor sin gráficos. */
@GameTestHolder(ApagavelasMod.MODID)
@PrefixGameTestTemplate(false)
public class ApagavelasTests {
    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 13; x++) {
            for (int z = 0; z < 13; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }

    @GameTest(template = "empty")
    public static void expectedStats(GameTestHelper helper) {
        floor(helper);
        Apagavelas apprentice = helper.spawn(ApagavelasMod.APAGAVELAS.get(), new BlockPos(2, 2, 2));
        Cerero cerero = helper.spawn(ApagavelasMod.CERERO.get(), new BlockPos(8, 2, 8));
        helper.assertTrue(apprentice.getMaxHealth() == 28.0F, "La vida del Aprendiz no es 28");
        helper.assertTrue(cerero.getMaxHealth() == 60.0F, "La vida del Cerero no es 60");
        helper.succeed();
    }

    /** Arranca dos antorchas y sigue vivo después (aquí estaba el cuelgue). */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void snuffsTorches(GameTestHelper helper) {
        floor(helper);
        BlockPos first = new BlockPos(5, 2, 5);
        BlockPos second = new BlockPos(7, 2, 4);
        helper.setBlock(first, Blocks.TORCH);
        helper.setBlock(second, Blocks.TORCH);
        helper.spawn(ApagavelasMod.APAGAVELAS.get(), new BlockPos(2, 2, 2));
        helper.runAtTickTime(300, () -> {
            helper.assertBlockPresent(Blocks.AIR, first);
            helper.assertBlockPresent(Blocks.AIR, second);
            helper.succeed();
        });
    }

    private static void attack(GameTestHelper helper, EntityType<? extends Apagavelas> type, AttackGoal.Attack attack) {
        floor(helper);
        IronGolem golem = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(9, 2, 6));
        Apagavelas mob = helper.spawn(type, new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceAttack(attack);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: " + attack));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void apprenticeLeap(GameTestHelper helper) {
        attack(helper, ApagavelasMod.APAGAVELAS.get(), AttackGoal.Attack.LEAP);
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void apprenticeWax(GameTestHelper helper) {
        attack(helper, ApagavelasMod.APAGAVELAS.get(), AttackGoal.Attack.WAX);
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void cereroLeap(GameTestHelper helper) {
        attack(helper, ApagavelasMod.CERERO.get(), AttackGoal.Attack.LEAP);
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void cereroRain(GameTestHelper helper) {
        attack(helper, ApagavelasMod.CERERO.get(), AttackGoal.Attack.WAX);
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void cereroVigil(GameTestHelper helper) {
        attack(helper, ApagavelasMod.CERERO.get(), AttackGoal.Attack.VIGIL);
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void cereroBlackout(GameTestHelper helper) {
        attack(helper, ApagavelasMod.CERERO.get(), AttackGoal.Attack.BLACKOUT);
    }
}
