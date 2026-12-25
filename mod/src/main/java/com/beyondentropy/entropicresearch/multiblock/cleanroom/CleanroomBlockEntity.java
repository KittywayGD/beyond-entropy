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

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "WWWWW",
                    "WWWWW",
                    "WWWWW",
                    "WWWWW",
                    "WWWWW"
            )
            .layer(
                    "WWCWW",
                    "G   G",
                    "G   G",
                    "G   G",
                    "WWWWW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G   G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WWWWW",
                    "WGGGW",
                    "WGGGW",
                    "WGGGW",
                    "WWWWW"
            )
            .whereTiered('W', CleanroomBlockEntity::isValidSolidWall, "Cleanroom Casing / Port")
            .where('G', CleanroomBlockEntity::isValidWindowOrWall, "Cleanroom Glass / Casing / Port")
            .where(' ', BlockState::isAir, "Air (Sterile Interior)")
            .build();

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

    @Override
    public String getMultiblockId() {
        return MULTIBLOCK_ID;
    }

    @Override
    public MultiblockPattern getPattern() {
        return PATTERN;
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
