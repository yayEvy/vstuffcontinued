package dev.flarelog.vstuff.internal.utility;

import com.mojang.datafixers.util.Either;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.ropes.Rope;
import dev.flarelog.vstuff.content.ropes.RopeManager;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.style.RopeStyleManager;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.content.ropes.type.data.JointValuesContext;
import dev.flarelog.vstuff.index.VStuffItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3d;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.bodies.PhysVsBody;
import org.valkyrienskies.core.api.bodies.ServerVsBody;
import org.valkyrienskies.core.api.bodies.shape.BodyShapeData;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.world.PhysLevel;
import org.valkyrienskies.core.internal.joints.VSJoint;
import org.valkyrienskies.core.internal.joints.VSJointPose;
import org.valkyrienskies.core.internal.world.VsiPhysLevel;
import org.valkyrienskies.core.internal.world.VsiServerShipWorld;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class RopeUtil {

    public static double BODY_LINEAR_DAMPING = 0.5;
    public static double BODY_ANGULAR_DAMPING = 50.0;

    private static final double PICK_RADIUS = 0.25;

    public static void addStyleToTag(ItemStack stack, ResourceKey<RopeStyle> style) {
        stack.getOrCreateTag().put("style", RopeStyle.keyToTag(style));
    }

    public static void createRopeDrop(Player player, ResourceKey<RopeStyle> style) {
        ItemStack ropeStack = new ItemStack(VStuffItems.ROPE.get());

        RopeUtil.addStyleToTag(ropeStack, style);

        player.drop(ropeStack, false);
    }

    public static void createRopeDrop(ServerLevel serverLevel, BlockPos pos, ResourceKey<RopeStyle> style) {
        Vector3d worldPos = PositionUtils.getWorldPos(serverLevel, pos);

        ItemStack ropeStack = new ItemStack(VStuffItems.ROPE.get());

        addStyleToTag(ropeStack, style);

        ItemEntity ropeDrop = new ItemEntity(
                serverLevel,
                worldPos.x,
                worldPos.y + 0.5,
                worldPos.z,
                ropeStack
        );

        serverLevel.addFreshEntity(ropeDrop);
    }

    public static void createRopeDrop(ServerLevel serverLevel, BlockPos pos) {
        createRopeDrop(serverLevel, pos, RopeStyleManager.DEFAULT_KEY);
    }

    /*
    clears tag then puts the style back if there was one
     */
    public static void resetTag(ItemStack stack) {
        ResourceKey<RopeStyle> lastStyle = null;
        if (stack.getOrCreateTag().contains("style", Tag.TAG_STRING)) {
            lastStyle = RopeStyle.tagToKey(stack.getTag().get("style"));
        }

        stack.setTag(null);

        if (lastStyle != null) {
            addStyleToTag(stack, lastStyle);
        }
    }

    public static Component getRopeItemNameWithStyle(Item item, ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains("style", Tag.TAG_STRING)) addStyleToTag(stack, RopeStyleManager.DEFAULT_KEY);
        ResourceLocation location = RopeStyle.tagToKey(tag.get("style")).location();
        return Component.translatable(item.getDescriptionId(stack))
                .append(" (")
                .append(Component.translatable("ropestyle." + location.getNamespace() + "." + location.getPath())) // this should always be the correct translation key
                .append(")");
    }

    public record RopeHit(Rope rope, int segment, double distance, Vector3d point) {}

    public static @Nullable Integer findRopeId(ServerLevel level, Player player) {
        RopeHit hit = raycastRope(level, player);
        return hit == null ? null : hit.rope().getRopeId();
    }

    public static @Nullable Rope findPhysRope(ServerLevel level, Player player) {
        RopeHit hit = raycastRope(level, player);
        return hit == null ? null : hit.rope();
    }

    /**
     * The rope the player is looking at: the first one along their view within reach, not through blocks. Tests every
     * segment between the anchors and body centres, so it follows the rope's actual shape.
     */
    public static @Nullable RopeHit raycastRope(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0f);
        double reach = player.getBlockReach();

        // Stop at the first block in the way.
        Vec3 end = eye.add(look.scale(reach));
        BlockHitResult block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) reach = block.getLocation().distanceTo(eye);

        Vector3d rayStart = new Vector3d(eye.x, eye.y, eye.z);
        Vector3d rayEnd = new Vector3d(look.x, look.y, look.z).mul(reach).add(rayStart);

        VsiServerShipWorld shipWorld = VSGameUtilsKt.getShipObjectWorld(level);
        RopeHit best = null;
        for (Rope rope : RopeManager.get(level).getRopeList()) {
            List<RopeSegment> segments = rope.getSegments();
            for (int i = 0; i < segments.size(); i++) {
                Vector3d a = serverWorldPos(shipWorld, segments.get(i).pos0());
                Vector3d b = serverWorldPos(shipWorld, segments.get(i).pos1());
                double[] st = closestParams(rayStart, rayEnd, a, b);
                Vector3d onRay = new Vector3d(rayStart).lerp(rayEnd, st[0]);
                Vector3d onRope = new Vector3d(a).lerp(b, st[1]);
                if (onRay.distance(onRope) > PICK_RADIUS) continue;

                double along = st[0] * reach;
                if (best == null || along < best.distance()) best = new RopeHit(rope, i, along, onRope);
            }
        }
        return best;
    }

    /** World position of a rope point on the server: world, ship or rope body. */
    private static Vector3d serverWorldPos(VsiServerShipWorld shipWorld, LocalPosAndBodyId p) {
        if (p.id() == null) return new Vector3d(p.pos());
        ServerVsBody body = shipWorld.getAllBodies().getById(p.id());
        if (body == null) return new Vector3d(p.pos());
        return body.getKinematics().getTransform().getToWorld().transformPosition(p.pos(), new Vector3d());
    }

    /**
     * Parameters (s, t), each from 0 to 1, of the closest points between segments p0-p1 and q0-q1.
     * Standard closest-points-between-segments, clamped to both segments.
     */
    private static double[] closestParams(Vector3d p0, Vector3d p1, Vector3d q0, Vector3d q1) {
        Vector3d d1 = new Vector3d(p1).sub(p0), d2 = new Vector3d(q1).sub(q0), r = new Vector3d(p0).sub(q0);
        double a = d1.dot(d1), e = d2.dot(d2), f = d2.dot(r);
        double s, t;
        if (a < 1e-12 && e < 1e-12) return new double[]{0, 0};
        if (a < 1e-12) {
            s = 0;
            t = clampToBetweenZeroAndOne(f / e);
        } else {
            double c = d1.dot(r);
            if (e < 1e-12) {
                t = 0;
                s = clampToBetweenZeroAndOne(-c / a);
            } else {
                double b = d1.dot(d2), denom = a * e - b * b;
                s = denom > 1e-12 ? clampToBetweenZeroAndOne((b * f - c * e) / denom) : 0;
                t = (b * s + f) / e;
                if (t < 0) { t = 0; s = clampToBetweenZeroAndOne(-c / a); }
                else if (t > 1) { t = 1; s = clampToBetweenZeroAndOne((b - c) / a); }
            }
        }
        return new double[]{s, t};
    }

    private static double clampToBetweenZeroAndOne(double v) {
        return Math.max(0, Math.min(1, v));
    }

    public static void playSound(ServerLevel serverLevel, BlockPos pos, SoundEvent sound) {
        serverLevel.playSound(
                null,
                pos,
                sound,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
        );
    }

    public static void updateSegmentJoints(VsiPhysLevel level, RopeSegment s, List<VSJoint> joints) {
        int count = Math.min(joints.size(), s.joints().size());
        for (int k = 0; k < count; k++) {
            level.updateJoint(s.joints().get(k).orThrow(), joints.get(k));
        }
    }

    /**
     * @param index seg index
     * @param count total segments
     */
    public static List<VSJoint> buildJoints(RopeType type, RopeSegment s, int index, int count, JointValuesContext ctx) {
        boolean first = index == 0;          // pos0 is the start anchor
        boolean last = index == count - 1;   // pos1 is the end anchor
        VSJointPose p0 = new VSJointPose(s.pos0().pos(), new Quaterniond());
        VSJointPose p1 = new VSJointPose(s.pos1().pos(), new Quaterniond());

        List<VSJoint> raw;
        if (first) {
            raw = type.getEndJointsWith(s.pos0().id(), p0, s.pos1().id(), p1, ctx, false, last);
        } else if (last) {
            raw = type.getEndJointsWith(s.pos1().id(), p1, s.pos0().id(), p0, ctx, true, false);
        } else {
            raw = type.getConnectingJointsWith(s.pos0().id(), p0, s.pos1().id(), p1, ctx);
        }
        return raw.stream().map(VSJoint::serialized).toList();
    }

    public static Vector3d physWorldPos(VsiPhysLevel level, LocalPosAndBodyId p) {
        if (p.id() == null) return new Vector3d(p.pos());
        PhysVsBody body = level.getBodyById(p.id());
        if (body != null) return body.getKinematics().getToWorld().transformPosition(p.pos(), new Vector3d());
        PhysShip ship = level.getShipById(p.id());
        if (ship != null) return ship.getShipToWorld().transformPosition(p.pos(), new Vector3d());
        return null;
    }

    public static void removeJoints(VsiPhysLevel level, RopeSegment seg) {
        seg.joints().forEach(j -> j.left().ifPresent(level::removeJoint));
    }

    public static boolean allPresent(PhysLevel level, List<Long> ids) {
        for (Long id : ids) {
            if (level.getBodyById(id) == null) return false;
        }
        return true;
    }

    public static LocalPosAndBodyId bodyCentre(Long id) {
        return new LocalPosAndBodyId(new Vector3d(), id);
    }

    public static Vector3d worldPos(VsiServerShipWorld world, LocalPosAndBodyId p) {
        if (p.id() == null) return new Vector3d(p.pos());
        ServerVsBody body = world.getAllBodies().getById(p.id());
        if (body == null) return new Vector3d(p.pos());
        return body.getKinematics().getTransform().getToWorld().transformPosition(p.pos(), new Vector3d());
    }

    public static void deleteBody(VsiServerShipWorld world, long id) {
        ServerVsBody body = world.getAllBodies().getById(id);
        if (body != null) world.deleteBody(body);
    }

    public static void rebuildJoints(Rope rope, VsiPhysLevel level, List<RopeSegment> segs, int index) {
        RopeSegment s = segs.get(index);
        updateSegmentJoints(level, s, buildJoints(rope.getType(), s, index, segs.size(), rope.contextFor(index, segs.size())));
    }

    /**
     * Builds and adds the joints of segments [from, to) of the given list. A joint VS refuses is logged and skipped.
     */
    public static void addJoints(Rope rope, VsiPhysLevel level, List<RopeSegment> segs, int from, int to) {
        int count = segs.size();
        for (int i = from; i < to; i++) {
            RopeSegment seg = segs.get(i);
            CopyOnWriteArrayList<Either<Integer, VSJoint>> created = new CopyOnWriteArrayList<>();
            for (VSJoint joint : buildJoints(rope.getType(), seg, i, count, rope.contextFor(i, count))) {
                int id = level.addJoint(joint);
                if (id == -1) {
                    VStuff.LOGGER.warn("Rope {}: VS refused a joint while resizing; skipping it", rope.getRopeId());
                    continue;
                }
                created.add(Either.left(id));
            }
            seg.joints(created);
        }
    }

    public static void disableCollisions(Rope rope, VsiPhysLevel level, List<Long> newBodies) {
        List<Long> all = rope.getSegmentBodyIds();
        for (Long a : newBodies) {
            for (Long b : all) {
                if (!a.equals(b)) level.disableCollisionBetween(a, b);
            }
        }
    }

    /**
     * Damping (capped at 90% of the motion per step)
     */
    public static void applyDamping(Rope rope, VsiPhysLevel level, double dt) {
        if (dt <= 0) return;
        double linear = Math.min(BODY_LINEAR_DAMPING, 0.9 / dt);
        double angular = Math.min(BODY_ANGULAR_DAMPING, 0.9 / dt);

        Matrix3d rotation = new Matrix3d();
        Matrix3d worldInertia = new Matrix3d();
        Matrix3d rotationT = new Matrix3d();
        Vector3d force = new Vector3d();
        Vector3d torque = new Vector3d();
        for (Long id : rope.getSegmentBodyIds()) {
            PhysVsBody body = level.getBodyById(id);
            if (body == null) continue;

            Vector3dc v = body.getKinematics().getVelocity();
            Vector3dc w = body.getKinematics().getAngularVelocity();
            double mass = body.getInertiaData().getMass();

            // F = -c m v
            body.applyWorldForce(force.set(v).mul(-linear * mass), body.getKinematics().getPosition());

            // tau = -c I_world w, with I_world = R I_body R^T
            body.getKinematics().getTransform().getRotation().get(rotation);
            worldInertia.set(rotation).mul(body.getInertiaData().getInertiaTensor()).mul(rotationT.set(rotation).transpose());
            body.applyWorldTorque(worldInertia.transform(torque.set(w)).mul(-angular));
        }
    }

    public static boolean applyCollisionFilter(Rope rope, VsiPhysLevel level) {
        if (rope.getType().selfCollision()) return true;
        List<Long> ids = rope.getSegmentBodyIds();
        if (!allPresent(level, ids)) return false;
        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                level.disableCollisionBetween(ids.get(i), ids.get(j));
            }
        }
        return true;
    }

    public static Matrix3d boxInertia(double mass, BodyShapeData shape) {
        var aabb = shape.getAabb();
        double x = aabb.maxX() - aabb.minX();
        double y = aabb.maxY() - aabb.minY();
        double z = aabb.maxZ() - aabb.minZ();
        return new Matrix3d().scaling(
                mass * (y * y + z * z) / 12,
                mass * (x * x + z * z) / 12,
                mass * (x * x + y * y) / 12
        );
    }
}