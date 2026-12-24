package com.beyondentropy.entropicresearch.multiblock.petrochemical;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class PetrochemicalControllerBlock
        extends AbstractMultiblockControllerBlock<PetrochemicalComplexBlockEntity> {
    public static final MapCodec<PetrochemicalControllerBlock> CODEC =
            simpleCodec(PetrochemicalControllerBlock::new);

    public PetrochemicalControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<PetrochemicalComplexBlockEntity> getBlockEntityType() {
        return ERBlockEntities.PETROCHEMICAL_COMPLEX.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PetrochemicalComplexBlockEntity(pos, state);
    }
}
