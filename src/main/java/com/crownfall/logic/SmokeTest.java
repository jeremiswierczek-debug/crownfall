package com.crownfall.logic;

import com.crownfall.Crownfall;
import com.crownfall.entity.TelegraphHazard;
import com.crownfall.menu.RelicMenu;
import com.crownfall.registry.ModAttachments;
import com.crownfall.registry.ModEntities;
import com.crownfall.registry.ModItems;
import com.crownfall.registry.ModTags;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Automated test used only by the GitHub build (started with -Dcrownfall.smokeTest=true).
 * It does nothing during normal play.
 *
 * Dedicated server: places the structures, spawns every mob, checks data files, then shuts down.
 * Singleplayer (client test): stages a series of scenes that the client photographs.
 */
public final class SmokeTest {
    public static final boolean ENABLED = Boolean.getBoolean("crownfall.smokeTest");

    /** Where the showcase copy of the Storm Spire is placed. */
    public static final BlockPos SPIRE_ORIGIN = new BlockPos(0, 160, 48);
    /** Offset of the spire plaza centre (standing height) inside the template. */
    public static final BlockPos PLAZA = new BlockPos(20, 16, 20);
    /** Length of each photo scene in ticks; the client takes its picture at SHOT_AT ticks into it. */
    public static final int SCENE_TICKS = 140;
    public static final int SHOT_AT = 110;
    public static final int FIRST_SCENE = 400;
    public static final String[] SCENES = {
            "01_overview", "02_plaza", "03_sentinel", "04_shardling_wisp", "05_wyvern_intro", "06_wyvern",
            "07_queen", "08_hazards", "09_relic_menu", "10_hammer", "11_armor"
    };

    /** When (ticks into a scene) the client takes its picture. Intro scenes are shot early to catch the title card. */
    public static int shotTime(int scene) {
        return (scene == 4 || scene == 6) ? 55 : SHOT_AT;
    }

    private static int dedicatedTicks = -1;
    private static int sceneTicks = -1;
    private static final List<Entity> staged = new ArrayList<>();

