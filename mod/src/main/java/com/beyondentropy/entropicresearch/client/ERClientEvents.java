package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.machine.assembler.CircuitAssemblerScreen;
import com.beyondentropy.entropicresearch.machine.crusher.CrusherScreen;
import com.beyondentropy.entropicresearch.machine.dna.DnaSequencerScreen;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorScreen;
import com.beyondentropy.entropicresearch.machine.press.MechanicalPressScreen;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorScreen;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerScreen;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineScreen;
import com.beyondentropy.entropicresearch.machine.washer.FluidWasherScreen;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceScreen;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomScreen;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberScreen;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerScreen;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserScreen;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerScreen;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberScreen;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerScreen;
import com.beyondentropy.entropicresearch.registry.ERMenus;
import com.beyondentropy.entropicresearch.research.ResearchBenchScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = EntropicResearch.MOD_ID, value = Dist.CLIENT)
public final class ERClientEvents {
    private ERClientEvents() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ERMenus.MECHANICAL_PRESS.get(), MechanicalPressScreen::new);
        event.register(ERMenus.CRUSHER.get(), CrusherScreen::new);
        event.register(ERMenus.SOLID_GENERATOR.get(), SolidGeneratorScreen::new);
        event.register(ERMenus.STEAM_BOILER.get(), SteamBoilerScreen::new);
        event.register(ERMenus.STEAM_TURBINE.get(), SteamTurbineScreen::new);
        event.register(ERMenus.FLUID_WASHER.get(), FluidWasherScreen::new);
        event.register(ERMenus.CIRCUIT_ASSEMBLER.get(), CircuitAssemblerScreen::new);
        event.register(ERMenus.CHEMICAL_REACTOR.get(), ChemicalReactorScreen::new);
        event.register(ERMenus.DNA_SEQUENCER.get(), DnaSequencerScreen::new);
        event.register(ERMenus.BLAST_FURNACE.get(), BlastFurnaceScreen::new);
        event.register(ERMenus.DISTILLATION_TOWER.get(), DistillationTowerScreen::new);
        event.register(ERMenus.CLEANROOM.get(), CleanroomScreen::new);
        event.register(ERMenus.CONVERGENCE_CHAMBER.get(), ConvergenceChamberScreen::new);
        event.register(ERMenus.PLASMA_SYNTHESIZER.get(), PlasmaSynthesizerScreen::new);
        event.register(ERMenus.ENTROPY_REVERSER.get(), EntropyReverserScreen::new);
        event.register(ERMenus.FUSION_CHAMBER.get(), FusionChamberScreen::new);
        event.register(ERMenus.EXTREME_ASSEMBLER.get(), ExtremeAssemblerScreen::new);
        event.register(ERMenus.RESEARCH_BENCH.get(), ResearchBenchScreen::new);
    }
}
