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
 * Recette de l'Inverseur d'Entropie 7x7x7 (T12 — Beyond Entropy) :
 * jusqu'à 4 entrées items + fluide optionnel + très haute énergie FE (16 384–32 768+ FE/t) -> 1–2 sorties ultimes.
 */
public final class EntropyReversalRecipe extends AbstractProcessingRecipe {
    private final FluidStack fluidInput;

    public EntropyReversalRecipe(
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
        return ERRecipes.ENTROPY_REVERSAL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.ENTROPY_REVERSAL_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<EntropyReversalRecipe> {
        private static final MapCodec<EntropyReversalRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IngredientWithCount.CODEC.listOf().fieldOf("inputs").forGetter(AbstractProcessingRecipe::inputs),
                FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_input", FluidStack.EMPTY).forGetter(EntropyReversalRecipe::fluidInput),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(AbstractProcessingRecipe::outputs),
                Codec.INT.optionalFieldOf("duration", 400).forGetter(AbstractProcessingRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", 16384).forGetter(AbstractProcessingRecipe::energyPerTick)
        ).apply(instance, EntropyReversalRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, EntropyReversalRecipe> STREAM_CODEC = StreamCodec.composite(
                IngredientWithCount.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::inputs,
                FluidStack.OPTIONAL_STREAM_CODEC, EntropyReversalRecipe::fluidInput,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::outputs,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::energyPerTick,
                EntropyReversalRecipe::new
        );

        @Override
        public MapCodec<EntropyReversalRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, EntropyReversalRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
