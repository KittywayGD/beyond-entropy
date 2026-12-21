package com.beyondentropy.entropicresearch.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public record ChanceOutput(ItemStack stack, float chance) {
    public static final Codec<ChanceOutput> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.STRICT_CODEC.fieldOf("item").forGetter(ChanceOutput::stack),
            Codec.FLOAT.optionalFieldOf("chance", 1.0F).forGetter(ChanceOutput::chance)
    ).apply(instance, ChanceOutput::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChanceOutput> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, ChanceOutput::stack,
            ByteBufCodecs.FLOAT, ChanceOutput::chance,
            ChanceOutput::new
    );

    public ChanceOutput {
        if (chance < 0.0F || chance > 1.0F) {
            throw new IllegalArgumentException("Output chance must be within [0, 1], got " + chance);
        }
        stack = stack.copy();
    }

    public static ChanceOutput guaranteed(ItemStack stack) {
        return new ChanceOutput(stack, 1.0F);
    }

    public ItemStack roll(RandomSource random) {
        if (chance >= 1.0F || random.nextFloat() < chance) {
            return stack.copy();
        }
        return ItemStack.EMPTY;
    }
}
