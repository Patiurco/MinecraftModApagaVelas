package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.ApagavelasBeasts;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = ApagavelasMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ApagavelasClient {
    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ApagavelasModel.LAYER, ApagavelasModel::createLayer);
        event.registerLayerDefinition(WormModel.LAYER, WormModel::createLayer);
        event.registerLayerDefinition(MothModel.LAYER, MothModel::createLayer);
        event.registerLayerDefinition(ToadModel.LAYER, ToadModel::createLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ApagavelasMod.APAGAVELAS.get(), ApagavelasRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.CERERO.get(), CereroRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.WAX_BLOB.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.VIGIL_CANDLE.get(), VigilCandleRenderer::new);
        event.registerEntityRenderer(ApagavelasBeasts.WORM.get(),
                c -> new BeastRenderer<>(c, new WormModel(c.bakeLayer(WormModel.LAYER)), "gusano", 1.1F));
        event.registerEntityRenderer(ApagavelasBeasts.WORM_ELDER.get(),
                c -> new BeastRenderer<>(c, new WormModel(c.bakeLayer(WormModel.LAYER)), "gusano_mayor", 1.6F));
        event.registerEntityRenderer(ApagavelasBeasts.MOTH.get(),
                c -> new BeastRenderer<>(c, new MothModel(c.bakeLayer(MothModel.LAYER)), "polilla", 0.9F));
        event.registerEntityRenderer(ApagavelasBeasts.MOTH_ELDER.get(),
                c -> new BeastRenderer<>(c, new MothModel(c.bakeLayer(MothModel.LAYER)), "polilla_mayor", 1.45F));
        event.registerEntityRenderer(ApagavelasBeasts.TOAD.get(),
                c -> new BeastRenderer<>(c, new ToadModel(c.bakeLayer(ToadModel.LAYER)), "sapo", 1.0F));
        event.registerEntityRenderer(ApagavelasBeasts.TOAD_ELDER.get(),
                c -> new BeastRenderer<>(c, new ToadModel(c.bakeLayer(ToadModel.LAYER)), "sapo_mayor", 1.55F));
    }
}
