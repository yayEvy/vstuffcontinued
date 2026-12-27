package dev.flarelog.vstuff.content.ropes.type;

import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.ropes.Rope;
import dev.flarelog.vstuff.content.ropes.RopeFactory;
import dev.flarelog.vstuff.content.ropes.RopeManager;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.type.data.JointValuesContext;
import dev.flarelog.vstuff.internal.utility.RopeUtil;
import lombok.Getter;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.jexl3.MapContext;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.bodies.ServerVsBody;
import org.valkyrienskies.core.api.bodies.shape.BodyShapeData;
import org.valkyrienskies.core.internal.world.VsiPhysLevel;
import org.valkyrienskies.core.internal.world.VsiServerShipWorld;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static dev.flarelog.vstuff.content.ropes.Rope.feedIndex;

public class WinchHandler {

    private static final double FEED_REMOVE = 0.6;
    private static final double FEED_ADD = 2.0;
    private static final int MAX_CHANGES_PER_TICK = 16;
    private static final int MIN_BODIES = 1;

    @Getter private volatile int pendingEnd = 0;
    @Getter private volatile boolean changePending = false;
    @Getter private volatile List<Long> pendingBodies = null;

    private final Rope rope;

    public WinchHandler(Rope rope) {
        this.rope = rope;
    }

    public void tick(VsiPhysLevel level, ServerLevel serverLevel, RopeManager manager) {
        List<Long> pending = this.pendingBodies;
        if (pending != null && RopeUtil.allPresent(level, pending)) {
            applyInsert(pendingEnd, level, serverLevel, manager, pending);
        }

        float link = rope.linkLength();
        for (int end = 0; end <= 1; end++) {
            if (changePending && end == pendingEnd) continue; // rope end's insert is still running
            float feed = rope.getFeed(end);
            if (feed > FEED_ADD * link) {
                if (changePending) continue; // one insert at a time: rope end waits
                int k = (int) Math.min(MAX_CHANGES_PER_TICK, Math.floor((feed - link) / link));
                if (k > 0) requestInsert(end, k, serverLevel);
            } else if (feed < FEED_REMOVE * link) {
                int removable = rope.bodyCount() - MIN_BODIES;
                int k = Math.min(Math.min(removable, MAX_CHANGES_PER_TICK), (int) Math.ceil((link - feed) / link));
                if (k > 0) applyRemove(end, k, level, serverLevel, manager);
            }
        }

        // Both ends can reel in towards the last bodies at once; whichever removes second may find none
        // left. Never build a feed joint shorter than FEED_REMOVE links: give the length back instead.
        for (int end = 0; end <= 1; end++) {
            float feed = rope.getFeed(end);
            if (feed < FEED_REMOVE * link) {
                float raised = (float) (FEED_REMOVE * link);
                rope.addLength(raised - feed);
                rope.setFeed(end, raised);
            }
        }

        List<RopeSegment> segs = rope.getSegments();
        if (rope.getEnd0().isDirty() || rope.getEnd1().isDirty()) {
            int count = segs.size();
            if (rope.getEnd0().isDirty()) RopeUtil.rebuildJoints(rope, level, segs, feedIndex(0, count));
            if (rope.getEnd1().isDirty() && !(rope.getEnd0().isDirty() && count == 1)) RopeUtil.rebuildJoints(rope, level, segs, feedIndex(1, count));
            rope.getEnd0().setDirty(false);
            rope.getEnd1().setDirty(false);
        }
    }

    /**
     * @return the change actually applied
     */
    public float extend(int end, float delta, float maxLength) {
        if (delta == 0) return 0;

        float link = rope.linkLength();
        float feed = rope.getFeed(end);
        float target = feed + delta;
        if (delta > 0) {
            target = Math.min(target, feed + Math.max(0, maxLength - rope.getLength()));
        } else {
            boolean canRemove = rope.bodyCount() > MIN_BODIES && !(changePending && end == pendingEnd);
            float floor = canRemove ? 0.05f * link : (float) (FEED_REMOVE * link);
            target = Math.max(target, Math.min(floor, feed));
        }

        float applied = target - feed;
        if (Math.abs(applied) < 1e-6f) return 0;
        rope.setFeed(end, target);
        rope.addLength(applied);
        return applied;
    }

