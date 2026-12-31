package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.patiurco.apagavelas.Apagavelas;
import io.github.patiurco.apagavelas.ApagavelasMod;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class ApagavelasRenderer extends MobRenderer<Apagavelas, ApagavelasModel> {
    private static final ResourceLocation TEXTURE = texture("apagavelas");
    private static final ResourceLocation GLOW = texture("apagavelas_glow");
    private static final ResourceLocation GLOW_ENRAGED = texture("apagavelas_glow_enraged");

    public ApagavelasRenderer(EntityRendererProvider.Context context) {
        super(context, new ApagavelasModel(context.bakeLayer(ApagavelasModel.LAYER)), 0.4F);
        addLayer(new GlowLayer(this));
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(Apagavelas mob) {
        return TEXTURE;
    }

    /** Ojos y llama que brillan en la oscuridad. */
    private static class GlowLayer extends RenderLayer<Apagavelas, ApagavelasModel> {
        GlowLayer(RenderLayerParent<Apagavelas, ApagavelasModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, Apagavelas mob,
                           float limbSwing, float limbSwingAmount, float partialTick, float age,
                           float headYaw, float headPitch) {
            if (mob.isInvisible()) {
                return;
            }
            VertexConsumer vertices = buffer.getBuffer(RenderType.eyes(mob.isEnraged() ? GLOW_ENRAGED : GLOW));
            getParentModel().renderToBuffer(pose, vertices, 15728640, OverlayTexture.NO_OVERLAY);
        }
    }
}
