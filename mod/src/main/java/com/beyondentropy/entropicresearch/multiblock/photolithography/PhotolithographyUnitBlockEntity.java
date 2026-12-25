package com.beyondentropy.entropicresearch.multiblock.photolithography;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.PhotolithographyRecipe;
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
 * Contrôleur de l'Unité de photolithographie multiblock 5x4x5 (Phase B, T4 → T10).
 * - Optique laser suspendue au centre (2, 2, 2) dans une enceinte stérile évolutive :
 *   T5 (Salle blanche / Céramique) → T7 (Blindé supraconducteur pour Photonique) → T11 (Entropique pour Neutronium).
 * - Vrai slot Photomasque non consommé (zéro pollution AE2/parallèle), 2 fluides entrée, 1 fluide recyclé en sortie.
 */
public final class PhotolithographyUnitBlockEntity
        extends AbstractMultiblockProcessingBlockEntity<PhotolithographyRecipe> {
    public static final String MULTIBLOCK_ID = "photolithography_unit";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT_0 = 2;
    public static final int OUTPUT_SLOT_1 = 3;
    public static final int MASK_SLOT = 4;
    public static final int SLOT_COUNT = 5;
    public static final int FLUID_CAPACITY = 16_000;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_IN_FLUID_0 = 2;
    public static final int DATA_IN_FLUID_1 = 3;
    public static final int DATA_OUT_FLUID_0 = 4;
    public static final int DATA_ENERGY_PCT = 5;
    public static final int DATA_FORMED = 6;
    public static final int DATA_STATE = 7;
    public static final int DATA_TIER = 8;
    public static final int DATA_COUNT = 9;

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
                    "G   G",
                    "G   G",
                    "G   G",
                    "WWWWW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G L G",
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
            .whereTiered('W', PhotolithographyUnitBlockEntity::isValidSolidWall, "Cleanroom / Ceramic / Superconducting / Shielded / Draconic / Entropic Casing or Port")
            .where('G', PhotolithographyUnitBlockEntity::isValidWindowOrWall, "Cleanroom/Shielded/Entropic Glass or Casing / Port")
            .where('L', state -> state.is(ERBlocks.PHOTOLITHOGRAPHY_CORE.get()), "Laser Lithography Optics")
            .where(' ', BlockState::isAir, "Air (Optical Chamber)")
            .build();

    private final ContainerData lithoData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_IN_FLUID_0 -> inputTanks.get(0).getFluidAmount();
                case DATA_IN_FLUID_1 -> inputTanks.get(1).getFluidAmount();
                case DATA_OUT_FLUID_0 -> outputTanks.get(0).getFluidAmount();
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

    public PhotolithographyUnitBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.PHOTOLITHOGRAPHY_UNIT.get(), pos, state, 2, 2, true, 2, 1, FLUID_CAPACITY, 2_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.CLEANROOM_CASING.get())
                || state.is(ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                || state.is(ERBlocks.SUPERCONDUCTING_CASING.get())
                || state.is(ERBlocks.SHIELDED_CASING.get())
                || state.is(ERBlocks.DRACONIC_CASING.get())
                || state.is(ERBlocks.ENTROPIC_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.FLUID_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.CLEANROOM_GLASS.get())
                || state.is(ERBlocks.ARCANE_GLASS.get())
                || state.is(ERBlocks.SHIELDED_GLASS.get())
                || state.is(ERBlocks.ENTROPIC_GLASS.get())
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
    protected RecipeType<PhotolithographyRecipe> getRecipeType() {
        return ERRecipes.PHOTOLITHOGRAPHY_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.photolithography_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PhotolithographyMenu(containerId, playerInventory, this, lithoData);
    }
}
