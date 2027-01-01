package io.github.patiurco.apagavelas;

import io.github.patiurco.apagavelas.beast.ApagavelasBeasts;
import io.github.patiurco.apagavelas.beast.Beast;
import io.github.patiurco.apagavelas.beast.Toad;
import io.github.patiurco.apagavelas.beast.Worm;
import io.github.patiurco.apagavelas.beast.FlungItem;
import io.github.patiurco.apagavelas.beast.Broodling;
import io.github.patiurco.apagavelas.dodge.Dodge;
import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
        Beast mob = helper.spawn(ApagavelasBeasts.WORM.get(), new BlockPos(6, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM.get(), new BlockPos(6, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(6, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormElderMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(6, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormElderMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove3(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(6, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(2);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: wormElderMove3"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormElderMove4(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM_ELDER.get(), new BlockPos(6, 2, 6));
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

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void weaverMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WEAVER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: weaverMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void weaverMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WEAVER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: weaverMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void weaverElderMove1(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WEAVER_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(0);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: weaverElderMove1"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void weaverElderMove2(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WEAVER_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: weaverElderMove2"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void weaverElderMove3(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WEAVER_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(2);
        });
        helper.runAtTickTime(45, () -> golem.setPos(golem.getX() + 0.1, golem.getY(), golem.getZ()));
        helper.succeedWhen(() -> helper.assertTrue(golem.getHealth() < golem.getMaxHealth(), "Sin daño: weaverElderMove3"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void weaverElderMove4(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WEAVER_ELDER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(3);
        });
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(Broodling.class, mob.getBoundingBox().inflate(8)).size() >= 2, "Sin crías"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void dodgeBlocksCreatureDamage(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawnWithNoFreeWill(ApagavelasBeasts.TOAD.get(), new BlockPos(3, 2, 6));
        Dodge.grant(golem);
        boolean hurt = golem.hurt(golem.damageSources().mobAttack(mob), 10);
        helper.succeedWhen(() -> helper.assertTrue(!hurt && golem.getHealth() == golem.getMaxHealth(), "La esquiva no protegió"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void effectsRest(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        boolean first = Fx.afflict(golem, Fx.SLIME, 20, golem);
        boolean second = Fx.afflict(golem, Fx.SLIME, 20, golem);
        boolean control = Fx.claimControl(golem);
        boolean again = Fx.claimControl(golem);
        helper.succeedWhen(() -> helper.assertTrue(first && !second && control && !again, "Los efectos se encadenan"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void flungItemLands(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        FlungItem flung = new FlungItem(ApagavelasBeasts.FLUNG_ITEM.get(), helper.getLevel());
        flung.launch(new ItemStack(Items.DIAMOND_SWORD), golem.position().add(0, 3, 0), golem.position().add(-3, 0, 0), null);
        helper.getLevel().addFreshEntity(flung);
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, golem.getBoundingBox().inflate(6)).stream().anyMatch(i -> i.getItem().is(Items.DIAMOND_SWORD)), "El objeto no cayó"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void landingIsSafe(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Toad toad = helper.spawnWithNoFreeWill(ApagavelasBeasts.TOAD.get(), new BlockPos(3, 2, 6));
        var spot = toad.findLanding(golem);
        boolean safe = spot.equals(golem.position()) || toad.isSafeSpot(BlockPos.containing(spot));
        helper.succeedWhen(() -> helper.assertTrue(safe, "Destino inseguro"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void wormReleasesWhenStruggled(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.WORM.get(), new BlockPos(6, 2, 6));
        helper.runAtTickTime(10, () -> {
            mob.setTarget(golem);
            mob.forceMove(1);
        });
        helper.onEachTick(() -> {
            if (golem.getVehicle() == mob) {
                ((Worm) mob).struggle(golem, 20);
            }
        });
        helper.succeedWhen(() -> helper.assertTrue(mob.getMove() == Beast.STUNNED && golem.getVehicle() == null, "No lo escupió"));
    }

    @GameTest(template = "empty", timeoutTicks = 300)
    public static void alertBeforeAttacking(GameTestHelper helper) {
        IronGolem golem = setup(helper);
        Beast mob = helper.spawn(ApagavelasBeasts.TOAD.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(5, () -> mob.setTarget(golem));
        helper.succeedWhen(() -> helper.assertTrue(mob.getMove() == Beast.ALERTED, "Sin aviso"));
    }
}
