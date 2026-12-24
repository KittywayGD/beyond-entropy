package com.beyondentropy.entropicresearch.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * Délègue un {@link RecipeSerializer} pour conserver des classes {@code Serializer} nommées et légères.
 */
public abstract class DelegateSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
    private final RecipeSerializer<T> delegate;

    protected DelegateSerializer(RecipeSerializer<T> delegate) {
        this.delegate = delegate;
    }

    @Override
    public MapCodec<T> codec() {
        return delegate.codec();
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
        return delegate.streamCodec();
    }
}
