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

/**
 * Recette de haut-fourneau multiblock avec température minimale requise (MACH-13 / EARLY-08).
 */
public final class BlastFurnaceRecipe extends AbstractProcessingRecipe {
    private final int minTemperature;

    public BlastFurnaceRecipe(
            List<IngredientWithCount> inputs,
            List<ChanceOutput> outputs,
            int durationTicks,
            int minTemperature
    ) {
        super(inputs, outputs, durationTicks, 0);
        this.minTemperature = Math.max(20, minTemperature);
    }

    public int minTemperature() {
        return minTemperature;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.BLAST_FURNACE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.BLAST_FURNACE_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<BlastFurnaceRecipe> {
        private static final MapCodec<BlastFurnaceRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IngredientWithCount.CODEC.listOf().fieldOf("inputs").forGetter(AbstractProcessingRecipe::inputs),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(AbstractProcessingRecipe::outputs),
                Codec.INT.optionalFieldOf("duration", 160).forGetter(AbstractProcessingRecipe::durationTicks),
                Codec.INT.optionalFieldOf("min_temperature", 900).forGetter(BlastFurnaceRecipe::minTemperature)
        ).apply(instance, BlastFurnaceRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, BlastFurnaceRecipe> STREAM_CODEC = StreamCodec.composite(
                IngredientWithCount.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::inputs,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::outputs,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, BlastFurnaceRecipe::minTemperature,
                BlastFurnaceRecipe::new
        );

        @Override
        public MapCodec<BlastFurnaceRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BlastFurnaceRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
