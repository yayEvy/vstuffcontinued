package dev.flarelog.vstuff.internal.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;

/**
 * Builds rope geometry along a {@link RopePath}: one continuous strip for the whole rope. Writes triangles, to match
 * the rope render types. V runs along the rope by arc length; U runs across a face or around the tube.
 */
public final class RopeMesh {

    private RopeMesh() {
    }

    /**
     * Round tube with smooth normals. The texture wraps once around the rope, from u0 to u1, with a seam vertex.
     */
    public static void tube(VertexConsumer vc, PoseStack.Pose pose, RopePath path, double radius, int sides,
                            float u0, float u1, float vPerBlock, int argb) {
        Matrix4f m = pose.pose();
        Matrix3f nm = pose.normal();
        double[] cos = new double[sides + 1];
        double[] sin = new double[sides + 1];
        for (int k = 0; k <= sides; k++) {
            double a = 2 * Math.PI * k / sides;
            cos[k] = Math.cos(a);
            sin[k] = Math.sin(a);
        }

        Vector3d dirA = new Vector3d(), dirB = new Vector3d(), dirC = new Vector3d(), dirD = new Vector3d();
        for (int i = 0; i < path.size() - 1; i++) {
            float v0 = (float) (path.distance(i) * vPerBlock);
            float v1 = (float) (path.distance(i + 1) * vPerBlock);
            for (int k = 0; k < sides; k++) {
                float ua = u0 + (u1 - u0) * k / sides;
                float ub = u0 + (u1 - u0) * (k + 1) / sides;
                ring(path, i, cos[k], sin[k], dirA);
                ring(path, i, cos[k + 1], sin[k + 1], dirB);
                ring(path, i + 1, cos[k], sin[k], dirC);
                ring(path, i + 1, cos[k + 1], sin[k + 1], dirD);

                // (i,k) (i+1,k) (i+1,k+1) and (i,k) (i+1,k+1) (i,k+1): outward-facing
                tubeVertex(vc, m, nm, path, i, dirA, radius, ua, v0, argb);
                tubeVertex(vc, m, nm, path, i + 1, dirC, radius, ua, v1, argb);
                tubeVertex(vc, m, nm, path, i + 1, dirD, radius, ub, v1, argb);

                tubeVertex(vc, m, nm, path, i, dirA, radius, ua, v0, argb);
                tubeVertex(vc, m, nm, path, i + 1, dirD, radius, ub, v1, argb);
                tubeVertex(vc, m, nm, path, i, dirB, radius, ub, v0, argb);
            }
        }
    }

    /**
     * Rectangular rope with flat faces, width along the side vector and height along the up vector.
     * Call once with {@link BoxFaces#TOP_BOTTOM} and once with {@link BoxFaces#SIDES}; the texture spans each face
     * from u0 to u1.
     */
    public static void box(VertexConsumer vc, PoseStack.Pose pose, RopePath path, double width, double height,
                           BoxFaces faces, float u0, float u1, float vPerBlock, int argb) {
        double hw = width / 2, hh = height / 2;
        if (faces == BoxFaces.TOP_BOTTOM) {
            // For each face, A -> B crossed with the tangent points outward.
            face(vc, pose, path, -hw, hh, hw, hh, 0, 1, u0, u1, vPerBlock, argb);    // top
            face(vc, pose, path, hw, -hh, -hw, -hh, 0, -1, u0, u1, vPerBlock, argb); // bottom
        } else {
            face(vc, pose, path, hw, hh, hw, -hh, 1, 0, u0, u1, vPerBlock, argb);    // right
            face(vc, pose, path, -hw, -hh, -hw, hh, -1, 0, u0, u1, vPerBlock, argb); // left
        }
    }

