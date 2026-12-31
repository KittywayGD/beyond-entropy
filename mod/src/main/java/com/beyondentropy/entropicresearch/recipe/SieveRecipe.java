package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.registry.ERRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Recette du Tamis entropique (Skyblock T0 manuel ou automatisé à 20 FE/t) :
 * 1 bloc/item d'entrée -> liste de drops pondérés (ChanceOutput).
 */
public final class SieveRecipe implements Recipe<MachineRecipeInput> {
    private final Ingredient input;
    private final List<ChanceOutput> outputs;
    private final int durationTicks;
    private final int energyPerTick;

    public SieveRecipe(Ingredient input, List<ChanceOutput> outputs, int durationTicks, int energyPerTick) {
        if (durationTicks <= 0) {
            throw new IllegalArgumentException("durationTicks must be > 0");
        }
        if (energyPerTick < 0) {
            throw new IllegalArgumentException("energyPerTick must be >= 0");
        }
        this.input = input;
        this.outputs = List.copyOf(outputs);
        this.durationTicks = durationTicks;
        this.energyPerTick = energyPerTick;
    }

    public Ingredient input() {
        return input;
    }

    public List<ChanceOutput> outputs() {
        return outputs;
    }

    public int durationTicks() {
        return durationTicks;
    }

    public int energyPerTick() {
        return energyPerTick;
    }

    @Override
    public boolean matches(MachineRecipeInput container, Level level) {
        return !container.isEmpty() && input.test(container.getItem(0));
    }

    @Override
    public ItemStack assemble(MachineRecipeInput container, HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst().stack();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst().stack();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.SIEVE_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.SIEVE_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<SieveRecipe> {
        private static final MapCodec<SieveRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(SieveRecipe::input),
                ChanceOutput.CODEC.listOf().fieldOf("outputs").forGetter(SieveRecipe::outputs),
                Codec.INT.optionalFieldOf("duration", 20).forGetter(SieveRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", 20).forGetter(SieveRecipe::energyPerTick)
        ).apply(instance, SieveRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, SieveRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, SieveRecipe::input,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), SieveRecipe::outputs,
                ByteBufCodecs.VAR_INT, SieveRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, SieveRecipe::energyPerTick,
                SieveRecipe::new
        );

        @Override
        public MapCodec<SieveRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SieveRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
