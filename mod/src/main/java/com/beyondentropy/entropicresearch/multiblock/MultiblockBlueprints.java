package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.EntropicResearch;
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
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Registre commun (serveur-safe) des blueprints auto-constructibles par le Constructeur de multiblocks :
 * - Tous les multiblocks Entropic Research (Haut-Fourneau, Tour de distillation, Salle blanche)
 * - Tous les multiblocks Mekanism & Mekanism Generators (dépendance souple)
 */
public final class MultiblockBlueprints {
    private static Map<Block, MultiblockBlueprint> cache;

    private MultiblockBlueprints() {}

    public static Optional<MultiblockBlueprint> findByAnchor(Block block) {
        return Optional.ofNullable(getMap().get(block));
    }

    private static Map<Block, MultiblockBlueprint> getMap() {
        if (cache == null) {
            Map<Block, MultiblockBlueprint> map = new HashMap<>();
            registerEntropicResearch(map);
            if (ModList.get().isLoaded("mekanism")) {
                registerMekanism(map);
            }
            if (ModList.get().isLoaded("mekanismgenerators")) {
                registerMekanismGenerators(map);
            }
            cache = Map.copyOf(map);
        }
        return cache;
    }

    private static void registerEntropicResearch(Map<Block, MultiblockBlueprint> map) {
        // 1. Haut-Fourneau 3x3x3 (évolutif T1 -> T3 Alliage renforcé -> T5 Céramique)
        put(map, fromERPattern(
                "blast_furnace",
                ERBlocks.BLAST_FURNACE_CONTROLLER.get(),
                BlastFurnaceControllerBlockEntity.PATTERN,
                Map.of('F', ERBlocks.FIREBRICK_CASING.get().defaultBlockState()),
                Map.of('F', BlastFurnaceControllerBlockEntity::isValidWallBlock),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.FIREBRICK_CASING.get().defaultBlockState()
        ));

        // 2. Tour de distillation 3x5x3
        Predicate<BlockState> dtWall = s -> s.is(ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                || s.is(ERBlocks.FLUID_INPUT_PORT.get())
                || s.is(ERBlocks.FLUID_OUTPUT_PORT.get())
                || s.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || s.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || s.is(ERBlocks.REDSTONE_PORT.get());
        put(map, fromERPattern(
                "distillation_tower",
                ERBlocks.DISTILLATION_TOWER_CONTROLLER.get(),
                DistillationTowerBlockEntity.PATTERN,
                Map.of('S', ERBlocks.INDUSTRIAL_STEEL_CASING.get().defaultBlockState()),
                Map.of('S', dtWall),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 2, 1), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 3, 1), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 1), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.INDUSTRIAL_STEEL_CASING.get().defaultBlockState()
        ));

        // 3. Salle blanche 5x4x5
        Predicate<BlockState> crWall = s -> s.is(ERBlocks.CLEANROOM_CASING.get())
                || s.is(ERBlocks.ITEM_INPUT_PORT.get())
                || s.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || s.is(ERBlocks.FLUID_INPUT_PORT.get())
                || s.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || s.is(ERBlocks.REDSTONE_PORT.get());
        Predicate<BlockState> crWindow = s -> s.is(ERBlocks.CLEANROOM_GLASS.get()) || crWall.test(s);
        put(map, fromERPattern(
                "cleanroom",
                ERBlocks.CLEANROOM_CONTROLLER.get(),
                CleanroomBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.CLEANROOM_CASING.get().defaultBlockState(),
                        'G', ERBlocks.CLEANROOM_GLASS.get().defaultBlockState()
                ),
                Map.of('W', crWall, 'G', crWindow),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.CLEANROOM_CASING.get().defaultBlockState()
        ));

        // 4. Chambre de convergence arcanique 5x5x5 (T5 ARCANA)
        put(map, fromERPattern(
                "convergence_chamber",
                ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get(),
                ConvergenceChamberBlockEntity.PATTERN,
                Map.of(
                        'A', ERBlocks.ARCANE_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ARCANE_GLASS.get().defaultBlockState(),
                        'K', ERBlocks.ARCANE_FOCUS_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'A', ConvergenceChamberBlockEntity::isValidSolidWall,
                        'G', ConvergenceChamberBlockEntity::isValidWindowOrWall,
                        'K', s -> s.is(ERBlocks.ARCANE_FOCUS_CORE.get())
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.ARCANE_CASING.get().defaultBlockState()
        ));

        // 5. Synthétiseur à plasma haute énergie 5x5x5 (T6 Criticality)
        put(map, fromERPattern(
                "plasma_synthesizer",
                ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get(),
                PlasmaSynthesizerBlockEntity.PATTERN,
                Map.of(
                        'S', ERBlocks.SHIELDED_CASING.get().defaultBlockState(),
                        'G', ERBlocks.SHIELDED_GLASS.get().defaultBlockState(),
                        'P', ERBlocks.PLASMA_CONTAINMENT_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'S', PlasmaSynthesizerBlockEntity::isValidSolidWall,
                        'G', PlasmaSynthesizerBlockEntity::isValidWindowOrWall,
                        'P', s -> s.is(ERBlocks.PLASMA_CONTAINMENT_CORE.get())
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.SHIELDED_CASING.get().defaultBlockState()
        ));

        // 6. Monolithe Inverseur d'Entropie 13x13x13 (T12 Beyond Entropy — 4 pylônes internes + singularité 3D colossale)
        put(map, fromERPattern(
                "entropy_reverser",
                ERBlocks.ENTROPY_REVERSER_CONTROLLER.get(),
                EntropyReverserBlockEntity.PATTERN,
                Map.of(
                        'E', ERBlocks.ENTROPIC_CASING.get().defaultBlockState(),
                        'P', ERBlocks.DRACONIC_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ENTROPIC_GLASS.get().defaultBlockState(),
                        'K', ERBlocks.SINGULARITY_STABILIZER_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'E', EntropyReverserBlockEntity::isValidSolidWall,
                        'P', EntropyReverserBlockEntity::isValidPylonBlock,
                        'G', EntropyReverserBlockEntity::isValidWindowOrWall,
                        'K', s -> s.is(ERBlocks.SINGULARITY_STABILIZER_CORE.get())
                ),
                Map.of(
                        new BlockPos(4, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(5, 1, 0), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(7, 1, 0), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(8, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 12), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(6, 1, 12), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(8, 1, 12), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.ENTROPIC_CASING.get().defaultBlockState()
        ));

        // 7. Cathédrale de Fusion Draconique 9x9x9 (T9 — Automatisation Draconic Evolution x AE2)
        put(map, fromERPattern(
                "fusion_chamber",
                ERBlocks.FUSION_CHAMBER_CONTROLLER.get(),
                FusionChamberBlockEntity.PATTERN,
                Map.of(
                        'S', ERBlocks.SHIELDED_CASING.get().defaultBlockState(),
                        'A', ERBlocks.ARCANE_CASING.get().defaultBlockState(),
                        'G', ERBlocks.SHIELDED_GLASS.get().defaultBlockState(),
                        'F', ERBlocks.FUSION_MATRIX_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'S', FusionChamberBlockEntity::isValidSolidWall,
                        'A', FusionChamberBlockEntity::isValidArcanePillar,
                        'G', FusionChamberBlockEntity::isValidWindowOrWall,
                        'F', s -> s.is(ERBlocks.FUSION_MATRIX_CORE.get())
                ),
                Map.of(
                        new BlockPos(3, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(5, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 8), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(5, 1, 8), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.SHIELDED_CASING.get().defaultBlockState()
        ));

        // 8. Assembleur Transfini 5x5x5 (T10 — Automatisation Re:Avaritia 9x9 x AE2)
        put(map, fromERPattern(
                "extreme_assembler",
                ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get(),
                ExtremeAssemblerBlockEntity.PATTERN,
                Map.of(
                        'S', ERBlocks.SHIELDED_CASING.get().defaultBlockState(),
                        'W', ERBlocks.CLEANROOM_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ARCANE_GLASS.get().defaultBlockState(),
                        'X', ERBlocks.EXTREME_ASSEMBLY_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'S', ExtremeAssemblerBlockEntity::isValidSolidWall,
                        'W', ExtremeAssemblerBlockEntity::isValidPrecisionPillar,
                        'G', ExtremeAssemblerBlockEntity::isValidWindowOrWall,
                        'X', s -> s.is(ERBlocks.EXTREME_ASSEMBLY_CORE.get())
                ),
                Map.of(
                        new BlockPos(1, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.SHIELDED_CASING.get().defaultBlockState()
        ));

        // 9. Complexe pétrochimique 5x5x5 (Phase B, T3–T5)
        put(map, fromERPattern(
                "petrochemical_complex",
                ERBlocks.PETROCHEMICAL_CONTROLLER.get(),
                PetrochemicalComplexBlockEntity.PATTERN,
                Map.of(
                        'S', ERBlocks.INDUSTRIAL_STEEL_CASING.get().defaultBlockState(),
                        'G', ERBlocks.CLEANROOM_GLASS.get().defaultBlockState(),
                        'K', ERBlocks.PETROCHEMICAL_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'S', PetrochemicalComplexBlockEntity::isValidSolidWall,
                        'G', PetrochemicalComplexBlockEntity::isValidWindowOrWall,
                        'K', s -> s.is(ERBlocks.PETROCHEMICAL_CORE.get())
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 1), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 1), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 4), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.INDUSTRIAL_STEEL_CASING.get().defaultBlockState()
        ));

        // 10. Unité de photolithographie 5x4x5 (Phase B, T4–T10)
        put(map, fromERPattern(
                "photolithography_unit",
                ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get(),
                PhotolithographyUnitBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.CLEANROOM_CASING.get().defaultBlockState(),
                        'G', ERBlocks.CLEANROOM_GLASS.get().defaultBlockState(),
                        'L', ERBlocks.PHOTOLITHOGRAPHY_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'W', PhotolithographyUnitBlockEntity::isValidSolidWall,
                        'G', PhotolithographyUnitBlockEntity::isValidWindowOrWall,
                        'L', s -> s.is(ERBlocks.PHOTOLITHOGRAPHY_CORE.get())
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 4), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 4), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.CLEANROOM_CASING.get().defaultBlockState()
        ));

        // 11. Centrale cryogénique 5x5x5 (Phase C, T5–T8)
        put(map, fromERPattern(
                "cryogenic_plant",
                ERBlocks.CRYOGENIC_CONTROLLER.get(),
                CryogenicPlantBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.CERAMIC_COMPOSITE_CASING.get().defaultBlockState(),
                        'G', ERBlocks.CLEANROOM_GLASS.get().defaultBlockState(),
                        'Q', ERBlocks.CRYOGENIC_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'W', CryogenicPlantBlockEntity::isValidSolidWall,
                        'G', CryogenicPlantBlockEntity::isValidWindowOrWall,
                        'Q', s -> s.is(ERBlocks.CRYOGENIC_CORE.get())
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 1), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 1), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 4), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.CERAMIC_COMPOSITE_CASING.get().defaultBlockState()
        ));

        // 12. Bioréacteur technomagique 5x5x5 (Phase C, T6–T7)
        put(map, fromERPattern(
                "technomagic_bioreactor",
                ERBlocks.BIOREACTOR_CONTROLLER.get(),
                BioreactorBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.ARCANE_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ARCANE_GLASS.get().defaultBlockState(),
                        'B', ERBlocks.BIOREACTOR_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'W', BioreactorBlockEntity::isValidSolidWall,
                        'G', BioreactorBlockEntity::isValidWindowOrWall,
                        'B', s -> s.is(ERBlocks.BIOREACTOR_CORE.get())
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 1), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 1), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 4), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.ARCANE_CASING.get().defaultBlockState()
        ));

        // 13. Accélérateur de particules Synchrotron 13x5x13 (Phase C, T7–T8)
        put(map, fromERPattern(
                "particle_accelerator",
                ERBlocks.ACCELERATOR_CONTROLLER.get(),
                ParticleAcceleratorBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.SUPERCONDUCTING_CASING.get().defaultBlockState(),
                        'G', ERBlocks.SHIELDED_GLASS.get().defaultBlockState(),
                        'M', ERBlocks.ACCELERATOR_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'W', ParticleAcceleratorBlockEntity::isValidSolidWall,
                        'G', ParticleAcceleratorBlockEntity::isValidWindowOrWall,
                        'M', s -> s.is(ERBlocks.ACCELERATOR_CORE.get())
                ),
                Map.of(
                        new BlockPos(4, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(8, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 6), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(12, 1, 6), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(5, 1, 12), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(6, 1, 12), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(7, 1, 12), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.SUPERCONDUCTING_CASING.get().defaultBlockState()
        ));

        // 14. Forge de matière exotique 5x5x5 (Phase D, T8–T9)
        put(map, fromERPattern(
                "exotic_matter_forge",
                ERBlocks.EXOTIC_FORGE_CONTROLLER.get(),
                ExoticForgeBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.SUPERCONDUCTING_CASING.get().defaultBlockState(),
                        'G', ERBlocks.SHIELDED_GLASS.get().defaultBlockState(),
                        'X', ERBlocks.EXOTIC_FORGE_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'W', ExoticForgeBlockEntity::isValidSolidWall,
                        'G', ExoticForgeBlockEntity::isValidWindowOrWall,
                        'X', s -> s.is(ERBlocks.EXOTIC_FORGE_CORE.get())
                ),
                Map.of(
                        new BlockPos(0, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(1, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(3, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 1), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 1), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(2, 1, 4), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.SUPERCONDUCTING_CASING.get().defaultBlockState()
        ));

        // 15. Observatoire / Stabilisateur quantique 11x9x11 (Phase D, T10–T11)
        put(map, fromERPattern(
                "quantum_stabilizer",
                ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get(),
                QuantumStabilizerBlockEntity.PATTERN,
                Map.of(
                        'W', ERBlocks.DRACONIC_CASING.get().defaultBlockState(),
                        'G', ERBlocks.ENTROPIC_GLASS.get().defaultBlockState(),
                        'Q', ERBlocks.QUANTUM_STABILIZER_CORE.get().defaultBlockState()
                ),
                Map.of(
                        'W', QuantumStabilizerBlockEntity::isValidSolidWall,
                        'G', QuantumStabilizerBlockEntity::isValidWindowOrWall,
                        'Q', s -> s.is(ERBlocks.QUANTUM_STABILIZER_CORE.get())
                ),
                Map.of(
                        new BlockPos(3, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 0), ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(6, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(7, 1, 0), ERBlocks.FLUID_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(0, 1, 5), ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(10, 1, 5), ERBlocks.ITEM_OUTPUT_PORT.get().defaultBlockState(),
                        new BlockPos(4, 1, 10), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState(),
                        new BlockPos(6, 1, 10), ERBlocks.ENERGY_INPUT_PORT.get().defaultBlockState()
                ),
                ERBlocks.DRACONIC_CASING.get().defaultBlockState()
        ));
    }

    private static void registerMekanism(Map<Block, MultiblockBlueprint> map) {
        // Dynamic Tank 3x3x3 (ancre : Dynamic Valve en (1,1,0))
        registerMek(map, "mekanism/dynamic_tank", "mekanism:dynamic_valve", 1, 1, 0,
                List.of(
                        new String[]{"TTT", "TTT", "TTT"},
                        new String[]{"TVT", "G G", "TGT"},
                        new String[]{"TTT", "TGT", "TTT"}
                ),
                Map.of('T', "mekanism:dynamic_tank", 'V', "mekanism:dynamic_valve", 'G', "mekanism:structural_glass"),
                "mekanism:dynamic_tank");

        // Thermal Evaporation Plant 4x4x4 (ancre : Controller en (1,1,0))
        registerMek(map, "mekanism/thermal_evaporation", "mekanism:thermal_evaporation_controller", 1, 1, 0,
                List.of(
                        new String[]{"BBBB", "BBBB", "BBBB", "BBBB"},
                        new String[]{"BCVB", "B  B", "V  B", "BBBB"},
                        new String[]{"BGGB", "G  G", "G  G", "BGGB"},
                        new String[]{"BBBB", "B  B", "B  B", "BBBB"}
                ),
                Map.of(
                        'B', "mekanism:thermal_evaporation_block",
                        'C', "mekanism:thermal_evaporation_controller",
                        'V', "mekanism:thermal_evaporation_valve",
                        'G', "mekanism:structural_glass"
                ),
                "mekanism:thermal_evaporation_block");

        // Induction Matrix 4x3x3 (ancre : Induction Port en (1,1,0))
        registerMek(map, "mekanism/induction_matrix", "mekanism:induction_port", 1, 1, 0,
                List.of(
                        new String[]{"CCCC", "CCCC", "CCCC"},
                        new String[]{"CPPC", "GKEG", "CGGC"},
                        new String[]{"CCCC", "CGGC", "CCCC"}
                ),
                Map.of(
                        'C', "mekanism:induction_casing",
                        'P', "mekanism:induction_port",
                        'G', "mekanism:structural_glass",
                        'K', "mekanism:basic_induction_cell",
                        'E', "mekanism:basic_induction_provider"
                ),
                "mekanism:induction_casing");

        // Thermoelectric Boiler 3x5x3 (ancre : Boiler Valve en (1,1,0))
        registerMek(map, "mekanism/thermoelectric_boiler", "mekanism:boiler_valve", 1, 1, 0,
                List.of(
                        new String[]{"CCC", "CCC", "CCC"},
                        new String[]{"CVC", "VHV", "CGC"},
                        new String[]{"CGC", "GDG", "CGC"},
                        new String[]{"CVC", "G G", "CGC"},
                        new String[]{"CCC", "CGC", "CCC"}
                ),
                Map.of(
                        'C', "mekanism:boiler_casing",
                        'V', "mekanism:boiler_valve",
                        'G', "mekanism:structural_glass",
                        'H', "mekanism:superheating_element",
                        'D', "mekanism:pressure_disperser"
                ),
                "mekanism:boiler_casing");

        // Supercritical Phase Shifter / SPS 7x7x7 (ancre : SPS Port avant en (3,3,0))
        registerMekSps(map);
    }

    private static void registerMekSps(Map<Block, MultiblockBlueprint> map) {
        Optional<Block> port = block("mekanism:sps_port");
        Optional<Block> casing = block("mekanism:sps_casing");
        Optional<Block> glass = block("mekanism:structural_glass");
        Optional<Block> coil = block("mekanism:supercharged_coil");
        if (port.isEmpty() || casing.isEmpty() || glass.isEmpty() || coil.isEmpty()) {
            return;
        }

        List<String[]> layers = List.of(
                new String[]{"  CCC  ", " CCGCC ", "CGGGGGC", "CGGGGGC", "CGGGGGC", " CCGCC ", "  CCC  "},
                new String[]{" CCGCC ", "C     C", "C     C", "G     G", "C     C", "C     C", " CCGCC "},
                new String[]{"CGGGGGC", "C     C", "G     G", "G     G", "G     G", "C     C", "CGGGGGC"},
                new String[]{"CGGPGGC", "G     G", "G     G", "PL   RP", "G     G", "G     G", "CGGPGGC"},
                new String[]{"CGGGGGC", "C     C", "G     G", "G     G", "G     G", "C     C", "CGGGGGC"},
                new String[]{" CCGCC ", "C     C", "C     C", "G     G", "C     C", "C     C", " CCGCC "},
                new String[]{"  CCC  ", " CCGCC ", "CGGGGGC", "CGGGGGC", "CGGGGGC", " CCGCC ", "  CCC  "}
        );

        Map<Character, BlockState> states = Map.of(
                'C', casing.get().defaultBlockState(),
                'P', port.get().defaultBlockState(),
                'G', glass.get().defaultBlockState(),
                'L', withFacing(coil.get().defaultBlockState(), Direction.EAST),
                'R', withFacing(coil.get().defaultBlockState(), Direction.WEST)
        );
        put(map, fromStringLayers("mekanism/sps", port.get(), 3, 3, 0, layers, states, casing.get().defaultBlockState()));
    }

    private static void registerMekanismGenerators(Map<Block, MultiblockBlueprint> map) {
        // Industrial Turbine 5x6x5 (ancre : Rotational Complex au centre (2,3,2))
        registerMek(map, "mekanism/industrial_turbine", "mekanismgenerators:rotational_complex", 2, 3, 2,
                List.of(
                        new String[]{"CCCCC", "CCCCC", "CCCCC", "CCCCC", "CCCCC"},
                        new String[]{"CGVGC", "G   G", "V R G", "G   G", "CGGGC"},
                        new String[]{"CGGGC", "G   G", "G R G", "G   G", "CGGGC"},
                        new String[]{"CEEEC", "EDDDE", "EDXDE", "EDDDE", "CEEEC"},
                        new String[]{"CEEEC", "ES SE", "E K E", "ES SE", "CEEEC"},
                        new String[]{"CCCCC", "CEEEC", "CEEEC", "CEEEC", "CCCCC"}
                ),
                Map.of(
                        'C', "mekanismgenerators:turbine_casing",
                        'V', "mekanismgenerators:turbine_valve",
                        'E', "mekanismgenerators:turbine_vent",
                        'R', "mekanismgenerators:turbine_rotor",
                        'X', "mekanismgenerators:rotational_complex",
                        'K', "mekanismgenerators:electromagnetic_coil",
                        'S', "mekanismgenerators:saturating_condenser",
                        'D', "mekanism:pressure_disperser",
                        'G', "mekanism:structural_glass"
                ),
                "mekanismgenerators:turbine_casing");

        // Fission Reactor 3x4x3 (ancre : Fission Reactor Port en (1,1,0))
        registerMek(map, "mekanism/fission_reactor", "mekanismgenerators:fission_reactor_port", 1, 1, 0,
                List.of(
                        new String[]{"CCC", "CCC", "CCC"},
                        new String[]{"CPC", "PFP", "CGC"},
                        new String[]{"CGC", "GRG", "CGC"},
                        new String[]{"CCC", "CGC", "CCC"}
                ),
                Map.of(
                        'C', "mekanismgenerators:fission_reactor_casing",
                        'P', "mekanismgenerators:fission_reactor_port",
                        'G', "mekanismgenerators:reactor_glass",
                        'F', "mekanismgenerators:fission_fuel_assembly",
                        'R', "mekanismgenerators:control_rod_assembly"
                ),
                "mekanismgenerators:fission_reactor_casing");

        // Fusion Reactor 5x5x5 (ancre : Fusion Reactor Controller au centre du toit (2,4,2))
        registerMek(map, "mekanism/fusion_reactor", "mekanismgenerators:fusion_reactor_controller", 2, 4, 2,
                List.of(
                        new String[]{" FFF ", "FFGFF", "FGGGF", "FFGFF", " FFF "},
                        new String[]{"FFGFF", "F   F", "G   G", "F   F", "FFGFF"},
                        new String[]{"FGLGF", "G   G", "P   P", "G   G", "FGGGF"},
                        new String[]{"FFGFF", "F   F", "G   G", "F   F", "FFGFF"},
                        new String[]{" FFF ", "FFGFF", "FGKGF", "FFGFF", " FFF "}
                ),
                Map.of(
                        'F', "mekanismgenerators:fusion_reactor_frame",
                        'P', "mekanismgenerators:fusion_reactor_port",
                        'L', "mekanismgenerators:laser_focus_matrix",
                        'G', "mekanismgenerators:reactor_glass",
                        'K', "mekanismgenerators:fusion_reactor_controller"
                ),
                "mekanismgenerators:fusion_reactor_frame");
    }

    private static MultiblockBlueprint fromERPattern(
            String idPath,
            Block controller,
            MultiblockPattern pattern,
            Map<Character, BlockState> symbolStates,
            Map<Character, Predicate<BlockState>> validPredicates,
            Map<BlockPos, BlockState> portShowcase,
            BlockState fallbackCasing
    ) {
        List<MultiblockBlueprint.Slot> slots = new ArrayList<>();
        List<String[]> layers = pattern.layers();
        for (int y = 0; y < layers.size(); y++) {
            String[] rows = layers.get(y);
            for (int z = 0; z < rows.length; z++) {
                String row = rows[z];
                for (int x = 0; x < row.length(); x++) {
                    char ch = row.charAt(x);
                    if (ch == '?' || ch == 'C') {
                        continue;
                    }
                    if (ch == ' ') {
                        slots.add(new MultiblockBlueprint.Slot(x, y, z, null, null, true, BlockState::isAir));
                        continue;
                    }
                    BlockPos lp = new BlockPos(x, y, z);
                    BlockState showcase = portShowcase.get(lp);
                    BlockState primary = (showcase != null) ? showcase : symbolStates.get(ch);
                    BlockState fallback = (primary != null && !primary.is(fallbackCasing.getBlock())) ? fallbackCasing : null;
                    slots.add(new MultiblockBlueprint.Slot(x, y, z, primary, fallback, false, validPredicates.get(ch)));
                }
            }
        }
        return new MultiblockBlueprint(
                EntropicResearch.id(idPath),
                controller,
                pattern.controllerX(),
                pattern.controllerY(),
                pattern.controllerZ(),
                slots
        );
    }

    private static void registerMek(
            Map<Block, MultiblockBlueprint> map,
            String idPath,
            String anchorId,
            int ax,
            int ay,
            int az,
            List<String[]> layers,
            Map<Character, String> blockIds,
            String fallbackCasingId
    ) {
        Optional<Block> anchor = block(anchorId);
        Optional<Block> fallback = block(fallbackCasingId);
        if (anchor.isEmpty() || fallback.isEmpty()) {
            return;
        }
        Map<Character, BlockState> states = new HashMap<>();
        for (Map.Entry<Character, String> e : blockIds.entrySet()) {
            Optional<Block> b = block(e.getValue());
            if (b.isEmpty()) {
                return;
            }
            states.put(e.getKey(), b.get().defaultBlockState());
        }
        put(map, fromStringLayers(idPath, anchor.get(), ax, ay, az, layers, states, fallback.get().defaultBlockState()));
    }

    private static MultiblockBlueprint fromStringLayers(
            String idPath,
            Block anchorBlock,
            int ax,
            int ay,
            int az,
            List<String[]> layers,
            Map<Character, BlockState> states,
            BlockState fallbackCasing
    ) {
        List<MultiblockBlueprint.Slot> slots = new ArrayList<>();
        for (int y = 0; y < layers.size(); y++) {
            String[] rows = layers.get(y);
            for (int z = 0; z < rows.length; z++) {
                String row = rows[z];
                for (int x = 0; x < row.length(); x++) {
                    if (x == ax && y == ay && z == az) {
                        continue;
                    }
                    char ch = row.charAt(x);
                    if (ch == ' ' || ch == '?') {
                        continue;
                    }
                    BlockState primary = states.get(ch);
                    if (primary == null) {
                        continue;
                    }
                    // Le verre peut se replier sur le casing si le joueur n'a pas de verre
                    BlockState fallback = (ch == 'G') ? fallbackCasing : null;
                    slots.add(new MultiblockBlueprint.Slot(x, y, z, primary, fallback, false, null));
                }
            }
        }
        return new MultiblockBlueprint(EntropicResearch.id(idPath), anchorBlock, ax, ay, az, slots);
    }

    private static void put(Map<Block, MultiblockBlueprint> map, MultiblockBlueprint bp) {
        map.put(bp.anchorBlock(), bp);
    }

    private static Optional<Block> block(String id) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id));
    }

    private static BlockState withFacing(BlockState state, Direction dir) {
        for (Property<?> prop : state.getProperties()) {
            if (prop instanceof DirectionProperty dp && "facing".equals(dp.getName()) && dp.getPossibleValues().contains(dir)) {
                return state.setValue(dp, dir);
            }
        }
        return state;
    }
}
