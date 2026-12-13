package dev.flarelog.vstuff.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.flarelog.vstuff.internal.rendering.IRopeRenderer;
import dev.flarelog.vstuff.internal.rendering.RopePath;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;

import static dev.flarelog.vstuff.internal.utility.RopeRenderUtils.*;

public class ChainRopeRenderer implements IRopeRenderer {

    private final RenderType renderType;

    public ChainRopeRenderer(ResourceLocation texture) {
        this.renderType = RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public void render(RopePath path, PoseStack poseStack, MultiBufferSource buffers) {
        VertexConsumer c = buffers.getBuffer(renderType);
        Matrix4f m = poseStack.last().pose();
        Matrix3f nm = poseStack.last().normal();
        double hw = getRopeWidth() * 1.5;

        quadStrip(c, m, nm, path, hw, 1, 1);   // along binormal + normal
        quadStrip(c, m, nm, path, hw, 1, -1);  // along binormal - normal
    }

    /**
     * One flat strip along the rope, spanning (bSign * binormal + nSign * normal) * hw on each side.
     */
    private static void quadStrip(VertexConsumer c, Matrix4f m, Matrix3f nm, RopePath p, double hw, int bSign, int nSign) {
        for (int i = 0; i < p.size - 1; i++) {
            float v0 = (float) (p.distance[i] * CHAIN_ROPE_V_SCALE);
            float v1 = (float) (p.distance[i + 1] * CHAIN_ROPE_V_SCALE);
            Vector3d o0 = p.pos[i], o1 = p.pos[i + 1];
            Vector3d d0 = offset(p, i, hw, bSign, nSign), d1 = offset(p, i + 1, hw, bSign, nSign);
            Vector3d n = new Vector3d(p.tangent[i]).cross(d0).normalize();

            vertex(c, m, nm, o0.x - d0.x, o0.y - d0.y, o0.z - d0.z, WHITE, 0f, v0, p.light[i], n.x, n.y, n.z);
            vertex(c, m, nm, o1.x - d1.x, o1.y - d1.y, o1.z - d1.z, WHITE, 0f, v1, p.light[i + 1], n.x, n.y, n.z);
            vertex(c, m, nm, o1.x + d1.x, o1.y + d1.y, o1.z + d1.z, WHITE, 1f, v1, p.light[i + 1], n.x, n.y, n.z);
            vertex(c, m, nm, o0.x + d0.x, o0.y + d0.y, o0.z + d0.z, WHITE, 1f, v0, p.light[i], n.x, n.y, n.z);
        }
    }

    private static Vector3d offset(RopePath p, int i, double hw, int bSign, int nSign) {
        return new Vector3d(p.binormal[i]).mul(bSign * hw).fma(nSign * hw, p.normal[i]);
    }

    @Override
    public RenderType getRenderType() {
        return renderType;
    }
}