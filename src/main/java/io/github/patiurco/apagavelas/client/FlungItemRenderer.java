package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.patiurco.apagavelas.beast.FlungItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

public class FlungItemRenderer extends EntityRenderer<FlungItem> {
    public FlungItemRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FlungItem entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        float age = entity.tickCount + partialTick;
        pose.pushPose();
        pose.translate(0, 0.2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 20));
        pose.mulPose(Axis.XP.rotationDegrees(age * 35));
        pose.scale(1.6F, 1.6F, 1.6F);
        Minecraft.getInstance().getItemRenderer().renderStatic(entity.stack(), ItemDisplayContext.GROUND, 15728640,
                OverlayTexture.NO_OVERLAY, pose, buffer, entity.level(), entity.getId());
        pose.popPose();
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(FlungItem entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
