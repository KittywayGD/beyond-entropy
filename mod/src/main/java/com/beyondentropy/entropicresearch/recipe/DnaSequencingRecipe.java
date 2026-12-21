package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Recette du Séquenceur ADN T3-T8 (RES-03 / BIO-03) : 2 entrées -> 1-2 sorties (enzymes, cultures, brins génomiques).
 */
public final class DnaSequencingRecipe extends AbstractProcessingRecipe {
    public DnaSequencingRecipe(
            List<IngredientWithCount> inputs,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        super(inputs, outputs, durationTicks, energyPerTick);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.DNA_SEQUENCING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.DNA_SEQUENCING_TYPE.get();
    }
}
