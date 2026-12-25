package com.beyondentropy.entropicresearch.multiblock.distillation;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.recipe.DistillationRecipe;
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
 * Contrôleur de la Tour de distillation multiblock 3x5x3 (CHEM-03).
 * Fractionne un fluide d'entrée en 2 fluides de sortie distincts + résidu solide optionnel.
 */
public final class DistillationTowerBlockEntity extends AbstractMultiblockProcessingBlockEntity<DistillationRecipe> {
    public static final String MULTIBLOCK_ID = "distillation_tower";

    public static final int OUTPUT_SLOT = 0;
    public static final int FLUID_CAPACITY = 16_000;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_IN_FLUID = 2;
    public static final int DATA_OUT0_FLUID = 3;
    public static final int DATA_OUT1_FLUID = 4;
    public static final int DATA_FORMED = 5;
    public static final int DATA_STATE = 6;
    public static final int DATA_ENERGY_PCT = 7;
    public static final int DATA_COUNT = 8;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "SSS",
                    "SSS",
                    "SSS"
            )
            .layer(
                    "SCS",
                    "S S",
                    "SSS"
            )
            .layer(
                    "SSS",
                    "S S",
                    "SSS"
            )
            .layer(
                    "SSS",
                    "S S",
                    "SSS"
            )
            .layer(
                    "SSS",
                    "SSS",
                    "SSS"
            )
            .whereTiered('S', DistillationTowerBlockEntity::isValidWallBlock, "Industrial Steel Casing / Port")
            .where(' ', BlockState::isAir, "Air")
            .build();

    private final ContainerData distillationData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_IN_FLUID -> inputTanks.get(0).getFluidAmount();
                case DATA_OUT0_FLUID -> outputTanks.get(0).getFluidAmount();
                case DATA_OUT1_FLUID -> outputTanks.get(1).getFluidAmount();
                case DATA_FORMED -> formed ? 1 : 0;
                case DATA_STATE -> machineState.ordinal();
                case DATA_ENERGY_PCT -> cachedEnergyPct;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_FORMED -> formed = value != 0;
                case DATA_STATE -> machineState = MachineState.byOrdinal(value);
                case DATA_ENERGY_PCT -> cachedEnergyPct = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public DistillationTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.DISTILLATION_TOWER.get(), pos, state, 0, 1, false, 1, 2, FLUID_CAPACITY, 2_000);
    }

    public static boolean isValidWallBlock(BlockState state) {
        return state.is(ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.FLUID_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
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
    protected RecipeType<DistillationRecipe> getRecipeType() {
        return ERRecipes.DISTILLATION_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.distillation_tower_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DistillationTowerMenu(containerId, playerInventory, this, distillationData);
    }
}
