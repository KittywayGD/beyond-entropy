package com.beyondentropy.entropicresearch.multiblock.accelerator;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class ParticleAcceleratorControllerBlock
        extends AbstractMultiblockControllerBlock<ParticleAcceleratorBlockEntity> {
    public static final MapCodec<ParticleAcceleratorControllerBlock> CODEC =
            simpleCodec(ParticleAcceleratorControllerBlock::new);

    public ParticleAcceleratorControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<ParticleAcceleratorBlockEntity> getBlockEntityType() {
        return ERBlockEntities.PARTICLE_ACCELERATOR.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ParticleAcceleratorBlockEntity(pos, state);
    }
}
