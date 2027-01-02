package dev.flarelog.vstuff.internal.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;

public interface IRopeRenderer {
    void render(RopePath path, PoseStack pose, MultiBufferSource buffers);

    default RollSource rollSource() {
        return RollSource.TRANSPORT;
    }

    enum RollSource {
        TRANSPORT,
        BODY
    }
}