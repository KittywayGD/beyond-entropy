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
                    "??WWWWWWW??",
                    "?WWWWWWWWW?",
                    "WWWWWWWWWWW",
                    "WWWWWWWWWWW",
                    "WWWWWWWWWWW",
                    "WWWWWWWWWWW",
                    "WWWWWWWWWWW",
                    "WWWWWWWWWWW",
                    "WWWWWWWWWWW",
                    "?WWWWWWWWW?",
                    "??WWWWWWW??"
            )
            .layer(
                    "??WWWCWWW??",
                    "?W       W?",
                    "W W     W W",
                    "W         W",
                    "W         W",
                    "W         W",
                    "W         W",
                    "W         W",
                    "W W     W W",
                    "?W       W?",
                    "??WWWWWWW??"
            )
            .layer(
                    "??WGGGGGW??",
                    "?W       W?",
                    "W W     W W",
                    "G         G",
                    "G         G",
                    "G         G",
                    "G         G",
                    "G         G",
                    "W W     W W",
                    "?W       W?",
                    "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??",
                    "?G       G?",
                    "G         G",
                    "G         G",
                    "G         G",
                    "G    Q    G",
                    "G         G",
                    "G         G",
                    "G         G",
                    "?G       G?",
                    "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??",
                    "?W       W?",
                    "G         G",
                    "G         G",
                    "G         G",
                    "G    Q    G",
                    "G         G",
                    "G         G",
                    "G         G",
                    "?W       W?",
                    "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??",
                    "?G       G?",
                    "G         G",
                    "G         G",
                    "G         G",
                    "G    Q    G",
                    "G         G",
                    "G         G",
                    "G         G",
                    "?G       G?",
                    "??WGGGGGW??"
            )
            .layer(
                    "??WGGGGGW??",
                    "?W       W?",
                    "W W     W W",
                    "G         G",
                    "G         G",
                    "G         G",
                    "G         G",
                    "G         G",
                    "W W     W W",
                    "?W       W?",
                    "??WGGGGGW??"
            )
            .layer(
                    "??WWWWWWW??",
                    "?W       W?",
                    "W W     W W",
                    "W         W",
                    "W         W",
                    "W         W",
                    "W         W",
                    "W         W",
                    "W W     W W",
                    "?W       W?",
                    "??WWWWWWW??"
            )
            .layer(
                    "??WWWWWWW??",
                    "?WWGGGGGWW?",
                    "WWGGGGGGGWW",
                    "WGGGGGGGGGW",
                    "WGGGGGGGGGW",
                    "WGGGGGGGGGW",
                    "WGGGGGGGGGW",
                    "WGGGGGGGGGW",
                    "WWGGGGGGGWW",
                    "?WWGGGGGWW?",
                    "??WWWWWWW??"
            )
            .whereTiered('W', QuantumStabilizerBlockEntity::isValidSolidWall, "Draconic / Entropic Casing or Port")
            .where('G', QuantumStabilizerBlockEntity::isValidWindowOrWall, "Entropic / Shielded Glass or Casing / Port")
            .where('Q', state -> state.is(ERBlocks.QUANTUM_STABILIZER_CORE.get()), "Quantum Containment Core")
            .where(' ', BlockState::isAir, "Air (Quantum Observatory)")
            .build();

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

    @Override
    public String getMultiblockId() {
        return MULTIBLOCK_ID;
    }

    @Override
    public MultiblockPattern getPattern() {
        return PATTERN;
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
