package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de la Chambre de convergence arcanique multiblock 5x5x5 T5 (ARCANA).
 */
public final class ConvergenceRecipe extends AbstractMultiblockItemFluidRecipe {
    public ConvergenceRecipe(
            List<IngredientWithCount> inputs,
            FluidStack fluidInput,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        this(inputs, fluidInput.isEmpty() ? List.of() : List.of(fluidInput), List.of(), outputs,
                Optional.empty(), durationTicks, energyPerTick, StructuralTier.NONE);
    }

    public ConvergenceRecipe(
            List<IngredientWithCount> inputs,
            List<FluidStack> fluidInputs,
            List<FluidStack> fluidOutputs,
            List<ChanceOutput> outputs,
            Optional<CatalystRequirement> catalyst,
            int durationTicks,
            int energyPerTick,
            StructuralTier minTier
    ) {
        super(inputs, fluidInputs, fluidOutputs, outputs, catalyst, durationTicks, energyPerTick, minTier);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.CONVERGENCE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CONVERGENCE_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<ConvergenceRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(ConvergenceRecipe::new, 240, 512));
        }
    }
}
