package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Cuadriláteros translúcidos de color plano (conos, hilos y barras). */
final class Lines {
    private Lines() {
    }

    static void quad(VertexConsumer out, PoseStack pose, int argb,
                     double x1, double y1, double z1, double x2, double y2, double z2,
                     double x3, double y3, double z3, double x4, double y4, double z4) {
        point(out, pose, argb, x1, y1, z1);
        point(out, pose, argb, x2, y2, z2);
        point(out, pose, argb, x3, y3, z3);
        point(out, pose, argb, x4, y4, z4);
        // Cara inversa para que se vea desde ambos lados.
        point(out, pose, argb, x4, y4, z4);
        point(out, pose, argb, x3, y3, z3);
        point(out, pose, argb, x2, y2, z2);
        point(out, pose, argb, x1, y1, z1);
    }

    private static void point(VertexConsumer out, PoseStack pose, int argb, double x, double y, double z) {
        out.addVertex(pose.last().pose(), (float) x, (float) y, (float) z).setColor(argb);
    }
}
