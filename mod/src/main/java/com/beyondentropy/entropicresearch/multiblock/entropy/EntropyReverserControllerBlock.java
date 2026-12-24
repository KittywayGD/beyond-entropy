package com.beyondentropy.entropicresearch.multiblock.entropy;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class EntropyReverserControllerBlock extends AbstractMultiblockControllerBlock<EntropyReverserBlockEntity> {
    public static final MapCodec<EntropyReverserControllerBlock> CODEC = simpleCodec(EntropyReverserControllerBlock::new);

    public EntropyReverserControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<EntropyReverserBlockEntity> getBlockEntityType() {
        return ERBlockEntities.ENTROPY_REVERSER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EntropyReverserBlockEntity(pos, state);
    }
}
