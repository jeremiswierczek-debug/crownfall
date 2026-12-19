package com.crownfall.client.render;

import com.crownfall.Crownfall;
import com.crownfall.client.model.ShardlingModel;
import com.crownfall.entity.Shardling;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ShardlingRenderer extends MobRenderer<Shardling, ShardlingModel> {
    private static final ResourceLocation TEXTURE = Crownfall.id("textures/entity/shardling.png");

    public ShardlingRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ShardlingModel(ctx.bakeLayer(ShardlingModel.LAYER)), 0.4f);
        this.addLayer(new GlowLayer<>(this, Crownfall.id("textures/entity/shardling_glow.png")));
    }

    @Override
    public ResourceLocation getTextureLocation(Shardling entity) {
        return TEXTURE;
    }
}
