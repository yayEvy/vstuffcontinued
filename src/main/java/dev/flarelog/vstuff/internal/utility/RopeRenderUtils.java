package dev.flarelog.vstuff.internal.utility;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.flarelog.vstuff.infrastructure.config.VStuffConfigs;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public final class RopeRenderUtils {

    private RopeRenderUtils() {
    }

    public static float getRopeWidth() {
        return VStuffConfigs.client().ropeThickness.get().floatValue();
    }

    public static Vector3d neg(Vector3d v) {
        return new Vector3d(v).mul(-1);
    }

    public static void renderFace(VertexConsumer consumer, Matrix4f matrix,
                                  Vector3d v1, Vector3d v2, Vector3d v3, Vector3d v4,
                                  float vStart, float vEnd,
                                  int lightStart, int lightEnd,
                                  Vector3d normal) {
        addRopeVertex(consumer, matrix, v1, 0, vStart, lightStart, normal);
        addRopeVertex(consumer, matrix, v2, 1, vStart, lightStart, normal);
        addRopeVertex(consumer, matrix, v3, 0, vEnd, lightEnd, normal);
        addRopeVertex(consumer, matrix, v2, 1, vStart, lightStart, normal);
        addRopeVertex(consumer, matrix, v4, 1, vEnd, lightEnd, normal);
        addRopeVertex(consumer, matrix, v3, 0, vEnd, lightEnd, normal);
    }

    public static void addRopeVertex(VertexConsumer consumer, Matrix4f matrix,
                                     Vector3d pos, float u, float v,
                                     int light, Vector3d normal) {
        consumer.vertex(matrix, (float) pos.x, (float) pos.y, (float) pos.z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(0)
                .uv2(light)
                .normal((float) normal.x, (float) normal.y, (float) normal.z)
                .endVertex();
    }
}