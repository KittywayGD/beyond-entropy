package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de la Forge de matière exotique multiblock 5x5x5 (Phase D, T8–T9).
 */
public final class ExoticForgeRecipe extends AbstractMultiblockItemFluidRecipe {
    public ExoticForgeRecipe(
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
        return ERRecipes.EXOTIC_FORGE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.EXOTIC_FORGE_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<ExoticForgeRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(ExoticForgeRecipe::new, 240, 196608));
        }
    }
}
