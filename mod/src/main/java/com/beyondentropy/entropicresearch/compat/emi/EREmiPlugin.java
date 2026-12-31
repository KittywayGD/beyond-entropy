package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.client.IHasSideConfigWidget;
import com.beyondentropy.entropicresearch.client.SideConfigWidget;
import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import com.beyondentropy.entropicresearch.multiblock.accelerator.ParticleAcceleratorBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.bioreactor.BioreactorBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cryogenic.CryogenicPlantBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.exoticforge.ExoticForgeBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.petrochemical.PetrochemicalComplexBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.photolithography.PhotolithographyUnitBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.quantumstabilizer.QuantumStabilizerBlockEntity;
import com.beyondentropy.entropicresearch.recipe.BioreactorRecipe;
import com.beyondentropy.entropicresearch.recipe.BlastFurnaceRecipe;
import com.beyondentropy.entropicresearch.recipe.ChemicalReactorRecipe;
import com.beyondentropy.entropicresearch.recipe.CircuitAssemblerRecipe;
import com.beyondentropy.entropicresearch.recipe.CleanroomRecipe;
import com.beyondentropy.entropicresearch.recipe.ConvergenceRecipe;
import com.beyondentropy.entropicresearch.recipe.CrusherRecipe;
import com.beyondentropy.entropicresearch.recipe.CryogenicRecipe;
import com.beyondentropy.entropicresearch.recipe.DistillationRecipe;
import com.beyondentropy.entropicresearch.recipe.DnaSequencingRecipe;
import com.beyondentropy.entropicresearch.recipe.EntropyReversalRecipe;
import com.beyondentropy.entropicresearch.recipe.ExoticForgeRecipe;
import com.beyondentropy.entropicresearch.recipe.FluidWashingRecipe;
import com.beyondentropy.entropicresearch.recipe.MechanicalPressRecipe;
import com.beyondentropy.entropicresearch.recipe.ParticleAcceleratorRecipe;
import com.beyondentropy.entropicresearch.recipe.PetrochemicalRecipe;
import com.beyondentropy.entropicresearch.recipe.PhotolithographyRecipe;
import com.beyondentropy.entropicresearch.recipe.PlasmaSynthesisRecipe;
import com.beyondentropy.entropicresearch.recipe.QuantumStabilizerRecipe;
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
import dev.emi.emi.api.widget.Bounds;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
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

    public static final EmiRecipeCategory PETROCHEMICAL_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("petrochemical_processing"),
            EmiStack.of(ERBlocks.PETROCHEMICAL_CONTROLLER.get())
    );

    public static final EmiRecipeCategory PHOTOLITHOGRAPHY_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("photolithography"),
            EmiStack.of(ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get())
    );

    public static final EmiRecipeCategory CRYOGENIC_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("cryogenic_processing"),
            EmiStack.of(ERBlocks.CRYOGENIC_CONTROLLER.get())
    );

    public static final EmiRecipeCategory BIOREACTOR_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("bioreactor_processing"),
            EmiStack.of(ERBlocks.BIOREACTOR_CONTROLLER.get())
    );

    public static final EmiRecipeCategory PARTICLE_ACCELERATOR_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("particle_acceleration"),
            EmiStack.of(ERBlocks.ACCELERATOR_CONTROLLER.get())
    );

    public static final EmiRecipeCategory EXOTIC_FORGE_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("exotic_forging"),
            EmiStack.of(ERBlocks.EXOTIC_FORGE_CONTROLLER.get())
    );

    public static final EmiRecipeCategory QUANTUM_STABILIZER_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("quantum_stabilization"),
            EmiStack.of(ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get())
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

    public static final EmiRecipeCategory FUSION_CHAMBER_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("draconic_fusion_chamber"),
            EmiStack.of(ERBlocks.FUSION_CHAMBER_CONTROLLER.get())
    );

    public static final EmiRecipeCategory EXTREME_ASSEMBLER_CATEGORY = new EmiRecipeCategory(
            EntropicResearch.id("extreme_molecular_assembly"),
            EmiStack.of(ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get())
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
        registry.addCategory(PETROCHEMICAL_CATEGORY);
        registry.addCategory(PHOTOLITHOGRAPHY_CATEGORY);
        registry.addCategory(CRYOGENIC_CATEGORY);
        registry.addCategory(BIOREACTOR_CATEGORY);
        registry.addCategory(PARTICLE_ACCELERATOR_CATEGORY);
        registry.addCategory(EXOTIC_FORGE_CATEGORY);
        registry.addCategory(QUANTUM_STABILIZER_CATEGORY);
        registry.addCategory(CONVERGENCE_CATEGORY);
        registry.addCategory(PLASMA_SYNTHESIS_CATEGORY);
        registry.addCategory(ENTROPY_REVERSAL_CATEGORY);
        registry.addCategory(FUSION_CHAMBER_CATEGORY);
        registry.addCategory(EXTREME_ASSEMBLER_CATEGORY);
        registry.addCategory(BLAST_FURNACE_CATEGORY);
        registry.addCategory(RESEARCH_CATEGORY);
        registry.addCategory(SIEVE_CATEGORY);
        registry.addCategory(MULTIBLOCK_CATEGORY);

        // Zones d'exclusion pour le panneau latéral d'Auto-Output des machines mono-bloc
        registry.addGenericExclusionArea((screen, consumer) -> {
            if (screen instanceof IHasSideConfigWidget hasSideConfig) {
                SideConfigWidget widget = hasSideConfig.getSideConfigWidget();
                if (widget != null && widget.visible) {
                    consumer.accept(new Bounds(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight()));
                }
            }
        });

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
        registry.addWorkstation(PETROCHEMICAL_CATEGORY, EmiStack.of(ERBlocks.PETROCHEMICAL_CONTROLLER.get()));
        registry.addWorkstation(PETROCHEMICAL_CATEGORY, EmiStack.of(ERBlocks.PETROCHEMICAL_CORE.get()));
        registry.addWorkstation(PHOTOLITHOGRAPHY_CATEGORY, EmiStack.of(ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get()));
        registry.addWorkstation(PHOTOLITHOGRAPHY_CATEGORY, EmiStack.of(ERBlocks.PHOTOLITHOGRAPHY_CORE.get()));
        registry.addWorkstation(CRYOGENIC_CATEGORY, EmiStack.of(ERBlocks.CRYOGENIC_CONTROLLER.get()));
        registry.addWorkstation(CRYOGENIC_CATEGORY, EmiStack.of(ERBlocks.CRYOGENIC_CORE.get()));
        registry.addWorkstation(BIOREACTOR_CATEGORY, EmiStack.of(ERBlocks.BIOREACTOR_CONTROLLER.get()));
        registry.addWorkstation(BIOREACTOR_CATEGORY, EmiStack.of(ERBlocks.BIOREACTOR_CORE.get()));
        registry.addWorkstation(PARTICLE_ACCELERATOR_CATEGORY, EmiStack.of(ERBlocks.ACCELERATOR_CONTROLLER.get()));
        registry.addWorkstation(PARTICLE_ACCELERATOR_CATEGORY, EmiStack.of(ERBlocks.ACCELERATOR_CORE.get()));
        registry.addWorkstation(EXOTIC_FORGE_CATEGORY, EmiStack.of(ERBlocks.EXOTIC_FORGE_CONTROLLER.get()));
        registry.addWorkstation(EXOTIC_FORGE_CATEGORY, EmiStack.of(ERBlocks.EXOTIC_FORGE_CORE.get()));
        registry.addWorkstation(QUANTUM_STABILIZER_CATEGORY, EmiStack.of(ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get()));
        registry.addWorkstation(QUANTUM_STABILIZER_CATEGORY, EmiStack.of(ERBlocks.QUANTUM_STABILIZER_CORE.get()));
        registry.addWorkstation(CONVERGENCE_CATEGORY, EmiStack.of(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get()));
        registry.addWorkstation(CONVERGENCE_CATEGORY, EmiStack.of(ERBlocks.ARCANE_CASING.get()));
        registry.addWorkstation(PLASMA_SYNTHESIS_CATEGORY, EmiStack.of(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get()));
        registry.addWorkstation(PLASMA_SYNTHESIS_CATEGORY, EmiStack.of(ERBlocks.SHIELDED_CASING.get()));
        registry.addWorkstation(ENTROPY_REVERSAL_CATEGORY, EmiStack.of(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get()));
        registry.addWorkstation(ENTROPY_REVERSAL_CATEGORY, EmiStack.of(ERBlocks.ENTROPIC_CASING.get()));
        registry.addWorkstation(FUSION_CHAMBER_CATEGORY, EmiStack.of(ERBlocks.FUSION_CHAMBER_CONTROLLER.get()));
        registry.addWorkstation(FUSION_CHAMBER_CATEGORY, EmiStack.of(ERBlocks.FUSION_MATRIX_CORE.get()));
        registry.addWorkstation(EXTREME_ASSEMBLER_CATEGORY, EmiStack.of(ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get()));
        registry.addWorkstation(EXTREME_ASSEMBLER_CATEGORY, EmiStack.of(ERBlocks.EXTREME_ASSEMBLY_CORE.get()));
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
            registry.addRecipe(new MultiblockEmiRecipe(
                    DISTILLATION_TOWER_CATEGORY, holder.id(), holder.value(), "5x9x5", 0xFF404040));
        }

        for (RecipeHolder<CleanroomRecipe> holder : manager.getAllRecipesFor(ERRecipes.CLEANROOM_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    CLEANROOM_CATEGORY, holder.id(), holder.value(), "9x4x7", 0xFF37474F));
        }

        for (RecipeHolder<PetrochemicalRecipe> holder : manager.getAllRecipesFor(ERRecipes.PETROCHEMICAL_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    PETROCHEMICAL_CATEGORY, holder.id(), holder.value(), "11x7x7", 0xFFD84315));
        }

        for (RecipeHolder<PhotolithographyRecipe> holder : manager.getAllRecipesFor(ERRecipes.PHOTOLITHOGRAPHY_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    PHOTOLITHOGRAPHY_CATEGORY, holder.id(), holder.value(), "7x7x11", 0xFF0277BD));
        }

        for (RecipeHolder<CryogenicRecipe> holder : manager.getAllRecipesFor(ERRecipes.CRYOGENIC_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    CRYOGENIC_CATEGORY, holder.id(), holder.value(), "13x7x9", 0xFF0288D1));
        }

        for (RecipeHolder<BioreactorRecipe> holder : manager.getAllRecipesFor(ERRecipes.BIOREACTOR_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    BIOREACTOR_CATEGORY, holder.id(), holder.value(), "13x9x13", 0xFF1B5E20));
        }

        for (RecipeHolder<ParticleAcceleratorRecipe> holder : manager.getAllRecipesFor(ERRecipes.PARTICLE_ACCELERATOR_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    PARTICLE_ACCELERATOR_CATEGORY, holder.id(), holder.value(), "31x7x31", 0xFF283593));
        }

        for (RecipeHolder<ExoticForgeRecipe> holder : manager.getAllRecipesFor(ERRecipes.EXOTIC_FORGE_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    EXOTIC_FORGE_CATEGORY, holder.id(), holder.value(), "19x23x19", 0xFFBF360C));
        }

        for (RecipeHolder<QuantumStabilizerRecipe> holder : manager.getAllRecipesFor(ERRecipes.QUANTUM_STABILIZER_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    QUANTUM_STABILIZER_CATEGORY, holder.id(), holder.value(), "31x37x31", 0xFF4A148C));
        }

        for (RecipeHolder<ConvergenceRecipe> holder : manager.getAllRecipesFor(ERRecipes.CONVERGENCE_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    CONVERGENCE_CATEGORY, holder.id(), holder.value(), "11x9x11", 0xFF6B21A8));
        }

        for (RecipeHolder<PlasmaSynthesisRecipe> holder : manager.getAllRecipesFor(ERRecipes.PLASMA_SYNTHESIS_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    PLASMA_SYNTHESIS_CATEGORY, holder.id(), holder.value(), "11x13x11", 0xFF0369A1));
        }

        for (RecipeHolder<EntropyReversalRecipe> holder : manager.getAllRecipesFor(ERRecipes.ENTROPY_REVERSAL_TYPE.get())) {
            registry.addRecipe(new MultiblockEmiRecipe(
                    ENTROPY_REVERSAL_CATEGORY, holder.id(), holder.value(), "65x49x65", 0xFFCA8A04));
        }

        for (RecipeHolder<BlastFurnaceRecipe> holder : manager.getAllRecipesFor(ERRecipes.BLAST_FURNACE_TYPE.get())) {
            registry.addRecipe(new BlastFurnaceEmiRecipe(holder.id(), holder.value()));
        }

        for (RecipeHolder<SieveRecipe> holder : manager.getAllRecipesFor(ERRecipes.SIEVE_TYPE.get())) {
            registry.addRecipe(new SieveEmiRecipe(holder.id(), holder.value()));
        }

        // 3b. Recettes externes automatisées par nos multiblocks (Chambre de Fusion Draconique & Assembleur Transfini)
        HolderLookup.Provider registries = resolveClientRegistries();
        List<ExternalRecipeBridge.FusionEntry> fusionRecipes =
                ExternalRecipeBridge.collectFusionRecipes(manager, registries);
        for (ExternalRecipeBridge.FusionEntry entry : fusionRecipes) {
            registry.addRecipe(ExternalMultiblockEmiRecipe.forFusion(
                    FUSION_CHAMBER_CATEGORY,
                    EntropicResearch.id("/fusion_chamber/" + entry.id().getNamespace() + "/" + entry.id().getPath()),
                    entry
            ));
        }
        List<ExternalRecipeBridge.ExtremeTableEntry> extremeRecipes =
                ExternalRecipeBridge.collectExtremeTableRecipes(manager, registries);
        for (ExternalRecipeBridge.ExtremeTableEntry entry : extremeRecipes) {
            registry.addRecipe(ExternalMultiblockEmiRecipe.forExtreme(
                    EXTREME_ASSEMBLER_CATEGORY,
                    EntropicResearch.id("/extreme_assembler/" + entry.id().getNamespace() + "/" + entry.id().getPath()),
                    entry
            ));
        }
        if (!fusionRecipes.isEmpty() || !extremeRecipes.isEmpty()) {
            EntropicResearch.LOGGER.info(
                    "EREmiPlugin: registered {} Draconic Fusion Chamber recipes and {} Extreme Molecular Assembler recipes in EMI.",
                    fusionRecipes.size(),
                    extremeRecipes.size()
            );
        }

        // 4. Nœuds de recherche consultables dans EMI
        for (ResearchDefinition research : ERResearches.all()) {
            registry.addRecipe(new ResearchEmiRecipe(research));
        }

        // 5. Previews 3D interactives des structures multiblocks dans EMI (Entropic Research + Mekanism + OmniSequence)
        registerMultiblockPreviews(registry);
        ExternalMultiblockPreviews.registerAll(registry);
    }

    @org.jetbrains.annotations.Nullable
    private static HolderLookup.Provider resolveClientRegistries() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            return mc.level.registryAccess();
        }
        if (mc.getConnection() != null) {
            return mc.getConnection().registryAccess();
        }
        return null;
    }

    private static void registerMultiblockPreviews(EmiRegistry registry) {
        // Source unique de vérité : chaque preview EMI 3D est générée directement depuis MultiblockBlueprints
        Object[][] erMultiblocks = {
                { ERBlocks.BLAST_FURNACE_CONTROLLER.get(), "blast_furnace" },
                { ERBlocks.DISTILLATION_TOWER_CONTROLLER.get(), "distillation_tower" },
                { ERBlocks.CLEANROOM_CONTROLLER.get(), "cleanroom" },
                { ERBlocks.PETROCHEMICAL_CONTROLLER.get(), "petrochemical_complex" },
                { ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get(), "photolithography_unit" },
                { ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get(), "convergence_chamber" },
                { ERBlocks.CRYOGENIC_CONTROLLER.get(), "cryogenic_plant" },
                { ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get(), "plasma_synthesizer" },
                { ERBlocks.BIOREACTOR_CONTROLLER.get(), "technomagic_bioreactor" },
                { ERBlocks.ACCELERATOR_CONTROLLER.get(), "particle_accelerator" },
                { ERBlocks.EXOTIC_FORGE_CONTROLLER.get(), "exotic_matter_forge" },
                { ERBlocks.FUSION_CHAMBER_CONTROLLER.get(), "fusion_chamber" },
                { ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get(), "extreme_assembler" },
                { ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get(), "quantum_stabilizer" },
                { ERBlocks.ENTROPY_REVERSER_CONTROLLER.get(), "entropy_reverser" }
        };
        for (Object[] entry : erMultiblocks) {
            net.minecraft.world.level.block.Block ctrl = (net.minecraft.world.level.block.Block) entry[0];
            String key = (String) entry[1];
            com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprints.findByAnchor(ctrl).ifPresent(bp ->
                    registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.fromBlueprint(
                            EntropicResearch.id("/multiblock/" + key),
                            bp,
                            "emi.entropic_research.multiblock.note." + key
                    )))
            );
        }
    }
}
