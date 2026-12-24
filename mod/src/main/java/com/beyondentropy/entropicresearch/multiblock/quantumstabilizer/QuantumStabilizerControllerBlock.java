package com.beyondentropy.entropicresearch.multiblock.quantumstabilizer;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class QuantumStabilizerControllerBlock
        extends AbstractMultiblockControllerBlock<QuantumStabilizerBlockEntity> {
    public static final MapCodec<QuantumStabilizerControllerBlock> CODEC =
            simpleCodec(QuantumStabilizerControllerBlock::new);

    public QuantumStabilizerControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<QuantumStabilizerBlockEntity> getBlockEntityType() {
        return ERBlockEntities.QUANTUM_STABILIZER.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new QuantumStabilizerBlockEntity(pos, state);
    }
}