    private void requestInsert(int end, int k, ServerLevel serverLevel) {
        changePending = true;
        pendingEnd = end;
        serverLevel.getServer().execute(() -> createInsertBodies(end, k, serverLevel));
    }

    private void createInsertBodies(int end, int k, ServerLevel level) {
        if (rope.isRemoved()) {
            changePending = false;
            return;
        }

        List<RopeSegment> segs = rope.getSegments();
        RopeSegment feedSeg = segs.get(feedIndex(end, segs.size()));
        LocalPosAndBodyId anchor = end == 0 ? feedSeg.pos0() : feedSeg.pos1();
        LocalPosAndBodyId far = end == 0 ? feedSeg.pos1() : feedSeg.pos0();

        VsiServerShipWorld world = VSGameUtilsKt.getShipObjectWorld(level);
        Vector3d anchorPos = RopeUtil.worldPos(world, anchor);
        Vector3d farPos = RopeUtil.worldPos(world, far);
        ServerVsBody farBody = far.id() == null ? null : world.getAllBodies().getById(far.id());
        Vector3dc velocity = farBody != null ? farBody.getVelocity() : new Vector3d();

        double d = farPos.distance(anchorPos);
        if (d < 1e-6) {
            changePending = false;
            return;
        }
        Vector3d towardAnchor = new Vector3d(anchorPos).sub(farPos).div(d);
        // Taut rope: one link apart. Slack rope: spread evenly, so no body lands past the winch.
        double step = Math.min(rope.linkLength(), d / (k + 1));
        Vector3d towardEnd1 = end == 0 ? new Vector3d(towardAnchor).negate() : towardAnchor;

        BodyShapeData shape;
        try {
            shape = rope.getType().bodyData().getShape(new MapContext(
                    JointValuesContext.of(rope.getSpacing(), segs.size() + k, rope.getType().sag(), rope.defaultEndLength()).toMap()));
        } catch (Exception e) {
            VStuff.LOGGER.error("Rope {}: cannot build body shape for winch insert: {}", rope.getRopeId(), e.getMessage());
            changePending = false;
            return;
        }
        Quaterniond rotation = RopeFactory.bodyRotation(rope.getType(), towardEnd1);

        List<Long> ids = new ArrayList<>(k);
        for (int j = 1; j <= k; j++) {
            Vector3d pos = new Vector3d(towardAnchor).mul(step * j).add(farPos);
            ServerVsBody body = RopeFactory.createSegmentBody(level, pos, rope.getType(), shape, rotation, velocity);
            if (body == null) { // undo: all or nothing
                for (Long id : ids) RopeUtil.deleteBody(world, id);
                changePending = false;
                return;
            }
            ids.add(body.getId());
        }
        this.pendingBodies = ids;
    }

