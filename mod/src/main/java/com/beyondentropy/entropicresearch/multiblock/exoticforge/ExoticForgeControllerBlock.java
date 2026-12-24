package com.beyondentropy.entropicresearch.multiblock.exoticforge;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class ExoticForgeControllerBlock extends AbstractMultiblockControllerBlock<ExoticForgeBlockEntity> {
    public static final MapCodec<ExoticForgeControllerBlock> CODEC = simpleCodec(ExoticForgeControllerBlock::new);

    public ExoticForgeControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<ExoticForgeBlockEntity> getBlockEntityType() {
        return ERBlockEntities.EXOTIC_MATTER_FORGE.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExoticForgeBlockEntity(pos, state);
    }
}
