package com.beyondentropy.entropicresearch.registry;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.recipe.BlastFurnaceRecipe;
import com.beyondentropy.entropicresearch.recipe.ChemicalReactorRecipe;
import com.beyondentropy.entropicresearch.recipe.CircuitAssemblerRecipe;
import com.beyondentropy.entropicresearch.recipe.CleanroomRecipe;
import com.beyondentropy.entropicresearch.recipe.ConvergenceRecipe;
import com.beyondentropy.entropicresearch.recipe.CrusherRecipe;
import com.beyondentropy.entropicresearch.recipe.DistillationRecipe;
import com.beyondentropy.entropicresearch.recipe.DnaSequencingRecipe;
import com.beyondentropy.entropicresearch.recipe.EntropyReversalRecipe;
import com.beyondentropy.entropicresearch.recipe.FluidWashingRecipe;
import com.beyondentropy.entropicresearch.recipe.MechanicalPressRecipe;
import com.beyondentropy.entropicresearch.recipe.PlasmaSynthesisRecipe;
import com.beyondentropy.entropicresearch.recipe.ProcessingRecipeSerializer;
import com.beyondentropy.entropicresearch.recipe.SieveRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ERRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, EntropicResearch.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, EntropicResearch.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<MechanicalPressRecipe>> MECHANICAL_PRESS_TYPE =
            RECIPE_TYPES.register("mechanical_pressing", () -> RecipeType.simple(EntropicResearch.id("mechanical_pressing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MechanicalPressRecipe>> MECHANICAL_PRESS_SERIALIZER =
            RECIPE_SERIALIZERS.register(
                    "mechanical_pressing",
                    () -> new ProcessingRecipeSerializer<>(MechanicalPressRecipe::new, 100, 20)
            );

    public static final DeferredHolder<RecipeType<?>, RecipeType<CrusherRecipe>> CRUSHER_TYPE =
            RECIPE_TYPES.register("crushing", () -> RecipeType.simple(EntropicResearch.id("crushing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CrusherRecipe>> CRUSHER_SERIALIZER =
            RECIPE_SERIALIZERS.register(
                    "crushing",
                    () -> new ProcessingRecipeSerializer<>(CrusherRecipe::new, 120, 20)
            );

    public static final DeferredHolder<RecipeType<?>, RecipeType<BlastFurnaceRecipe>> BLAST_FURNACE_TYPE =
            RECIPE_TYPES.register("blast_furnace", () -> RecipeType.simple(EntropicResearch.id("blast_furnace")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BlastFurnaceRecipe>> BLAST_FURNACE_SERIALIZER =
            RECIPE_SERIALIZERS.register("blast_furnace", BlastFurnaceRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<FluidWashingRecipe>> FLUID_WASHING_TYPE =
            RECIPE_TYPES.register("fluid_washing", () -> RecipeType.simple(EntropicResearch.id("fluid_washing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FluidWashingRecipe>> FLUID_WASHING_SERIALIZER =
            RECIPE_SERIALIZERS.register("fluid_washing", FluidWashingRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CircuitAssemblerRecipe>> CIRCUIT_ASSEMBLER_TYPE =
            RECIPE_TYPES.register("circuit_assembly", () -> RecipeType.simple(EntropicResearch.id("circuit_assembly")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CircuitAssemblerRecipe>> CIRCUIT_ASSEMBLER_SERIALIZER =
            RECIPE_SERIALIZERS.register(
                    "circuit_assembly",
                    () -> new ProcessingRecipeSerializer<>(CircuitAssemblerRecipe::new, 120, 60)
            );

    public static final DeferredHolder<RecipeType<?>, RecipeType<ChemicalReactorRecipe>> CHEMICAL_REACTOR_TYPE =
            RECIPE_TYPES.register("chemical_reaction", () -> RecipeType.simple(EntropicResearch.id("chemical_reaction")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ChemicalReactorRecipe>> CHEMICAL_REACTOR_SERIALIZER =
            RECIPE_SERIALIZERS.register("chemical_reaction", ChemicalReactorRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<DnaSequencingRecipe>> DNA_SEQUENCING_TYPE =
            RECIPE_TYPES.register("dna_sequencing", () -> RecipeType.simple(EntropicResearch.id("dna_sequencing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DnaSequencingRecipe>> DNA_SEQUENCING_SERIALIZER =
            RECIPE_SERIALIZERS.register(
                    "dna_sequencing",
                    () -> new ProcessingRecipeSerializer<>(DnaSequencingRecipe::new, 160, 128)
            );

    public static final DeferredHolder<RecipeType<?>, RecipeType<DistillationRecipe>> DISTILLATION_TYPE =
            RECIPE_TYPES.register("distillation", () -> RecipeType.simple(EntropicResearch.id("distillation")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DistillationRecipe>> DISTILLATION_SERIALIZER =
            RECIPE_SERIALIZERS.register("distillation", DistillationRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CleanroomRecipe>> CLEANROOM_TYPE =
            RECIPE_TYPES.register("cleanroom_fabrication", () -> RecipeType.simple(EntropicResearch.id("cleanroom_fabrication")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CleanroomRecipe>> CLEANROOM_SERIALIZER =
            RECIPE_SERIALIZERS.register("cleanroom_fabrication", CleanroomRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<ConvergenceRecipe>> CONVERGENCE_TYPE =
            RECIPE_TYPES.register("arcane_convergence", () -> RecipeType.simple(EntropicResearch.id("arcane_convergence")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ConvergenceRecipe>> CONVERGENCE_SERIALIZER =
            RECIPE_SERIALIZERS.register("arcane_convergence", ConvergenceRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<PlasmaSynthesisRecipe>> PLASMA_SYNTHESIS_TYPE =
            RECIPE_TYPES.register("high_energy_synthesis", () -> RecipeType.simple(EntropicResearch.id("high_energy_synthesis")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PlasmaSynthesisRecipe>> PLASMA_SYNTHESIS_SERIALIZER =
            RECIPE_SERIALIZERS.register("high_energy_synthesis", PlasmaSynthesisRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<EntropyReversalRecipe>> ENTROPY_REVERSAL_TYPE =
            RECIPE_TYPES.register("entropy_reversal", () -> RecipeType.simple(EntropicResearch.id("entropy_reversal")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EntropyReversalRecipe>> ENTROPY_REVERSAL_SERIALIZER =
            RECIPE_SERIALIZERS.register("entropy_reversal", EntropyReversalRecipe.Serializer::new);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SieveRecipe>> SIEVE_TYPE =
            RECIPE_TYPES.register("sieving", () -> RecipeType.simple(EntropicResearch.id("sieving")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SieveRecipe>> SIEVE_SERIALIZER =
            RECIPE_SERIALIZERS.register("sieving", SieveRecipe.Serializer::new);

    private ERRecipes() {}

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
