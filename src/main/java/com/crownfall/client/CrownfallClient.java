package com.crownfall.client;

import com.crownfall.Crownfall;
import com.crownfall.client.hud.BossHud;
import com.crownfall.client.model.*;
import com.crownfall.client.particle.CrownfallParticle;
import com.crownfall.client.particle.ShockwaveParticle;
import com.crownfall.client.render.*;
import com.crownfall.client.screen.RelicScreen;
import com.crownfall.network.OpenRelicPayload;
import com.crownfall.registry.ModBlocks;
import com.crownfall.registry.ModEntities;
import com.crownfall.registry.ModMenus;
import com.crownfall.registry.ModParticles;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import org.lwjgl.glfw.GLFW;

public class CrownfallClient implements ClientModInitializer {
    public static KeyMapping relicKey;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CrownedSentinelModel.LAYER, CrownedSentinelModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ShardlingModel.LAYER, ShardlingModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CrystalWispModel.LAYER, CrystalWispModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(GalebornWyvernModel.LAYER, GalebornWyvernModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(HollowQueenModel.LAYER, HollowQueenModel::createBodyLayer);

        EntityRendererRegistry.register(ModEntities.CROWNED_SENTINEL, CrownedSentinelRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHARDLING, ShardlingRenderer::new);
        EntityRendererRegistry.register(ModEntities.CRYSTAL_WISP, CrystalWispRenderer::new);
        EntityRendererRegistry.register(ModEntities.GALEBORN_WYVERN, GalebornWyvernRenderer::new);
        EntityRendererRegistry.register(ModEntities.HOLLOW_QUEEN, HollowQueenRenderer::new);
        EntityRendererRegistry.register(ModEntities.GALE_ORB,
                ctx -> new GlowProjectileRenderer<>(ctx, Crownfall.id("textures/entity/gale_orb.png"), 1.2f, 14f));
        EntityRendererRegistry.register(ModEntities.CRYSTAL_SHARD,
                ctx -> new GlowProjectileRenderer<>(ctx, Crownfall.id("textures/entity/crystal_shard.png"), 0.75f, 28f));
        EntityRendererRegistry.register(ModEntities.TELEGRAPH_HAZARD, TelegraphRenderer::new);

        ParticleFactoryRegistry particles = ParticleFactoryRegistry.getInstance();
        particles.register(ModParticles.CRYSTAL_SPARK, sprites -> new CrownfallParticle.Provider(sprites, CrownfallParticle.Style.SPARK));
        particles.register(ModParticles.GALE, sprites -> new CrownfallParticle.Provider(sprites, CrownfallParticle.Style.GALE));
        particles.register(ModParticles.WARNING_RUNE, sprites -> new CrownfallParticle.Provider(sprites, CrownfallParticle.Style.RUNE));
        particles.register(ModParticles.STORM_EMBER, sprites -> new CrownfallParticle.Provider(sprites, CrownfallParticle.Style.EMBER));
        particles.register(ModParticles.SHOCKWAVE, ShockwaveParticle.Provider::new);

        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.STORM_CRYSTAL, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.STORM_CLOUD, RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.WYVERN_ROOST, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HOLLOW_ALTAR, RenderType.cutout());

        MenuScreens.register(ModMenus.RELIC, RelicScreen::new);

        relicKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.crownfall.relics", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R, "key.categories.crownfall"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (relicKey.consumeClick()) {
                if (mc.player != null && mc.screen == null) {
                    ClientPlayNetworking.send(new OpenRelicPayload());
                }
            }
            BossHud.tick(mc);
        });
        HudRenderCallback.EVENT.register(BossHud::render);

        ClientSmokeTest.init();
    }
}
