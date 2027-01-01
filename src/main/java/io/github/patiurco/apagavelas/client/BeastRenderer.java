package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.Beast;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Modelo con brillo, sello rúnico en el suelo y rebote al actuar. */
public class BeastRenderer<T extends Beast> extends MobRenderer<T, HierarchicalModel<T>> {
    private static final RenderType SIGIL = RenderType.entityTranslucentEmissive(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "textures/misc/sello.png"));

    private final ResourceLocation texture;
    protected final float size;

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
    public void render(T mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(mob, yaw, partialTick, pose, buffer, light);
        if (mob.markRadius() > 0) {
            drawSigil(mob, partialTick, pose, buffer);
        }
    }

    private void drawSigil(T mob, float partialTick, PoseStack pose, MultiBufferSource buffer) {
        Vec3 origin = mob.getPosition(partialTick);
        Vector3f mark = mob.markPosition();
        float age = mob.tickCount + partialTick;
        float radius = mob.markRadius() * (1.0F + Mth.sin(age * 0.5F) * 0.05F);
        pose.pushPose();
        pose.translate(mark.x - origin.x, mark.y - origin.y + 0.06, mark.z - origin.z);
        VertexConsumer out = buffer.getBuffer(SIGIL);
        int color = mob.isElder() ? 0x50FFE0 : 0xFF5A46;
        for (int layer = 0; layer < 2; layer++) {
            float angle = age * (layer == 0 ? 0.06F : -0.11F);
            float r = radius * (layer == 0 ? 1.0F : 0.6F);
            float c = Mth.cos(angle) * r;
            float s = Mth.sin(angle) * r;
            float y = layer * 0.02F;
            vertex(out, pose, -c + s, y, -s - c, 0, 0, color);
            vertex(out, pose, -c - s, y, -s + c, 0, 1, color);
            vertex(out, pose, c - s, y, s + c, 1, 1, color);
            vertex(out, pose, c + s, y, s - c, 1, 0, color);
        }
        pose.popPose();
    }

    private static void vertex(VertexConsumer out, PoseStack pose, float x, float y, float z, float u, float v, int rgb) {
        out.addVertex(pose.last().pose(), x, y, z)
                .setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 220)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(15728640)
                .setNormal(pose.last(), 0, 1, 0);
    }

    @Override
    public boolean shouldRender(T mob, net.minecraft.client.renderer.culling.Frustum frustum,
                                double x, double y, double z) {
        // Los avisos en el suelo deben verse aunque la criatura quede fuera de cámara.
        return super.shouldRender(mob, frustum, x, y, z) || mob.markRadius() > 0 && mob.distanceToSqr(x, y, z) < 1600;
    }

    @Override
    protected void scale(T mob, PoseStack pose, float partialTick) {
        float age = mob.tickCount + partialTick;
        float sy = 1.0F;
        if (mob.getMove() == Beast.ALERTED) {
            // Sobresalto: se estira y rebota.
            float t = mob.moveTime(age);
            sy += Mth.sin(t * 0.7F) * 0.22F * Math.max(0, 1 - t / Beast.ALERT_TICKS);
        }
        float sxz = 1.0F / Mth.sqrt(sy);
        pose.scale(size * sxz, size * sy, size * sxz);
    }
}
