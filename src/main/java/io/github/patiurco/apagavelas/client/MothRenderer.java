package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.patiurco.apagavelas.beast.Beast;
import io.github.patiurco.apagavelas.beast.Moth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Dibuja la zona que la polilla vigila (se corta con las paredes) y su medidor de alerta. */
public class MothRenderer extends BeastRenderer<Moth> {
    private static final int SLICES = 16;

    public MothRenderer(EntityRendererProvider.Context context, String name, float size) {
        super(context, new MothModel<>(context.bakeLayer(MothModel.LAYER)), name, size);
    }

    private static boolean watching(Moth mob) {
        if (mob.isMirage() || mob.getMove() == Beast.STUNNED || !mob.isAlive()) {
            return false;
        }
        // Vigilando, o barriendo con el faro.
        return mob.meter() < 100 || mob.getMove() == 4;
    }

    @Override
    public boolean shouldRender(Moth mob, net.minecraft.client.renderer.culling.Frustum frustum,
                                double x, double y, double z) {
        return super.shouldRender(mob, frustum, x, y, z) || mob.distanceToSqr(x, y, z) < 900;
    }

    @Override
    public void render(Moth mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(mob, yaw, partialTick, pose, buffer, light);
        if (watching(mob)) {
            drawCone(mob, partialTick, pose, buffer.getBuffer(RenderType.debugQuads()));
        }
        if (mob.meter() > 1 && mob.meter() < 100) {
            drawMeter(mob, pose, buffer.getBuffer(RenderType.debugQuads()));
        }
    }

    private void drawCone(Moth mob, float partialTick, PoseStack pose, VertexConsumer out) {
        Vec3 origin = mob.getPosition(partialTick);
        float level = mob.getMove() == 4 ? 1.0F : mob.meter() / 100.0F;
        int red = (int) Mth.clamp(80 + level * 350, 0, 255);
        int green = (int) Mth.clamp(255 - (level - 0.4F) * 380, 30, 255);
        int argb = (mob.getMove() == 4 ? 110 : 60) << 24 | red << 16 | green << 8 | 90;
        Vec3 eye = origin.add(0, mob.getBbHeight() * 0.6, 0);
        double half = mob.sightHalfAngle();
        Vec3[][] edge = new Vec3[SLICES + 1][];
        for (int i = 0; i <= SLICES; i++) {
            double angle = (mob.gaze() - half + 2 * half * i / SLICES) * Mth.DEG_TO_RAD;
            Vec3 dir = new Vec3(-Math.sin(angle), 0, Math.cos(angle));
            HitResult hit = mob.level().clip(new ClipContext(eye, eye.add(dir.scale(mob.sightRange())),
                    ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mob));
            double reach = Math.max(0.5, hit.getLocation().distanceTo(eye) - 0.05);
            edge[i] = new Vec3[9];
            for (int j = 0; j < 9; j++) {
                Vec3 at = eye.add(dir.scale(Math.max(0.4, reach * j / 8)));
                edge[i][j] = new Vec3(at.x, groundY(mob, at) + 0.05, at.z).subtract(origin);
            }
        }
        for (int i = 0; i < SLICES; i++) {
            for (int j = 0; j < 8; j++) {
                Vec3 a = edge[i][j];
                Vec3 b = edge[i + 1][j];
                Vec3 c = edge[i + 1][j + 1];
                Vec3 d = edge[i][j + 1];
                Lines.quad(out, pose, argb, a.x, a.y, a.z, b.x, b.y, b.z, c.x, c.y, c.z, d.x, d.y, d.z);
            }
        }
    }

    private static double groundY(Moth mob, Vec3 at) {
        BlockPos.MutableBlockPos pos = BlockPos.containing(at).mutable();
        for (int i = 0; i < 10; i++) {
            BlockState state = mob.level().getBlockState(pos);
            var shape = state.getCollisionShape(mob.level(), pos);
            if (!shape.isEmpty()) {
                return pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
            }
            pos.move(0, -1, 0);
        }
        return at.y - 6;
    }

    private void drawMeter(Moth mob, PoseStack pose, VertexConsumer out) {
        float level = mob.meter() / 100.0F;
        pose.pushPose();
        pose.translate(0, mob.getBbHeight() + 1.1, 0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        double w = 0.6;
        double fill = -w + 2 * w * level;
        int color = level < 0.5F ? 0xFFF2E050 : 0xFFFF4030;
        Lines.quad(out, pose, 0xC0101018, -w - 0.05, -0.1, 0, w + 0.05, -0.1, 0, w + 0.05, 0.1, 0, -w - 0.05, 0.1, 0);
        Lines.quad(out, pose, color, -w, -0.06, 0.01, fill, -0.06, 0.01, fill, 0.06, 0.01, -w, 0.06, 0.01);
        pose.popPose();
    }
}
