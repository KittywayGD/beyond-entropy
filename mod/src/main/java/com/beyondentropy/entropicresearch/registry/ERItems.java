package com.beyondentropy.entropicresearch.registry;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.item.ForgeHammerItem;
import com.beyondentropy.entropicresearch.item.MultiblockBuilderItem;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeItem;
import com.beyondentropy.entropicresearch.machine.upgrade.UpgradeType;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ERItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EntropicResearch.MOD_ID);

    public static final DeferredItem<ForgeHammerItem> FORGE_HAMMER = ITEMS.register(
            "forge_hammer",
            () -> new ForgeHammerItem(new Item.Properties().durability(512))
    );

    public static final DeferredItem<MultiblockBuilderItem> MULTIBLOCK_BUILDER = ITEMS.register(
            "multiblock_builder",
            () -> new MultiblockBuilderItem(new Item.Properties().stacksTo(1))
    );

    // Composants T2 — Électrification & logique de base (ELEC-01 / ELEC-06)
    public static final DeferredItem<Item> COPPER_COIL = ITEMS.registerSimpleItem("copper_coil");
    public static final DeferredItem<Item> ELECTRIC_MOTOR = ITEMS.registerSimpleItem("electric_motor");
    public static final DeferredItem<Item> BASIC_CIRCUIT = ITEMS.registerSimpleItem("basic_circuit");

    // Composants T3 — Chimie, Polymères, ADN & Simulation neurale (CHEM-05 / BIO / HNN)
    public static final DeferredItem<Item> CHEMICAL_CATALYST = ITEMS.registerSimpleItem("chemical_catalyst");
    public static final DeferredItem<Item> POLYMER_PELLET = ITEMS.registerSimpleItem("polymer_pellet");
    public static final DeferredItem<Item> POLYMER_SHEET = ITEMS.registerSimpleItem("polymer_sheet");
    public static final DeferredItem<Item> DNA_SAMPLE_EMPTY = ITEMS.registerSimpleItem("dna_sample_empty");
    public static final DeferredItem<Item> DNA_SAMPLE_SEQUENCED = ITEMS.registerSimpleItem("dna_sample_sequenced");
    public static final DeferredItem<Item> NEURAL_DATA_CORE = ITEMS.registerSimpleItem("neural_data_core");

    // Composants T4 — Microélectronique & Salle blanche (MICRO-03..MICRO-11)
    public static final DeferredItem<Item> MONOCRYSTAL_SILICON_BOULE = ITEMS.registerSimpleItem("monocrystal_silicon_boule");
    public static final DeferredItem<Item> SILICON_WAFER = ITEMS.registerSimpleItem("silicon_wafer");
    public static final DeferredItem<Item> ETCHED_WAFER = ITEMS.registerSimpleItem("etched_wafer");
    public static final DeferredItem<Item> LOGIC_DIE = ITEMS.registerSimpleItem("logic_die");
    public static final DeferredItem<Item> MICROPROCESSOR_T4 = ITEMS.registerSimpleItem("microprocessor_t4");
    public static final DeferredItem<Item> LITHOGRAPHY_MASK = ITEMS.registerSimpleItem("lithography_mask");

    // Composants T5 — ARCANA & Convergence technomagique
    public static final DeferredItem<Item> ARCANE_SUBSTRATE = ITEMS.registerSimpleItem("arcane_substrate");
    public static final DeferredItem<Item> ARCANE_PROCESSOR_T5 = ITEMS.registerSimpleItem("arcane_processor_t5");
    public static final DeferredItem<Item> ENTROPIC_INFUSION_MATRIX = ITEMS.registerSimpleItem("entropic_infusion_matrix");
    public static final DeferredItem<Item> CONVERGENCE_CORE_T5 = ITEMS.registerSimpleItem("convergence_core_t5");

    // Composants T6 — Criticality (Nucléaire, Plasma haute énergie & Antimatière)
    public static final DeferredItem<Item> ENRICHED_ACTINIDE_PELLET = ITEMS.registerSimpleItem("enriched_actinide_pellet");
    public static final DeferredItem<Item> STABILIZED_PLASMA_CELL = ITEMS.registerSimpleItem("stabilized_plasma_cell");
    public static final DeferredItem<Item> ANTIMATTER_CATALYST = ITEMS.registerSimpleItem("antimatter_catalyst");
    public static final DeferredItem<Item> SINGULARITY_CONDUIT_T6 = ITEMS.registerSimpleItem("singularity_conduit_t6");

    // Composants T7 — Nanoscale (Nanotechnologies & Photonique)
    public static final DeferredItem<Item> NANOCARBON_LATTICE = ITEMS.registerSimpleItem("nanocarbon_lattice");
    public static final DeferredItem<Item> PHOTONIC_WAFER_T7 = ITEMS.registerSimpleItem("photonic_wafer_t7");
    public static final DeferredItem<Item> NANO_PROCESSOR_T7 = ITEMS.registerSimpleItem("nano_processor_t7");

    // Composants T8 — Orbital Horizons (Ad Astra & Logistique interplanétaire)
    public static final DeferredItem<Item> ORBITAL_ALLOY_T8 = ITEMS.registerSimpleItem("orbital_alloy_t8");
    public static final DeferredItem<Item> CRYOGENIC_QUANTUM_CHIP = ITEMS.registerSimpleItem("cryogenic_quantum_chip");
    public static final DeferredItem<Item> STELLAR_NAVIGATION_CORE_T8 = ITEMS.registerSimpleItem("stellar_navigation_core_t8");

    // Composants T9 — Draconic Singularity (Draconic Evolution & Chaos)
    public static final DeferredItem<Item> DRACONIC_RESONANCE_COIL = ITEMS.registerSimpleItem("draconic_resonance_coil");
    public static final DeferredItem<Item> CHAOTIC_FLUX_STABILIZER = ITEMS.registerSimpleItem("chaotic_flux_stabilizer");
    public static final DeferredItem<Item> DRACONIC_SINGULARITY_CORE_T9 = ITEMS.registerSimpleItem("draconic_singularity_core_t9");

    // Composants T10 — Transfinite Matter (Neutronium, Star Orrery & Singularités)
    public static final DeferredItem<Item> NEUTRONIUM_WAFER = ITEMS.registerSimpleItem("neutronium_wafer");
    public static final DeferredItem<Item> TRANSFINITE_LOGIC_CUBE = ITEMS.registerSimpleItem("transfinite_logic_cube");
    public static final DeferredItem<Item> ETERNAL_CONVERGENCE_MATRIX_T10 = ITEMS.registerSimpleItem("eternal_convergence_matrix_t10");

    // Composants T11 — Event Horizon (Infini & Inversion entropique)
    public static final DeferredItem<Item> EVENT_HORIZON_SHARD = ITEMS.registerSimpleItem("event_horizon_shard");
    public static final DeferredItem<Item> ENTROPIC_INVERSION_CELL = ITEMS.registerSimpleItem("entropic_inversion_cell");
    public static final DeferredItem<Item> CHRONOS_STABILIZER_T11 = ITEMS.registerSimpleItem("chronos_stabilizer_t11");

    // Composants T12 — Beyond Entropy (Apothéose finale)
    public static final DeferredItem<Item> ZERO_ENTROPY_CRYSTAL = ITEMS.registerSimpleItem("zero_entropy_crystal");
    public static final DeferredItem<Item> OMNIVERSAL_ARCHIVE = ITEMS.registerSimpleItem("omniversal_archive");
    public static final DeferredItem<Item> HEART_OF_BEYOND_ENTROPY = ITEMS.registerSimpleItem("heart_of_beyond_entropy");

    // Upgrades universels de machines & multiblocks (MACH-03 / MACH-04 / MACH-11)
    public static final DeferredItem<MachineUpgradeItem> SPEED_UPGRADE = ITEMS.register(
            "speed_upgrade",
            () -> new MachineUpgradeItem(UpgradeType.SPEED, new Item.Properties().stacksTo(16))
    );
    public static final DeferredItem<MachineUpgradeItem> EFFICIENCY_UPGRADE = ITEMS.register(
            "efficiency_upgrade",
            () -> new MachineUpgradeItem(UpgradeType.EFFICIENCY, new Item.Properties().stacksTo(16))
    );
    public static final DeferredItem<MachineUpgradeItem> PARALLEL_UPGRADE_T1 = ITEMS.register(
            "parallel_upgrade_t1",
            () -> new MachineUpgradeItem(UpgradeType.PARALLEL_T1, new Item.Properties().stacksTo(16))
    );
    public static final DeferredItem<MachineUpgradeItem> PARALLEL_UPGRADE_T2 = ITEMS.register(
            "parallel_upgrade_t2",
            () -> new MachineUpgradeItem(UpgradeType.PARALLEL_T2, new Item.Properties().stacksTo(16))
    );
    public static final DeferredItem<MachineUpgradeItem> PARALLEL_UPGRADE_T3 = ITEMS.register(
            "parallel_upgrade_t3",
            () -> new MachineUpgradeItem(UpgradeType.PARALLEL_T3, new Item.Properties().stacksTo(16))
    );
    public static final DeferredItem<MachineUpgradeItem> PARALLEL_UPGRADE_T4 = ITEMS.register(
            "parallel_upgrade_t4",
            () -> new MachineUpgradeItem(UpgradeType.PARALLEL_T4, new Item.Properties().stacksTo(16))
    );

    // Sous-composants industriels style GTNH (T2-T8)
    public static final DeferredItem<Item> INDUSTRIAL_PISTON = ITEMS.registerSimpleItem("industrial_piston");
    public static final DeferredItem<Item> PRECISION_PUMP = ITEMS.registerSimpleItem("precision_pump");
    public static final DeferredItem<Item> LITHOGRAPHY_LENS = ITEMS.registerSimpleItem("lithography_lens");
    public static final DeferredItem<Item> QUANTUM_COIL = ITEMS.registerSimpleItem("quantum_coil");
    public static final DeferredItem<Item> STELLAR_EMITTER = ITEMS.registerSimpleItem("stellar_emitter");

    // Extraits bio-génétiques ADN (Séquenceur ADN T3-T8)
    public static final DeferredItem<Item> MUTAGENIC_ENZYME = ITEMS.registerSimpleItem("mutagenic_enzyme");
    public static final DeferredItem<Item> ARCANE_MYCELIUM_CULTURE = ITEMS.registerSimpleItem("arcane_mycelium_culture");
    public static final DeferredItem<Item> DRACONIC_GENOME_STRAND = ITEMS.registerSimpleItem("draconic_genome_strand");

    // 8 Singularités custom par branche du pack (T10 — AVA-02)
    public static final DeferredItem<Item> SINGULARITY_METALLURGY = ITEMS.registerSimpleItem("singularity_metallurgy");
    public static final DeferredItem<Item> SINGULARITY_CHEMISTRY = ITEMS.registerSimpleItem("singularity_chemistry");
    public static final DeferredItem<Item> SINGULARITY_MICROELECTRONICS = ITEMS.registerSimpleItem("singularity_microelectronics");
    public static final DeferredItem<Item> SINGULARITY_ARCANA = ITEMS.registerSimpleItem("singularity_arcana");
    public static final DeferredItem<Item> SINGULARITY_GENETICS = ITEMS.registerSimpleItem("singularity_genetics");
    public static final DeferredItem<Item> SINGULARITY_SIMULATION = ITEMS.registerSimpleItem("singularity_simulation");
    public static final DeferredItem<Item> SINGULARITY_NUCLEAR = ITEMS.registerSimpleItem("singularity_nuclear");
    public static final DeferredItem<Item> SINGULARITY_ORBITAL = ITEMS.registerSimpleItem("singularity_orbital");

    private ERItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
