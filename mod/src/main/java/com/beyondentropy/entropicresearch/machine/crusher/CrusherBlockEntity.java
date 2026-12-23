package com.beyondentropy.entropicresearch.machine.crusher;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.recipe.CrusherRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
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
 * Broyeur T0-T1 : 1 entrée, 2 sorties (poussière principale + sous-produit probabiliste).
 */
public final class CrusherBlockEntity extends AbstractMachineBlockEntity<CrusherRecipe> {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT_PRIMARY = 1;
    public static final int OUTPUT_SLOT_SECONDARY = 2;
    public static final int ENERGY_CAPACITY = 64_000;
    public static final int MAX_ENERGY_RECEIVE = 4_096;

    public CrusherBlockEntity(BlockPos pos, BlockState state) {
        super(
                ERBlockEntities.CRUSHER.get(),
                pos,
                state,
                1,
                2,
                ENERGY_CAPACITY,
                MAX_ENERGY_RECEIVE
        );
    }

    @Override
    protected RecipeType<CrusherRecipe> getRecipeType() {
        return ERRecipes.CRUSHER_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.crusher");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CrusherMenu(containerId, playerInventory, this, this.containerData);
    }
}
