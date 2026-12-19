package com.crownfall.client.render;

import com.crownfall.Crownfall;
import com.crownfall.client.model.CrownedSentinelModel;
import com.crownfall.entity.CrownedSentinel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CrownedSentinelRenderer extends MobRenderer<CrownedSentinel, CrownedSentinelModel> {
    private static final ResourceLocation TEXTURE = Crownfall.id("textures/entity/crowned_sentinel.png");

    public CrownedSentinelRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CrownedSentinelModel(ctx.bakeLayer(CrownedSentinelModel.LAYER)), 0.55f);
        this.addLayer(new GlowLayer<>(this, Crownfall.id("textures/entity/crowned_sentinel_glow.png")));
    }

    @Override
    public ResourceLocation getTextureLocation(CrownedSentinel entity) {
        return TEXTURE;
    }
}
