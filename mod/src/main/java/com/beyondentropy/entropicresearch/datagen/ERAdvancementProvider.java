package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.advancement.MultiblockFormedTrigger;
import com.beyondentropy.entropicresearch.advancement.ResearchCompletedTrigger;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.multiblock.accelerator.ParticleAcceleratorBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.bioreactor.BioreactorBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cryogenic.CryogenicPlantBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.exoticforge.ExoticForgeBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.petrochemical.PetrochemicalComplexBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.photolithography.PhotolithographyUnitBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.quantumstabilizer.QuantumStabilizerBlockEntity;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import com.beyondentropy.entropicresearch.research.ERResearches;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Génère les Advancements vanilla d'Entropic Research (CORE-14)
 * utilisables directement comme objectifs dans FTB Quests.
 */
public final class ERAdvancementProvider extends AdvancementProvider {
    public ERAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries,
            ExistingFileHelper existingFileHelper
    ) {
        super(output, registries, existingFileHelper, List.of(new Generator()));
    }

    private static final class Generator implements AdvancementGenerator {
        @Override
        public void generate(
                HolderLookup.Provider registries,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper
        ) {
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.RESEARCH_BENCH.get()),
                            Component.translatable("advancement.entropic_research.root.title"),
                            Component.translatable("advancement.entropic_research.root.desc"),
                            Optional.of(ResourceLocation.fromNamespaceAndPath(
                                    EntropicResearch.MOD_ID, "textures/block/firebrick_casing.png")),
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    ))
                    .addCriterion("has_bench", InventoryChangeTrigger.TriggerInstance.hasItems(ERBlocks.RESEARCH_BENCH.get()))
                    .save(saver, EntropicResearch.id("root").toString());

            AdvancementHolder primitiveResearch = Advancement.Builder.advancement()
                    .parent(root)
                    .display(new DisplayInfo(
                            new ItemStack(ERMaterials.BRONZE.requireItem(MaterialForm.INGOT).get()),
                            Component.translatable("advancement.entropic_research.primitive_metallurgy.title"),
                            Component.translatable("advancement.entropic_research.primitive_metallurgy.desc"),
                            Optional.empty(),
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_primitive_metallurgy",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.PRIMITIVE_METALLURGY.id())
                    )
                    .save(saver, EntropicResearch.id("t0/primitive_metallurgy").toString());

            AdvancementHolder blastFormed = Advancement.Builder.advancement()
                    .parent(primitiveResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.BLAST_FURNACE_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.blast_furnace_formed.title"),
                            Component.translatable("advancement.entropic_research.blast_furnace_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_blast_furnace",
                            MultiblockFormedTrigger.TriggerInstance.of(BlastFurnaceControllerBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t1/blast_furnace_formed").toString());

            AdvancementHolder steelResearch = Advancement.Builder.advancement()
                    .parent(blastFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERMaterials.STEEL.requireItem(MaterialForm.INGOT).get()),
                            Component.translatable("advancement.entropic_research.steel_metallurgy.title"),
                            Component.translatable("advancement.entropic_research.steel_metallurgy.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_steel_metallurgy",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.STEEL_METALLURGY.id())
                    )
                    .save(saver, EntropicResearch.id("t1/steel_metallurgy").toString());

            AdvancementHolder electrificationResearch = Advancement.Builder.advancement()
                    .parent(steelResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.BASIC_CIRCUIT.get()),
                            Component.translatable("advancement.entropic_research.early_electrification.title"),
                            Component.translatable("advancement.entropic_research.early_electrification.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_early_electrification",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.EARLY_ELECTRIFICATION.id())
                    )
                    .save(saver, EntropicResearch.id("t2/early_electrification").toString());

            AdvancementHolder polymerResearch = Advancement.Builder.advancement()
                    .parent(electrificationResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.POLYMER_SHEET.get()),
                            Component.translatable("advancement.entropic_research.polymer_chemistry.title"),
                            Component.translatable("advancement.entropic_research.polymer_chemistry.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_polymer_chemistry",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.POLYMER_CHEMISTRY.id())
                    )
                    .save(saver, EntropicResearch.id("t3/polymer_chemistry").toString());

            AdvancementHolder bioNeuralResearch = Advancement.Builder.advancement()
                    .parent(polymerResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.DNA_SAMPLE_SEQUENCED.get()),
                            Component.translatable("advancement.entropic_research.dna_sequencing_intro.title"),
                            Component.translatable("advancement.entropic_research.dna_sequencing_intro.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_dna_sequencing_intro",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.DNA_SEQUENCING_INTRO.id())
                    )
                    .save(saver, EntropicResearch.id("t3/dna_sequencing_intro").toString());

            AdvancementHolder distillationFormed = Advancement.Builder.advancement()
                    .parent(polymerResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.distillation_tower_formed.title"),
                            Component.translatable("advancement.entropic_research.distillation_tower_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_distillation_tower",
                            MultiblockFormedTrigger.TriggerInstance.of(DistillationTowerBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t3/distillation_tower_formed").toString());

            Advancement.Builder.advancement()
                    .parent(distillationFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.PETROCHEMICAL_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.petrochemical_complex_formed.title"),
                            Component.translatable("advancement.entropic_research.petrochemical_complex_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_petrochemical_complex",
                            MultiblockFormedTrigger.TriggerInstance.of(PetrochemicalComplexBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t3/petrochemical_complex_formed").toString());

            AdvancementHolder cleanroomFormed = Advancement.Builder.advancement()
                    .parent(distillationFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.CLEANROOM_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.cleanroom_formed.title"),
                            Component.translatable("advancement.entropic_research.cleanroom_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_cleanroom",
                            MultiblockFormedTrigger.TriggerInstance.of(CleanroomBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t4/cleanroom_formed").toString());

            Advancement.Builder.advancement()
                    .parent(cleanroomFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.photolithography_unit_formed.title"),
                            Component.translatable("advancement.entropic_research.photolithography_unit_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_photolithography_unit",
                            MultiblockFormedTrigger.TriggerInstance.of(PhotolithographyUnitBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t4/photolithography_unit_formed").toString());

            AdvancementHolder siliconResearch = Advancement.Builder.advancement()
                    .parent(cleanroomFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.MICROPROCESSOR_T4.get()),
                            Component.translatable("advancement.entropic_research.silicon_microelectronics.title"),
                            Component.translatable("advancement.entropic_research.silicon_microelectronics.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_silicon_microelectronics",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.SILICON_MICROELECTRONICS.id())
                    )
                    .save(saver, EntropicResearch.id("t4/silicon_microelectronics").toString());

            AdvancementHolder convergenceFormed = Advancement.Builder.advancement()
                    .parent(siliconResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.convergence_chamber_formed.title"),
                            Component.translatable("advancement.entropic_research.convergence_chamber_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_convergence_chamber",
                            MultiblockFormedTrigger.TriggerInstance.of(ConvergenceChamberBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t5/convergence_chamber_formed").toString());

            Advancement.Builder.advancement()
                    .parent(convergenceFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.CRYOGENIC_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.cryogenic_plant_formed.title"),
                            Component.translatable("advancement.entropic_research.cryogenic_plant_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_cryogenic_plant",
                            MultiblockFormedTrigger.TriggerInstance.of(CryogenicPlantBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t5/cryogenic_plant_formed").toString());

            AdvancementHolder arcaneResearch = Advancement.Builder.advancement()
                    .parent(convergenceFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.CONVERGENCE_CORE_T5.get()),
                            Component.translatable("advancement.entropic_research.arcane_convergence.title"),
                            Component.translatable("advancement.entropic_research.arcane_convergence.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_arcane_convergence",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.ARCANE_CONVERGENCE.id())
                    )
                    .save(saver, EntropicResearch.id("t5/arcane_convergence").toString());

            AdvancementHolder plasmaFormed = Advancement.Builder.advancement()
                    .parent(arcaneResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.plasma_synthesizer_formed.title"),
                            Component.translatable("advancement.entropic_research.plasma_synthesizer_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_plasma_synthesizer",
                            MultiblockFormedTrigger.TriggerInstance.of(PlasmaSynthesizerBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t6/plasma_synthesizer_formed").toString());

            Advancement.Builder.advancement()
                    .parent(plasmaFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.BIOREACTOR_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.bioreactor_formed.title"),
                            Component.translatable("advancement.entropic_research.bioreactor_formed.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_technomagic_bioreactor",
                            MultiblockFormedTrigger.TriggerInstance.of(BioreactorBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t6/bioreactor_formed").toString());

            AdvancementHolder highEnergyResearch = Advancement.Builder.advancement()
                    .parent(plasmaFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.SINGULARITY_CONDUIT_T6.get()),
                            Component.translatable("advancement.entropic_research.high_energy_physics.title"),
                            Component.translatable("advancement.entropic_research.high_energy_physics.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_high_energy_physics",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.HIGH_ENERGY_PHYSICS.id())
                    )
                    .save(saver, EntropicResearch.id("t6/high_energy_physics").toString());

            AdvancementHolder nanoResearch = Advancement.Builder.advancement()
                    .parent(highEnergyResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.NANO_PROCESSOR_T7.get()),
                            Component.translatable("advancement.entropic_research.nanoscale_photonics.title"),
                            Component.translatable("advancement.entropic_research.nanoscale_photonics.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_nanoscale_photonics",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.NANOSCALE_PHOTONICS.id())
                    )
                    .save(saver, EntropicResearch.id("t7/nanoscale_photonics").toString());

            Advancement.Builder.advancement()
                    .parent(nanoResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.ACCELERATOR_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.particle_accelerator_formed.title"),
                            Component.translatable("advancement.entropic_research.particle_accelerator_formed.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_particle_accelerator",
                            MultiblockFormedTrigger.TriggerInstance.of(ParticleAcceleratorBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t7/particle_accelerator_formed").toString());

            AdvancementHolder orbitalResearch = Advancement.Builder.advancement()
                    .parent(nanoResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.STELLAR_NAVIGATION_CORE_T8.get()),
                            Component.translatable("advancement.entropic_research.interplanetary_logistics.title"),
                            Component.translatable("advancement.entropic_research.interplanetary_logistics.desc"),
                            Optional.empty(),
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_interplanetary_logistics",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.INTERPLANETARY_LOGISTICS.id())
                    )
                    .save(saver, EntropicResearch.id("t8/interplanetary_logistics").toString());

            Advancement.Builder.advancement()
                    .parent(orbitalResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.EXOTIC_FORGE_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.exotic_forge_formed.title"),
                            Component.translatable("advancement.entropic_research.exotic_forge_formed.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_exotic_matter_forge",
                            MultiblockFormedTrigger.TriggerInstance.of(ExoticForgeBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t9/exotic_forge_formed").toString());

            AdvancementHolder draconicResearch = Advancement.Builder.advancement()
                    .parent(orbitalResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.DRACONIC_SINGULARITY_CORE_T9.get()),
                            Component.translatable("advancement.entropic_research.chaotic_energy_mastery.title"),
                            Component.translatable("advancement.entropic_research.chaotic_energy_mastery.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_chaotic_energy_mastery",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.CHAOTIC_ENERGY_MASTERY.id())
                    )
                    .save(saver, EntropicResearch.id("t9/chaotic_energy_mastery").toString());

            AdvancementHolder transfiniteResearch = Advancement.Builder.advancement()
                    .parent(draconicResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get()),
                            Component.translatable("advancement.entropic_research.transfinite_computation.title"),
                            Component.translatable("advancement.entropic_research.transfinite_computation.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_transfinite_computation",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.TRANSFINITE_COMPUTATION.id())
                    )
                    .save(saver, EntropicResearch.id("t10/transfinite_computation").toString());

            Advancement.Builder.advancement()
                    .parent(transfiniteResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.quantum_stabilizer_formed.title"),
                            Component.translatable("advancement.entropic_research.quantum_stabilizer_formed.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_quantum_stabilizer",
                            MultiblockFormedTrigger.TriggerInstance.of(QuantumStabilizerBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t10/quantum_stabilizer_formed").toString());

            AdvancementHolder horizonResearch = Advancement.Builder.advancement()
                    .parent(transfiniteResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.CHRONOS_STABILIZER_T11.get()),
                            Component.translatable("advancement.entropic_research.event_horizon_mechanics.title"),
                            Component.translatable("advancement.entropic_research.event_horizon_mechanics.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_event_horizon_mechanics",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.EVENT_HORIZON_MECHANICS.id())
                    )
                    .save(saver, EntropicResearch.id("t11/event_horizon_mechanics").toString());

            AdvancementHolder reverserFormed = Advancement.Builder.advancement()
                    .parent(horizonResearch)
                    .display(new DisplayInfo(
                            new ItemStack(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get()),
                            Component.translatable("advancement.entropic_research.entropy_reverser_formed.title"),
                            Component.translatable("advancement.entropic_research.entropy_reverser_formed.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "formed_entropy_reverser",
                            MultiblockFormedTrigger.TriggerInstance.of(EntropyReverserBlockEntity.MULTIBLOCK_ID)
                    )
                    .save(saver, EntropicResearch.id("t12/entropy_reverser_formed").toString());

            Advancement.Builder.advancement()
                    .parent(reverserFormed)
                    .display(new DisplayInfo(
                            new ItemStack(ERItems.HEART_OF_BEYOND_ENTROPY.get()),
                            Component.translatable("advancement.entropic_research.beyond_entropy.title"),
                            Component.translatable("advancement.entropic_research.beyond_entropy.desc"),
                            Optional.empty(),
                            AdvancementType.CHALLENGE,
                            true,
                            true,
                            false
                    ))
                    .addCriterion(
                            "completed_beyond_entropy",
                            ResearchCompletedTrigger.TriggerInstance.of(ERResearches.BEYOND_ENTROPY.id())
                    )
                    .save(saver, EntropicResearch.id("t12/beyond_entropy").toString());
        }
    }
}
