package com.beyondentropy.entropicresearch.multiblock.cryogenic;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class CryogenicControllerBlock extends AbstractMultiblockControllerBlock<CryogenicPlantBlockEntity> {
    public static final MapCodec<CryogenicControllerBlock> CODEC = simpleCodec(CryogenicControllerBlock::new);

    public CryogenicControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<CryogenicPlantBlockEntity> getBlockEntityType() {
        return ERBlockEntities.CRYOGENIC_PLANT.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CryogenicPlantBlockEntity(pos, state);
    }
}
