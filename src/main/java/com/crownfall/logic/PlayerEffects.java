package com.crownfall.logic;

import com.crownfall.Crownfall;
import com.crownfall.item.SkycrystalArmorItem;
import com.crownfall.registry.ModAttachments;
import com.crownfall.registry.ModItems;
import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Applies the Skycrystal full-set bonus and the effects of equipped relics. */
public final class PlayerEffects {
    public static final ResourceLocation SET_BONUS = Crownfall.id("skycrystal_set_bonus");
    public static final ResourceLocation CROWN_SHARD = Crownfall.id("crown_shard_relic");
    public static final double SET_BONUS_HEALTH = 8.0;
    public static final double CROWN_SHARD_DAMAGE = 2.0;

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(PlayerEffects::tick);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 10 != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            apply(player);
        }
    }

    private static boolean wearsFullSet(ServerPlayer player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(player.getItemBySlot(slot).getItem() instanceof SkycrystalArmorItem)) return false;
        }
        return true;
    }

    private static void apply(ServerPlayer player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            boolean full = wearsFullSet(player);
            boolean has = health.hasModifier(SET_BONUS);
            if (full && !has) {
                health.addTransientModifier(new AttributeModifier(SET_BONUS, SET_BONUS_HEALTH, AttributeModifier.Operation.ADD_VALUE));
                player.serverLevel().sendParticles(ModParticles.CRYSTAL_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.4, 0.6, 0.4, 0.05);
                player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.RELIC_EQUIP, SoundSource.PLAYERS, 0.6f, 1.4f);
            } else if (!full && has) {
                health.removeModifier(SET_BONUS);
                if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
            }
        }

        AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            boolean crown = ModAttachments.getRelic(player).is(ModItems.CROWN_SHARD);
            boolean has = attack.hasModifier(CROWN_SHARD);
            if (crown && !has) {
                attack.addTransientModifier(new AttributeModifier(CROWN_SHARD, CROWN_SHARD_DAMAGE, AttributeModifier.Operation.ADD_VALUE));
            } else if (!crown && has) {
                attack.removeModifier(CROWN_SHARD);
            }
        }
    }
}
