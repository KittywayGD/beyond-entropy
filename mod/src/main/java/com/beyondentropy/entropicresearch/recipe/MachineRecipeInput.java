package com.beyondentropy.entropicresearch.recipe;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public final class MachineRecipeInput implements RecipeInput {
    private final List<ItemStack> inputs;

    public MachineRecipeInput(List<ItemStack> inputs) {
        this.inputs = List.copyOf(inputs);
    }

    @Override
    public ItemStack getItem(int index) {
        return inputs.get(index);
    }

    @Override
    public int size() {
        return inputs.size();
    }
}
