package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.patiurco.apagavelas.beast.Toad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

/** Muestra el objeto robado pegado a la lengua y luego sobre la boca. */
public class ToadRenderer extends BeastRenderer<Toad> {
    public ToadRenderer(EntityRendererProvider.Context context, String name, float size) {
        super(context, new ToadModel<>(context.bakeLayer(ToadModel.LAYER)), name, size);
    }

    @Override
    public void render(Toad mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(mob, yaw, partialTick, pose, buffer, light);
        if (mob.held().isEmpty() || mob.getMove() != 1) {
            return;
        }
        float age = mob.tickCount + partialTick;
        float t = mob.moveTime(age);
        double forward = 0.75 * size + mob.tongueLength(age);
        double height = 0.55 * size;
        if (t > 30) {
            float up = Math.min(1.0F, (t - 30) / 8.0F);
            forward = 0.6 * size;
            height += up * 0.9 * size;
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, mob.yBodyRotO, mob.yBodyRot)));
        pose.translate(0, height, forward);
        pose.mulPose(Axis.YP.rotationDegrees(age * 25));
        pose.scale(0.9F, 0.9F, 0.9F);
        Minecraft.getInstance().getItemRenderer().renderStatic(mob.held(), ItemDisplayContext.GROUND, 15728640,
                OverlayTexture.NO_OVERLAY, pose, buffer, mob.level(), mob.getId());
        pose.popPose();
    }
}
