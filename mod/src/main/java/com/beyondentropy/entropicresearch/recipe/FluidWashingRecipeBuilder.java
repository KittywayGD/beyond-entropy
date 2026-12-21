package com.beyondentropy.entropicresearch.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public final class FluidWashingRecipeBuilder {
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private FluidStack fluid = FluidStack.EMPTY;
    private int durationTicks = 120;
    private int energyPerTick = 30;

    public static FluidWashingRecipeBuilder create() {
        return new FluidWashingRecipeBuilder();
    }

    public FluidWashingRecipeBuilder input(ItemLike item, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(item), count));
        return this;
    }

    public FluidWashingRecipeBuilder input(TagKey<Item> tag, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(tag), count));
        return this;
    }

    public FluidWashingRecipeBuilder fluid(Fluid fluid, int amountMb) {
        this.fluid = new FluidStack(fluid, amountMb);
        return this;
    }

    public FluidWashingRecipeBuilder output(ItemLike item, int count) {
        outputs.add(ChanceOutput.guaranteed(new ItemStack(item, count)));
        return this;
    }

    public FluidWashingRecipeBuilder output(ItemLike item, int count, float chance) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), chance));
        return this;
    }

    public FluidWashingRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public FluidWashingRecipeBuilder energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        FluidWashingRecipe recipe = new FluidWashingRecipe(inputs, fluid, outputs, durationTicks, energyPerTick);
        output.accept(id, recipe, null);
    }
}
