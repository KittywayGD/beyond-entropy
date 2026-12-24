package com.beyondentropy.entropicresearch.multiblock.blastfurnace;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class BlastFurnaceControllerBlock extends AbstractMultiblockControllerBlock<BlastFurnaceControllerBlockEntity> {
    public static final MapCodec<BlastFurnaceControllerBlock> CODEC = simpleCodec(BlastFurnaceControllerBlock::new);

    public BlastFurnaceControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<BlastFurnaceControllerBlockEntity> getBlockEntityType() {
        return ERBlockEntities.BLAST_FURNACE_CONTROLLER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlastFurnaceControllerBlockEntity(pos, state);
    }
}
