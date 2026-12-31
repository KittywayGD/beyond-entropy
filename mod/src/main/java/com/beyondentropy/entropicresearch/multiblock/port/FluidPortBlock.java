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
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

public final class FluidPortBlock extends BaseEntityBlock {
    public static final MapCodec<FluidPortBlock> CODEC = simpleCodec(
            props -> new FluidPortBlock(props, FluidPortBlockEntity.FluidPortMode.FLUID_INPUT)
    );

    private final FluidPortBlockEntity.FluidPortMode mode;

    public FluidPortBlock(Properties properties, FluidPortBlockEntity.FluidPortMode mode) {
        super(properties);
        this.mode = mode;
    }

    public FluidPortBlockEntity.FluidPortMode getMode() {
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
        return new FluidPortBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        if (level.isClientSide || mode != FluidPortBlockEntity.FluidPortMode.FLUID_OUTPUT) {
            return null;
        }
        return createTickerHelper(
                type,
                ERBlockEntities.FLUID_PORT.get(),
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
        if (level.getBlockEntity(pos) instanceof FluidPortBlockEntity port
                && FluidUtil.interactWithFluidHandler(player, hand, port.getBucketInteractionHandler())) {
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
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FluidPortBlockEntity port) {
            var nonEmpty = port.getInternalTanks().stream()
                    .map(net.neoforged.neoforge.fluids.capability.templates.FluidTank::getFluid)
                    .filter(f -> !f.isEmpty())
                    .toList();
            if (nonEmpty.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.entropic_research.fluid_port_empty"), true);
            } else if (nonEmpty.size() == 1) {
                var f = nonEmpty.getFirst();
                player.displayClientMessage(
                        Component.translatable(
                                "message.entropic_research.fluid_port_status",
                                f.getHoverName(),
                                f.getAmount(),
                                FluidPortBlockEntity.CAPACITY
                        ),
                        true
                );
            } else {
                var msg = Component.empty();
                for (int i = 0; i < nonEmpty.size(); i++) {
                    if (i > 0) {
                        msg.append(Component.literal(" | "));
                    }
                    var f = nonEmpty.get(i);
                    msg.append(Component.translatable(
                            "message.entropic_research.fluid_port_status",
                            f.getHoverName(),
                            f.getAmount(),
                            FluidPortBlockEntity.CAPACITY
                    ));
                }
                player.displayClientMessage(msg, true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
