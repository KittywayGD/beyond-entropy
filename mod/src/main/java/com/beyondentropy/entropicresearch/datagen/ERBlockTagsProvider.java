package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public final class ERBlockTagsProvider extends BlockTagsProvider {
    private static final TagKey<Block> C_ORES = TagKey.create(
            Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> C_STORAGE_BLOCKS = TagKey.create(
            Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks"));

    public ERBlockTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, EntropicResearch.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ERBlocks.FIREBRICK_CASING.get())
                .add(ERBlocks.MECHANICAL_PRESS.get())
                .add(ERBlocks.CRUSHER.get())
                .add(ERBlocks.SOLID_GENERATOR.get())
                .add(ERBlocks.STEAM_BOILER.get())
                .add(ERBlocks.STEAM_TURBINE.get())
                .add(ERBlocks.WATER_PUMP.get())
                .add(ERBlocks.FLUID_WASHER.get())
                .add(ERBlocks.CIRCUIT_ASSEMBLER.get())
                .add(ERBlocks.CHEMICAL_REACTOR.get())
                .add(ERBlocks.DNA_SEQUENCER.get())
                .add(ERBlocks.ME_CRAFTING_TREE_ANALYZER.get())
                .add(ERBlocks.BLAST_FURNACE_CONTROLLER.get())
                .add(ERBlocks.ITEM_INPUT_PORT.get())
                .add(ERBlocks.ITEM_OUTPUT_PORT.get())
                .add(ERBlocks.FLUID_INPUT_PORT.get())
                .add(ERBlocks.FLUID_OUTPUT_PORT.get())
                .add(ERBlocks.ENERGY_INPUT_PORT.get())
                .add(ERBlocks.REDSTONE_PORT.get())
                .add(ERBlocks.ELECTRIC_HEATER_PORT.get())
                .add(ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .add(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get())
                .add(ERBlocks.CLEANROOM_CASING.get())
                .add(ERBlocks.CLEANROOM_GLASS.get())
                .add(ERBlocks.CLEANROOM_CONTROLLER.get())
                .add(ERBlocks.REINFORCED_ALLOY_CASING.get())
                .add(ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                .add(ERBlocks.PETROCHEMICAL_CORE.get())
                .add(ERBlocks.PETROCHEMICAL_CONTROLLER.get())
                .add(ERBlocks.PHOTOLITHOGRAPHY_CORE.get())
                .add(ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get())
                .add(ERBlocks.SUPERCONDUCTING_CASING.get())
                .add(ERBlocks.CRYOGENIC_CORE.get())
                .add(ERBlocks.CRYOGENIC_CONTROLLER.get())
                .add(ERBlocks.BIOREACTOR_CORE.get())
                .add(ERBlocks.BIOREACTOR_CONTROLLER.get())
                .add(ERBlocks.ACCELERATOR_CORE.get())
                .add(ERBlocks.ACCELERATOR_CONTROLLER.get())
                .add(ERBlocks.DRACONIC_CASING.get())
                .add(ERBlocks.EXOTIC_FORGE_CORE.get())
                .add(ERBlocks.EXOTIC_FORGE_CONTROLLER.get())
                .add(ERBlocks.QUANTUM_STABILIZER_CORE.get())
                .add(ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get())
                .add(ERBlocks.ARCANE_CASING.get())
                .add(ERBlocks.ARCANE_GLASS.get())
                .add(ERBlocks.ARCANE_FOCUS_CORE.get())
                .add(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get())
                .add(ERBlocks.SHIELDED_CASING.get())
                .add(ERBlocks.SHIELDED_GLASS.get())
                .add(ERBlocks.PLASMA_CONTAINMENT_CORE.get())
                .add(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get())
                .add(ERBlocks.ENTROPIC_CASING.get())
                .add(ERBlocks.ENTROPIC_GLASS.get())
                .add(ERBlocks.SINGULARITY_STABILIZER_CORE.get())
                .add(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get())
                .add(ERBlocks.FUSION_MATRIX_CORE.get())
                .add(ERBlocks.FUSION_CHAMBER_CONTROLLER.get())
                .add(ERBlocks.EXTREME_ASSEMBLY_CORE.get())
                .add(ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get());

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ERBlocks.RESEARCH_BENCH.get())
                .add(ERBlocks.ENTROPIC_SIEVE.get());

        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ERBlocks.CRUSHED_DUST.get())
                .add(ERBlocks.ENRICHED_FARMLAND.get())
                .add(ERBlocks.CATALYTIC_FARMLAND.get())
                .add(ERBlocks.ARCANE_FARMLAND.get())
                .add(ERBlocks.BIOQUANTUM_FARMLAND.get())
                .add(ERBlocks.ENTROPIC_FARMLAND.get());

        tag(BlockTags.DIRT)
                .add(ERBlocks.ENRICHED_FARMLAND.get())
                .add(ERBlocks.CATALYTIC_FARMLAND.get())
                .add(ERBlocks.ARCANE_FARMLAND.get())
                .add(ERBlocks.BIOQUANTUM_FARMLAND.get())
                .add(ERBlocks.ENTROPIC_FARMLAND.get());

        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ERBlocks.FIREBRICK_CASING.get())
                .add(ERBlocks.MECHANICAL_PRESS.get())
                .add(ERBlocks.CRUSHER.get())
                .add(ERBlocks.SOLID_GENERATOR.get())
                .add(ERBlocks.STEAM_BOILER.get())
                .add(ERBlocks.STEAM_TURBINE.get())
                .add(ERBlocks.WATER_PUMP.get())
                .add(ERBlocks.FLUID_WASHER.get())
                .add(ERBlocks.CIRCUIT_ASSEMBLER.get())
                .add(ERBlocks.CHEMICAL_REACTOR.get())
                .add(ERBlocks.DNA_SEQUENCER.get())
                .add(ERBlocks.ME_CRAFTING_TREE_ANALYZER.get())
                .add(ERBlocks.BLAST_FURNACE_CONTROLLER.get())
                .add(ERBlocks.ITEM_INPUT_PORT.get())
                .add(ERBlocks.ITEM_OUTPUT_PORT.get())
                .add(ERBlocks.FLUID_INPUT_PORT.get())
                .add(ERBlocks.FLUID_OUTPUT_PORT.get())
                .add(ERBlocks.ENERGY_INPUT_PORT.get())
                .add(ERBlocks.REDSTONE_PORT.get())
                .add(ERBlocks.ELECTRIC_HEATER_PORT.get())
                .add(ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .add(ERBlocks.DISTILLATION_TOWER_CONTROLLER.get())
                .add(ERBlocks.CLEANROOM_CASING.get())
                .add(ERBlocks.CLEANROOM_GLASS.get())
                .add(ERBlocks.CLEANROOM_CONTROLLER.get())
                .add(ERBlocks.REINFORCED_ALLOY_CASING.get())
                .add(ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                .add(ERBlocks.PETROCHEMICAL_CORE.get())
                .add(ERBlocks.PETROCHEMICAL_CONTROLLER.get())
                .add(ERBlocks.PHOTOLITHOGRAPHY_CORE.get())
                .add(ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get())
                .add(ERBlocks.SUPERCONDUCTING_CASING.get())
                .add(ERBlocks.CRYOGENIC_CORE.get())
                .add(ERBlocks.CRYOGENIC_CONTROLLER.get())
                .add(ERBlocks.BIOREACTOR_CORE.get())
                .add(ERBlocks.BIOREACTOR_CONTROLLER.get())
                .add(ERBlocks.ACCELERATOR_CORE.get())
                .add(ERBlocks.ACCELERATOR_CONTROLLER.get())
                .add(ERBlocks.DRACONIC_CASING.get())
                .add(ERBlocks.EXOTIC_FORGE_CORE.get())
                .add(ERBlocks.EXOTIC_FORGE_CONTROLLER.get())
                .add(ERBlocks.QUANTUM_STABILIZER_CORE.get())
                .add(ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get())
                .add(ERBlocks.ARCANE_CASING.get())
                .add(ERBlocks.ARCANE_GLASS.get())
                .add(ERBlocks.ARCANE_FOCUS_CORE.get())
                .add(ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get())
                .add(ERBlocks.SHIELDED_CASING.get())
                .add(ERBlocks.SHIELDED_GLASS.get())
                .add(ERBlocks.PLASMA_CONTAINMENT_CORE.get())
                .add(ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get())
                .add(ERBlocks.ENTROPIC_CASING.get())
                .add(ERBlocks.ENTROPIC_GLASS.get())
                .add(ERBlocks.SINGULARITY_STABILIZER_CORE.get())
                .add(ERBlocks.ENTROPY_REVERSER_CONTROLLER.get())
                .add(ERBlocks.FUSION_MATRIX_CORE.get())
                .add(ERBlocks.FUSION_CHAMBER_CONTROLLER.get())
                .add(ERBlocks.EXTREME_ASSEMBLY_CORE.get())
                .add(ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get());

        for (MaterialEntry material : ERMaterials.all()) {
            Set<TagKey<Block>> linkedOreTags = new HashSet<>();
            material.blocks().forEach((form, blockHolder) -> {
                Block block = blockHolder.get();
                tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block);
                applyHarvestTierTag(block, material.harvestTier());

                TagKey<Block> specificTag = material.commonBlockTag(form);
                tag(specificTag).add(block);

                if (form == MaterialForm.STORAGE_BLOCK) {
                    tag(C_STORAGE_BLOCKS).addTag(specificTag);
                } else if (form == MaterialForm.ORE || form == MaterialForm.DEEPSLATE_ORE) {
                    if (linkedOreTags.add(specificTag)) {
                        tag(C_ORES).addTag(specificTag);
                    }
                }
            });
        }
    }

    private void applyHarvestTierTag(Block block, int tier) {
        switch (tier) {
            case 1 -> tag(BlockTags.NEEDS_STONE_TOOL).add(block);
            case 2 -> tag(BlockTags.NEEDS_IRON_TOOL).add(block);
            case 3 -> tag(BlockTags.NEEDS_DIAMOND_TOOL).add(block);
            default -> {
                // Tier 0: any pickaxe
            }
        }
    }
}
