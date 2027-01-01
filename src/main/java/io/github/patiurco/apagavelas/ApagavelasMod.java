package io.github.patiurco.apagavelas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.entity.ai.attributes.Attributes;

@Mod(ApagavelasMod.MODID)
public class ApagavelasMod {
    public static final String MODID = "apagavelas";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Apagavelas>> APAGAVELAS =
            ENTITIES.register("apagavelas", () -> EntityType.Builder.of(Apagavelas::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.7F)
                    .eyeHeight(1.4F)
                    .clientTrackingRange(8)
                    .build("apagavelas"));

    public static final DeferredItem<Item> SPAWN_EGG = ITEMS.register("apagavelas_spawn_egg",
            () -> new DeferredSpawnEggItem(APAGAVELAS, 0x2B2533, 0xF2B44C, new Item.Properties()));

    public static final DeferredHolder<EntityType<?>, EntityType<Cerero>> CERERO =
            ENTITIES.register("cerero", () -> EntityType.Builder.of(Cerero::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.3F)
                    .eyeHeight(1.9F)
                    .clientTrackingRange(8)
                    .build("cerero"));

    public static final DeferredHolder<EntityType<?>, EntityType<WaxBlob>> WAX_BLOB =
            ENTITIES.register("wax_blob", () -> EntityType.Builder.<WaxBlob>of(WaxBlob::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("wax_blob"));

    public static final DeferredHolder<EntityType<?>, EntityType<VigilCandle>> VIGIL_CANDLE =
            ENTITIES.register("vigil_candle", () -> EntityType.Builder.<VigilCandle>of(VigilCandle::new, MobCategory.MISC)
                    .sized(0.5F, 0.8F)
                    .clientTrackingRange(6)
                    .build("vigil_candle"));

    public static final DeferredItem<Item> CERERO_EGG = ITEMS.register("cerero_spawn_egg",
            () -> new DeferredSpawnEggItem(CERERO, 0x17111F, 0x55E0EA, new Item.Properties()));

    public ApagavelasMod(IEventBus modBus) {
        io.github.patiurco.apagavelas.beast.ApagavelasBeasts.register(modBus);
        io.github.patiurco.apagavelas.fx.Fx.register(modBus);
        io.github.patiurco.apagavelas.dodge.Dodge.register(modBus);
        NeoForge.EVENT_BUS.addListener(this::keepSwallowed);
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(this::attributes);
        modBus.addListener(this::spawnPlacements);
        modBus.addListener(this::creativeTab);
        NeoForge.EVENT_BUS.addListener(this::armorPiercing);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(APAGAVELAS.get(), Apagavelas.createAttributes().build());
        event.put(CERERO.get(), Cerero.createCereroAttributes().build());
    }

    private void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(APAGAVELAS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ApagavelasMod::apprenticeSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CERERO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ApagavelasMod::cereroSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** El Aprendiz: de noche y a cielo abierto. */
    private static boolean apprenticeSpawnRules(EntityType<Apagavelas> type, ServerLevelAccessor level,
                                                MobSpawnType reason, BlockPos pos, RandomSource random) {
        boolean place = MobSpawnType.isSpawner(reason) || (level.getLevel().isNight() && level.canSeeSky(pos));
        return place && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    /** El Cerero: solo en las profundidades, por debajo de Y=0. */
    private static boolean cereroSpawnRules(EntityType<Cerero> type, ServerLevelAccessor level,
                                            MobSpawnType reason, BlockPos pos, RandomSource random) {
        boolean place = MobSpawnType.isSpawner(reason) || (pos.getY() < 0 && !level.canSeeSky(pos));
        return place && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SPAWN_EGG.get());
            event.accept(CERERO_EGG.get());
        }
    }

    /** Nadie sale del gusano agachándose. */
    private void keepSwallowed(net.neoforged.neoforge.event.entity.EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof io.github.patiurco.apagavelas.beast.Worm worm
                && worm.holds(event.getEntityMounting())) {
            event.setCanceled(true);
        }
    }

    /** La dureza de armadura del objetivo hace que parte de la armadura sea ignorada. */
    private void armorPiercing(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Apagavelas
                || event.getSource().getEntity() instanceof io.github.patiurco.apagavelas.beast.Beast) {
            float pierce = Apagavelas.piercingFor(event.getEntity().getAttributeValue(Attributes.ARMOR_TOUGHNESS));
            event.addReductionModifier(DamageContainer.Reduction.ARMOR,
                    (container, reduction) -> reduction * (1.0F - pierce));
        }
    }
}
