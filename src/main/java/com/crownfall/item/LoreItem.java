package com.crownfall.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** An item with a few lines of flavour text, read from the language file. */
public class LoreItem extends Item {
    private final int loreLines;

    public LoreItem(Properties properties, int loreLines) {
        super(properties);
        this.loreLines = loreLines;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= loreLines; i++) {
            tooltip.add(Component.translatable(getDescriptionId() + ".lore" + i).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }
}
