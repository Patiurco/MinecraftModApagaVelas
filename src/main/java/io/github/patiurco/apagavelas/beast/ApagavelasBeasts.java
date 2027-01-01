package io.github.patiurco.apagavelas.beast;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registro de las criaturas nuevas (generado). */
public final class ApagavelasBeasts {
    private static final String ID = "apagavelas";
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Worm>> WORM =
            ENTITIES.register("gusano", () -> EntityType.Builder.<Worm>of(Worm::new, MobCategory.MONSTER)
                    .sized(1.00F, 1.30F).clientTrackingRange(8).build("gusano"));
    public static final DeferredItem<Item> WORM_EGG = ITEMS.register("gusano_spawn_egg", () -> new DeferredSpawnEggItem(
            WORM, 0xb28e5c, 0x46beb4, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Worm>> WORM_ELDER =
            ENTITIES.register("gusano_mayor", () -> EntityType.Builder.<Worm>of(Worm::new, MobCategory.MONSTER)
                    .sized(1.35F, 1.76F).clientTrackingRange(8).build("gusano_mayor"));
    public static final DeferredItem<Item> WORM_ELDER_EGG = ITEMS.register("gusano_mayor_spawn_egg", () -> new DeferredSpawnEggItem(
            WORM_ELDER, 0x1a1024, 0xe8b840, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Moth>> MOTH =
            ENTITIES.register("polilla", () -> EntityType.Builder.<Moth>of(Moth::new, MobCategory.MONSTER)
                    .sized(0.90F, 0.80F).clientTrackingRange(8).build("polilla"));
    public static final DeferredItem<Item> MOTH_EGG = ITEMS.register("polilla_spawn_egg", () -> new DeferredSpawnEggItem(
            MOTH, 0x70648a, 0xbe78ff, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Moth>> MOTH_ELDER =
            ENTITIES.register("polilla_mayor", () -> EntityType.Builder.<Moth>of(Moth::new, MobCategory.MONSTER)
                    .sized(1.22F, 1.08F).clientTrackingRange(8).build("polilla_mayor"));
    public static final DeferredItem<Item> MOTH_ELDER_EGG = ITEMS.register("polilla_mayor_spawn_egg", () -> new DeferredSpawnEggItem(
            MOTH_ELDER, 0x1a1024, 0xe8b840, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Toad>> TOAD =
            ENTITIES.register("sapo", () -> EntityType.Builder.<Toad>of(Toad::new, MobCategory.MONSTER)
                    .sized(1.20F, 0.90F).clientTrackingRange(8).build("sapo"));
    public static final DeferredItem<Item> TOAD_EGG = ITEMS.register("sapo_spawn_egg", () -> new DeferredSpawnEggItem(
            TOAD, 0x54703e, 0xffe65a, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Toad>> TOAD_ELDER =
            ENTITIES.register("sapo_mayor", () -> EntityType.Builder.<Toad>of(Toad::new, MobCategory.MONSTER)
                    .sized(1.62F, 1.22F).clientTrackingRange(8).build("sapo_mayor"));
    public static final DeferredItem<Item> TOAD_ELDER_EGG = ITEMS.register("sapo_mayor_spawn_egg", () -> new DeferredSpawnEggItem(
            TOAD_ELDER, 0x1a1024, 0xe8b840, new Item.Properties()));

    public static final DeferredHolder<EntityType<?>, EntityType<Broodling>> BROODLING =
            ENTITIES.register("arana_cria", () -> EntityType.Builder.<Broodling>of(Broodling::new, MobCategory.MONSTER)
                    .sized(0.5F, 0.4F).clientTrackingRange(8).build("arana_cria"));
    public static final DeferredHolder<EntityType<?>, EntityType<FlungItem>> FLUNG_ITEM =
            ENTITIES.register("objeto_lanzado", () -> EntityType.Builder.<FlungItem>of(FlungItem::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F).clientTrackingRange(6).updateInterval(2).build("objeto_lanzado"));
    public static final DeferredHolder<EntityType<?>, EntityType<Weaver>> WEAVER =
            ENTITIES.register("arana", () -> EntityType.Builder.<Weaver>of(Weaver::new, MobCategory.MONSTER)
                    .sized(1.3F, 0.8F).clientTrackingRange(8).build("arana"));
    public static final DeferredItem<Item> WEAVER_EGG = ITEMS.register("arana_spawn_egg", () -> new DeferredSpawnEggItem(
            WEAVER, 0x2E2838, 0xBE3C5A, new Item.Properties()));
    public static final DeferredHolder<EntityType<?>, EntityType<Weaver>> WEAVER_ELDER =
            ENTITIES.register("arana_mayor", () -> EntityType.Builder.<Weaver>of(Weaver::new, MobCategory.MONSTER)
                    .sized(2.6F, 1.7F).clientTrackingRange(8).build("arana_mayor"));
    public static final DeferredItem<Item> WEAVER_ELDER_EGG = ITEMS.register("arana_mayor_spawn_egg", () -> new DeferredSpawnEggItem(
            WEAVER_ELDER, 0x1E1224, 0x64FFE6, new Item.Properties()));

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(ApagavelasBeasts::attributes);
        bus.addListener(ApagavelasBeasts::placements);
        bus.addListener(ApagavelasBeasts::tab);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(WEAVER.get(), Weaver.attributes(false).build());
        event.put(WEAVER_ELDER.get(), Weaver.attributes(true).build());
        event.put(BROODLING.get(), Broodling.attributes().build());
        event.put(WORM.get(), Worm.attributes(false).build());
        event.put(WORM_ELDER.get(), Worm.attributes(true).build());
        event.put(MOTH.get(), Moth.attributes(false).build());
        event.put(MOTH_ELDER.get(), Moth.attributes(true).build());
        event.put(TOAD.get(), Toad.attributes(false).build());
        event.put(TOAD_ELDER.get(), Toad.attributes(true).build());
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        place(event, WEAVER.get(), "arana", false);
        place(event, WEAVER_ELDER.get(), "arana", false);
        place(event, WORM.get(), "gusano", true);
        place(event, WORM_ELDER.get(), "gusano", true);
        place(event, MOTH.get(), "polilla", false);
        place(event, MOTH_ELDER.get(), "polilla", false);
        place(event, TOAD.get(), "sapo", false);
        place(event, TOAD_ELDER.get(), "sapo", false);
    }

    private static void tab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(WEAVER_EGG.get());
            event.accept(WEAVER_ELDER_EGG.get());
            event.accept(WORM_EGG.get());
            event.accept(WORM_ELDER_EGG.get());
            event.accept(MOTH_EGG.get());
            event.accept(MOTH_ELDER_EGG.get());
            event.accept(TOAD_EGG.get());
            event.accept(TOAD_ELDER_EGG.get());
        }
    }

    /** De noche en sus biomas; el gusano además vive en cuevas bajo Y=40. */
    private static <T extends Monster> void place(RegisterSpawnPlacementsEvent event, EntityType<T> type,
                                                  String tag, boolean caves) {
        event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (EntityType<T> t, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) -> {
                    boolean sky = level.canSeeSky(pos);
                    boolean surface = sky && level.getLevel().isNight() && level.getBiome(pos).is(
                            TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(ID, tag)));
                    boolean cave = caves && !sky && pos.getY() < 40;
                    return (MobSpawnType.isSpawner(reason) || surface || cave)
                            && Monster.checkMonsterSpawnRules(t, level, reason, pos, random);
                },
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
