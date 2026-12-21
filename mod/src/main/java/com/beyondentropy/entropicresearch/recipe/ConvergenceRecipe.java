package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.registry.ERRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de la Chambre de convergence arcanique multiblock 5x5x5 T5 (ARCANA) :
 * jusqu'à 3 entrées items (Tech + Botania + Ars Nouveau) + fluide optionnel + FE -> jusqu'à 2 sorties items.
 */
public final class ConvergenceRecipe extends AbstractProcessingRecipe {
    private final FluidStack fluidInput;

    public ConvergenceRecipe(
            List<IngredientWithCount> inputs,
            FluidStack fluidInput,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        super(inputs, outputs, durationTicks, energyPerTick);
        this.fluidInput = fluidInput.copy();
    }

    public FluidStack fluidInput() {
        return fluidInput.copy();
    }

    public boolean matchesFluid(FluidStack present) {
        if (fluidInput.isEmpty()) {
            return true;
        }
        return !present.isEmpty()
                && FluidStack.isSameFluidSameComponents(present, fluidInput)
                && present.getAmount() >= fluidInput.getAmount();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.CONVERGENCE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CONVERGENCE_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<ConvergenceRecipe> {
        private static final MapCodec<ConvergenceRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IngredientWithCount.CODEC.listOf().fieldOf("inputs").forGetter(AbstractProcessingRecipe::inputs),
                FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_input", FluidStack.EMPTY).forGetter(ConvergenceRecipe::fluidInput),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(AbstractProcessingRecipe::outputs),
                Codec.INT.optionalFieldOf("duration", 240).forGetter(AbstractProcessingRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", 512).forGetter(AbstractProcessingRecipe::energyPerTick)
        ).apply(instance, ConvergenceRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, ConvergenceRecipe> STREAM_CODEC = StreamCodec.composite(
                IngredientWithCount.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::inputs,
                FluidStack.OPTIONAL_STREAM_CODEC, ConvergenceRecipe::fluidInput,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::outputs,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::energyPerTick,
                ConvergenceRecipe::new
        );

        @Override
        public MapCodec<ConvergenceRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ConvergenceRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
