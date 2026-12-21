package com.beyondentropy.entropicresearch.multiblock.entropy;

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

public final class EntropyReverserControllerBlock extends AbstractMachineBlock {
    public static final MapCodec<EntropyReverserControllerBlock> CODEC =
            simpleCodec(EntropyReverserControllerBlock::new);

    public EntropyReverserControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EntropyReverserBlockEntity(pos, state);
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
                ERBlockEntities.ENTROPY_REVERSER.get(),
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
            if (level.getBlockEntity(pos) instanceof EntropyReverserBlockEntity controller) {
                MultiblockPattern.ValidationResult result = controller.validateStructure(level, state);
                if (result.valid()) {
                    ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, EntropyReverserBlockEntity.MULTIBLOCK_ID);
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
                && level.getBlockEntity(pos) instanceof EntropyReverserBlockEntity controller) {
            controller.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
