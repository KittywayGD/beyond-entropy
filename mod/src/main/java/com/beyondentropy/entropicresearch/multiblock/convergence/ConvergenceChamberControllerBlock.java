package com.beyondentropy.entropicresearch.multiblock.convergence;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class ConvergenceChamberControllerBlock extends AbstractMultiblockControllerBlock<ConvergenceChamberBlockEntity> {
    public static final MapCodec<ConvergenceChamberControllerBlock> CODEC = simpleCodec(ConvergenceChamberControllerBlock::new);

    public ConvergenceChamberControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<ConvergenceChamberBlockEntity> getBlockEntityType() {
        return ERBlockEntities.CONVERGENCE_CHAMBER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConvergenceChamberBlockEntity(pos, state);
    }
}
