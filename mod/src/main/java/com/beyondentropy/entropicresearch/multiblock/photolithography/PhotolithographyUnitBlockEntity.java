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
import net.minecraft.world.level.block.Blocks;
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
    public static final int MASK_SLOT_COUNT = DEFAULT_CATALYST_SLOTS;
    public static final int SLOT_COUNT = 4 + MASK_SLOT_COUNT;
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

    /** Ancien pattern 5x4x5 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "WWWWW", "WWWWW", "WWWWW", "WWWWW")
            .layer("WWCWW", "G   G", "G   G", "G   G", "WWWWW")
            .layer("WGGGW", "G   G", "G L G", "G   G", "WGGGW")
            .layer("WWWWW", "WGGGW", "WGGGW", "WGGGW", "WWWWW")
            .whereTiered('W', PhotolithographyUnitBlockEntity::isValidSolidWall, "Cleanroom / Ceramic / Superconducting / Shielded / Draconic / Entropic Casing or Port")
            .where('G', PhotolithographyUnitBlockEntity::isValidWindowOrWall, "Cleanroom/Shielded/Entropic Glass or Casing / Port")
            .where('L', state -> state.is(ERBlocks.PHOTOLITHOGRAPHY_CORE.get()), "Laser Lithography Optics")
            .where(' ', BlockState::isAir, "Air (Optical Chamber)")
            .build();

    /**
     * Chaîne optique de photolithographie EUV allongée 7x7x11 (T4-T10 — Overhaul P2) :
     * - Zone basse avant (z=0..6, y=0..3) : chambre d'exposition à plateau wafer mobile & baies vitrées, contrôleur en (3, 1, 0)
     * - Colonne de lentilles & chambre de photomasque (z=2..6, y=4..6) portant le Photolithography Core (L) en (3, 4, 4)
     * - Bloc source optique EUV arrière (z=7..10, y=0..6) relié au canon optique supérieur par un pont laser vitré
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Châssis de précision continu (y=0, x=0..6, z=0..10)
        b.fill(0, 0, 0, 6, 0, 10, 'D');
        b.fill(1, 0, 0, 5, 0, 6, 'W');

        // 2. Chambre basse d'exposition Wafer (x=1..5, z=0..6, y=1..3)
        b.fill(1, 1, 0, 5, 1, 0, 'W');
        b.controller(3, 1, 0);
        // Contreforts latéraux de ports (x=0 pour fluides, x=6 pour wafers)
        b.fill(0, 1, 2, 0, 2, 4, 'W');
        b.fill(6, 1, 2, 6, 2, 4, 'W');
        // Enceinte vitrée de la chambre d'exposition
        b.fill(1, 2, 0, 5, 2, 0, 'G');
        b.set(1, 2, 0, 'W'); b.set(5, 2, 0, 'W');
        b.fill(1, 1, 1, 1, 2, 6, 'G');
        b.fill(5, 1, 1, 5, 2, 6, 'G');
        b.set(1, 1, 6, 'W'); b.set(5, 1, 6, 'W');
        // Plateau wafer central (y=1, z=3..4)
        b.fill(2, 1, 3, 4, 1, 4, 'D');
        b.fill(1, 3, 0, 5, 3, 6, 'W');
        b.fill(2, 3, 2, 4, 3, 5, 'G');

        // 3. Tour source optique EUV arrière (x=1..5, z=7..10, y=1..6)
        b.hollowBox(1, 1, 7, 5, 6, 10, 'W', '?');
        b.fill(2, 2, 10, 4, 5, 10, 'D');
        b.fill(1, 3, 8, 1, 5, 9, 'G');
        b.fill(5, 3, 8, 5, 5, 9, 'G');
        b.set(3, 5, 7, 'G'); // Fenêtre de sortie du faisceau laser vers le pont optique
        b.anchor("source", 3.0, 5.5, 8.5);

        // 4. Pont optique & colonne de lentilles supérieure (x=2..4, z=3..7, y=4..6)
        b.fill(2, 4, 3, 4, 6, 5, 'G');
        b.pillar(2, 4, 6, 3, 'D'); b.pillar(4, 4, 6, 3, 'D');
        b.pillar(2, 4, 6, 5, 'D'); b.pillar(4, 4, 6, 5, 'D');
        b.fill(2, 6, 3, 4, 6, 7, 'W');
        b.set(3, 5, 6, 'G');
        b.set(3, 4, 4, 'L'); // Optique Laser Lithography Core alignée au-dessus du wafer !
        b.anchor("lens", 3.0, 4.5, 4.0);
        b.anchor("center", 3.0, 2.2, 3.5);

        return b
                .whereTiered('W', PhotolithographyUnitBlockEntity::isValidSolidWall, "Cleanroom / Ceramic / Superconducting / Shielded / Draconic / Entropic Casing or Port")
                .where('G', PhotolithographyUnitBlockEntity::isValidWindowOrWall, "Cleanroom/Shielded/Entropic Glass or Casing / Port")
                .where('D', PhotolithographyUnitBlockEntity::isValidChassisBlock, "Polished Deepslate / Iron Block / Cleanroom Casing")
                .where('L', state -> state.is(ERBlocks.PHOTOLITHOGRAPHY_CORE.get()), "Laser Lithography Optics")
                .build();
    }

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

    public static boolean isValidChassisBlock(BlockState state) {
        return state.is(Blocks.POLISHED_DEEPSLATE)
                || state.is(Blocks.IRON_BLOCK)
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
    protected MultiblockPattern getLegacyPattern() {
        return LEGACY_PATTERN;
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
