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
import net.minecraft.world.level.block.Blocks;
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
    public static final int CATALYST_SLOT_COUNT = DEFAULT_CATALYST_SLOTS;
    public static final int SLOT_COUNT = 4 + CATALYST_SLOT_COUNT;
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

    /** Ancien pattern 5x5x5 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "WWWWW", "WWWWW", "WWWWW", "WWWWW")
            .layer("WWCWW", "W   W", "W B W", "W   W", "WWWWW")
            .layer("WGGGW", "G   G", "G B G", "G   G", "WGGGW")
            .layer("WGGGW", "G   G", "G B G", "G   G", "WGGGW")
            .layer("WWWWW", "WGGGW", "WGGGW", "WGGGW", "WWWWW")
            .whereTiered('W', BioreactorBlockEntity::isValidSolidWall, "Arcane / Ceramic / Superconducting / Shielded Casing or Port")
            .where('G', BioreactorBlockEntity::isValidWindowOrWall, "Arcane / Cleanroom / Shielded Glass or Casing / Port")
            .where('B', state -> state.is(ERBlocks.BIOREACTOR_CORE.get()), "Technomagic Culture Column Core")
            .where(' ', BlockState::isAir, "Air (Culture Vat)")
            .build();

    /**
     * Dôme biologique octogonal 13x9x13 (T6-T7 — Overhaul P2) :
     * - Base octogonale de serre (r=6, y=0..1) avec porche de commande frontal (contrôleur en 6, 1, 0)
     * - 4 chambres de culture périphériques garnies de substrat vivant (mousse) reliées par racines au cœur
     * - Grand dôme vitré octogonal à nervures organiques s'affinant de y=2 jusqu'à y=8
     * - Colonne biologique centrale portant les 3 Bioreactor Cores (y=2, 3, 4)
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Base octogonale de serre (r=6, y=0..1) + substrat biologique intérieur
        b.octagonFillXZ(6, 0, 6, 6, 3, 'W');
        b.octagonFillXZ(6, 0, 6, 4, 2, 'M');
        b.octagonOutlineXZ(6, 1, 6, 6, 3, 'W');
        b.fill(4, 1, 0, 8, 1, 0, 'W');
        b.controller(6, 1, 0);

        // 2. Dôme vitré octogonal progressif (y=2..8) 100 % 6-connecté avec nervures organiques cardinales
        b.octagonOutline6XZ(6, 2, 6, 6, 3, 'G');
        b.octagonOutline6XZ(6, 3, 6, 6, 3, 'G');
        b.octagonOutline6XZ(6, 4, 6, 5, 2, 'G');
        b.octagonOutline6XZ(6, 5, 6, 5, 2, 'G');
        b.octagonOutline6XZ(6, 6, 6, 4, 2, 'G');
        b.octagonOutline6XZ(6, 7, 6, 3, 1, 'G');
        b.octagonFillXZ(6, 8, 6, 2, 1, 'G');
        b.set(6, 8, 6, 'W');

        // 4 arceaux / nervures organiques en escalier épousant exactement chaque gradin du dôme
        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] d : dirs) {
            int dx = d[0], dz = d[1];
            b.pillar(6 + dx * 6, 1, 3, 6 + dz * 6, 'W');
            b.pillar(6 + dx * 5, 3, 5, 6 + dz * 5, 'W');
            b.pillar(6 + dx * 4, 5, 6, 6 + dz * 4, 'W');
            b.pillar(6 + dx * 3, 6, 7, 6 + dz * 3, 'W');
            b.pillar(6 + dx * 2, 7, 8, 6 + dz * 2, 'W');
            b.set(6 + dx, 8, 6 + dz, 'W');
        }
        b.controller(6, 1, 0); // Réaffirme le contrôleur après l'arceau frontal

        // 3. Quatre chambres de culture périphériques (diagonales internes) + racines vers la colonne centrale
        int[] pods = {3, 9};
        for (int px : pods) {
            for (int pz : pods) {
                b.set(px, 1, pz, 'M');
                b.set(px, 2, pz, 'G');
                b.steppedLine(px, 1, pz, 6, 1, 6, 'M');
                b.anchor("pod", px, 2.0, pz);
            }
        }

        // 4. Colonne biologique centrale continue du sol au sommet du dôme (3x Bioreactor Core en y=2, 3, 4)
        b.set(6, 1, 6, 'W');
        b.set(6, 2, 6, 'B');
        b.set(6, 3, 6, 'B');
        b.set(6, 4, 6, 'B');
        b.pillar(6, 5, 7, 6, 'G');
        b.anchor("center", 6.0, 4.0, 6.0);

        return b
                .whereTiered('W', BioreactorBlockEntity::isValidSolidWall, "Arcane / Ceramic / Superconducting / Shielded Casing or Port")
                .where('G', BioreactorBlockEntity::isValidWindowOrWall, "Arcane / Cleanroom / Shielded Glass or Casing / Port")
                .where('M', BioreactorBlockEntity::isValidLivingSubstrate, "Moss Block / Grass Block / Arcane Casing")
                .where('B', state -> state.is(ERBlocks.BIOREACTOR_CORE.get()), "Technomagic Culture Column Core")
                .build();
    }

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

    public static boolean isValidLivingSubstrate(BlockState state) {
        return state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.GRASS_BLOCK)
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
