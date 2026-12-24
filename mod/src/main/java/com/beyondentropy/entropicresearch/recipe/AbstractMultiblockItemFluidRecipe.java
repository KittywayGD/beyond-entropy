package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Socle factorisé pour les recettes de multiblocks combinant items, fluides (1..N in / 0..M out),
 * catalyseur optionnel et grade structurel minimal ({@link StructuralTier}).
 * 100 % rétrocompatible avec le format JSON v0.1.2 ({@code fluid_input} unique).
 */
public abstract class AbstractMultiblockItemFluidRecipe extends AbstractProcessingRecipe implements IMultiblockRecipe {
    private final List<FluidStack> fluidInputs;
    private final List<FluidStack> fluidOutputs;
    private final Optional<CatalystRequirement> catalyst;
    private final StructuralTier minTier;

    protected AbstractMultiblockItemFluidRecipe(
            List<IngredientWithCount> inputs,
            List<FluidStack> fluidInputs,
            List<FluidStack> fluidOutputs,
            List<ChanceOutput> outputs,
            Optional<CatalystRequirement> catalyst,
            int durationTicks,
            int energyPerTick,
            StructuralTier minTier
    ) {
        super(inputs, outputs, durationTicks, energyPerTick);
        this.fluidInputs = fluidInputs.stream().filter(f -> !f.isEmpty()).map(FluidStack::copy).toList();
        this.fluidOutputs = fluidOutputs.stream().filter(f -> !f.isEmpty()).map(FluidStack::copy).toList();
        this.catalyst = catalyst;
        this.minTier = minTier != null ? minTier : StructuralTier.NONE;
    }

    /**
     * Accesseur historique (v0.1.2) : retourne le premier fluide d'entrée ou {@link FluidStack#EMPTY}.
     */
    public FluidStack fluidInput() {
        return fluidInputs.isEmpty() ? FluidStack.EMPTY : fluidInputs.getFirst().copy();
    }

    @Override
    public List<FluidStack> fluidInputs() {
        return fluidInputs.stream().map(FluidStack::copy).toList();
    }

    @Override
    public List<FluidStack> fluidOutputs() {
        return fluidOutputs.stream().map(FluidStack::copy).toList();
    }

    @Override
    public Optional<CatalystRequirement> catalyst() {
        return catalyst;
    }

    @Override
    public StructuralTier minTier() {
        return minTier;
    }

    public boolean matchesFluid(FluidStack present) {
        if (fluidInputs.isEmpty()) {
            return true;
        }
        FluidStack req = fluidInputs.getFirst();
        return !present.isEmpty()
                && FluidStack.isSameFluidSameComponents(present, req)
                && present.getAmount() >= req.getAmount();
    }

    public static final class GenericSerializer<T extends AbstractMultiblockItemFluidRecipe> implements RecipeSerializer<T> {
        @FunctionalInterface
        public interface Factory<T extends AbstractMultiblockItemFluidRecipe> {
            T create(
                    List<IngredientWithCount> inputs,
                    List<FluidStack> fluidInputs,
                    List<FluidStack> fluidOutputs,
                    List<ChanceOutput> outputs,
                    Optional<CatalystRequirement> catalyst,
                    int durationTicks,
                    int energyPerTick,
                    StructuralTier minTier
            );
        }

        private final MapCodec<T> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

