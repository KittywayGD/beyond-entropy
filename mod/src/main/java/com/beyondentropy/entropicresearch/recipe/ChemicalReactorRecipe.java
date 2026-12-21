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
 * Recette de Réacteur chimique T3 (CHEM-06) :
 * jusqu'à 2 entrées items + 1 fluide d'entrée -> sorties items + 1 fluide de sortie optionnel.
 */
public final class ChemicalReactorRecipe extends AbstractProcessingRecipe {
    private final FluidStack fluidInput;
    private final FluidStack fluidOutput;

    public ChemicalReactorRecipe(
            List<IngredientWithCount> inputs,
            FluidStack fluidInput,
            List<ChanceOutput> outputs,
            FluidStack fluidOutput,
            int durationTicks,
            int energyPerTick
    ) {
        super(inputs, outputs, durationTicks, energyPerTick);
        this.fluidInput = fluidInput.copy();
        this.fluidOutput = fluidOutput.copy();
    }

    public FluidStack fluidInput() {
        return fluidInput.copy();
    }

    public FluidStack fluidOutput() {
        return fluidOutput.copy();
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
        return ERRecipes.CHEMICAL_REACTOR_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CHEMICAL_REACTOR_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<ChemicalReactorRecipe> {
        private static final MapCodec<ChemicalReactorRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IngredientWithCount.CODEC.listOf().fieldOf("inputs").forGetter(AbstractProcessingRecipe::inputs),
                FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_input", FluidStack.EMPTY).forGetter(ChemicalReactorRecipe::fluidInput),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(AbstractProcessingRecipe::outputs),
                FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_output", FluidStack.EMPTY).forGetter(ChemicalReactorRecipe::fluidOutput),
                Codec.INT.optionalFieldOf("duration", 160).forGetter(AbstractProcessingRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", 80).forGetter(AbstractProcessingRecipe::energyPerTick)
        ).apply(instance, ChemicalReactorRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, ChemicalReactorRecipe> STREAM_CODEC = StreamCodec.composite(
                IngredientWithCount.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::inputs,
                FluidStack.OPTIONAL_STREAM_CODEC, ChemicalReactorRecipe::fluidInput,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::outputs,
                FluidStack.OPTIONAL_STREAM_CODEC, ChemicalReactorRecipe::fluidOutput,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::energyPerTick,
                ChemicalReactorRecipe::new
        );

        @Override
        public MapCodec<ChemicalReactorRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ChemicalReactorRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
