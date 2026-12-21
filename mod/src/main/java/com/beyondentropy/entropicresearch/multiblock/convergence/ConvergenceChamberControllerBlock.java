package com.beyondentropy.entropicresearch.multiblock.convergence;

import com.beyondentropy.entropicresearch.advancement.ERTriggers;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public final class ConvergenceChamberControllerBlock extends AbstractMachineBlock {
    public static final MapCodec<ConvergenceChamberControllerBlock> CODEC =
            simpleCodec(ConvergenceChamberControllerBlock::new);

    public ConvergenceChamberControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConvergenceChamberBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(
                type,
                ERBlockEntities.CONVERGENCE_CHAMBER.get(),
                (lvl, pos, blockState, be) -> be.serverTick(lvl, pos, blockState)
        );
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (level.getBlockEntity(pos) instanceof ConvergenceChamberBlockEntity controller) {
                MultiblockPattern.ValidationResult result = controller.validateStructure(level, state);
                if (result.valid()) {
                    ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, ConvergenceChamberBlockEntity.MULTIBLOCK_ID);
                    serverPlayer.openMenu(controller, pos);
                } else {
                    if (level instanceof ServerLevel serverLevel) {
                        MultiblockPattern.spawnGuideParticles(serverLevel, result.mismatches());
                    }
                    MultiblockPattern.Mismatch first = result.mismatches().getFirst();
                    serverPlayer.displayClientMessage(
                            Component.translatable(
                                    "message.entropic_research.multiblock_incomplete",
                                    result.mismatches().size(),
                                    first.expectedLabel(),
                                    first.worldPos().getX(),
                                    first.worldPos().getY(),
                                    first.worldPos().getZ()
                            ),
                            false
                    );
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean movedByPiston
    ) {
        if (!state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof ConvergenceChamberBlockEntity controller) {
            controller.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
