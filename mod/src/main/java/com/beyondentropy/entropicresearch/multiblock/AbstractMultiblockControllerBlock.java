package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.advancement.ERTriggers;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Classe mère des blocs contrôleurs de multiblocks (Phase A.5).
 * Centralise le clic droit (validation + particules + ouverture GUI + Advancement), le ticker serveur et la perte d'inventaire.
 */
public abstract class AbstractMultiblockControllerBlock<T extends BlockEntity & IMultiblockController>
        extends AbstractMachineBlock {

    protected AbstractMultiblockControllerBlock(Properties properties) {
        super(properties);
    }

    protected abstract BlockEntityType<T> getBlockEntityType();

    @Nullable
    @Override
    public <E extends BlockEntity> BlockEntityTicker<E> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<E> type
    ) {
        if (level.isClientSide) {
            return createTickerHelper(
                    type,
                    getBlockEntityType(),
                    (lvl, pos, blockState, be) -> be.clientTick(lvl, pos, blockState)
            );
        }
        return createTickerHelper(
                type,
                getBlockEntityType(),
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
            if (level.getBlockEntity(pos) instanceof IMultiblockController controller) {
                MultiblockPattern.ValidationResult result = controller.validateStructure(level, state);
                if (result.valid()) {
                    ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, controller.getMultiblockId());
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
                && level.getBlockEntity(pos) instanceof IMultiblockController controller) {
            controller.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
