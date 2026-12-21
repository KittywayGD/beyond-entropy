package com.beyondentropy.entropicresearch.machine.pump;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

/**
 * Pompe à eau autonome T1 (CHEM-02 / EARLY-06) :
 * Posée au-dessus d'une source 2x2 ou entre 2 sources d'eau, elle alimente en continu
 * tuyaux Pipez, Chaudières, Laveurs, Réacteurs et Thermo Generators sans consommer de FE.
 */
public final class WaterPumpBlock extends AbstractMachineBlock {
    public static final MapCodec<WaterPumpBlock> CODEC = simpleCodec(WaterPumpBlock::new);

    public WaterPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterPumpBlockEntity(pos, state);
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
                ERBlockEntities.WATER_PUMP.get(),
                (lvl, pos, blockState, be) -> be.serverTick(lvl, pos, blockState)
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
        if (level.getBlockEntity(pos) instanceof WaterPumpBlockEntity pump
                && FluidUtil.interactWithFluidHandler(player, hand, pump.getFluidHandler(hitResult.getDirection()))) {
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
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof WaterPumpBlockEntity pump) {
            if (pump.isActive()) {
                player.displayClientMessage(
                        Component.translatable(
                                "message.entropic_research.water_pump.active",
                                pump.getWaterAmount(),
                                WaterPumpBlockEntity.WATER_CAPACITY
                        ).withStyle(ChatFormatting.AQUA),
                        true
                );
            } else {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.water_pump.no_source")
                                .withStyle(ChatFormatting.GOLD),
                        true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
