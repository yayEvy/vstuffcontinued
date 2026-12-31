package dev.flarelog.vstuff.client.renderers;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.flarelog.vstuff.index.VStuffRenderTypes;
import dev.flarelog.vstuff.infrastructure.config.VStuffConfigs;
import dev.flarelog.vstuff.internal.rendering.IRopeRenderer;
import dev.flarelog.vstuff.internal.rendering.RopeMesh;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import dev.flarelog.vstuff.internal.rendering.RopeShape;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3d;

/**
 * Textured rope, round or rectangular. Renderer params:
 * <pre>
 * "texture":     texture for the whole rope, or the top and bottom faces of a rect           (required)
 * "sideTexture": rect only: texture for the two thin side faces                               (default: texture)
 * "scale":       how much of the texture's width to use, centred, from 0 to 1                 (default 1)
 * "vScale":      texture repeats per block along the rope                                     (default 2.5)
 * "roll":        "transport" (twist-free) or "body" (faces follow the rope bodies, for belts) (default transport)
 * plus the shape params in {@link RopeShape}.
 * </pre>
 */
public class NormalRopeRenderer implements IRopeRenderer {

    public static final float DEFAULT_V_SCALE = 2.5f;
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png");

    private final ResourceLocation texture;
    private final @Nullable ResourceLocation sideTexture;
    private final RopeShape shape;
    private final float u0, u1;
    private final float vScale;
    private final RollSource roll;
    private final int argb;

    public NormalRopeRenderer(ResourceLocation texture, @Nullable ResourceLocation sideTexture, RopeShape shape,
                              float uScale, float vScale, RollSource roll, int argb) {
        this.texture = texture;
        this.sideTexture = sideTexture;
        this.shape = shape;
        this.u0 = (1 - uScale) / 2;
        this.u1 = u0 + uScale;
        this.vScale = vScale;
        this.roll = roll;
        this.argb = argb;
    }

    public static NormalRopeRenderer fromParams(JsonObject params) {
        ResourceLocation texture = ResourceLocation.bySeparator(params.get("texture").getAsString(), ':');
        ResourceLocation sideTexture = params.has("sideTexture")
                ? ResourceLocation.bySeparator(params.get("sideTexture").getAsString(), ':')
                : null;
        return new NormalRopeRenderer(texture, sideTexture, RopeShape.fromParams(params),
                floatOr(params, "scale", 1f), floatOr(params, "vScale", DEFAULT_V_SCALE), rollOf(params), 0xFFFFFFFF);
    }

    /**
     * A plain coloured rope: same shapes, white texture tinted with argb. Params: "hex" plus the shape params.
     */
    public static NormalRopeRenderer solidColour(int argb, JsonObject params) {
        return new NormalRopeRenderer(WHITE, null, RopeShape.fromParams(params), 1f, 1f, rollOf(params), argb | 0xFF000000);
    }

    private static void renderKnots(VertexConsumer vc, Matrix4f matrix, RopePath path) {
        int end = path.size() - 1;
        RopeKnotRenderer.renderKnot(vc, matrix, path.point(0), path.light(0), path.tangent(0), path.up(0), path.side(0));
        RopeKnotRenderer.renderKnot(vc, matrix, path.point(end), path.light(end),
                new Vector3d(path.tangent(end)).negate(), path.up(end), new Vector3d(path.side(end)).negate());
    }

    static float floatOr(JsonObject params, String key, float fallback) {
        return params.has(key) ? params.get(key).getAsFloat() : fallback;
    }

    static RollSource rollOf(JsonObject params) {
        String roll = params.has("roll") ? params.get("roll").getAsString() : "transport";
        return switch (roll) {
            case "transport" -> RollSource.TRANSPORT;
            case "body" -> RollSource.BODY;
            default -> throw new IllegalArgumentException("Unknown rope roll: " + roll);
        };
    }

    @Override
    public RollSource rollSource() {
        return roll;
    }

    @Override
    public void render(RopePath path, PoseStack pose, MultiBufferSource buffers) {
        PoseStack.Pose last = pose.last();

        // Everything that uses the main texture first: the buffer source finishes it once a side buffer is asked for.
        VertexConsumer main = buffers.getBuffer(VStuffRenderTypes.ropeRenderer(texture));
        if (shape.kind() == RopeShape.Kind.ROUND) {
            RopeMesh.tube(main, last, path, shape.radius(), shape.sides(), u0, u1, vScale, argb);
        } else {
            RopeMesh.box(main, last, path, shape.width(), shape.height(), RopeMesh.BoxFaces.TOP_BOTTOM, u0, u1, vScale, argb);
        }
        if (VStuffConfigs.client().ropeKnots.get()) renderKnots(main, last.pose(), path);

        if (shape.kind() == RopeShape.Kind.RECT) {
            VertexConsumer side = sideTexture == null ? main : buffers.getBuffer(VStuffRenderTypes.ropeRenderer(sideTexture));
            RopeMesh.box(side, last, path, shape.width(), shape.height(), RopeMesh.BoxFaces.SIDES, u0, u1, vScale, argb);
        }
    }
}