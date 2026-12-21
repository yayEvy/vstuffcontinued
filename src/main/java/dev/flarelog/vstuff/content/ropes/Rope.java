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
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import dev.flarelog.vstuff.internal.utility.RopeUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.bodies.ServerVsBody;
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
    /** Total length: every link plus the feed. Kept for saving and display. */
    private volatile float length;
    /** Gap between body centres at spawn. Fixed for the rope's lifetime. */
    private final float spacing;
    /** End length of the first segment (posData0 side) / last segment (posData1 side). */
    private volatile float feed0, feed1;
    /** Whether a winch drives that end's feed. */
    private volatile boolean winch0, winch1;

    @Getter(AccessLevel.NONE) private volatile boolean feedDirty0 = false, feedDirty1 = false;
    /** The end whose insert is in progress. */
    @Getter(AccessLevel.NONE) private volatile int pendingEnd = 0;
    /** An insert is in progress: bodies are being created or are waiting to appear in the physics world. */
    @Getter(AccessLevel.NONE) private volatile boolean changePending = false;
    /** Bodies created for an insert, ordered from the far side toward the winch. */
    @Getter(AccessLevel.NONE) private volatile List<Long> pendingBodies = null;
    @Getter(AccessLevel.NONE) private volatile boolean removed = false;
8
    private volatile float maxTension = 0;
    @Getter(AccessLevel.NONE) private List<RopeSegment> tensionSegs = null;
    @Getter(AccessLevel.NONE) private double[] prevStretch = new double[0];
    @Getter(AccessLevel.NONE) private int[] overloadTicks = new int[0];
    @Getter(AccessLevel.NONE) private volatile boolean breaking = false;
    private Integer ropeId;

    protected Rope(Integer ropeId, LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, List<RopeSegment> segments, float length) {
        this(posData0, posData1, type, styleKey, new CopyOnWriteArrayList<>(segments), length);
        this.setRopeId(ropeId);
    }

    protected Rope(LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, CopyOnWriteArrayList<RopeSegment> segments, float length) {
        this.posData0 = posData0;
        this.posData1 = posData1;
        this.styleKey = styleKey;
        this.type = type;
        this.segments = segments;
        this.length = length;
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
        VsiServerShipWorld shipWorld = VSGameUtilsKt.getShipObjectWorld(level);

        for (RopeSegment seg : getSegments()) {
            seg.joints().forEach(j -> j.left()
                    .ifPresent(id -> VSUtil.getGTPA(level).removeJoint(id)));
        }
        for (Long bodyId : this.getSegmentBodyIds()) {
            if (bodyId != null) {
                ServerVsBody body = shipWorld.getAllBodies().getById(bodyId);
                if (body != null && shipWorld.getAllBodies().contains(body)) {
                    shipWorld.deleteBody(body);
                }
            }
        }
        this.segments.clear();
    }

    public List<Long> getSegmentBodyIds() {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < segments.size() - 1; i++) {
            ids.add(segments.get(i).pos1().id());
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

    public void setLength(float length) {
        if (length == this.length) return;
        this.length = length;
        this.setLengthDirty(true);
    }

    public void physTick(VsiPhysLevel level) {
        if (!this.isLengthDirty()) return;
        if (!this.allJointsCreated()) return;

        this.setLengthDirty(false);
        int n = this.segments.size();
        JointValuesContext ctx = JointValuesContext.create(length / n, n, this.type.sag());

        for (int i = 0; i < n; i++) {
            RopeSegment s = segments.get(i);
            RopeUtil.updateSegmentJoints(level, s, RopeUtil.buildJoints(type, s, i == 0 || i == n - 1, ctx));
        }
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

}
