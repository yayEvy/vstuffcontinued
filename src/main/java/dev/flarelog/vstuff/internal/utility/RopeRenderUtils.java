package dev.flarelog.vstuff.internal.utility;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.flarelog.vstuff.infrastructure.config.VStuffConfigs;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public final class RopeRenderUtils {

    public static final float NORMAL_ROPE_V_SCALE = 2.5f;
    public static final float CHAIN_ROPE_V_SCALE = 1.2f;

    /**
     * Pieces longer than this (in blocks) get extra points, so light changes along them.
     */
    public static final double MAX_PIECE_LENGTH = 1.0;
    public static final int WHITE = 0xFFFFFFFF;

    private RopeRenderUtils() {
    }

    public static float getRopeWidth() {
        return VStuffConfigs.client().ropeThickness.get().floatValue();
    }

    /**
     * Draws a closed tube around the path.
     * Four sides with angleOffset = PI / 4 gives the classic square rope.
     * Each side shows the texture across [uMin, uMax]; v runs with distance along the rope.
     *
     * @param smooth true: normals point out from the centre at each vertex (round look).
     *               false: one normal per side (flat look).
     */
    public static void tube(VertexConsumer c, PoseStack.Pose pose, RopePath p, double radius, int sides, double angleOffset, boolean smooth, float vScale, float uMin, float uMax, int argb) {
        Matrix4f m = pose.pose();
        Matrix3f nm = pose.normal();
        double step = Math.PI * 2 / sides;

        for (int s = 0; s < sides; s++) {
            double a0 = angleOffset + s * step;
            double a1 = a0 + step;
            double mid = a0 + step / 2;
            double c0 = Math.cos(a0), s0 = Math.sin(a0);
            double c1 = Math.cos(a1), s1 = Math.sin(a1);
            double nc0 = smooth ? c0 : Math.cos(mid), ns0 = smooth ? s0 : Math.sin(mid);
            double nc1 = smooth ? c1 : Math.cos(mid), ns1 = smooth ? s1 : Math.sin(mid);

            for (int i = 0; i < p.size - 1; i++) {
                float v0 = (float) (p.distance[i] * vScale);
                float v1 = (float) (p.distance[i + 1] * vScale);
                // Counter-clockwise seen from outside, so back-face culling keeps the outside.
                ringVertex(c, m, nm, p, i, c0, s0, nc0, ns0, radius, uMin, v0, argb);
                ringVertex(c, m, nm, p, i + 1, c0, s0, nc0, ns0, radius, uMin, v1, argb);
                ringVertex(c, m, nm, p, i + 1, c1, s1, nc1, ns1, radius, uMax, v1, argb);
                ringVertex(c, m, nm, p, i, c1, s1, nc1, ns1, radius, uMax, v0, argb);
            }
        }
    }

    /**
     * One vertex on the ring at point i, at angle (cos, sin) around the frame (binormal, normal).
     */
    private static void ringVertex(VertexConsumer c, Matrix4f m, Matrix3f nm, RopePath p, int i, double cos, double sin, double ncos, double nsin, double radius, float u, float v, int argb) {
        Vector3d o = p.pos[i], b = p.binormal[i], n = p.normal[i];
        vertex(c, m, nm, o.x + (cos * b.x + sin * n.x) * radius, o.y + (cos * b.y + sin * n.y) * radius, o.z + (cos * b.z + sin * n.z) * radius, argb, u, v, p.light[i], ncos * b.x + nsin * n.x, ncos * b.y + nsin * n.y, ncos * b.z + nsin * n.z);
    }

    public static void vertex(VertexConsumer c, Matrix4f m, Matrix3f nm, double x, double y, double z, int argb, float u, float v, int light, double nx, double ny, double nz) {
        c.vertex(m, (float) x, (float) y, (float) z).color((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, (argb >>> 24) & 0xFF).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nm, (float) nx, (float) ny, (float) nz).endVertex();
    }
}