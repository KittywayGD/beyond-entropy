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
import net.minecraft.world.level.block.Blocks;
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
    public static final int CATALYST_SLOT_COUNT = DEFAULT_CATALYST_SLOTS;
    public static final int SLOT_COUNT = 4 + CATALYST_SLOT_COUNT;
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

    /** Ancien pattern 13x5x13 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("????WWWWW????", "??WWWWWWWWW??", "?WWWWWWWWWWW?", "?WWWW???WWWW?", "WWWW?????WWWW", "WWW???????WWW", "WWW???????WWW", "WWW???????WWW", "WWWW?????WWWW", "?WWWW???WWWW?", "?WWWWWWWWWWW?", "??WWWWWWWWW??", "????WWWWW????")
            .layer("????WWCWW????", "??WW     WW??", "?W  W   W  W?", "?W W?????W W?", "W  W?????W  W", "W W???????W W", "W W???????W W", "W W???????W W", "W  W?????W  W", "?W W?????W W?", "?W  W   W  W?", "??WW     WW??", "????WWWWW????")
            .layer("????WGGGW????", "??WG     GW??", "?WM G   G MW?", "?G G?????G G?", "W  G?????G  W", "G G???????G G", "G G???????G G", "G G???????G G", "W  G?????G  W", "?G G?????G G?", "?WM G   G MW?", "??WG     GW??", "????WGGGW????")
            .layer("????WWWWW????", "??WW     WW??", "?W  W   W  W?", "?W W?????W W?", "W  W?????W  W", "W W???????W W", "W W???????W W", "W W???????W W", "W  W?????W  W", "?W W?????W W?", "?W  W   W  W?", "??WW     WW??", "????WWWWW????")
            .layer("????WWWWW????", "??WWGGGGGWW??", "?WGGWWWWWGGW?", "?WGWW???WWGW?", "WWGW?????WGWW", "WGW???????WGW", "WGW???????WGW", "WGW???????WGW", "WWGW?????WGWW", "?WGWW???WWGW?", "?WGGWWWWWGGW?", "??WWGGGGGWW??", "????WWWWW????")
            .whereTiered('W', ParticleAcceleratorBlockEntity::isValidSolidWall, "Superconducting / Shielded / Draconic / Entropic Casing or Port")
            .where('G', ParticleAcceleratorBlockEntity::isValidWindowOrWall, "Shielded / Entropic Glass or Casing / Port")
            .where('M', state -> state.is(ERBlocks.ACCELERATOR_CORE.get()), "Superconducting Dipole Magnet Core")
            .where(' ', BlockState::isAir, "Air (Vacuum Beam Tunnel)")
            .build();

    /**
     * Synchrotron 31x7x31 à cour centrale libre (T7-T8 — Overhaul P1, 100 % ancré au sol) :
     * - Anneau supraconducteur creux reposant sur une fondation circulaire continue au sol (y=0)
     * - Cour intérieure ~20x20 100 % libre d'utilisation
     * - 8 stations magnétiques à colliers complets (dont 4 Accelerator Cores aux 4 secteurs diagonaux)
     * - Hall d'injection linéaire fermé à l'avant (z=0..4) avec contrôleur (15, 1, 0) et ports regroupés
     * - Laboratoire / détecteur de collision surélevé à l'arrière (z=26..30, hauteur 7 blocs)
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Fondation circulaire continue au sol (y=0) + anneau synchrotron creux (rayon 11..14.4, cour centrale libre)
        b.ringXZ(15, 0, 15, 11.0, 14.4, 'D');
        b.ringXZ(15, 1, 15, 11.0, 14.4, 'W');
        b.ringXZ(15, 4, 15, 11.0, 14.4, 'W');
        // Parois vitrées extérieure et intérieure continues (épaisseur >= 1.1 pour continuité 6-voisins)
        b.ringXZ(15, 2, 15, 13.3, 14.4, 'G');
        b.ringXZ(15, 3, 15, 13.3, 14.4, 'G');
        b.ringXZ(15, 2, 15, 11.0, 12.1, 'G');
        b.ringXZ(15, 3, 15, 11.0, 12.1, 'G');

        // 2. 8 Stations magnétiques (socles renforcés y=0 + colliers magnétiques y=1..5 + 4 Accelerator Cores)
        for (int i = 0; i < 8; i++) {
            double ang = (Math.PI * 2.0 * i) / 8.0;
            int sx = 15 + (int) Math.round(Math.cos(ang) * 12.5);
            int sz = 15 + (int) Math.round(Math.sin(ang) * 12.5);
            b.fill(sx - 1, 0, sz - 1, sx + 1, 0, sz + 1, 'D');
            b.set(sx, 5, sz, 'A');
            if (i % 2 == 1) {
                // 4 stations diagonales : colonne centrale avec Dipole Magnet Core (M) pleinement connectée
                b.set(sx, 1, sz, 'W');
                b.set(sx, 2, sz, 'M');
                b.set(sx, 3, sz, 'W');
                b.set(sx, 4, sz, 'A');
            } else {
                // 4 stations cardinales : bobines de focalisation cuivre/supraconducteur
                b.set(sx, 1, sz, 'W');
                b.set(sx, 2, sz, 'A');
                b.set(sx, 3, sz, 'A');
                b.set(sx, 4, sz, 'W');
            }
            b.anchor("magnet", sx, 2.5, sz);
        }

        // Bornes extérieures de l'enveloppe 31x7x31 aux points Ouest/Est (x=0..1 et x=29..30)
        b.fill(0, 0, 14, 1, 4, 16, 'W');
        b.set(0, 2, 15, 'A'); b.set(0, 3, 15, 'G');
        b.fill(29, 0, 14, 30, 4, 16, 'W');
        b.set(30, 2, 15, 'A'); b.set(30, 3, 15, 'G');

        // 3. Hall d'injecteur linéaire à l'avant (x=11..19, z=0..4, y=0..5) avec contrôleur en (15, 1, 0)
        b.fill(11, 0, 0, 19, 0, 4, 'D');
        b.fill(12, 1, 0, 18, 1, 3, 'W');
        b.fill(12, 2, 0, 18, 3, 0, 'G');
        b.pillar(12, 2, 3, 0, 'W'); b.pillar(18, 2, 3, 0, 'W');
        b.pillar(12, 2, 3, 1, 'W'); b.pillar(18, 2, 3, 1, 'W');
        b.fill(12, 4, 0, 18, 4, 3, 'W');
        b.set(15, 5, 1, 'A'); b.set(15, 5, 2, 'A');
        b.controller(15, 1, 0);
        b.anchor("injector", 15.0, 2.5, 2.0);

        // 4. Chambre / Détecteur de collision surélevé à l'arrière (x=11..19, z=26..30, y=0..6)
        b.fill(11, 0, 26, 19, 0, 30, 'D');
        b.fill(12, 1, 27, 18, 1, 30, 'W');
        b.pillar(12, 2, 4, 28, 'W'); b.pillar(18, 2, 4, 28, 'W');
        b.pillar(12, 2, 4, 29, 'W'); b.pillar(18, 2, 4, 29, 'W');
        b.pillar(12, 2, 4, 30, 'W'); b.pillar(18, 2, 4, 30, 'W');
        b.fill(13, 2, 30, 17, 4, 30, 'G');
        b.fill(12, 5, 27, 18, 5, 30, 'W');
        b.fill(13, 6, 28, 17, 6, 29, 'G');
        b.set(15, 6, 28, 'A'); b.set(15, 6, 29, 'A');
        b.anchor("collision", 15.0, 3.0, 28.0);
        b.anchor("center", 15.0, 2.5, 15.0);

        return b
                .whereTiered('W', ParticleAcceleratorBlockEntity::isValidSolidWall, "Superconducting / Shielded / Draconic / Entropic Casing or Port")
                .where('G', ParticleAcceleratorBlockEntity::isValidWindowOrWall, "Shielded / Entropic Glass or Casing / Port")
                .where('D', ParticleAcceleratorBlockEntity::isValidSupportBlock, "Polished Deepslate / Superconducting Casing")
                .where('A', ParticleAcceleratorBlockEntity::isValidCoilAccent, "Copper Block / Sea Lantern / Superconducting Casing")
                .where('M', state -> state.is(ERBlocks.ACCELERATOR_CORE.get()), "Superconducting Dipole Magnet Core")
                .build();
    }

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

    public static boolean isValidSupportBlock(BlockState state) {
        return state.is(Blocks.POLISHED_DEEPSLATE)
                || state.is(Blocks.IRON_BLOCK)
                || isValidSolidWall(state);
    }

    public static boolean isValidCoilAccent(BlockState state) {
        return MultiblockPattern.isAnyCopperBlock(state)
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
