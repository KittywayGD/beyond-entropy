package com.beyondentropy.entropicresearch.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * Serializer générique réutilisable pour toutes les machines à recettes de transformation.
 */
public final class ProcessingRecipeSerializer<T extends AbstractProcessingRecipe> implements RecipeSerializer<T> {
    @FunctionalInterface
    public interface Factory<T extends AbstractProcessingRecipe> {
        T create(List<IngredientWithCount> inputs, List<ChanceOutput> outputs, int durationTicks, int energyPerTick);
    }

    private final MapCodec<T> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

    public ProcessingRecipeSerializer(Factory<T> factory, int defaultDurationTicks, int defaultEnergyPerTick) {
        this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                IngredientWithCount.CODEC.listOf().fieldOf("inputs").forGetter(AbstractProcessingRecipe::inputs),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(AbstractProcessingRecipe::outputs),
                Codec.INT.optionalFieldOf("duration", defaultDurationTicks).forGetter(AbstractProcessingRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", defaultEnergyPerTick).forGetter(AbstractProcessingRecipe::energyPerTick)
        ).apply(instance, factory::create));

        this.streamCodec = StreamCodec.composite(
                IngredientWithCount.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::inputs,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), AbstractProcessingRecipe::outputs,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, AbstractProcessingRecipe::energyPerTick,
                factory::create
        );
    }

    @Override
    public MapCodec<T> codec() {
        return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }
}
