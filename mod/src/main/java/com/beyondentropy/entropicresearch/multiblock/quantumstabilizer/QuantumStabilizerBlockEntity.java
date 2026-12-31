package com.beyondentropy.entropicresearch.multiblock.quantumstabilizer;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.QuantumStabilizerRecipe;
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
 * Contrôleur du Stabilisateur quantique multiblock chanfreiné 7x5x7 (Phase D, T10–T11).
 * - Colonne centrale de confinement quantique (3x Quantum Stabilizer Core), coque évolutive
 *   T9 (Matière draconique) → T11 (Entropique transfini).
 * - Prépare la Matière dégénérée, les Défauts spatio-temporels stabilisés et le Fluide temporel
 *   sans créer de dépendance circulaire avec les Singularités ou l'Inverseur d'Entropie.
 */
public final class QuantumStabilizerBlockEntity
        extends AbstractMultiblockProcessingBlockEntity<QuantumStabilizerRecipe> {
    public static final String MULTIBLOCK_ID = "quantum_stabilizer";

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

    /** Ancien pattern 11x9x11 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer(
                    "??WWWWWWW??", "?WWWWWWWWW?", "WWWWWWWWWWW", "WWWWWWWWWWW", "WWWWWWWWWWW",
                    "WWWWWWWWWWW", "WWWWWWWWWWW", "WWWWWWWWWWW", "WWWWWWWWWWW", "?WWWWWWWWW?", "??WWWWWWW??"
            )
            .layer(
                    "??WWWCWWW??", "?W       W?", "W W     W W", "W         W", "W         W",
                    "W         W", "W         W", "W         W", "W W     W W", "?W       W?", "??WWWWWWW??"
            )
            .layer(
                    "??WGGGGGW??", "?W       W?", "W W     W W", "G         G", "G         G",
                    "G         G", "G         G", "G         G", "W W     W W", "?W       W?", "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??", "?G       G?", "G         G", "G         G", "G         G",
                    "G    Q    G", "G         G", "G         G", "G         G", "?G       G?", "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??", "?W       W?", "G         G", "G         G", "G         G",
                    "G    Q    G", "G         G", "G         G", "G         G", "?W       W?", "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??", "?G       G?", "G         G", "G         G", "G         G",
                    "G    Q    G", "G         G", "G         G", "G         G", "?G       G?", "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??", "?W       W?", "W W     W W", "G         G", "G         G",
                    "G         G", "G         G", "G         G", "W W     W W", "?W       W?", "??WGGGGGW??"
            )
            .layer(
                    "??WWWWWWW??", "?W       W?", "W W     W W", "W         W", "W         W",
                    "W         W", "W         W", "W         W", "W W     W W", "?W       W?", "??WWWWWWW??"
            )
            .layer(
                    "??WWWWWWW??", "?WWGGGGGWW?", "WWGGGGGGGWW", "WGGGGGGGGGW", "WGGGGGGGGGW",
                    "WGGGGGGGGGW", "WGGGGGGGGGW", "WGGGGGGGGGW", "WWGGGGGGGWW", "?WWGGGGGWW?", "??WWWWWWW??"
            )
            .whereTiered('W', QuantumStabilizerBlockEntity::isValidSolidWall, "Draconic / Entropic Casing or Port")
            .where('G', QuantumStabilizerBlockEntity::isValidWindowOrWall, "Entropic / Shielded Glass or Casing / Port")
            .where('Q', state -> state.is(ERBlocks.QUANTUM_STABILIZER_CORE.get()), "Quantum Containment Core")
            .where(' ', BlockState::isAir, "Air (Quantum Observatory)")
            .build();

    /**
     * Observatoire et flèche temporelle 31x37x31 (T10-T11 — Overhaul P0) :
     * - Base technique octogonale étagée (r=15 anneau extérieur + socle central r=6)
     * - Terrasse avant accessible regroupant contrôleur (15, 1, 0) et tous les ports
     * - 4 contreforts/pylônes courbes montant vers la grande cage armillaire sommitale
     * - Flèche axiale vitrée portant 3 Quantum Stabilizer Cores (y=21, 24, 27) au centre des 3 grands anneaux armillaires (r=10)
     * - Pointe temporelle culminant à y=36
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Base technique octogonale ancrée (anneau r=15 + chaussées cardinales/diagonales + terrasse frontale)
        b.octagonOutlineXZ(15, 0, 15, 15, 6, 'D');
        b.fill(10, 0, 0, 20, 0, 5, 'W');
        b.fill(11, 1, 0, 19, 1, 0, 'W');
        b.controller(15, 1, 0);

        // 4 passerelles cardinales continues
        b.fill(14, 0, 1, 16, 0, 29, 'D');
        b.fill(1, 0, 14, 29, 0, 16, 'D');

        // Socle central octogonal étagé plein (y=0..3, zéro gradin flottant)
        b.octagonFillXZ(15, 0, 15, 7, 3, 'W');
        b.octagonFillXZ(15, 1, 15, 7, 3, 'W');
        b.octagonFillXZ(15, 2, 15, 6, 3, 'W');
        b.octagonFillXZ(15, 3, 15, 4, 2, 'W');

        // 2. Flèche axiale centrale continue de la base jusqu'au sommet (y=1..36, 0 bloc flottant !)
        b.pillar(15, 1, 33, 15, 'G');
        for (int y = 4; y <= 16; y++) {
            b.set(15, y, 13, (y % 3 == 0) ? 'W' : 'G');
            b.set(15, y, 17, (y % 3 == 0) ? 'W' : 'G');
            b.set(13, y, 15, (y % 3 == 0) ? 'W' : 'G');
            b.set(17, y, 15, (y % 3 == 0) ? 'W' : 'G');
        }
        b.octagonFillXZ(15, 10, 15, 4, 2, 'W');
        b.octagonFillXZ(15, 14, 15, 5, 2, 'W');
        b.anchor("spire_base", 15.0, 4.5, 15.0);

        // 3. Quatre contreforts / tours diagonales massives reliées au sol et épaulant l'anneau armillaire
        int[] diagCoords = {4, 26};
        for (int dx : diagCoords) {
            for (int dz : diagCoords) {
                int sx = (dx < 15) ? 1 : -1;
                int sz = (dz < 15) ? 1 : -1;
                b.steppedLine(dx, 0, dz, 15, 0, 15, 'D');
                b.octagonFillXZ(dx, 0, dz, 2, 1, 'W');
                b.pillar(dx, 1, 10, dz, 'W');
                // Arche en gradins 6-connectés montant du pilier jusqu'à l'anneau équatorial (y=24) et au dôme (y=34)
                b.steppedLine(dx, 10, dz, dx + sx * 4, 24, dz + sz * 4, 'W');
                b.steppedLine(dx + sx * 4, 24, dz + sz * 4, 15, 34, 15, 'G');
                // Ailette verticale d'émission accrochée directement sous le coude de l'arche (y=20..24)
                b.pillar(dx + sx * 4, 20, 24, dz + sz * 4, 'A');
                b.anchor("buttress_base", dx, 1.2, dz);
                b.anchor("buttress_knee", dx, 10.5, dz);
                b.anchor("buttress_elbow", dx + sx * 4.0, 24.2, dz + sz * 4.0);
                b.anchor("pylon", dx + sx * 4.0, 20.5, dz + sz * 4.0);
            }
        }

        // 4. Grande cage armillaire sommitale 6-connectée centrée en (15, 24, 15) (rayon 10, y=14..34)
        // Anneau équatorial horizontal épais (r=10, y=24) relié par 4 bras horizontaux à la flèche centrale
        b.ringXZ(15, 24, 15, 9.0, 10.6, 'W');
        b.fill(5, 24, 15, 25, 24, 15, 'G');
        b.fill(15, 24, 5, 15, 24, 25, 'G');

        // Deux anneaux méridiens verticaux 100 % 6-connectés (segments steppedLine reliant les pôles y=14 et y=34)
        int segs = 24;
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2.0 * i) / segs;
            double a1 = (Math.PI * 2.0 * (i + 1)) / segs;
            int r0 = (int) Math.round(Math.cos(a0) * 10.0);
            int y0 = 24 + (int) Math.round(Math.sin(a0) * 10.0);
            int r1 = (int) Math.round(Math.cos(a1) * 10.0);
            int y1 = 24 + (int) Math.round(Math.sin(a1) * 10.0);
            char sym = (i % 3 == 0) ? 'W' : 'G';
            b.steppedLine(15 + r0, y0, 15, 15 + r1, y1, 15, sym);
            b.steppedLine(15, y0, 15 + r0, 15, y1, 15 + r1, sym);
        }

        // 5. Les 3 Quantum Stabilizer Cores intégrés dans la colonne vitrée axiale + pointe temporelle (y=36)
        b.set(15, 21, 15, 'Q');
        b.set(15, 24, 15, 'Q');
        b.set(15, 27, 15, 'Q');
        b.octagonFillXZ(15, 34, 15, 2, 1, 'W');
        b.pillar(15, 34, 36, 15, 'A');
        b.controller(15, 1, 0);
        b.anchor("center", 15.0, 24.0, 15.0);
        b.anchor("spire_tip", 15.0, 36.5, 15.0);

        return b
                .whereTiered('W', QuantumStabilizerBlockEntity::isValidSolidWall, "Draconic / Entropic Casing or Port")
                .where('G', QuantumStabilizerBlockEntity::isValidWindowOrWall, "Entropic / Shielded Glass or Casing / Port")
                .where('D', QuantumStabilizerBlockEntity::isValidBaseBlock, "Polished Deepslate / Obsidian / Draconic Casing")
                .where('A', QuantumStabilizerBlockEntity::isValidSpireAccent, "Sea Lantern / End Rod / Entropic Casing")
                .where('Q', state -> state.is(ERBlocks.QUANTUM_STABILIZER_CORE.get()), "Quantum Containment Core")
                .build();
    }

    private final ContainerData stabData = new ContainerData() {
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

    public QuantumStabilizerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.QUANTUM_STABILIZER.get(), pos, state, 2, 2, true, 2, 2, FLUID_CAPACITY, 8_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.DRACONIC_CASING.get())
                || state.is(ERBlocks.ENTROPIC_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.FLUID_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.ENTROPIC_GLASS.get())
                || state.is(ERBlocks.SHIELDED_GLASS.get())
                || isValidSolidWall(state);
    }

    public static boolean isValidBaseBlock(BlockState state) {
        return state.is(Blocks.POLISHED_DEEPSLATE)
                || state.is(Blocks.OBSIDIAN)
                || isValidSolidWall(state);
    }

    public static boolean isValidSpireAccent(BlockState state) {
        return state.is(Blocks.SEA_LANTERN)
                || state.is(Blocks.END_ROD)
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
    protected RecipeType<QuantumStabilizerRecipe> getRecipeType() {
        return ERRecipes.QUANTUM_STABILIZER_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.quantum_stabilizer_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new QuantumStabilizerMenu(containerId, playerInventory, this, stabData);
    }
}
