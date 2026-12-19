package com.crownfall.registry;

import com.crownfall.Crownfall;
import com.crownfall.block.StormCloudBlock;
import com.crownfall.block.SummoningBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    public static final Block STORMSTONE = reg("stormstone", new Block(stone().strength(2.0f, 6.0f).sound(SoundType.DEEPSLATE)));
    public static final Block STORMSTONE_BRICKS = reg("stormstone_bricks", new Block(stone().strength(2.5f, 6.0f).sound(SoundType.DEEPSLATE_BRICKS)));
    public static final Block CHISELED_STORMSTONE = reg("chiseled_stormstone", new Block(stone().strength(2.5f, 6.0f).sound(SoundType.DEEPSLATE_BRICKS)));
    public static final Block SKYCRYSTAL_ORE = reg("skycrystal_ore", new DropExperienceBlock(UniformInt.of(3, 7),
            stone().strength(4.0f, 6.0f).sound(SoundType.DEEPSLATE).lightLevel(s -> 4)));
    public static final Block SKYCRYSTAL_BLOCK = reg("skycrystal_block", new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_BLUE).requiresCorrectToolForDrops().strength(5.0f, 6.0f)
            .sound(SoundType.AMETHYST).lightLevel(s -> 7)));
    public static final Block STORM_CRYSTAL = reg("storm_crystal", new AmethystClusterBlock(7.0f, 3.0f, BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PURPLE).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER)
            .strength(1.5f).lightLevel(s -> 10).pushReaction(PushReaction.DESTROY)));
    public static final Block STORM_CLOUD = reg("storm_cloud", new StormCloudBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY).noCollission().noOcclusion().strength(0.2f).sound(SoundType.WOOL)
            .isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false).isRedstoneConductor((s, l, p) -> false)));
    public static final Block WYVERN_ROOST = reg("wyvern_roost", new SummoningBlock(SummoningBlock.Kind.WYVERN, BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_CYAN).requiresCorrectToolForDrops().strength(6.0f, 1200.0f).noOcclusion()
            .sound(SoundType.DEEPSLATE_BRICKS).lightLevel(s -> 9)));
    public static final Block HOLLOW_ALTAR = reg("hollow_altar", new SummoningBlock(SummoningBlock.Kind.QUEEN, BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(6.0f, 1200.0f).noOcclusion()
            .sound(SoundType.DEEPSLATE_BRICKS).lightLevel(s -> 11)));

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                .instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops();
    }

    private static Block reg(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, Crownfall.id(name), block);
    }

    public static void init() {}
}
