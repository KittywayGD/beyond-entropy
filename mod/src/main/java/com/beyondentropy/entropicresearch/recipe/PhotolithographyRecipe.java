package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de l'Unité de photolithographie multiblock 5x4x5 (Phase B, T4–T10) :
 * 1..2 entrées items + 1..2 fluides (photorésist / acide / caloporteur) + photomasque non consommé
 * -> 1..2 sorties items + fluide recyclé optionnel + grade structurel (T5 / T7 / T11).
 */
public final class PhotolithographyRecipe extends AbstractMultiblockItemFluidRecipe {
    public PhotolithographyRecipe(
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
        return ERRecipes.PHOTOLITHOGRAPHY_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.PHOTOLITHOGRAPHY_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<PhotolithographyRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(PhotolithographyRecipe::new, 200, 512));
        }
    }
}
