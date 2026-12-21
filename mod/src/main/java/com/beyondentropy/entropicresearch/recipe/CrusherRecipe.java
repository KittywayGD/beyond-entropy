package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class CrusherRecipe extends AbstractProcessingRecipe {
    public CrusherRecipe(
            List<IngredientWithCount> inputs,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        super(inputs, outputs, durationTicks, energyPerTick);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.CRUSHER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CRUSHER_TYPE.get();
    }
}
