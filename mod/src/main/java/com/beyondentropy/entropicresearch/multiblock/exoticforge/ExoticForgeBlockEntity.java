package com.beyondentropy.entropicresearch.multiblock.exoticforge;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.ExoticForgeRecipe;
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
 * Contrôleur de la Forge de matière exotique multiblock 5x5x5 (Phase D, T8–T9).
 * - Creuset à plasma de quarks central (3x Exotic Forge Core) dans une enceinte évolutive
 *   T7 (Supraconducteur / Blindé) → T9 (Matière draconique) → T11 (Entropique).
 * - 2 entrées items, 1 slot Creuset à gravitons réutilisable, 2 fluides entrée, 2 fluides sortie, 2 sorties items.
 */
public final class ExoticForgeBlockEntity extends AbstractMultiblockProcessingBlockEntity<ExoticForgeRecipe> {
    public static final String MULTIBLOCK_ID = "exotic_matter_forge";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT_0 = 2;
    public static final int OUTPUT_SLOT_1 = 3;
    public static final int CATALYST_SLOT = 4;
    public static final int SLOT_COUNT = 5;
    public static final int FLUID_CAPACITY = 64_000;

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
                    "W X W",
                    "W   W",
                    "WWWWW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G X G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G X G",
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
            .whereTiered('W', ExoticForgeBlockEntity::isValidSolidWall, "Superconducting / Draconic / Entropic Casing or Port")
            .where('G', ExoticForgeBlockEntity::isValidWindowOrWall, "Shielded / Entropic Glass or Casing / Port")
            .where('X', state -> state.is(ERBlocks.EXOTIC_FORGE_CORE.get()), "Exotic Matter Forge Core")
            .where(' ', BlockState::isAir, "Air (Forge Chamber)")
            .build();

    private final ContainerData forgeData = new ContainerData() {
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

    public ExoticForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.EXOTIC_MATTER_FORGE.get(), pos, state, 2, 2, true, 2, 2, FLUID_CAPACITY, 8_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.SUPERCONDUCTING_CASING.get())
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
        return state.is(ERBlocks.SHIELDED_GLASS.get())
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
    protected RecipeType<ExoticForgeRecipe> getRecipeType() {
        return ERRecipes.EXOTIC_FORGE_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.exotic_forge_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ExoticForgeMenu(containerId, playerInventory, this, forgeData);
    }
}
