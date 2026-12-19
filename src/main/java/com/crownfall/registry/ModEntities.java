package com.crownfall.registry;

import com.crownfall.Crownfall;
import com.crownfall.entity.*;
import com.crownfall.entity.boss.GalebornWyvern;
import com.crownfall.entity.boss.HollowQueen;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
    public static final EntityType<CrownedSentinel> CROWNED_SENTINEL = reg("crowned_sentinel",
            EntityType.Builder.of(CrownedSentinel::new, MobCategory.MONSTER).sized(0.7f, 2.2f).eyeHeight(1.85f).clientTrackingRange(10));
    public static final EntityType<Shardling> SHARDLING = reg("shardling",
            EntityType.Builder.of(Shardling::new, MobCategory.MONSTER).sized(0.7f, 0.6f).eyeHeight(0.4f).clientTrackingRange(8));
    public static final EntityType<CrystalWisp> CRYSTAL_WISP = reg("crystal_wisp",
            EntityType.Builder.of(CrystalWisp::new, MobCategory.MONSTER).sized(0.6f, 0.8f).eyeHeight(0.45f).fireImmune().clientTrackingRange(8));
    public static final EntityType<GalebornWyvern> GALEBORN_WYVERN = reg("galeborn_wyvern",
            EntityType.Builder.of(GalebornWyvern::new, MobCategory.MONSTER).sized(3.0f, 2.0f).eyeHeight(1.4f).fireImmune().clientTrackingRange(12));
    public static final EntityType<HollowQueen> HOLLOW_QUEEN = reg("hollow_queen",
            EntityType.Builder.of(HollowQueen::new, MobCategory.MONSTER).sized(0.9f, 2.7f).eyeHeight(2.3f).fireImmune().clientTrackingRange(12));

    public static final EntityType<GaleOrb> GALE_ORB = reg("gale_orb",
            EntityType.Builder.<GaleOrb>of(GaleOrb::new, MobCategory.MISC).sized(0.75f, 0.75f).clientTrackingRange(6).updateInterval(2));
    public static final EntityType<CrystalShard> CRYSTAL_SHARD = reg("crystal_shard",
            EntityType.Builder.<CrystalShard>of(CrystalShard::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(2));
    public static final EntityType<TelegraphHazard> TELEGRAPH_HAZARD = reg("telegraph_hazard",
            EntityType.Builder.<TelegraphHazard>of(TelegraphHazard::new, MobCategory.MISC).sized(1.0f, 0.2f).noSave().noSummon()
                    .clientTrackingRange(8).updateInterval(20));

    private static <T extends Entity> EntityType<T> reg(String name, EntityType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, Crownfall.id(name), builder.build(name));
    }

    private static <T extends Mob> boolean anyLight(EntityType<T> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                    net.minecraft.world.entity.MobSpawnType reason, net.minecraft.core.BlockPos pos,
                                                    net.minecraft.util.RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(CROWNED_SENTINEL, CrownedSentinel.createAttributes());
        FabricDefaultAttributeRegistry.register(SHARDLING, Shardling.createAttributes());
        FabricDefaultAttributeRegistry.register(CRYSTAL_WISP, CrystalWisp.createAttributes());
        FabricDefaultAttributeRegistry.register(GALEBORN_WYVERN, GalebornWyvern.createAttributes());
        FabricDefaultAttributeRegistry.register(HOLLOW_QUEEN, HollowQueen.createAttributes());

        SpawnPlacements.register(CROWNED_SENTINEL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::anyLight);
        SpawnPlacements.register(SHARDLING, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::anyLight);
        SpawnPlacements.register(CRYSTAL_WISP, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::anyLight);
    }
}
