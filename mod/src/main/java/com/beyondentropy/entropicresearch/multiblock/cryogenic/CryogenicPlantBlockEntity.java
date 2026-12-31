package com.beyondentropy.entropicresearch.multiblock.cryogenic;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.CryogenicRecipe;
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
 * Contrôleur de la Centrale cryogénique multiblock 5x5x5 (Phase C, T5–T8).
 * - Colonne cryogénique centrale (3x Cryogenic Core), coque évolutive T5 Céramique → T7 Supraconducteur.
 * - 2 entrées items, 1 slot catalyseur/échangeur dédié, 2 fluides entrée, 2 fluides sortie, 2 sorties items.
 */
public final class CryogenicPlantBlockEntity extends AbstractMultiblockProcessingBlockEntity<CryogenicRecipe> {
    public static final String MULTIBLOCK_ID = "cryogenic_plant";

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
            .layer("WWCWW", "W   W", "W Q W", "W   W", "WWWWW")
            .layer("WGGGW", "G   G", "G Q G", "G   G", "WGGGW")
            .layer("WGGGW", "G   G", "G Q G", "G   G", "WGGGW")
            .layer("WWWWW", "WGGGW", "WGGGW", "WGGGW", "WWWWW")
            .whereTiered('W', CryogenicPlantBlockEntity::isValidSolidWall, "Ceramic / Superconducting / Shielded Casing or Port")
            .where('G', CryogenicPlantBlockEntity::isValidWindowOrWall, "Cleanroom/Shielded Glass or Casing / Port")
            .where('Q', state -> state.is(ERBlocks.CRYOGENIC_CORE.get()), "Cryogenic Liquefaction Core")
            .where(' ', BlockState::isAir, "Air (Cryogenic Chamber)")
            .build();

    /**
     * Centrale cryogénique à deux cuves cylindriques 13x7x9 (T5-T8 — Overhaul P2) :
     * - Deux grandes cuves cylindriques jumelles (gauche x=0..4, droite x=8..12, hauteur 7) contenant chacune un Cryogenic Core
     * - Échangeur thermique central (x=5..7, z=2..5) avec le 3e Cryogenic Core et le collecteur de ports avant (contrôleur en 6, 1, 0)
     * - Batterie de compresseurs à l'arrière (z=6..8) reliée aux cuves par des conduites isolées visibles (glace compactée / céramique)
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Châssis industriel (y=0) + collecteur de pompes avant (x=4..8, z=0..2)
        b.fill(0, 0, 1, 12, 0, 8, 'W');
        b.fill(4, 0, 0, 8, 0, 0, 'W');
        b.fill(4, 1, 0, 8, 1, 0, 'W');
        b.controller(6, 1, 0);

        // 2. Deux cuves cylindriques jumelles (centres (2, 3) et (10, 3), rayon 2, y=1..6)
        for (int tx : new int[]{2, 10}) {
            b.octagonFillXZ(tx, 1, 3, 2, 1, 'W');
            for (int y = 2; y <= 5; y++) {
                b.octagonOutlineXZ(tx, y, 3, 2, 1, (y == 3 || y == 4) ? 'G' : 'I');
                // Nervures structurelles diagonales
                b.set(tx - 1, y, 2, 'W'); b.set(tx + 1, y, 2, 'W');
                b.set(tx - 1, y, 4, 'W'); b.set(tx + 1, y, 4, 'W');
            }
            b.octagonFillXZ(tx, 6, 3, 2, 1, 'W');
            b.set(tx, 6, 3, 'I');
            // Colonne axiale isolée reliant chaque Cryogenic Core (Q) au fond et au dôme de sa cuve
            b.set(tx, 2, 3, 'I');
            b.set(tx, 3, 3, 'Q'); // 2 Cryogenic Cores (1 par cuve)
            b.set(tx, 4, 3, 'I');
            b.set(tx, 5, 3, 'I');
            b.anchor("tank", tx, 3.5, 3.0);
        }

        // 3. Échangeur thermique central (x=5..7, z=2..4, y=1..4) + 3e Cryogenic Core
        b.fill(5, 1, 2, 7, 1, 4, 'W');
        b.pillar(5, 2, 4, 2, 'W'); b.pillar(7, 2, 4, 2, 'W');
        b.pillar(5, 2, 4, 4, 'W'); b.pillar(7, 2, 4, 4, 'W');
        b.fill(6, 2, 2, 6, 3, 2, 'G');
        b.fill(6, 2, 4, 6, 3, 4, 'G');
        b.fill(5, 4, 2, 7, 4, 4, 'W');
        b.set(6, 2, 3, 'I');
        b.set(6, 3, 3, 'Q');

        // 4. Conduites cryogéniques isolées reliant les 2 cuves à l'échangeur et aux compresseurs arrière
        b.fill(4, 5, 3, 8, 5, 3, 'I');
        b.fill(2, 2, 6, 2, 2, 7, 'I');
        b.fill(10, 2, 6, 10, 2, 7, 'I');
        b.fill(3, 2, 7, 9, 2, 7, 'I');

        // 5. Bloc compresseurs arrière (x=3..9, z=6..8, y=1..3)
        b.fill(3, 1, 6, 9, 3, 8, 'W');
        b.fill(4, 2, 8, 8, 2, 8, 'G');
        b.set(4, 4, 7, 'I'); b.set(6, 4, 7, 'I'); b.set(8, 4, 7, 'I');

        b.anchor("center", 6.0, 3.5, 3.5);

        return b
                .whereTiered('W', CryogenicPlantBlockEntity::isValidSolidWall, "Ceramic / Superconducting / Shielded Casing or Port")
                .where('G', CryogenicPlantBlockEntity::isValidWindowOrWall, "Cleanroom/Shielded Glass or Casing / Port")
                .where('I', CryogenicPlantBlockEntity::isValidInsulationBlock, "Packed Ice / Smooth Quartz / Ceramic Casing")
                .where('Q', state -> state.is(ERBlocks.CRYOGENIC_CORE.get()), "Cryogenic Liquefaction Core")
                .build();
    }

    private final ContainerData cryoData = new ContainerData() {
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

    public CryogenicPlantBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.CRYOGENIC_PLANT.get(), pos, state, 2, 2, true, 2, 2, FLUID_CAPACITY, 4_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                || state.is(ERBlocks.CLEANROOM_CASING.get())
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
        return state.is(ERBlocks.CLEANROOM_GLASS.get())
                || state.is(ERBlocks.SHIELDED_GLASS.get())
                || isValidSolidWall(state);
    }

    public static boolean isValidInsulationBlock(BlockState state) {
        return state.is(Blocks.PACKED_ICE)
                || state.is(Blocks.BLUE_ICE)
                || state.is(Blocks.SMOOTH_QUARTZ)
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
    protected RecipeType<CryogenicRecipe> getRecipeType() {
        return ERRecipes.CRYOGENIC_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.cryogenic_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CryogenicMenu(containerId, playerInventory, this, cryoData);
    }
}
