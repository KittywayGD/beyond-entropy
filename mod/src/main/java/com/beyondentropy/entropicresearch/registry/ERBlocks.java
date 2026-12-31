package com.beyondentropy.entropicresearch.registry;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.MECraftingTreeAnalyzerBlock;
import com.beyondentropy.entropicresearch.machine.assembler.CircuitAssemblerBlock;
import com.beyondentropy.entropicresearch.machine.crusher.CrusherBlock;
import com.beyondentropy.entropicresearch.machine.dna.DnaSequencerBlock;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorBlock;
import com.beyondentropy.entropicresearch.machine.press.MechanicalPressBlock;
import com.beyondentropy.entropicresearch.machine.pump.WaterPumpBlock;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorBlock;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerBlock;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineBlock;
import com.beyondentropy.entropicresearch.machine.washer.FluidWasherBlock;
import com.beyondentropy.entropicresearch.multiblock.accelerator.ParticleAcceleratorControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.bioreactor.BioreactorControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.cryogenic.CryogenicControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.exoticforge.ExoticForgeControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.petrochemical.PetrochemicalControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.photolithography.PhotolithographyControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.quantumstabilizer.QuantumStabilizerControllerBlock;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlock;
import com.beyondentropy.entropicresearch.multiblock.port.EnergyPortBlock;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlock;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlock;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.RedstonePortBlock;
import com.beyondentropy.entropicresearch.research.ResearchBenchBlock;
import com.beyondentropy.entropicresearch.skyblock.EntropicSieveBlock;
import java.util.function.Supplier;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ERBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EntropicResearch.MOD_ID);

    public static final DeferredBlock<Block> FIREBRICK_CASING = registerBlockWithItem(
            "firebrick_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE))
    );

    public static final DeferredBlock<MechanicalPressBlock> MECHANICAL_PRESS = registerBlockWithItem(
            "mechanical_press",
            () -> new MechanicalPressBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<CrusherBlock> CRUSHER = registerBlockWithItem(
            "crusher",
            () -> new CrusherBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<SolidGeneratorBlock> SOLID_GENERATOR = registerBlockWithItem(
            "solid_generator",
            () -> new SolidGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<SteamBoilerBlock> STEAM_BOILER = registerBlockWithItem(
            "steam_boiler",
            () -> new SteamBoilerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<SteamTurbineBlock> STEAM_TURBINE = registerBlockWithItem(
            "steam_turbine",
            () -> new SteamTurbineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<WaterPumpBlock> WATER_PUMP = registerBlockWithItem(
            "water_pump",
            () -> new WaterPumpBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<FluidWasherBlock> FLUID_WASHER = registerBlockWithItem(
            "fluid_washer",
            () -> new FluidWasherBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<CircuitAssemblerBlock> CIRCUIT_ASSEMBLER = registerBlockWithItem(
            "circuit_assembler",
            () -> new CircuitAssemblerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(4.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<ChemicalReactorBlock> CHEMICAL_REACTOR = registerBlockWithItem(
            "chemical_reactor",
            () -> new ChemicalReactorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(4.5F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<DnaSequencerBlock> DNA_SEQUENCER = registerBlockWithItem(
            "dna_sequencer",
            () -> new DnaSequencerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(4.5F, 7.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<MECraftingTreeAnalyzerBlock> ME_CRAFTING_TREE_ANALYZER = registerBlockWithItem(
            "me_crafting_tree_analyzer",
            () -> new MECraftingTreeAnalyzerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(4.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> s.getValue(MECraftingTreeAnalyzerBlock.LIT) ? 7 : 0)
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<BlastFurnaceControllerBlock> BLAST_FURNACE_CONTROLLER = registerBlockWithItem(
            "blast_furnace_controller",
            () -> new BlastFurnaceControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(4.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE))
    );

    public static final DeferredBlock<MultiblockPortBlock> ITEM_INPUT_PORT = registerBlockWithItem(
            "item_input_port",
            () -> new MultiblockPortBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_BLUE)
                            .strength(3.5F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL),
                    MultiblockPortBlockEntity.PortMode.ITEM_INPUT
            )
    );

    public static final DeferredBlock<MultiblockPortBlock> ITEM_OUTPUT_PORT = registerBlockWithItem(
            "item_output_port",
            () -> new MultiblockPortBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_ORANGE)
                            .strength(3.5F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL),
                    MultiblockPortBlockEntity.PortMode.ITEM_OUTPUT
            )
    );

    public static final DeferredBlock<FluidPortBlock> FLUID_INPUT_PORT = registerBlockWithItem(
            "fluid_input_port",
            () -> new FluidPortBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .strength(3.5F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL),
                    FluidPortBlockEntity.FluidPortMode.FLUID_INPUT
            )
    );

    public static final DeferredBlock<FluidPortBlock> FLUID_OUTPUT_PORT = registerBlockWithItem(
            "fluid_output_port",
            () -> new FluidPortBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .strength(3.5F, 6.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.METAL),
                    FluidPortBlockEntity.FluidPortMode.FLUID_OUTPUT
            )
    );

    public static final DeferredBlock<EnergyPortBlock> ENERGY_INPUT_PORT = registerBlockWithItem(
            "energy_input_port",
            () -> new EnergyPortBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<RedstonePortBlock> REDSTONE_PORT = registerBlockWithItem(
            "redstone_port",
            () -> new RedstonePortBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<ElectricHeaterPortBlock> ELECTRIC_HEATER_PORT = registerBlockWithItem(
            "electric_heater_port",
            () -> new ElectricHeaterPortBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> s.getValue(ElectricHeaterPortBlock.LIT) ? 12 : 0)
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> INDUSTRIAL_STEEL_CASING = registerBlockWithItem(
            "industrial_steel_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<DistillationTowerControllerBlock> DISTILLATION_TOWER_CONTROLLER = registerBlockWithItem(
            "distillation_tower_controller",
            () -> new DistillationTowerControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(4.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> CLEANROOM_CASING = registerBlockWithItem(
            "cleanroom_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<TransparentBlock> CLEANROOM_GLASS = registerBlockWithItem(
            "cleanroom_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isValidSpawn((s, l, p, t) -> false)
                    .isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false))
    );

    public static final DeferredBlock<CleanroomControllerBlock> CLEANROOM_CONTROLLER = registerBlockWithItem(
            "cleanroom_controller",
            () -> new CleanroomControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(4.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    // Phase B — Revêtements structurels évolutifs (T3 / T5) & Multiblocks Pétrochimie / Photolithographie
    public static final DeferredBlock<Block> REINFORCED_ALLOY_CASING = registerBlockWithItem(
            "reinforced_alloy_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> CERAMIC_COMPOSITE_CASING = registerBlockWithItem(
            "ceramic_composite_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(5.5F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE))
    );

    public static final DeferredBlock<Block> PETROCHEMICAL_CORE = registerBlockWithItem(
            "petrochemical_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 9)
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<PetrochemicalControllerBlock> PETROCHEMICAL_CONTROLLER = registerBlockWithItem(
            "petrochemical_controller",
            () -> new PetrochemicalControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> PHOTOLITHOGRAPHY_CORE = registerBlockWithItem(
            "photolithography_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(5.0F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 14)
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<PhotolithographyControllerBlock> PHOTOLITHOGRAPHY_CONTROLLER = registerBlockWithItem(
            "photolithography_controller",
            () -> new PhotolithographyControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    // Phase C — Revêtement supraconducteur T7 & Multiblocks Cryogénie / Bioréacteur / Accélérateur
    public static final DeferredBlock<Block> SUPERCONDUCTING_CASING = registerBlockWithItem(
            "superconducting_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(6.0F, 16.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> CRYOGENIC_CORE = registerBlockWithItem(
            "cryogenic_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.ICE)
                    .strength(5.5F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 11)
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<CryogenicControllerBlock> CRYOGENIC_CONTROLLER = registerBlockWithItem(
            "cryogenic_controller",
            () -> new CryogenicControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(5.5F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> BIOREACTOR_CORE = registerBlockWithItem(
            "bioreactor_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.EMERALD)
                    .strength(5.5F, 14.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 12)
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<BioreactorControllerBlock> BIOREACTOR_CONTROLLER = registerBlockWithItem(
            "bioreactor_controller",
            () -> new BioreactorControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(5.5F, 14.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> ACCELERATOR_CORE = registerBlockWithItem(
            "accelerator_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(6.5F, 20.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 15)
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<ParticleAcceleratorControllerBlock> ACCELERATOR_CONTROLLER = registerBlockWithItem(
            "accelerator_controller",
            () -> new ParticleAcceleratorControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(6.5F, 20.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    // Phase D — Revêtement draconique T9 & Multiblocks Forge de matière exotique / Stabilisateur quantique
    public static final DeferredBlock<Block> DRACONIC_CASING = registerBlockWithItem(
            "draconic_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(7.0F, 26.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> EXOTIC_FORGE_CORE = registerBlockWithItem(
            "exotic_forge_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(7.0F, 26.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 15)
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<ExoticForgeControllerBlock> EXOTIC_FORGE_CONTROLLER = registerBlockWithItem(
            "exotic_forge_controller",
            () -> new ExoticForgeControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(7.0F, 26.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> QUANTUM_STABILIZER_CORE = registerBlockWithItem(
            "quantum_stabilizer_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(8.0F, 34.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<QuantumStabilizerControllerBlock> QUANTUM_STABILIZER_CONTROLLER = registerBlockWithItem(
            "quantum_stabilizer_controller",
            () -> new QuantumStabilizerControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(8.0F, 34.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> ARCANE_CASING = registerBlockWithItem(
            "arcane_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<TransparentBlock> ARCANE_GLASS = registerBlockWithItem(
            "arcane_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0F, 8.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isValidSpawn((s, l, p, t) -> false)
                    .isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false))
    );

    public static final DeferredBlock<Block> ARCANE_FOCUS_CORE = registerBlockWithItem(
            "arcane_focus_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(5.0F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 13)
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<ConvergenceChamberControllerBlock> CONVERGENCE_CHAMBER_CONTROLLER = registerBlockWithItem(
            "convergence_chamber_controller",
            () -> new ConvergenceChamberControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 10.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<Block> SHIELDED_CASING = registerBlockWithItem(
            "shielded_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(6.0F, 18.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<TransparentBlock> SHIELDED_GLASS = registerBlockWithItem(
            "shielded_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(4.0F, 14.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isValidSpawn((s, l, p, t) -> false)
                    .isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false))
    );

    public static final DeferredBlock<Block> PLASMA_CONTAINMENT_CORE = registerBlockWithItem(
            "plasma_containment_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(6.0F, 18.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 15)
                    .sound(SoundType.METAL))
    );

    public static final DeferredBlock<PlasmaSynthesizerControllerBlock> PLASMA_SYNTHESIZER_CONTROLLER = registerBlockWithItem(
            "plasma_synthesizer_controller",
            () -> new PlasmaSynthesizerControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(6.0F, 18.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> ENTROPIC_CASING = registerBlockWithItem(
            "entropic_casing",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(8.0F, 36.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<TransparentBlock> ENTROPIC_GLASS = registerBlockWithItem(
            "entropic_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(5.0F, 24.0F)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isValidSpawn((s, l, p, t) -> false)
                    .isRedstoneConductor((s, l, p) -> false)
                    .isSuffocating((s, l, p) -> false)
                    .isViewBlocking((s, l, p) -> false))
    );

    public static final DeferredBlock<Block> SINGULARITY_STABILIZER_CORE = registerBlockWithItem(
            "singularity_stabilizer_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(8.0F, 36.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<EntropyReverserControllerBlock> ENTROPY_REVERSER_CONTROLLER = registerBlockWithItem(
            "entropy_reverser_controller",
            () -> new EntropyReverserControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(8.0F, 36.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> FUSION_MATRIX_CORE = registerBlockWithItem(
            "fusion_matrix_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(7.0F, 24.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<FusionChamberControllerBlock> FUSION_CHAMBER_CONTROLLER = registerBlockWithItem(
            "fusion_chamber_controller",
            () -> new FusionChamberControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(7.0F, 24.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<Block> EXTREME_ASSEMBLY_CORE = registerBlockWithItem(
            "extreme_assembly_core",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(8.0F, 30.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(s -> 15)
                    .sound(SoundType.AMETHYST))
    );

    public static final DeferredBlock<ExtremeAssemblerControllerBlock> EXTREME_ASSEMBLER_CONTROLLER = registerBlockWithItem(
            "extreme_assembler_controller",
            () -> new ExtremeAssemblerControllerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(8.0F, 30.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.NETHERITE_BLOCK))
    );

    public static final DeferredBlock<ResearchBenchBlock> RESEARCH_BENCH = registerBlockWithItem(
            "research_bench",
            () -> new ResearchBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F, 4.0F)
                    .sound(SoundType.WOOD))
    );

    public static final DeferredBlock<ColoredFallingBlock> CRUSHED_DUST = registerBlockWithItem(
            "crushed_dust",
            () -> new ColoredFallingBlock(
                    new ColorRGBA(0xD8D4C8),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.SAND)
                            .strength(0.5F)
                            .sound(SoundType.SAND)
            )
    );

    public static final DeferredBlock<EntropicSieveBlock> ENTROPIC_SIEVE = registerBlockWithItem(
            "entropic_sieve",
            () -> new EntropicSieveBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 4.0F)
                    .noOcclusion()
                    .sound(SoundType.WOOD))
    );

    // Substrats / terres fertiles améliorables pour Botany Pots (T1 -> T9)
    public static final DeferredBlock<Block> ENRICHED_FARMLAND = registerBlockWithItem(
            "enriched_farmland",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DIRT)
                    .strength(0.8F)
                    .sound(SoundType.GRAVEL))
    );

    public static final DeferredBlock<Block> CATALYTIC_FARMLAND = registerBlockWithItem(
            "catalytic_farmland",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(1.0F)
                    .sound(SoundType.GRAVEL))
    );

    public static final DeferredBlock<Block> ARCANE_FARMLAND = registerBlockWithItem(
            "arcane_farmland",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(1.2F)
                    .lightLevel(s -> 4)
                    .sound(SoundType.GRAVEL))
    );

    public static final DeferredBlock<Block> BIOQUANTUM_FARMLAND = registerBlockWithItem(
            "bioquantum_farmland",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.5F)
                    .lightLevel(s -> 8)
                    .sound(SoundType.GRAVEL))
    );

    public static final DeferredBlock<Block> ENTROPIC_FARMLAND = registerBlockWithItem(
            "entropic_farmland",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(2.0F, 6.0F)
                    .lightLevel(s -> 12)
                    .sound(SoundType.AMETHYST))
    );

    private ERBlocks() {}

    public static <T extends Block> DeferredBlock<T> registerBlockWithItem(String name, Supplier<T> blockSupplier) {
        DeferredBlock<T> block = BLOCKS.register(name, blockSupplier);
        ERItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
