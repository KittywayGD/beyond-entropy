package com.beyondentropy.entropicresearch.multiblock.distillation;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class DistillationTowerControllerBlock extends AbstractMultiblockControllerBlock<DistillationTowerBlockEntity> {
    public static final MapCodec<DistillationTowerControllerBlock> CODEC = simpleCodec(DistillationTowerControllerBlock::new);

    public DistillationTowerControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<DistillationTowerBlockEntity> getBlockEntityType() {
        return ERBlockEntities.DISTILLATION_TOWER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DistillationTowerBlockEntity(pos, state);
    }
}
