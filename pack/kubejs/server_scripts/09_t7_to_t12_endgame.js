// Beyond Entropy — Progression Endgame T7 -> T12
// T7 Nanoscale (Mekanism + OmniSequence) -> T8 Orbital Horizons (Ad Astra) -> T9 Draconic Singularity (Draconic + Cataclysm)
// -> T10 Transfinite Matter (Avaritia Neutronium + Star Orrery) -> T11 Event Horizon (Infinity + Singularity Hub)
// -> T12 Beyond Entropy (Inverseur d'Entropie 7x7x7 & Cœur de Beyond Entropy).

ServerEvents.recipes(event => {
    const hasMek = Platform.isLoaded('mekanism')
    const hasAdAstra = Platform.isLoaded('ad_astra')
    const hasDraconic = Platform.isLoaded('draconicevolution')
    const hasCataclysm = Platform.isLoaded('cataclysm')
    const hasAvaritia = Platform.isLoaded('avaritia')
    const hasOmni = Platform.isLoaded('molecularmanipulator')
    const hasAdvAE = Platform.isLoaded('advanced_ae')

    // =========================================================================
    // T7 — NANOSCALE (Composites HDPE/Refined Obsidian + Photonique + OmniSequence)
    // =========================================================================
    if (hasMek) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/nanocarbon_lattice' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 240,
            energy_per_tick: 65536,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
            inputs: [
                { ingredient: { item: 'mekanism:hdpe_sheet' }, count: 4 },
                { ingredient: { item: 'mekanism:ingot_refined_obsidian' }, count: 4 },
                { ingredient: { item: 'entropic_research:arcane_substrate' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:nanocarbon_lattice', count: 2 } }
            ]
        }).id('beyond_entropy:t7/nanocarbon_lattice')
    }

    // =========================================================================
    // T8 — ORBITAL HORIZONS (Alliages Desh / Ostrum / Calorite ; NASA Workbench est dans 11_expert)
    // =========================================================================
    if (hasAdAstra) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/orbital_alloy_t8' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 260,
            energy_per_tick: 131072,
            fluid_input: { id: 'entropic_research:lubricant_oil', amount: 500 },
            inputs: [
                { ingredient: { item: 'ad_astra:desh_ingot' }, count: 2 },
                { ingredient: { item: 'ad_astra:ostrum_ingot' }, count: 2 },
                { ingredient: { item: 'ad_astra:calorite_ingot' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:orbital_alloy_t8', count: 4 } }
            ]
        }).id('beyond_entropy:t8/orbital_alloy_t8')

        event.remove({ id: 'entropic_research:high_energy_synthesis/cryogenic_quantum_chip' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 280,
            energy_per_tick: 163840,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
            inputs: [
                { ingredient: { item: 'entropic_research:nano_processor_t7' }, count: 2 },
                { ingredient: { item: 'ad_astra:ice_shard' }, count: 4 },
                { ingredient: { item: hasAdvAE ? 'advanced_ae:quantum_processor' : 'entropic_research:stabilized_plasma_cell' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:cryogenic_quantum_chip', count: 2 } }
            ]
        }).id('beyond_entropy:t8/cryogenic_quantum_chip')
    }

    // =========================================================================
    // T9 — DRACONIC SINGULARITY (Composants ER T9 ; Fusion Crafting Core est dans 11_expert)
    // =========================================================================
    if (hasDraconic) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/draconic_resonance_coil' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 320,
            energy_per_tick: 262144,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 1000 },
            inputs: [
                { ingredient: { item: 'draconicevolution:awakened_draconium_ingot' }, count: 4 },
                { ingredient: { item: 'entropic_research:stellar_navigation_core_t8' }, count: 1 },
                { ingredient: { item: hasCataclysm ? 'cataclysm:ignitium_ingot' : 'draconicevolution:wyvern_core' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:draconic_resonance_coil', count: 2 } }
            ]
        }).id('beyond_entropy:t9/draconic_resonance_coil')

        event.remove({ id: 'entropic_research:high_energy_synthesis/chaotic_flux_stabilizer' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 360,
            energy_per_tick: 327680,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 1000 },
            inputs: [
                { ingredient: { item: 'draconicevolution:chaos_shard' }, count: 2 },
                { ingredient: { item: 'draconicevolution:awakened_core' }, count: 1 },
                { ingredient: { item: 'entropic_research:cryogenic_quantum_chip' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:chaotic_flux_stabilizer', count: 2 } }
            ]
        }).id('beyond_entropy:t9/chaotic_flux_stabilizer')

        event.remove({ id: 'entropic_research:high_energy_synthesis/draconic_singularity_core_t9' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 400,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 1000 },
            inputs: [
                { ingredient: { item: 'draconicevolution:chaotic_core' }, count: 1 },
                { ingredient: { item: 'entropic_research:draconic_resonance_coil' }, count: 2 },
                { ingredient: { item: 'entropic_research:chaotic_flux_stabilizer' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:draconic_singularity_core_t9', count: 1 } }
            ]
        }).id('beyond_entropy:t9/draconic_singularity_core_t9')
    }

    // =========================================================================
    // T10 — TRANSFINITE MATTER (Wafers Neutronium, Cubes logiques & Matrices T10 ; Neutron Collector est dans 11_expert)
    // =========================================================================
    if (hasAvaritia) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/neutronium_wafer' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 360,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:lubricant_oil', amount: 1000 },
            inputs: [
                { ingredient: { item: 'avaritia:neutron_ingot' }, count: 2 },
                { ingredient: { item: 'avaritia:crystal_matrix_ingot' }, count: 2 },
                { ingredient: { item: 'entropic_research:photonic_wafer_t7' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'entropic_research:neutronium_wafer', count: 2 } }
            ]
        }).id('beyond_entropy:t10/neutronium_wafer')

        event.remove({ id: 'entropic_research:high_energy_synthesis/transfinite_logic_cube' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 400,
            energy_per_tick: 458752,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 1000 },
            inputs: [
                { ingredient: { item: 'entropic_research:neutronium_wafer' }, count: 2 },
                { ingredient: { item: 'entropic_research:draconic_singularity_core_t9' }, count: 1 },
                { ingredient: { item: hasOmni ? 'molecularmanipulator:star_marrow_crystal' : 'avaritia:crystal_matrix_ingot' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'entropic_research:transfinite_logic_cube', count: 2 } }
            ]
        }).id('beyond_entropy:t10/transfinite_logic_cube')

        event.remove({ id: 'entropic_research:high_energy_synthesis/eternal_convergence_matrix_t10' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 440,
            energy_per_tick: 524288,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 2000 },
            inputs: [
                { ingredient: { item: 'entropic_research:transfinite_logic_cube' }, count: 2 },
                { ingredient: { item: 'avaritia:eternal_singularity' }, count: 1 },
                { ingredient: { item: 'entropic_research:entropic_infusion_matrix' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'entropic_research:eternal_convergence_matrix_t10', count: 1 } }
            ]
        }).id('beyond_entropy:t10/eternal_convergence_matrix_t10')

        // =====================================================================
        // T11 — EVENT HORIZON (Avaritia Infinity & OmniSequence Singularity Hub)
        // =====================================================================
        event.remove({ id: 'entropic_research:high_energy_synthesis/event_horizon_shard' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 440,
            energy_per_tick: 524288,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 2000 },
            inputs: [
                { ingredient: { item: 'avaritia:infinity_catalyst' }, count: 1 },
                { ingredient: { item: 'entropic_research:eternal_convergence_matrix_t10' }, count: 1 },
                { ingredient: { item: hasOmni ? 'molecularmanipulator:miniature_supernova' : 'avaritia:eternal_singularity' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'entropic_research:event_horizon_shard', count: 2 } }
            ]
        }).id('beyond_entropy:t11/event_horizon_shard')

        event.remove({ id: 'entropic_research:high_energy_synthesis/entropic_inversion_cell' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 480,
            energy_per_tick: 655360,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 2000 },
            inputs: [
                { ingredient: { item: 'avaritia:infinity_ingot' }, count: 2 },
                { ingredient: { item: 'entropic_research:event_horizon_shard' }, count: 2 },
                { ingredient: { item: hasDraconic ? 'draconicevolution:chaotic_core' : 'entropic_research:draconic_singularity_core_t9' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:entropic_inversion_cell', count: 2 } }
            ]
        }).id('beyond_entropy:t11/entropic_inversion_cell')

        // =====================================================================
        // T12 — BEYOND ENTROPY (Inverseur d'Entropie 7x7x7 & Apothéose finale)
        // =====================================================================
        event.remove({ id: 'entropic_research:entropy_reversal/zero_entropy_crystal' })
        event.custom({
            type: 'entropic_research:entropy_reversal',
            duration: 600,
            energy_per_tick: 1048576,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 4000 },
            inputs: [
                { ingredient: { item: 'entropic_research:chronos_stabilizer_t11' }, count: 1 },
                { ingredient: { item: 'avaritia:infinity_ingot' }, count: 2 },
                { ingredient: { item: 'avaritia:eternal_singularity' }, count: 1 },
                { ingredient: { item: 'entropic_research:entropic_inversion_cell' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:zero_entropy_crystal', count: 1 } }
            ]
        }).id('beyond_entropy:t12/zero_entropy_crystal')

        event.remove({ id: 'entropic_research:entropy_reversal/heart_of_beyond_entropy' })
        event.custom({
            type: 'entropic_research:entropy_reversal',
            duration: 800,
            energy_per_tick: 2097152,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 8000 },
            inputs: [
                { ingredient: { item: 'entropic_research:zero_entropy_crystal' }, count: 2 },
                { ingredient: { item: 'entropic_research:omniversal_archive' }, count: 2 },
                { ingredient: { item: 'avaritia:infinity_ingot' }, count: 4 },
                { ingredient: { item: 'entropic_research:chronos_stabilizer_t11' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:heart_of_beyond_entropy', count: 1 } }
            ]
        }).id('beyond_entropy:t12/heart_of_beyond_entropy')
    }

    // =========================================================================
    // PHASE C — Synergies Accélérateur de particules 7x3x7 (Mekanism Polonium -> Antimatière & Ad Astra)
    // =========================================================================
    if (hasMek) {
        event.custom({
            type: 'entropic_research:particle_acceleration',
            duration: 240,
            energy_per_tick: 98304,
            min_tier: 4,
            catalyst: { ingredient: { item: 'entropic_research:transmutation_catalyst' } },
            inputs: [
                { ingredient: { item: 'mekanism:pellet_polonium' }, count: 4 },
                { ingredient: { item: 'entropic_research:isotopic_target' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:liquid_helium', amount: 500 },
                { id: 'entropic_research:liquid_nitrogen', amount: 500 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:nitrogen_gas', amount: 500 }
            ],
            outputs: [
                { item: { id: 'mekanism:pellet_antimatter', count: 2 } },
                { item: { id: 'entropic_research:exotic_isotope', count: 1 } }
            ]
        }).id('beyond_entropy:phase_c/accelerator_polonium_antimatter')
    }

    if (hasAdAstra) {
        event.custom({
            type: 'entropic_research:particle_acceleration',
            duration: 240,
            energy_per_tick: 131072,
            min_tier: 4,
            catalyst: { ingredient: { item: 'entropic_research:transmutation_catalyst' } },
            inputs: [
                { ingredient: { item: 'entropic_research:exotic_isotope' }, count: 2 },
                { ingredient: { item: 'ad_astra:calorite_ingot' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:liquid_helium', amount: 500 },
                { id: 'entropic_research:liquid_nitrogen', amount: 500 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:nitrogen_gas', amount: 500 }
            ],
            outputs: [
                { item: { id: 'entropic_research:orbital_alloy_t8', count: 12 } }
            ]
        }).id('beyond_entropy:phase_c/accelerator_orbital_alloy_calorite')
    }

    // =========================================================================
    // PHASE D — Synergies Forge de matière exotique (T8–T9) & Stabilisateur quantique (T10–T11)
    // =========================================================================
    if (hasDraconic) {
        event.custom({
            type: 'entropic_research:exotic_forging',
            duration: 240,
            energy_per_tick: 262144,
            min_tier: 5,
            catalyst: { ingredient: { item: 'entropic_research:graviton_crucible' } },
            inputs: [
                { ingredient: { item: 'entropic_research:exotic_alloy_ingot' }, count: 2 },
                { ingredient: { item: 'draconicevolution:awakened_draconium_ingot' }, count: 4 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:quark_plasma', amount: 1000 }
            ],
            fluid_outputs: [],
            outputs: [
                { item: { id: 'entropic_research:chaotic_matrix', count: 4 } }
            ]
        }).id('beyond_entropy:phase_d/exotic_forge_chaotic_matrix_draconic')

        event.custom({
            type: 'entropic_research:exotic_forging',
            duration: 280,
            energy_per_tick: 327680,
            min_tier: 5,
            catalyst: { ingredient: { item: 'entropic_research:graviton_crucible' } },
            inputs: [
                { ingredient: { item: 'entropic_research:chaotic_matrix' }, count: 2 },
                { ingredient: { item: 'draconicevolution:chaos_shard' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:quark_plasma', amount: 1000 },
                { id: 'entropic_research:liquid_helium', amount: 500 }
            ],
            fluid_outputs: [],
            outputs: [
                { item: { id: 'draconicevolution:chaotic_core', count: 2 } }
            ]
        }).id('beyond_entropy:phase_d/exotic_forge_chaotic_core_boost')
    }

    if (hasAvaritia) {
        event.custom({
            type: 'entropic_research:quantum_stabilization',
            duration: 280,
            energy_per_tick: 458752,
            min_tier: 5,
            catalyst: { ingredient: { item: 'entropic_research:spacetime_anchor' } },
            inputs: [
                { ingredient: { item: 'entropic_research:degenerate_matter' }, count: 2 },
                { ingredient: { item: 'avaritia:crystal_matrix_ingot' }, count: 4 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:temporal_fluid', amount: 1000 },
                { id: 'entropic_research:quark_plasma', amount: 500 }
            ],
            fluid_outputs: [],
            outputs: [
                { item: { id: 'avaritia:neutron_ingot', count: 8 } }
            ]
        }).id('beyond_entropy:phase_d/quantum_stabilizer_neutron_boost')

        event.custom({
            type: 'entropic_research:quantum_stabilization',
            duration: 360,
            energy_per_tick: 786432,
            min_tier: 6,
            catalyst: { ingredient: { item: 'entropic_research:spacetime_anchor' } },
            inputs: [
                { ingredient: { item: 'entropic_research:stabilized_spacetime_defect' }, count: 2 },
                { ingredient: { item: 'avaritia:eternal_singularity' }, count: 1 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:temporal_fluid', amount: 2000 },
                { id: 'entropic_research:quark_plasma', amount: 1000 }
            ],
            fluid_outputs: [],
            outputs: [
                { item: { id: 'avaritia:infinity_catalyst', count: 2 } }
            ]
        }).id('beyond_entropy:phase_d/quantum_stabilizer_infinity_catalyst')
    }

    if (hasOmni) {
        event.custom({
            type: 'entropic_research:quantum_stabilization',
            duration: 280,
            energy_per_tick: 458752,
            min_tier: 5,
            catalyst: { ingredient: { item: 'entropic_research:spacetime_anchor' } },
            inputs: [
                { ingredient: { item: 'entropic_research:degenerate_matter' }, count: 2 },
                { ingredient: { item: 'entropic_research:exotic_alloy_ingot' }, count: 4 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:temporal_fluid', amount: 1000 },
                { id: 'entropic_research:liquid_helium', amount: 500 }
            ],
            fluid_outputs: [],
            outputs: [
                { item: { id: 'molecularmanipulator:star_marrow_crystal', count: 4 } }
            ]
        }).id('beyond_entropy:phase_d/quantum_stabilizer_star_marrow')
    }

    console.info('[Beyond Entropy] T7 -> T12 Endgame + Phase C/D progression recipes applied.')
})
