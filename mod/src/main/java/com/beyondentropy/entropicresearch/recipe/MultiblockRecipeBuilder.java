package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Builder générique pour les recettes multiblocks Phase B+ (multi-items, multi-fluides, catalyseur, grade structurel).
 */
public final class MultiblockRecipeBuilder<T extends AbstractMultiblockItemFluidRecipe> {
    private final AbstractMultiblockItemFluidRecipe.GenericSerializer.Factory<T> factory;
    private final List<IngredientWithCount> inputs = new ArrayList<>();
    private final List<FluidStack> fluidInputs = new ArrayList<>();
    private final List<FluidStack> fluidOutputs = new ArrayList<>();
    private final List<ChanceOutput> outputs = new ArrayList<>();
    private Optional<CatalystRequirement> catalyst = Optional.empty();
    private int durationTicks = 200;
    private int energyPerTick = 320;
    private StructuralTier minTier = StructuralTier.NONE;

    private MultiblockRecipeBuilder(AbstractMultiblockItemFluidRecipe.GenericSerializer.Factory<T> factory) {
        this.factory = factory;
    }

    public static MultiblockRecipeBuilder<PetrochemicalRecipe> petrochemical() {
        return new MultiblockRecipeBuilder<>(PetrochemicalRecipe::new);
    }

    public static MultiblockRecipeBuilder<PhotolithographyRecipe> photolithography() {
        return new MultiblockRecipeBuilder<>(PhotolithographyRecipe::new);
    }

    public static MultiblockRecipeBuilder<CleanroomRecipe> cleanroom() {
        return new MultiblockRecipeBuilder<>(CleanroomRecipe::new);
    }

    public static MultiblockRecipeBuilder<CryogenicRecipe> cryogenic() {
        return new MultiblockRecipeBuilder<>(CryogenicRecipe::new);
    }

    public static MultiblockRecipeBuilder<BioreactorRecipe> bioreactor() {
        return new MultiblockRecipeBuilder<>(BioreactorRecipe::new);
    }

    public static MultiblockRecipeBuilder<ParticleAcceleratorRecipe> particleAccelerator() {
        return new MultiblockRecipeBuilder<>(ParticleAcceleratorRecipe::new);
    }

    public static MultiblockRecipeBuilder<ExoticForgeRecipe> exoticForge() {
        return new MultiblockRecipeBuilder<>(ExoticForgeRecipe::new);
    }

    public static MultiblockRecipeBuilder<QuantumStabilizerRecipe> quantumStabilizer() {
        return new MultiblockRecipeBuilder<>(QuantumStabilizerRecipe::new);
    }

    public MultiblockRecipeBuilder<T> input(ItemLike item, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(item), count));
        return this;
    }

    public MultiblockRecipeBuilder<T> input(TagKey<Item> tag, int count) {
        inputs.add(new IngredientWithCount(Ingredient.of(tag), count));
        return this;
    }

    public MultiblockRecipeBuilder<T> fluidInput(Fluid fluid, int amountMb) {
        fluidInputs.add(new FluidStack(fluid, amountMb));
        return this;
    }

    public MultiblockRecipeBuilder<T> fluidOutput(Fluid fluid, int amountMb) {
        fluidOutputs.add(new FluidStack(fluid, amountMb));
        return this;
    }

    public MultiblockRecipeBuilder<T> output(ItemLike item, int count) {
        outputs.add(ChanceOutput.guaranteed(new ItemStack(item, count)));
        return this;
    }

    public MultiblockRecipeBuilder<T> output(ItemLike item, int count, float chance) {
        outputs.add(new ChanceOutput(new ItemStack(item, count), chance));
        return this;
    }

    public MultiblockRecipeBuilder<T> catalyst(ItemLike item) {
        this.catalyst = Optional.of(CatalystRequirement.nonConsumed(Ingredient.of(item)));
        return this;
    }

    public MultiblockRecipeBuilder<T> durableCatalyst(ItemLike item, int durabilityCost) {
        this.catalyst = Optional.of(CatalystRequirement.durable(Ingredient.of(item), durabilityCost));
        return this;
    }

    public MultiblockRecipeBuilder<T> duration(int ticks) {
        this.durationTicks = ticks;
        return this;
    }

    public MultiblockRecipeBuilder<T> energyPerTick(int fePerTick) {
        this.energyPerTick = fePerTick;
        return this;
    }

    public MultiblockRecipeBuilder<T> minTier(StructuralTier tier) {
        this.minTier = tier;
        return this;
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        T recipe = factory.create(
                inputs, fluidInputs, fluidOutputs, outputs, catalyst, durationTicks, energyPerTick, minTier
        );
        output.accept(id, recipe, null);
    }
}
