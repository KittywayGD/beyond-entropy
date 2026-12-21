package com.beyondentropy.entropicresearch.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public final class DistillationRecipeBuilder {
    private FluidStack fluidInput = FluidStack.EMPTY;
    private final List<FluidStack> fluidOutputs = new ArrayList<>();
    private final List<ChanceOutput> itemOutputs = new ArrayList<>();
    private int durationTicks = 160;
    private int energyPerTick = 160;

    public static DistillationRecipeBuilder create() {
        return new DistillationRecipeBuilder();
    }

    public DistillationRecipeBuilder fluidInput(Fluid fluid, int amountMb) {
        this.fluidInput = new FluidStack(fluid, amountMb);
        return this;
    }

    public DistillationRecipeBuilder fluidOutput(Fluid fluid, int amountMb) {
        this.fluidOutputs.add(new FluidStack(fluid, amountMb));
        return this;
    }

    public DistillationRecipeBuilder itemOutput(ItemLike item, int count) {
        this.itemOutputs.add(ChanceOutput.guaranteed(new ItemStack(item, count)));
        return this;
    }

    public DistillationRecipeBuilder itemOutput(ItemLike item, int count, float chance) {
        this.itemOutputs.add(new ChanceOutput(new ItemStack(item, count), chance));
        return this;
    }

    public DistillationRecipeBuilder duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public DistillationRecipeBuilder energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        DistillationRecipe recipe = new DistillationRecipe(
                fluidInput, fluidOutputs, itemOutputs, durationTicks, energyPerTick
        );
        output.accept(id, recipe, null);
    }
}
