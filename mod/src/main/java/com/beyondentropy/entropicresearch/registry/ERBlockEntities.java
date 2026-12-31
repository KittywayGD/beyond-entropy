package com.beyondentropy.entropicresearch.registry;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.MECraftingTreeAnalyzerBlockEntity;
import com.beyondentropy.entropicresearch.machine.assembler.CircuitAssemblerBlockEntity;
import com.beyondentropy.entropicresearch.machine.crusher.CrusherBlockEntity;
import com.beyondentropy.entropicresearch.machine.dna.DnaSequencerBlockEntity;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorBlockEntity;
import com.beyondentropy.entropicresearch.machine.press.MechanicalPressBlockEntity;
import com.beyondentropy.entropicresearch.machine.pump.WaterPumpBlockEntity;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineBlockEntity;
import com.beyondentropy.entropicresearch.machine.washer.FluidWasherBlockEntity;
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
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.EnergyPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.RedstonePortBlockEntity;
import com.beyondentropy.entropicresearch.research.ResearchBenchBlockEntity;
import com.beyondentropy.entropicresearch.skyblock.EntropicSieveBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ERBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EntropicResearch.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MechanicalPressBlockEntity>> MECHANICAL_PRESS =
            BLOCK_ENTITIES.register(
                    "mechanical_press",
                    () -> BlockEntityType.Builder.of(
                            MechanicalPressBlockEntity::new,
                            ERBlocks.MECHANICAL_PRESS.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrusherBlockEntity>> CRUSHER =
            BLOCK_ENTITIES.register(
                    "crusher",
                    () -> BlockEntityType.Builder.of(
                            CrusherBlockEntity::new,
                            ERBlocks.CRUSHER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolidGeneratorBlockEntity>> SOLID_GENERATOR =
            BLOCK_ENTITIES.register(
                    "solid_generator",
                    () -> BlockEntityType.Builder.of(
                            SolidGeneratorBlockEntity::new,
                            ERBlocks.SOLID_GENERATOR.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamBoilerBlockEntity>> STEAM_BOILER =
            BLOCK_ENTITIES.register(
                    "steam_boiler",
                    () -> BlockEntityType.Builder.of(
                            SteamBoilerBlockEntity::new,
                            ERBlocks.STEAM_BOILER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamTurbineBlockEntity>> STEAM_TURBINE =
            BLOCK_ENTITIES.register(
                    "steam_turbine",
                    () -> BlockEntityType.Builder.of(
                            SteamTurbineBlockEntity::new,
                            ERBlocks.STEAM_TURBINE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterPumpBlockEntity>> WATER_PUMP =
            BLOCK_ENTITIES.register(
                    "water_pump",
                    () -> BlockEntityType.Builder.of(
                            WaterPumpBlockEntity::new,
                            ERBlocks.WATER_PUMP.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidWasherBlockEntity>> FLUID_WASHER =
            BLOCK_ENTITIES.register(
                    "fluid_washer",
                    () -> BlockEntityType.Builder.of(
                            FluidWasherBlockEntity::new,
                            ERBlocks.FLUID_WASHER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CircuitAssemblerBlockEntity>> CIRCUIT_ASSEMBLER =
            BLOCK_ENTITIES.register(
                    "circuit_assembler",
                    () -> BlockEntityType.Builder.of(
                            CircuitAssemblerBlockEntity::new,
                            ERBlocks.CIRCUIT_ASSEMBLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemicalReactorBlockEntity>> CHEMICAL_REACTOR =
            BLOCK_ENTITIES.register(
                    "chemical_reactor",
                    () -> BlockEntityType.Builder.of(
                            ChemicalReactorBlockEntity::new,
                            ERBlocks.CHEMICAL_REACTOR.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DnaSequencerBlockEntity>> DNA_SEQUENCER =
            BLOCK_ENTITIES.register(
                    "dna_sequencer",
                    () -> BlockEntityType.Builder.of(
                            DnaSequencerBlockEntity::new,
                            ERBlocks.DNA_SEQUENCER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastFurnaceControllerBlockEntity>> BLAST_FURNACE_CONTROLLER =
            BLOCK_ENTITIES.register(
                    "blast_furnace_controller",
                    () -> BlockEntityType.Builder.of(
                            BlastFurnaceControllerBlockEntity::new,
                            ERBlocks.BLAST_FURNACE_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockPortBlockEntity>> MULTIBLOCK_PORT =
            BLOCK_ENTITIES.register(
                    "multiblock_port",
                    () -> BlockEntityType.Builder.of(
                            MultiblockPortBlockEntity::new,
                            ERBlocks.ITEM_INPUT_PORT.get(),
                            ERBlocks.ITEM_OUTPUT_PORT.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPortBlockEntity>> FLUID_PORT =
            BLOCK_ENTITIES.register(
                    "fluid_port",
                    () -> BlockEntityType.Builder.of(
                            FluidPortBlockEntity::new,
                            ERBlocks.FLUID_INPUT_PORT.get(),
                            ERBlocks.FLUID_OUTPUT_PORT.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyPortBlockEntity>> ENERGY_PORT =
            BLOCK_ENTITIES.register(
                    "energy_port",
                    () -> BlockEntityType.Builder.of(
                            EnergyPortBlockEntity::new,
                            ERBlocks.ENERGY_INPUT_PORT.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RedstonePortBlockEntity>> REDSTONE_PORT =
            BLOCK_ENTITIES.register(
                    "redstone_port",
                    () -> BlockEntityType.Builder.of(
                            RedstonePortBlockEntity::new,
                            ERBlocks.REDSTONE_PORT.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricHeaterPortBlockEntity>> ELECTRIC_HEATER_PORT =
            BLOCK_ENTITIES.register(
                    "electric_heater_port",
                    () -> BlockEntityType.Builder.of(
                            ElectricHeaterPortBlockEntity::new,
                            ERBlocks.ELECTRIC_HEATER_PORT.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DistillationTowerBlockEntity>> DISTILLATION_TOWER =
            BLOCK_ENTITIES.register(
                    "distillation_tower",
                    () -> BlockEntityType.Builder.of(
                            DistillationTowerBlockEntity::new,
                            ERBlocks.DISTILLATION_TOWER_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CleanroomBlockEntity>> CLEANROOM =
            BLOCK_ENTITIES.register(
                    "cleanroom",
                    () -> BlockEntityType.Builder.of(
                            CleanroomBlockEntity::new,
                            ERBlocks.CLEANROOM_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PetrochemicalComplexBlockEntity>> PETROCHEMICAL_COMPLEX =
            BLOCK_ENTITIES.register(
                    "petrochemical_complex",
                    () -> BlockEntityType.Builder.of(
                            PetrochemicalComplexBlockEntity::new,
                            ERBlocks.PETROCHEMICAL_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PhotolithographyUnitBlockEntity>> PHOTOLITHOGRAPHY_UNIT =
            BLOCK_ENTITIES.register(
                    "photolithography_unit",
                    () -> BlockEntityType.Builder.of(
                            PhotolithographyUnitBlockEntity::new,
                            ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CryogenicPlantBlockEntity>> CRYOGENIC_PLANT =
            BLOCK_ENTITIES.register(
                    "cryogenic_plant",
                    () -> BlockEntityType.Builder.of(
                            CryogenicPlantBlockEntity::new,
                            ERBlocks.CRYOGENIC_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BioreactorBlockEntity>> TECHNOMAGIC_BIOREACTOR =
            BLOCK_ENTITIES.register(
                    "technomagic_bioreactor",
                    () -> BlockEntityType.Builder.of(
                            BioreactorBlockEntity::new,
                            ERBlocks.BIOREACTOR_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParticleAcceleratorBlockEntity>> PARTICLE_ACCELERATOR =
            BLOCK_ENTITIES.register(
                    "particle_accelerator",
                    () -> BlockEntityType.Builder.of(
                            ParticleAcceleratorBlockEntity::new,
                            ERBlocks.ACCELERATOR_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExoticForgeBlockEntity>> EXOTIC_MATTER_FORGE =
            BLOCK_ENTITIES.register(
                    "exotic_matter_forge",
                    () -> BlockEntityType.Builder.of(
                            ExoticForgeBlockEntity::new,
                            ERBlocks.EXOTIC_FORGE_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuantumStabilizerBlockEntity>> QUANTUM_STABILIZER =
            BLOCK_ENTITIES.register(
                    "quantum_stabilizer",
                    () -> BlockEntityType.Builder.of(
                            QuantumStabilizerBlockEntity::new,
                            ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConvergenceChamberBlockEntity>> CONVERGENCE_CHAMBER =
            BLOCK_ENTITIES.register(
                    "convergence_chamber",
                    () -> BlockEntityType.Builder.of(
                            ConvergenceChamberBlockEntity::new,
                            ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlasmaSynthesizerBlockEntity>> PLASMA_SYNTHESIZER =
            BLOCK_ENTITIES.register(
                    "plasma_synthesizer",
                    () -> BlockEntityType.Builder.of(
                            PlasmaSynthesizerBlockEntity::new,
                            ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EntropyReverserBlockEntity>> ENTROPY_REVERSER =
            BLOCK_ENTITIES.register(
                    "entropy_reverser",
                    () -> BlockEntityType.Builder.of(
                            EntropyReverserBlockEntity::new,
                            ERBlocks.ENTROPY_REVERSER_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FusionChamberBlockEntity>> FUSION_CHAMBER =
            BLOCK_ENTITIES.register(
                    "fusion_chamber",
                    () -> BlockEntityType.Builder.of(
                            FusionChamberBlockEntity::new,
                            ERBlocks.FUSION_CHAMBER_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExtremeAssemblerBlockEntity>> EXTREME_ASSEMBLER =
            BLOCK_ENTITIES.register(
                    "extreme_assembler",
                    () -> BlockEntityType.Builder.of(
                            ExtremeAssemblerBlockEntity::new,
                            ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResearchBenchBlockEntity>> RESEARCH_BENCH =
            BLOCK_ENTITIES.register(
                    "research_bench",
                    () -> BlockEntityType.Builder.of(
                            ResearchBenchBlockEntity::new,
                            ERBlocks.RESEARCH_BENCH.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EntropicSieveBlockEntity>> ENTROPIC_SIEVE =
            BLOCK_ENTITIES.register(
                    "entropic_sieve",
                    () -> BlockEntityType.Builder.of(
                            EntropicSieveBlockEntity::new,
                            ERBlocks.ENTROPIC_SIEVE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MECraftingTreeAnalyzerBlockEntity>> ME_CRAFTING_TREE_ANALYZER =
            BLOCK_ENTITIES.register(
                    "me_crafting_tree_analyzer",
                    () -> BlockEntityType.Builder.of(
                            MECraftingTreeAnalyzerBlockEntity::new,
                            ERBlocks.ME_CRAFTING_TREE_ANALYZER.get()
                    ).build(null)
            );

    private ERBlockEntities() {}

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
