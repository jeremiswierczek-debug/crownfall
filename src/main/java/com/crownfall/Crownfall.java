package com.crownfall;

import com.crownfall.logic.PlayerEffects;
import com.crownfall.logic.SmokeTest;
import com.crownfall.network.ModNetworking;
import com.crownfall.registry.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Crownfall implements ModInitializer {
    public static final String MOD_ID = "crownfall";
    public static final Logger LOGGER = LoggerFactory.getLogger("Crownfall");

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModSounds.init();
        ModParticles.init();
        ModBlocks.init();
        ModEntities.init();
        ModItems.init();
        ModMenus.init();
        ModAttachments.init();
        ModTabs.init();
        ModNetworking.init();
        PlayerEffects.init();
        SmokeTest.init();
        LOGGER.info("The storm gathers over the Crownfall spires.");
    }
}
