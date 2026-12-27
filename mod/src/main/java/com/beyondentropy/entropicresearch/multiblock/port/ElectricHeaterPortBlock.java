package com.beyondentropy.entropicresearch.multiblock.port;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Port de chauffage électrique universel : remplace n'importe quel revêtement de mur d'un multibloc thermique
 * (ex. Haut-Fourneau) sans abaisser son grade structurel.
 * - Chauffe électriquement à la demande jusqu'à la température exacte de la recette active.
 * - Ne consomme aucun FE et ne chauffe pas lorsqu'aucune recette n'est en cours.
 */
public final class ElectricHeaterPortBlock extends BaseEntityBlock {
    public static final MapCodec<ElectricHeaterPortBlock> CODEC = simpleCodec(ElectricHeaterPortBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public ElectricHeaterPortBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElectricHeaterPortBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ElectricHeaterPortBlockEntity port) {
            if (port.isHeatingActive()) {
                player.displayClientMessage(
                        Component.translatable(
                                "message.entropic_research.electric_heater_port.active",
                                port.getTargetTemperature(),
                                port.getLastFePerTick(),
                                port.getEnergyStored(),
                                ElectricHeaterPortBlockEntity.CAPACITY
                        ).withStyle(ChatFormatting.GOLD),
                        true
                );
            } else {
                player.displayClientMessage(
                        Component.translatable(
                                "message.entropic_research.electric_heater_port.idle",
                                port.getEnergyStored(),
                                ElectricHeaterPortBlockEntity.CAPACITY
                        ).withStyle(ChatFormatting.GRAY),
                        true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
