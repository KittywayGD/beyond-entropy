package com.beyondentropy.entropicresearch.multiblock.port;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Port Redstone universel : posable à la place de n'importe quel revêtement de mur sur les 15 multiblocks.
 * - Clic droit (main vide) : bascule entre « Pause sur signal Haut » et « Actif sur signal Haut ».
 * - Sortie comparateur proportionnelle à la progression du multibloc (0..15).
 */
public final class RedstonePortBlock extends BaseEntityBlock {
    public static final MapCodec<RedstonePortBlock> CODEC = simpleCodec(RedstonePortBlock::new);

    public RedstonePortBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RedstonePortBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RedstonePortBlockEntity port) {
            RedstonePortBlockEntity.RedstoneMode next = port.cycleMode();
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F,
                    next == RedstonePortBlockEntity.RedstoneMode.ACTIVE_ON_HIGH ? 0.65F : 0.5F);
            player.displayClientMessage(
                    Component.translatable(next.messageKey()).withStyle(
                            next == RedstonePortBlockEntity.RedstoneMode.ACTIVE_ON_HIGH
                                    ? ChatFormatting.GREEN
                                    : ChatFormatting.RED),
                    true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof RedstonePortBlockEntity port) {
            return port.getComparatorSignal();
        }
        return 0;
    }
}
