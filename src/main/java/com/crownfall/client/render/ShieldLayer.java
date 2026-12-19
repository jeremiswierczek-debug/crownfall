package com.crownfall.client.render;

import com.crownfall.Crownfall;
import com.crownfall.entity.boss.CrownfallBoss;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;

/** The shimmering barrier drawn around a boss while it can't be hurt (intro and phase changes). */
public class ShieldLayer<T extends CrownfallBoss, M extends EntityModel<T>> extends EnergySwirlLayer<T, M> {
    private static final ResourceLocation TEXTURE = Crownfall.id("textures/entity/boss_shield.png");
    private final M model;

    public ShieldLayer(RenderLayerParent<T, M> parent, M model) {
        super(parent);
        this.model = model;
    }

    @Override
    protected float xOffset(float ticks) {
        return ticks * 0.012f;
    }

    @Override
    protected ResourceLocation getTextureLocation() {
        return TEXTURE;
    }

    @Override
    protected EntityModel<T> model() {
        return model;
    }
}
