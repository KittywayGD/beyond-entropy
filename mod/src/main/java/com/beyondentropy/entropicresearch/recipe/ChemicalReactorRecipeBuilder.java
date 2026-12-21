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

public final class ChemicalReactorRecipeBuilder {
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private FluidStack fluidInput = FluidStack.EMPTY;
    private FluidStack fluidOutput = FluidStack.EMPTY;
    private int durationTicks = 160;
    private int energyPerTick = 80;

    public static ChemicalReactorRecipeBuilder create() {
        return new ChemicalReactorRecipeBuilder();
    }

    public ChemicalReactorRecipeBuilder input(ItemLike item, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(item), count));
        return this;
    }

    public ChemicalReactorRecipeBuilder input(TagKey<Item> tag, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(tag), count));
        return this;
    }

    public ChemicalReactorRecipeBuilder fluidInput(Fluid fluid, int amountMb) {
        this.fluidInput = new FluidStack(fluid, amountMb);
        return this;
    }

    public ChemicalReactorRecipeBuilder output(ItemLike item, int count) {
        outputs.add(ChanceOutput.guaranteed(new ItemStack(item, count)));
        return this;
    }

    public ChemicalReactorRecipeBuilder output(ItemLike item, int count, float chance) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), chance));
        return this;
    }

    public ChemicalReactorRecipeBuilder fluidOutput(Fluid fluid, int amountMb) {
        this.fluidOutput = new FluidStack(fluid, amountMb);
        return this;
    }

    public ChemicalReactorRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public ChemicalReactorRecipeBuilder energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        ChemicalReactorRecipe recipe = new ChemicalReactorRecipe(
                inputs, fluidInput, outputs, fluidOutput, durationTicks, energyPerTick
        );
        output.accept(id, recipe, null);
    }
}
