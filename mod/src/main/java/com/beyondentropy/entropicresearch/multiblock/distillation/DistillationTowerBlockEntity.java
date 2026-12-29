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
import net.minecraft.world.level.block.Blocks;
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

    /** Ancien pattern 3x5x3 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("SSS", "SSS", "SSS")
            .layer("SCS", "S S", "SSS")
            .layer("SSS", "S S", "SSS")
            .layer("SSS", "S S", "SSS")
            .layer("SSS", "SSS", "SSS")
            .whereTiered('S', DistillationTowerBlockEntity::isValidWallBlock, "Industrial Steel Casing / Port")
            .where(' ', BlockState::isAir, "Air")
            .build();

    /**
     * Colonne de distillation fractionnée 5x9x5 (Overhaul P2) :
     * - Socle mécanique cruciforme (y=0..1) avec contrôleur frontal (2, 1, 0) et ports d'entrée/énergie
     * - Colonne centrale 3x3 étagée (y=2..7) avec 3 zones de fractionnement vitrées et bagues en cuivre
     * - Conduites latérales externes en cuivre (x=0 & x=4) + condenseur sommital (y=8)
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // Socle mécanique compact en croix chanfreinée (y=0..1)
        b.octagonFillXZ(2, 0, 2, 2, 1, 'S');
        b.fill(1, 1, 1, 3, 1, 3, 'S');
        b.set(2, 1, 0, 'S'); b.set(1, 1, 0, 'S'); b.set(3, 1, 0, 'S');
        b.controller(2, 1, 0);
        b.set(2, 1, 2, ' ');

        // Colonne centrale 3x3 (y=2..7) avec 3 plateaux de fractionnement (y=2, 4, 6) et fenêtres d'inspection
        for (int y = 2; y <= 7; y++) {
            boolean tray = (y % 2 == 0);
            for (int x = 1; x <= 3; x++) {
                for (int z = 1; z <= 3; z++) {
                    if (x == 2 && z == 2) {
                        b.set(x, y, z, ' ');
                    } else if (x == 2 || z == 2) {
                        b.set(x, y, z, tray ? 'S' : 'G');
                    } else {
                        b.set(x, y, z, tray ? 'P' : 'S');
                    }
                }
            }
        }

        // Conduites latérales de reflux en cuivre (x=0 et x=4, z=2, y=1..7) reliées au sommet
        b.pillar(0, 1, 7, 2, 'P');
        b.pillar(4, 1, 7, 2, 'P');
        b.set(1, 7, 2, 'P');
        b.set(3, 7, 2, 'P');
        // Tuyau arrière de vapeur haute (x=2, z=4, y=2..6)
        b.pillar(2, 2, 6, 4, 'P');
        b.set(2, 6, 3, 'P');
        b.set(2, 2, 4, 'S');

        // Sommet condenseur (y=8)
        b.fill(1, 8, 1, 3, 8, 3, 'S');
        b.set(2, 8, 2, 'P');
        b.anchor("center", 2.0, 4.5, 2.0);
        b.anchor("pipe", 0.0, 4.5, 2.0);
        b.anchor("pipe", 4.0, 4.5, 2.0);

        return b
                .whereTiered('S', DistillationTowerBlockEntity::isValidWallBlock, "Industrial Steel Casing / Port")
                .where('G', DistillationTowerBlockEntity::isValidWindowOrWall, "Cleanroom Glass / Industrial Steel Casing")
                .where('P', DistillationTowerBlockEntity::isValidCopperPipe, "Copper Block / Industrial Steel Casing")
                .where(' ', BlockState::isAir, "Air (Fractionation Column)")
                .build();
    }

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

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.CLEANROOM_GLASS.get()) || isValidWallBlock(state);
    }

    public static boolean isValidCopperPipe(BlockState state) {
        return state.is(Blocks.COPPER_BLOCK)
                || state.is(Blocks.CUT_COPPER)
                || isValidWallBlock(state);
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
    protected MultiblockPattern getLegacyPattern() {
        return LEGACY_PATTERN;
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
