package com.beyondentropy.entropicresearch.registry;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.machine.assembler.CircuitAssemblerMenu;
import com.beyondentropy.entropicresearch.machine.crusher.CrusherMenu;
import com.beyondentropy.entropicresearch.machine.dna.DnaSequencerMenu;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorMenu;
import com.beyondentropy.entropicresearch.machine.press.MechanicalPressMenu;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorMenu;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerMenu;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineMenu;
import com.beyondentropy.entropicresearch.machine.washer.FluidWasherMenu;
import com.beyondentropy.entropicresearch.multiblock.accelerator.ParticleAcceleratorMenu;
import com.beyondentropy.entropicresearch.multiblock.bioreactor.BioreactorMenu;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceMenu;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomMenu;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberMenu;
import com.beyondentropy.entropicresearch.multiblock.cryogenic.CryogenicMenu;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerMenu;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserMenu;
import com.beyondentropy.entropicresearch.multiblock.exoticforge.ExoticForgeMenu;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerMenu;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberMenu;
import com.beyondentropy.entropicresearch.multiblock.petrochemical.PetrochemicalMenu;
import com.beyondentropy.entropicresearch.multiblock.photolithography.PhotolithographyMenu;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerMenu;
import com.beyondentropy.entropicresearch.multiblock.quantumstabilizer.QuantumStabilizerMenu;
import com.beyondentropy.entropicresearch.research.ResearchBenchMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ERMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, EntropicResearch.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<MechanicalPressMenu>> MECHANICAL_PRESS =
            MENUS.register("mechanical_press", () -> IMenuTypeExtension.create(MechanicalPressMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<CrusherMenu>> CRUSHER =
            MENUS.register("crusher", () -> IMenuTypeExtension.create(CrusherMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SolidGeneratorMenu>> SOLID_GENERATOR =
            MENUS.register("solid_generator", () -> IMenuTypeExtension.create(SolidGeneratorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SteamBoilerMenu>> STEAM_BOILER =
            MENUS.register("steam_boiler", () -> IMenuTypeExtension.create(SteamBoilerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<SteamTurbineMenu>> STEAM_TURBINE =
            MENUS.register("steam_turbine", () -> IMenuTypeExtension.create(SteamTurbineMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidWasherMenu>> FLUID_WASHER =
            MENUS.register("fluid_washer", () -> IMenuTypeExtension.create(FluidWasherMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<CircuitAssemblerMenu>> CIRCUIT_ASSEMBLER =
            MENUS.register("circuit_assembler", () -> IMenuTypeExtension.create(CircuitAssemblerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ChemicalReactorMenu>> CHEMICAL_REACTOR =
            MENUS.register("chemical_reactor", () -> IMenuTypeExtension.create(ChemicalReactorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<DnaSequencerMenu>> DNA_SEQUENCER =
            MENUS.register("dna_sequencer", () -> IMenuTypeExtension.create(DnaSequencerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BlastFurnaceMenu>> BLAST_FURNACE =
            MENUS.register("blast_furnace", () -> IMenuTypeExtension.create(BlastFurnaceMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<DistillationTowerMenu>> DISTILLATION_TOWER =
            MENUS.register("distillation_tower", () -> IMenuTypeExtension.create(DistillationTowerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<CleanroomMenu>> CLEANROOM =
            MENUS.register("cleanroom", () -> IMenuTypeExtension.create(CleanroomMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PetrochemicalMenu>> PETROCHEMICAL_COMPLEX =
            MENUS.register("petrochemical_complex", () -> IMenuTypeExtension.create(PetrochemicalMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PhotolithographyMenu>> PHOTOLITHOGRAPHY_UNIT =
            MENUS.register("photolithography_unit", () -> IMenuTypeExtension.create(PhotolithographyMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<CryogenicMenu>> CRYOGENIC_PLANT =
            MENUS.register("cryogenic_plant", () -> IMenuTypeExtension.create(CryogenicMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<BioreactorMenu>> TECHNOMAGIC_BIOREACTOR =
            MENUS.register("technomagic_bioreactor", () -> IMenuTypeExtension.create(BioreactorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ParticleAcceleratorMenu>> PARTICLE_ACCELERATOR =
            MENUS.register("particle_accelerator", () -> IMenuTypeExtension.create(ParticleAcceleratorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ExoticForgeMenu>> EXOTIC_MATTER_FORGE =
            MENUS.register("exotic_matter_forge", () -> IMenuTypeExtension.create(ExoticForgeMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<QuantumStabilizerMenu>> QUANTUM_STABILIZER =
            MENUS.register("quantum_stabilizer", () -> IMenuTypeExtension.create(QuantumStabilizerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ConvergenceChamberMenu>> CONVERGENCE_CHAMBER =
            MENUS.register("convergence_chamber", () -> IMenuTypeExtension.create(ConvergenceChamberMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<PlasmaSynthesizerMenu>> PLASMA_SYNTHESIZER =
            MENUS.register("plasma_synthesizer", () -> IMenuTypeExtension.create(PlasmaSynthesizerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<EntropyReverserMenu>> ENTROPY_REVERSER =
            MENUS.register("entropy_reverser", () -> IMenuTypeExtension.create(EntropyReverserMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FusionChamberMenu>> FUSION_CHAMBER =
            MENUS.register("fusion_chamber", () -> IMenuTypeExtension.create(FusionChamberMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ExtremeAssemblerMenu>> EXTREME_ASSEMBLER =
            MENUS.register("extreme_assembler", () -> IMenuTypeExtension.create(ExtremeAssemblerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ResearchBenchMenu>> RESEARCH_BENCH =
            MENUS.register("research_bench", () -> IMenuTypeExtension.create(ResearchBenchMenu::new));

    private ERMenus() {}

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
