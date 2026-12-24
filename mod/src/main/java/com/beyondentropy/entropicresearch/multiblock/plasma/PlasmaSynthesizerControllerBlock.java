package com.beyondentropy.entropicresearch.multiblock.plasma;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class PlasmaSynthesizerControllerBlock extends AbstractMultiblockControllerBlock<PlasmaSynthesizerBlockEntity> {
    public static final MapCodec<PlasmaSynthesizerControllerBlock> CODEC = simpleCodec(PlasmaSynthesizerControllerBlock::new);

    public PlasmaSynthesizerControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<PlasmaSynthesizerBlockEntity> getBlockEntityType() {
        return ERBlockEntities.PLASMA_SYNTHESIZER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlasmaSynthesizerBlockEntity(pos, state);
    }
}
