package com.beyondentropy.entropicresearch.machine.press;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.recipe.MechanicalPressRecipe;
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

public final class MechanicalPressBlockEntity extends AbstractMachineBlockEntity<MechanicalPressRecipe> {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int ENERGY_CAPACITY = 64_000;
    public static final int MAX_ENERGY_RECEIVE = 4_096;

    public MechanicalPressBlockEntity(BlockPos pos, BlockState state) {
        super(
                ERBlockEntities.MECHANICAL_PRESS.get(),
                pos,
                state,
                1,
                1,
                ENERGY_CAPACITY,
                MAX_ENERGY_RECEIVE
        );
    }

    @Override
    protected RecipeType<MechanicalPressRecipe> getRecipeType() {
        return ERRecipes.MECHANICAL_PRESS_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.mechanical_press");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MechanicalPressMenu(containerId, playerInventory, this, this.containerData);
    }
}
