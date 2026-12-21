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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Recette de Tour de distillation multiblock T3 (CHEM-03) :
 * 1 fluide d'entrée -> jusqu'à 2 fractions fluides + 1 sous-produit solide optionnel.
 */
public final class DistillationRecipe implements Recipe<MachineRecipeInput> {
    private final FluidStack fluidInput;
    private final List<FluidStack> fluidOutputs;
    private final List<ChanceOutput> itemOutputs;
    private final int durationTicks;
    private final int energyPerTick;

    public DistillationRecipe(
            FluidStack fluidInput,
            List<FluidStack> fluidOutputs,
            List<ChanceOutput> itemOutputs,
            int durationTicks,
            int energyPerTick
    ) {
        this.fluidInput = fluidInput.copy();
        this.fluidOutputs = fluidOutputs.stream().map(FluidStack::copy).toList();
        this.itemOutputs = List.copyOf(itemOutputs);
        this.durationTicks = durationTicks;
        this.energyPerTick = energyPerTick;
    }

    public FluidStack fluidInput() {
        return fluidInput.copy();
    }

    public List<FluidStack> fluidOutputs() {
        return fluidOutputs.stream().map(FluidStack::copy).toList();
    }

    public List<ChanceOutput> itemOutputs() {
        return itemOutputs;
    }

    public int durationTicks() {
        return durationTicks;
    }

    public int energyPerTick() {
        return energyPerTick;
    }

    public int totalEnergy() {
        return durationTicks * energyPerTick;
    }

    public boolean matchesFluid(FluidStack present) {
        return !present.isEmpty()
                && !fluidInput.isEmpty()
                && FluidStack.isSameFluidSameComponents(present, fluidInput)
                && present.getAmount() >= fluidInput.getAmount();
    }

    @Override
    public boolean matches(MachineRecipeInput input, Level level) {
        return true;
    }

    @Override
    public ItemStack assemble(MachineRecipeInput input, HolderLookup.Provider registries) {
        return itemOutputs.isEmpty() ? ItemStack.EMPTY : itemOutputs.getFirst().stack().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return itemOutputs.isEmpty() ? ItemStack.EMPTY : itemOutputs.getFirst().stack().copy();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ERRecipes.DISTILLATION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ERRecipes.DISTILLATION_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<DistillationRecipe> {
        private static final MapCodec<DistillationRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                FluidStack.CODEC.fieldOf("fluid_input").forGetter(DistillationRecipe::fluidInput),
                FluidStack.CODEC.listOf().fieldOf("fluid_outputs").forGetter(DistillationRecipe::fluidOutputs),
                ChanceOutput.CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(DistillationRecipe::itemOutputs),
                Codec.INT.optionalFieldOf("duration", 160).forGetter(DistillationRecipe::durationTicks),
                Codec.INT.optionalFieldOf("energy_per_tick", 160).forGetter(DistillationRecipe::energyPerTick)
        ).apply(instance, DistillationRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, DistillationRecipe> STREAM_CODEC = StreamCodec.composite(
                FluidStack.STREAM_CODEC, DistillationRecipe::fluidInput,
                FluidStack.STREAM_CODEC.apply(ByteBufCodecs.list()), DistillationRecipe::fluidOutputs,
                ChanceOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), DistillationRecipe::itemOutputs,
                ByteBufCodecs.VAR_INT, DistillationRecipe::durationTicks,
                ByteBufCodecs.VAR_INT, DistillationRecipe::energyPerTick,
                DistillationRecipe::new
        );

        @Override
        public MapCodec<DistillationRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DistillationRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
