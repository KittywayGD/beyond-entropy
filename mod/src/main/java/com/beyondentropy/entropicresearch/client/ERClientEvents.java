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
import com.beyondentropy.entropicresearch.multiblock.MultiblockClientSync;
import com.beyondentropy.entropicresearch.multiblock.accelerator.ParticleAcceleratorScreen;
import com.beyondentropy.entropicresearch.multiblock.bioreactor.BioreactorScreen;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceScreen;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomScreen;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberScreen;
import com.beyondentropy.entropicresearch.multiblock.cryogenic.CryogenicScreen;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerScreen;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserRenderer;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserScreen;
import com.beyondentropy.entropicresearch.multiblock.exoticforge.ExoticForgeScreen;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerScreen;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberScreen;
import com.beyondentropy.entropicresearch.multiblock.petrochemical.PetrochemicalScreen;
import com.beyondentropy.entropicresearch.multiblock.photolithography.PhotolithographyScreen;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerScreen;
import com.beyondentropy.entropicresearch.multiblock.quantumstabilizer.QuantumStabilizerScreen;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERMenus;
import com.beyondentropy.entropicresearch.research.ResearchBenchScreen;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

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
        event.register(ERMenus.PETROCHEMICAL_COMPLEX.get(), PetrochemicalScreen::new);
        event.register(ERMenus.PHOTOLITHOGRAPHY_UNIT.get(), PhotolithographyScreen::new);
        event.register(ERMenus.CRYOGENIC_PLANT.get(), CryogenicScreen::new);
        event.register(ERMenus.TECHNOMAGIC_BIOREACTOR.get(), BioreactorScreen::new);
        event.register(ERMenus.PARTICLE_ACCELERATOR.get(), ParticleAcceleratorScreen::new);
        event.register(ERMenus.EXOTIC_MATTER_FORGE.get(), ExoticForgeScreen::new);
        event.register(ERMenus.QUANTUM_STABILIZER.get(), QuantumStabilizerScreen::new);
        event.register(ERMenus.CONVERGENCE_CHAMBER.get(), ConvergenceChamberScreen::new);
        event.register(ERMenus.PLASMA_SYNTHESIZER.get(), PlasmaSynthesizerScreen::new);
        event.register(ERMenus.ENTROPY_REVERSER.get(), EntropyReverserScreen::new);
        event.register(ERMenus.FUSION_CHAMBER.get(), FusionChamberScreen::new);
        event.register(ERMenus.EXTREME_ASSEMBLER.get(), ExtremeAssemblerScreen::new);
        event.register(ERMenus.RESEARCH_BENCH.get(), ResearchBenchScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ERBlockEntities.ENTROPY_REVERSER.get(), EntropyReverserRenderer::new);
        event.registerBlockEntityRenderer(ERBlockEntities.BLAST_FURNACE_CONTROLLER.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.BLAST_FURNACE));
        event.registerBlockEntityRenderer(ERBlockEntities.DISTILLATION_TOWER.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.DISTILLATION_TOWER));
        event.registerBlockEntityRenderer(ERBlockEntities.CLEANROOM.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.CLEANROOM));
        event.registerBlockEntityRenderer(ERBlockEntities.PETROCHEMICAL_COMPLEX.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.PETROCHEMICAL));
        event.registerBlockEntityRenderer(ERBlockEntities.PHOTOLITHOGRAPHY_UNIT.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.PHOTOLITHOGRAPHY));
        event.registerBlockEntityRenderer(ERBlockEntities.CONVERGENCE_CHAMBER.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.CONVERGENCE));
        event.registerBlockEntityRenderer(ERBlockEntities.CRYOGENIC_PLANT.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.CRYOGENIC));
        event.registerBlockEntityRenderer(ERBlockEntities.PLASMA_SYNTHESIZER.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.PLASMA));
        event.registerBlockEntityRenderer(ERBlockEntities.TECHNOMAGIC_BIOREACTOR.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.BIOREACTOR));
        event.registerBlockEntityRenderer(ERBlockEntities.PARTICLE_ACCELERATOR.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.PARTICLE_ACCELERATOR));
        event.registerBlockEntityRenderer(ERBlockEntities.EXOTIC_MATTER_FORGE.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.EXOTIC_FORGE));
        event.registerBlockEntityRenderer(ERBlockEntities.FUSION_CHAMBER.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.FUSION_CHAMBER));
        event.registerBlockEntityRenderer(ERBlockEntities.EXTREME_ASSEMBLER.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.EXTREME_ASSEMBLER));
        event.registerBlockEntityRenderer(ERBlockEntities.QUANTUM_STABILIZER.get(),
                MultiblockVisualRenderer.provider(MultiblockVisualRenderer.Style.QUANTUM_STABILIZER));
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        MultiblockClientSync.setListener(FormedStructureClientCache::updateStructure);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, e -> FormedStructureClientCache.clear());
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        wrapConnectedGlass(event, ERBlocks.CLEANROOM_GLASS.get(), "block/cleanroom_glass_ctm");
        wrapConnectedGlass(event, ERBlocks.ARCANE_GLASS.get(), "block/arcane_glass_ctm");
        wrapConnectedGlass(event, ERBlocks.SHIELDED_GLASS.get(), "block/shielded_glass_ctm");
        wrapConnectedGlass(event, ERBlocks.ENTROPIC_GLASS.get(), "block/entropic_glass_ctm");

        wrapConnectedCasing(event, ERBlocks.FIREBRICK_CASING.get(), "block/firebrick_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.INDUSTRIAL_STEEL_CASING.get(), "block/industrial_steel_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.REINFORCED_ALLOY_CASING.get(), "block/reinforced_alloy_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.CLEANROOM_CASING.get(), "block/cleanroom_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.CERAMIC_COMPOSITE_CASING.get(), "block/ceramic_composite_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.ARCANE_CASING.get(), "block/arcane_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.SHIELDED_CASING.get(), "block/shielded_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.SUPERCONDUCTING_CASING.get(), "block/superconducting_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.DRACONIC_CASING.get(), "block/draconic_casing_ctm");
        wrapConnectedCasing(event, ERBlocks.ENTROPIC_CASING.get(), "block/entropic_casing_ctm");
    }

    private static void wrapConnectedGlass(ModelEvent.ModifyBakingResult event, Block block, String ctmTexturePath) {
        ModelResourceLocation loc = BlockModelShaper.stateToModelLocation(block.defaultBlockState());
        event.getModels().computeIfPresent(
                loc,
                (key, original) -> new ConnectedGlassBakedModel(original, block, EntropicResearch.id(ctmTexturePath))
        );
    }

    private static void wrapConnectedCasing(ModelEvent.ModifyBakingResult event, Block block, String ctmTexturePath) {
        ModelResourceLocation loc = BlockModelShaper.stateToModelLocation(block.defaultBlockState());
        event.getModels().computeIfPresent(
                loc,
                (key, original) -> new ConnectedCasingBakedModel(original, block, EntropicResearch.id(ctmTexturePath))
        );
    }
}
