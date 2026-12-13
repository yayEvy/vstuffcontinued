package dev.flarelog.vstuff.internal.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public interface IRopeRenderer {

    /**
     * Draws one whole rope. Positions in the path are camera-relative.
     */
    void render(RopePath path, PoseStack poseStack, MultiBufferSource buffers);

    /**
     * Return the same instance every call or I <i>WILL</i> FIND YOU
     */
    RenderType getRenderType();
}
