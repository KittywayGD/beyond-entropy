package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.EntropicResearch;
import dev.emi.emi.api.EmiRegistry;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.fml.ModList;

/**
 * Enregistre des previews 3D interactives EMI pour les multiblocks de Mekanism,
 * Mekanism Generators et OmniSequence: Transfinite (molecularmanipulator) en dépendance souple.
 */
public final class ExternalMultiblockPreviews {
    private ExternalMultiblockPreviews() {}

    public static void registerAll(EmiRegistry registry) {
        if (ModList.get().isLoaded("mekanism")) {
            registerMekanism(registry);
        }
        if (ModList.get().isLoaded("mekanismgenerators")) {
            registerMekanismGenerators(registry);
        }
        if (ModList.get().isLoaded("molecularmanipulator")) {
            registerOmniSequence(registry);
        }
    }

    // =========================================================================
    // MEKANISM (Dynamic Tank, Thermal Evaporation, Induction Matrix, Boiler, SPS)
    // =========================================================================

    private static void registerMekanism(EmiRegistry registry) {
        // 1. Dynamic Tank (3x3x3 starter, extensible jusqu'à 18x18x18)
        registerPattern(registry, "mekanism/dynamic_tank", "mekanism:dynamic_valve",
                List.of(
                        new String[]{"TTT", "TTT", "TTT"},
                        new String[]{"TVT", "G G", "TGT"},
                        new String[]{"TTT", "TGT", "TTT"}
                ),
                Map.of(
                        'T', "mekanism:dynamic_tank",
                        'V', "mekanism:dynamic_valve",
                        'G', "mekanism:structural_glass"
                ),
                "emi.entropic_research.multiblock.note.mek_dynamic_tank");

        // 2. Thermal Evaporation Plant (4x4x4 starter, extensible en hauteur 3..18)
        registerPattern(registry, "mekanism/thermal_evaporation", "mekanism:thermal_evaporation_controller",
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
                "emi.entropic_research.multiblock.note.mek_evaporation");

        // 3. Induction Matrix (4x3x3 starter valide : 1 Cell + 1 Provider, extensible 18x18x18)
        registerPattern(registry, "mekanism/induction_matrix", "mekanism:induction_port",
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
                "emi.entropic_research.multiblock.note.mek_induction_matrix");

        // 4. Thermoelectric Boiler (3x5x3 starter : Heater Y=1, Disperser Y=2, Steam Y=3)
        registerPattern(registry, "mekanism/thermoelectric_boiler", "mekanism:boiler_valve",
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
                "emi.entropic_research.multiblock.note.mek_boiler");

        // 5. Supercritical Phase Shifter / SPS (7x7x7 cube chanfreiné exact : 60 SPS Casings)
        registerSps(registry);
    }

