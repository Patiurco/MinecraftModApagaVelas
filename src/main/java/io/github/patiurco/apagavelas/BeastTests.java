package io.github.patiurco.apagavelas;

import io.github.patiurco.apagavelas.beast.ApagavelasBeasts;
import io.github.patiurco.apagavelas.beast.Beast;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Ejecuta cada ataque contra un gólem inmóvil (generado). */
@GameTestHolder(ApagavelasMod.MODID)
@PrefixGameTestTemplate(false)
public class BeastTests {
    private static IronGolem setup(GameTestHelper helper) {
        for (int x = 0; x < 13; x++) {
            for (int z = 0; z < 13; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        return helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(9, 2, 6));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormElderMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormElderMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove3(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(2);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormElderMove3"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove4(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(3);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormElderMove4"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void mothMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.MOTH.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: mothMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void mothMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.MOTH.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: mothMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void mothElderMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.MOTH_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: mothElderMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void mothElderMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.MOTH_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: mothElderMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void mothElderMove3(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.MOTH_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(2);
        });
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(Beast.class, mob.getBoundingBox().inflate(6)).size() >= 3, "Sin reflejos"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void mothElderMove4(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.MOTH_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(3);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: mothElderMove4"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void toadMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.TOAD.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: toadMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void toadMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.TOAD.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: toadMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void toadElderMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.TOAD_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: toadElderMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void toadElderMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.TOAD_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: toadElderMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void toadElderMove3(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.TOAD_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(2);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: toadElderMove3"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void toadElderMove4(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.TOAD_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(3);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: toadElderMove4"));
    }
}
