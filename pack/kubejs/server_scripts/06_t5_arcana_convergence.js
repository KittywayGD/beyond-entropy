// Beyond Entropy — T5 ARCANA & Convergence technomagique (Tech T4 x Botania x Ars Nouveau)
// Relie la Chambre de convergence arcanique (11x9x11) aux paliers T5–T6 d'AdvancedAE, ExtendedAE, Mekanism et Powah.

ServerEvents.recipes(event => {
    var hasBotania = Platform.isLoaded('botania')
    var hasArs = Platform.isLoaded('ars_nouveau')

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
                { ingredient: { item: 'mekanism:alloy_atomic' }, count: 4 },
                { ingredient: { item: hasBotania ? 'botania:terrasteel_ingot' : 'entropic_research:arcane_processor_t5' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'mekanism:ultimate_control_circuit', count: 2 } }
            ]
        }).id('beyond_entropy:t5/convergence_mek_ultimate_circuit')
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

    // 5. Automatisation industrielle d'Ars Nouveau (Source Gem en Réacteur chimique T3 + 7 Essences en Chambre de convergence T5)
    // Complète Ars Énergistique (ME Source Jar + Pattern Provider <-> Wixie) pour une automatisation 100 % AE2 sans micro-gestion.
    if (hasArs) {
        // Source Gem automatisable en Réacteur chimique dès T3 (Améthyste ou Lapis + Solvant chimique)
        event.custom({
            type: 'entropic_research:chemical_reaction',
            duration: 80,
            energy_per_tick: 120,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 250 },
            inputs: [
                { ingredient: { item: 'minecraft:amethyst_shard' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'ars_nouveau:source_gem', count: 2 }, chance: 1.0 }
            ]
        }).id('beyond_entropy:ars_auto/source_gem_from_amethyst')

        event.custom({
            type: 'entropic_research:chemical_reaction',
            duration: 100,
            energy_per_tick: 120,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 250 },
            inputs: [
                { ingredient: { tag: 'c:gems/lapis' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'ars_nouveau:source_gem', count: 2 }, chance: 1.0 }
            ]
        }).id('beyond_entropy:ars_auto/source_gem_from_lapis')

        // 7 Essences d'Ars Nouveau automatisables en lot (x4) dans la Chambre de convergence (100 % Pattern Provider AE2)
        var arsEssences = [
            ['abjuration', 'ars_nouveau:abjuration_essence', { item: 'minecraft:fermented_spider_eye' }, { item: 'minecraft:sugar' }],
            ['air', 'ars_nouveau:air_essence', { item: 'minecraft:feather' }, { item: 'minecraft:arrow' }],
            ['conjuration', 'ars_nouveau:conjuration_essence', { item: 'minecraft:book' }, { item: 'minecraft:ender_pearl' }],
            ['earth', 'ars_nouveau:earth_essence', { tag: 'c:ingots/iron' }, { item: 'minecraft:dirt' }],
            ['fire', 'ars_nouveau:fire_essence', { item: 'minecraft:blaze_powder' }, { item: 'minecraft:gunpowder' }],
            ['manipulation', 'ars_nouveau:manipulation_essence', { tag: 'c:dusts/redstone' }, { item: 'minecraft:clock' }],
            ['water', 'ars_nouveau:water_essence', { item: 'minecraft:kelp' }, { item: 'minecraft:ice' }]
        ];
        arsEssences.forEach(function (entry) {
            event.custom({
                type: 'entropic_research:arcane_convergence',
                duration: 120,
                energy_per_tick: 512,
                fluid_input: { id: 'entropic_research:chemical_solvent', amount: 250 },
                inputs: [
                    { ingredient: { item: 'ars_nouveau:source_gem' }, count: 4 },
                    { ingredient: entry[2], count: 2 },
                    { ingredient: entry[3], count: 1 }
                ],
                outputs: [
                    { item: { id: entry[1], count: 4 }, chance: 1.0 }
                ]
            }).id('beyond_entropy:ars_auto/essence_' + entry[0])
        })

        // Magebloom Fiber automatisable au Broyeur (1 Magebloom -> 4 Fibres)
        event.custom({
            type: 'entropic_research:crushing',
            duration: 60,
            energy_per_tick: 40,
            inputs: [
                { ingredient: { item: 'ars_nouveau:magebloom' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'ars_nouveau:magebloom_fiber', count: 4 }, chance: 1.0 }
            ]
        }).id('beyond_entropy:ars_auto/magebloom_fiber_crushing')

        // Option B (T5) : Synthèse en lot de Graines de Magebloom dans la Chambre de convergence (avec Liquid Source)
        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 100,
            energy_per_tick: 1024,
            fluid_input: { id: 'entropic_research:liquid_source', amount: 500 },
            inputs: [
                { ingredient: { item: 'ars_nouveau:source_gem' }, count: 4 },
                { ingredient: { tag: 'c:seeds' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'ars_nouveau:magebloom_crop', count: 4 }, chance: 1.0 }
            ]
        }).id('beyond_entropy:ars_auto/magebloom_crop_convergence')

        // Option B (T5) : Synthèse en lot de Gaia Spirit Ingots dans la Chambre de convergence (Liquid Source + Botania + Powah)
        if (hasBotania && Platform.isLoaded('powah')) {
            event.custom({
                type: 'entropic_research:arcane_convergence',
                duration: 200,
                energy_per_tick: 4096,
                fluid_input: { id: 'entropic_research:liquid_source', amount: 5000 },
                inputs: [
                    { ingredient: { item: 'botania:terrasteel_ingot' }, count: 2 },
                    { ingredient: { item: 'botania:life_essence' }, count: 8 },
                    { ingredient: { item: 'powah:crystal_spirited' }, count: 4 }
                ],
                outputs: [
                    { item: { id: 'botania:gaia_ingot', count: 2 }, chance: 1.0 }
                ]
            }).id('beyond_entropy:ars_auto/gaia_ingot_convergence')
        }
    }

    // Synthèse bulk T5 de Matter Balls (alternative industrielle au spam de Matter Condensers)
    if (Platform.isLoaded('ae2')) {
        event.custom({
            type: 'entropic_research:arcane_convergence',
            duration: 100,
            energy_per_tick: 2048,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
            inputs: [
                { ingredient: { item: 'entropic_research:crushed_dust' }, count: 32 },
                { ingredient: { item: 'minecraft:obsidian' }, count: 16 },
                { ingredient: { item: 'ae2:fluix_dust' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'ae2:matter_ball', count: 64 }, chance: 1.0 }
            ]
        }).id('beyond_entropy:t5/convergence_matter_balls_bulk')
    }
})
