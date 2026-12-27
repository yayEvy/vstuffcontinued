package dev.flarelog.vstuff.content.ropes;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.physics.VSUtil;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.type.JointValuesContext;
import dev.flarelog.vstuff.content.ropes.type.RopeStrength;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import dev.flarelog.vstuff.internal.utility.RopeUtil;
import lombok.AccessLevel;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.jexl3.MapContext;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.bodies.PhysVsBody;
import org.valkyrienskies.core.api.bodies.ServerVsBody;
import org.valkyrienskies.core.api.bodies.shape.BodyShapeData;
import org.valkyrienskies.core.api.ships.PhysShip;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.core.api.world.PhysLevel;
import org.valkyrienskies.core.internal.joints.VSJoint;
import org.valkyrienskies.core.internal.ships.VsiQueryableShipData;
import org.valkyrienskies.core.internal.world.VsiPhysLevel;
import org.valkyrienskies.core.internal.world.VsiServerShipWorld;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class Rope {

    public static final Codec<Rope> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("ropeId").forGetter(Rope::getRopeId),
            LocalPosAndBodyId.CODEC.fieldOf("posData0").forGetter(Rope::getPosData0),
            LocalPosAndBodyId.CODEC.fieldOf("posData1").forGetter(Rope::getPosData1),
            RopeType.CODEC.fieldOf("type").forGetter(Rope::getType),
            ResourceKey.codec(VStuffRegistries.ROPE_STYLE).fieldOf("style").forGetter(Rope::getStyleKey),
            RopeSegment.CODEC.listOf().fieldOf("segments").forGetter(Rope::getSegments),
            Codec.FLOAT.fieldOf("length").forGetter(Rope::getLength),
            Codec.FLOAT.fieldOf("spacing").forGetter(Rope::getSpacing),
            Codec.FLOAT.fieldOf("feed0").forGetter(Rope::getFeed0),
            Codec.FLOAT.fieldOf("feed1").forGetter(Rope::getFeed1),
            Codec.BOOL.fieldOf("winch0").forGetter(Rope::isWinch0),
            Codec.BOOL.fieldOf("winch1").forGetter(Rope::isWinch1)
    ).apply(instance, Rope::new));

    private static final double FEED_REMOVE = 0.6;
    private static final double FEED_ADD = 2.0;
    private static final int MAX_CHANGES_PER_TICK = 16;
    private static final int MIN_BODIES = 1;

    private final LocalPosAndBodyId posData0;
    private final LocalPosAndBodyId posData1;
    private final RopeType type;
    private final ResourceKey<RopeStyle> styleKey;
    private volatile CopyOnWriteArrayList<RopeSegment> segments;
    private volatile float length;
    private final float spacing;
    private volatile float feed0, feed1;
    private volatile boolean winch0, winch1;

    @Getter(AccessLevel.NONE) private volatile boolean feedDirty0 = false, feedDirty1 = false;
    @Getter(AccessLevel.NONE) private volatile int pendingEnd = 0;
    @Getter(AccessLevel.NONE) private volatile boolean changePending = false;
    @Getter(AccessLevel.NONE) private volatile List<Long> pendingBodies = null;
    @Getter(AccessLevel.NONE) private volatile boolean removed = false;

    private volatile float maxTension = 0;
    @Getter(AccessLevel.NONE) private List<RopeSegment> tensionSegs = null;
    @Getter(AccessLevel.NONE) private double[] prevStretch = new double[0];
    @Getter(AccessLevel.NONE) private int[] overloadTicks = new int[0];
    @Getter(AccessLevel.NONE) private volatile boolean breaking = false;
    private Integer ropeId;

    protected Rope(Integer ropeId, LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, List<RopeSegment> segments, float length, float spacing, float feed0, float feed1, boolean winch0, boolean winch1) {
        this(posData0, posData1, type, styleKey, new CopyOnWriteArrayList<>(segments), length, spacing);
        this.setRopeId(ropeId);
        this.feed0 = feed0;
        this.feed1 = feed1;
        this.winch0 = winch0;
        this.winch1 = winch1;
    }

    protected Rope(LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, CopyOnWriteArrayList<RopeSegment> segments, float length, float spacing) {
        this.posData0 = posData0;
        this.posData1 = posData1;
        this.styleKey = styleKey;
        this.type = type;
        this.segments = segments;
        this.length = length;
        this.spacing = spacing;
        this.feed0 = this.feed1 = RopeFactory.defaultEndLength(spacing, type.sag());
    }

    private static int feedIndex(int end, int count) {
        return end == 0 ? 0 : count - 1;
    }

    private static Vector3d physWorldPos(VsiPhysLevel level, LocalPosAndBodyId p) {
        if (p.id() == null) return new Vector3d(p.pos());
        PhysVsBody body = level.getBodyById(p.id());
        if (body != null) return body.getKinematics().getToWorld().transformPosition(p.pos(), new Vector3d());
        PhysShip ship = level.getShipById(p.id());
        if (ship != null) return ship.getShipToWorld().transformPosition(p.pos(), new Vector3d());
        return null;
    }

    public Rope setRopeId(Integer to) {
        if (ropeId != null) {
            VStuff.LOGGER.warn("Blocking attempt to set ropeId when it has already been set.");
        } else {
            this.ropeId = Objects.requireNonNull(to, "Cannot set ropeId to a null value!");
        }

        return this;
    }

    public boolean atBlockPos(BlockPos blockPos) {
        Vector3d pos = VectorConversionsMCKt.toJOMLD(blockPos);
        return this.posData0.pos().equals(pos) || this.posData1.pos().equals(pos);
    }

    public RopeStyle getStyle(RegistryAccess regAccess) {
        return regAccess.registryOrThrow(VStuffRegistries.ROPE_STYLE).get(styleKey);
    }

    public void cleanup(ServerLevel level) {
        this.removed = true;
        VsiServerShipWorld shipWorld = VSGameUtilsKt.getShipObjectWorld(level);

        for (RopeSegment seg : getSegments()) {
            seg.joints().forEach(j -> j.left()
                    .ifPresent(id -> VSUtil.getGTPA(level).removeJoint(id)));
        }
        for (Long bodyId : this.getSegmentBodyIds()) {
            if (bodyId != null) deleteBody(shipWorld, bodyId);
        }
        List<Long> pending = this.pendingBodies; // created for an insert that never finished
        if (pending != null) {
            for (Long bodyId : pending) deleteBody(shipWorld, bodyId);
            this.pendingBodies = null;
        }
        this.segments.clear();
    }

    public List<Long> getSegmentBodyIds() {
        List<RopeSegment> segs = this.segments;
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < segs.size() - 1; i++) {
            ids.add(segs.get(i).pos1().id());
        }
        return ids;
    }

    public boolean isWorldToWorld() {
        return this.posData0.id() == null && this.posData1.id() == null;
    }

    public boolean isAttachedToShip(ServerLevel level) {
        VsiQueryableShipData<Ship> allShips = VSGameUtilsKt.getAllShips(level);
        return allShips.contains(this.posData0.id()) || allShips.contains(this.posData1.id());
    }

    public boolean isAttachedToBlockPos(@NotNull BlockPos pos, @NotNull ServerLevel level) {
        VStuff.LOGGER.warn("{} {} {}", pos, this.posData0.blockPos(level), this.posData1.blockPos(level));
        if (pos.equals(this.posData0.blockPos(level))) {
            return true;
        }
        return pos.equals(this.posData1.blockPos(level));
    }

    public boolean allBodiesCreated(PhysLevel level) {
        for (RopeSegment segment : this.segments) {
            if (!segment.pos0().isWorld()) {
                if (level.getBodyById(segment.pos0().id()) == null) {
                    return false;
                }
            }
            if (!segment.pos1().isWorld()) {
                if (level.getBodyById(segment.pos1().id()) == null) {
                    return false;
                }
            }
        }
        return true;
    }


    public void physTick(VsiPhysLevel level, ServerLevel serverLevel, RopeManager manager, double dt) {
        if (removed || breaking) return;
        if (!allJointsCreated()) return;

        if (checkTension(level, dt, serverLevel, manager)) return; // snapped: the server thread removes it

        if (!hasWinch()) return;

        List<Long> pending = this.pendingBodies;
        if (pending != null && allPresent(level, pending)) {
            applyInsert(pendingEnd, level, serverLevel, manager, pending);
        }

        float link = linkLength();
        for (int end = 0; end <= 1; end++) {
            if (!hasWinch(end)) continue;
            if (changePending && end == pendingEnd) continue; // this end's insert is still running
            float feed = getFeed(end);
            if (feed > FEED_ADD * link) {
                if (changePending) continue; // one insert at a time: this end waits
                int k = (int) Math.min(MAX_CHANGES_PER_TICK, Math.floor((feed - link) / link));
                if (k > 0) requestInsert(end, k, serverLevel);
            } else if (feed < FEED_REMOVE * link) {
                int removable = bodyCount() - MIN_BODIES;
                int k = Math.min(Math.min(removable, MAX_CHANGES_PER_TICK), (int) Math.ceil((link - feed) / link));
                if (k > 0) applyRemove(end, k, level, serverLevel, manager);
            }
        }

        // Both ends can reel in towards the last bodies at once; whichever removes second may find none
        // left. Never build a feed joint shorter than FEED_REMOVE links: give the length back instead.
        for (int end = 0; end <= 1; end++) {
            float feed = getFeed(end);
            if (hasWinch(end) && feed < FEED_REMOVE * link) {
                float raised = (float) (FEED_REMOVE * link);
                this.length += raised - feed;
                setFeed(end, raised);
            }
        }

        List<RopeSegment> segs = this.segments;
        if (feedDirty0 || feedDirty1) {
            int count = segs.size();
            if (feedDirty0) rebuildJoints(level, segs, feedIndex(0, count));
            if (feedDirty1 && !(feedDirty0 && count == 1)) rebuildJoints(level, segs, feedIndex(1, count));
            feedDirty0 = feedDirty1 = false;
        }
    }

    private void rebuildJoints(VsiPhysLevel level, List<RopeSegment> segs, int index) {
        RopeSegment s = segs.get(index);
        RopeUtil.updateSegmentJoints(level, s, RopeUtil.buildJoints(type, s, index, segs.size(), contextFor(index, segs.size())));
    }

    public boolean allJointsCreated() {
        for (RopeSegment segment : this.segments) {
            for (Either<Integer, VSJoint> s : segment.joints()) {
                if (s.left().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * spacing * (1 + sag)
     */
    public float linkLength() {
        return (float) (spacing * (1 + type.sag()));
    }

    public float defaultEndLength() {
        return RopeFactory.defaultEndLength(spacing, type.sag());
    }

    public int bodyCount() {
        return Math.max(0, segments.size() - 1);
    }

    public boolean hasWinch(int end) {
        return end == 0 ? winch0 : winch1;
    }

    public boolean hasWinch() {
        return winch0 || winch1;
    }

    public float getFeed(int end) {
        return end == 0 ? feed0 : feed1;
    }

    private void setFeed(int end, float value) {
        if (end == 0) {
            feed0 = value;
            feedDirty0 = true;
        } else {
            feed1 = value;
            feedDirty1 = true;
        }
    }

    private float endLengthOf(int end) {
        return hasWinch(end) ? getFeed(end) : defaultEndLength();
    }

    public void attachWinch(int end) {
        if (end != 0 && end != 1) return;
        if (end == 0) winch0 = true;
        else winch1 = true;
        setFeed(end, getFeed(end)); // rebuild that end's joint with the feed
    }

    public void detachWinch(int end) {
        if (end == 0) winch0 = false;
        else if (end == 1) winch1 = false;
    }

    /**
     * @return the change actually applied
     */
    public float extend(int end, float delta, float maxLength) {
        if (!hasWinch(end) || delta == 0) return 0;

        float link = linkLength();
        float feed = getFeed(end);
        float target = feed + delta;
        if (delta > 0) {
            target = Math.min(target, feed + Math.max(0, maxLength - length));
        } else {
            // If a body can be removed on the next tick, the feed may dip just below FEED_REMOVE and the
            // removal tops it back up before its joint is rebuilt. Otherwise stop at FEED_REMOVE.
            boolean canRemove = bodyCount() > MIN_BODIES && !(changePending && end == pendingEnd);
            float floor = canRemove ? 0.05f * link : (float) (FEED_REMOVE * link);
            target = Math.max(target, Math.min(floor, feed)); // never pushes the feed up while reeling in
        }

        float applied = target - feed;
        if (Math.abs(applied) < 1e-6f) return 0;
        setFeed(end, target);
        this.length += applied;
        return applied;
    }

    private void requestInsert(int end, int k, ServerLevel serverLevel) {
        changePending = true;
        pendingEnd = end;
        serverLevel.getServer().execute(() -> createInsertBodies(end, k, serverLevel));
    }

    private void createInsertBodies(int end, int k, ServerLevel level) {
        if (removed) {
            changePending = false;
            return;
        }

        List<RopeSegment> segs = this.segments;
        RopeSegment feedSeg = segs.get(feedIndex(end, segs.size()));
        LocalPosAndBodyId anchor = end == 0 ? feedSeg.pos0() : feedSeg.pos1();
        LocalPosAndBodyId far = end == 0 ? feedSeg.pos1() : feedSeg.pos0();

        VsiServerShipWorld world = VSGameUtilsKt.getShipObjectWorld(level);
        Vector3d anchorPos = worldPos(world, anchor);
        Vector3d farPos = worldPos(world, far);
        ServerVsBody farBody = far.id() == null ? null : world.getAllBodies().getById(far.id());
        Vector3dc velocity = farBody != null ? farBody.getVelocity() : new Vector3d();

        double d = farPos.distance(anchorPos);
        if (d < 1e-6) {
            changePending = false;
            return;
        }
        Vector3d towardAnchor = new Vector3d(anchorPos).sub(farPos).div(d);
        // Taut rope: one link apart. Slack rope: spread evenly, so no body lands past the winch.
        double step = Math.min(linkLength(), d / (k + 1));
        Vector3d towardEnd1 = end == 0 ? new Vector3d(towardAnchor).negate() : towardAnchor;

        BodyShapeData shape;
        try {
            shape = type.bodyData().getShape(new MapContext(
                    JointValuesContext.of(spacing, segs.size() + k, type.sag(), defaultEndLength()).toMap()));
        } catch (Exception e) {
            VStuff.LOGGER.error("Rope {}: cannot build body shape for winch insert: {}", ropeId, e.getMessage());
            changePending = false;
            return;
        }
        Quaterniond rotation = RopeFactory.bodyRotation(type, towardEnd1);

        List<Long> ids = new ArrayList<>(k);
        for (int j = 1; j <= k; j++) {
            Vector3d pos = new Vector3d(towardAnchor).mul(step * j).add(farPos);
            ServerVsBody body = RopeFactory.createSegmentBody(level, pos, type, shape, rotation, velocity);
            if (body == null) { // undo: all or nothing
                for (Long id : ids) deleteBody(world, id);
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
        float link = linkLength();
        int needed = (int) Math.max(0, Math.min(created.size(), Math.floor((getFeed(end) - link) / link)));
        List<Long> ids = new ArrayList<>(created.subList(0, needed));
        List<Long> unused = new ArrayList<>(created.subList(needed, created.size()));
        if (!unused.isEmpty()) {
            serverLevel.getServer().execute(() -> {
                VsiServerShipWorld world = VSGameUtilsKt.getShipObjectWorld(serverLevel);
                for (Long id : unused) deleteBody(world, id);
            });
        }
        if (ids.isEmpty()) {
            this.changePending = false;
            return;
        }
        int k = ids.size();

        List<RopeSegment> old = this.segments;
        int fi = feedIndex(end, old.size());
        RopeSegment feedSeg = old.get(fi);

        // The replacement chain, in rope order (posData0 toward posData1).
        List<RopeSegment> chain = new ArrayList<>(k + 1);
        LocalPosAndBodyId prev = feedSeg.pos0();
        if (end == 0) {
            // anchor0 -> newest (nearest the winch) ... -> first created -> far
            for (int j = k - 1; j >= 0; j--) {
                LocalPosAndBodyId body = bodyCentre(ids.get(j));
                chain.add(new RopeSegment(prev, body));
                prev = body;
            }
        } else {
            // far -> first created ... -> newest (nearest the winch) -> anchor1
            for (int j = 0; j < k; j++) {
                LocalPosAndBodyId body = bodyCentre(ids.get(j));
                chain.add(new RopeSegment(prev, body));
                prev = body;
            }
        }
        chain.add(new RopeSegment(prev, feedSeg.pos1()));

        List<RopeSegment> next = new ArrayList<>(old);
        next.remove(fi);
        next.addAll(fi, chain);

        setFeed(end, getFeed(end) - k * link); // the total length is unchanged: k links replace k links of feed

        // Join the new segments before dropping the old feed joint, so the rope is never loose.
        addJoints(level, next, fi, fi + chain.size());
        removeJoints(level, feedSeg);
        this.segments = new CopyOnWriteArrayList<>(next);

        if (!type.selfCollision()) disableCollisions(level, ids);
        this.changePending = false;

        serverLevel.getServer().execute(() -> manager.ropeChanged(this));
    }

    private void applyRemove(int end, int k, VsiPhysLevel level, ServerLevel serverLevel, RopeManager manager) {
        List<RopeSegment> old = this.segments;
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

        setFeed(end, getFeed(end) + k * linkLength()); // the total length is unchanged: k links of feed replace k links

        addJoints(level, next, mergedIndex, mergedIndex + 1);
        for (RopeSegment seg : gone) removeJoints(level, seg);
        this.segments = new CopyOnWriteArrayList<>(next);

        serverLevel.getServer().execute(() -> {
            VsiServerShipWorld world = VSGameUtilsKt.getShipObjectWorld(serverLevel);
            for (Long id : bodies) deleteBody(world, id);
            manager.ropeChanged(this);
        });
    }

    /** Builds and adds the joints of segments [from, to) of the given list. A joint VS refuses is logged and skipped. */
    private void addJoints(VsiPhysLevel level, List<RopeSegment> segs, int from, int to) {
        int count = segs.size();
        for (int i = from; i < to; i++) {
            RopeSegment seg = segs.get(i);
            CopyOnWriteArrayList<Either<Integer, VSJoint>> created = new CopyOnWriteArrayList<>();
            for (VSJoint joint : RopeUtil.buildJoints(type, seg, i, count, contextFor(i, count))) {
                int id = level.addJoint(joint);
                if (id == -1) {
                    VStuff.LOGGER.warn("Rope {}: VS refused a joint while resizing; skipping it", ropeId);
                    continue;
                }
                created.add(Either.left(id));
            }
            seg.joints(created);
        }
    }

    private static void removeJoints(VsiPhysLevel level, RopeSegment seg) {
        seg.joints().forEach(j -> j.left().ifPresent(level::removeJoint));
    }

    private void disableCollisions(VsiPhysLevel level, List<Long> newBodies) {
        List<Long> all = getSegmentBodyIds();
        for (Long a : newBodies) {
            for (Long b : all) {
                if (!a.equals(b)) level.disableCollisionBetween(a, b);
            }
        }
    }

    public boolean applyCollisionFilter(VsiPhysLevel level) {
        if (type.selfCollision()) return true;
        List<Long> ids = getSegmentBodyIds();
        if (!allPresent(level, ids)) return false;
        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                level.disableCollisionBetween(ids.get(i), ids.get(j));
            }
        }
        return true;
    }

    private static boolean allPresent(PhysLevel level, List<Long> ids) {
        for (Long id : ids) {
            if (level.getBodyById(id) == null) return false;
        }
        return true;
    }

    private static LocalPosAndBodyId bodyCentre(Long id) {
        return new LocalPosAndBodyId(new Vector3d(), id);
    }

    private static Vector3d worldPos(VsiServerShipWorld world, LocalPosAndBodyId p) {
        if (p.id() == null) return new Vector3d(p.pos());
        ServerVsBody body = world.getAllBodies().getById(p.id());
        if (body == null) return new Vector3d(p.pos());
        return body.getKinematics().getTransform().getToWorld().transformPosition(p.pos(), new Vector3d());
    }

    private static void deleteBody(VsiServerShipWorld world, long id) {
        ServerVsBody body = world.getAllBodies().getById(id);
        if (body != null) world.deleteBody(body);
    }

    private boolean checkTension(VsiPhysLevel level, double dt, ServerLevel serverLevel, RopeManager manager) {
        RopeStrength strength = type.strength().orElse(null);
        if (strength == null) return false;

        List<RopeSegment> segs = this.segments; // read once: inserts and removes swap the list
        int n = segs.size();
        if (segs != tensionSegs) {
            // Bodies were added or removed, so segment indices moved. Start the history over.
            tensionSegs = segs;
            prevStretch = new double[n];
            overloadTicks = new int[n];
        }

        float max = 0;
        for (int i = 0; i < n; i++) {
            RopeSegment s = segs.get(i);
            Vector3d p0 = physWorldPos(level, s.pos0());
            Vector3d p1 = physWorldPos(level, s.pos1());
            if (p0 == null || p1 == null) { // a body isn't in the physics world yet
                overloadTicks[i] = 0;
                continue;
            }

            // Rest length between the two points this segment joins. End segments run anchor to body centre and use
            // the end length; links run centre to centre and use maxDistance. For capsules joined at the tips this is
            // still centre to centre: half a capsule + slack + half a capsule = maxDistance.
            JointValuesContext ctx = contextFor(i, n);
            double rest = (i == 0 || i == n - 1) ? ctx.endLength() : ctx.maxDistance();

            double stretch = p0.distance(p1) - rest;
            double rate = dt > 0 ? (stretch - prevStretch[i]) / dt : 0;
            prevStretch[i] = stretch;

            double tension = strength.tension(stretch, rate);
            max = (float) Math.max(max, tension);

            overloadTicks[i] = tension > strength.breakTension() ? overloadTicks[i] + 1 : 0;
            if (overloadTicks[i] >= strength.breakTicks()) {
                breaking = true;
                maxTension = (float) tension;
                Vector3d at = p0.lerp(p1, 0.5);
                serverLevel.getServer().execute(() -> manager.breakRope(this, at));
                return true;
            }
        }
        maxTension = max;
        return false;
    }

    public JointValuesContext contextFor(int index, int count) {
        float endLength;
        if (count == 1) {
            // One segment spans anchor to anchor: both ends' lengths, with one anchor offset counted once.
            endLength = endLengthOf(0) + endLengthOf(1) - defaultEndLength();
        } else if (index == 0) {
            endLength = endLengthOf(0);
        } else if (index == count - 1) {
            endLength = endLengthOf(1);
        } else {
            endLength = defaultEndLength(); // connecting joints don't use it
        }
        return JointValuesContext.of(spacing, count, type.sag(), endLength);
    }

}
