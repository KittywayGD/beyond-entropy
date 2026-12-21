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
 * Recette item + fluide -> sorties multiples probabilistes (MACH-02 : Laveur à fluides T1, réutilisable en chimie T3).
 */
public final class FluidWashingRecipe extends AbstractProcessingRecipe {
    private final FluidStack fluidInput;

    public FluidWashingRecipe(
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
        return ERRecipes.FLUID_WASHING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.FLUID_WASHING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<FluidWashingRecipe> {
        private static final MapCodec<FluidWashingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IngredientWithCount.CODEC.listOf().fieldOf("inputs").forGetter(AbstractProcessingRecipe::inputs),
                FluidStack.CODEC.fieldOf("fluid").forGetter(FluidWashingRecipe::fluidInput),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(AbstractProcessingRecipe::outputs),
                Codec.INT.optionalFieldOf("duration", 120).forGetter(AbstractProcessingRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", 30).forGetter(AbstractProcessingRecipe::energyPerTick)
        ).apply(instance, FluidWashingRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, FluidWashingRecipe> STREAM_CODEC = StreamCodec.composite(
                IngredientWithCount.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::inputs,
                FluidStack.STREAM_CODEC, FluidWashingRecipe::fluidInput,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::outputs,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::energyPerTick,
                FluidWashingRecipe::new
        );

        @Override
        public MapCodec<FluidWashingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FluidWashingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
