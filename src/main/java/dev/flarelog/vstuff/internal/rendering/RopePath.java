package dev.flarelog.vstuff.internal.rendering;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

/**
 * One rope's centre line for one frame, relative to the camera: smoothed points, a twist-free frame at each point,
 * arc length and light. Built once per rope per frame; renderers only read it.
 * <p>
 * Each point has a tangent along the rope, a side vector and an up vector. The three are unit length and
 * perpendicular, with {@code up = side x tangent}.
 */
public final class RopePath {

    /**
     * Points closer together than this are merged, so tangents stay defined.
     */
    private static final double MIN_STEP = 1e-4;
    /**
     * Spans shorter than this get one sample: smoothing them only adds vertices.
     */
    private static final double SHORT_SPAN = 0.05;
    /**
     * How much of the way the first frame turns toward "flat" (side level with the ground) each frame. Small, so it's
     * invisible from one frame to the next, but it stops twist from building up over time.
     */
    private static final double SEED_RELAX = 0.05;

    private final Vector3d[] points;
    private final Vector3d[] tangents;
    private final Vector3d[] sides;
    private final Vector3d[] ups;
    private final double[] distances;
    private final double[] material;
    private final int[] light;

    private RopePath(Vector3d[] points, Vector3d[] tangents, Vector3d[] sides, Vector3d[] ups, double[] distances, double[] material, int[] light) {
        this.points = points;
        this.tangents = tangents;
        this.sides = sides;
        this.ups = ups;
        this.distances = distances;
        this.material = material;
        this.light = light;
    }

    /**
     * @param controls       rope points in order (anchor, body centres, anchor), relative to the camera
     * @param controlUps     per control point, the "up" the rope should have there (from the body's rotation), or null
     *                       entries where there is none. Pass null to use parallel transport everywhere.
     * @param samplesPerSpan points generated between two control points
     * @param seedSide       the first point's side vector from last frame, so the roll carries over. Null on the first frame.
     * @param seedTangent    the first point's tangent from last frame, to carry seedSide over to this frame's tangent
     * @param bodyMaterial   per control point, where that body sits along the rope's material in blocks (NaN for the
     *                       anchors). Null to measure texture from the first anchor instead.
     * @param camera         camera position, to turn points back into world positions for light
     * @return null if the rope has no length to draw
     */
    public static @Nullable RopePath build(List<Vector3d> controls, @Nullable List<Vector3d> controlUps, int samplesPerSpan,
                                           @Nullable Vector3d seedSide, @Nullable Vector3d seedTangent, @Nullable double[] bodyMaterial,
                                           BlockAndTintGetter level, Vec3 camera) {
        int n = controls.size();
        if (n < 2) return null;

        // 1. Smooth: centripetal Catmull-Rom through the control points. Remember which span and how far along it
        //    each sample is, for interpolating body ups later.
        List<Vector3d> pts = new ArrayList<>();
        List<Integer> spanOf = new ArrayList<>();
        List<Double> fracOf = new ArrayList<>();
        for (int i = 0; i < n - 1; i++) {
            Vector3d p1 = controls.get(i);
            Vector3d p2 = controls.get(i + 1);
            Vector3d p0 = i > 0 ? controls.get(i - 1) : reflect(p1, p2);
            Vector3d p3 = i + 2 < n ? controls.get(i + 2) : reflect(p2, p1);
            int steps = p1.distance(p2) < SHORT_SPAN ? 1 : Math.max(1, samplesPerSpan);
            for (int s = 0; s < steps; s++) {
                double f = (double) s / steps;
                addPoint(pts, spanOf, fracOf, s == 0 ? new Vector3d(p1) : catmullRom(p0, p1, p2, p3, f), i, f);
            }
        }
        // Always end exactly on the last anchor.
        Vector3d last = new Vector3d(controls.get(n - 1));
        if (!pts.isEmpty() && pts.get(pts.size() - 1).distance(last) < MIN_STEP) {
            pts.set(pts.size() - 1, last);
            spanOf.set(spanOf.size() - 1, n - 2);
            fracOf.set(fracOf.size() - 1, 1.0);
        } else {
            addPoint(pts, spanOf, fracOf, last, n - 2, 1.0);
        }

        int m = pts.size();
        if (m < 2) return null;
        Vector3d[] points = pts.toArray(new Vector3d[0]);

        // 2. Tangents from neighbouring points.
        Vector3d[] tangents = new Vector3d[m];
        for (int i = 0; i < m; i++) {
            Vector3d prev = points[Math.max(i - 1, 0)];
            Vector3d next = points[Math.min(i + 1, m - 1)];
            tangents[i] = new Vector3d(next).sub(prev).normalize();
        }

        // 3. Frames: parallel transport along the rope, starting from last frame's first frame carried over in time.
        Vector3d[] sides = new Vector3d[m];
        Vector3d[] ups = new Vector3d[m];
        sides[0] = firstSide(seedSide, seedTangent, tangents[0]);
        ups[0] = new Vector3d(sides[0]).cross(tangents[0]).normalize();
        for (int i = 1; i < m; i++) {
            sides[i] = transport(sides[i - 1], tangents[i - 1], tangents[i]);
            ups[i] = new Vector3d(sides[i]).cross(tangents[i]).normalize();
        }

        // 4. Optional: take "up" from the bodies instead, for belts and other ropes whose faces must follow the bodies.
        if (controlUps != null) applyBodyUps(controlUps, tangents, sides, ups, spanOf, fracOf);

        // 5. Arc length.
        double[] distances = new double[m];
        for (int i = 1; i < m; i++) {
            distances[i] = distances[i - 1] + points[i].distance(points[i - 1]);
        }

        // 6. Material coordinate at each point, for the texture.
        double[] material = materialCoordinates(bodyMaterial, n, distances, spanOf);

        // 7. Light at each point. ...
        int[] light = new int[m];
        boolean[] solid = new boolean[m];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < m; i++) {
            pos.set(points[i].x + camera.x, points[i].y + camera.y, points[i].z + camera.z);
            light[i] = LevelRenderer.getLightColor(level, pos);
            solid[i] = level.getBlockState(pos).isSolidRender(level, pos);
        }
        fillSolid(light, solid);

