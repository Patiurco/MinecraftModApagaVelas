package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.patiurco.apagavelas.VigilCandle;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;

/** Dibuja la vela vanilla encendida, un poco más grande. */
public class VigilCandleRenderer extends EntityRenderer<VigilCandle> {
    private final BlockRenderDispatcher blocks;

    public VigilCandleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(VigilCandle candle, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.scale(1.8F, 1.8F, 1.8F);
        pose.translate(-0.5, 0.0, -0.5);
        blocks.renderSingleBlock(Blocks.BLACK_CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true),
                pose, buffer, 15728880, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(candle, yaw, partialTick, pose, buffer, light);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(VigilCandle candle) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
