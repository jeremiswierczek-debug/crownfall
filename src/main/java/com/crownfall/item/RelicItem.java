package com.crownfall.item;

import com.crownfall.menu.RelicMenu;
import com.crownfall.registry.ModAttachments;
import com.crownfall.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A relic only works while it sits in your Relic slot. Right-click to equip it (or open the slot if it is full). */
public class RelicItem extends Item {
    public RelicItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            if (ModAttachments.getRelic(serverPlayer).isEmpty()) {
                ModAttachments.setRelic(serverPlayer, stack.copyWithCount(1));
                stack.shrink(1);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.RELIC_EQUIP, SoundSource.PLAYERS, 1.0f, 1.0f);
                player.displayClientMessage(Component.translatable("message.crownfall.relic_equipped").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            } else {
                RelicMenu.open(serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".lore1").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.crownfall.relic").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable(getDescriptionId() + ".effect").withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.translatable("tooltip.crownfall.relic.how").withStyle(ChatFormatting.DARK_GRAY));
    }
}
