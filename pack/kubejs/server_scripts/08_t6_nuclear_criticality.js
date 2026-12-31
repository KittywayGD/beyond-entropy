// Beyond Entropy — T6 Criticality : Nucléaire (Fission, Antimatière SPS, Fusion) & Synthèse haute énergie
// Relie Mekanism Nuclear + T5 ARCANA au Synthétiseur à plasma (11x13x11) et prépare l'entrée en T7 OmniSequence.

ServerEvents.recipes(event => {
    const hasMek = Platform.isLoaded('mekanism')

    if (hasMek) {
        // 1. Revêtement blindé anti-radiation enrichi Plomb + HDPE + Atomic Alloy
        event.remove({ id: 'entropic_research:crafting/shielded_casing' })
        event.shaped('4x entropic_research:shielded_casing', [
            'LHL',
            'ACA',
            'LHL'
        ], {
            L: 'mekanism:ingot_lead',
            H: 'mekanism:hdpe_sheet',
            A: 'mekanism:alloy_atomic',
            C: 'entropic_research:industrial_steel_casing'
        }).id('beyond_entropy:t6/shielded_casing_nuclear')

        // 2. Chaîne complète T6 Haute Énergie (Polonium + Plutonium + Antimatière + ARCANA T5)
        event.remove({ id: 'entropic_research:high_energy_synthesis/enriched_actinide_pellet' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 16384,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
            inputs: [
                { ingredient: { item: 'mekanism:pellet_plutonium' }, count: 2 },
                { ingredient: { item: 'mekanism:pellet_polonium' }, count: 2 },
                { ingredient: { item: 'entropic_research:arcane_processor_t5' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'entropic_research:enriched_actinide_pellet', count: 2 } }
            ]
        }).id('beyond_entropy:t6/plasma_enriched_actinide')

        event.remove({ id: 'entropic_research:high_energy_synthesis/stabilized_plasma_cell' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 240,
            energy_per_tick: 24576,
            fluid_input: { id: 'entropic_research:lubricant_oil', amount: 500 },
            inputs: [
                { ingredient: { item: 'entropic_research:enriched_actinide_pellet' }, count: 2 },
                { ingredient: { item: 'entropic_research:arcane_substrate' }, count: 2 },
                { ingredient: { item: 'mekanism:ultimate_control_circuit' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:stabilized_plasma_cell', count: 2 } }
            ]
        }).id('beyond_entropy:t6/plasma_stabilized_cell')

        event.remove({ id: 'entropic_research:high_energy_synthesis/antimatter_catalyst' })
        // Ferme le bypass Accélérateur de particules (saute pellet_antimatter / pellet_polonium)
        event.remove({ id: 'entropic_research:accelerator/antimatter_catalyst_beam' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 280,
            energy_per_tick: 40960,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 500 },
            inputs: [
                { ingredient: { item: 'mekanism:pellet_antimatter' }, count: 1 },
                { ingredient: { item: 'entropic_research:stabilized_plasma_cell' }, count: 2 },
                { ingredient: { item: 'entropic_research:entropic_infusion_matrix' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'entropic_research:antimatter_catalyst', count: 2 } }
            ]
        }).id('beyond_entropy:t6/plasma_antimatter_catalyst')

        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_conduit_t6' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 360,
            energy_per_tick: 65536,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 1000 },
            inputs: [
                { ingredient: { item: 'entropic_research:antimatter_catalyst' }, count: 2 },
                { ingredient: { item: 'entropic_research:stabilized_plasma_cell' }, count: 2 },
                { ingredient: { item: 'entropic_research:convergence_core_t5' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'entropic_research:singularity_conduit_t6', count: 1 } }
            ]
        }).id('beyond_entropy:t6/plasma_singularity_conduit_t6')

        // 3. Catalyse d'Antimatière haute énergie (multiplie ta production SPS une fois la 1re pastille obtenue !)
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 320,
            energy_per_tick: 65536,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 500 },
            inputs: [
                { ingredient: { item: 'mekanism:pellet_antimatter' }, count: 1 },
                { ingredient: { item: 'entropic_research:stabilized_plasma_cell' }, count: 2 },
                { ingredient: { item: 'mekanism:pellet_polonium' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'mekanism:pellet_antimatter', count: 2 } }
            ]
        }).id('beyond_entropy:t6/plasma_antimatter_amplification')

        console.info('[Beyond Entropy] T6 High-Energy Plasma & Nuclear Criticality recipes applied.')
    }

    // 4. Cellule ME infinie de Matter Balls (T6 — QoL TPS après le bulk T5)
    if (Platform.isLoaded('extendedae') && Platform.isLoaded('ae2')) {
        event.shaped('beyond_entropy:infinity_matter_ball_cell', [
            'SMS',
            'CKI',
            'MPM'
        ], {
            S: 'ae2:singularity',
            M: 'ae2:matter_ball',
            C: 'ae2:condenser',
            K: 'ae2:cell_component_64k',
            I: 'extendedae:infinity_cobblestone_cell',
            P: 'entropic_research:stabilized_plasma_cell'
        }).id('beyond_entropy:t6/infinity_matter_ball_cell')
    }

    // 4. Phase C — Synergies Bioréacteur technomagique (Botania x Ars Nouveau x Productive Bees)
    if (Platform.isLoaded('botania') && Platform.isLoaded('ars_nouveau')) {
        event.custom({
            type: 'entropic_research:bioreactor_processing',
            duration: 160,
            energy_per_tick: 2048,
            min_tier: 3,
            catalyst: { ingredient: { item: 'entropic_research:genetic_matrix' } },
            inputs: [
                { ingredient: { item: 'ars_nouveau:magebloom_fiber' }, count: 4 },
                { ingredient: { item: 'botania:mana_powder' }, count: 4 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:chemical_solvent', amount: 500 },
                { id: 'minecraft:water', amount: 1000 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:arcane_biomass', amount: 2500 }
            ],
            outputs: [
                { item: { id: 'entropic_research:mutagenic_enzyme', count: 2 } }
            ]
        }).id('beyond_entropy:phase_c/bioreactor_arcane_biomass_technomagic')

        event.custom({
            type: 'entropic_research:bioreactor_processing',
            duration: 200,
            energy_per_tick: 8192,
            min_tier: 3,
            catalyst: { ingredient: { item: 'entropic_research:genetic_matrix' } },
            inputs: [
                { ingredient: { item: 'botania:manasteel_ingot' }, count: 2 },
                { ingredient: { item: 'ars_nouveau:source_gem' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:arcane_biomass', amount: 500 },
                { id: 'entropic_research:purified_coolant', amount: 250 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:chemical_solvent', amount: 250 }
            ],
            outputs: [
                { item: { id: 'entropic_research:bioactive_composite', count: 6 } }
            ]
        }).id('beyond_entropy:phase_c/bioreactor_bioactive_composite_technomagic')
    }

    if (Platform.isLoaded('productivebees')) {
        event.custom({
            type: 'entropic_research:bioreactor_processing',
            duration: 160,
            energy_per_tick: 4096,
            min_tier: 3,
            catalyst: { ingredient: { item: 'entropic_research:genetic_matrix' } },
            inputs: [
                { ingredient: { item: 'productivebees:wax' }, count: 4 },
                { ingredient: { item: 'productivebees:honey_treat' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:arcane_biomass', amount: 500 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:chemical_solvent', amount: 250 }
            ],
            outputs: [
                { item: { id: 'entropic_research:stabilized_enzyme', count: 6 } }
            ]
        }).id('beyond_entropy:phase_c/bioreactor_stabilized_enzyme_bees')
    }
    // Note : la recette unique du Fusion Reactor Controller est définie dans 11_expert_t6_t12_endgame.js.
})
