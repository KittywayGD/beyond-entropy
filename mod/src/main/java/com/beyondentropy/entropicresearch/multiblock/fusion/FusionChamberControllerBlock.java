package com.beyondentropy.entropicresearch.multiblock.fusion;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class FusionChamberControllerBlock extends AbstractMultiblockControllerBlock<FusionChamberBlockEntity> {
    public static final MapCodec<FusionChamberControllerBlock> CODEC = simpleCodec(FusionChamberControllerBlock::new);

    public FusionChamberControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<FusionChamberBlockEntity> getBlockEntityType() {
        return ERBlockEntities.FUSION_CHAMBER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FusionChamberBlockEntity(pos, state);
    }
}
