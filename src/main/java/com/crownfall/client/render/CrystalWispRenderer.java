package com.crownfall.client.render;

import com.crownfall.Crownfall;
import com.crownfall.client.model.CrystalWispModel;
import com.crownfall.entity.CrystalWisp;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public class CrystalWispRenderer extends MobRenderer<CrystalWisp, CrystalWispModel> {
    private static final ResourceLocation TEXTURE = Crownfall.id("textures/entity/crystal_wisp.png");

    public CrystalWispRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CrystalWispModel(ctx.bakeLayer(CrystalWispModel.LAYER)), 0.25f);
        this.addLayer(new GlowLayer<>(this, Crownfall.id("textures/entity/crystal_wisp_glow.png")));
    }

    @Override
    protected int getBlockLightLevel(CrystalWisp entity, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(CrystalWisp entity) {
        return TEXTURE;
    }
}
