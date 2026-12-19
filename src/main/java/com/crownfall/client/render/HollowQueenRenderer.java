package com.crownfall.client.render;

import com.crownfall.Crownfall;
import com.crownfall.client.model.HollowQueenModel;
import com.crownfall.entity.boss.HollowQueen;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HollowQueenRenderer extends MobRenderer<HollowQueen, HollowQueenModel> {
    private static final ResourceLocation TEXTURE = Crownfall.id("textures/entity/hollow_queen.png");

    public HollowQueenRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HollowQueenModel(ctx.bakeLayer(HollowQueenModel.LAYER)), 0.7f);
        this.addLayer(new GlowLayer<>(this, Crownfall.id("textures/entity/hollow_queen_glow.png")));
        this.addLayer(new ShieldLayer<>(this, this.getModel()));
    }

    @Override
    protected void scale(HollowQueen entity, PoseStack poseStack, float partialTick) {
        if (entity.deathTime > 0) {
            float t = Math.min(1.0f, (entity.deathTime + partialTick) / 70.0f);
            float s = 1.0f - t * 0.6f;
            poseStack.scale(s, 1.0f + t * 0.3f, s);
        }
    }

    @Override
    protected float getFlipDegrees(HollowQueen entity) {
        return 0.0f;
    }

    @Override
    public ResourceLocation getTextureLocation(HollowQueen entity) {
        return TEXTURE;
    }
}
