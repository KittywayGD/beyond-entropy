package com.beyondentropy.entropicresearch.multiblock.bioreactor;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class BioreactorControllerBlock extends AbstractMultiblockControllerBlock<BioreactorBlockEntity> {
    public static final MapCodec<BioreactorControllerBlock> CODEC = simpleCodec(BioreactorControllerBlock::new);

    public BioreactorControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<BioreactorBlockEntity> getBlockEntityType() {
        return ERBlockEntities.TECHNOMAGIC_BIOREACTOR.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BioreactorBlockEntity(pos, state);
    }
}
