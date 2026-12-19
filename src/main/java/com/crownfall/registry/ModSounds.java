package com.crownfall.registry;

import com.crownfall.Crownfall;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    public static final SoundEvent WYVERN_AMBIENT = reg("entity.galeborn_wyvern.ambient");
    public static final SoundEvent WYVERN_ROAR = reg("entity.galeborn_wyvern.roar");
    public static final SoundEvent WYVERN_HURT = reg("entity.galeborn_wyvern.hurt");
    public static final SoundEvent WYVERN_DEATH = reg("entity.galeborn_wyvern.death");
    public static final SoundEvent WYVERN_FLAP = reg("entity.galeborn_wyvern.flap");
    public static final SoundEvent WYVERN_GUST = reg("entity.galeborn_wyvern.gust");
    public static final SoundEvent WYVERN_SCREECH = reg("entity.galeborn_wyvern.screech");
    public static final SoundEvent WYVERN_IMPACT = reg("entity.galeborn_wyvern.impact");

    public static final SoundEvent QUEEN_AMBIENT = reg("entity.hollow_queen.ambient");
    public static final SoundEvent QUEEN_HURT = reg("entity.hollow_queen.hurt");
    public static final SoundEvent QUEEN_DEATH = reg("entity.hollow_queen.death");
    public static final SoundEvent QUEEN_CAST = reg("entity.hollow_queen.cast");
    public static final SoundEvent QUEEN_TELEPORT = reg("entity.hollow_queen.teleport");
    public static final SoundEvent QUEEN_SCREAM = reg("entity.hollow_queen.scream");
    public static final SoundEvent QUEEN_NOVA = reg("entity.hollow_queen.nova");

    public static final SoundEvent SENTINEL_AMBIENT = reg("entity.crowned_sentinel.ambient");
    public static final SoundEvent SENTINEL_HURT = reg("entity.crowned_sentinel.hurt");
    public static final SoundEvent SENTINEL_DEATH = reg("entity.crowned_sentinel.death");
    public static final SoundEvent SENTINEL_STEP = reg("entity.crowned_sentinel.step");
    public static final SoundEvent SENTINEL_SWING = reg("entity.crowned_sentinel.swing");

    public static final SoundEvent SHARDLING_AMBIENT = reg("entity.shardling.ambient");
    public static final SoundEvent SHARDLING_HURT = reg("entity.shardling.hurt");
    public static final SoundEvent SHARDLING_DEATH = reg("entity.shardling.death");

    public static final SoundEvent WISP_AMBIENT = reg("entity.crystal_wisp.ambient");
    public static final SoundEvent WISP_HURT = reg("entity.crystal_wisp.hurt");
    public static final SoundEvent WISP_DEATH = reg("entity.crystal_wisp.death");
    public static final SoundEvent WISP_SHOOT = reg("entity.crystal_wisp.shoot");

    public static final SoundEvent HAZARD_WARN = reg("hazard.warn");
    public static final SoundEvent HAZARD_STORM = reg("hazard.storm_strike");
    public static final SoundEvent HAZARD_ERUPTION = reg("hazard.eruption");
    public static final SoundEvent SHARD_IMPACT = reg("entity.crystal_shard.impact");
    public static final SoundEvent GALE_IMPACT = reg("entity.gale_orb.impact");

    public static final SoundEvent HAMMER_SLAM = reg("item.crownbreaker.slam");
    public static final SoundEvent RELIC_EQUIP = reg("item.relic.equip");
    public static final SoundEvent SIGIL_USE = reg("item.stormseeker_sigil.use");
    public static final SoundEvent BOSS_INTRO = reg("boss.intro");
    public static final SoundEvent BOSS_PHASE = reg("boss.phase");
    public static final SoundEvent BOSS_VICTORY = reg("boss.victory");
    public static final SoundEvent SUMMON = reg("block.summon");

    private static SoundEvent reg(String name) {
        ResourceLocation id = Crownfall.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void init() {}
}