        public GenericSerializer(Factory<T> factory, int defaultDuration, int defaultEnergyPerTick) {
            this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    IngredientWithCount.CODEC.listOf().optionalFieldOf("inputs", List.of()).forGetter(AbstractProcessingRecipe::inputs),
                    FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_input", FluidStack.EMPTY)
                            .forGetter(r -> {
                                List<FluidStack> list = r.fluidInputs();
                                return list.size() == 1 ? list.getFirst() : FluidStack.EMPTY;
                            }),
                    FluidStack.CODEC.listOf().optionalFieldOf("fluid_inputs", List.of())
                            .forGetter(r -> {
                                List<FluidStack> list = r.fluidInputs();
                                return list.size() > 1 ? list : List.of();
                            }),
                    FluidStack.CODEC.listOf().optionalFieldOf("fluid_outputs", List.of())
                            .forGetter(AbstractMultiblockItemFluidRecipe::fluidOutputs),
                    ChanceOutput.CODEC.listOf().optionalFieldOf("outputs", List.of()).forGetter(AbstractProcessingRecipe::outputs),
                    CatalystRequirement.CODEC.optionalFieldOf("catalyst")
                            .forGetter(AbstractMultiblockItemFluidRecipe::catalyst),
                    Codec.INT.optionalFieldOf("duration", defaultDuration).forGetter(AbstractProcessingRecipe::durationTicks),
                    Codec.INT.optionalFieldOf("energy_per_tick", defaultEnergyPerTick)
                            .forGetter(AbstractProcessingRecipe::energyPerTick),
                    Codec.INT.optionalFieldOf("min_tier", 0).forGetter(r -> r.minTier().level())
            ).apply(instance, (inputs, singleFluid, multiFluids, fluidOuts, outputs, catalyst, duration, energy, tier) -> {
                List<FluidStack> combinedFluids = new ArrayList<>();
                if (!singleFluid.isEmpty()) {
                    combinedFluids.add(singleFluid);
                }
                for (FluidStack f : multiFluids) {
                    if (!f.isEmpty()) {
                        combinedFluids.add(f);
                    }
                }
                return factory.create(
                        inputs,
                        combinedFluids,
                        fluidOuts,
                        outputs,
                        catalyst,
                        duration,
                        energy,
                        StructuralTier.byLevel(tier)
                );
            }));

            this.streamCodec = StreamCodec.of(
                    (buf, recipe) -> {
                        buf.writeVarInt(recipe.inputs().size());
                        for (IngredientWithCount in : recipe.inputs()) {
                            IngredientWithCount.STREAM_CODEC.encode(buf, in);
                        }
                        List<FluidStack> fis = recipe.fluidInputs();
                        buf.writeVarInt(fis.size());
                        for (FluidStack f : fis) {
                            FluidStack.STREAM_CODEC.encode(buf, f);
                        }
                        List<FluidStack> fos = recipe.fluidOutputs();
                        buf.writeVarInt(fos.size());
                        for (FluidStack f : fos) {
                            FluidStack.STREAM_CODEC.encode(buf, f);
                        }
                        buf.writeVarInt(recipe.outputs().size());
                        for (ChanceOutput out : recipe.outputs()) {
                            ChanceOutput.STREAM_CODEC.encode(buf, out);
                        }
                        Optional<CatalystRequirement> catOpt = recipe.catalyst();
                        buf.writeBoolean(catOpt.isPresent());
                        catOpt.ifPresent(cat -> CatalystRequirement.STREAM_CODEC.encode(buf, cat));
                        buf.writeVarInt(recipe.durationTicks());
                        buf.writeVarInt(recipe.energyPerTick());
                        buf.writeVarInt(recipe.minTier().level());
                    },
                    buf -> {
                        int inCount = buf.readVarInt();
                        List<IngredientWithCount> inputs = new ArrayList<>(inCount);
                        for (int i = 0; i < inCount; i++) {
                            inputs.add(IngredientWithCount.STREAM_CODEC.decode(buf));
                        }
                        int fiCount = buf.readVarInt();
                        List<FluidStack> fluidInputs = new ArrayList<>(fiCount);
                        for (int i = 0; i < fiCount; i++) {
                            fluidInputs.add(FluidStack.STREAM_CODEC.decode(buf));
                        }
                        int foCount = buf.readVarInt();
                        List<FluidStack> fluidOutputs = new ArrayList<>(foCount);
                        for (int i = 0; i < foCount; i++) {
                            fluidOutputs.add(FluidStack.STREAM_CODEC.decode(buf));
                        }
                        int outCount = buf.readVarInt();
                        List<ChanceOutput> outputs = new ArrayList<>(outCount);
                        for (int i = 0; i < outCount; i++) {
                            outputs.add(ChanceOutput.STREAM_CODEC.decode(buf));
                        }
                        Optional<CatalystRequirement> catalyst = buf.readBoolean()
                                ? Optional.of(CatalystRequirement.STREAM_CODEC.decode(buf))
                                : Optional.empty();
                        int duration = buf.readVarInt();
                        int energy = buf.readVarInt();
                        StructuralTier minTier = StructuralTier.byLevel(buf.readVarInt());
                        return factory.create(inputs, fluidInputs, fluidOutputs, outputs, catalyst, duration, energy, minTier);
                    }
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
}
