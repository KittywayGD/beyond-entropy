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

public final class CleanroomRecipeBuilder {
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private FluidStack fluidInput = FluidStack.EMPTY;
    private int durationTicks = 200;
    private int energyPerTick = 240;

    public static CleanroomRecipeBuilder create() {
        return new CleanroomRecipeBuilder();
    }

    public CleanroomRecipeBuilder input(ItemLike item, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(item), count));
        return this;
    }

    public CleanroomRecipeBuilder input(TagKey<Item> tag, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(tag), count));
        return this;
    }

    public CleanroomRecipeBuilder fluidInput(Fluid fluid, int amountMb) {
        this.fluidInput = new FluidStack(fluid, amountMb);
        return this;
    }

    public CleanroomRecipeBuilder output(ItemLike item, int count) {
        outputs.add(ChanceOutput.guaranteed(new ItemStack(item, count)));
        return this;
    }

    public CleanroomRecipeBuilder output(ItemLike item, int count, float chance) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), chance));
        return this;
    }

    public CleanroomRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public CleanroomRecipeBuilder energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        CleanroomRecipe recipe = new CleanroomRecipe(inputs, fluidInput, outputs, durationTicks, energyPerTick);
        output.accept(id, recipe, null);
    }
}
