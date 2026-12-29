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
import net.minecraft.world.level.block.Blocks;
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

    /** Ancien pattern 5x5x5 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("AAAAA", "AAAAA", "AAAAA", "AAAAA", "AAAAA")
            .layer("AACAA", "G   G", "G   G", "G   G", "AAAAA")
            .layer("AGGGA", "G   G", "G K G", "G   G", "AGGGA")
            .layer("AGGGA", "G   G", "G   G", "G   G", "AGGGA")
            .layer("AAAAA", "AGGGA", "AGGGA", "AGGGA", "AAAAA")
            .whereTiered('A', ConvergenceChamberBlockEntity::isValidSolidWall, "Arcane Casing / Port")
            .where('G', ConvergenceChamberBlockEntity::isValidWindowOrWall, "Arcane Glass / Casing / Port")
            .where('K', state -> state.is(ERBlocks.ARCANE_FOCUS_CORE.get()), "Arcane Focus Core")
            .where(' ', BlockState::isAir, "Air (Convergence Cavity)")
            .build();

    /**
     * Sanctuaire arcanique ouvert à quatre obélisques 11x9x11 (T5 — Overhaul P2) :
     * - Socle cruciforme/octogonal ouvert (zéro boîte fermée !) avec contrôleur frontal (5, 1, 0) et piédestaux de ports
     * - Deux circuits runiques croisés incrustés dans le sol (Mana émeraude sur X, Source améthyste sur Z)
     * - Quatre obélisques runiques d'angle culminant à y=8 encadrant le Focus Arcanique en lévitation (5, 4, 5)
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Socle sanctuaire octogonal ouvert (r=5, y=0) + marches/piédestaux périphériques (y=1)
        b.octagonFillXZ(5, 0, 5, 5, 2, 'A');
        // Circuits arcanes incrustés : Mana (E) sur l'axe X, Source (R) sur l'axe Z
        b.fill(1, 0, 5, 9, 0, 5, 'E');
        b.fill(5, 0, 1, 5, 0, 9, 'R');
        b.set(5, 0, 5, 'A');

        // Piédestal avant de commande (z=0..1) + contrôleur en (5, 1, 0)
        b.fill(3, 0, 0, 7, 0, 0, 'A');
        b.fill(3, 1, 0, 7, 1, 0, 'A');
        b.controller(5, 1, 0);

        // Piédestaux rituels latéraux et arrière pour les ports
        b.fill(0, 1, 4, 0, 1, 6, 'A');
        b.fill(10, 1, 4, 10, 1, 6, 'A');
        b.fill(4, 1, 10, 6, 1, 10, 'A');

        // Autel central étagé (y=1..3) portant physiquement le Focus Arcanique (5, 4, 5)
        b.octagonOutline6XZ(5, 1, 5, 2, 1, 'A');
        b.set(5, 1, 5, 'R');
        b.set(5, 2, 5, 'G');
        b.set(5, 3, 5, 'G');
        b.set(5, 4, 5, 'K');
        b.anchor("center", 5.0, 4.5, 5.0);

        // 2. Quatre obélisques runiques aux angles (1,1), (9,1), (1,9), (9,9) (y=0..8) ancrés au socle
        int[] obs = {1, 9};
        for (int ox : obs) {
            for (int oz : obs) {
                int ix = (ox < 5) ? 1 : -1;
                int iz = (oz < 5) ? 1 : -1;
                b.fill(ox, 0, oz, ox + ix, 0, oz + iz, 'A');
                b.pillar(ox, 1, 6, oz, 'A');
                b.set(ox + ix, 1, oz, 'A');
                b.set(ox, 1, oz + iz, 'A');
                b.set(ox, 4, oz, 'G');
                b.set(ox, 7, oz, (ox == oz) ? 'R' : 'E');
                b.set(ox, 8, oz, 'G');
                b.anchor("obelisk", ox, 8.2, oz);
            }
        }

        return b
                .whereTiered('A', ConvergenceChamberBlockEntity::isValidSolidWall, "Arcane Casing / Port")
                .where('G', ConvergenceChamberBlockEntity::isValidWindowOrWall, "Arcane Glass / Casing / Port")
                .where('R', ConvergenceChamberBlockEntity::isValidSourceRune, "Amethyst Block / Arcane Casing")
                .where('E', ConvergenceChamberBlockEntity::isValidManaRune, "Emerald Block / Sea Lantern / Arcane Casing")
                .where('K', state -> state.is(ERBlocks.ARCANE_FOCUS_CORE.get()), "Arcane Focus Core")
                .build();
    }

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

    public static boolean isValidSourceRune(BlockState state) {
        return state.is(Blocks.AMETHYST_BLOCK) || isValidSolidWall(state);
    }

    public static boolean isValidManaRune(BlockState state) {
        return state.is(Blocks.EMERALD_BLOCK)
                || state.is(Blocks.SEA_LANTERN)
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