    private void applyInsert(int end, VsiPhysLevel level, ServerLevel serverLevel, RopeManager manager, List<Long> created) {
        this.pendingBodies = null;

        // The winch may have reeled in while the bodies were being created: only use as many as the feed
        // still needs, keeping the ones nearest the far side, and delete the rest.
        float link = rope.linkLength();
        int needed = (int) Math.max(0, Math.min(created.size(), Math.floor((rope.getFeed(end) - link) / link)));
        List<Long> ids = new ArrayList<>(created.subList(0, needed));
        List<Long> unused = new ArrayList<>(created.subList(needed, created.size()));
        if (!unused.isEmpty()) {
            serverLevel.getServer().execute(() -> {
                VsiServerShipWorld world = VSGameUtilsKt.getShipObjectWorld(serverLevel);
                for (Long id : unused) RopeUtil.deleteBody(world, id);
            });
        }
        if (ids.isEmpty()) {
            this.changePending = false;
            return;
        }
        int k = ids.size();

        List<RopeSegment> old = rope.getSegments();
        int fi = feedIndex(end, old.size());
        RopeSegment feedSeg = old.get(fi);

        // The replacement chain, in rope order (posData0 toward posData1).
        List<RopeSegment> chain = new ArrayList<>(k + 1);
        LocalPosAndBodyId prev = feedSeg.pos0();
        if (end == 0) {
            // anchor0 -> newest (nearest the winch) ... -> first created -> far
            for (int j = k - 1; j >= 0; j--) {
                LocalPosAndBodyId body = RopeUtil.bodyCentre(ids.get(j));
                chain.add(new RopeSegment(prev, body));
                prev = body;
            }
        } else {
            // far -> first created ... -> newest (nearest the winch) -> anchor1
            for (int j = 0; j < k; j++) {
                LocalPosAndBodyId body = RopeUtil.bodyCentre(ids.get(j));
                chain.add(new RopeSegment(prev, body));
                prev = body;
            }
        }
        chain.add(new RopeSegment(prev, feedSeg.pos1()));

        List<RopeSegment> next = new ArrayList<>(old);
        next.remove(fi);
        next.addAll(fi, chain);

        rope.setFeed(end, rope.getFeed(end) - k * link); // the total length is unchanged: k links replace k links of feed

        // Join the new segments before dropping the old feed joint, so the rope is never loose.
        RopeUtil.addJoints(rope, level, next, fi, fi + chain.size());
        RopeUtil.removeJoints(level, feedSeg);
        rope.setSegments(new CopyOnWriteArrayList<>(next));

        if (!rope.getType().selfCollision()) RopeUtil.disableCollisions(rope, level, ids);
        this.changePending = false;

        serverLevel.getServer().execute(() -> manager.ropeChanged(rope));
    }

    private void applyRemove(int end, int k, VsiPhysLevel level, ServerLevel serverLevel, RopeManager manager) {
        List<RopeSegment> old = rope.getSegments();
        int n = old.size();

        List<RopeSegment> gone;
        List<RopeSegment> next = new ArrayList<>(n - k);
        List<Long> bodies = new ArrayList<>(k);
        int mergedIndex;

        if (end == 0) {
            gone = new ArrayList<>(old.subList(0, k + 1));
            for (int i = 0; i < k; i++) bodies.add(old.get(i).pos1().id());
            next.add(new RopeSegment(old.get(0).pos0(), old.get(k).pos1()));
            next.addAll(old.subList(k + 1, n));
            mergedIndex = 0;
        } else {
            gone = new ArrayList<>(old.subList(n - k - 1, n));
            for (int i = n - k; i < n; i++) bodies.add(old.get(i).pos0().id());
            next.addAll(old.subList(0, n - k - 1));
            next.add(new RopeSegment(old.get(n - k - 1).pos0(), old.get(n - 1).pos1()));
            mergedIndex = next.size() - 1;
        }

        rope.setFeed(end, rope.getFeed(end) + k * rope.linkLength()); // the total length is unchanged: k links of feed replace k links

        RopeUtil.addJoints(rope, level, next, mergedIndex, mergedIndex + 1);
        for (RopeSegment seg : gone) RopeUtil.removeJoints(level, seg);
        rope.setSegments(new CopyOnWriteArrayList<>(next));

        serverLevel.getServer().execute(() -> {
            VsiServerShipWorld world = VSGameUtilsKt.getShipObjectWorld(serverLevel);
            for (Long id : bodies) RopeUtil.deleteBody(world, id);
            manager.ropeChanged(rope);
        });
    }

    public void cleanup(VsiServerShipWorld shipWorld) {
        List<Long> pending = this.pendingBodies; // created for an insert that never finished
        if (pending != null) {
            for (Long bodyId : pending) RopeUtil.deleteBody(shipWorld, bodyId);
            this.pendingBodies = null;
        }
    }
}
