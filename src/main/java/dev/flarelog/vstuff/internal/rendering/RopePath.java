package dev.flarelog.vstuff.internal.rendering;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

/**
 * A whole rope's centre line, ready to draw. Built once per rope per frame and shared by every renderer.
 * <ul>
 *   <li>Positions are camera-relative.</li>
 *   <li>Each point has a frame (tangent, normal, binormal). Frames are parallel-transported from the
 *       first point, so the cross-section never flips or twists on its own.</li>
 *   <li>Inner points use the average of the two neighbouring directions, so the two pieces that meet
 *       at a joint share one ring of vertices: no cracks, no gap filling.</li>
 *   <li>Distance runs along the whole rope, so textures flow across joints.</li>
 *   <li>Light is sampled once per point. Long pieces get extra points so light does not smear.</li>
 * </ul>
 */
public final class RopePath {

    public final int size;
    public final Vector3d[] pos;
    public final Vector3d[] tangent;
    public final Vector3d[] normal;
    public final Vector3d[] binormal; // tangent x normal
    public final double[] distance;
    public final int[] light;

    private RopePath(int size) {
        this.size = size;
        this.pos = new Vector3d[size];
        this.tangent = new Vector3d[size];
        this.normal = new Vector3d[size];
        this.binormal = new Vector3d[size];
        this.distance = new double[size];
        this.light = new int[size];
    }

    /**
     * @param worldPoints the rope's joint points in order, in world space
     * @param seedNormal  this rope's first normal from the previous frame, so the rope keeps its roll; may be null
     * @param maxPiece    pieces longer than this get extra points (for lighting)
     * @return null if there are fewer than two distinct points
     */
    public static @Nullable RopePath build(List<Vector3d> worldPoints, Vec3 camera, Level level, @Nullable Vector3d seedNormal, double maxPiece) {
        List<Vector3d> points = subdivide(worldPoints, maxPiece);
        if (points.size() < 2) return null;

        RopePath p = new RopePath(points.size());
        sampleLight(p, points, level);

        for (int i = 0; i < p.size; i++) {
            Vector3d w = points.get(i);
            p.pos[i] = new Vector3d(w.x - camera.x, w.y - camera.y, w.z - camera.z);
        }

        for (int i = 1; i < p.size; i++) {
            p.distance[i] = p.distance[i - 1] + p.pos[i].distance(p.pos[i - 1]);
        }

        for (int i = 0; i < p.size; i++) {
            Vector3d t = new Vector3d();
            if (i > 0) t.add(direction(p.pos[i - 1], p.pos[i]));
            if (i < p.size - 1) t.add(direction(p.pos[i], p.pos[i + 1]));
            if (t.lengthSquared() < 1e-12) { // the rope folds straight back on itself here
                t.set(direction(p.pos[Math.max(i - 1, 0)], p.pos[Math.min(i + 1, p.size - 1)]));
            }
            p.tangent[i] = t.normalize();
        }

        Vector3d first = seedNormal == null ? new Vector3d() : new Vector3d(seedNormal);
        perpendicularUnit(first, p.tangent[0]);
        p.normal[0] = first;

        Quaterniond turn = new Quaterniond();
        for (int i = 1; i < p.size; i++) {
            turn.rotationTo(p.tangent[i - 1], p.tangent[i]);
            Vector3d next = turn.transform(new Vector3d(p.normal[i - 1]));
            perpendicularUnit(next, p.tangent[i]); // removes drift
            p.normal[i] = next;
        }

        for (int i = 0; i < p.size; i++) {
            p.binormal[i] = new Vector3d(p.tangent[i]).cross(p.normal[i]).normalize();
        }
        return p;
    }

    /**
     * Drops duplicate points and splits long pieces into pieces of at most maxPiece.
     */
    private static List<Vector3d> subdivide(List<Vector3d> in, double maxPiece) {
        List<Vector3d> out = new ArrayList<>(in.size() * 2);
        for (Vector3d point : in) {
            if (out.isEmpty()) {
                out.add(point);
                continue;
            }
            Vector3d last = out.get(out.size() - 1);
            double length = last.distance(point);
            if (length < 1e-4) continue;
            int pieces = (int) Math.ceil(length / maxPiece);
            for (int k = 1; k < pieces; k++) {
                out.add(new Vector3d(last).lerp(point, (double) k / pieces));
            }
            out.add(point);
        }
        return out;
    }

    /**
     * One light sample per point. A point inside a solid block reads as dark, so it borrows
     * the brighter of its nearest open neighbours instead.
     */
    private static void sampleLight(RopePath p, List<Vector3d> points, Level level) {
        BlockPos.MutableBlockPos block = new BlockPos.MutableBlockPos();
        boolean[] solid = new boolean[p.size];

        for (int i = 0; i < p.size; i++) {
            Vector3d w = points.get(i);
            block.set(w.x, w.y, w.z);
            BlockState state = level.getBlockState(block);
            p.light[i] = LevelRenderer.getLightColor(level, block);
            solid[i] = state.getLightBlock(level, block) > 0 && state.isCollisionShapeFullBlock(level, block);
        }

        int lastOpen = p.light[0];
        for (int i = 0; i < p.size; i++) {
            if (solid[i]) p.light[i] = lastOpen;
            else lastOpen = p.light[i];
        }

        lastOpen = p.light[p.size - 1];
        for (int i = p.size - 1; i >= 0; i--) {
            if (solid[i]) {
                p.light[i] = LightTexture.pack(Math.max(LightTexture.block(p.light[i]), LightTexture.block(lastOpen)), Math.max(LightTexture.sky(p.light[i]), LightTexture.sky(lastOpen)));
            } else {
                lastOpen = p.light[i];
            }
        }
    }

    private static Vector3d direction(Vector3d from, Vector3d to) {
        return new Vector3d(to).sub(from).normalize();
    }

    /**
     * Makes v a unit vector perpendicular to t. Falls back to world up (or +X) if v is unusable.
     */
    private static void perpendicularUnit(Vector3d v, Vector3d t) {
        v.fma(-v.dot(t), t);
        if (v.lengthSquared() < 1e-8) {
            if (Math.abs(t.y) < 0.9) v.set(0, 1, 0);
            else v.set(1, 0, 0);
            v.fma(-v.dot(t), t);
        }
        v.normalize();
    }
}
