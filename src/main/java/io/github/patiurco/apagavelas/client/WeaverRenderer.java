package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.patiurco.apagavelas.beast.Weaver;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Dibuja el hilo que une a la tejedora con su presa. */
public class WeaverRenderer extends BeastRenderer<Weaver> {
    public WeaverRenderer(EntityRendererProvider.Context context, String name, float size) {
        super(context, new SpiderModel<>(context.bakeLayer(SpiderModel.LAYER)), name, size);
    }

    @Override
    public boolean shouldRender(Weaver mob, net.minecraft.client.renderer.culling.Frustum frustum,
                                double x, double y, double z) {
        return super.shouldRender(mob, frustum, x, y, z) || mob.tethered() >= 0;
    }

    @Override
    public void render(Weaver mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(mob, yaw, partialTick, pose, buffer, light);
        Entity victim = mob.tethered() < 0 ? null : mob.level().getEntity(mob.tethered());
        if (victim == null) {
            return;
        }
        Vec3 origin = mob.getPosition(partialTick);
        Vec3 from = new Vec3(0, mob.getBbHeight() * 0.7, 0);
        Vec3 to = victim.getPosition(partialTick).add(0, victim.getBbHeight() * 0.5, 0).subtract(origin);
        VertexConsumer out = buffer.getBuffer(RenderType.debugQuads());
        Vec3 previous = from;
        for (int i = 1; i <= 16; i++) {
            double p = i / 16.0;
            Vec3 next = from.lerp(to, p).add(0, -Math.sin(p * Math.PI) * 0.3, 0);
            Lines.quad(out, pose, 0xE6E8E4F4, previous.x, previous.y - 0.03, previous.z, next.x, next.y - 0.03,
                    next.z, next.x, next.y + 0.03, next.z, previous.x, previous.y + 0.03, previous.z);
            previous = next;
        }
    }
}
