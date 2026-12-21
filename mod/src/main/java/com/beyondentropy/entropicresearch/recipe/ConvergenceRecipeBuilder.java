package com.beyondentropy.entropicresearch.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

public final class ConvergenceRecipeBuilder {
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private FluidStack fluidInput = FluidStack.EMPTY;
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private int durationTicks = 240;
    private int energyPerTick = 512;

    public static ConvergenceRecipeBuilder convergence() {
        return new ConvergenceRecipeBuilder();
    }

    public ConvergenceRecipeBuilder input(Ingredient ingredient, int count) {
        inputs.add(new IngredientWithCount(ingredient, count));
        return this;
    }

    public ConvergenceRecipeBuilder input(ItemLike item, int count) {
        return input(Ingredient.of(item), count);
    }

    public ConvergenceRecipeBuilder fluidInput(FluidStack fluid) {
        this.fluidInput = fluid.copy();
        return this;
    }

    public ConvergenceRecipeBuilder output(ItemLike item, int count) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), 1.0F));
        return this;
    }

    public ConvergenceRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public ConvergenceRecipeBuilder energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        recipeOutput.accept(
                id,
                new ConvergenceRecipe(List.copyOf(inputs), fluidInput, List.copyOf(outputs), durationTicks, energyPerTick),
                null
        );
    }
}
