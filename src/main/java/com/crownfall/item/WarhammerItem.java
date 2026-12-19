package com.crownfall.item;

import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Crownbreaker: a heavy warhammer. Right-click to slam the ground and send out a shockwave. */
public class WarhammerItem extends SwordItem {
    public static final double SLAM_RADIUS = 5.0;
    public static final int COOLDOWN_TICKS = 70;

    public WarhammerItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        player.swing(hand);
        if (level instanceof ServerLevel serverLevel) {
            slam(serverLevel, player);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static void slam(ServerLevel level, Player player) {
        Vec3 c = player.position();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(SLAM_RADIUS, 2.0, SLAM_RADIUS),
                e -> e != player && e.isAlive() && !(e instanceof ArmorStand) && !e.isAlliedTo(player)
                        && !(e instanceof TamableAnimal pet && pet.isOwnedBy(player))
                        && e.distanceToSqr(player) <= SLAM_RADIUS * SLAM_RADIUS);
        for (LivingEntity e : targets) {
            double dist = e.distanceTo(player);
            float damage = (float) (9.0 * (1.0 - 0.5 * dist / SLAM_RADIUS));
            e.hurt(level.damageSources().playerAttack(player), damage);
            Vec3 away = new Vec3(e.getX() - c.x, 0, e.getZ() - c.z);
            if (away.lengthSqr() < 1.0E-4) away = new Vec3(1, 0, 0);
            away = away.normalize();
            e.push(away.x * 1.2, 0.5, away.z * 1.2);
            e.hurtMarked = true;
        }

        level.playSound(null, c.x, c.y, c.z, ModSounds.HAMMER_SLAM, SoundSource.PLAYERS, 1.6f, 0.9f + level.random.nextFloat() * 0.15f);
        level.sendParticles(ModParticles.SHOCKWAVE, c.x, c.y + 0.05, c.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.3, c.z, 1, 0, 0, 0, 0);
        level.sendParticles(ModParticles.CRYSTAL_SPARK, c.x, c.y + 0.5, c.z, 30, 1.5, 0.3, 1.5, 0.2);
        BlockPos below = player.blockPosition().below();
        BlockState ground = level.getBlockState(below);
        if (!ground.isAir()) {
            BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
            for (int ring = 1; ring <= 4; ring++) {
                double r = ring * 1.2;
                int points = ring * 10;
                for (int i = 0; i < points; i++) {
                    double a = Math.PI * 2 * i / points;
                    level.sendParticles(dust, c.x + Math.cos(a) * r, c.y + 0.1, c.z + Math.sin(a) * r, 2, 0.1, 0.05, 0.1, 0.15);
                }
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.crownfall.crownbreaker.lore1").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.crownfall.ability").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.crownfall.crownbreaker.ability").withStyle(ChatFormatting.YELLOW));
    }
}
