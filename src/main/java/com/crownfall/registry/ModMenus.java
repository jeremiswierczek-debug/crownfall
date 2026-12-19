package com.crownfall.registry;

import com.crownfall.Crownfall;
import com.crownfall.menu.RelicMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    public static final MenuType<RelicMenu> RELIC = Registry.register(BuiltInRegistries.MENU, Crownfall.id("relics"),
            new MenuType<>(RelicMenu::new, FeatureFlags.VANILLA_SET));

    public static void init() {}
}
