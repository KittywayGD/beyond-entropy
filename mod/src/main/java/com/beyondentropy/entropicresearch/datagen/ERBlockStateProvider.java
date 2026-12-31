package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.MECraftingTreeAnalyzerBlock;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlock;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.research.ResearchBenchBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class ERBlockStateProvider extends BlockStateProvider {
    public ERBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, EntropicResearch.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // Blocs simples (casing + ports)
        simpleBlockWithItem(ERBlocks.FIREBRICK_CASING.get(), cubeAll(ERBlocks.FIREBRICK_CASING.get()));
        simpleBlockWithItem(ERBlocks.INDUSTRIAL_STEEL_CASING.get(), cubeAll(ERBlocks.INDUSTRIAL_STEEL_CASING.get()));
        simpleBlockWithItem(ERBlocks.CLEANROOM_CASING.get(), cubeAll(ERBlocks.CLEANROOM_CASING.get()));
        ModelFile cleanroomGlass = models().cubeAll("cleanroom_glass", modLoc("block/cleanroom_glass")).renderType("cutout");
        simpleBlockWithItem(ERBlocks.CLEANROOM_GLASS.get(), cleanroomGlass);
        simpleBlockWithItem(ERBlocks.REINFORCED_ALLOY_CASING.get(), cubeAll(ERBlocks.REINFORCED_ALLOY_CASING.get()));
        simpleBlockWithItem(ERBlocks.CERAMIC_COMPOSITE_CASING.get(), cubeAll(ERBlocks.CERAMIC_COMPOSITE_CASING.get()));
        simpleBlockWithItem(ERBlocks.PETROCHEMICAL_CORE.get(), cubeAll(ERBlocks.PETROCHEMICAL_CORE.get()));
        simpleBlockWithItem(ERBlocks.PHOTOLITHOGRAPHY_CORE.get(), cubeAll(ERBlocks.PHOTOLITHOGRAPHY_CORE.get()));
        simpleBlockWithItem(ERBlocks.SUPERCONDUCTING_CASING.get(), cubeAll(ERBlocks.SUPERCONDUCTING_CASING.get()));
        simpleBlockWithItem(ERBlocks.CRYOGENIC_CORE.get(), cubeAll(ERBlocks.CRYOGENIC_CORE.get()));
        simpleBlockWithItem(ERBlocks.BIOREACTOR_CORE.get(), cubeAll(ERBlocks.BIOREACTOR_CORE.get()));
        simpleBlockWithItem(ERBlocks.ACCELERATOR_CORE.get(), cubeAll(ERBlocks.ACCELERATOR_CORE.get()));
        simpleBlockWithItem(ERBlocks.DRACONIC_CASING.get(), cubeAll(ERBlocks.DRACONIC_CASING.get()));
        simpleBlockWithItem(ERBlocks.EXOTIC_FORGE_CORE.get(), cubeAll(ERBlocks.EXOTIC_FORGE_CORE.get()));
        simpleBlockWithItem(ERBlocks.QUANTUM_STABILIZER_CORE.get(), cubeAll(ERBlocks.QUANTUM_STABILIZER_CORE.get()));
        simpleBlockWithItem(ERBlocks.ARCANE_CASING.get(), cubeAll(ERBlocks.ARCANE_CASING.get()));
        ModelFile arcaneGlass = models().cubeAll("arcane_glass", modLoc("block/arcane_glass")).renderType("cutout");
        simpleBlockWithItem(ERBlocks.ARCANE_GLASS.get(), arcaneGlass);
        simpleBlockWithItem(ERBlocks.ARCANE_FOCUS_CORE.get(), cubeAll(ERBlocks.ARCANE_FOCUS_CORE.get()));
        simpleBlockWithItem(ERBlocks.SHIELDED_CASING.get(), cubeAll(ERBlocks.SHIELDED_CASING.get()));
        ModelFile shieldedGlass = models().cubeAll("shielded_glass", modLoc("block/shielded_glass")).renderType("cutout");
        simpleBlockWithItem(ERBlocks.SHIELDED_GLASS.get(), shieldedGlass);
        simpleBlockWithItem(ERBlocks.PLASMA_CONTAINMENT_CORE.get(), cubeAll(ERBlocks.PLASMA_CONTAINMENT_CORE.get()));
        simpleBlockWithItem(ERBlocks.ENTROPIC_CASING.get(), cubeAll(ERBlocks.ENTROPIC_CASING.get()));
        ModelFile entropicGlass = models().cubeAll("entropic_glass", modLoc("block/entropic_glass")).renderType("cutout");
        simpleBlockWithItem(ERBlocks.ENTROPIC_GLASS.get(), entropicGlass);
        simpleBlockWithItem(ERBlocks.SINGULARITY_STABILIZER_CORE.get(), cubeAll(ERBlocks.SINGULARITY_STABILIZER_CORE.get()));
        simpleBlockWithItem(ERBlocks.FUSION_MATRIX_CORE.get(), cubeAll(ERBlocks.FUSION_MATRIX_CORE.get()));
        simpleBlockWithItem(ERBlocks.EXTREME_ASSEMBLY_CORE.get(), cubeAll(ERBlocks.EXTREME_ASSEMBLY_CORE.get()));
        simpleBlockWithItem(ERBlocks.CRUSHED_DUST.get(), cubeAll(ERBlocks.CRUSHED_DUST.get()));

        // Terres fertiles améliorables pour Botany Pots (cubeBottomTop)
        registerFarmland(ERBlocks.ENRICHED_FARMLAND.get(), "enriched_farmland");
        registerFarmland(ERBlocks.CATALYTIC_FARMLAND.get(), "catalytic_farmland");
        registerFarmland(ERBlocks.ARCANE_FARMLAND.get(), "arcane_farmland");
        registerFarmland(ERBlocks.BIOQUANTUM_FARMLAND.get(), "bioquantum_farmland");
        registerFarmland(ERBlocks.ENTROPIC_FARMLAND.get(), "entropic_farmland");

        // Tamis entropique 3D (4 pieds en bois + cadre + grille métallique fine à Y=12)
        ModelFile sieveModel = models().getBuilder("entropic_sieve")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/entropic_sieve_side"))
                .texture("wood", modLoc("block/entropic_sieve_side"))
                .texture("mesh", modLoc("block/entropic_sieve_top"))
                .renderType("cutout")
                // 4 pieds
                .element().from(1, 0, 1).to(3, 10, 3).allFaces((d, f) -> f.texture("#wood")).end()
                .element().from(13, 0, 1).to(15, 10, 3).allFaces((d, f) -> f.texture("#wood")).end()
                .element().from(1, 0, 13).to(3, 10, 15).allFaces((d, f) -> f.texture("#wood")).end()
                .element().from(13, 0, 13).to(15, 10, 15).allFaces((d, f) -> f.texture("#wood")).end()
                // Cadre supérieur (4 rebords)
                .element().from(0, 10, 0).to(16, 14, 2).allFaces((d, f) -> f.texture("#wood")).end()
                .element().from(0, 10, 14).to(16, 14, 16).allFaces((d, f) -> f.texture("#wood")).end()
                .element().from(0, 10, 2).to(2, 14, 14).allFaces((d, f) -> f.texture("#wood")).end()
                .element().from(14, 10, 2).to(16, 14, 14).allFaces((d, f) -> f.texture("#wood")).end()
                // Tamis / grille centrale
                .element().from(2, 11.5F, 2).to(14, 12.5F, 14).allFaces((d, f) -> f.texture("#mesh")).end();
        simpleBlockWithItem(ERBlocks.ENTROPIC_SIEVE.get(), sieveModel);
        simpleBlockWithItem(ERBlocks.ITEM_INPUT_PORT.get(), cubeAll(ERBlocks.ITEM_INPUT_PORT.get()));
        simpleBlockWithItem(ERBlocks.ITEM_OUTPUT_PORT.get(), cubeAll(ERBlocks.ITEM_OUTPUT_PORT.get()));
        simpleBlockWithItem(ERBlocks.FLUID_INPUT_PORT.get(), cubeAll(ERBlocks.FLUID_INPUT_PORT.get()));
        simpleBlockWithItem(ERBlocks.FLUID_OUTPUT_PORT.get(), cubeAll(ERBlocks.FLUID_OUTPUT_PORT.get()));
        simpleBlockWithItem(ERBlocks.ENERGY_INPUT_PORT.get(), cubeAll(ERBlocks.ENERGY_INPUT_PORT.get()));
        simpleBlockWithItem(ERBlocks.REDSTONE_PORT.get(), cubeAll(ERBlocks.REDSTONE_PORT.get()));
        ModelFile heaterOff = models().cubeAll("electric_heater_port", modLoc("block/electric_heater_port"));
        ModelFile heaterOn = models().cubeAll("electric_heater_port_on", modLoc("block/electric_heater_port_on"));
        getVariantBuilder(ERBlocks.ELECTRIC_HEATER_PORT.get()).forAllStates(state ->
                ConfiguredModel.builder()
                        .modelFile(state.getValue(ElectricHeaterPortBlock.LIT) ? heaterOn : heaterOff)
                        .build()
        );
        simpleBlockItem(ERBlocks.ELECTRIC_HEATER_PORT.get(), heaterOff);

        // Machines orientables avec état working (off / on)
        registerWorkingMachine(
                ERBlocks.MECHANICAL_PRESS.get(),
                "mechanical_press",
                modLoc("block/mechanical_press_side"),
                modLoc("block/mechanical_press_front"),
                modLoc("block/mechanical_press_front_on"),
                modLoc("block/mechanical_press_top")
        );

        registerWorkingMachine(
                ERBlocks.CRUSHER.get(),
                "crusher",
                modLoc("block/crusher_side"),
                modLoc("block/crusher_front"),
                modLoc("block/crusher_front_on"),
                modLoc("block/crusher_top")
        );

        registerWorkingMachine(
                ERBlocks.SOLID_GENERATOR.get(),
                "solid_generator",
                modLoc("block/solid_generator_side"),
                modLoc("block/solid_generator_front"),
                modLoc("block/solid_generator_front_on"),
                modLoc("block/solid_generator_top")
        );

        registerWorkingMachine(
                ERBlocks.STEAM_BOILER.get(),
                "steam_boiler",
                modLoc("block/steam_boiler_side"),
                modLoc("block/steam_boiler_front"),
                modLoc("block/steam_boiler_front_on"),
                modLoc("block/steam_boiler_top")
        );

        registerWorkingMachine(
                ERBlocks.STEAM_TURBINE.get(),
                "steam_turbine",
                modLoc("block/steam_turbine_side"),
                modLoc("block/steam_turbine_front"),
                modLoc("block/steam_turbine_front_on"),
                modLoc("block/steam_turbine_top")
        );

        registerWorkingMachine(
                ERBlocks.WATER_PUMP.get(),
                "water_pump",
                modLoc("block/water_pump_side"),
                modLoc("block/water_pump_front"),
                modLoc("block/water_pump_front_on"),
                modLoc("block/water_pump_top")
        );

        registerWorkingMachine(
                ERBlocks.FLUID_WASHER.get(),
                "fluid_washer",
                modLoc("block/fluid_washer_side"),
                modLoc("block/fluid_washer_front"),
                modLoc("block/fluid_washer_front_on"),
                modLoc("block/fluid_washer_top")
        );

        registerWorkingMachine(
                ERBlocks.CIRCUIT_ASSEMBLER.get(),
                "circuit_assembler",
                modLoc("block/circuit_assembler_side"),
                modLoc("block/circuit_assembler_front"),
                modLoc("block/circuit_assembler_front_on"),
                modLoc("block/circuit_assembler_top")
        );

        registerWorkingMachine(
                ERBlocks.CHEMICAL_REACTOR.get(),
                "chemical_reactor",
                modLoc("block/chemical_reactor_side"),
                modLoc("block/chemical_reactor_front"),
                modLoc("block/chemical_reactor_front_on"),
                modLoc("block/chemical_reactor_top")
        );

        registerWorkingMachine(
                ERBlocks.DNA_SEQUENCER.get(),
                "dna_sequencer",
                modLoc("block/dna_sequencer_side"),
                modLoc("block/dna_sequencer_front"),
                modLoc("block/dna_sequencer_front_on"),
                modLoc("block/dna_sequencer_top")
        );

        registerWorkingMachine(
                ERBlocks.BLAST_FURNACE_CONTROLLER.get(),
                "blast_furnace_controller",
                modLoc("block/blast_furnace_side"),
                modLoc("block/blast_furnace_front"),
                modLoc("block/blast_furnace_front_on"),
                modLoc("block/blast_furnace_top")
        );

        registerWorkingMachine(
                ERBlocks.DISTILLATION_TOWER_CONTROLLER.get(),
                "distillation_tower_controller",
                modLoc("block/distillation_tower_side"),
                modLoc("block/distillation_tower_front"),
                modLoc("block/distillation_tower_front_on"),
                modLoc("block/distillation_tower_top")
        );

        registerWorkingMachine(
                ERBlocks.CLEANROOM_CONTROLLER.get(),
                "cleanroom_controller",
                modLoc("block/cleanroom_side"),
                modLoc("block/cleanroom_front"),
                modLoc("block/cleanroom_front_on"),
                modLoc("block/cleanroom_top")
        );

        registerWorkingMachine(
                ERBlocks.PETROCHEMICAL_CONTROLLER.get(),
                "petrochemical_controller",
                modLoc("block/petrochemical_side"),
                modLoc("block/petrochemical_front"),
                modLoc("block/petrochemical_front_on"),
                modLoc("block/petrochemical_top")
        );

        registerWorkingMachine(
                ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get(),
                "photolithography_controller",
                modLoc("block/photolithography_side"),
                modLoc("block/photolithography_front"),
                modLoc("block/photolithography_front_on"),
                modLoc("block/photolithography_top")
        );

        registerWorkingMachine(
                ERBlocks.CRYOGENIC_CONTROLLER.get(),
                "cryogenic_controller",
                modLoc("block/cryogenic_side"),
                modLoc("block/cryogenic_front"),
                modLoc("block/cryogenic_front_on"),
                modLoc("block/cryogenic_top")
        );

        registerWorkingMachine(
                ERBlocks.BIOREACTOR_CONTROLLER.get(),
                "bioreactor_controller",
                modLoc("block/bioreactor_side"),
                modLoc("block/bioreactor_front"),
                modLoc("block/bioreactor_front_on"),
                modLoc("block/bioreactor_top")
        );

        registerWorkingMachine(
                ERBlocks.ACCELERATOR_CONTROLLER.get(),
                "accelerator_controller",
                modLoc("block/accelerator_side"),
                modLoc("block/accelerator_front"),
                modLoc("block/accelerator_front_on"),
                modLoc("block/accelerator_top")
        );

        registerWorkingMachine(
                ERBlocks.EXOTIC_FORGE_CONTROLLER.get(),
                "exotic_forge_controller",
                modLoc("block/exotic_forge_side"),
                modLoc("block/exotic_forge_front"),
                modLoc("block/exotic_forge_front_on"),
                modLoc("block/exotic_forge_top")
        );

        registerWorkingMachine(
                ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get(),
                "quantum_stabilizer_controller",
                modLoc("block/quantum_stabilizer_side"),
                modLoc("block/quantum_stabilizer_front"),
                modLoc("block/quantum_stabilizer_front_on"),
                modLoc("block/quantum_stabilizer_top")
        );

        registerWorkingMachine(
                ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get(),
                "convergence_chamber_controller",
                modLoc("block/convergence_chamber_side"),
                modLoc("block/convergence_chamber_front"),
                modLoc("block/convergence_chamber_front_on"),
                modLoc("block/convergence_chamber_top")
        );

        registerWorkingMachine(
                ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get(),
                "plasma_synthesizer_controller",
                modLoc("block/plasma_synthesizer_side"),
                modLoc("block/plasma_synthesizer_front"),
                modLoc("block/plasma_synthesizer_front_on"),
                modLoc("block/plasma_synthesizer_top")
        );

        registerWorkingMachine(
                ERBlocks.ENTROPY_REVERSER_CONTROLLER.get(),
                "entropy_reverser_controller",
                modLoc("block/entropy_reverser_side"),
                modLoc("block/entropy_reverser_front"),
                modLoc("block/entropy_reverser_front_on"),
                modLoc("block/entropy_reverser_top")
        );

        registerWorkingMachine(
                ERBlocks.FUSION_CHAMBER_CONTROLLER.get(),
                "fusion_chamber_controller",
                modLoc("block/fusion_chamber_side"),
                modLoc("block/fusion_chamber_front"),
                modLoc("block/fusion_chamber_front_on"),
                modLoc("block/fusion_chamber_top")
        );

        registerWorkingMachine(
                ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get(),
                "extreme_assembler_controller",
                modLoc("block/extreme_assembler_side"),
                modLoc("block/extreme_assembler_front"),
                modLoc("block/extreme_assembler_front_on"),
                modLoc("block/extreme_assembler_top")
        );

        // Analyseur d'arbre de craft ME orientable avec état LIT (connecté / hors ligne)
        ModelFile analyzerOff = models().orientable(
                "me_crafting_tree_analyzer",
                modLoc("block/me_crafting_tree_analyzer_side"),
                modLoc("block/me_crafting_tree_analyzer_front"),
                modLoc("block/me_crafting_tree_analyzer_side")
        );
        ModelFile analyzerOn = models().orientable(
                "me_crafting_tree_analyzer_active",
                modLoc("block/me_crafting_tree_analyzer_side"),
                modLoc("block/me_crafting_tree_analyzer_front_active"),
                modLoc("block/me_crafting_tree_analyzer_side")
        );
        getVariantBuilder(ERBlocks.ME_CRAFTING_TREE_ANALYZER.get()).forAllStates(state -> {
            Direction facing = state.getValue(MECraftingTreeAnalyzerBlock.FACING);
            boolean lit = state.getValue(MECraftingTreeAnalyzerBlock.LIT);
            return ConfiguredModel.builder()
                    .modelFile(lit ? analyzerOn : analyzerOff)
                    .rotationY(((int) facing.toYRot() + 180) % 360)
                    .build();
        });
        simpleBlockItem(ERBlocks.ME_CRAFTING_TREE_ANALYZER.get(), analyzerOff);

        // Banc de recherche orientable
        ModelFile benchModel = models().orientable(
                "research_bench",
                modLoc("block/research_bench_side"),
                modLoc("block/research_bench_front"),
                modLoc("block/research_bench_top")
        );
        getVariantBuilder(ERBlocks.RESEARCH_BENCH.get()).forAllStates(state -> {
            Direction facing = state.getValue(ResearchBenchBlock.FACING);
            return ConfiguredModel.builder()
                    .modelFile(benchModel)
                    .rotationY(((int) facing.toYRot() + 180) % 360)
                    .build();
        });
        simpleBlockItem(ERBlocks.RESEARCH_BENCH.get(), benchModel);

        // Blocs générés par ERMaterials (minerais + blocs de stockage)
        for (MaterialEntry material : ERMaterials.all()) {
            material.blocks().values().forEach(blockHolder -> {
                Block block = blockHolder.get();
                simpleBlockWithItem(block, cubeAll(block));
            });
        }
    }

    private void registerWorkingMachine(
            Block block,
            String baseName,
            ResourceLocation side,
            ResourceLocation frontOff,
            ResourceLocation frontOn,
            ResourceLocation top
    ) {
        ModelFile offModel = models().orientable(baseName, side, frontOff, top);
        ModelFile onModel = models().orientable(baseName + "_on", side, frontOn, top);

        getVariantBuilder(block).forAllStates(state -> {
            Direction facing = state.getValue(AbstractMachineBlock.FACING);
            boolean working = state.getValue(AbstractMachineBlock.WORKING);
            return ConfiguredModel.builder()
                    .modelFile(working ? onModel : offModel)
                    .rotationY(((int) facing.toYRot() + 180) % 360)
                    .build();
        });
        simpleBlockItem(block, offModel);
    }

    private void registerFarmland(Block block, String name) {
        ModelFile model = models().cubeBottomTop(
                name,
                modLoc("block/" + name + "_side"),
                modLoc("block/" + name + "_side"),
                modLoc("block/" + name + "_top")
        );
        simpleBlockWithItem(block, model);
    }
}
