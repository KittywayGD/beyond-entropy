package com.beyondentropy.entropicresearch.multiblock.port;

import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

public final class MultiblockPortBlock extends BaseEntityBlock {
    public static final MapCodec<MultiblockPortBlock> CODEC = simpleCodec(
            props -> new MultiblockPortBlock(props, MultiblockPortBlockEntity.PortMode.ITEM_INPUT)
    );

    private final MultiblockPortBlockEntity.PortMode mode;

    public MultiblockPortBlock(Properties properties, MultiblockPortBlockEntity.PortMode mode) {
        super(properties);
        this.mode = mode;
    }

    public MultiblockPortBlockEntity.PortMode getMode() {
        return mode;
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
        return new MultiblockPortBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide || mode != MultiblockPortBlockEntity.PortMode.ITEM_OUTPUT) {
            return null;
        }
        return createTickerHelper(
                type,
                ERBlockEntities.MULTIBLOCK_PORT.get(),
                (lvl, pos, blockState, be) -> be.serverTick(lvl, pos)
        );
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (mode == MultiblockPortBlockEntity.PortMode.ITEM_INPUT && !stack.isEmpty()) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof MultiblockPortBlockEntity port) {
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(port.getInternalInventory(), stack.copy(), false);
                player.setItemInHand(hand, remainder);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MultiblockPortBlockEntity port) {
            if (mode == MultiblockPortBlockEntity.PortMode.ITEM_OUTPUT) {
                boolean extractedAny = false;
                for (int slot = 0; slot < port.getInternalInventory().getSlots(); slot++) {
                    ItemStack extracted = port.getInternalInventory().extractItem(slot, 64, false);
                    if (!extracted.isEmpty()) {
                        ItemHandlerHelper.giveItemToPlayer(player, extracted);
                        extractedAny = true;
                        break;
                    }
                }
                if (!extractedAny) {
                    player.displayClientMessage(Component.translatable("message.entropic_research.port_empty"), true);
                }
            } else {
                int total = 0;
                for (int slot = 0; slot < port.getInternalInventory().getSlots(); slot++) {
                    total += port.getInternalInventory().getStackInSlot(slot).getCount();
                }
                player.displayClientMessage(Component.translatable("message.entropic_research.port_items", total), true);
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
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MultiblockPortBlockEntity port) {
            port.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
