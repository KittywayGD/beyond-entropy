package com.beyondentropy.entropicresearch.research;

import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Catalogue initial des recherches d'Entropic Research (M1 + aperçu ADN T3).
 */
public final class ERResearches {
    private static final Map<String, ResearchDefinition> BY_ID = new LinkedHashMap<>();
    private static final List<ResearchDefinition> ORDERED;

    public static final ResearchDefinition PRIMITIVE_METALLURGY = register(new ResearchDefinition(
            "primitive_metallurgy",
            "T0",
            List.of(),
            () -> new ItemStack(Items.COPPER_INGOT, 2),
            () -> new ItemStack(ERMaterials.TIN.requireItem(MaterialForm.INGOT).get(), 1),
            80
    ));

    public static final ResearchDefinition BLAST_FURNACE_BASICS = register(new ResearchDefinition(
            "blast_furnace_basics",
            "T1",
            List.of("primitive_metallurgy"),
            () -> new ItemStack(ERMaterials.BRONZE.requireItem(MaterialForm.INGOT).get(), 2),
            () -> new ItemStack(ERBlocks.FIREBRICK_CASING.get(), 2),
            120
    ));

    public static final ResearchDefinition STEEL_METALLURGY = register(new ResearchDefinition(
            "steel_metallurgy",
            "T1",
            List.of("blast_furnace_basics"),
            () -> new ItemStack(ERMaterials.CAST_IRON.requireItem(MaterialForm.INGOT).get(), 2),
            () -> new ItemStack(Items.COAL, 4),
            160
    ));

    public static final ResearchDefinition EARLY_ELECTRIFICATION = register(new ResearchDefinition(
            "early_electrification",
            "T2",
            List.of("steel_metallurgy"),
            () -> new ItemStack(ERItems.COPPER_COIL.get(), 2),
            () -> new ItemStack(ERMaterials.SILICON.requireItem(MaterialForm.INGOT).get(), 2),
            180
    ));

    public static final ResearchDefinition POLYMER_CHEMISTRY = register(new ResearchDefinition(
            "polymer_chemistry",
            "T3",
            List.of("early_electrification"),
            () -> new ItemStack(ERItems.POLYMER_PELLET.get(), 4),
            () -> new ItemStack(ERItems.CHEMICAL_CATALYST.get(), 2),
            200
    ));

    public static final ResearchDefinition DNA_SEQUENCING_INTRO = register(new ResearchDefinition(
            "dna_sequencing_intro",
            "T3",
            List.of("polymer_chemistry"),
            () -> new ItemStack(ERItems.DNA_SAMPLE_SEQUENCED.get(), 2),
            () -> new ItemStack(ERItems.NEURAL_DATA_CORE.get(), 2),
            220
    ));

    public static final ResearchDefinition SILICON_MICROELECTRONICS = register(new ResearchDefinition(
            "silicon_microelectronics",
            "T4",
            List.of("dna_sequencing_intro"),
            () -> new ItemStack(ERItems.SILICON_WAFER.get(), 4),
            () -> new ItemStack(ERItems.MICROPROCESSOR_T4.get(), 2),
            260
    ));

    public static final ResearchDefinition ARCANE_CONVERGENCE = register(new ResearchDefinition(
            "arcane_convergence",
            "T5",
            List.of("silicon_microelectronics"),
            () -> new ItemStack(ERItems.ARCANE_PROCESSOR_T5.get(), 2),
            () -> new ItemStack(ERItems.CONVERGENCE_CORE_T5.get(), 1),
            320
    ));

    public static final ResearchDefinition HIGH_ENERGY_PHYSICS = register(new ResearchDefinition(
            "high_energy_physics",
            "T6",
            List.of("arcane_convergence"),
            () -> new ItemStack(ERItems.STABILIZED_PLASMA_CELL.get(), 2),
            () -> new ItemStack(ERItems.SINGULARITY_CONDUIT_T6.get(), 1),
            360
    ));

    public static final ResearchDefinition NANOSCALE_PHOTONICS = register(new ResearchDefinition(
            "nanoscale_photonics",
            "T7",
            List.of("high_energy_physics"),
            () -> new ItemStack(ERItems.PHOTONIC_WAFER_T7.get(), 2),
            () -> new ItemStack(ERItems.NANO_PROCESSOR_T7.get(), 2),
            400
    ));

    public static final ResearchDefinition INTERPLANETARY_LOGISTICS = register(new ResearchDefinition(
            "interplanetary_logistics",
            "T8",
            List.of("nanoscale_photonics"),
            () -> new ItemStack(ERItems.ORBITAL_ALLOY_T8.get(), 4),
            () -> new ItemStack(ERItems.STELLAR_NAVIGATION_CORE_T8.get(), 1),
            440
    ));

    public static final ResearchDefinition CHAOTIC_ENERGY_MASTERY = register(new ResearchDefinition(
            "chaotic_energy_mastery",
            "T9",
            List.of("interplanetary_logistics"),
            () -> new ItemStack(ERItems.CHAOTIC_FLUX_STABILIZER.get(), 2),
            () -> new ItemStack(ERItems.DRACONIC_SINGULARITY_CORE_T9.get(), 1),
            480
    ));

    public static final ResearchDefinition TRANSFINITE_COMPUTATION = register(new ResearchDefinition(
            "transfinite_computation",
            "T10",
            List.of("chaotic_energy_mastery"),
            () -> new ItemStack(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 2),
            () -> new ItemStack(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get(), 1),
            520
    ));

    public static final ResearchDefinition EVENT_HORIZON_MECHANICS = register(new ResearchDefinition(
            "event_horizon_mechanics",
            "T11",
            List.of("transfinite_computation"),
            () -> new ItemStack(ERItems.ENTROPIC_INVERSION_CELL.get(), 2),
            () -> new ItemStack(ERItems.CHRONOS_STABILIZER_T11.get(), 1),
            560
    ));

    public static final ResearchDefinition BEYOND_ENTROPY = register(new ResearchDefinition(
            "beyond_entropy",
            "T12",
            List.of("event_horizon_mechanics"),
            () -> new ItemStack(ERItems.ZERO_ENTROPY_CRYSTAL.get(), 1),
            () -> new ItemStack(ERItems.HEART_OF_BEYOND_ENTROPY.get(), 1),
            600
    ));

    static {
        ORDERED = List.copyOf(BY_ID.values());
    }

    private ERResearches() {}

    private static ResearchDefinition register(ResearchDefinition definition) {
        BY_ID.put(definition.id(), definition);
        return definition;
    }

    public static List<ResearchDefinition> all() {
        return Collections.unmodifiableList(ORDERED);
    }

    public static Optional<ResearchDefinition> byId(String id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    public static ResearchDefinition byIndex(int index) {
        if (ORDERED.isEmpty()) {
            throw new IllegalStateException("No researches registered");
        }
        int safe = Math.floorMod(index, ORDERED.size());
        return ORDERED.get(safe);
    }

    public static int indexOf(String id) {
        for (int i = 0; i < ORDERED.size(); i++) {
            if (ORDERED.get(i).id().equals(id)) {
                return i;
            }
        }
        return 0;
    }
}
