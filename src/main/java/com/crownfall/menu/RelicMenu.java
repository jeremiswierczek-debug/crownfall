package com.crownfall.menu;

import com.crownfall.registry.ModMenus;
import com.crownfall.registry.ModTags;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class RelicMenu extends AbstractContainerMenu {
    public static final int RELIC_X = 80;
    public static final int RELIC_Y = 33;
    private final Container relics;

    public RelicMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(1));
    }

    public RelicMenu(int id, Inventory inventory, Container relics) {
        super(ModMenus.RELIC, id);
        checkContainerSize(relics, 1);
        this.relics = relics;
        relics.startOpen(inventory.player);

        addSlot(new Slot(relics, 0, RELIC_X, RELIC_Y) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(ModTags.RELICS); }
            @Override public int getMaxStackSize() { return 1; }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    public static void open(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new RelicMenu(id, inv, new RelicContainer(p)),
                Component.translatable("container.crownfall.relics")));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(stack, 1, 37, true)) return ItemStack.EMPTY;
            } else if (stack.is(ModTags.RELICS) && !this.slots.get(0).hasItem()) {
                if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else if (index < 28) {
                if (!this.moveItemStackTo(stack, 28, 37, false)) return ItemStack.EMPTY;
            } else if (!this.moveItemStackTo(stack, 1, 28, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return relics.stillValid(player) || relics instanceof SimpleContainer;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        relics.stopOpen(player);
    }
}
