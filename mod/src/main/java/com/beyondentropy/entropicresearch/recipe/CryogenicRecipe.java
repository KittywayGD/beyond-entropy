package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de la Centrale cryogénique multiblock 5x5x5 (Phase C, T5–T8) :
 * liquéfaction N2/He, boucle fermée de reliquéfaction, trempe d'alliages supraconducteurs.
 */
public final class CryogenicRecipe extends AbstractMultiblockItemFluidRecipe {
    public CryogenicRecipe(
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
        return ERRecipes.CRYOGENIC_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CRYOGENIC_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<CryogenicRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(CryogenicRecipe::new, 180, 1024));
        }
    }
}
