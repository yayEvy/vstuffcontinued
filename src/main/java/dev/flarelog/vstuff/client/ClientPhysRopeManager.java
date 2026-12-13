package dev.flarelog.vstuff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.content.ropes.type.RopeType;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import dev.flarelog.vstuff.internal.rendering.IRopeRenderer;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static dev.flarelog.vstuff.internal.utility.RopeRenderUtils.MAX_PIECE_LENGTH;

public class ClientPhysRopeManager {

    @Getter
    private static final Map<Integer, ClientPhysRope> clientConstraints = new ConcurrentHashMap<>();

    /**
     * first frame normal from the prev frame
     */
    private static final Map<Integer, Vector3d> seedNormals = new ConcurrentHashMap<>();

    private static final Map<RopeStyle, IRopeRenderer> renderers = new ConcurrentHashMap<>();

    /**
     * Borked rope list. They get coal for Christmas.
     */
    private static final Set<Integer> reportedErrors = ConcurrentHashMap.newKeySet();

    public static void addClientConstraint(Integer id, LocalPosAndBodyId pos0, LocalPosAndBodyId pos1, List<RopeSegment> segments, ResourceKey<RopeStyle> style, RopeType type) {
        clientConstraints.put(id, new ClientPhysRope(id, pos0, pos1, segments, style, type));
    }

    public static void removeClientConstraint(Integer constraintId) {
        if (constraintId == null) return;
        clientConstraints.remove(constraintId);
        seedNormals.remove(constraintId);
        reportedErrors.remove(constraintId);
    }

    public static void clearAllClientConstraints() {
        clientConstraints.clear();
        seedNormals.clear();
        reportedErrors.clear();
        renderers.clear();
    }

    private static @Nullable RopeStyle getClientStyle(ClientLevel level, ResourceKey<RopeStyle> styleKey) {
        Registry<RopeStyle> registry = level.registryAccess().registryOrThrow(VStuffRegistries.ROPE_STYLE);
        return registry.get(styleKey);
    }

    @Mod.EventBusSubscriber(modid = VStuff.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class Renderer {

        @SubscribeEvent
        public static void onRenderLevel(RenderLevelStageEvent event) {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;

            Minecraft mc = Minecraft.getInstance();
            ClientLevel level = mc.level;
            if (level == null) return;

            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
            Vec3 camera = event.getCamera().getPosition();

            double maxDistance = mc.options.renderDistance().get() * 16d;
            double maxDistanceSq = maxDistance * maxDistance;

            Set<RenderType> used = new HashSet<>();
            for (ClientPhysRope rope : clientConstraints.values()) {
                try {
                    RenderType type = renderRope(level, poseStack, buffers, rope, camera, maxDistanceSq);
                    if (type != null) used.add(type);
                } catch (Exception e) {
                    if (reportedErrors.add(rope.id())) {
                        VStuff.LOGGER.error("Error rendering rope {}", rope.id(), e);
                    }
                }
            }

            for (RenderType type : used) buffers.endBatch(type);
        }

        /**
         * @return the render type used, or null if the rope was skipped
         */
        private static @Nullable RenderType renderRope(ClientLevel level, PoseStack poseStack, MultiBufferSource buffers, ClientPhysRope rope, Vec3 camera, double maxDistanceSq) {
            List<RopeSegment> segments = rope.segments();
            if (segments.isEmpty()) return null;

            RopeStyle style = getClientStyle(level, rope.styleKey());
            if (style == null) return null;
            IRopeRenderer renderer = renderers.computeIfAbsent(style, RopeStyle::createRenderer);
            if (renderer == null) return null;

            List<Vector3d> points = new ArrayList<>(segments.size() + 1);
            Vector3d first = segments.get(0).getRenderPos0(level);
            if (first == null) return null;
            points.add(first);
            for (RopeSegment segment : segments) {
                Vector3d point = segment.getRenderPos1(level);
                if (point == null) return null;
                points.add(point);
            }

            boolean inRange = false;
            for (Vector3d p : points) {
                if (VSGameUtilsKt.isBlockInShipyard(level, p.x, p.y, p.z)) return null;
                if (camera.distanceToSqr(p.x, p.y, p.z) <= maxDistanceSq) inRange = true;
            }
            if (!inRange) return null;

            RopePath path = RopePath.build(points, camera, level, seedNormals.get(rope.id()), MAX_PIECE_LENGTH);
            if (path == null) return null;
            seedNormals.put(rope.id(), path.normal[0]);

            poseStack.pushPose();
            renderer.render(path, poseStack, buffers);
            poseStack.popPose();
            return renderer.getRenderType();
        }
    }
}