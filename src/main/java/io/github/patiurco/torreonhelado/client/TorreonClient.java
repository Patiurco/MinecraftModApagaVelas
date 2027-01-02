package io.github.patiurco.torreonhelado.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.patiurco.torreonhelado.FallingIcicle;
import io.github.patiurco.torreonhelado.IceBall;
import io.github.patiurco.torreonhelado.IceGolem;
import io.github.patiurco.torreonhelado.Iceologer;
import io.github.patiurco.torreonhelado.TorreonMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = TorreonMod.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TorreonClient {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TorreonMod.ICEOLOGER.get(), IceologerRenderer::new);
        event.registerEntityRenderer(TorreonMod.ICE_GOLEM.get(), GolemRenderer::new);
        event.registerEntityRenderer(TorreonMod.ICE_BALL.get(), BallRenderer::new);
        event.registerEntityRenderer(TorreonMod.FALLING_ICICLE.get(), IcicleRenderer::new);
        event.registerEntityRenderer(TorreonMod.ICE_CLOUD.get(), NoopRenderer::new);
    }

    private static ResourceLocation entity(String name) {
        return ResourceLocation.fromNamespaceAndPath(TorreonMod.ID, "textures/entity/" + name + ".png");
    }

    static class IceologerRenderer extends IllagerRenderer<Iceologer> {
        IceologerRenderer(EntityRendererProvider.Context context) {
            super(context, new IllagerModel<>(context.bakeLayer(ModelLayers.EVOKER)), 0.5F);
            model.getHat().visible = true;
        }

        @Override
        public ResourceLocation getTextureLocation(Iceologer mob) {
            return entity("iceologer");
        }
    }

    static class GolemRenderer extends MobRenderer<IceGolem, SnowGolemModel<IceGolem>> {
        GolemRenderer(EntityRendererProvider.Context context) {
            super(context, new SnowGolemModel<>(context.bakeLayer(ModelLayers.SNOW_GOLEM)), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(IceGolem mob) {
            return entity(mob.isEvil() ? "golem_malvado" : "golem_libre");
        }
    }

    static class BallRenderer extends EntityRenderer<IceBall> {
        BallRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(IceBall ball, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
            pose.pushPose();
            float size = ball.size() * 1.1F;
            pose.translate(0, 0.15, 0);
            pose.scale(size, size, size);
            pose.mulPose(entityRenderDispatcher.cameraOrientation());
            pose.mulPose(Axis.ZP.rotationDegrees((ball.tickCount + partialTick) * 18));
            Minecraft.getInstance().getItemRenderer().renderStatic(ball.getItem(), ItemDisplayContext.GROUND, light,
                    OverlayTexture.NO_OVERLAY, pose, buffer, ball.level(), ball.getId());
            pose.popPose();
        }

        @Override
        @SuppressWarnings("deprecation")
        public ResourceLocation getTextureLocation(IceBall ball) {
            return TextureAtlas.LOCATION_BLOCKS;
        }
    }

    static class IcicleRenderer extends EntityRenderer<FallingIcicle> {
        IcicleRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(FallingIcicle icicle, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer,
                           int light) {
            float grow = icicle.growth(partialTick);
            pose.pushPose();
            // Crece hacia abajo desde su base.
            pose.translate(-0.5 * grow, 1.0 - grow, -0.5 * grow);
            pose.scale(grow, grow, grow);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(TorreonMod.ICICLE.get().defaultBlockState(),
                    pose, buffer, light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY,
                    RenderType.cutout());
            pose.popPose();
        }

        @Override
        @SuppressWarnings("deprecation")
        public ResourceLocation getTextureLocation(FallingIcicle icicle) {
            return TextureAtlas.LOCATION_BLOCKS;
        }
    }
}
