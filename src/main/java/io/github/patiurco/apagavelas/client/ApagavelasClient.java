package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.ApagavelasMod;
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
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ApagavelasMod.APAGAVELAS.get(), ApagavelasRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.CERERO.get(), CereroRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.WAX_BLOB.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ApagavelasMod.VIGIL_CANDLE.get(), VigilCandleRenderer::new);
    }
}
