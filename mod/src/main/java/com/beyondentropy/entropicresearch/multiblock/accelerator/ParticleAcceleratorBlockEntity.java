package com.beyondentropy.entropicresearch.multiblock.accelerator;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.ParticleAcceleratorRecipe;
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
 * Contrôleur de l'Accélérateur de particules toroïdal 7x3x7 (Phase C, T7–T8).
 * - Anneau supraconducteur creux avec cour centrale 3x3 libre, 4 aimants dipolaires (Accelerator Core).
 * - Coque évolutive T7 (Supraconducteur / Blindé) → T11 (Entropique).
 * - Refroidissement double fluide (Hélium liquide + Azote liquide), recyclage Azote gazeux en sortie,
 *   2 entrées items, 1 slot catalyseur de transmutation, 2 sorties items.
 */
public final class ParticleAcceleratorBlockEntity
        extends AbstractMultiblockProcessingBlockEntity<ParticleAcceleratorRecipe> {
    public static final String MULTIBLOCK_ID = "particle_accelerator";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT_0 = 2;
    public static final int OUTPUT_SLOT_1 = 3;
    public static final int CATALYST_SLOT = 4;
    public static final int SLOT_COUNT = 5;
    public static final int FLUID_CAPACITY = 32_000;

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

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "????WWWWW????",
                    "??WWWWWWWWW??",
                    "?WWWWWWWWWWW?",
                    "?WWWW???WWWW?",
                    "WWWW?????WWWW",
                    "WWW???????WWW",
                    "WWW???????WWW",
                    "WWW???????WWW",
                    "WWWW?????WWWW",
                    "?WWWW???WWWW?",
                    "?WWWWWWWWWWW?",
                    "??WWWWWWWWW??",
                    "????WWWWW????"
            )
            .layer(
                    "????WWCWW????",
                    "??WW     WW??",
                    "?W  W   W  W?",
                    "?W W?????W W?",
                    "W  W?????W  W",
                    "W W???????W W",
                    "W W???????W W",
                    "W W???????W W",
                    "W  W?????W  W",
                    "?W W?????W W?",
                    "?W  W   W  W?",
                    "??WW     WW??",
                    "????WWWWW????"
            )
            .layer(
                    "????WGGGW????",
                    "??WG     GW??",
                    "?WM G   G MW?",
                    "?G G?????G G?",
                    "W  G?????G  W",
                    "G G???????G G",
                    "G G???????G G",
                    "G G???????G G",
                    "W  G?????G  W",
                    "?G G?????G G?",
                    "?WM G   G MW?",
                    "??WG     GW??",
                    "????WGGGW????"
            )
            .layer(
                    "????WWWWW????",
                    "??WW     WW??",
                    "?W  W   W  W?",
                    "?W W?????W W?",
                    "W  W?????W  W",
                    "W W???????W W",
                    "W W???????W W",
                    "W W???????W W",
                    "W  W?????W  W",
                    "?W W?????W W?",
                    "?W  W   W  W?",
                    "??WW     WW??",
                    "????WWWWW????"
            )
            .layer(
                    "????WWWWW????",
                    "??WWGGGGGWW??",
                    "?WGGWWWWWGGW?",
                    "?WGWW???WWGW?",
                    "WWGW?????WGWW",
                    "WGW???????WGW",
                    "WGW???????WGW",
                    "WGW???????WGW",
                    "WWGW?????WGWW",
                    "?WGWW???WWGW?",
                    "?WGGWWWWWGGW?",
                    "??WWGGGGGWW??",
                    "????WWWWW????"
            )
            .whereTiered('W', ParticleAcceleratorBlockEntity::isValidSolidWall, "Superconducting / Shielded / Draconic / Entropic Casing or Port")
            .where('G', ParticleAcceleratorBlockEntity::isValidWindowOrWall, "Shielded / Entropic Glass or Casing / Port")
            .where('M', state -> state.is(ERBlocks.ACCELERATOR_CORE.get()), "Superconducting Dipole Magnet Core")
            .where(' ', BlockState::isAir, "Air (Vacuum Beam Tunnel)")
            .build();

    private final ContainerData accelData = new ContainerData() {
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

    public ParticleAcceleratorBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.PARTICLE_ACCELERATOR.get(), pos, state, 2, 2, true, 2, 1, FLUID_CAPACITY, 4_000);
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

    @Override
    public String getMultiblockId() {
        return MULTIBLOCK_ID;
    }

    @Override
    public MultiblockPattern getPattern() {
        return PATTERN;
    }

    @Override
    protected RecipeType<ParticleAcceleratorRecipe> getRecipeType() {
        return ERRecipes.PARTICLE_ACCELERATOR_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.accelerator_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ParticleAcceleratorMenu(containerId, playerInventory, this, accelData);
    }
}
