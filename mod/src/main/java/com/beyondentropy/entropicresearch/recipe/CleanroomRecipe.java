package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de Salle blanche multiblock 5x4x5 T4 (MICRO-03..MICRO-11).
 */
public final class CleanroomRecipe extends AbstractMultiblockItemFluidRecipe {
    public CleanroomRecipe(
            List<IngredientWithCount> inputs,
            FluidStack fluidInput,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        this(inputs, fluidInput.isEmpty() ? List.of() : List.of(fluidInput), List.of(), outputs,
                Optional.empty(), durationTicks, energyPerTick, StructuralTier.NONE);
    }

    public CleanroomRecipe(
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
        return ERRecipes.CLEANROOM_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CLEANROOM_TYPE.get();
    }

    public static RecipeSerializer<CleanroomRecipe> createSerializer() {
        return new GenericSerializer<>(CleanroomRecipe::new, 200, 240);
    }

    public static final class Serializer extends DelegateSerializer<CleanroomRecipe> {
        public Serializer() {
            super(createSerializer());
        }
    }
}
