package com.beyondentropy.entropicresearch.multiblock.plasma;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.recipe.PlasmaSynthesisRecipe;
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
 * Contrôleur du Synthétiseur à plasma haute énergie multiblock 5x5x5 T6 (Criticality — NUC-06 / NUC-07).
 * Compatible Ports universels ET Pattern Provider AE2 collé directement sur le Contrôleur.
 */
public final class PlasmaSynthesizerBlockEntity extends AbstractMultiblockProcessingBlockEntity<PlasmaSynthesisRecipe> {
    public static final String MULTIBLOCK_ID = "plasma_synthesizer";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int INPUT_SLOT_2 = 2;
    public static final int OUTPUT_SLOT_0 = 3;
    public static final int OUTPUT_SLOT_1 = 4;
    public static final int SLOT_COUNT = 5;
    public static final int FLUID_CAPACITY = 16_000;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "SSSSS",
                    "SSSSS",
                    "SSSSS",
                    "SSSSS",
                    "SSSSS"
            )
            .layer(
                    "SSCSS",
                    "G   G",
                    "G   G",
                    "G   G",
                    "SSSSS"
            )
            .layer(
                    "SGGGS",
                    "G   G",
                    "G P G",
                    "G   G",
                    "SGGGS"
            )
            .layer(
                    "SGGGS",
                    "G   G",
                    "G   G",
                    "G   G",
                    "SGGGS"
            )
            .layer(
                    "SSSSS",
                    "SGGGS",
                    "SGGGS",
                    "SGGGS",
                    "SSSSS"
            )
            .whereTiered('S', PlasmaSynthesizerBlockEntity::isValidSolidWall, "Radiation-Shielded Casing / Port")
            .where('G', PlasmaSynthesizerBlockEntity::isValidWindowOrWall, "Shielded Borosilicate Glass / Casing / Port")
            .where('P', state -> state.is(ERBlocks.PLASMA_CONTAINMENT_CORE.get()), "Plasma Containment Core")
            .where(' ', BlockState::isAir, "Air (Containment Chamber)")
            .build();

    public PlasmaSynthesizerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.PLASMA_SYNTHESIZER.get(), pos, state, 3, 2, false, 1, 0, FLUID_CAPACITY, 2_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.SHIELDED_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.SHIELDED_GLASS.get()) || isValidSolidWall(state);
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
    protected RecipeType<PlasmaSynthesisRecipe> getRecipeType() {
        return ERRecipes.PLASMA_SYNTHESIS_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.plasma_synthesizer_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PlasmaSynthesizerMenu(containerId, playerInventory, this, containerData);
    }
}
