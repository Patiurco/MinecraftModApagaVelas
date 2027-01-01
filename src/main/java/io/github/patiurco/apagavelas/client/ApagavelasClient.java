package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.ApagavelasBeasts;
import io.github.patiurco.apagavelas.beast.Broodling;
import io.github.patiurco.apagavelas.beast.Toad;
import io.github.patiurco.apagavelas.beast.Worm;
import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = ApagavelasMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ApagavelasClient {
    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ApagavelasModel.LAYER, ApagavelasModel::createLayer);
        event.registerLayerDefinition(WormModel.LAYER, WormModel::createLayer);
        event.registerLayerDefinition(MothModel.LAYER, MothModel::createLayer);
        event.registerLayerDefinition(ToadModel.LAYER, ToadModel::createLayer);
        event.registerLayerDefinition(SpiderModel.LAYER, SpiderModel::createLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ApagavelasMod.APAGAVELAS.get(), ApagavelasRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.CERERO.get(), CereroRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.WAX_BLOB.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.VIGIL_CANDLE.get(), VigilCandleRenderer::new);
        event.registerEntityRenderer(ApagavelasBeasts.FLUNG_ITEM.get(), FlungItemRenderer::new);
        event.registerEntityRenderer(ApagavelasBeasts.WORM.get(),
                c -> new BeastRenderer<Worm>(c, new WormModel<>(c.bakeLayer(WormModel.LAYER)), "gusano", 1.1F));
        event.registerEntityRenderer(ApagavelasBeasts.WORM_ELDER.get(),
                c -> new BeastRenderer<Worm>(c, new WormModel<>(c.bakeLayer(WormModel.LAYER)), "gusano_mayor", 1.8F));
        event.registerEntityRenderer(ApagavelasBeasts.MOTH.get(), c -> new MothRenderer(c, "polilla", 1.0F));
        event.registerEntityRenderer(ApagavelasBeasts.MOTH_ELDER.get(), c -> new MothRenderer(c, "polilla_mayor", 1.5F));
        event.registerEntityRenderer(ApagavelasBeasts.TOAD.get(), c -> new ToadRenderer(c, "sapo", 1.0F));
        event.registerEntityRenderer(ApagavelasBeasts.TOAD_ELDER.get(), c -> new ToadRenderer(c, "sapo_mayor", 1.55F));
        event.registerEntityRenderer(ApagavelasBeasts.WEAVER.get(), c -> new WeaverRenderer(c, "arana", 1.15F));
        event.registerEntityRenderer(ApagavelasBeasts.WEAVER_ELDER.get(),
                c -> new WeaverRenderer(c, "arana_mayor", 2.3F));
        event.registerEntityRenderer(ApagavelasBeasts.BROODLING.get(),
                c -> new BeastRenderer<Broodling>(c, new SpiderModel<>(c.bakeLayer(SpiderModel.LAYER)), "arana", 0.4F));
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Fx.RUNE.get(), s -> FxParticle.provider(s, 0.14F, 22, 0.02F));
        event.registerSpriteSet(Fx.DUST.get(), s -> FxParticle.provider(s, 0.13F, 26, -0.004F));
        event.registerSpriteSet(Fx.THREAD.get(), s -> FxParticle.provider(s, 0.12F, 16, 0.0F));
        event.registerSpriteSet(Fx.GLOB.get(), s -> FxParticle.provider(s, 0.16F, 14, -0.08F));
        event.registerSpriteSet(Fx.SAND.get(), s -> FxParticle.provider(s, 0.15F, 18, -0.03F));
        event.registerSpriteSet(Fx.ALERT.get(), s -> FxParticle.provider(s, 0.45F, 24, 0.01F));
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(ClientPlay.DODGE);
    }

    @SubscribeEvent
    public static void hud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                ApagavelasMod.MODID, "hud"), ClientPlay::hud);
    }
}
