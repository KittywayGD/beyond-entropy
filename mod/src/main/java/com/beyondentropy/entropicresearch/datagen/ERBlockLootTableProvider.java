package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.Collections;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ERBlockLootTableProvider extends BlockLootSubProvider {
    public ERBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ERBlocks.FIREBRICK_CASING.get());
        dropSelf(ERBlocks.MECHANICAL_PRESS.get());
        dropSelf(ERBlocks.CRUSHER.get());
        dropSelf(ERBlocks.SOLID_GENERATOR.get());
        dropSelf(ERBlocks.STEAM_BOILER.get());
        dropSelf(ERBlocks.STEAM_TURBINE.get());
        dropSelf(ERBlocks.WATER_PUMP.get());
        dropSelf(ERBlocks.FLUID_WASHER.get());
        dropSelf(ERBlocks.CIRCUIT_ASSEMBLER.get());
        dropSelf(ERBlocks.CHEMICAL_REACTOR.get());
        dropSelf(ERBlocks.DNA_SEQUENCER.get());
        dropSelf(ERBlocks.ME_CRAFTING_TREE_ANALYZER.get());
        dropSelf(ERBlocks.BLAST_FURNACE_CONTROLLER.get());
        dropSelf(ERBlocks.ITEM_INPUT_PORT.get());
        dropSelf(ERBlocks.ITEM_OUTPUT_PORT.get());
        dropSelf(ERBlocks.FLUID_INPUT_PORT.get());
        dropSelf(ERBlocks.FLUID_OUTPUT_PORT.get());
        dropSelf(ERBlocks.ENERGY_INPUT_PORT.get());
        dropSelf(ERBlocks.REDSTONE_PORT.get());
        dropSelf(ERBlocks.ELECTRIC_HEATER_PORT.get());
        dropSelf(ERBlocks.INDUSTRIAL_STEEL_CASING.get());
        dropSelf(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get());
        dropSelf(ERBlocks.CLEANROOM_CASING.get());
        dropSelf(ERBlocks.CLEANROOM_GLASS.get());
        dropSelf(ERBlocks.CLEANROOM_CONTROLLER.get());
        dropSelf(ERBlocks.REINFORCED_ALLOY_CASING.get());
        dropSelf(ERBlocks.CERAMIC_COMPOSITE_CASING.get());
        dropSelf(ERBlocks.PETROCHEMICAL_CORE.get());
        dropSelf(ERBlocks.PETROCHEMICAL_CONTROLLER.get());
        dropSelf(ERBlocks.PHOTOLITHOGRAPHY_CORE.get());
        dropSelf(ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get());
        dropSelf(ERBlocks.SUPERCONDUCTING_CASING.get());
        dropSelf(ERBlocks.CRYOGENIC_CORE.get());
        dropSelf(ERBlocks.CRYOGENIC_CONTROLLER.get());
        dropSelf(ERBlocks.BIOREACTOR_CORE.get());
        dropSelf(ERBlocks.BIOREACTOR_CONTROLLER.get());
        dropSelf(ERBlocks.ACCELERATOR_CORE.get());
        dropSelf(ERBlocks.ACCELERATOR_CONTROLLER.get());
        dropSelf(ERBlocks.DRACONIC_CASING.get());
        dropSelf(ERBlocks.EXOTIC_FORGE_CORE.get());
        dropSelf(ERBlocks.EXOTIC_FORGE_CONTROLLER.get());
        dropSelf(ERBlocks.QUANTUM_STABILIZER_CORE.get());
        dropSelf(ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get());
        dropSelf(ERBlocks.ARCANE_CASING.get());
        dropSelf(ERBlocks.ARCANE_GLASS.get());
        dropSelf(ERBlocks.ARCANE_FOCUS_CORE.get());
        dropSelf(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get());
        dropSelf(ERBlocks.SHIELDED_CASING.get());
        dropSelf(ERBlocks.SHIELDED_GLASS.get());
        dropSelf(ERBlocks.PLASMA_CONTAINMENT_CORE.get());
        dropSelf(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get());
        dropSelf(ERBlocks.ENTROPIC_CASING.get());
        dropSelf(ERBlocks.ENTROPIC_GLASS.get());
        dropSelf(ERBlocks.SINGULARITY_STABILIZER_CORE.get());
        dropSelf(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get());
        dropSelf(ERBlocks.FUSION_MATRIX_CORE.get());
        dropSelf(ERBlocks.FUSION_CHAMBER_CONTROLLER.get());
        dropSelf(ERBlocks.EXTREME_ASSEMBLY_CORE.get());
        dropSelf(ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get());
        dropSelf(ERBlocks.RESEARCH_BENCH.get());
        dropSelf(ERBlocks.CRUSHED_DUST.get());
        dropSelf(ERBlocks.ENTROPIC_SIEVE.get());
        dropSelf(ERBlocks.ENRICHED_FARMLAND.get());
        dropSelf(ERBlocks.CATALYTIC_FARMLAND.get());
        dropSelf(ERBlocks.ARCANE_FARMLAND.get());
        dropSelf(ERBlocks.BIOQUANTUM_FARMLAND.get());
        dropSelf(ERBlocks.ENTROPIC_FARMLAND.get());

        for (MaterialEntry material : ERMaterials.all()) {
            material.block(MaterialForm.STORAGE_BLOCK).ifPresent(block -> dropSelf(block.get()));

            material.block(MaterialForm.ORE).ifPresent(oreBlock -> {
                if (material.hasItem(MaterialForm.RAW)) {
                    add(oreBlock.get(), block -> createOreDrop(block, material.requireItem(MaterialForm.RAW).get()));
                } else {
                    dropSelf(oreBlock.get());
                }
            });

            material.block(MaterialForm.DEEPSLATE_ORE).ifPresent(oreBlock -> {
                if (material.hasItem(MaterialForm.RAW)) {
                    add(oreBlock.get(), block -> createOreDrop(block, material.requireItem(MaterialForm.RAW).get()));
                } else {
                    dropSelf(oreBlock.get());
                }
            });
        }
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ERBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get)::iterator;
    }
}