    public static void init() {
        if (!ENABLED) return;
        Crownfall.LOGGER.info("[smoke] Crownfall smoke test is ENABLED");
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (server.isDedicatedServer()) dedicatedTicks = 0;
        });
        ServerTickEvents.END_SERVER_TICK.register(SmokeTest::tick);
    }

    private static void run(MinecraftServer server, String command) {
        Crownfall.LOGGER.info("[smoke] /{}", command);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static void tick(MinecraftServer server) {
        if (dedicatedTicks >= 0) {
            tickDedicated(server, dedicatedTicks++);
        } else if (!server.isDedicatedServer()) {
            List<ServerPlayer> players = server.getPlayerList().getPlayers();
            if (!players.isEmpty()) tickShowcase(server, players.get(0), ++sceneTicks);
        }
    }

    // ---- dedicated server checks -------------------------------------------------------------------------------
    private static void tickDedicated(MinecraftServer server, int t) {
        ServerLevel level = server.overworld();
        BlockPos o = SPIRE_ORIGIN;
        switch (t) {
            case 1 -> {
                run(server, "gamerule doMobSpawning false");
                run(server, "forceload add " + (o.getX() - 8) + " " + (o.getZ() - 8) + " " + (o.getX() + 48) + " " + (o.getZ() + 48));
                run(server, "forceload add 1980 1980 2060 2060");
                run(server, "forceload add -2060 1980 -1980 2060");
            }
            case 80 -> {
                run(server, "place template crownfall:storm_spire/main " + o.getX() + " " + o.getY() + " " + o.getZ());
                run(server, "place template crownfall:crystal_islet/main " + (o.getX() - 30) + " " + (o.getY() + 4) + " " + (o.getZ() + 4));
                run(server, "place structure crownfall:storm_spire 2000 0 2000");
                run(server, "place structure crownfall:crystal_islet -2000 0 2000");
            }
            case 100 -> {
                BlockPos found = level.findNearestMapStructure(ModTags.STORM_SPIRES, BlockPos.ZERO, 100, false);
                Crownfall.LOGGER.info("[smoke] nearest storm spire from 0,0: {}", found);
                long recipes = server.getRecipeManager().getRecipes().stream()
                        .filter(r -> r.id().getNamespace().equals(Crownfall.MOD_ID)).count();
                Crownfall.LOGGER.info("[smoke] crownfall recipes loaded: {}", recipes);
                Vec3 base = Vec3.atBottomCenterOf(o.offset(PLAZA));
                int i = 0;
                for (EntityType<?> type : new EntityType<?>[]{ModEntities.CROWNED_SENTINEL, ModEntities.SHARDLING, ModEntities.CRYSTAL_WISP,
                        ModEntities.GALEBORN_WYVERN, ModEntities.HOLLOW_QUEEN}) {
                    Entity e = type.create(level);
                    if (e == null) {
                        Crownfall.LOGGER.error("[smoke] FAILED to create {}", BuiltInRegistries.ENTITY_TYPE.getKey(type));
                        continue;
                    }
                    e.moveTo(base.x - 6 + i * 3, base.y + 1, base.z - 8, 0, 0);
                    if (e instanceof Mob mob) mob.finalizeSpawn(level, level.getCurrentDifficultyAt(e.blockPosition()), MobSpawnType.COMMAND, null);
                    level.addFreshEntity(e);
                    staged.add(e);
                    i++;
                }
                TelegraphHazard.spawn(level, null, base.add(0, 0, -12), TelegraphHazard.Kind.ERUPTION, 2f, 20, 1f);
                TelegraphHazard.spawn(level, null, base.add(4, 0, -12), TelegraphHazard.Kind.STORM, 2f, 25, 1f);
                TelegraphHazard.spawn(level, null, base.add(-4, 0, -12), TelegraphHazard.Kind.SHARD_RAIN, 2f, 30, 1f);
            }
            case 400 -> {
                for (Entity e : staged) {
                    Crownfall.LOGGER.info("[smoke] {} alive={} pos={}", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()), e.isAlive(), e.position());
                    e.discard();
                }
                staged.clear();
                run(server, "forceload remove all");
                Crownfall.LOGGER.info("[smoke] CROWNFALL_SMOKE_SERVER_DONE");
                server.halt(false);
            }
            default -> {
            }
        }
    }

    // ---- singleplayer showcase (photographed by the client test) -------------------------------------------------
    private static void clearStage() {
        for (Entity e : staged) e.discard();
        staged.clear();
    }

    private static <T extends Entity> T stage(ServerLevel level, EntityType<T> type, Vec3 pos, float yaw) {
        T e = type.create(level);
        if (e == null) return null;
        e.moveTo(pos.x, pos.y, pos.z, yaw, 0);
        e.setYHeadRot(yaw);
        if (e instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
            mob.yBodyRot = yaw;
        }
        level.addFreshEntity(e);
        staged.add(e);
        return e;
    }

    private static void camera(ServerPlayer p, Vec3 eye, Vec3 lookAt) {
        Vec3 d = lookAt.subtract(eye);
        float yaw = (float) (Math.atan2(d.z, d.x) * 180.0 / Math.PI) - 90f;
        float pitch = (float) (-Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)) * 180.0 / Math.PI);
        p.teleportTo(p.serverLevel(), eye.x, eye.y - p.getEyeHeight(), eye.z, yaw, pitch);
        p.setYHeadRot(yaw);
    }

    private static void tickShowcase(MinecraftServer server, ServerPlayer p, int t) {
        ServerLevel level = p.serverLevel();
        if (t == 1) {
            run(server, "gamerule doMobSpawning false");
            run(server, "gamerule doDaylightCycle false");
            run(server, "gamerule doWeatherCycle false");
            run(server, "time set 6000");
            run(server, "weather clear");
            p.setGameMode(GameType.CREATIVE);
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
        }
        if (t < FIRST_SCENE - 200) {
            Vec3 c = Vec3.atBottomCenterOf(SPIRE_ORIGIN.offset(PLAZA));
            if (t % 20 == 2) camera(p, c.add(0, 18, -46), c.add(0, -2, 0));
            return;
        }
        int rel = t - FIRST_SCENE;
        if (rel < 0 || rel % SCENE_TICKS != 0) return;
        int scene = rel / SCENE_TICKS;
        Vec3 c = Vec3.atBottomCenterOf(SPIRE_ORIGIN.offset(PLAZA));
        Vec3 stage = c.add(0, 0, 9);  // open south side of the plaza
        if (scene != 5) clearStage();
        p.closeContainer();
        p.getAbilities().flying = true;
        p.onUpdateAbilities();
        p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        switch (scene) {
            case 0 -> camera(p, c.add(-30, 22, -44), c.add(0, -2, 0));
            case 1 -> camera(p, c.add(10, 7, 16), c.add(-2, 3, -4));
            case 2 -> {
                stage(level, ModEntities.CROWNED_SENTINEL, stage, 180f);
                camera(p, stage.add(1.2, 1.9, -4.0), stage.add(0, 1.2, 0));
            }
            case 3 -> {
                stage(level, ModEntities.SHARDLING, stage.add(-1.2, 0, 0), 160f);
                stage(level, ModEntities.SHARDLING, stage.add(0.3, 0, 0.8), 200f);
                stage(level, ModEntities.CRYSTAL_WISP, stage.add(1.6, 1.4, 0.3), 180f);
                camera(p, stage.add(0, 1.4, -3.6), stage.add(0, 0.6, 0));
            }
            case 4 -> {
                stage(level, ModEntities.GALEBORN_WYVERN, stage.add(0, 4, 2), 180f);
                camera(p, stage.add(6, 5.5, -9), stage.add(0, 4.5, 2));
            }
            case 5 -> camera(p, stage.add(-8, 3.5, -6), stage.add(0, 4.5, 2));
            case 6 -> {
                stage(level, ModEntities.HOLLOW_QUEEN, stage.add(0, 1.3, 0), 180f);
                camera(p, stage.add(1.5, 2.6, -5.5), stage.add(0, 2.2, 0));
            }
            case 7 -> {
                staged.add(TelegraphHazard.spawn(level, null, stage.add(-3, 0, 0), TelegraphHazard.Kind.ERUPTION, 2.2f, 2000, 0f));
                staged.add(TelegraphHazard.spawn(level, null, stage.add(2, 0, 1), TelegraphHazard.Kind.STORM, 2.6f, 2000, 0f));
                staged.add(TelegraphHazard.spawn(level, null, stage.add(0, 0, 5), TelegraphHazard.Kind.DIVE_MARK, 3.5f, 2000, 0f));
                camera(p, stage.add(0, 6, -6), stage.add(0, 0, 1.5));
            }
            case 8 -> {
                ModAttachments.setRelic(p, new ItemStack(ModItems.CROWN_SHARD));
                p.getInventory().setItem(9, new ItemStack(ModItems.CROWNBREAKER));
                p.getInventory().setItem(10, new ItemStack(ModItems.SKYCRYSTAL, 12));
                p.getInventory().setItem(11, new ItemStack(ModItems.GALE_HEART));
                p.getInventory().setItem(12, new ItemStack(ModItems.STORMSEEKER_SIGIL));
                p.getInventory().setItem(13, new ItemStack(ModItems.SKYCRYSTAL_HELMET));
                p.getInventory().setItem(14, new ItemStack(ModItems.WYVERN_ROOST));
                p.getInventory().setItem(15, new ItemStack(ModItems.HOLLOW_ALTAR));
                p.getInventory().setItem(16, new ItemStack(ModItems.STORM_CRYSTAL));
                p.getInventory().setItem(17, new ItemStack(ModItems.SKYCRYSTAL_ORE));
                camera(p, c.add(0, 2, -6), c.add(0, 2, 0));
                RelicMenu.open(p);
            }
            case 9 -> {
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CROWNBREAKER));
                camera(p, c.add(5, 1.7, 8), c.add(5, 1.2, 14));
            }
            case 10 -> {
                p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.SKYCRYSTAL_HELMET));
                p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.SKYCRYSTAL_CHESTPLATE));
                p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.SKYCRYSTAL_LEGGINGS));
                p.setItemSlot(EquipmentSlot.FEET, new ItemStack(ModItems.SKYCRYSTAL_BOOTS));
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CROWNBREAKER));
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
                camera(p, stage.add(0, 1.62, 0), stage.add(0, 1.62, -5));
            }
            default -> {
            }
        }
    }
}
