package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette du Bioréacteur technomagique multiblock 5x5x5 (Phase C, T6–T7) :
 * convergence Productive Bees / ADN / Botania / Ars Nouveau avec matrice génétique réutilisable.
 */
public final class BioreactorRecipe extends AbstractMultiblockItemFluidRecipe {
    public BioreactorRecipe(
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
        return ERRecipes.BIOREACTOR_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.BIOREACTOR_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<BioreactorRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(BioreactorRecipe::new, 200, 2048));
        }
    }
}