    /**
     * Two planes crossed along the rope, at 45 degrees to the frame, for chains. The texture spans each plane.
     */
    public static void crossedPlanes(VertexConsumer vc, PoseStack.Pose pose, RopePath path, double halfWidth,
                                     float vPerBlock, int argb) {
        double c = halfWidth / Math.sqrt(2);
        double n = 1 / Math.sqrt(2);
        face(vc, pose, path, -c, -c, c, c, -n, n, 0, 1, vPerBlock, argb);
        face(vc, pose, path, -c, c, c, -c, n, n, 0, 1, vPerBlock, argb);
    }

    /**
     * One flat face along the rope, from corner A to corner B in each frame. Corners and the normal are given as
     * (side, up) coefficients.
     */
    private static void face(VertexConsumer vc, PoseStack.Pose pose, RopePath path,
                             double aSide, double aUp, double bSide, double bUp, double nSide, double nUp,
                             float u0, float u1, float vPerBlock, int argb) {
        Matrix4f m = pose.pose();
        Matrix3f nm = pose.normal();
        Vector3d a0 = new Vector3d(), b0 = new Vector3d(), a1 = new Vector3d(), b1 = new Vector3d();
        Vector3d n0 = new Vector3d(), n1 = new Vector3d();
        for (int i = 0; i < path.size() - 1; i++) {
            float v0 = (float) (path.distance(i) * vPerBlock);
            float v1 = (float) (path.distance(i + 1) * vPerBlock);
            corner(path, i, aSide, aUp, a0);
            corner(path, i, bSide, bUp, b0);
            corner(path, i + 1, aSide, aUp, a1);
            corner(path, i + 1, bSide, bUp, b1);
            direction(path, i, nSide, nUp, n0);
            direction(path, i + 1, nSide, nUp, n1);
            int l0 = path.light(i), l1 = path.light(i + 1);

            // A_i B_i B_i+1 and A_i B_i+1 A_i+1
            vertex(vc, m, nm, a0, u0, v0, l0, n0, argb);
            vertex(vc, m, nm, b0, u1, v0, l0, n0, argb);
            vertex(vc, m, nm, b1, u1, v1, l1, n1, argb);

            vertex(vc, m, nm, a0, u0, v0, l0, n0, argb);
            vertex(vc, m, nm, b1, u1, v1, l1, n1, argb);
            vertex(vc, m, nm, a1, u0, v1, l1, n1, argb);
        }
    }

    private static void ring(RopePath path, int i, double cos, double sin, Vector3d out) {
        out.set(path.side(i)).mul(cos).add(path.up(i).x * sin, path.up(i).y * sin, path.up(i).z * sin);
    }

    private static void tubeVertex(VertexConsumer vc, Matrix4f m, Matrix3f nm, RopePath path, int i, Vector3d dir,
                                   double radius, float u, float v, int argb) {
        Vector3d p = new Vector3d(dir).mul(radius).add(path.point(i));
        vertex(vc, m, nm, p, u, v, path.light(i), dir, argb);
    }

    private static void corner(RopePath path, int i, double side, double up, Vector3d out) {
        direction(path, i, side, up, out).add(path.point(i));
    }

    private static Vector3d direction(RopePath path, int i, double side, double up, Vector3d out) {
        Vector3d s = path.side(i), u = path.up(i);
        return out.set(s.x * side + u.x * up, s.y * side + u.y * up, s.z * side + u.z * up);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f nm, Vector3d p, float u, float v,
                               int light, Vector3d normal, int argb) {
        vc.vertex(m, (float) p.x, (float) p.y, (float) p.z)
                .color((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, (argb >>> 24) & 0xFF)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                // Through the pose's normal matrix, so lighting matches entities. The old renderer passed
                // world-space normals, which the shader treats as view-space: the shading moved with the camera.
                .normal(nm, (float) normal.x, (float) normal.y, (float) normal.z)
                .endVertex();
    }

    /**
     * Which faces of a rectangular rope to write. Each set can use its own texture, so they go to separate buffers.
     */
    public enum BoxFaces {TOP_BOTTOM, SIDES}
}
