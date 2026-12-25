package com.beyondentropy.entropicresearch.multiblock.convergence;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.recipe.ConvergenceRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Contrôleur de la Chambre de convergence arcanique multiblock 5x5x5 T5 (ARCANA).
 * Compatible Ports universels ET Pattern Provider AE2 collé directement sur le Contrôleur.
 */
public final class ConvergenceChamberBlockEntity extends AbstractMultiblockProcessingBlockEntity<ConvergenceRecipe> {
    public static final String MULTIBLOCK_ID = "convergence_chamber";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int INPUT_SLOT_2 = 2;
    public static final int OUTPUT_SLOT_0 = 3;
    public static final int OUTPUT_SLOT_1 = 4;
    public static final int SLOT_COUNT = 5;
    public static final int FLUID_CAPACITY = 16_000;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "AAAAA",
                    "AAAAA",
                    "AAAAA",
                    "AAAAA",
                    "AAAAA"
            )
            .layer(
                    "AACAA",
                    "G   G",
                    "G   G",
                    "G   G",
                    "AAAAA"
            )
            .layer(
                    "AGGGA",
                    "G   G",
                    "G K G",
                    "G   G",
                    "AGGGA"
            )
            .layer(
                    "AGGGA",
                    "G   G",
                    "G   G",
                    "G   G",
                    "AGGGA"
            )
            .layer(
                    "AAAAA",
                    "AGGGA",
                    "AGGGA",
                    "AGGGA",
                    "AAAAA"
            )
            .whereTiered('A', ConvergenceChamberBlockEntity::isValidSolidWall, "Arcane Casing / Port")
            .where('G', ConvergenceChamberBlockEntity::isValidWindowOrWall, "Arcane Glass / Casing / Port")
            .where('K', state -> state.is(ERBlocks.ARCANE_FOCUS_CORE.get()), "Arcane Focus Core")
            .where(' ', BlockState::isAir, "Air (Convergence Cavity)")
            .build();

    public ConvergenceChamberBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.CONVERGENCE_CHAMBER.get(), pos, state, 3, 2, false, 1, 0, FLUID_CAPACITY, 2_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.ARCANE_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.ARCANE_GLASS.get()) || isValidSolidWall(state);
    }

    @Override
    public String getMultiblockId() {
        return MULTIBLOCK_ID;
    }

    @Override
    public MultiblockPattern getPattern() {
        return PATTERN;
    }

    @Override
    protected RecipeType<ConvergenceRecipe> getRecipeType() {
        return ERRecipes.CONVERGENCE_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.convergence_chamber_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ConvergenceChamberMenu(containerId, playerInventory, this, containerData);
    }
}
