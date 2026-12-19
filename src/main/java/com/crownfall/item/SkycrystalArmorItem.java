package com.crownfall.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class SkycrystalArmorItem extends ArmorItem {
    public SkycrystalArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.crownfall.set_bonus").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.crownfall.set_bonus.hearts").withStyle(ChatFormatting.GRAY));
    }
}
