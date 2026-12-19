package com.crownfall.registry;

import com.crownfall.Crownfall;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class ModTags {
    public static final TagKey<Item> RELICS = TagKey.create(Registries.ITEM, Crownfall.id("relics"));
    public static final TagKey<Structure> STORM_SPIRES = TagKey.create(Registries.STRUCTURE, Crownfall.id("storm_spires"));
}