        return new RopePath(points, tangents, sides, ups, distances, material, light);
    }

    /**
     * Each body keeps its material coordinate; points between two bodies are spread by arc length. An anchor's
     * coordinate is the next body's minus the distance to it, so rope looks like it comes out of (or goes into) the
     * anchor as a winch turns.
     */
    private static double[] materialCoordinates(@Nullable double[] bodyMaterial, int n, double[] distances, List<Integer> spanOf) {
        int m = distances.length;
        if (bodyMaterial == null || n < 3) return distances.clone(); // no bodies to pin to

        // Arc length where each control point's span starts, and where the path ends.
        double[] spanStart = new double[n];
        java.util.Arrays.fill(spanStart, Double.NaN);
        for (int i = m - 1; i >= 0; i--) spanStart[spanOf.get(i)] = distances[i];
        spanStart[n - 1] = distances[m - 1];
        for (int i = n - 2; i >= 0; i--) if (Double.isNaN(spanStart[i])) spanStart[i] = spanStart[i + 1]; // merged-away span

        double[] coord = new double[n];
        for (int i = 1; i < n - 1; i++) coord[i] = bodyMaterial[i];
        coord[0] = coord[1] - (spanStart[1] - spanStart[0]);
        coord[n - 1] = coord[n - 2] + (spanStart[n - 1] - spanStart[n - 2]);

        double[] material = new double[m];
        for (int i = 0; i < m; i++) {
            int span = Math.min(spanOf.get(i), n - 2);
            double start = spanStart[span], end = spanStart[span + 1];
            double f = end > start ? (distances[i] - start) / (end - start) : 0;
            material[i] = coord[span] + (coord[span + 1] - coord[span]) * f;
        }
        return material;
    }

    /**
     * The first frame's side vector. Last frame's is turned by the rotation that took last frame's first tangent to
     * this one, so the roll follows the rope through time the same way it follows it along its length. Projecting it
     * instead flipped the whole rope over when the end near the anchor swung past it. Then it is nudged a little toward
     * flat, so twist from the rope's motion can't build up into a slow full turn.
     */
    private static Vector3d firstSide(@Nullable Vector3d seedSide, @Nullable Vector3d seedTangent, Vector3d tangent) {
        if (seedSide == null || seedTangent == null) return defaultSide(tangent);
        Vector3d side = transport(seedSide, seedTangent, tangent);

        if (Math.abs(tangent.y) < 0.9) {
            Vector3d flat = defaultSide(tangent);
            if (flat.dot(side) < 0) flat.negate(); // a rope looks the same rolled half a turn: turn the short way
            Vector3d relaxed = perpendicular(new Vector3d(side).lerp(flat, SEED_RELAX), tangent);
            if (relaxed != null) side = relaxed;
        }
        return side;
    }

    /**
     * Texture V at a point, for a texture repeating vPerBlock times per block. It follows the rope's material, not
     * the distance from the first anchor, so it moves along with the bodies when winches move rope through. Offset by
     * a whole number of repeats to stay small, so float precision holds however much rope has passed through.
     */
    public float textureV(int i, float vPerBlock) {
        double base = Math.floor(material[0] * vPerBlock);
        return (float) (material[i] * vPerBlock - base);
    }

    /**
     * Carries a side vector from a point with tangent {@code from} to one with tangent {@code to}, without twisting it.
     * For a hairpin (the tangent turns almost all the way round) the rotation between the tangents has no
     * well-defined axis and would spin the frame, so the side is just kept and made perpendicular again.
     */
    private static Vector3d transport(Vector3d side, Vector3d from, Vector3d to) {
        Vector3d carried = from.dot(to) > -0.9
                ? new Quaterniond().rotateTo(from, to).transform(new Vector3d(side))
                : new Vector3d(side);
        Vector3d s = perpendicular(carried, to);
        return s != null ? s : defaultSide(to);
    }

    private static void addPoint(List<Vector3d> pts, List<Integer> spanOf, List<Double> fracOf, Vector3d p, int span, double frac) {
        if (!pts.isEmpty() && pts.get(pts.size() - 1).distance(p) < MIN_STEP) return;
        pts.add(p);
        spanOf.add(span);
        fracOf.add(frac);
    }

    /**
     * Point on the centripetal Catmull-Rom curve between p1 and p2, at fraction u. Never loops or overshoots.
     */
    private static Vector3d catmullRom(Vector3d p0, Vector3d p1, Vector3d p2, Vector3d p3, double u) {
        double t0 = 0;
        double t1 = t0 + knot(p0, p1);
        double t2 = t1 + knot(p1, p2);
        double t3 = t2 + knot(p2, p3);
        double t = t1 + (t2 - t1) * u;

        Vector3d a1 = mix(p0, p1, t0, t1, t);
        Vector3d a2 = mix(p1, p2, t1, t2, t);
        Vector3d a3 = mix(p2, p3, t2, t3, t);
        Vector3d b1 = mix(a1, a2, t0, t2, t);
        Vector3d b2 = mix(a2, a3, t1, t3, t);
        return mix(b1, b2, t1, t2, t);
    }

    /**
     * Centripetal knot spacing: square root of the distance.
     */
    private static double knot(Vector3d a, Vector3d b) {
        return Math.max(Math.sqrt(a.distance(b)), 1e-4);
    }

    private static Vector3d mix(Vector3d a, Vector3d b, double ta, double tb, double t) {
        return new Vector3d(a).lerp(b, (t - ta) / (tb - ta));
    }

    /**
     * Mirror of b through a: the made-up control point beyond an end of the rope.
     */
    private static Vector3d reflect(Vector3d a, Vector3d b) {
        return new Vector3d(a).mul(2).sub(b);
    }

    /**
     * v with its tangent part removed, normalised. Null if v lies along the tangent.
     */
    private static @Nullable Vector3d perpendicular(Vector3d v, Vector3d tangent) {
        Vector3d p = new Vector3d(v).sub(new Vector3d(tangent).mul(v.dot(tangent)));
        return p.lengthSquared() < 1e-12 ? null : p.normalize();
    }

    /**
     * A side vector from world up, for the first frame and for degenerate cases.
     */
    private static Vector3d defaultSide(Vector3d tangent) {
        Vector3d side = Math.abs(tangent.y) > 0.9
                ? new Vector3d(1, 0, 0)
                : new Vector3d(tangent).cross(0, 1, 0);
        Vector3d p = perpendicular(side, tangent);
        return p != null ? p : new Vector3d(0, 0, 1);
    }

    private static void applyBodyUps(List<Vector3d> controlUps, Vector3d[] tangents, Vector3d[] sides, Vector3d[] ups,
                                     List<Integer> spanOf, List<Double> fracOf) {
        int n = controlUps.size();
        Vector3d[] filled = new Vector3d[n];
        for (int i = 0; i < n; i++) filled[i] = controlUps.get(i);
        // Anchors have no body: borrow the nearest body's up. No bodies at all: keep parallel transport.
        for (int i = 1; i < n; i++) if (filled[i] == null) filled[i] = filled[i - 1];
        for (int i = n - 2; i >= 0; i--) if (filled[i] == null) filled[i] = filled[i + 1];
        if (filled[0] == null) return;

        for (int i = 0; i < tangents.length; i++) {
            int span = spanOf.get(i);
            Vector3d a = filled[span];
            Vector3d b = filled[Math.min(span + 1, n - 1)];
            // A belt looks the same upside down, so never interpolate through zero.
            Vector3d bFacing = a.dot(b) < 0 ? new Vector3d(b).negate() : b;
            Vector3d up = perpendicular(new Vector3d(a).lerp(bFacing, fracOf.get(i)), tangents[i]);
            if (up == null) continue; // body up lies along the rope here: keep the transported frame
            ups[i] = up;
            sides[i] = new Vector3d(tangents[i]).cross(up).normalize();
        }
    }

    private static void fillSolid(int[] light, boolean[] solid) {
        int m = light.length;
        int[] forward = new int[m];
        int[] backward = new int[m];
        int lastValid = -1;
        for (int i = 0; i < m; i++) {
            if (!solid[i]) lastValid = light[i];
            forward[i] = lastValid;
        }
        lastValid = -1;
        for (int i = m - 1; i >= 0; i--) {
            if (!solid[i]) lastValid = light[i];
            backward[i] = lastValid;
        }
        for (int i = 0; i < m; i++) {
            if (!solid[i]) continue;
            int a = forward[i], b = backward[i];
            if (a < 0 && b < 0) continue; // the whole rope is buried: keep what it read
            if (a < 0) a = b;
            if (b < 0) b = a;
            light[i] = LightTexture.pack(
                    Math.max(LightTexture.block(a), LightTexture.block(b)),
                    Math.max(LightTexture.sky(a), LightTexture.sky(b)));
        }
    }

    public int size() {
        return points.length;
    }

    public Vector3d point(int i) {
        return points[i];
    }

    public Vector3d tangent(int i) {
        return tangents[i];
    }

    public Vector3d side(int i) {
        return sides[i];
    }

    public Vector3d up(int i) {
        return ups[i];
    }

    /**
     * Distance along the rope from the first point, in blocks.
     */
    public double distance(int i) {
        return distances[i];
    }

    public int light(int i) {
        return light[i];
    }

    public double length() {
        return distances[distances.length - 1];
    }
}
