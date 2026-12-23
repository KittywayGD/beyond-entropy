// Beyond Entropy — Intégration Expert : Séquenceur ADN, Sous-composants GTNH & 8 Singularités de branche
// Toutes les variables internes utilisent var (100 % sûr pour Rhino KubeJS 1.21.1).

ServerEvents.recipes(event => {
    var hasBees = Platform.isLoaded('productivebees')
    var hasBotania = Platform.isLoaded('botania')
    var hasArs = Platform.isLoaded('ars_nouveau')
    var hasMek = Platform.isLoaded('mekanism')
    var hasPowah = Platform.isLoaded('powah')
    var hasAE2 = Platform.isLoaded('ae2')
    var hasExtAE = Platform.isLoaded('extendedae')
    var hasHNN = Platform.isLoaded('hostilenetworks')
    var hasAdAstra = Platform.isLoaded('ad_astra')
    var hasDraconic = Platform.isLoaded('draconicevolution')
    var hasAvaritia = Platform.isLoaded('avaritia')

    // =========================================================================
    // 1. SÉQUENCEUR ADN (T3 -> T8) — Pont natif avec Productive Bees, Botania & Ars
    // =========================================================================
    if (hasBees) {
        event.custom({
            type: 'entropic_research:dna_sequencing',
            duration: 100,
            energy_per_tick: 128,
            inputs: [
                { ingredient: { item: 'entropic_research:dna_sample_empty' }, count: 1 },
                { ingredient: { item: 'productivebees:wax' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'entropic_research:dna_sample_sequenced', count: 2 } },
                { item: { id: 'entropic_research:mutagenic_enzyme', count: 1 }, chance: 0.75 }
            ]
        }).id('beyond_entropy:expert/dna_from_bee_wax')

        event.custom({
            type: 'entropic_research:dna_sequencing',
            duration: 120,
            energy_per_tick: 192,
            inputs: [
                { ingredient: { item: 'entropic_research:dna_sample_sequenced' }, count: 1 },
                { ingredient: { item: 'productivebees:honey_treat' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:mutagenic_enzyme', count: 3 } }
            ]
        }).id('beyond_entropy:expert/dna_enzyme_from_treat')

        // Ferme la voie de secours au souffle de dragon lorsque Productive Bees est installé (force le Draconic Chunk)
        event.remove({ id: 'entropic_research:dna_sequencing/draconic_genome_strand' })
        event.custom({
            type: 'entropic_research:dna_sequencing',
            duration: 180,
            energy_per_tick: 640,
            inputs: [
                { ingredient: { item: 'entropic_research:arcane_mycelium_culture' }, count: 2 },
                { ingredient: { item: 'productivebees:draconic_chunk' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'entropic_research:draconic_genome_strand', count: 2 } }
            ]
        }).id('beyond_entropy:expert/dna_draconic_genome_from_bees')
    }

    if (hasBotania && hasArs) {
        event.custom({
            type: 'entropic_research:dna_sequencing',
            duration: 160,
            energy_per_tick: 384,
            inputs: [
                { ingredient: { item: 'entropic_research:mutagenic_enzyme' }, count: 2 },
                { ingredient: { item: 'ars_nouveau:source_gem' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'entropic_research:arcane_mycelium_culture', count: 2 } }
            ]
        }).id('beyond_entropy:expert/dna_arcane_mycelium_ars')
    }

    // Catalyse bio-polymère : 1 Enzyme mutagène + 4 Charbon + Solvant -> 8 Granulés de polymère (bonus débit T3 !)
    event.custom({
        type: 'entropic_research:chemical_reaction',
        duration: 100,
        energy_per_tick: 128,
        fluid_input: { id: 'entropic_research:chemical_solvent', amount: 250 },
        inputs: [
            { ingredient: { item: 'entropic_research:mutagenic_enzyme' }, count: 1 },
            { ingredient: { tag: 'minecraft:coals' }, count: 4 }
        ],
        outputs: [
            { item: { id: 'entropic_research:polymer_pellet', count: 8 } }
        ]
    }).id('beyond_entropy:expert/bio_polymer_boost')

    // =========================================================================
    // 2. SOUS-COMPOSANTS GTNH (Piston, Pompe, Lentille, Bobine quantique, Émetteur stellaire)
    // Intégrés directement à la définition des recettes dans 10_expert_t1_t5_crossmod.js et 11_expert_t6_t12_endgame.js
    // afin d'éviter toute substitution inter-scripts sur addedRecipes dans KubeJS 1.21.1.
    // =========================================================================

    // =========================================================================
    // 3. 8 SINGULARITÉS CUSTOM PAR BRANCHE (T10) & ARCHIVE OMNIVERSELLE 9x9 (T12)
    // =========================================================================
    if (hasMek) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_metallurgy' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:lubricant_oil', amount: 1000 },
            inputs: [
                { ingredient: { tag: 'c:storage_blocks/steel' }, count: 16 },
                { ingredient: { item: 'mekanism:block_refined_obsidian' }, count: 8 },
                { ingredient: { item: 'entropic_research:transfinite_logic_cube' }, count: 1 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_metallurgy', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_metallurgy')

        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_chemistry' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 2000 },
            inputs: [
                { ingredient: { item: 'entropic_research:polymer_sheet' }, count: 32 },
                { ingredient: { item: 'mekanism:hdpe_sheet' }, count: 32 },
                { ingredient: { item: 'entropic_research:transfinite_logic_cube' }, count: 1 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_chemistry', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_chemistry')

        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_nuclear' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 2000 },
            inputs: [
                { ingredient: { item: 'mekanism:pellet_antimatter' }, count: 4 },
                { ingredient: { item: 'entropic_research:stabilized_plasma_cell' }, count: 16 },
                { ingredient: { item: hasPowah ? 'powah:crystal_nitro' : 'entropic_research:quantum_coil' }, count: 16 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_nuclear', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_nuclear')
    }

    if (hasAE2) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_microelectronics' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 2000 },
            inputs: [
                { ingredient: { item: 'entropic_research:microprocessor_t4' }, count: 16 },
                { ingredient: { item: 'ae2:engineering_processor' }, count: 32 },
                { ingredient: { item: 'entropic_research:photonic_wafer_t7' }, count: 8 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_microelectronics', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_microelectronics')
    }

    if (hasBotania && hasArs) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_arcana' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 2000 },
            inputs: [
                { ingredient: { item: 'entropic_research:arcane_processor_t5' }, count: 16 },
                { ingredient: { item: 'botania:gaia_ingot' }, count: 4 },
                { ingredient: { item: 'ars_nouveau:source_gem_block' }, count: 16 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_arcana', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_arcana')
    }

    if (hasBees) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_genetics' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 2000 },
            inputs: [
                { ingredient: { item: 'entropic_research:draconic_genome_strand' }, count: 8 },
                { ingredient: { item: 'entropic_research:arcane_mycelium_culture' }, count: 16 },
                { ingredient: { item: 'productivebees:draconic_chunk' }, count: 16 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_genetics', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_genetics')
    }

    if (hasHNN) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_simulation' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:lubricant_oil', amount: 2000 },
            inputs: [
                { ingredient: { item: 'entropic_research:neural_data_core' }, count: 32 },
                { ingredient: { item: 'hostilenetworks:end_prediction' }, count: 32 },
                { ingredient: { item: 'entropic_research:nano_processor_t7' }, count: 8 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_simulation', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_simulation')
    }

    if (hasAdAstra) {
        event.remove({ id: 'entropic_research:high_energy_synthesis/singularity_orbital' })
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:lubricant_oil', amount: 2000 },
            inputs: [
                { ingredient: { item: 'entropic_research:orbital_alloy_t8' }, count: 16 },
                { ingredient: { item: 'ad_astra:calorite_plate' }, count: 32 },
                { ingredient: { item: 'entropic_research:stellar_emitter' }, count: 8 }
            ],
            outputs: [{ item: { id: 'entropic_research:singularity_orbital', count: 1 } }]
        }).id('beyond_entropy:expert/singularity_orbital')
    }

    // ARCHIVE OMNIVERSELLE (T12) en 9x9 Extreme Crafting : réunit obligatoirement les 8 SINGULARITÉS DE BRANCHE !
    if (hasAvaritia) {
        event.remove({ id: 'entropic_research:entropy_reversal/omniversal_archive' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                'INNNNNNNI',
                'N1CNTNC2N',
                'NN3NNN4NN',
                'NTNNENNTN',
                'NTNNKNNTN',
                'NTNNENNTN',
                'NN5NNN6NN',
                'N7CNTNC8N',
                'INNNNNNNI'
            ],
            key: {
                I: { item: 'avaritia:infinity_ingot' },
                N: { item: 'avaritia:neutron_ingot' },
                T: { item: 'entropic_research:eternal_convergence_matrix_t10' },
                C: { item: 'entropic_research:chronos_stabilizer_t11' },
                E: { item: 'avaritia:eternal_singularity' },
                K: { item: 'entropic_research:zero_entropy_crystal' },
                1: { item: 'entropic_research:singularity_metallurgy' },
                2: { item: 'entropic_research:singularity_chemistry' },
                3: { item: 'entropic_research:singularity_microelectronics' },
                4: { item: 'entropic_research:singularity_arcana' },
                5: { item: 'entropic_research:singularity_genetics' },
                6: { item: 'entropic_research:singularity_simulation' },
                7: { item: 'entropic_research:singularity_nuclear' },
                8: { item: 'entropic_research:singularity_orbital' }
            },
            result: { id: 'entropic_research:omniversal_archive', count: 1 }
        }).id('beyond_entropy:expert/t12_omniversal_archive_8_singularities')
    }

    console.info('[Beyond Entropy] Expert DNA Sequencer, GTNH Sub-Components & 8 Branch Singularities applied.')
})
