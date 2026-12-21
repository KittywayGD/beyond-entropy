package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Recette d'Assembleur de circuits (T2 -> T4) : jusqu'à 2 entrées -> sortie électronique/mécanique.
 */
public final class CircuitAssemblerRecipe extends AbstractProcessingRecipe {
    public CircuitAssemblerRecipe(
            List<IngredientWithCount> inputs,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        super(inputs, outputs, durationTicks, energyPerTick);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.CIRCUIT_ASSEMBLER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CIRCUIT_ASSEMBLER_TYPE.get();
    }
}
