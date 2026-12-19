package com.crownfall.client.render;

import com.crownfall.Crownfall;
import com.crownfall.entity.TelegraphHazard;
import com.crownfall.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws the glowing warning circles on the ground, the inner disc that fills up until the hit lands,
 * and the crystals that burst out of the ground or fall from the sky.
 */
public class TelegraphRenderer extends EntityRenderer<TelegraphHazard> {
    private static final ResourceLocation RING = Crownfall.id("textures/entity/telegraph_ring.png");
    private static final ResourceLocation FILL = Crownfall.id("textures/entity/telegraph_fill.png");

    public TelegraphRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0f;
    }

    @Override
    public boolean shouldRender(TelegraphHazard entity, Frustum frustum, double x, double y, double z) {
        return true;
    }

    private static int color(TelegraphHazard.Kind kind) {
        return switch (kind) {
            case STORM -> 0x78E6FF;
            case ERUPTION -> 0xC878FF;
            case SHARD_RAIN -> 0xFF6EDC;
            case DIVE_MARK -> 0xFF7A3C;
        };
    }

    @Override
    public void render(TelegraphHazard entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        TelegraphHazard.Kind kind = entity.getKind();
        float age = entity.age + partialTick;
        int warmup = entity.getWarmup();
        float charge = entity.getCharge(partialTick);
        float radius = entity.getRadius();
        int rgb = color(kind);

        if (entity.age < warmup) {
            float pulse = 0.8f + 0.2f * Mth.sin(age * 0.6f);
            float fadeIn = Math.min(1.0f, age / 5.0f);
            poseStack.pushPose();
            poseStack.translate(0.0, 0.03, 0.0);
            poseStack.mulPose(Axis.YP.rotationDegrees(age * 3.0f));
            disc(poseStack, buffers.getBuffer(RenderType.entityTranslucentEmissive(RING)), radius * (1.08f - 0.08f * charge), rgb,
                    (0.55f + 0.45f * charge) * pulse * fadeIn);
            poseStack.popPose();
            poseStack.pushPose();
            poseStack.translate(0.0, 0.02, 0.0);
            disc(poseStack, buffers.getBuffer(RenderType.entityTranslucentEmissive(FILL)), Math.max(0.05f, radius * charge), rgb,
                    0.25f + 0.4f * charge);
            poseStack.popPose();
        }

        if (kind == TelegraphHazard.Kind.SHARD_RAIN && entity.age < warmup) {
            float remaining = warmup - age;
            if (remaining < 14.0f) {
                float height = Math.max(0.0f, remaining / 14.0f) * 16.0f;
                BlockState state = ModBlocks.STORM_CRYSTAL.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.DOWN);
                poseStack.pushPose();
                poseStack.translate(0.0, height, 0.0);
                poseStack.scale(1.8f, 2.4f, 1.8f);
                poseStack.translate(-0.5, 0.0, -0.5);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }
        }

        if (kind == TelegraphHazard.Kind.ERUPTION && entity.age >= warmup) {
            float t = age - warmup;
            float grow = Math.min(1.0f, t / 3.0f);
            float shrink = Math.min(1.0f, Math.max(0.0f, (TelegraphHazard.LINGER_TICKS - t) / 5.0f));
            float s = grow * shrink;
            if (s > 0.01f) {
                BlockState state = ModBlocks.STORM_CRYSTAL.defaultBlockState();
                long seed = entity.getId() * 31L;
                int count = 5;
                for (int i = 0; i < count; i++) {
                    double a = (i + (seed % 7) * 0.13) * Math.PI * 2 / count;
                    double d = i == 0 ? 0.0 : radius * 0.55;
                    float tall = i == 0 ? 2.6f : 1.6f + (float) ((seed >> i) & 3) * 0.2f;
                    poseStack.pushPose();
                    poseStack.translate(Math.cos(a) * d, 0.0, Math.sin(a) * d);
                    poseStack.mulPose(Axis.YP.rotationDegrees((float) (a * 57.0)));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(i == 0 ? 0.0f : 18.0f));
                    poseStack.scale(1.3f * s, tall * s, 1.3f * s);
                    poseStack.translate(-0.5, 0.0, -0.5);
                    Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                    poseStack.popPose();
                }
            }
        }
        super.render(entity, yaw, partialTick, poseStack, buffers, light);
    }

    private static void disc(PoseStack poseStack, VertexConsumer vc, float r, int rgb, float alpha) {
        PoseStack.Pose pose = poseStack.last();
        int a = Mth.clamp((int) (alpha * 255), 0, 255);
        int cr = (rgb >> 16) & 0xFF, cg = (rgb >> 8) & 0xFF, cb = rgb & 0xFF;
        vc.addVertex(pose, -r, 0, -r).setColor(cr, cg, cb, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        vc.addVertex(pose, -r, 0, r).setColor(cr, cg, cb, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        vc.addVertex(pose, r, 0, r).setColor(cr, cg, cb, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        vc.addVertex(pose, r, 0, -r).setColor(cr, cg, cb, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(TelegraphHazard entity) {
        return RING;
    }
}
