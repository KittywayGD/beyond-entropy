package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class BlastFurnaceRecipeBuilder {
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private int durationTicks = 160;
    private int minTemperature = 900;
    private StructuralTier minTier = StructuralTier.NONE;

    public static BlastFurnaceRecipeBuilder create() {
        return new BlastFurnaceRecipeBuilder();
    }

    public BlastFurnaceRecipeBuilder input(TagKey<Item> tag, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(tag), count));
        return this;
    }

    public BlastFurnaceRecipeBuilder input(ItemLike item, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(item), count));
        return this;
    }

    public BlastFurnaceRecipeBuilder output(ItemLike item, int count) {
        outputs.add(ChanceOutput.guaranteed(new ItemStack(item, count)));
        return this;
    }

    public BlastFurnaceRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public BlastFurnaceRecipeBuilder minTemperature(int celsius) {
        this.minTemperature = celsius;
        return this;
    }

    public BlastFurnaceRecipeBuilder minTier(StructuralTier tier) {
        this.minTier = tier;
        return this;
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        BlastFurnaceRecipe recipe = new BlastFurnaceRecipe(inputs, outputs, durationTicks, minTemperature, minTier);
        output.accept(id, recipe, null);
    }
}
