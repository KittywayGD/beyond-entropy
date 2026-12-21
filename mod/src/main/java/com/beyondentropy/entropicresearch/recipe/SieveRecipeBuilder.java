package com.beyondentropy.entropicresearch.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class SieveRecipeBuilder {
    private final Ingredient input;
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private int durationTicks = 20;
    private int energyPerTick = 20;

    private SieveRecipeBuilder(Ingredient input) {
        this.input = input;
    }

    public static SieveRecipeBuilder of(ItemLike input) {
        return new SieveRecipeBuilder(Ingredient.of(input));
    }

    public SieveRecipeBuilder drop(ItemLike item, int count, float chance) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), chance));
        return this;
    }

    public SieveRecipeBuilder drop(ItemLike item, float chance) {
        return drop(item, 1, chance);
    }

    public SieveRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public SieveRecipeBuilder energyPerTick(int fe) {
        this.energyPerTick = fe;
        return this;
    }

    public void save(RecipeOutput out, ResourceLocation id) {
        out.accept(id, new SieveRecipe(input, List.copyOf(outputs), durationTicks, energyPerTick), null);
    }
}
