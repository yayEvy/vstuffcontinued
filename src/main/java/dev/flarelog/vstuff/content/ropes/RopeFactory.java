package dev.flarelog.vstuff.content.ropes;

import com.mojang.datafixers.util.Either;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeResult;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.type.data.JointValuesContext;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.content.ropes.api.IRopeActor;
import dev.flarelog.vstuff.infrastructure.config.VStuffConfigs;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import dev.flarelog.vstuff.internal.utility.RopeUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.jexl3.MapContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;
import org.joml.*;
import org.valkyrienskies.core.api.bodies.ServerVsBody;
import org.valkyrienskies.core.api.bodies.VsBodyCreateData;
import org.valkyrienskies.core.api.bodies.VsBodyDefaults;
import org.valkyrienskies.core.api.bodies.shape.BodyShapeData;
import org.valkyrienskies.core.impl.bodies.properties.BodyKinematicsImpl;
import org.valkyrienskies.core.impl.bodies.properties.BodyTransformImpl;
import org.valkyrienskies.core.impl.game.bodies.BodyInertiaDataImpl;
import org.valkyrienskies.core.internal.joints.VSJoint;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.lang.Math;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class RopeFactory {

    public static final float ANCHOR_OFFSET = 0.1f;
    public static final Logger LOGGER = LogManager.getLogger("VStuffRopeFactory");
    // TODO: move ts into config maybe
    public static float SEGMENT_LENGTH = 0.8f;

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
        float spacing = (float) (totalDistance / segmentCount);

        JointValuesContext jointContext = JointValuesContext.of(spacing, segmentCount, type.sag(), defaultEndLength(spacing, type.sag()));

        CopyOnWriteArrayList<RopeSegment> segments;
        try {
            segments = createSegmentBodies(ctx, segmentCount, spawnStart, spawnEnd, type, jointContext);
        } catch (Exception e) {
            LOGGER.error("Could not create rope: {}", e.getMessage());
            resultCallback.accept(RopeResult.withMessage("message.rope.fail_unknown"));
            return;
        }

        makeJoints(segments, type, jointContext);

        Rope physRope = new Rope(ctx.data0(), ctx.data1(), type, styleKey, segments,
                jointContext.maxDistance() * segmentCount, spacing);

        RopeManager.get(level).queue(physRope, resultCallback);
    }

    public static CopyOnWriteArrayList<RopeSegment> createSegmentBodies(RopeContext ctx, int segmentCount, Vector3d spawnStart, Vector3d spawnEnd, RopeType type, JointValuesContext jointContext) {
        CopyOnWriteArrayList<RopeSegment> segments = new CopyOnWriteArrayList<>();
        Vector3d step = new Vector3d(spawnEnd).sub(spawnStart).div(segmentCount);

        // Same shape and rotation for every body. A bad shape throws here, before any body exists to leak.
        BodyShapeData shape = type.bodyData().getShape(new MapContext(jointContext.toMap()));
        Quaterniond rotation = bodyRotation(type, new Vector3d(step).normalize());

        Long lastId = ctx.data0.id();
        Vector3d lastPos = ctx.data0.pos();

        for (int i = 0; i < segmentCount - 1; i++) {
            Vector3d bodyPos = new Vector3d(spawnStart).add(new Vector3d(step).mul(i + 1));
            ServerVsBody body = createSegmentBody(ctx.level, bodyPos, type, shape, rotation, new Vector3d());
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

    private static void makeJoints(List<RopeSegment> segments, RopeType type, JointValuesContext jointContext) {
        if (type == null) {
            throw new RuntimeException("WTF NULL ROPE TYPE??!!??? MEOW!! MEOW!! MEOW!!");
        }

        int n = segments.size();

        for (int seg = 0; seg < n; seg++) {
            RopeSegment segment = segments.get(seg);
            boolean end = seg == 0 || seg == n - 1;
            segment.joints(
                    RopeUtil.buildJoints(type, segment, seg, n, jointContext)
                            .stream().map(Either::<Integer,VSJoint>right)
                            .collect(Collectors.toCollection(CopyOnWriteArrayList::new))
            );
        }
    }

    /**
     * Creates one rope body. Returns null and logs if VS refuses it.
     */
    public static @Nullable ServerVsBody createSegmentBody(ServerLevel level, Vector3dc pos, RopeType type, BodyShapeData shape, Quaterniondc rotation, Vector3dc velocity) {
        try {
            return VSGameUtilsKt.getShipObjectWorld(level).createBody(createBodyData(level, pos, type, shape, rotation, velocity));
        } catch (Exception e) {
            LOGGER.error("Failed to create segment body at {}: {}", pos, e.getMessage());
            return null;
        }
    }

    private static VsBodyCreateData createBodyData(ServerLevel level, Vector3dc pos, RopeType type, BodyShapeData shape, Quaterniondc rotation, Vector3dc velocity) {
        RopeType.BodyData data = type.bodyData();

        return new VsBodyCreateData(
                VSGameUtilsKt.getDimensionId(level),
                new BodyInertiaDataImpl(shape.getAabb().center(new Vector3d()), data.mass(), RopeUtil.boxInertia(data.mass(), shape)),
                new BodyKinematicsImpl(new Vector3d(velocity), new Vector3d(), new BodyTransformImpl(new Vector3d(pos), new Quaterniond(rotation), new Vector3d(1), new Vector3d())),
                shape,
                false,
                VsBodyDefaults.DEFAULT_COLLISION_MASK,
                data.staticFriction(),
                data.dynamicFriction(),
                data.restitution()
        );
    }

    public static void removeAndCleanupRope(Integer ropeId, ServerLevel level) {
        removeAndCleanupRope(RopeManager.get(level).getRope(ropeId), level);
    }

    public static void removeAndCleanupRope(Rope rope, ServerLevel level) {
        LOGGER.warn("Cleanup rope {}", rope.getRopeId());
        RopeManager.get(level).removeRope(rope.getRopeId());
        rope.cleanup(level);
    }

    public static float defaultEndLength(float spacing, double sag) {
        return ANCHOR_OFFSET + (float) (spacing * (1 + sag));
    }

    /**
     * Rotat body so it point along rope
     */
    public static Quaterniond bodyRotation(RopeType type, Vector3dc towardEnd1) {
        return new Quaterniond().rotateTo(type.bodyData().orientation(), towardEnd1);
    }

    public record RopeContext(ServerLevel level, LocalPosAndBodyId data0, LocalPosAndBodyId data1) {
    }


}
