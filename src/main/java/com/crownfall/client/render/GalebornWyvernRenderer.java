package com.crownfall.client.render;

import com.crownfall.Crownfall;
import com.crownfall.client.model.GalebornWyvernModel;
import com.crownfall.entity.boss.GalebornWyvern;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GalebornWyvernRenderer extends MobRenderer<GalebornWyvern, GalebornWyvernModel> {
    private static final ResourceLocation TEXTURE = Crownfall.id("textures/entity/galeborn_wyvern.png");

    public GalebornWyvernRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GalebornWyvernModel(ctx.bakeLayer(GalebornWyvernModel.LAYER)), 1.8f);
        this.addLayer(new GlowLayer<>(this, Crownfall.id("textures/entity/galeborn_wyvern_glow.png")));
        this.addLayer(new ShieldLayer<>(this, this.getModel()));
    }

    @Override
    protected float getFlipDegrees(GalebornWyvern entity) {
        return 0.0f;
    }

    @Override
    public ResourceLocation getTextureLocation(GalebornWyvern entity) {
        return TEXTURE;
    }
}
