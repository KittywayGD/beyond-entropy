package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.registry.ERItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class ERItemModelProvider extends ItemModelProvider {
    public ERItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EntropicResearch.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        handheldItem(ERItems.FORGE_HAMMER.get());
        handheldItem(ERItems.MULTIBLOCK_BUILDER.get());
        basicItem(ERItems.COPPER_COIL.get());
        basicItem(ERItems.ELECTRIC_MOTOR.get());
        basicItem(ERItems.BASIC_CIRCUIT.get());
        basicItem(ERItems.CHEMICAL_CATALYST.get());
        basicItem(ERItems.POLYMER_PELLET.get());
        basicItem(ERItems.POLYMER_SHEET.get());
        basicItem(ERItems.DNA_SAMPLE_EMPTY.get());
        basicItem(ERItems.DNA_SAMPLE_SEQUENCED.get());
        basicItem(ERItems.NEURAL_DATA_CORE.get());
        basicItem(ERItems.MONOCRYSTAL_SILICON_BOULE.get());
        basicItem(ERItems.SILICON_WAFER.get());
        basicItem(ERItems.ETCHED_WAFER.get());
        basicItem(ERItems.LOGIC_DIE.get());
        basicItem(ERItems.MICROPROCESSOR_T4.get());
        basicItem(ERItems.LITHOGRAPHY_MASK.get());
        basicItem(ERItems.ARCANE_SUBSTRATE.get());
        basicItem(ERItems.ARCANE_PROCESSOR_T5.get());
        basicItem(ERItems.ENTROPIC_INFUSION_MATRIX.get());
        basicItem(ERItems.CONVERGENCE_CORE_T5.get());
        basicItem(ERItems.ENRICHED_ACTINIDE_PELLET.get());
        basicItem(ERItems.STABILIZED_PLASMA_CELL.get());
        basicItem(ERItems.ANTIMATTER_CATALYST.get());
        basicItem(ERItems.SINGULARITY_CONDUIT_T6.get());
        basicItem(ERItems.NANOCARBON_LATTICE.get());
        basicItem(ERItems.PHOTONIC_WAFER_T7.get());
        basicItem(ERItems.NANO_PROCESSOR_T7.get());
        basicItem(ERItems.ORBITAL_ALLOY_T8.get());
        basicItem(ERItems.CRYOGENIC_QUANTUM_CHIP.get());
        basicItem(ERItems.STELLAR_NAVIGATION_CORE_T8.get());
        basicItem(ERItems.DRACONIC_RESONANCE_COIL.get());
        basicItem(ERItems.CHAOTIC_FLUX_STABILIZER.get());
        basicItem(ERItems.DRACONIC_SINGULARITY_CORE_T9.get());
        basicItem(ERItems.NEUTRONIUM_WAFER.get());
        basicItem(ERItems.TRANSFINITE_LOGIC_CUBE.get());
        basicItem(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get());
        basicItem(ERItems.EVENT_HORIZON_SHARD.get());
        basicItem(ERItems.ENTROPIC_INVERSION_CELL.get());
        basicItem(ERItems.CHRONOS_STABILIZER_T11.get());
        basicItem(ERItems.ZERO_ENTROPY_CRYSTAL.get());
        basicItem(ERItems.OMNIVERSAL_ARCHIVE.get());
        basicItem(ERItems.HEART_OF_BEYOND_ENTROPY.get());
        basicItem(ERItems.SPEED_UPGRADE.get());
        basicItem(ERItems.EFFICIENCY_UPGRADE.get());
        basicItem(ERItems.PARALLEL_UPGRADE_T1.get());
        basicItem(ERItems.PARALLEL_UPGRADE_T2.get());
        basicItem(ERItems.PARALLEL_UPGRADE_T3.get());
        basicItem(ERItems.PARALLEL_UPGRADE_T4.get());
        basicItem(ERItems.INDUSTRIAL_PISTON.get());
        basicItem(ERItems.PRECISION_PUMP.get());
        basicItem(ERItems.LITHOGRAPHY_LENS.get());
        basicItem(ERItems.QUANTUM_COIL.get());
        basicItem(ERItems.STELLAR_EMITTER.get());
        basicItem(ERItems.MUTAGENIC_ENZYME.get());
        basicItem(ERItems.ARCANE_MYCELIUM_CULTURE.get());
        basicItem(ERItems.DRACONIC_GENOME_STRAND.get());
        basicItem(ERItems.SINGULARITY_METALLURGY.get());
        basicItem(ERItems.SINGULARITY_CHEMISTRY.get());
        basicItem(ERItems.SINGULARITY_MICROELECTRONICS.get());
        basicItem(ERItems.SINGULARITY_ARCANA.get());
        basicItem(ERItems.SINGULARITY_GENETICS.get());
        basicItem(ERItems.SINGULARITY_SIMULATION.get());
        basicItem(ERItems.SINGULARITY_NUCLEAR.get());
        basicItem(ERItems.SINGULARITY_ORBITAL.get());
        basicItem(ERFluids.STEAM_BUCKET.get());
        basicItem(ERFluids.SOLVENT_BUCKET.get());
        basicItem(ERFluids.PHOTORESIST_BUCKET.get());
        basicItem(ERFluids.LUBRICANT_BUCKET.get());
        for (MaterialEntry material : ERMaterials.all()) {
            material.items().values().forEach(item -> basicItem(item.get()));
        }
    }
}
