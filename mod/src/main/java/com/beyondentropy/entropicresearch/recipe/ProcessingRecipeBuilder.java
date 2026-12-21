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

public final class ProcessingRecipeBuilder<T extends AbstractProcessingRecipe> {
    private final ProcessingRecipeSerializer.Factory<T> factory;
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private int durationTicks = 100;
    private int energyPerTick = 20;

    private ProcessingRecipeBuilder(ProcessingRecipeSerializer.Factory<T> factory) {
        this.factory = factory;
    }

    public static ProcessingRecipeBuilder<MechanicalPressRecipe> mechanicalPress() {
        return new ProcessingRecipeBuilder<>(MechanicalPressRecipe::new);
    }

    public static ProcessingRecipeBuilder<CrusherRecipe> crusher() {
        return new ProcessingRecipeBuilder<>(CrusherRecipe::new);
    }

    public static ProcessingRecipeBuilder<CircuitAssemblerRecipe> circuitAssembler() {
        return new ProcessingRecipeBuilder<>(CircuitAssemblerRecipe::new);
    }

    public static ProcessingRecipeBuilder<DnaSequencingRecipe> dnaSequencer() {
        return new ProcessingRecipeBuilder<>(DnaSequencingRecipe::new);
    }

    public ProcessingRecipeBuilder<T> input(Ingredient ingredient, int count) {
        inputs.add(new IngredientWithCount(ingredient, count));
        return this;
    }

    public ProcessingRecipeBuilder<T> input(TagKey<Item> tag, int count) {
        return input(Ingredient.of(tag), count);
    }

    public ProcessingRecipeBuilder<T> input(ItemLike item, int count) {
        return input(Ingredient.of(item), count);
    }

    public ProcessingRecipeBuilder<T> output(ItemLike item, int count) {
        outputs.add(ChanceOutput.guaranteed(new ItemStack(item, count)));
        return this;
    }

    public ProcessingRecipeBuilder<T> output(ItemLike item, int count, float chance) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), chance));
        return this;
    }

    public ProcessingRecipeBuilder<T> duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public ProcessingRecipeBuilder<T> energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        T recipe = factory.create(inputs, outputs, durationTicks, energyPerTick);
        recipeOutput.accept(id, recipe, null);
    }
}
