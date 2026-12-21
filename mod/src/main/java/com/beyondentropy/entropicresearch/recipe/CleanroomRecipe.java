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
 * Recette de Salle blanche multiblock 5x4x5 T4 (MICRO-03..MICRO-11) :
 * jusqu'à 2 entrées items + 1 fluide (solvant / lubrifiant / résine) -> jusqu'à 2 sorties items (ex. wafer + masque recyclé).
 */
public final class CleanroomRecipe extends AbstractProcessingRecipe {
    private final FluidStack fluidInput;

    public CleanroomRecipe(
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
        return ERRecipes.CLEANROOM_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.CLEANROOM_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<CleanroomRecipe> {
        private static final MapCodec<CleanroomRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IngredientWithCount.CODEC.listOf().fieldOf("inputs").forGetter(AbstractProcessingRecipe::inputs),
                FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_input", FluidStack.EMPTY).forGetter(CleanroomRecipe::fluidInput),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(AbstractProcessingRecipe::outputs),
                Codec.INT.optionalFieldOf("duration", 200).forGetter(AbstractProcessingRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", 240).forGetter(AbstractProcessingRecipe::energyPerTick)
        ).apply(instance, CleanroomRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, CleanroomRecipe> STREAM_CODEC = StreamCodec.composite(
                IngredientWithCount.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::inputs,
                FluidStack.OPTIONAL_STREAM_CODEC, CleanroomRecipe::fluidInput,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::outputs,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::energyPerTick,
                CleanroomRecipe::new
        );

        @Override
        public MapCodec<CleanroomRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CleanroomRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
