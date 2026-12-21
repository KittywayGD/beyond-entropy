package com.beyondentropy.entropicresearch.multiblock.port;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public final class EnergyPortBlock extends BaseEntityBlock {
    public static final MapCodec<EnergyPortBlock> CODEC = simpleCodec(EnergyPortBlock::new);

    public EnergyPortBlock(Properties properties) {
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
        return new EnergyPortBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof EnergyPortBlockEntity port) {
            player.displayClientMessage(
                    Component.translatable(
                            "message.entropic_research.energy_port_status",
                            port.getEnergyStored(),
                            EnergyPortBlockEntity.CAPACITY
                    ),
                    true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
