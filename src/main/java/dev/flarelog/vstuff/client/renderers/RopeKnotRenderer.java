package dev.flarelog.vstuff.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;

import static dev.flarelog.vstuff.internal.utility.RopeRenderUtils.*;

public final class RopeKnotRenderer {

    private static final float KNOT_SIZE_MULTIPLIER = 1.5f;

    private RopeKnotRenderer() {
    }

    public static void renderKnot(VertexConsumer c, PoseStack.Pose pose, RopePath path, int index) {
        double h = getRopeWidth() * KNOT_SIZE_MULTIPLIER * 0.5;
        Vector3d o = path.pos[index], t = path.tangent[index], n = path.normal[index], b = path.binormal[index];
        int light = path.light[index];
        Matrix4f m = pose.pose();
        Matrix3f nm = pose.normal();

        face(c, m, nm, o, b, t, n, h, light);                         // +binormal
        face(c, m, nm, o, neg(b), n, t, h, light);                    // -binormal
        face(c, m, nm, o, n, b, t, h, light);                         // +normal
        face(c, m, nm, o, neg(n), t, b, h, light);                    // -normal
        face(c, m, nm, o, t, n, b, h, light);                         // +tangent
        face(c, m, nm, o, neg(t), b, n, h, light);                    // -tangent
    }

    private static void face(VertexConsumer c, Matrix4f m, Matrix3f nm, Vector3d o, Vector3d x, Vector3d u, Vector3d v, double h, int light) {
        corner(c, m, nm, o, x, u, v, -1, -1, h, 0f, 0f, light);
        corner(c, m, nm, o, x, u, v, 1, -1, h, 1f, 0f, light);
        corner(c, m, nm, o, x, u, v, 1, 1, h, 1f, 1f, light);
        corner(c, m, nm, o, x, u, v, -1, 1, h, 0f, 1f, light);
    }

    private static Vector3d neg(Vector3d v) {
        return new Vector3d(v).negate();
    }

    private static void corner(VertexConsumer c, Matrix4f m, Matrix3f nm, Vector3d o, Vector3d x, Vector3d u, Vector3d v, int su, int sv, double h, float tu, float tv, int light) {
        vertex(c, m, nm, o.x + (x.x + su * u.x + sv * v.x) * h, o.y + (x.y + su * u.y + sv * v.y) * h, o.z + (x.z + su * u.z + sv * v.z) * h, WHITE, tu, tv, light, x.x, x.y, x.z);
    }
}