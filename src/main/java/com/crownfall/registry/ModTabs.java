package com.crownfall.registry;

import com.crownfall.Crownfall;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
    public static final CreativeModeTab MAIN = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Crownfall.id("main"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModItems.CROWN_SHARD))
                    .title(Component.translatable("itemGroup.crownfall.main"))
                    .displayItems((params, out) -> {
                        out.accept(ModItems.STORMSEEKER_SIGIL);
                        out.accept(ModItems.SKYCRYSTAL);
                        out.accept(ModItems.GALE_HEART);
                        out.accept(ModItems.CROWN_SHARD);
                        out.accept(ModItems.CROWNBREAKER);
                        out.accept(ModItems.SKYCRYSTAL_HELMET);
                        out.accept(ModItems.SKYCRYSTAL_CHESTPLATE);
                        out.accept(ModItems.SKYCRYSTAL_LEGGINGS);
                        out.accept(ModItems.SKYCRYSTAL_BOOTS);
                        out.accept(ModItems.WYVERN_ROOST);
                        out.accept(ModItems.HOLLOW_ALTAR);
                        out.accept(ModItems.STORMSTONE);
                        out.accept(ModItems.STORMSTONE_BRICKS);
                        out.accept(ModItems.CHISELED_STORMSTONE);
                        out.accept(ModItems.SKYCRYSTAL_ORE);
                        out.accept(ModItems.SKYCRYSTAL_BLOCK);
                        out.accept(ModItems.STORM_CRYSTAL);
                        out.accept(ModItems.STORM_CLOUD);
                        out.accept(ModItems.CROWNED_SENTINEL_SPAWN_EGG);
                        out.accept(ModItems.SHARDLING_SPAWN_EGG);
                        out.accept(ModItems.CRYSTAL_WISP_SPAWN_EGG);
                        out.accept(ModItems.GALEBORN_WYVERN_SPAWN_EGG);
                        out.accept(ModItems.HOLLOW_QUEEN_SPAWN_EGG);
                    })
                    .build());

    public static void init() {}
}
