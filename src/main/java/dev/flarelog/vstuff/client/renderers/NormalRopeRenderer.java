package dev.flarelog.vstuff.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.flarelog.vstuff.infrastructure.config.VStuffConfigs;
import dev.flarelog.vstuff.internal.rendering.IRopeRenderer;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import static dev.flarelog.vstuff.internal.utility.RopeRenderUtils.*;

public class NormalRopeRenderer implements IRopeRenderer {

    private final RenderType renderType;
    private final float uMax;

    public NormalRopeRenderer(ResourceLocation texture, float uMax) {
        this.renderType = RenderType.entityCutout(texture); // cached these per texture
        this.uMax = uMax;
    }

    @Override
    public void render(RopePath path, PoseStack poseStack, MultiBufferSource buffers) {
        VertexConsumer consumer = buffers.getBuffer(renderType);
        PoseStack.Pose pose = poseStack.last();

        double halfSide = getRopeWidth() * 0.6;
        float uMin = (1.0f - uMax) / 2.0f;

        tube(consumer, pose, path, halfSide * Math.sqrt(2), 4, Math.PI / 4, false, NORMAL_ROPE_V_SCALE, uMin, uMin + uMax, WHITE);

        if (VStuffConfigs.client().ropeKnots.get()) {
            RopeKnotRenderer.renderKnot(consumer, pose, path, 0);
            RopeKnotRenderer.renderKnot(consumer, pose, path, path.size - 1);
        }
    }

    @Override
    public RenderType getRenderType() {
        return renderType;
    }
}