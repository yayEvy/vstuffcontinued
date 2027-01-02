package dev.flarelog.vstuff.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.flarelog.vstuff.VStuff;
import dev.flarelog.vstuff.content.ropes.Rope;
import dev.flarelog.vstuff.content.ropes.data.LocalPosAndBodyId;
import dev.flarelog.vstuff.content.ropes.data.RopeSegment;
import dev.flarelog.vstuff.content.ropes.style.RopeStyle;
import dev.flarelog.vstuff.infrastructure.registry.VStuffRegistries;
import dev.flarelog.vstuff.internal.rendering.IRopeRenderer;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.valkyrienskies.core.api.bodies.ClientVsBody;
import org.valkyrienskies.core.internal.world.VsiClientShipWorld;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientRopeManager {

    /**
     * Path points generated between two rope points (anchor or body centre).
     */
    private static final int SAMPLES_PER_LINK = 6;
    /**
     * Most path points per rope, so very long ropes stay cheap. Fewer samples per link past this.
     */
    private static final int MAX_SAMPLES = 512;

    @Getter
    private static final Map<Integer, Rope> clientConstraints = new ConcurrentHashMap<>();
    /**
     * Each rope's first frame from last frame, so its roll carries over instead of being rebuilt.
     */
    private static final Map<Integer, Seed> lastSeeds = new ConcurrentHashMap<>();
    /**
     * Bodies added at each rope's start end minus bodies removed there, as seen by this client. Pins the texture.
     */
    private static final Map<Integer, Integer> startShifts = new ConcurrentHashMap<>();

    private static final Map<RopeStyle, IRopeRenderer> renderers = new IdentityHashMap<>();

    public static void addClientConstraint(Integer id, Rope rope) {
        Rope old = clientConstraints.put(id, rope);
        if (old != null) startShifts.merge(id, startShiftBetween(old.getSegmentBodyIds(), rope.getSegmentBodyIds()), Integer::sum);
    }

    public static void removeClientConstraint(Integer constraintId) {
        if (constraintId == null) return;
        clientConstraints.remove(constraintId);
        lastSeeds.remove(constraintId);
        startShifts.remove(constraintId);
    }

    public static void clearAllClientConstraints() {
        clientConstraints.clear();
        lastSeeds.clear();
        startShifts.clear();
        Minecraft.getInstance().execute(renderers::clear);
    }

    public static void updateBodies(int id, List<Long> bodyIds, float length) {
        Rope rope = clientConstraints.get(id);
        if (rope == null) return;

        startShifts.merge(id, startShiftBetween(rope.getSegmentBodyIds(), bodyIds), Integer::sum);
        rope.setSegments(RopeSegment.chain(rope.getPosData0(), bodyIds, rope.getPosData1()));
        rope.setLength(length);
    }

    private static RopeStyle getClientStyle(ClientLevel level, ResourceKey<RopeStyle> styleKey) {
        Registry<RopeStyle> registry = level.registryAccess().registryOrThrow(VStuffRegistries.ROPE_STYLE);
        return registry.get(styleKey);
    }

    /**
     * How many places the bodies moved toward the end of the list from one body list to the next: the winch at the
     * start end added (positive) or removed (negative) that many bodies. 0 if no body is shared.
     */
    private static int startShiftBetween(List<Long> before, List<Long> after) {
        Map<Long, Integer> indexAfter = new java.util.HashMap<>();
        for (int j = 0; j < after.size(); j++) indexAfter.put(after.get(j), j);
        for (int i = 0; i < before.size(); i++) {
            Integer j = indexAfter.get(before.get(i));
            if (j != null) return j - i;
        }
        return 0;
    }

    /**
     * The first point's side and tangent, from one frame to the next.
     */
    private record Seed(Vector3d side, Vector3d tangent) {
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
            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            Vec3 cameraPos = event.getCamera().getPosition();

            boolean renderedAny = false;
            for (Map.Entry<Integer, Rope> entry : getClientConstraints().entrySet()) {
                try {
                    if (renderRope(level, poseStack, bufferSource, entry.getValue(), cameraPos, entry.getKey())) {
                        renderedAny = true;
                    }
                } catch (Exception e) {
                    VStuff.LOGGER.error("Error rendering rope {}: {}", entry.getKey(), e.toString());
                }
            }

            if (renderedAny) bufferSource.endBatch();
        }

        /**
         * Draws one rope as a single smoothed path through its anchors and body centres.
         */
        private static boolean renderRope(ClientLevel level, PoseStack poseStack, MultiBufferSource bufferSource,
                                          Rope rope, Vec3 cameraPos, int ropeId) {
            RopeStyle style = getClientStyle(level, rope.getStyleKey());
            if (style == null) return false;
            IRopeRenderer renderer = renderers.computeIfAbsent(style, RopeStyle::createRenderer);
            if (renderer == null) return false;

            List<RopeSegment> segments = rope.getSegments();
            if (segments.isEmpty()) return false;

            VsiClientShipWorld shipWorld = VSGameUtilsKt.getShipObjectWorld(level);
            int renderChunks = Minecraft.getInstance().options.renderDistance().get();
            double maxDistSq = (renderChunks * 16d) * (renderChunks * 16d);

            boolean bodyRoll = renderer.rollSource() == IRopeRenderer.RollSource.BODY;
            Vector3d localUp = bodyRoll ? bodyUpAxis(rope.getType().bodyData().orientation()) : null;

            // Rope points in order: anchor 0, every body centre, anchor 1. A body the client hasn't got yet (the rope
            // packet and VS's body sync arrive separately) or that is still at a default position is skipped for
            // this frame, so the rope doesn't shoot off to the world origin.
            int count = segments.size() + 1;
            double link = rope.linkLength();
            double maxJump = 4 * link + 2; // no real body is this far from the last point kept
            int shift = startShifts.getOrDefault(ropeId, 0);

            List<Vector3d> controls = new ArrayList<>(count);
            List<Vector3d> ups = bodyRoll ? new ArrayList<>(count) : null;
            List<Double> materialList = new ArrayList<>(count);
            Vector3d lastWorld = null;
            boolean anyInRange = false;
            for (int i = 0; i < count; i++) {
                boolean anchor = i == 0 || i == count - 1;
                LocalPosAndBodyId p = i == 0 ? segments.get(0).pos0() : segments.get(i - 1).pos1();

                Vector3d world = anchor ? renderPos(shipWorld, p) : bodyRenderPos(shipWorld, p);
                if (world == null) continue;                                              // body not on the client yet
                if (!anchor && lastWorld != null && world.distance(lastWorld) > maxJump)
                    continue; // not a real position yet
                // Still in shipyard space: the ship isn't loaded on the client yet.
                if (VSGameUtilsKt.isBlockInShipyard(level, world.x, world.y, world.z)) return false;
                lastWorld = new Vector3d(world);

                Vector3d relative = world.sub(cameraPos.x, cameraPos.y, cameraPos.z);
                if (relative.lengthSquared() <= maxDistSq) anyInRange = true;
                controls.add(relative);
                // Body j = i - 1 is link j - shift of the rope's material; anchors are worked out from the bodies.
                materialList.add(anchor ? Double.NaN : (i - 1 - shift) * link);
                if (ups != null) ups.add(anchor ? null : bodyUp(shipWorld, p.id(), localUp));
            }
            if (!anyInRange || controls.size() < 2) return false;

            double[] material = new double[materialList.size()];
            for (int k = 0; k < material.length; k++) material[k] = materialList.get(k);

            int samples = Math.max(1, Math.min(SAMPLES_PER_LINK, MAX_SAMPLES / Math.max(1, controls.size() - 1)));

            Seed seed = lastSeeds.get(ropeId);
            RopePath path = RopePath.build(controls, ups, samples,
                    seed == null ? null : seed.side(), seed == null ? null : seed.tangent(), material, level, cameraPos);
            if (path == null) return false;
            lastSeeds.put(ropeId, new Seed(new Vector3d(path.side(0)), new Vector3d(path.tangent(0))));

            poseStack.pushPose();
            renderer.render(path, poseStack, bufferSource);
            poseStack.popPose();
            return true;
        }

        /**
         * World position of a rope body this frame, or null if the client doesn't have that body yet.
         */
        private static @Nullable Vector3d bodyRenderPos(VsiClientShipWorld shipWorld, LocalPosAndBodyId p) {
            if (p.id() == null) return null;
            ClientVsBody body = shipWorld.getAllBodies().getById(p.id());
            if (body == null) return null;
            return body.getRenderTransform().getToWorld().transformPosition(p.pos(), new Vector3d());
        }

        /**
         * World position of a rope point this frame. Ships and rope bodies use VS's render transform, which is
         * already interpolated between physics updates, so no extra partial-tick lerp is needed.
         */
        private static Vector3d renderPos(VsiClientShipWorld shipWorld, LocalPosAndBodyId p) {
            if (p.id() == null) return new Vector3d(p.pos());
            ClientVsBody body = shipWorld.getAllBodies().getById(p.id());
            if (body == null) return new Vector3d(p.pos());
            return body.getRenderTransform().getToWorld().transformPosition(p.pos(), new Vector3d());
        }

        /**
         * A rope body's up direction in the world, or null if the body isn't on the client.
         */
        private static @Nullable Vector3d bodyUp(VsiClientShipWorld shipWorld, @Nullable Long id, Vector3d localUp) {
            if (id == null) return null;
            ClientVsBody body = shipWorld.getAllBodies().getById(id);
            if (body == null) return null;
            return body.getRenderTransform().getRotation().transform(new Vector3d(localUp));
        }

        /**
         * The body axis that counts as "up": perpendicular to the axis that lies along the rope.
         */
        private static Vector3d bodyUpAxis(Vector3dc alongRope) {
            Vector3d up = Math.abs(alongRope.y()) < 0.9 ? new Vector3d(0, 1, 0) : new Vector3d(0, 0, 1);
            up.sub(new Vector3d(alongRope).mul(up.dot(alongRope)));
            return up.normalize();
        }
    }
}