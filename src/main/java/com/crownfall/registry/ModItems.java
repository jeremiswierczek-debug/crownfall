package com.crownfall.registry;

import com.crownfall.Crownfall;
import com.crownfall.item.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;

public final class ModItems {
    public static final Item SKYCRYSTAL = reg("skycrystal", new LoreItem(new Item.Properties(), 1));
    public static final Item GALE_HEART = reg("gale_heart", new LoreItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), 2) {
        @Override public boolean isFoil(ItemStack stack) { return true; }
    });
    public static final Item CROWN_SHARD = reg("crown_shard", new RelicItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final Item CROWNBREAKER = reg("crownbreaker", new WarhammerItem(ModMaterials.CROWNBREAKER,
            new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                    .attributes(SwordItem.createAttributes(ModMaterials.CROWNBREAKER, 6, -3.1f))));
    public static final Item STORMSEEKER_SIGIL = reg("stormseeker_sigil", new StormseekerSigilItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final Item SKYCRYSTAL_HELMET = reg("skycrystal_helmet", armor(ArmorItem.Type.HELMET));
    public static final Item SKYCRYSTAL_CHESTPLATE = reg("skycrystal_chestplate", armor(ArmorItem.Type.CHESTPLATE));
    public static final Item SKYCRYSTAL_LEGGINGS = reg("skycrystal_leggings", armor(ArmorItem.Type.LEGGINGS));
    public static final Item SKYCRYSTAL_BOOTS = reg("skycrystal_boots", armor(ArmorItem.Type.BOOTS));

    public static final Item CROWNED_SENTINEL_SPAWN_EGG = reg("crowned_sentinel_spawn_egg",
            new SpawnEggItem(ModEntities.CROWNED_SENTINEL, 0x3a3f5c, 0xe8c25a, new Item.Properties()));
    public static final Item SHARDLING_SPAWN_EGG = reg("shardling_spawn_egg",
            new SpawnEggItem(ModEntities.SHARDLING, 0x4b2a78, 0xc79bff, new Item.Properties()));
    public static final Item CRYSTAL_WISP_SPAWN_EGG = reg("crystal_wisp_spawn_egg",
            new SpawnEggItem(ModEntities.CRYSTAL_WISP, 0x9fe8ff, 0xb36bff, new Item.Properties()));
    public static final Item GALEBORN_WYVERN_SPAWN_EGG = reg("galeborn_wyvern_spawn_egg",
            new SpawnEggItem(ModEntities.GALEBORN_WYVERN, 0x2c3e57, 0x7fe3ff, new Item.Properties()));
    public static final Item HOLLOW_QUEEN_SPAWN_EGG = reg("hollow_queen_spawn_egg",
            new SpawnEggItem(ModEntities.HOLLOW_QUEEN, 0x2a1640, 0xd08bff, new Item.Properties()));

    public static final Item STORMSTONE = block(ModBlocks.STORMSTONE);
    public static final Item STORMSTONE_BRICKS = block(ModBlocks.STORMSTONE_BRICKS);
    public static final Item CHISELED_STORMSTONE = block(ModBlocks.CHISELED_STORMSTONE);
    public static final Item SKYCRYSTAL_ORE = block(ModBlocks.SKYCRYSTAL_ORE);
    public static final Item SKYCRYSTAL_BLOCK = block(ModBlocks.SKYCRYSTAL_BLOCK);
    public static final Item STORM_CRYSTAL = block(ModBlocks.STORM_CRYSTAL);
    public static final Item STORM_CLOUD = block(ModBlocks.STORM_CLOUD);
    public static final Item WYVERN_ROOST = reg("wyvern_roost", new BlockItem(ModBlocks.WYVERN_ROOST, new Item.Properties().rarity(Rarity.RARE)));
    public static final Item HOLLOW_ALTAR = reg("hollow_altar", new BlockItem(ModBlocks.HOLLOW_ALTAR, new Item.Properties().rarity(Rarity.EPIC)));

    private static Item armor(ArmorItem.Type type) {
        return new SkycrystalArmorItem(ModMaterials.SKYCRYSTAL, type,
                new Item.Properties().durability(type.getDurability(30)).rarity(Rarity.RARE));
    }

    private static Item block(Block block) {
        return Registry.register(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK.getKey(block), new BlockItem(block, new Item.Properties()));
    }

    private static Item reg(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Crownfall.id(name), item);
    }

    public static void init() {}
}
