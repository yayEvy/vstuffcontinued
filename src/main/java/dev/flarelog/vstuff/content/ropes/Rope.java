package dev.flarelog.vstuff.content.ropes;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.physics.VSUtil;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.content.ropes.type.TensionHandler;
import dev.flarelog.vstuff.content.ropes.type.WinchHandler;
import dev.flarelog.vstuff.content.ropes.type.data.JointValuesContext;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import dev.flarelog.vstuff.internal.utility.RopeUtil;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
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
            Codec.FLOAT.fieldOf("feed0").forGetter((r) -> r.end0.getFeed()),
            Codec.FLOAT.fieldOf("feed1").forGetter((r) -> r.end1.getFeed())
    ).apply(instance, Rope::new));

    private final LocalPosAndBodyId posData0;
    private final LocalPosAndBodyId posData1;
    private final RopeType type;
    private final ResourceKey<RopeStyle> styleKey;
    @Setter private volatile CopyOnWriteArrayList<RopeSegment> segments;
    @Getter private volatile boolean removed = false;
    @Getter @Setter private volatile boolean breaking = false;

    private volatile float length;
    private final float spacing;

    private final FeedState end0;
    private final FeedState end1;

    private final TensionHandler tensionHandler = new TensionHandler();
    private final WinchHandler winchHandler = new WinchHandler(this);

    private Integer ropeId;

    protected Rope(Integer ropeId, LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, List<RopeSegment> segments, float length, float spacing, float feed0, float feed1) {
        this(posData0, posData1, type, styleKey, new CopyOnWriteArrayList<>(segments), length, spacing);
        this.setRopeId(ropeId);
        this.end0.setFeed(feed0);
        this.end1.setFeed(feed1);
    }

    protected Rope(LocalPosAndBodyId posData0, LocalPosAndBodyId posData1, RopeType type, ResourceKey<RopeStyle> styleKey, CopyOnWriteArrayList<RopeSegment> segments, float length, float spacing) {
        this.posData0 = posData0;
        this.posData1 = posData1;
        this.styleKey = styleKey;
        this.type = type;
        this.segments = segments;
        this.length = length;
        this.spacing = spacing;
        this.end0 = new FeedState(Side.START, RopeFactory.defaultEndLength(spacing, type.sag()));
        this.end1 = new FeedState(Side.END, RopeFactory.defaultEndLength(spacing, type.sag()));
    }

    public void addLength(float length) {
        this.length += length;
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
            if (bodyId != null) RopeUtil.deleteBody(shipWorld, bodyId);
        }
        this.winchHandler.cleanup(shipWorld);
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
        if (removed || this.isBreaking()) return;
        if (!allJointsCreated()) return;

        if (tensionHandler.checkTension(level, dt, serverLevel, manager, this)) return; // snapped: the server thread removes it

        RopeUtil.applyDamping(this, level, dt);

        if (this.getEnd0().isDirty() || this.getEnd1().isDirty()) {
            RopeManager.get(serverLevel).setDirty();
        }

        winchHandler.tick(level, serverLevel, manager);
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

    public float getFeed(Side end) {
        return end.isStart() ? end0.getFeed() : end1.getFeed();
    }

    public void setFeed(Side end, float value) {
        if (end.isStart()) {
            end0.setFeed(value);
            end0.setDirty(true);
        } else {
            end1.setFeed(value);
            end1.setDirty(true);
        }
    }

    private float endLengthOf(Side end) {
        return getFeed(end);
    }

    public JointValuesContext contextFor(int index, int count) {
        float endLength;
        if (count == 1) {
            // One segment spans anchor to anchor: both ends' lengths, with one anchor offset counted once.
            endLength = endLengthOf(Side.START) + endLengthOf(Side.END) - defaultEndLength();
        } else if (index == 0) {
            endLength = endLengthOf(Side.START);
        } else if (index == count - 1) {
            endLength = endLengthOf(Side.END);
        } else {
            endLength = defaultEndLength(); // connecting joints don't use it
        }
        return JointValuesContext.of(spacing, count, type.sag(), endLength);
    }

    public enum Side {
        START, END;

        public int segment(int count) {
            return this == START ? 0 : count - 1;
        }

        public LocalPosAndBodyId anchor(Rope rope) {
            return this == START ? rope.getPosData0() : rope.getPosData1();
        }

        public boolean isStart() {
            return is(START);
        }

        public boolean isEnd() {
            return is(END);
        }

        public boolean is(Side side) {
            return this == side;
        }
    }

    @Getter
    public static final class FeedState {
        final Side index;
        volatile float feed;
        @Setter
        volatile boolean dirty;

        FeedState(Side index, float feed) {
            this.index = index;
            this.feed = feed;
        }

        void setFeed(float value) {
            feed = value;
            dirty = true;
        }

        /**
         * Index of this end's segment in a list of count segments
         */
        int segmentIndex(int count) {
            return index == Side.START ? 0 : count - 1;
        }
    }
}
