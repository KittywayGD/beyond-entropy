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
import net.minecraft.world.level.block.Blocks;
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
    public static final int CATALYST_SLOT_COUNT = DEFAULT_CATALYST_SLOTS;
    public static final int SLOT_COUNT = 4 + CATALYST_SLOT_COUNT;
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

    /** Ancien pattern 5x5x5 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "WWWWW", "WWWWW", "WWWWW", "WWWWW")
            .layer("WWCWW", "W   W", "W X W", "W   W", "WWWWW")
            .layer("WGGGW", "G   G", "G X G", "G   G", "WGGGW")
            .layer("WGGGW", "G   G", "G X G", "G   G", "WGGGW")
            .layer("WWWWW", "WGGGW", "WGGGW", "WGGGW", "WWWWW")
            .whereTiered('W', ExoticForgeBlockEntity::isValidSolidWall, "Superconducting / Draconic / Entropic Casing or Port")
            .where('G', ExoticForgeBlockEntity::isValidWindowOrWall, "Shielded / Entropic Glass or Casing / Port")
            .where('X', state -> state.is(ERBlocks.EXOTIC_FORGE_CORE.get()), "Exotic Matter Forge Core")
            .where(' ', BlockState::isAir, "Air (Forge Chamber)")
            .build();

    /**
     * Creuset vertical sur portique ancré 19x23x19 (T8-T9 — Overhaul P1, zéro bloc flottant) :
     * - Fondation lourde octogonale + 4 chaussées diagonales ancrées vers les 4 pieds de portique + parvis frontal
     * - 4 grands bras porteurs en escalier 6-connectés montant jusqu'à la couronne sommitale (y=21..22)
     * - Colonne axiale de confinement vitrée continue (y=1..22) enchâssant les 3 Exotic Forge Cores (y=9, 11, 13)
     * - Creuset central étagé (y=7..14) et tête d'injection sommitale (y=19..22) rigidifiés par poutres radiales
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Fondation lourde octogonale + parvis technique avant (z=0..4) + bassin collecteur (y=1..2)
        b.octagonFillXZ(9, 0, 9, 7, 3, 'D');
        b.octagonOutline6XZ(9, 1, 9, 7, 3, 'W');
        b.fill(5, 0, 0, 13, 0, 4, 'W');
        b.fill(6, 1, 0, 12, 1, 0, 'W');

        b.octagonFillXZ(9, 1, 9, 4, 2, 'W');
        b.octagonFillXZ(9, 1, 9, 3, 1, 'A');
        b.octagonOutline6XZ(9, 2, 9, 4, 2, 'W');

        // 2. 4 grands bras porteurs massifs (diagonaux) ancrés au socle par des chaussées diagonales au sol (y=0)
        int[][] corners = {{1, 1}, {17, 1}, {1, 17}, {17, 17}};
        for (int[] c : corners) {
            int cx = c[0], cz = c[1];
            int sx = (cx < 9) ? 1 : -1;
            int sz = (cz < 9) ? 1 : -1;
            // Chaussée diagonale continue au sol reliant le pied de portique à l'octogone central
            b.steppedLine(cx, 0, cz, 9, 0, 9, 'D');
            b.steppedLine(cx + sx, 0, cz, 9, 0, 9, 'D');
            b.steppedLine(cx, 0, cz + sz, 9, 0, 9, 'D');
            // Pied lourd (3x3x2)
            b.fill(cx - sx, 0, cz - sz, cx + sx, 1, cz + sz, 'D');
            b.set(cx, 2, cz, 'W');
            // Montant externe jusqu'au genou (y=12) atteignant le bord 0/18
            b.steppedLine(cx, 2, cz, cx - sx, 12, cz - sz, 'W');
            b.set(cx - sx, 12, cz - sz, 'A');
            // Bras supérieur convergeant vers la couronne d'injection sommitale (y=21)
            b.steppedLine(cx - sx, 12, cz - sz, 9 - sx * 3, 21, 9 - sz * 3, 'W');
            // Contreforts vers la bague inférieure (y=8) et la bague supérieure (y=14) du creuset
            b.steppedLine(cx, 6, cz, 9 - sx * 3, 8, 9 - sz * 3, 'G');
            b.steppedLine(cx - sx, 12, cz - sz, 9 - sx * 3, 14, 9 - sz * 3, 'W');
            b.anchor("foot", cx, 1.8, cz);
            b.anchor("arm", cx - sx, 12.5, cz - sz);
            b.anchor("crown_corner", 9.0 - sx * 3.0, 21.5, 9.0 - sz * 3.0);
        }

        // 3. Creuset central structuré (y=7..14) relié radialement à la colonne axiale et aux 4 bras
        b.octagonOutline6XZ(9, 7, 9, 4, 2, 'W');
        b.octagonOutline6XZ(9, 7, 9, 3, 1, 'W');
        b.octagonOutline6XZ(9, 8, 9, 4, 2, 'A');
        b.octagonOutline6XZ(9, 14, 9, 4, 2, 'W');
        // Poutres radiales de liaison à y=7 et y=14
        b.fill(5, 7, 9, 13, 7, 9, 'W');
        b.fill(9, 7, 5, 9, 7, 13, 'W');
        b.fill(5, 14, 9, 13, 14, 9, 'G');
        b.fill(9, 14, 5, 9, 14, 13, 'G');
        // 4 nervures vitrées verticales encadrant la chambre ouverte du creuset
        for (int y = 8; y <= 14; y++) {
            b.set(9, y, 5, 'G'); b.set(9, y, 13, 'G');
            b.set(5, y, 9, 'G'); b.set(13, y, 9, 'G');
        }
        b.anchor("center", 9.0, 11.0, 9.0);
        b.anchor("crucible_bottom", 9.0, 6.5, 9.0);
        b.anchor("basin", 9.0, 1.8, 9.0);

        // 4. Tête d'injection sommitale (y=19..22) entièrement connectée aux 4 bras et à la colonne axiale
        b.octagonOutline6XZ(9, 21, 9, 4, 2, 'W');
        b.fill(5, 21, 9, 13, 21, 9, 'W');
        b.fill(9, 21, 5, 9, 21, 13, 'W');
        b.octagonFillXZ(9, 22, 9, 3, 1, 'W');
        b.octagonOutline6XZ(9, 19, 9, 2, 1, 'A');
        b.fill(7, 19, 9, 11, 19, 9, 'A');
        b.fill(9, 19, 7, 9, 19, 11, 'A');
        // 4 montants reliant l'entonnoir (y=19) à la couronne (y=21)
        b.pillar(9, 19, 21, 7, 'A'); b.pillar(9, 19, 21, 11, 'A');
        b.pillar(7, 19, 21, 9, 'A'); b.pillar(11, 19, 21, 9, 'A');
        b.anchor("injector_top", 9.0, 19.0, 9.0);

        // 5. Colonne axiale continue de confinement (y=1..22) enchâssant les 3 Exotic Forge Cores (y=9, 11, 13)
        b.set(9, 1, 9, 'A');
        b.pillar(9, 2, 20, 9, 'G');
        b.set(9, 9, 9, 'X');
        b.set(9, 11, 9, 'X');
        b.set(9, 13, 9, 'X');
        b.set(9, 21, 9, 'W');
        b.set(9, 22, 9, 'A');

        // Réaffirme le contrôleur frontal (9, 1, 0)
        b.controller(9, 1, 0);

        return b
                .whereTiered('W', ExoticForgeBlockEntity::isValidSolidWall, "Superconducting / Draconic / Entropic Casing or Port")
                .where('G', ExoticForgeBlockEntity::isValidWindowOrWall, "Shielded / Entropic Glass or Casing / Port")
                .where('D', ExoticForgeBlockEntity::isValidFoundationBlock, "Polished Deepslate / Obsidian / Superconducting Casing")
                .where('A', ExoticForgeBlockEntity::isValidThermalAccent, "Gold Block / Copper Block / Draconic Casing")
                .where('X', state -> state.is(ERBlocks.EXOTIC_FORGE_CORE.get()), "Exotic Matter Forge Core")
                .build();
    }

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

    public static boolean isValidFoundationBlock(BlockState state) {
        return state.is(Blocks.POLISHED_DEEPSLATE)
                || state.is(Blocks.OBSIDIAN)
                || isValidSolidWall(state);
    }

    public static boolean isValidThermalAccent(BlockState state) {
        return state.is(Blocks.GOLD_BLOCK)
                || MultiblockPattern.isAnyCopperBlock(state)
                || state.is(ERBlocks.DRACONIC_CASING.get())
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
