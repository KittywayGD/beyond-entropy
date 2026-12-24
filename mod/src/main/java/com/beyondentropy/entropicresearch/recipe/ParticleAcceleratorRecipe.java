package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de l'Accélérateur de particules toroïdal 7x3x7 (Phase C, T7–T8+) :
 * collisions isotopiques haute énergie refroidies à l'azote/hélium liquide avec recyclage de gaz N2.
 */
public final class ParticleAcceleratorRecipe extends AbstractMultiblockItemFluidRecipe {
    public ParticleAcceleratorRecipe(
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
        return ERRecipes.PARTICLE_ACCELERATOR_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.PARTICLE_ACCELERATOR_TYPE.get();
    }

    public static final class Serializer extends DelegateSerializer<ParticleAcceleratorRecipe> {
        public Serializer() {
            super(new GenericSerializer<>(ParticleAcceleratorRecipe::new, 240, 65536));
        }
    }
}
