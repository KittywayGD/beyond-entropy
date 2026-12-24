package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de l'Inverseur d'Entropie 7x7x7 (T12 — Beyond Entropy).
 */
public final class EntropyReversalRecipe extends AbstractMultiblockItemFluidRecipe {
    public EntropyReversalRecipe(
            List<IngredientWithCount> inputs,
            FluidStack fluidInput,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        this(inputs, fluidInput.isEmpty() ? List.of() : List.of(fluidInput), List.of(), outputs,
                Optional.empty(), durationTicks, energyPerTick, StructuralTier.NONE);
    }

    public EntropyReversalRecipe(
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
        return ERRecipes.ENTROPY_REVERSAL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.ENTROPY_REVERSAL_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<EntropyReversalRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(EntropyReversalRecipe::new, 400, 16384));
        }
    }
}
