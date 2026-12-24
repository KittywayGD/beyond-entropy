// Beyond Entropy — T5 ARCANA & Convergence technomagique (Tech T4 x Botania x Ars Nouveau)
// Relie la Chambre de convergence arcanique (5x5x5) aux paliers T5–T6 d'AdvancedAE, ExtendedAE, Mekanism et Powah.

ServerEvents.recipes(event => {
    const hasBotania = Platform.isLoaded('botania')
    const hasArs = Platform.isLoaded('ars_nouveau')

    // 1. Enrichir la coque & le noyau de la Chambre de convergence avec Botania + Ars Nouveau
    if (hasBotania && hasArs) {
        event.remove({ id: 'entropic_research:crafting/arcane_casing' })
        event.shaped('4x entropic_research:arcane_casing', [
            'SLS',
            'PGP',
            'SLS'
        ], {
            S: '#c:plates/steel',
            L: 'botania:livingrock',
            P: 'entropic_research:polymer_sheet',
            G: 'ars_nouveau:source_gem'
        }).id('beyond_entropy:t5/arcane_casing_technomagic')

        event.remove({ id: 'entropic_research:crafting/arcane_focus_core' })
        event.shaped('entropic_research:arcane_focus_core', [
            'TMT',
            'NSN',
            'TMT'
        ], {
            T: 'botania:terrasteel_ingot',
            M: 'entropic_research:microprocessor_t4',
            N: 'entropic_research:neural_data_core',
            S: 'ars_nouveau:source_gem_block'
        }).id('beyond_entropy:t5/arcane_focus_core_technomagic')

        // 2. Remplacer les 4 recettes standalone de Convergence par la vraie convergence Tech x Botania x Ars
        event.remove({ id: 'entropic_research:arcane_convergence/arcane_substrate' })
        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 200,
            energy_per_tick: 1024,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 250 },
            inputs: [
                { ingredient: { item: 'entropic_research:etched_wafer' }, count: 2 },
                { ingredient: { item: 'botania:manasteel_ingot' }, count: 2 },
                { ingredient: { item: 'ars_nouveau:source_gem' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:arcane_substrate', count: 2 } }
            ]
        }).id('beyond_entropy:t5/convergence_arcane_substrate')

        event.remove({ id: 'entropic_research:arcane_convergence/arcane_processor_t5' })
        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 240,
            energy_per_tick: 2048,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 500 },
            inputs: [
                { ingredient: { item: 'entropic_research:microprocessor_t4' }, count: 2 },
                { ingredient: { item: 'entropic_research:arcane_substrate' }, count: 2 },
                { ingredient: { item: 'botania:terrasteel_ingot' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'entropic_research:arcane_processor_t5', count: 2 } }
            ]
        }).id('beyond_entropy:t5/convergence_arcane_processor_t5')

        event.remove({ id: 'entropic_research:arcane_convergence/entropic_infusion_matrix' })
        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 280,
            energy_per_tick: 3072,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
            inputs: [
                { ingredient: { item: 'entropic_research:arcane_processor_t5' }, count: 2 },
                { ingredient: { item: 'botania:elementium_ingot' }, count: 2 },
                { ingredient: { item: 'ars_nouveau:magebloom_fiber' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:entropic_infusion_matrix', count: 1 } }
            ]
        }).id('beyond_entropy:t5/convergence_entropic_infusion_matrix')

        event.remove({ id: 'entropic_research:arcane_convergence/convergence_core_t5' })
        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 360,
            energy_per_tick: 4096,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 1000 },
            inputs: [
                { ingredient: { item: 'entropic_research:arcane_processor_t5' }, count: 2 },
                { ingredient: { item: 'entropic_research:entropic_infusion_matrix' }, count: 2 },
                { ingredient: { item: 'botania:life_essence' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:convergence_core_t5', count: 1 } }
            ]
        }).id('beyond_entropy:t5/convergence_core_t5')

        console.info('[Beyond Entropy] T5 Arcane Convergence Tech x Botania x Ars recipes applied.')
    }

    // 3. Synergies T5 — Mekanism QIO & Ultimate Control Circuits + Powah Nitro via Convergence Chamber
    // (Les recettes uniques d'AdvancedAE Reaction Chamber & Quantum Core sont dans 10_expert_t1_t5_crossmod.js ;
    //  ces synergies de Chambre de convergence respectent les mêmes ingrédients paliers avec un meilleur rendement.)
    if (Platform.isLoaded('mekanism')) {
        const hasPowah = Platform.isLoaded('powah')
        event.replaceInput(
            { output: 'mekanism:qio_drive_array' },
            'mekanism:teleportation_core',
            'entropic_research:entropic_infusion_matrix'
        )

        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 200,
            energy_per_tick: 2048,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
            inputs: [
                { ingredient: { item: 'mekanism:elite_control_circuit' }, count: 2 },
                { ingredient: { item: 'entropic_research:arcane_processor_t5' }, count: 1 },
                { ingredient: { item: hasPowah ? 'powah:crystal_spirited' : 'mekanism:alloy_atomic' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'mekanism:ultimate_control_circuit', count: 2 } }
            ]
        }).id('beyond_entropy:t5/convergence_mek_ultimate_circuit')
    }

    if (Platform.isLoaded('powah')) {
        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 180,
            energy_per_tick: 2048,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 500 },
            inputs: [
                { ingredient: { item: 'powah:crystal_spirited' }, count: 2 },
                { ingredient: { item: 'minecraft:nether_star' }, count: 1 },
                { ingredient: { item: hasBotania ? 'botania:elementium_ingot' : 'entropic_research:arcane_processor_t5' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'powah:crystal_nitro', count: 8 } }
            ]
        }).id('beyond_entropy:t5/convergence_powah_nitro')
    }

    // 4. Phase C — Synergies Centrale cryogénique (Ad Astra Ice Shards & AdvancedAE Quantum Processors)
    if (Platform.isLoaded('ad_astra')) {
        event.custom({
            type: 'entropic_research:cryogenic_processing',
            duration: 120,
            energy_per_tick: 1024,
            min_tier: 3,
            catalyst: { ingredient: { item: 'entropic_research:heat_exchanger' } },
            inputs: [
                { ingredient: { item: 'ad_astra:ice_shard' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:purified_coolant', amount: 500 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:liquid_nitrogen', amount: 1500 },
                { id: 'entropic_research:purified_coolant', amount: 250 }
            ],
            outputs: []
        }).id('beyond_entropy:phase_c/cryo_liquid_nitrogen_ice_shard')
    }

    if (Platform.isLoaded('advanced_ae')) {
        event.custom({
            type: 'entropic_research:cryogenic_processing',
            duration: 180,
            energy_per_tick: 32768,
            min_tier: 4,
            catalyst: { ingredient: { item: 'entropic_research:superconducting_coil' } },
            inputs: [
                { ingredient: { item: 'entropic_research:nano_processor_t7' }, count: 2 },
                { ingredient: { item: 'advanced_ae:quantum_processor' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:liquid_helium', amount: 500 },
                { id: 'entropic_research:liquid_nitrogen', amount: 500 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:nitrogen_gas', amount: 500 }
            ],
            outputs: [
                { item: { id: 'entropic_research:cryogenic_quantum_chip', count: 6 } }
            ]
        }).id('beyond_entropy:phase_c/cryo_quantum_chip_advanced_ae')
    }
})
