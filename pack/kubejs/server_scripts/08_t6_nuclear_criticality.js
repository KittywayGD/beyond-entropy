// Beyond Entropy — T6 Criticality : Nucléaire (Fission, Antimatière SPS, Fusion) & Synthèse haute énergie
// Relie Mekanism Nuclear + T5 ARCANA au Synthétiseur à plasma (5x5x5) et prépare l'entrée en T7 OmniSequence.

ServerEvents.recipes(event => {
    const hasMek = Platform.isLoaded('mekanism')
    const hasMekGen = Platform.isLoaded('mekanismgenerators')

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
    // Note : la recette unique du Fusion Reactor Controller est définie dans 11_expert_t6_t12_endgame.js.
})
