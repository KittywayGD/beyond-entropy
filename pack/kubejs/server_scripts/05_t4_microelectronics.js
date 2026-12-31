// Beyond Entropy — T4 Microélectronique (Silicon Dreams) : synergies & gates (MICRO-11 / MICRO-12)
// Relie la production de Wafers & Microprocesseurs T4 d'Entropic Research à AE2 et ExtendedAE.

ServerEvents.recipes(event => {
    // Synergie AE2 : découper 1 Wafer de silicium brut T4 donne 4 Printed Silicon instantanément !
    if (Platform.isLoaded('ae2')) {
        event.shapeless('4x ae2:printed_silicon', ['entropic_research:silicon_wafer'])
            .id('beyond_entropy:compat/ae2_printed_silicon_from_wafer')

        // Synergie AE2 : 1 Wafer photolithographié + 1 Diamant -> 4 Printed Engineering Circuit !
        event.shapeless('4x ae2:printed_engineering_processor', [
            'entropic_research:etched_wafer',
            '#c:gems/diamond'
        ]).id('beyond_entropy:compat/ae2_printed_engineering_from_wafer')

        // Synergie Phase B : 1 Wafer poli -> 8 Printed Silicon !
        event.shapeless('8x ae2:printed_silicon', ['entropic_research:polished_wafer'])
            .id('beyond_entropy:phase_b/ae2_printed_silicon_from_polished_wafer')

        console.info('[Beyond Entropy] T4 Wafer -> AE2 Printed Circuit shortcuts applied.')
    }

    // Phase B — Photolithographie arcanique (T5) verrouillée derrière la Chambre de convergence T5 & Botania/Ars
    // Le Photomasque arcanique exige des Substrats arcaniques (1er craft obligatoire en Chambre de convergence T5)
    // ainsi que du Terrasteel & Source Gem Block ; chaque cycle consomme ensuite du Manasteel Botania.
    if (Platform.isLoaded('botania') && Platform.isLoaded('ars_nouveau')) {
        event.remove({ id: 'entropic_research:crafting/photomask_arcane' })
        event.shaped('entropic_research:photomask_arcane', [
            'ATA',
            'LML',
            'ASA'
        ], {
            A: 'entropic_research:arcane_substrate',
            T: 'botania:terrasteel_ingot',
            L: 'entropic_research:lithography_lens',
            M: 'entropic_research:lithography_mask',
            S: 'ars_nouveau:source_gem_block'
        }).id('beyond_entropy:phase_b/photomask_arcane_t5')

        event.remove({ id: 'entropic_research:photolithography/arcane_substrate_litho' })
        event.custom({
            type: 'entropic_research:photolithography',
            duration: 180,
            energy_per_tick: 1024,
            min_tier: 3,
            catalyst: { ingredient: { item: 'entropic_research:photomask_arcane' } },
            inputs: [
                { ingredient: { item: 'entropic_research:polished_wafer' }, count: 4 },
                { ingredient: { item: 'botania:manasteel_ingot' }, count: 4 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:photoresist_resin', amount: 500 },
                { id: 'entropic_research:etching_acid', amount: 250 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:chemical_solvent', amount: 250 }
            ],
            outputs: [
                { item: { id: 'entropic_research:arcane_substrate', count: 4 } }
            ]
        }).id('beyond_entropy:phase_b/photolithography_arcane_substrate')
    }

    // Phase B — Photolithographie neutronium (T10) enrichie avec Re:Avaritia (Grade T11)
    if (Platform.isLoaded('avaritia')) {
        event.remove({ id: 'entropic_research:photolithography/neutronium_wafer_t10_litho' })
        event.custom({
            type: 'entropic_research:photolithography',
            duration: 240,
            energy_per_tick: 196608,
            min_tier: 6,
            catalyst: { ingredient: { item: 'entropic_research:photomask_transfinite' } },
            inputs: [
                { ingredient: { item: 'entropic_research:photonic_wafer_t7' }, count: 4 },
                { ingredient: { item: 'avaritia:neutron_ingot' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:etching_acid', amount: 1000 },
                { id: 'entropic_research:purified_coolant', amount: 1000 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:chemical_solvent', amount: 500 }
            ],
            outputs: [
                { item: { id: 'entropic_research:neutronium_wafer', count: 4 } }
            ]
        }).id('beyond_entropy:phase_b/photolithography_neutronium_wafer_t10')
    }
    // Note : la recette complète d'extendedae:crystal_assembler (Machine Frame T3 + Neural Data Core + Plaques d'acier)
    // est définie en une seule source de vérité dans 10_expert_t1_t5_crossmod.js.
})
