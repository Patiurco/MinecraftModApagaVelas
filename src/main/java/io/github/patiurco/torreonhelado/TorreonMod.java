package io.github.patiurco.torreonhelado;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TorreonMod.ID)
public class TorreonMod {
    public static final String ID = "torreonhelado";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ID);

    public static final DeferredBlock<IcicleBlock> ICICLE = BLOCKS.register("carambano",
            () -> new IcicleBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.GLASS)
                    .noOcclusion().pushReaction(PushReaction.DESTROY)));

    public static final DeferredHolder<EntityType<?>, EntityType<Iceologer>> ICEOLOGER =
            ENTITIES.register("iceologer", () -> EntityType.Builder.of(Iceologer::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("iceologer"));
    public static final DeferredHolder<EntityType<?>, EntityType<IceGolem>> ICE_GOLEM =
            ENTITIES.register("golem_helado", () -> EntityType.Builder.of(IceGolem::new, MobCategory.MISC)
                    .sized(0.7F, 1.9F).clientTrackingRange(8).build("golem_helado"));
    public static final DeferredHolder<EntityType<?>, EntityType<IceBall>> ICE_BALL =
            ENTITIES.register("bola_de_hielo", () -> EntityType.Builder.<IceBall>of(IceBall::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F).clientTrackingRange(6).updateInterval(5).build("bola_de_hielo"));
    public static final DeferredHolder<EntityType<?>, EntityType<FallingIcicle>> FALLING_ICICLE =
            ENTITIES.register("carambano_cayendo", () -> EntityType.Builder.<FallingIcicle>of(FallingIcicle::new,
                    MobCategory.MISC).sized(0.5F, 0.9F).clientTrackingRange(6).updateInterval(2).build("carambano_cayendo"));
    public static final DeferredHolder<EntityType<?>, EntityType<IceCloud>> ICE_CLOUD =
            ENTITIES.register("nube_helada", () -> EntityType.Builder.<IceCloud>of(IceCloud::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(2).build("nube_helada"));

    public static final DeferredItem<Item> ICICLE_ITEM = ITEMS.register("carambano",
            () -> new net.minecraft.world.item.BlockItem(ICICLE.get(), new Item.Properties()));
    public static final DeferredItem<IceBallItem> ICE_BALL_ITEM = ITEMS.register("bola_de_hielo",
            () -> new IceBallItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<IceStaffItem> ICE_STAFF = ITEMS.register("baculo_de_hielo",
            () -> new IceStaffItem(new Item.Properties().durability(250).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<Item> ICEOLOGER_EGG = ITEMS.register("iceologer_spawn_egg",
            () -> new DeferredSpawnEggItem(ICEOLOGER, 0x959B9B, 0x2B4C8C, new Item.Properties()));
    public static final DeferredItem<Item> GOLEM_EGG = ITEMS.register("golem_helado_spawn_egg",
            () -> new DeferredSpawnEggItem(ICE_GOLEM, 0xEAF4F8, 0x6FA8DC, new Item.Properties()));

    public static final Holder<MobEffect> FREEZING = EFFECTS.register("congelacion", FreezingEffect::new);

    public static final DeferredHolder<Feature<?>, IcicleFeature> ICICLE_FEATURE =
            FEATURES.register("carambanos", () -> new IcicleFeature(NoneFeatureConfiguration.CODEC));

    public static final ResourceKey<Enchantment> FROSTBITE = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(ID, "frostbite"));

    public TorreonMod(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        FEATURES.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::tabs);
        NeoForge.EVENT_BUS.addListener(this::frostbite);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(ICEOLOGER.get(), Iceologer.attributes().build());
        event.put(ICE_GOLEM.get(), IceGolem.attributes().build());
    }

    private void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ICEOLOGER_EGG.get());
            event.accept(GOLEM_EGG.get());
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ICE_STAFF.get());
            event.accept(ICE_BALL_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ICICLE_ITEM.get());
        }
    }

    /** Frostbite: lo contrario de Aspecto ígneo, al golpear cuerpo a cuerpo. */
    private void frostbite(LivingDamageEvent.Post event) {
        var source = event.getSource();
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || event.getNewDamage() <= 0) {
            return;
        }
        var enchantment = attacker.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(FROSTBITE);
        int level = EnchantmentHelper.getTagEnchantmentLevel(enchantment, attacker.getMainHandItem());
        if (level > 0) {
            FreezingEffect.freeze(event.getEntity(), 80 * level + 80, attacker);
        }
    }
}
