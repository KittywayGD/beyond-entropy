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
import net.minecraft.world.level.block.Blocks;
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

    /** Ancien pattern 5x5x5 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("SSSSS", "SSSSS", "SSSSS", "SSSSS", "SSSSS")
            .layer("SSCSS", "G   G", "G   G", "G   G", "SSSSS")
            .layer("SGGGS", "G   G", "G P G", "G   G", "SGGGS")
            .layer("SGGGS", "G   G", "G   G", "G   G", "SGGGS")
            .layer("SSSSS", "SGGGS", "SGGGS", "SGGGS", "SSSSS")
            .whereTiered('S', PlasmaSynthesizerBlockEntity::isValidSolidWall, "Radiation-Shielded Casing / Port")
            .where('G', PlasmaSynthesizerBlockEntity::isValidWindowOrWall, "Shielded Borosilicate Glass / Casing / Port")
            .where('P', state -> state.is(ERBlocks.PLASMA_CONTAINMENT_CORE.get()), "Plasma Containment Core")
            .where(' ', BlockState::isAir, "Air (Containment Chamber)")
            .build();

    /**
     * Confinement électromagnétique vertical 11x13x11 (T6 — Overhaul P2) :
     * - Base blindée octogonale (y=0..1) avec contrôleur frontal (5, 1, 0) et accès énergie/fluides au socle
     * - Deux grandes bobines solénoïdes opposées en cuivre (inférieure y=2..3, supérieure y=9..10) + dôme blindé (y=11..12)
     * - Cage de confinement partiellement ouverte (y=4..8) : 4 conduites énergétiques cardinales + fenêtres blindées
     * - Plasma Containment Core (P) tendu sur l'axe vertical en (5, 6, 5)
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Base blindée octogonale (r=5, y=0..1) + fronton de commande (z=0)
        b.octagonFillXZ(5, 0, 5, 5, 2, 'S');
        b.octagonOutline6XZ(5, 1, 5, 5, 2, 'S');
        b.fill(3, 1, 0, 7, 1, 0, 'S');

        // 2. Bobine électromagnétique inférieure (y=2..3) ancrée au socle (y=1)
        b.octagonOutline6XZ(5, 2, 5, 4, 2, 'B');
        b.octagonOutline6XZ(5, 3, 5, 3, 1, 'B');
        // Liaisons radiales y=1..3 entre le socle, la bobine inférieure et la colonne axiale
        b.fill(1, 2, 5, 9, 2, 5, 'B');
        b.fill(5, 2, 1, 5, 2, 9, 'B');
        b.set(5, 1, 5, 'S');
        b.anchor("coil_bottom", 5.0, 3.0, 5.0);

        // 3. Cage de confinement (y=1..11) : 4 colonnes cardinales + 4 piliers vitrés diagonaux ancrés sol->couronne
        int[][] cardinals = {{5, 1}, {5, 9}, {1, 5}, {9, 5}};
        for (int[] c : cardinals) {
            b.pillar(c[0], 1, 11, c[1], 'S');
            b.set(c[0], 5, c[1], 'B');
            b.set(c[0], 7, c[1], 'B');
        }
        int[][] diagGlass = {{2, 2}, {8, 2}, {2, 8}, {8, 8}};
        for (int[] d : diagGlass) {
            b.set(d[0], 1, d[1], 'S');
            b.set(d[0], 2, d[1], 'B');
            b.pillar(d[0], 3, 9, d[1], 'G');
            b.set(d[0], 10, d[1], 'B');
            b.set(d[0], 11, d[1], 'S');
        }

        // 4. Bobine électromagnétique supérieure (y=9..10) + couronne blindée sommitale (y=11..12)
        b.octagonOutline6XZ(5, 9, 5, 3, 1, 'B');
        b.octagonOutline6XZ(5, 10, 5, 4, 2, 'B');
        b.fill(1, 10, 5, 9, 10, 5, 'B');
        b.fill(5, 10, 1, 5, 10, 9, 'B');
        b.octagonOutline6XZ(5, 11, 5, 4, 2, 'S');
        b.octagonOutline6XZ(5, 11, 5, 3, 1, 'S');
        b.octagonFillXZ(5, 12, 5, 2, 1, 'S');
        b.set(5, 12, 5, 'B');
        b.anchor("coil_top", 5.0, 10.0, 5.0);

        // 5. Colonne axiale vitrée continue (y=1..12) enchâssant le Plasma Containment Core (5, 6, 5)
        b.set(5, 1, 5, 'S');
        b.set(5, 2, 5, 'B');
        b.pillar(5, 3, 11, 5, 'G');
        b.set(5, 6, 5, 'P');
        b.set(5, 12, 5, 'B');
        b.anchor("center", 5.0, 6.5, 5.0);

        // Réaffirme le contrôleur frontal (5, 1, 0)
        b.controller(5, 1, 0);

        return b
                .whereTiered('S', PlasmaSynthesizerBlockEntity::isValidSolidWall, "Radiation-Shielded Casing / Port")
                .where('G', PlasmaSynthesizerBlockEntity::isValidWindowOrWall, "Shielded Borosilicate Glass / Casing / Port")
                .where('B', PlasmaSynthesizerBlockEntity::isValidCoilBlock, "Copper Block / Cut Copper / Shielded Casing")
                .where('P', state -> state.is(ERBlocks.PLASMA_CONTAINMENT_CORE.get()), "Plasma Containment Core")
                .build();
    }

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

    public static boolean isValidCoilBlock(BlockState state) {
        return state.is(Blocks.COPPER_BLOCK)
                || state.is(Blocks.CUT_COPPER)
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
