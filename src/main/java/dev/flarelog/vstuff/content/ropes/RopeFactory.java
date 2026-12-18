package dev.flarelog.vstuff.content.ropes;

import com.mojang.datafixers.util.Either;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.type.JointValuesContext;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.util.IRopeActor;
import dev.flarelog.vstuff.infrastructure.config.VStuffConfigs;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import dev.flarelog.vstuff.internal.utility.RopeUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.jexl3.MapContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Matrix3d;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.bodies.ServerVsBody;
import org.valkyrienskies.core.api.bodies.VsBodyCreateData;
import org.valkyrienskies.core.api.bodies.VsBodyDefaults;
import org.valkyrienskies.core.api.bodies.shape.BodyShapeData;
import org.valkyrienskies.core.impl.bodies.properties.BodyKinematicsImpl;
import org.valkyrienskies.core.impl.bodies.properties.BodyTransformImpl;
import org.valkyrienskies.core.impl.game.bodies.BodyInertiaDataImpl;
import org.valkyrienskies.core.internal.joints.VSJoint;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class RopeFactory {

    public static final Vector3d REFERENCE_DIRECTION = new Vector3d(0, 1, 0); // for body
    // TODO: move ts into config maybe
    public static float SEGMENT_LENGTH = 0.8f;
    private static final float ANCHOR_OFFSET = 0.1f;

    public static final Logger LOGGER = LogManager.getLogger("VStuffRopeFactory");

    public static void tryCreateRope(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1, ResourceKey<RopeType> type, ResourceKey<RopeStyle> style, Consumer<RopeResult> resultCallback, ResourceLocation dimId) {
        if (!dimId.equals(level.dimension().location())) {
            resultCallback.accept(RopeResult.withMessage("message.rope.interdimensional_fail"));
            return;
        }
        tryCreateRope(level, data0, data1, type, style, resultCallback);
    }

    public static void tryCreateRope(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1, ResourceKey<RopeType> type, ResourceKey<RopeStyle> style, Consumer<RopeResult> resultCallback) {
        tryCreateRope(
                level, data0, data1,
                level.registryAccess().registryOrThrow(VStuffRegistries.ROPE_TYPE).get(type),
                style,
                resultCallback
        );
    }

    public static void tryCreateRope(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1, RopeType type, ResourceKey<RopeStyle> style, Consumer<RopeResult> resultCallback) {
        float length = (float) data0.getWorldPos(level).distance(data1.getWorldPos(level)) + 0.5f;

        if (length > VStuffConfigs.server().ropeMaxLength.get()) {
            resultCallback.accept(RopeResult.withMessage("message.rope.too_long"));
            return;
        }
        IRopeActor actor0 = IRopeActor.getAt(level, data0);
        IRopeActor actor1 = IRopeActor.getAt(level, data1);
        if (actor0 != null) {
            if (!actor0.canAttach()) {
                resultCallback.accept(RopeResult.withMessage("message.rope.actor_connected"));
                return;
            }
        }

        if (actor1 != null) {
            if (!actor1.canAttach()) {
                 resultCallback.accept(RopeResult.withMessage("message.rope.actor_connected"));
                 return;
            }
        }

        RopeContext ctx = new RopeContext(level, data0, data1);

        createRope(ctx, style, type, resultCallback);
    }

    public static void createRope(RopeContext ctx, ResourceKey<RopeStyle> styleKey, RopeType type, Consumer<RopeResult> resultCallback) {
        LocalPosAndBodyId first = ctx.data0();
        LocalPosAndBodyId second = ctx.data1();

        ServerLevel level = ctx.level();

        Vector3d worldStart = first.getWorldPos(level);
        Vector3d worldEnd = second.getWorldPos(level);

        if (worldStart.distance(worldEnd) < 0.01) {
            LOGGER.warn("Attachment points are too close, stopping phys rope creation.");
            resultCallback.accept(RopeResult.withMessage("message.rope.too_close"));
            return;
        }

        Vector3d dir = new Vector3d(worldEnd).sub(worldStart).normalize();
        Vector3d spawnStart = new Vector3d(worldStart).add(new Vector3d(dir).mul(ANCHOR_OFFSET));
        Vector3d spawnEnd = new Vector3d(worldEnd).sub(new Vector3d(dir).mul(ANCHOR_OFFSET));

        double totalDistance = spawnStart.distance(spawnEnd);
        int segmentCount = Math.max(1, (int) Math.round(totalDistance / SEGMENT_LENGTH));
        double spacing = totalDistance / segmentCount;

        JointValuesContext jointContext = JointValuesContext.create((float) (spacing * (1 + type.sag())), segmentCount, type.sag());

        CopyOnWriteArrayList<RopeSegment> segments = createSegmentBodies(ctx, segmentCount, spawnStart, spawnEnd, type, jointContext);

        makeJoints(segments, type, jointContext);

        Rope physRope = new Rope(ctx.data0(), ctx.data1(), type, styleKey, segments, (float) (spacing * (1 + type.sag()) * segmentCount));

        RopeManager.get(level).queue(physRope, resultCallback);
    }

    public static CopyOnWriteArrayList<RopeSegment> createSegmentBodies(RopeContext ctx, int segmentCount, Vector3d spawnStart, Vector3d spawnEnd, RopeType type, JointValuesContext jointContext) {
        CopyOnWriteArrayList<RopeSegment> segments = new CopyOnWriteArrayList<>();
        Vector3d step = new Vector3d(spawnEnd).sub(spawnStart).div(segmentCount);

        Long lastId = ctx.data0.id();
        Vector3d lastPos = ctx.data0.pos();

        for (int i = 0; i < segmentCount - 1; i++) {
            Vector3d bodyPos = new Vector3d(spawnStart).add(new Vector3d(step).mul(i + 1));
            ServerVsBody body = createBody(ctx.level, bodyPos, type, jointContext);
            if (body != null) {
                Long id = body.getId();
                Vector3d pos = new Vector3d();

                segments.add(new RopeSegment(new LocalPosAndBodyId(lastPos, lastId), new LocalPosAndBodyId(pos, id)));

                lastId = id;
                lastPos = pos;
            }
        }

        segments.add(new RopeSegment(new LocalPosAndBodyId(lastPos, lastId), new LocalPosAndBodyId(ctx.data1.pos(), ctx.data1.id())));

        return segments;
    }

    private static ServerVsBody createBody(ServerLevel level, Vector3d pos, RopeType type, JointValuesContext jointContext) {
        VsBodyCreateData bodyCreateData = createRopeBodyData(level, pos, type, jointContext);

        try {
            return VSGameUtilsKt.getShipObjectWorld(level).createBody(bodyCreateData);
        } catch (Exception e) {
            LOGGER.error("Failed to create segment body at {}: {}", pos, e.getMessage());
            return null;
        }
    }

    private static VsBodyCreateData createRopeBodyData(ServerLevel level, Vector3d pos, RopeType type, JointValuesContext jointContext) {
        RopeType.BodyData data = type.bodyData();

        BodyShapeData shapeData = data.getShape(new MapContext(jointContext.toMap()));

        Vector3d ori = data.orientation() == null ? REFERENCE_DIRECTION : data.orientation();

        return new VsBodyCreateData(
                VSGameUtilsKt.getDimensionId(level),
                new BodyInertiaDataImpl(shapeData.getAabb().center(new Vector3d()), data.mass(), new Matrix3d()),
                new BodyKinematicsImpl(new Vector3d(), new Vector3d(), new BodyTransformImpl(new Vector3d(pos), new Quaterniond().rotateTo(REFERENCE_DIRECTION, ori), new Vector3d(1), new Vector3d())),
                shapeData,
                false,
                VsBodyDefaults.DEFAULT_COLLISION_MASK,
                data.staticFriction(),
                data.dynamicFriction(),
                data.restitution()
        );
    }

    private static void makeJoints(List<RopeSegment> segments, RopeType type, JointValuesContext jointContext) {
        if (type == null) {
            throw new RuntimeException("WTF NULL ROPE TYPE??!!??? MEOW!! MEOW!! MEOW!!");
        }

        int n = segments.size();

        for (int seg = 0; seg < n; seg++) {
            RopeSegment segment = segments.get(seg);
            boolean end = seg == 0 || seg == n - 1;
            segment.joints(
                    RopeUtil.buildJoints(type,segment, end, jointContext)
                    .stream().map(Either::<Integer,VSJoint>right)
                    .collect(Collectors.toCollection(CopyOnWriteArrayList::new))
            );
        }
    }

    public static void removeAndCleanupRope(Integer ropeId, ServerLevel level) {
        removeAndCleanupRope(RopeManager.get(level).getRope(ropeId), level);
    }

    public static void removeAndCleanupRope(Rope rope, ServerLevel level) {
        LOGGER.warn("Cleanup rope {}", rope.getRopeId());
        RopeManager.get(level).removeRope(rope.getRopeId());
        rope.cleanup(level);
    }

    public record RopeContext(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1) {}


}
