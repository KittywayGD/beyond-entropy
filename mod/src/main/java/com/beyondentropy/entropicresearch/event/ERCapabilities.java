package com.beyondentropy.entropicresearch.event;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ArsApparatusAutomationBridge;
import com.beyondentropy.entropicresearch.compat.MagicFluidBridge;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class ERCapabilities {
    private ERCapabilities() {}

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.MECHANICAL_PRESS.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.MECHANICAL_PRESS.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.CRUSHER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.CRUSHER.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.SOLID_GENERATOR.get(),
                (be, side) -> be.getItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.SOLID_GENERATOR.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.STEAM_BOILER.get(),
                (be, side) -> be.getItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.STEAM_BOILER.get(),
                (be, side) -> be.getFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.STEAM_TURBINE.get(),
                (be, side) -> be.getFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.STEAM_TURBINE.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.WATER_PUMP.get(),
                (be, side) -> be.getFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.FLUID_WASHER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.FLUID_WASHER.get(),
                (be, side) -> be.getFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.FLUID_WASHER.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.CIRCUIT_ASSEMBLER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.CIRCUIT_ASSEMBLER.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.CHEMICAL_REACTOR.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.CHEMICAL_REACTOR.get(),
                (be, side) -> be.getFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.CHEMICAL_REACTOR.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.DNA_SEQUENCER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.DNA_SEQUENCER.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.MULTIBLOCK_PORT.get(),
                (be, side) -> be.getExternalItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.FLUID_PORT.get(),
                (be, side) -> be.getExternalFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.ENERGY_PORT.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.ELECTRIC_HEATER_PORT.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.ENTROPIC_SIEVE.get(),
                (be, side) -> be.getItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ERBlockEntities.ENTROPIC_SIEVE.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.BLAST_FURNACE_CONTROLLER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.DISTILLATION_TOWER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.DISTILLATION_TOWER.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.CLEANROOM.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.CLEANROOM.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.PETROCHEMICAL_COMPLEX.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.PETROCHEMICAL_COMPLEX.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.PHOTOLITHOGRAPHY_UNIT.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.PHOTOLITHOGRAPHY_UNIT.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.CRYOGENIC_PLANT.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.CRYOGENIC_PLANT.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.TECHNOMAGIC_BIOREACTOR.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.TECHNOMAGIC_BIOREACTOR.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.PARTICLE_ACCELERATOR.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.PARTICLE_ACCELERATOR.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.EXOTIC_MATTER_FORGE.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.EXOTIC_MATTER_FORGE.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.QUANTUM_STABILIZER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.QUANTUM_STABILIZER.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.CONVERGENCE_CHAMBER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.CONVERGENCE_CHAMBER.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.PLASMA_SYNTHESIZER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.PLASMA_SYNTHESIZER.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.ENTROPY_REVERSER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ERBlockEntities.ENTROPY_REVERSER.get(),
                (be, side) -> be.getAutomationFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.FUSION_CHAMBER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ERBlockEntities.EXTREME_ASSEMBLER.get(),
                (be, side) -> be.getAutomationItemHandler(side)
        );
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void registerCompatAutomationCapabilities(RegisterCapabilitiesEvent event) {
        ArsApparatusAutomationBridge.registerCapabilities(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerCompatFluidCapabilities(RegisterCapabilitiesEvent event) {
        MagicFluidBridge.registerCapabilities(event);
    }
}
