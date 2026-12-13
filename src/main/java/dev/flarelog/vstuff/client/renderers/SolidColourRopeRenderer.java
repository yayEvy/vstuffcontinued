package dev.flarelog.vstuff.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.flarelog.vstuff.internal.rendering.IRopeRenderer;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import static dev.flarelog.vstuff.internal.utility.RopeRenderUtils.*;

public class SolidColourRopeRenderer implements IRopeRenderer {

    private static final RenderType RENDER_TYPE = RenderType.entityCutout(ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png"));

    private final int argb;

    public SolidColourRopeRenderer(int argb) {
        this.argb = argb | 0xFF000000; // always opaque
    }

    @Override
    public void render(RopePath path, PoseStack poseStack, MultiBufferSource buffers) {
        double halfSide = getRopeWidth() * 0.6;
        tube(buffers.getBuffer(RENDER_TYPE), poseStack.last(), path, halfSide * Math.sqrt(2), 4, Math.PI / 4, false, NORMAL_ROPE_V_SCALE, 0f, 1f, argb);
    }

    @Override
    public RenderType getRenderType() {
        return RENDER_TYPE;
    }
}