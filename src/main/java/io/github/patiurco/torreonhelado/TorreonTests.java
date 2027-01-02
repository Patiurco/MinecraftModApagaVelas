package io.github.patiurco.torreonhelado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TorreonMod.ID)
@PrefixGameTestTemplate(false)
public class TorreonTests {
    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 13; x++) {
            for (int z = 0; z < 13; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }

    private static IronGolem dummy(GameTestHelper helper) {
        floor(helper);
        return helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(9, 2, 6));
    }

    private static Iceologer caster(GameTestHelper helper, IronGolem target, int spell) {
        Iceologer mob = helper.spawn(TorreonMod.ICEOLOGER.get(), new BlockPos(3, 2, 6));
        helper.runAtTickTime(5, () -> {
            mob.setTarget(target);
            mob.forceSpell(spell);
        });
        return mob;
    }

    @GameTest(template = "empty", batch = "nube", timeoutTicks = 300)
    public static void cloudIciclesHurt(GameTestHelper helper) {
        IronGolem target = dummy(helper);
        caster(helper, target, Iceologer.CLOUD);
        helper.succeedWhen(() -> helper.assertTrue(target.getHealth() < target.getMaxHealth(), "Sin daño de la nube"));
    }

    @GameTest(template = "empty", batch = "golems", timeoutTicks = 300)
    public static void golemsAreFreedWhenMasterDies(GameTestHelper helper) {
        IronGolem target = dummy(helper);
        Iceologer mob = caster(helper, target, Iceologer.GOLEMS);
        helper.succeedWhen(() -> {
            var golems = helper.getLevel().getEntitiesOfClass(IceGolem.class, mob.getBoundingBox().inflate(8),
                    g -> mob.getUUID().equals(g.master()));
            helper.assertTrue(golems.size() >= 2, "Solo hay " + golems.size() + " gólems");
            helper.assertTrue(golems.get(0).isEvil() && golems.get(0).getMaxHealth() == 16, "Gólem mal configurado");
            mob.kill();
            helper.assertTrue(golems.stream().noneMatch(IceGolem::isEvil), "No quedaron libres");
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void staffBallBringsIciclesDown(GameTestHelper helper) {
        floor(helper);
        for (int x = 4; x <= 8; x++) {
            helper.setBlock(new BlockPos(x, 6, 6), Blocks.STONE);
            helper.setBlock(new BlockPos(x, 5, 6), TorreonMod.ICICLE.get());
        }
        var shooter = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 6));
        helper.runAtTickTime(5, () -> {
            IceBall ball = new IceBall(helper.getLevel(), shooter, true);
            var aim = helper.absoluteVec(new net.minecraft.world.phys.Vec3(6.5, 5.5, 6.5)).subtract(ball.position());
            ball.shoot(aim.x, aim.y, aim.z, 1.5F, 0);
            helper.getLevel().addFreshEntity(ball);
        });
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.AIR, new BlockPos(6, 5, 6)));
    }

    @GameTest(template = "empty")
    public static void longShotsHitHarder(GameTestHelper helper) {
        helper.assertTrue(IceBall.damageFor(true, 25) > IceBall.damageFor(true, 3)
                && IceBall.radiusFor(25) > IceBall.radiusFor(3), "No crece con la distancia");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void freezingHurtsAndFireCancels(GameTestHelper helper) {
        IronGolem target = dummy(helper);
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(3, 2, 3));
        FreezingEffect.freeze(cow, 300, cow);
        FreezingEffect.freeze(target, 300, target);
        target.igniteForSeconds(8);
        helper.succeedWhen(() -> helper.assertTrue(cow.isFullyFrozen() && target.getTicksFrozen() == 0, "Congelación mal"));
    }

    @GameTest(template = "empty", batch = "ovejas", timeoutTicks = 200)
    public static void iceologerTurnsRedSheepBlue(GameTestHelper helper) {
        floor(helper);
        helper.spawn(TorreonMod.ICEOLOGER.get(), new BlockPos(3, 2, 6));
        Sheep sheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new BlockPos(8, 2, 6));
        sheep.setColor(DyeColor.RED);
        helper.succeedWhen(() -> helper.assertTrue(sheep.getColor() == DyeColor.BLUE, "La oveja sigue roja"));
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void iceologerDropsStaff(GameTestHelper helper) {
        floor(helper);
        Iceologer mob = helper.spawnWithNoFreeWill(TorreonMod.ICEOLOGER.get(), new BlockPos(6, 2, 6));
        helper.runAtTickTime(5, mob::kill);
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel()
                .getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(5)).stream()
                .anyMatch(i -> i.getItem().is(TorreonMod.ICE_STAFF.get())), "No soltó el báculo"));
    }

    @GameTest(template = "empty")
    public static void recipeEnchantmentAndStructureLoad(GameTestHelper helper) {
        var level = helper.getLevel();
        CraftingInput input = CraftingInput.of(1, 1, java.util.List.of(new ItemStack(Items.BLUE_ICE)));
        ItemStack result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(result.is(TorreonMod.ICE_BALL_ITEM.get()) && result.getCount() == 4, "Receta mal");
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        helper.assertTrue(!Enchantment.areCompatible(enchantments.getHolderOrThrow(TorreonMod.FROSTBITE),
                enchantments.getHolderOrThrow(Enchantments.FIRE_ASPECT)), "Debe ser incompatible con Aspecto ígneo");
        var id = ResourceLocation.fromNamespaceAndPath(TorreonMod.ID, "torreon_helado");
        helper.assertTrue(level.registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(id), "Falta la estructura");
        var template = level.getStructureManager().get(id).orElseThrow();
        Vec3i size = template.getSize();
        helper.assertTrue(size.getX() == 23 && size.getZ() == 23, "Plantilla mal");
        helper.succeed();
    }

    /** Coloca la plantilla real y comprueba habitante, cofres y techo. */
    @GameTest(template = "empty", batch = "torreon", timeoutTicks = 100)
    public static void keepPlacesWithBossAndIcicles(GameTestHelper helper) {
        var level = helper.getLevel();
        var template = level.getStructureManager().get(
                ResourceLocation.fromNamespaceAndPath(TorreonMod.ID, "torreon_helado")).orElseThrow();
        BlockPos origin = helper.absolutePos(new BlockPos(0, 40, 0));
        var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings();
        template.placeInWorld(level, origin, origin, settings, level.random, 2);
        helper.runAfterDelay(20, () -> {
            var box = new net.minecraft.world.phys.AABB(origin.getX(), origin.getY(), origin.getZ(),
                    origin.getX() + 23, origin.getY() + 20, origin.getZ() + 23);
            helper.assertTrue(!level.getEntitiesOfClass(Iceologer.class, box).isEmpty(), "Sin Iceologer");
            int icicles = 0;
            int chests = 0;
            for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(22, 19, 22))) {
                icicles += level.getBlockState(pos).is(TorreonMod.ICICLE.get()) ? 1 : 0;
                chests += level.getBlockState(pos).is(Blocks.CHEST) ? 1 : 0;
            }
            helper.assertTrue(icicles > 100 && chests == 2, "Techo o cofres mal: " + icicles + "/" + chests);
            level.getEntitiesOfClass(Iceologer.class, box).forEach(net.minecraft.world.entity.Entity::discard);
            helper.succeed();
        });
    }
}
