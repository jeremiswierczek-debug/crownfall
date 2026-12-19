package com.crownfall.block;

import com.crownfall.entity.boss.CrownfallBoss;
import com.crownfall.entity.boss.GalebornWyvern;
import com.crownfall.entity.boss.HollowQueen;
import com.crownfall.registry.ModEntities;
import com.crownfall.registry.ModItems;
import com.crownfall.registry.ModParticles;
import com.crownfall.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Wyvern Roost and the Hollow Altar: offer the right item to summon a boss. */
public class SummoningBlock extends Block {
    public enum Kind { WYVERN, QUEEN }

    private static final VoxelShape ROOST_SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 4, 16),
            Block.box(2, 4, 2, 14, 9, 14));
    private static final VoxelShape ALTAR_SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 3, 16),
            Block.box(3, 3, 3, 13, 12, 13),
            Block.box(1, 12, 1, 15, 15, 15));

    private final Kind kind;

    public SummoningBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    private Item offering() {
        return kind == Kind.WYVERN ? ModItems.SKYCRYSTAL : ModItems.GALE_HEART;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return kind == Kind.WYVERN ? ROOST_SHAPE : ALTAR_SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(offering())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        ServerLevel serverLevel = (ServerLevel) level;
        AABB area = new AABB(pos).inflate(96);
        if (!serverLevel.getEntitiesOfClass(CrownfallBoss.class, area, Entity::isAlive).isEmpty()) {
            player.displayClientMessage(Component.translatable("message.crownfall.boss_already_awake").withStyle(ChatFormatting.RED), true);
            return ItemInteractionResult.CONSUME;
        }
        stack.consume(1, player);
        summon(serverLevel, pos);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            String key = kind == Kind.WYVERN ? "message.crownfall.roost_hint" : "message.crownfall.altar_hint";
            player.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void summon(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, ModSounds.SUMMON, SoundSource.HOSTILE, 3.0f, kind == Kind.WYVERN ? 0.9f : 0.7f);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(kind == Kind.WYVERN ? ModParticles.GALE : ModParticles.CRYSTAL_SPARK,
                pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 80, 1.5, 1.5, 1.5, 0.15);
        if (kind == Kind.WYVERN) {
            GalebornWyvern wyvern = ModEntities.GALEBORN_WYVERN.create(level);
            if (wyvern != null) {
                wyvern.moveTo(pos.getX() + 0.5, pos.getY() + 6, pos.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
                wyvern.setHome(pos);
                wyvern.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
                level.addFreshEntity(wyvern);
            }
        } else {
            HollowQueen queen = ModEntities.HOLLOW_QUEEN.create(level);
            if (queen != null) {
                queen.moveTo(pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
                queen.setHome(pos);
                queen.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
                level.addFreshEntity(queen);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5, cz = pos.getZ() + 0.5;
        if (kind == Kind.WYVERN) {
            if (random.nextInt(3) == 0) {
                double a = random.nextDouble() * Math.PI * 2;
                level.addParticle(ModParticles.GALE, cx + Math.cos(a) * 0.7, pos.getY() + 0.7, cz + Math.sin(a) * 0.7,
                        -Math.sin(a) * 0.04, 0.03, Math.cos(a) * 0.04);
            }
        } else {
            if (random.nextInt(2) == 0) {
                level.addParticle(ModParticles.CRYSTAL_SPARK, cx + (random.nextDouble() - 0.5) * 0.8, pos.getY() + 1.0,
                        cz + (random.nextDouble() - 0.5) * 0.8, 0, 0.04 + random.nextDouble() * 0.03, 0);
            }
            if (random.nextInt(8) == 0) {
                level.addParticle(ParticleTypes.REVERSE_PORTAL, cx, pos.getY() + 1.1, cz, 0, 0.05, 0);
            }
        }
    }
}