    private static void registerSps(EmiRegistry registry) {
        Optional<Block> portOpt = block("mekanism:sps_port");
        Optional<Block> casingOpt = block("mekanism:sps_casing");
        Optional<Block> glassOpt = block("mekanism:structural_glass");
        Optional<Block> coilOpt = block("mekanism:supercharged_coil");
        if (portOpt.isEmpty() || casingOpt.isEmpty() || glassOpt.isEmpty() || coilOpt.isEmpty()) {
            return;
        }

        List<String[]> layers = List.of(
                new String[]{
                        "  CCC  ",
                        " CCGCC ",
                        "CGGGGGC",
                        "CGGGGGC",
                        "CGGGGGC",
                        " CCGCC ",
                        "  CCC  "
                },
                new String[]{
                        " CCGCC ",
                        "C     C",
                        "C     C",
                        "G     G",
                        "C     C",
                        "C     C",
                        " CCGCC "
                },
                new String[]{
                        "CGGGGGC",
                        "C     C",
                        "G     G",
                        "G     G",
                        "G     G",
                        "C     C",
                        "CGGGGGC"
                },
                new String[]{
                        "CGGPGGC",
                        "G     G",
                        "G     G",
                        "PL   RP",
                        "G     G",
                        "G     G",
                        "CGGPGGC"
                },
                new String[]{
                        "CGGGGGC",
                        "C     C",
                        "G     G",
                        "G     G",
                        "G     G",
                        "C     C",
                        "CGGGGGC"
                },
                new String[]{
                        " CCGCC ",
                        "C     C",
                        "C     C",
                        "G     G",
                        "C     C",
                        "C     C",
                        " CCGCC "
                },
                new String[]{
                        "  CCC  ",
                        " CCGCC ",
                        "CGGGGGC",
                        "CGGGGGC",
                        "CGGGGGC",
                        " CCGCC ",
                        "  CCC  "
                }
        );

        Map<Character, BlockState> legend = Map.of(
                'C', casingOpt.get().defaultBlockState(),
                'P', portOpt.get().defaultBlockState(),
                'G', glassOpt.get().defaultBlockState(),
                'L', withFacing(coilOpt.get().defaultBlockState(), Direction.EAST),
                'R', withFacing(coilOpt.get().defaultBlockState(), Direction.WEST)
        );

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.fromPatternStrings(
                EntropicResearch.id("/multiblock/mekanism/sps"),
                portOpt.get(),
                layers,
                legend,
                "emi.entropic_research.multiblock.note.mek_sps"
        )));
    }

    // =========================================================================
    // MEKANISM GENERATORS (Industrial Turbine, Fission Reactor, Fusion Reactor)
    // =========================================================================

    private static void registerMekanismGenerators(EmiRegistry registry) {
        // 6. Industrial Turbine (5x6x5 starter complet)
        registerPattern(registry, "mekanism/industrial_turbine", "mekanismgenerators:rotational_complex",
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
                "emi.entropic_research.multiblock.note.mek_turbine");

        // 7. Fission Reactor (3x4x3 starter, extensible jusqu'à 18x18x18)
        registerPattern(registry, "mekanism/fission_reactor", "mekanismgenerators:fission_reactor_port",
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
                "emi.entropic_research.multiblock.note.mek_fission");

        // 8. Fusion Reactor (5x5x5 cube chanfreiné exact : 36 Fusion Reactor Frames)
        registerPattern(registry, "mekanism/fusion_reactor", "mekanismgenerators:fusion_reactor_controller",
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
                "emi.entropic_research.multiblock.note.mek_fusion");
    }

    // =========================================================================
    // OMNISEQUENCE: TRANSFINITE (molecularmanipulator) — lecture directe via réflexion
    // =========================================================================

    private static void registerOmniSequence(EmiRegistry registry) {
        // 1. Matter Fabrication Well (41x27x41)
        registerOmniPartStructure(
                registry,
                "omnisequence/matter_fabrication_well",
                "molecularmanipulator:matter_fabrication_controller",
                "com.atir.molecularmanipulator.blockentity.MatterFabricationStructure",
                "type",
                "partState",
                "emi.entropic_research.multiblock.note.omni_matter_well"
        );

        // 2. Sequence Array (61x29x61)
        registerOmniPartStructure(
                registry,
                "omnisequence/sequence_array",
                "molecularmanipulator:molecular_center_controller",
                "com.atir.molecularmanipulator.blockentity.MolecularCenterStructure",
                "partType",
                "partState",
                "emi.entropic_research.multiblock.note.omni_sequence_array"
        );

        // 3. Omni Computation Core (65x35x65)
        registerOmniBlockStructure(
                registry,
                "omnisequence/omni_computation_core",
                "molecularmanipulator:omni_computation_controller",
                "com.atir.molecularmanipulator.blockentity.OmniComputationStructure",
                "emi.entropic_research.multiblock.note.omni_computation"
        );

        // 4. Event Horizon Singularity Hub (97x129x97)
        registerOmniSingularityHub(registry);

        // 5. Star Computation Engine / Nine-Ring Star Orrery (Corps central 3x3x3)
        registerOmniStarOrrery(registry);
    }

    private static void registerOmniPartStructure(
            EmiRegistry registry,
            String idPath,
            String controllerId,
            String structureClassName,
            String partTypeGetter,
            String stateMethodName,
            String noteKey
    ) {
        Optional<Block> controllerOpt = block(controllerId);
        if (controllerOpt.isEmpty()) {
            return;
        }
        try {
            Class<?> structClass = Class.forName(structureClassName);
            Method partsMethod = structClass.getMethod("parts");
            List<?> parts = (List<?>) partsMethod.invoke(null);
            if (parts == null || parts.isEmpty()) {
                return;
            }

            Class<?> partClass = parts.getFirst().getClass();
            Method xM = partClass.getMethod("x");
            Method yM = partClass.getMethod("y");
            Method zM = partClass.getMethod("z");
            Method typeM = partClass.getMethod(partTypeGetter);
            Method stateM = structClass.getMethod(stateMethodName, typeM.getReturnType());

            List<MultiblockPreviewSpec.BlockEntry> entries = new ArrayList<>(parts.size());
            for (Object part : parts) {
                int x = (int) xM.invoke(part);
                int y = (int) yM.invoke(part);
                int z = (int) zM.invoke(part);
                Object pt = typeM.invoke(part);
                BlockState state = (BlockState) stateM.invoke(null, pt);
                if (state != null && !state.isAir()) {
                    entries.add(new MultiblockPreviewSpec.BlockEntry(x, y, z, state));
                }
            }

            registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.fromEntries(
                    EntropicResearch.id("/multiblock/" + idPath),
                    controllerOpt.get(),
                    entries,
                    noteKey
            )));
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("Failed to build EMI preview for {}", idPath, t);
        }
    }

    private static void registerOmniBlockStructure(
            EmiRegistry registry,
            String idPath,
            String controllerId,
            String structureClassName,
            String noteKey
    ) {
        Optional<Block> controllerOpt = block(controllerId);
        if (controllerOpt.isEmpty()) {
            return;
        }
        try {
            Class<?> structClass = Class.forName(structureClassName);
            Method partsMethod = structClass.getMethod("parts");
            List<?> parts = (List<?>) partsMethod.invoke(null);
            if (parts == null || parts.isEmpty()) {
                return;
            }

            Class<?> partClass = parts.getFirst().getClass();
            Method xM = partClass.getMethod("x");
            Method yM = partClass.getMethod("y");
            Method zM = partClass.getMethod("z");
            Method typeM = partClass.getMethod("type");
            Method blockM = structClass.getMethod("block", typeM.getReturnType());

            List<MultiblockPreviewSpec.BlockEntry> entries = new ArrayList<>(parts.size());
            for (Object part : parts) {
                int x = (int) xM.invoke(part);
                int y = (int) yM.invoke(part);
                int z = (int) zM.invoke(part);
                Object pt = typeM.invoke(part);
                Block blk = (Block) blockM.invoke(null, pt);
                if (blk != null) {
                    BlockState state = withFacing(blk.defaultBlockState(), Direction.SOUTH);
                    if (!state.isAir()) {
                        entries.add(new MultiblockPreviewSpec.BlockEntry(x, y, z, state));
                    }
                }
            }

            registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.fromEntries(
                    EntropicResearch.id("/multiblock/" + idPath),
                    controllerOpt.get(),
                    entries,
                    noteKey
            )));
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("Failed to build EMI preview for {}", idPath, t);
        }
    }

    private static void registerOmniSingularityHub(EmiRegistry registry) {
        Optional<Block> controllerOpt = block("molecularmanipulator:event_horizon_singularity_hub");
        if (controllerOpt.isEmpty()) {
            return;
        }
        try {
            Class<?> structClass = Class.forName("com.atir.molecularmanipulator.blockentity.SingularityStructure");
            Method partsMethod = structClass.getMethod("parts");
            List<?> parts = (List<?>) partsMethod.invoke(null);
            if (parts == null || parts.isEmpty()) {
                return;
            }

            Class<?> partClass = parts.getFirst().getClass();
            Method xM = partClass.getMethod("x");
            Method yM = partClass.getMethod("y");
            Method zM = partClass.getMethod("z");
            Method stateM = structClass.getMethod("state", partClass, Direction.class);

            List<MultiblockPreviewSpec.BlockEntry> entries = new ArrayList<>(parts.size());
            for (Object part : parts) {
                int x = (int) xM.invoke(part);
                int y = (int) yM.invoke(part);
                int z = (int) zM.invoke(part);
                BlockState state = (BlockState) stateM.invoke(null, part, Direction.SOUTH);
                if (state != null && !state.isAir()) {
                    entries.add(new MultiblockPreviewSpec.BlockEntry(x, y, z, state));
                }
            }

            registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.fromEntries(
                    EntropicResearch.id("/multiblock/omnisequence/event_horizon_singularity_hub"),
                    controllerOpt.get(),
                    entries,
                    "emi.entropic_research.multiblock.note.omni_singularity_hub"
            )));
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("Failed to build EMI preview for Event Horizon Singularity Hub", t);
        }
    }

    private static void registerOmniStarOrrery(EmiRegistry registry) {
        Optional<Block> coreOpt = block("molecularmanipulator:star_computation_engine_core");
        Optional<Block> casingOpt = block("molecularmanipulator:star_computation_engine_casing");
        Optional<Block> portOpt = block("molecularmanipulator:star_computation_observation_port");
        if (coreOpt.isEmpty() || casingOpt.isEmpty() || portOpt.isEmpty()) {
            return;
        }
        try {
            Class<?> structClass = Class.forName("com.atir.molecularmanipulator.starcomputation.StarOrreryCoreStructure");
            Method membersMethod = structClass.getMethod("members");
            List<?> members = (List<?>) membersMethod.invoke(null);
            if (members == null || members.isEmpty()) {
                return;
            }

            Class<?> memberClass = members.getFirst().getClass();
            Method offsetM = memberClass.getMethod("offset");
            Method matM = memberClass.getMethod("material");

            List<MultiblockPreviewSpec.BlockEntry> entries = new ArrayList<>(members.size() + 1);
            entries.add(new MultiblockPreviewSpec.BlockEntry(0, 0, 0, coreOpt.get().defaultBlockState()));
            for (Object m : members) {
                BlockPos off = (BlockPos) offsetM.invoke(m);
                Object mat = matM.invoke(m);
                BlockState state = "OBSERVATION_PORT".equals(String.valueOf(mat))
                        ? portOpt.get().defaultBlockState()
                        : casingOpt.get().defaultBlockState();
                entries.add(new MultiblockPreviewSpec.BlockEntry(off.getX(), off.getY(), off.getZ(), state));
            }

            registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.fromEntries(
                    EntropicResearch.id("/multiblock/omnisequence/star_computation_engine"),
                    coreOpt.get(),
                    entries,
                    "emi.entropic_research.multiblock.note.omni_star_orrery"
            )));
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("Failed to build EMI preview for Star Computation Engine", t);
        }
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private static void registerPattern(
            EmiRegistry registry,
            String idPath,
            String controllerId,
            List<String[]> layers,
            Map<Character, String> blockIds,
            String noteKey
    ) {
        Optional<Block> controllerOpt = block(controllerId);
        if (controllerOpt.isEmpty()) {
            return;
        }

        Map<Character, BlockState> legend = new java.util.HashMap<>();
        for (Map.Entry<Character, String> e : blockIds.entrySet()) {
            Optional<Block> b = block(e.getValue());
            if (b.isEmpty()) {
                return;
            }
            BlockState state = b.get().defaultBlockState();
            if (b.get() == controllerOpt.get()) {
                state = withFacing(state, Direction.SOUTH);
            }
            legend.put(e.getKey(), state);
        }

        registry.addRecipe(new MultiblockStructureEmiRecipe(MultiblockPreviewSpec.fromPatternStrings(
                EntropicResearch.id("/multiblock/" + idPath),
                controllerOpt.get(),
                layers,
                legend,
                noteKey
        )));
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
