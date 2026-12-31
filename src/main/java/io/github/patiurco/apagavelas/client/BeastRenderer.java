package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.Beast;
import io.github.patiurco.apagavelas.beast.Toad;
import io.github.patiurco.apagavelas.beast.Worm;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BeastRenderer<T extends Beast> extends MobRenderer<T, HierarchicalModel<T>> {
    private final ResourceLocation texture;
    private final float size;

    public BeastRenderer(EntityRendererProvider.Context context, HierarchicalModel<T> model, String name, float size) {
        super(context, model, 0.5F * size);
        this.size = size;
        this.texture = texture(name);
        RenderType glow = RenderType.eyes(texture(name + "_glow"));
        addLayer(new RenderLayer<T, HierarchicalModel<T>>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffer, int light, T mob, float limbSwing,
                               float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
                if (!mob.isInvisible()) {
                    VertexConsumer vertices = buffer.getBuffer(glow);
                    getParentModel().renderToBuffer(pose, vertices, 15728640, OverlayTexture.NO_OVERLAY);
                }
            }
        });
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(T mob) {
        return texture;
    }

    @Override
    protected void scale(T mob, PoseStack pose, float partialTick) {
        float fat = mob instanceof Toad toad ? 1.0F + toad.fed() * 0.05F : 1.0F;
        float grow = mob instanceof Worm ? 1.0F : fat;
        pose.scale(size * grow, size * grow, size * grow);
    }
}
