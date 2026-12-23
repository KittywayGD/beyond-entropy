package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerBlockEntity;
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
import com.beyondentropy.entropicresearch.recipe.SieveRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import com.beyondentropy.entropicresearch.research.ERResearches;
import com.beyondentropy.entropicresearch.research.ResearchDefinition;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

@EmiEntrypoint
public final class EREmiPlugin implements EmiPlugin {
    public static final EmiRecipeCategory MECHANICAL_PRESS_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("mechanical_pressing"),
            EmiStack.of(ERBlocks.MECHANICAL_PRESS.get())
    );

    public static final EmiRecipeCategory CRUSHER_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("crushing"),
            EmiStack.of(ERBlocks.CRUSHER.get())
    );

    public static final EmiRecipeCategory FLUID_WASHER_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("fluid_washing"),
            EmiStack.of(ERBlocks.FLUID_WASHER.get())
    );

    public static final EmiRecipeCategory CIRCUIT_ASSEMBLER_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("circuit_assembly"),
            EmiStack.of(ERBlocks.CIRCUIT_ASSEMBLER.get())
    );

    public static final EmiRecipeCategory CHEMICAL_REACTOR_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("chemical_reaction"),
            EmiStack.of(ERBlocks.CHEMICAL_REACTOR.get())
    );

    public static final EmiRecipeCategory DNA_SEQUENCING_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("dna_sequencing"),
            EmiStack.of(ERBlocks.DNA_SEQUENCER.get())
    );

    public static final EmiRecipeCategory DISTILLATION_TOWER_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("distillation"),
            EmiStack.of(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get())
    );

    public static final EmiRecipeCategory CLEANROOM_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("cleanroom_fabrication"),
            EmiStack.of(ERBlocks.CLEANROOM_CONTROLLER.get())
    );

    public static final EmiRecipeCategory CONVERGENCE_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("arcane_convergence"),
            EmiStack.of(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get())
    );

    public static final EmiRecipeCategory PLASMA_SYNTHESIS_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("high_energy_synthesis"),
            EmiStack.of(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get())
    );

    public static final EmiRecipeCategory ENTROPY_REVERSAL_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("entropy_reversal"),
            EmiStack.of(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get())
    );

    public static final EmiRecipeCategory BLAST_FURNACE_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("blast_furnace"),
            EmiStack.of(ERBlocks.BLAST_FURNACE_CONTROLLER.get())
    );

    public static final EmiRecipeCategory RESEARCH_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("research"),
            EmiStack.of(ERBlocks.RESEARCH_BENCH.get())
    );

    public static final EmiRecipeCategory SIEVE_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("sieving"),
            EmiStack.of(ERBlocks.ENTROPIC_SIEVE.get())
    );

    public static final EmiRecipeCategory MULTIBLOCK_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("multiblock_structures"),
            EmiStack.of(ERBlocks.BLAST_FURNACE_CONTROLLER.get())
    );

    @Override
    public void register(EmiRegistry registry) {
        // 1. Catégories
        registry.addCategory(MECHANICAL_PRESS_CATEGORY);
        registry.addCategory(CRUSHER_CATEGORY);
        registry.addCategory(FLUID_WASHER_CATEGORY);
        registry.addCategory(CIRCUIT_ASSEMBLER_CATEGORY);
        registry.addCategory(CHEMICAL_REACTOR_CATEGORY);
        registry.addCategory(DNA_SEQUENCING_CATEGORY);
        registry.addCategory(DISTILLATION_TOWER_CATEGORY);
        registry.addCategory(CLEANROOM_CATEGORY);
        registry.addCategory(CONVERGENCE_CATEGORY);
        registry.addCategory(PLASMA_SYNTHESIS_CATEGORY);
        registry.addCategory(ENTROPY_REVERSAL_CATEGORY);
        registry.addCategory(BLAST_FURNACE_CATEGORY);
        registry.addCategory(RESEARCH_CATEGORY);
        registry.addCategory(SIEVE_CATEGORY);
        registry.addCategory(MULTIBLOCK_CATEGORY);

        // 2. Stations de travail associées
        registry.addWorkstation(MECHANICAL_PRESS_CATEGORY, EmiStack.of(ERBlocks.MECHANICAL_PRESS.get()));
        registry.addWorkstation(CRUSHER_CATEGORY, EmiStack.of(ERBlocks.CRUSHER.get()));
        registry.addWorkstation(FLUID_WASHER_CATEGORY, EmiStack.of(ERBlocks.FLUID_WASHER.get()));
        registry.addWorkstation(CIRCUIT_ASSEMBLER_CATEGORY, EmiStack.of(ERBlocks.CIRCUIT_ASSEMBLER.get()));
        registry.addWorkstation(CHEMICAL_REACTOR_CATEGORY, EmiStack.of(ERBlocks.CHEMICAL_REACTOR.get()));
        registry.addWorkstation(DNA_SEQUENCING_CATEGORY, EmiStack.of(ERBlocks.DNA_SEQUENCER.get()));
        registry.addWorkstation(DISTILLATION_TOWER_CATEGORY, EmiStack.of(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get()));
        registry.addWorkstation(DISTILLATION_TOWER_CATEGORY, EmiStack.of(ERBlocks.INDUSTRIAL_STEEL_CASING.get()));
        registry.addWorkstation(CLEANROOM_CATEGORY, EmiStack.of(ERBlocks.CLEANROOM_CONTROLLER.get()));
        registry.addWorkstation(CLEANROOM_CATEGORY, EmiStack.of(ERBlocks.CLEANROOM_CASING.get()));
        registry.addWorkstation(CONVERGENCE_CATEGORY, EmiStack.of(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get()));
        registry.addWorkstation(CONVERGENCE_CATEGORY, EmiStack.of(ERBlocks.ARCANE_CASING.get()));
        registry.addWorkstation(PLASMA_SYNTHESIS_CATEGORY, EmiStack.of(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get()));
        registry.addWorkstation(PLASMA_SYNTHESIS_CATEGORY, EmiStack.of(ERBlocks.SHIELDED_CASING.get()));
        registry.addWorkstation(ENTROPY_REVERSAL_CATEGORY, EmiStack.of(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get()));
        registry.addWorkstation(ENTROPY_REVERSAL_CATEGORY, EmiStack.of(ERBlocks.ENTROPIC_CASING.get()));
        registry.addWorkstation(BLAST_FURNACE_CATEGORY, EmiStack.of(ERBlocks.BLAST_FURNACE_CONTROLLER.get()));
        registry.addWorkstation(BLAST_FURNACE_CATEGORY, EmiStack.of(ERBlocks.FIREBRICK_CASING.get()));
        registry.addWorkstation(RESEARCH_CATEGORY, EmiStack.of(ERBlocks.RESEARCH_BENCH.get()));
        registry.addWorkstation(SIEVE_CATEGORY, EmiStack.of(ERBlocks.ENTROPIC_SIEVE.get()));

        // 3. Recettes data-driven synchronisées par le RecipeManager
        RecipeManager manager = registry.getRecipeManager();

        for (RecipeHolder<MechanicalPressRecipe> holder : manager.getAllRecipesFor(ERRecipes.MECHANICAL_PRESS_TYPE.get())) {
            registry.addRecipe(new ProcessingEmiRecipe(MECHANICAL_PRESS_CATEGORY, holder.id(), holder.value()));
        }

        for (RecipeHolder<CrusherRecipe> holder : manager.getAllRecipesFor(ERRecipes.CRUSHER_TYPE.get())) {
            registry.addRecipe(new ProcessingEmiRecipe(CRUSHER_CATEGORY, holder.id(), holder.value()));
        }

        for (RecipeHolder<FluidWashingRecipe> holder : manager.getAllRecipesFor(ERRecipes.FLUID_WASHING_TYPE.get())) {
            registry.addRecipe(new FluidWashingEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<CircuitAssemblerRecipe> holder : manager.getAllRecipesFor(ERRecipes.CIRCUIT_ASSEMBLER_TYPE.get())) {
            registry.addRecipe(new ProcessingEmiRecipe(CIRCUIT_ASSEMBLER_CATEGORY, holder.id(), holder.value()));
        }

        for (RecipeHolder<ChemicalReactorRecipe> holder : manager.getAllRecipesFor(ERRecipes.CHEMICAL_REACTOR_TYPE.get())) {
            registry.addRecipe(new ChemicalReactorEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<DnaSequencingRecipe> holder : manager.getAllRecipesFor(ERRecipes.DNA_SEQUENCING_TYPE.get())) {
            registry.addRecipe(new ProcessingEmiRecipe(DNA_SEQUENCING_CATEGORY, holder.id(), holder.value()));
        }

        for (RecipeHolder<DistillationRecipe> holder : manager.getAllRecipesFor(ERRecipes.DISTILLATION_TYPE.get())) {
            registry.addRecipe(new DistillationEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<CleanroomRecipe> holder : manager.getAllRecipesFor(ERRecipes.CLEANROOM_TYPE.get())) {
            registry.addRecipe(new CleanroomEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<ConvergenceRecipe> holder : manager.getAllRecipesFor(ERRecipes.CONVERGENCE_TYPE.get())) {
            registry.addRecipe(new ConvergenceEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<PlasmaSynthesisRecipe> holder : manager.getAllRecipesFor(ERRecipes.PLASMA_SYNTHESIS_TYPE.get())) {
            registry.addRecipe(new PlasmaSynthesisEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<EntropyReversalRecipe> holder : manager.getAllRecipesFor(ERRecipes.ENTROPY_REVERSAL_TYPE.get())) {
            registry.addRecipe(new EntropyReversalEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<BlastFurnaceRecipe> holder : manager.getAllRecipesFor(ERRecipes.BLAST_FURNACE_TYPE.get())) {
            registry.addRecipe(new BlastFurnaceEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<SieveRecipe> holder : manager.getAllRecipesFor(ERRecipes.SIEVE_TYPE.get())) {
            registry.addRecipe(new SieveEmiRecipe(holder.id(), holder.value()));
        }

        // 4. Nœuds de recherche consultables dans EMI
        for (ResearchDefinition research : ERResearches.all()) {
            registry.addRecipe(new ResearchEmiRecipe(research));
        }

        // 5. Previews 3D interactives des structures multiblocks dans EMI (Entropic Research + Mekanism + OmniSequence)
        registerMultiblockPreviews(registry);
        ExternalMultiblockPreviews.registerAll(registry);
    }

    private static void registerMultiblockPreviews(EmiRegistry registry) {
        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/blast_furnace"),
                ERBlocks.BLAST_FURNACE_CONTROLLER.get(),
                BlastFurnaceControllerBlockEntity.PATTERN,
                Map.of('F', ERBlocks.FIREBRICK_CASING.get().defaultBlockState()),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.blast_furnace"
        )));

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/distillation_tower"),
                ERBlocks.DISTILLATION_TOWER_CONTROLLER.get(),
                DistillationTowerBlockEntity.PATTERN,
                Map.of('S', ERBlocks.INDUSTRIAL_STEEL_CASING.get().defaultBlockState()),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 2, 1), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 3, 1), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 1), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.distillation_tower"
        )));

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/cleanroom"),
                ERBlocks.CLEANROOM_CONTROLLER.get(),
                CleanroomBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.CLEANROOM_CASING.get().defaultBlockState(),
                        'G', ERBlocks.CLEANROOM_GLASS.get().defaultBlockState()
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.cleanroom"
        )));

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/convergence_chamber"),
                ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get(),
                ConvergenceChamberBlockEntity.PATTERN,
                Map.of(
                        'A', ERBlocks.ARCANE_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ARCANE_GLASS.get().defaultBlockState(),
                        'K', ERBlocks.ARCANE_FOCUS_CORE.get().defaultBlockState()
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.convergence_chamber"
        )));

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/plasma_synthesizer"),
                ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get(),
                PlasmaSynthesizerBlockEntity.PATTERN,
                Map.of(
                        'S', ERBlocks.SHIELDED_CASING.get().defaultBlockState(),
                        'G', ERBlocks.SHIELDED_GLASS.get().defaultBlockState(),
                        'P', ERBlocks.PLASMA_CONTAINMENT_CORE.get().defaultBlockState()
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.plasma_synthesizer"
        )));

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/entropy_reverser"),
                ERBlocks.ENTROPY_REVERSER_CONTROLLER.get(),
                EntropyReverserBlockEntity.PATTERN,
                Map.of(
                        'E', ERBlocks.ENTROPIC_CASING.get().defaultBlockState(),
                        'S', ERBlocks.ENTROPIC_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ENTROPIC_GLASS.get().defaultBlockState(),
                        'K', ERBlocks.SINGULARITY_STABILIZER_CORE.get().defaultBlockState()
                ),
                Map.of(
                        new BlockPos(1, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(5, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.entropy_reverser"
        )));

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/fusion_chamber"),
                ERBlocks.FUSION_CHAMBER_CONTROLLER.get(),
                FusionChamberBlockEntity.PATTERN,
                Map.of(
                        'S', ERBlocks.SHIELDED_CASING.get().defaultBlockState(),
                        'A', ERBlocks.ARCANE_CASING.get().defaultBlockState(),
                        'G', ERBlocks.SHIELDED_GLASS.get().defaultBlockState(),
                        'F', ERBlocks.FUSION_MATRIX_CORE.get().defaultBlockState()
                ),
                Map.of(
                        new BlockPos(1, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.fusion_chamber"
        )));

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.of(
                EntropicResearch.id("/multiblock/extreme_assembler"),
                ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get(),
                ExtremeAssemblerBlockEntity.PATTERN,
                Map.of(
                        'S', ERBlocks.SHIELDED_CASING.get().defaultBlockState(),
                        'W', ERBlocks.CLEANROOM_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ARCANE_GLASS.get().defaultBlockState(),
                        'X', ERBlocks.EXTREME_ASSEMBLY_CORE.get().defaultBlockState()
                ),
                Map.of(
                        new BlockPos(1, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                "emi.entropic_research.multiblock.note.extreme_assembler"
        )));
    }
}
