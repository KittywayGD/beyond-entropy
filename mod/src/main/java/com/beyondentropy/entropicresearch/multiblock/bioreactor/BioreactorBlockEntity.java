package com.beyondentropy.entropicresearch.multiblock.bioreactor;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.BioreactorRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Contrôleur du Bioréacteur technomagique multiblock 5x5x5 (Phase C, T6–T7).
 * - Cuve biologique stérile à colonne de culture centrale (3x Bioreactor Core).
 * - Coque évolutive T5 (Arcane / Céramique) → T7 (Supraconducteur / Blindé).
 * - 2 entrées items, 1 slot matrice génétique / catalyseur, 2 fluides entrée, 2 fluides sortie, 2 sorties items.
 */
public final class BioreactorBlockEntity extends AbstractMultiblockProcessingBlockEntity<BioreactorRecipe> {
    public static final String MULTIBLOCK_ID = "technomagic_bioreactor";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT_0 = 2;
    public static final int OUTPUT_SLOT_1 = 3;
    public static final int CATALYST_SLOT = 4;
    public static final int SLOT_COUNT = 5;
    public static final int FLUID_CAPACITY = 32_000;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_IN_FLUID_0 = 2;
    public static final int DATA_IN_FLUID_1 = 3;
    public static final int DATA_OUT_FLUID_0 = 4;
    public static final int DATA_OUT_FLUID_1 = 5;
    public static final int DATA_ENERGY_PCT = 6;
    public static final int DATA_FORMED = 7;
    public static final int DATA_STATE = 8;
    public static final int DATA_TIER = 9;
    public static final int DATA_COUNT = 10;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "WWWWW",
                    "WWWWW",
                    "WWWWW",
                    "WWWWW",
                    "WWWWW"
            )
            .layer(
                    "WWCWW",
                    "W   W",
                    "W B W",
                    "W   W",
                    "WWWWW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G B G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G B G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WWWWW",
                    "WGGGW",
                    "WGGGW",
                    "WGGGW",
                    "WWWWW"
            )
            .whereTiered('W', BioreactorBlockEntity::isValidSolidWall, "Arcane / Ceramic / Superconducting / Shielded Casing or Port")
            .where('G', BioreactorBlockEntity::isValidWindowOrWall, "Arcane / Cleanroom / Shielded Glass or Casing / Port")
            .where('B', state -> state.is(ERBlocks.BIOREACTOR_CORE.get()), "Technomagic Culture Column Core")
            .where(' ', BlockState::isAir, "Air (Culture Vat)")
            .build();

    private final ContainerData bioData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_IN_FLUID_0 -> inputTanks.get(0).getFluidAmount();
                case DATA_IN_FLUID_1 -> inputTanks.get(1).getFluidAmount();
                case DATA_OUT_FLUID_0 -> outputTanks.get(0).getFluidAmount();
                case DATA_OUT_FLUID_1 -> outputTanks.get(1).getFluidAmount();
                case DATA_ENERGY_PCT -> cachedEnergyPct;
                case DATA_FORMED -> formed ? 1 : 0;
                case DATA_STATE -> machineState.ordinal();
                case DATA_TIER -> structuralTier.level();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_ENERGY_PCT -> cachedEnergyPct = value;
                case DATA_FORMED -> formed = value != 0;
                case DATA_STATE -> machineState = MachineState.byOrdinal(value);
                case DATA_TIER -> structuralTier = StructuralTier.byLevel(value);
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public BioreactorBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.TECHNOMAGIC_BIOREACTOR.get(), pos, state, 2, 2, true, 2, 2, FLUID_CAPACITY, 4_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.ARCANE_CASING.get())
                || state.is(ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                || state.is(ERBlocks.SUPERCONDUCTING_CASING.get())
                || state.is(ERBlocks.SHIELDED_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.FLUID_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.ARCANE_GLASS.get())
                || state.is(ERBlocks.CLEANROOM_GLASS.get())
                || state.is(ERBlocks.SHIELDED_GLASS.get())
                || isValidSolidWall(state);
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
    protected RecipeType<BioreactorRecipe> getRecipeType() {
        return ERRecipes.BIOREACTOR_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.bioreactor_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BioreactorMenu(containerId, playerInventory, this, bioData);
    }
}
