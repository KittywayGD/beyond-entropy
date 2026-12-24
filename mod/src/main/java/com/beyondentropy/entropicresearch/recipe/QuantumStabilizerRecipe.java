package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette du Stabilisateur quantique multiblock 7x5x7 (Phase D, T10–T11).
 */
public final class QuantumStabilizerRecipe extends AbstractMultiblockItemFluidRecipe {
    public QuantumStabilizerRecipe(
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
        return ERRecipes.QUANTUM_STABILIZER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.QUANTUM_STABILIZER_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<QuantumStabilizerRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(QuantumStabilizerRecipe::new, 320, 458752));
        }
    }
}
