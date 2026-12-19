package com.crownfall.menu;

import com.crownfall.registry.ModAttachments;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A one-slot container that reads and writes the player's Relic slot directly. */
public class RelicContainer implements Container {
    private final Player player;

    public RelicContainer(Player player) {
        this.player = player;
    }

    @Override public int getContainerSize() { return 1; }
    @Override public boolean isEmpty() { return getItem(0).isEmpty(); }
    @Override public ItemStack getItem(int slot) { return ModAttachments.getRelic(player); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack current = getItem(0);
        if (current.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        ItemStack taken = current.split(amount);
        ModAttachments.setRelic(player, current);
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack current = getItem(0);
        ModAttachments.setRelic(player, ItemStack.EMPTY);
        return current;
    }

    @Override public void setItem(int slot, ItemStack stack) { ModAttachments.setRelic(player, stack); }
    @Override public void setChanged() { ModAttachments.setRelic(player, getItem(0)); }
    @Override public boolean stillValid(Player player) { return player == this.player && player.isAlive(); }
    @Override public void clearContent() { ModAttachments.setRelic(player, ItemStack.EMPTY); }
}
