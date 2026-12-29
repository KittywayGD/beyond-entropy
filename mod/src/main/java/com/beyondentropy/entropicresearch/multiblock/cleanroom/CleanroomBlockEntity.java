package com.beyondentropy.entropicresearch.multiblock.cleanroom;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.recipe.CleanroomRecipe;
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
 * Contrôleur de la Salle blanche multiblock 5x4x5 T4 (Silicon Dreams — MICRO-03..MICRO-11).
 * Compatible Ports universels ET Pattern Provider AE2 collé directement sur le Contrôleur.
 */
public final class CleanroomBlockEntity extends AbstractMultiblockProcessingBlockEntity<CleanroomRecipe> {
    public static final String MULTIBLOCK_ID = "cleanroom";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT_0 = 2;
    public static final int OUTPUT_SLOT_1 = 3;
    public static final int SLOT_COUNT = 4;
    public static final int FLUID_CAPACITY = 16_000;

    /** Ancien pattern 5x4x5 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "WWWWW", "WWWWW", "WWWWW", "WWWWW")
            .layer("WWCWW", "G   G", "G   G", "G   G", "WWWWW")
            .layer("WGGGW", "G   G", "G   G", "G   G", "WGGGW")
            .layer("WWWWW", "WGGGW", "WGGGW", "WGGGW", "WWWWW")
            .whereTiered('W', CleanroomBlockEntity::isValidSolidWall, "Cleanroom Casing / Port")
            .where('G', CleanroomBlockEntity::isValidWindowOrWall, "Cleanroom Glass / Casing / Port")
            .where(' ', BlockState::isAir, "Air (Sterile Interior)")
            .build();

    /**
     * Laboratoire stérile horizontal 9x4x7 (T4 — Overhaul P2) :
     * - Vestibule / sas technique frontal (x=3..5, z=0..1) donnant accès au contrôleur (4, 1, 0) depuis l'extérieur
     * - Grande salle horizontale (x=0..8, z=1..6, y=0..3) avec plancher quartz, plafond de filtration HEPA & baies vitrées
     * - Deux postes de fabrication internes (2, 1, 4) et (6, 1, 4) visibles à travers les baies
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Plancher technique (y=0) : salle principale (x=0..8, z=1..6) + vestibule avant (x=3..5, z=0)
        b.fill(0, 0, 1, 8, 0, 6, 'W');
        b.fill(1, 0, 2, 7, 0, 5, 'F'); // Sol quartz stérile
        b.fill(3, 0, 0, 5, 0, 0, 'W');

        // 2. Murs & grandes baies d'observation panoramiques (y=1..2)
        b.hollowBox(0, 1, 1, 8, 3, 6, 'W', '?');
        // Façades vitrées avant, arrière et latérales (y=1..2)
        b.fill(1, 1, 1, 2, 2, 1, 'G');
        b.fill(6, 1, 1, 7, 2, 1, 'G');
        b.fill(1, 1, 6, 7, 2, 6, 'G');
        b.fill(0, 2, 2, 0, 2, 5, 'G');
        b.fill(8, 2, 2, 8, 2, 5, 'G');

        // Vestibule avant avec contrôleur (4, 1, 0) et panneau de service
        b.fill(3, 1, 0, 5, 2, 0, 'W');
        b.set(4, 2, 0, 'G');
        b.fill(3, 3, 0, 5, 3, 0, 'W');
        b.controller(4, 1, 0);

        // 3. Plafond de filtration HEPA avec grilles lumineuses (y=3)
        b.fill(1, 3, 2, 7, 3, 5, 'G');
        b.set(2, 3, 4, 'L');
        b.set(4, 3, 3, 'L');
        b.set(6, 3, 4, 'L');

        // 4. Deux postes de travail stériles internes (y=1)
        b.set(2, 1, 4, 'F');
        b.set(6, 1, 4, 'F');
        b.anchor("center", 4.0, 2.0, 3.5);
        b.anchor("station", 2.0, 2.0, 4.0);
        b.anchor("station", 6.0, 2.0, 4.0);

        return b
                .whereTiered('W', CleanroomBlockEntity::isValidSolidWall, "Cleanroom Casing / Port")
                .where('G', CleanroomBlockEntity::isValidWindowOrWall, "Cleanroom Glass / Casing / Port")
                .where('F', CleanroomBlockEntity::isValidSterileFloor, "Smooth Quartz / Cleanroom Casing")
                .where('L', CleanroomBlockEntity::isValidFilterLight, "Sea Lantern / Cleanroom Glass")
                .build();
    }

    public CleanroomBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.CLEANROOM.get(), pos, state, 2, 2, false, 1, 0, FLUID_CAPACITY, 2_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.CLEANROOM_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.CLEANROOM_GLASS.get()) || isValidSolidWall(state);
    }

    public static boolean isValidSterileFloor(BlockState state) {
        return state.is(Blocks.SMOOTH_QUARTZ)
                || state.is(Blocks.QUARTZ_BLOCK)
                || isValidSolidWall(state);
    }

    public static boolean isValidFilterLight(BlockState state) {
        return state.is(Blocks.SEA_LANTERN)
                || isValidWindowOrWall(state);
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
    protected RecipeType<CleanroomRecipe> getRecipeType() {
        return ERRecipes.CLEANROOM_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.cleanroom_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CleanroomMenu(containerId, playerInventory, this, containerData);
    }
}
