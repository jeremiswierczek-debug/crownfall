package com.crownfall.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Draws a projectile as a glowing, spinning sprite that always faces the camera. */
public class GlowProjectileRenderer<T extends Entity> extends EntityRenderer<T> {
    private final ResourceLocation texture;
    private final RenderType renderType;
    private final float size;
    private final float spin;

    public GlowProjectileRenderer(EntityRendererProvider.Context ctx, ResourceLocation texture, float size, float spin) {
        super(ctx);
        this.texture = texture;
        this.renderType = RenderType.entityTranslucentEmissive(texture);
        this.size = size;
        this.spin = spin;
    }

    @Override
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0, entity.getBbHeight() * 0.5, 0.0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees((entity.tickCount + partialTick) * spin));
        poseStack.scale(size, size, size);
        VertexConsumer vc = buffers.getBuffer(renderType);
        PoseStack.Pose pose = poseStack.last();
        vertex(vc, pose, -0.5f, -0.5f, 0f, 1f);
        vertex(vc, pose, 0.5f, -0.5f, 1f, 1f);
        vertex(vc, pose, 0.5f, 0.5f, 1f, 0f);
        vertex(vc, pose, -0.5f, 0.5f, 0f, 0f);
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffers, light);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float u, float v) {
        vc.addVertex(pose, x, y, 0.0f).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
