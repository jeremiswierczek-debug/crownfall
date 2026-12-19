package com.crownfall.registry;

import com.crownfall.Crownfall;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Stores the item sitting in each player's Relic slot. Saved with the player and kept on death. */
public final class ModAttachments {
    public static final AttachmentType<ItemStack> RELIC = AttachmentRegistry.<ItemStack>builder()
            .persistent(ItemStack.OPTIONAL_CODEC)
            .copyOnDeath()
            .initializer(() -> ItemStack.EMPTY)
            .buildAndRegister(Crownfall.id("relic"));

    public static ItemStack getRelic(Player player) {
        ItemStack stack = player.getAttached(RELIC);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public static void setRelic(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            player.removeAttached(RELIC);
        } else {
            player.setAttached(RELIC, stack);
        }
    }

    public static void init() {}
}
