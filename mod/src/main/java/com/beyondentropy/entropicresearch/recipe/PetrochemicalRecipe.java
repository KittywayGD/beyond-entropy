package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette du Complexe pétrochimique multiblock 5x5x5 (Phase B, T3–T5) :
 * 0..2 entrées items + 1..2 fluides d'entrée + catalyseur dédié (Lit / Membrane catalytique)
 * -> 0..2 sorties items + 1..2 fluides de sortie + grade structurel minimal.
 */
public final class PetrochemicalRecipe extends AbstractMultiblockItemFluidRecipe {
    public PetrochemicalRecipe(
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
        return ERRecipes.PETROCHEMICAL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.PETROCHEMICAL_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<PetrochemicalRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(PetrochemicalRecipe::new, 180, 320));
        }
    }
}
