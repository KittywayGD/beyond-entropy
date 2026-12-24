package com.beyondentropy.entropicresearch.multiblock.extreme;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class ExtremeAssemblerControllerBlock extends AbstractMultiblockControllerBlock<ExtremeAssemblerBlockEntity> {
    public static final MapCodec<ExtremeAssemblerControllerBlock> CODEC = simpleCodec(ExtremeAssemblerControllerBlock::new);

    public ExtremeAssemblerControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<ExtremeAssemblerBlockEntity> getBlockEntityType() {
        return ERBlockEntities.EXTREME_ASSEMBLER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExtremeAssemblerBlockEntity(pos, state);
    }
}
