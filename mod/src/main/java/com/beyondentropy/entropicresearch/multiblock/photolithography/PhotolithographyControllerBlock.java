package com.beyondentropy.entropicresearch.multiblock.photolithography;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class PhotolithographyControllerBlock
        extends AbstractMultiblockControllerBlock<PhotolithographyUnitBlockEntity> {
    public static final MapCodec<PhotolithographyControllerBlock> CODEC =
            simpleCodec(PhotolithographyControllerBlock::new);

    public PhotolithographyControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected BlockEntityType<PhotolithographyUnitBlockEntity> getBlockEntityType() {
        return ERBlockEntities.PHOTOLITHOGRAPHY_UNIT.get();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PhotolithographyUnitBlockEntity(pos, state);
    }
}
