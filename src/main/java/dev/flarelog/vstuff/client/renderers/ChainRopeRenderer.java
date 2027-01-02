package dev.flarelog.vstuff.client.renderers;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.flarelog.vstuff.index.VStuffRenderTypes;
import dev.flarelog.vstuff.internal.rendering.IRopeRenderer;
import dev.flarelog.vstuff.internal.rendering.RopeMesh;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import dev.flarelog.vstuff.internal.utility.RopeRenderUtils;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

/**
 * Chain: two textured planes crossed along the rope. Renderer params:
 * <pre>
 * "texture": the chain texture                                         (required)
 * "width":   width of each plane in blocks (default: the ropeThickness config * 3)
 * "vScale":  texture repeats per block along the rope                  (default 1.2)
 * </pre>
 */
public class ChainRopeRenderer implements IRopeRenderer {

    public static final float DEFAULT_V_SCALE = 1.2f;

    private final ResourceLocation texture;
    private final Double width; // null: follow the config
    private final float vScale;

    public ChainRopeRenderer(ResourceLocation texture, Double width, float vScale) {
        this.texture = texture;
        this.width = width;
        this.vScale = vScale;
    }

    public static ChainRopeRenderer fromParams(JsonObject params) {
        ResourceLocation texture = ResourceLocation.bySeparator(params.get("texture").getAsString(), ':');
        Double width = params.has("width") ? params.get("width").getAsDouble() : null;
        return new ChainRopeRenderer(texture, width, NormalRopeRenderer.floatOr(params, "vScale", DEFAULT_V_SCALE));
    }

    @Override
    public void render(RopePath path, PoseStack pose, MultiBufferSource buffers) {
        double halfWidth = width != null ? width / 2 : RopeRenderUtils.getRopeWidth() * 1.5;
        RopeMesh.crossedPlanes(buffers.getBuffer(VStuffRenderTypes.chainRenderer(texture)), pose.last(), path,
                halfWidth, vScale, 0xFFFFFFFF);
    }
}