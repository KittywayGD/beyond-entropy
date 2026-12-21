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
import net.neoforged.neoforge.fluids.FluidStack;

public final class PlasmaSynthesisRecipeBuilder {
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private FluidStack fluidInput = FluidStack.EMPTY;
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private int durationTicks = 200;
    private int energyPerTick = 2048;

    public static PlasmaSynthesisRecipeBuilder create() {
        return new PlasmaSynthesisRecipeBuilder();
    }

    public PlasmaSynthesisRecipeBuilder input(Ingredient ingredient, int count) {
        inputs.add(new IngredientWithCount(ingredient, count));
        return this;
    }

    public PlasmaSynthesisRecipeBuilder input(ItemLike item, int count) {
        return input(Ingredient.of(item), count);
    }

    public PlasmaSynthesisRecipeBuilder input(TagKey<Item> tag, int count) {
        return input(Ingredient.of(tag), count);
    }

    public PlasmaSynthesisRecipeBuilder fluidInput(FluidStack fluid) {
        this.fluidInput = fluid.copy();
        return this;
    }

    public PlasmaSynthesisRecipeBuilder output(ItemLike item, int count) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), 1.0F));
        return this;
    }

    public PlasmaSynthesisRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public PlasmaSynthesisRecipeBuilder energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public void save(RecipeOutput out, ResourceLocation id) {
        out.accept(
                id,
                new PlasmaSynthesisRecipe(List.copyOf(inputs), fluidInput, List.copyOf(outputs), durationTicks, energyPerTick),
                null
        );
    }
}
