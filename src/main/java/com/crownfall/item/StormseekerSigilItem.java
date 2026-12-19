package com.crownfall.item;

import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import com.crownfall.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/** Crumbles into a compass that points at the nearest Storm Spire. */
public class StormseekerSigilItem extends Item {
    public StormseekerSigilItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }
        if (level.dimension() != Level.OVERWORLD) {
            player.displayClientMessage(Component.translatable("message.crownfall.sigil_wrong_dimension").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        BlockPos found = serverLevel.findNearestMapStructure(ModTags.STORM_SPIRES, player.blockPosition(), 100, false);
        if (found == null) {
            player.displayClientMessage(Component.translatable("message.crownfall.sigil_nothing").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        ItemStack compass = new ItemStack(Items.COMPASS);
        compass.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), found)), false));
        compass.set(DataComponents.CUSTOM_NAME, Component.translatable("item.crownfall.stormseeker_compass")
                .withStyle(s -> s.withItalic(false).withColor(ChatFormatting.AQUA)));
        int distance = (int) Math.sqrt(player.blockPosition().distSqr(new BlockPos(found.getX(), player.getBlockY(), found.getZ())));
        player.displayClientMessage(Component.translatable("message.crownfall.sigil_found", distance).withStyle(ChatFormatting.AQUA), false);
        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SIGIL_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
        serverLevel.sendParticles(ModParticles.GALE, player.getX(), player.getY() + 1.0, player.getZ(), 25, 0.5, 0.6, 0.5, 0.05);
        return InteractionResultHolder.success(ItemUtils.createFilledResult(stack, player, compass));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.crownfall.stormseeker_sigil.lore1").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("item.crownfall.stormseeker_sigil.use").withStyle(ChatFormatting.AQUA));
    }
}
