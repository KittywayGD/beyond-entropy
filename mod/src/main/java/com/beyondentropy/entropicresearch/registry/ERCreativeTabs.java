package com.beyondentropy.entropicresearch.registry;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ERCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EntropicResearch.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + EntropicResearch.MOD_ID + ".main"))
                    .icon(() -> new ItemStack(ERMaterials.BRONZE.requireItem(MaterialForm.INGOT).get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ERItems.FORGE_HAMMER.get());
                        output.accept(ERItems.MULTIBLOCK_BUILDER.get());
                        output.accept(ERItems.COPPER_COIL.get());
                        output.accept(ERItems.ELECTRIC_MOTOR.get());
                        output.accept(ERItems.BASIC_CIRCUIT.get());
                        output.accept(ERItems.CHEMICAL_CATALYST.get());
                        output.accept(ERItems.POLYMER_PELLET.get());
                        output.accept(ERItems.POLYMER_SHEET.get());
                        output.accept(ERItems.DNA_SAMPLE_EMPTY.get());
                        output.accept(ERItems.DNA_SAMPLE_SEQUENCED.get());
                        output.accept(ERItems.NEURAL_DATA_CORE.get());
                        output.accept(ERItems.MONOCRYSTAL_SILICON_BOULE.get());
                        output.accept(ERItems.SILICON_WAFER.get());
                        output.accept(ERItems.ETCHED_WAFER.get());
                        output.accept(ERItems.LOGIC_DIE.get());
                        output.accept(ERItems.MICROPROCESSOR_T4.get());
                        output.accept(ERItems.LITHOGRAPHY_MASK.get());
                        output.accept(ERItems.ARCANE_SUBSTRATE.get());
                        output.accept(ERItems.ARCANE_PROCESSOR_T5.get());
                        output.accept(ERItems.ENTROPIC_INFUSION_MATRIX.get());
                        output.accept(ERItems.CONVERGENCE_CORE_T5.get());
                        output.accept(ERItems.ENRICHED_ACTINIDE_PELLET.get());
                        output.accept(ERItems.STABILIZED_PLASMA_CELL.get());
                        output.accept(ERItems.ANTIMATTER_CATALYST.get());
                        output.accept(ERItems.SINGULARITY_CONDUIT_T6.get());
                        output.accept(ERItems.NANOCARBON_LATTICE.get());
                        output.accept(ERItems.PHOTONIC_WAFER_T7.get());
                        output.accept(ERItems.NANO_PROCESSOR_T7.get());
                        output.accept(ERItems.ORBITAL_ALLOY_T8.get());
                        output.accept(ERItems.CRYOGENIC_QUANTUM_CHIP.get());
                        output.accept(ERItems.STELLAR_NAVIGATION_CORE_T8.get());
                        output.accept(ERItems.DRACONIC_RESONANCE_COIL.get());
                        output.accept(ERItems.CHAOTIC_FLUX_STABILIZER.get());
                        output.accept(ERItems.DRACONIC_SINGULARITY_CORE_T9.get());
                        output.accept(ERItems.NEUTRONIUM_WAFER.get());
                        output.accept(ERItems.TRANSFINITE_LOGIC_CUBE.get());
                        output.accept(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get());
                        output.accept(ERItems.EVENT_HORIZON_SHARD.get());
                        output.accept(ERItems.ENTROPIC_INVERSION_CELL.get());
                        output.accept(ERItems.CHRONOS_STABILIZER_T11.get());
                        output.accept(ERItems.ZERO_ENTROPY_CRYSTAL.get());
                        output.accept(ERItems.OMNIVERSAL_ARCHIVE.get());
                        output.accept(ERItems.HEART_OF_BEYOND_ENTROPY.get());
                        output.accept(ERItems.SPEED_UPGRADE.get());
                        output.accept(ERItems.EFFICIENCY_UPGRADE.get());
                        output.accept(ERItems.PARALLEL_UPGRADE_T1.get());
                        output.accept(ERItems.PARALLEL_UPGRADE_T2.get());
                        output.accept(ERItems.PARALLEL_UPGRADE_T3.get());
                        output.accept(ERItems.PARALLEL_UPGRADE_T4.get());
                        output.accept(ERItems.INDUSTRIAL_PISTON.get());
                        output.accept(ERItems.PRECISION_PUMP.get());
                        output.accept(ERItems.LITHOGRAPHY_LENS.get());
                        output.accept(ERItems.QUANTUM_COIL.get());
                        output.accept(ERItems.STELLAR_EMITTER.get());
                        output.accept(ERItems.MUTAGENIC_ENZYME.get());
                        output.accept(ERItems.ARCANE_MYCELIUM_CULTURE.get());
                        output.accept(ERItems.DRACONIC_GENOME_STRAND.get());
                        output.accept(ERItems.SINGULARITY_METALLURGY.get());
                        output.accept(ERItems.SINGULARITY_CHEMISTRY.get());
                        output.accept(ERItems.SINGULARITY_MICROELECTRONICS.get());
                        output.accept(ERItems.SINGULARITY_ARCANA.get());
                        output.accept(ERItems.SINGULARITY_GENETICS.get());
                        output.accept(ERItems.SINGULARITY_SIMULATION.get());
                        output.accept(ERItems.SINGULARITY_NUCLEAR.get());
                        output.accept(ERItems.SINGULARITY_ORBITAL.get());
                        output.accept(ERFluids.STEAM_BUCKET.get());
                        output.accept(ERFluids.SOLVENT_BUCKET.get());
                        output.accept(ERFluids.PHOTORESIST_BUCKET.get());
                        output.accept(ERFluids.LUBRICANT_BUCKET.get());
                        output.accept(ERBlocks.RESEARCH_BENCH.get());
                        output.accept(ERBlocks.ENTROPIC_SIEVE.get());
                        output.accept(ERBlocks.CRUSHED_DUST.get());
                        output.accept(ERBlocks.SOLID_GENERATOR.get());
                        output.accept(ERBlocks.STEAM_BOILER.get());
                        output.accept(ERBlocks.STEAM_TURBINE.get());
                        output.accept(ERBlocks.WATER_PUMP.get());
                        output.accept(ERBlocks.CRUSHER.get());
                        output.accept(ERBlocks.MECHANICAL_PRESS.get());
                        output.accept(ERBlocks.FLUID_WASHER.get());
                        output.accept(ERBlocks.CIRCUIT_ASSEMBLER.get());
                        output.accept(ERBlocks.CHEMICAL_REACTOR.get());
                        output.accept(ERBlocks.DNA_SEQUENCER.get());
                        output.accept(ERBlocks.BLAST_FURNACE_CONTROLLER.get());
                        output.accept(ERBlocks.FIREBRICK_CASING.get());
                        output.accept(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get());
                        output.accept(ERBlocks.INDUSTRIAL_STEEL_CASING.get());
                        output.accept(ERBlocks.CLEANROOM_CONTROLLER.get());
                        output.accept(ERBlocks.CLEANROOM_CASING.get());
                        output.accept(ERBlocks.CLEANROOM_GLASS.get());
                        output.accept(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get());
                        output.accept(ERBlocks.ARCANE_CASING.get());
                        output.accept(ERBlocks.ARCANE_GLASS.get());
                        output.accept(ERBlocks.ARCANE_FOCUS_CORE.get());
                        output.accept(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get());
                        output.accept(ERBlocks.SHIELDED_CASING.get());
                        output.accept(ERBlocks.SHIELDED_GLASS.get());
                        output.accept(ERBlocks.PLASMA_CONTAINMENT_CORE.get());
                        output.accept(ERBlocks.FUSION_CHAMBER_CONTROLLER.get());
                        output.accept(ERBlocks.FUSION_MATRIX_CORE.get());
                        output.accept(ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get());
                        output.accept(ERBlocks.EXTREME_ASSEMBLY_CORE.get());
                        output.accept(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get());
                        output.accept(ERBlocks.ENTROPIC_CASING.get());
                        output.accept(ERBlocks.ENTROPIC_GLASS.get());
                        output.accept(ERBlocks.SINGULARITY_STABILIZER_CORE.get());
                        output.accept(ERBlocks.ITEM_INPUT_PORT.get());
                        output.accept(ERBlocks.ITEM_OUTPUT_PORT.get());
                        output.accept(ERBlocks.FLUID_INPUT_PORT.get());
                        output.accept(ERBlocks.FLUID_OUTPUT_PORT.get());
                        output.accept(ERBlocks.ENERGY_INPUT_PORT.get());

                        for (MaterialEntry material : ERMaterials.all()) {
                            material.items().values().forEach(item -> output.accept(item.get()));
                            material.blocks().values().forEach(block -> output.accept(block.get()));
                        }
                    })
                    .build()
    );

    private ERCreativeTabs() {}

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}
