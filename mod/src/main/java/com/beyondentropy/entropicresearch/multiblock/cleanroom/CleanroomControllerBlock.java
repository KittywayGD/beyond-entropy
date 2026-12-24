package com.beyondentropy.entropicresearch.multiblock.cleanroom;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class CleanroomControllerBlock extends AbstractMultiblockControllerBlock<CleanroomBlockEntity> {
    public static final MapCodec<CleanroomControllerBlock> CODEC = simpleCodec(CleanroomControllerBlock::new);

    public CleanroomControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<CleanroomBlockEntity> getBlockEntityType() {
        return ERBlockEntities.CLEANROOM.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CleanroomBlockEntity(pos, state);
    }
}
