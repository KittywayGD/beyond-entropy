// Beyond Entropy — Refonte Expert Endgame T6 -> T12 (style GTNH)
// Refond intégralement :
// - T6 : Mekanism Nuclear (Fission, Turbine, SPS, Antiprotonic Nucleosynthesizer, Fusion)
// - T7-T8 : Ad Astra (NASA Workbench, Engines, 4 Tiers de fusées) & OmniSequence: Transfinite
// - T9 : Draconic Evolution (tous les Cores, Injectors, Awakened Draconium & Reactor en Fusion Crafting croisé)
// - T10-T12 : Re-Avaritia (4 Tables de craft, Crystal Matrix, Neutron Collector/Compressor, Infinity Catalyst 9x9,
//             Infinity Ingot 9x9, Entropy Reverser 65x49x65 & Items Créatifs post-T12)
// + Synthèse active du Neutronium (zéro AFK > 10 min une fois la production amorcée !).

ServerEvents.recipes(event => {
    const hasMek = Platform.isLoaded('mekanism')
    const hasMekGen = Platform.isLoaded('mekanismgenerators')
    const hasMekExtras = Platform.isLoaded('mekanism_extras')
    const hasPowah = Platform.isLoaded('powah')
    const hasBotania = Platform.isLoaded('botania')
    const hasArs = Platform.isLoaded('ars_nouveau')
    const hasAE2 = Platform.isLoaded('ae2')
    const hasExtAE = Platform.isLoaded('extendedae')
    const hasAdvAE = Platform.isLoaded('advanced_ae')
    const hasAppFlux = Platform.isLoaded('appflux')
    const hasMegaCells = Platform.isLoaded('megacells')
    const hasFlux = Platform.isLoaded('fluxnetworks')
    const hasBees = Platform.isLoaded('productivebees')
    const hasHNN = Platform.isLoaded('hostilenetworks')
    const hasAdAstra = Platform.isLoaded('ad_astra')
    const hasDraconic = Platform.isLoaded('draconicevolution')
    const hasAvaritia = Platform.isLoaded('avaritia')
    const hasOmni = Platform.isLoaded('molecularmanipulator')

    // =========================================================================
    // 1. T6 — MEKANISM NUCLEAR, TURBINE, SPS & FUSION (Refonte Expert)
    // =========================================================================
    if (hasMek && hasMekGen) {
        // Fission Reactor Casing : Shielded Casing + Steel Casing + Arcane Processor T5 + Lead
        event.remove({ id: 'mekanismgenerators:fission_reactor/casing' })
        event.shaped('4x mekanismgenerators:fission_reactor_casing', [
            'LAL',
            'SCS',
            'LML'
        ], {
            L: 'mekanism:ingot_lead',
            A: 'entropic_research:arcane_processor_t5',
            S: 'entropic_research:shielded_casing',
            C: 'mekanism:steel_casing',
            M: 'mekanism:alloy_atomic'
        }).id('beyond_entropy:expert/mek_fission_casing')

        // Turbine Casing : Acier + Spirited Crystal + Osmium + Steel Casing
        event.remove({ id: 'mekanismgenerators:turbine/casing' })
        event.shaped('4x mekanismgenerators:turbine_casing', [
            'SOS',
            'OCO',
            'SPS'
        ], {
            S: '#c:plates/steel',
            O: 'mekanism:ingot_osmium',
            C: 'mekanism:steel_casing',
            P: hasPowah ? 'powah:crystal_spirited' : 'entropic_research:arcane_processor_t5'
        }).id('beyond_entropy:expert/mek_turbine_casing')

        // SPS Casing : HDPE + Polonium + Plutonium + Quantum Coil T6 + Nitro + Gaia Ingot
        event.remove({ id: 'mekanism:sps_casing' })
        event.shaped('2x mekanism:sps_casing', [
            'HPH',
            'NGU',
            'HSH'
        ], {
            H: 'mekanism:hdpe_sheet',
            P: 'mekanism:pellet_polonium',
            U: 'mekanism:pellet_plutonium',
            N: hasPowah ? 'powah:crystal_nitro' : 'mekanism:alloy_atomic',
            G: hasBotania ? 'botania:gaia_ingot' : 'entropic_research:convergence_core_t5',
            S: 'entropic_research:quantum_coil'
        }).id('beyond_entropy:expert/mek_sps_casing')

        // Antiprotonic Nucleosynthesizer : SPS Casing + Antimatter + Antimatter Catalyst + Quantum Core + Ultimate Circuit
        event.remove({ id: 'mekanism:antiprotonic_nucleosynthesizer' })
        event.shaped('mekanism:antiprotonic_nucleosynthesizer', [
            'UCU',
            'AQX',
            'USU'
        ], {
            U: 'mekanism:ultimate_control_circuit',
            C: 'entropic_research:antimatter_catalyst',
            A: 'mekanism:pellet_antimatter',
            Q: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:convergence_core_t5',
            X: 'mekanism:sps_casing',
            S: 'entropic_research:singularity_conduit_t6'
        }).id('beyond_entropy:expert/mek_nucleosynthesizer')

        // Fusion Reactor Frame : Shielded Casing + Atomic Alloy + Polonium + Nitro
        event.remove({ id: 'mekanismgenerators:reactor/frame' })
        event.shaped('4x mekanismgenerators:fusion_reactor_frame', [
            'ANA',
            'SPS',
            'ANA'
        ], {
            A: 'mekanism:alloy_atomic',
            N: hasPowah ? 'powah:crystal_nitro' : 'mekanism:ultimate_control_circuit',
            S: 'entropic_research:shielded_casing',
            P: 'mekanism:pellet_polonium'
        }).id('beyond_entropy:expert/mek_fusion_frame')

        // Fusion Reactor Controller : exige Catalyseur d'antimatière (T6 Plasma + Antimatière) + Stabilized Plasma + Convergence Core T5
        event.remove({ output: 'mekanismgenerators:fusion_reactor_controller' })
        event.shaped('mekanismgenerators:fusion_reactor_controller', [
            'UPU',
            'FHF',
            'FCF'
        ], {
            U: 'mekanism:ultimate_control_circuit',
            P: 'entropic_research:stabilized_plasma_cell',
            F: 'mekanismgenerators:fusion_reactor_frame',
            H: 'entropic_research:antimatter_catalyst',
            C: 'entropic_research:convergence_core_t5'
        }).id('beyond_entropy:expert/mek_fusion_controller')
    }

    // =========================================================================
    // 1b. T6 — MEGA CELLS (Stockage 1M -> 256M, Bulk Cell & MEGA Crafting CPUs)
    // =========================================================================
    if (hasAE2 && hasMegaCells) {
        // Presse d'Accumulation : porte d'entrée T6 de MEGA Cells (Quantum Coil + Stabilized Plasma Cell + Singularity)
        event.remove({ id: 'megacells:inscriber/accumulation_processor_press' })
        event.shaped('megacells:accumulation_processor_press', [
            'AQA',
            'ECS',
            'APA'
        ], {
            A: hasMek ? 'mekanism:alloy_atomic' : 'entropic_research:arcane_processor_t5',
            Q: 'entropic_research:quantum_coil',
            E: 'ae2:engineering_processor_press',
            C: 'ae2:singularity',
            S: 'ae2:calculation_processor_press',
            P: 'entropic_research:stabilized_plasma_cell'
        }).id('beyond_entropy:expert/megacells_accumulation_press')

        // Composant de stockage 1M : ancré T6 (chaîne naturellement 4M -> 256M, Bulk & cellules fluides/chimiques/mana/source)
        event.remove({ id: 'megacells:cells/cell_component_1m' })
        event.shaped('megacells:cell_component_1m', [
            'QPQ',
            'CGC',
            'ACA'
        ], {
            Q: 'entropic_research:quantum_coil',
            P: 'megacells:accumulation_processor',
            C: 'ae2:cell_component_256k',
            G: 'ae2:quartz_vibrant_glass',
            A: 'entropic_research:arcane_processor_t5'
        }).id('beyond_entropy:expert/megacells_component_1m')

        // MEGA Crafting Unit : ancrée T6 (Quantum Coil + Ultimate Circuit + Accumulation Processor)
        event.remove({ id: 'megacells:crafting/mega_crafting_unit' })
        event.shaped('megacells:mega_crafting_unit', [
            'UQU',
            'FBF',
            'UCU'
        ], {
            U: 'ae2:crafting_unit',
            Q: 'entropic_research:quantum_coil',
            F: 'ae2:fluix_smart_cable',
            B: 'megacells:accumulation_processor',
            C: hasMek ? 'mekanism:ultimate_control_circuit' : 'entropic_research:arcane_processor_t5'
        }).id('beyond_entropy:expert/megacells_crafting_unit')

        // Cellule Chimique Radioactive (T6 nucléaire, disponible dès la Fission — autorise aussi Spent Nuclear Waste)
        if (hasMek && Platform.isLoaded('appmek')) {
            event.remove({ id: 'megacells:crafting/radioactive_cell_component' })
            event.shaped('megacells:radioactive_cell_component', [
                'SAS',
                'BGB',
                'SCS'
            ], {
                S: 'entropic_research:shielded_casing',
                A: 'entropic_research:arcane_processor_t5',
                B: 'mekanism:radioactive_waste_barrel',
                G: 'ae2:quartz_vibrant_glass',
                C: 'ae2:cell_component_256k'
            }).id('beyond_entropy:expert/megacells_radioactive_cell_component')

            event.remove({ id: 'megacells:cells/standard/radioactive_chemical_cell' })
            event.shaped('megacells:radioactive_chemical_cell', [
                'RUR',
                'HCH',
                'ASA'
            ], {
                R: hasMekGen ? 'mekanismgenerators:reactor_glass' : 'ae2:quartz_vibrant_glass',
                U: 'mekanism:ultimate_control_circuit',
                H: 'mekanism:hdpe_sheet',
                C: 'megacells:radioactive_cell_component',
                A: 'mekanism:alloy_atomic',
                S: 'entropic_research:shielded_casing'
            }).id('beyond_entropy:expert/megacells_radioactive_chemical_cell')
        }
    }

    // =========================================================================
    // 1C. T7-T10 — MEKANISM EXTRAS (Radiance T7 -> Thermonuclear/Naquadah T8 -> Shining/Reactor T9 -> Spectrum T10)
    // =========================================================================
    if (hasMek && hasMekExtras) {
        // --- T7 : Radiance Alloy & Absolute Control Circuit ---
        event.remove({ id: 'mekanism_extras:metallurgic_infusing/alloy/radiance' })
        event.remove({ id: 'mekanism_extras:control_circuit/absolute' })
        event.remove({ id: 'mekanism_extras:control_circuit/infused_absolute' })

        event.custom({
            type: 'mekanism:metallurgic_infusing',
            chemical_input: { amount: 40, tag: 'mekanism_extras:radiance' },
            item_input: { count: 1, item: 'entropic_research:nanocarbon_lattice' },
            output: { count: 1, id: 'mekanism_extras:alloy_radiance' },
            per_tick_usage: false
        }).id('beyond_entropy:expert/mek_extras_alloy_radiance')

        event.shaped('mekanism_extras:absolute_control_circuit', [
            'RHR',
            'UNU',
            'CAC'
        ], {
            R: 'mekanism_extras:alloy_radiance',
            H: 'mekanism:hdpe_sheet',
            U: 'mekanism:ultimate_control_circuit',
            N: 'entropic_research:nano_processor_t7',
            C: 'entropic_research:antimatter_catalyst',
            A: 'mekanism:alloy_atomic'
        }).id('beyond_entropy:expert/mek_extras_circuit_absolute')

        // --- T8 : Route Skyblock Raw Naquadah + Thermonuclear Alloy & Supreme Control Circuit ---
        event.custom({
            type: 'entropic_research:particle_acceleration',
            duration: 240,
            energy_per_tick: 163840,
            min_tier: 4,
            catalyst: { ingredient: { item: 'entropic_research:transmutation_catalyst' } },
            inputs: [
                { ingredient: { item: 'mekanism:raw_uranium' }, count: 4 },
                { ingredient: { item: 'entropic_research:orbital_alloy_t8' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:liquid_helium', amount: 500 },
                { id: 'entropic_research:liquid_nitrogen', amount: 500 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:nitrogen_gas', amount: 500 }
            ],
            outputs: [
                { item: { id: 'mekanism_extras:raw_naquadah', count: 4 } }
            ]
        }).id('beyond_entropy:expert/mek_extras_skyblock_raw_naquadah')

        event.remove({ id: 'mekanism_extras:metallurgic_infusing/alloy/thermonuclear' })
        event.remove({ id: 'mekanism_extras:control_circuit/supreme' })
        event.remove({ id: 'mekanism_extras:control_circuit/infused_supreme' })

        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 240,
            energy_per_tick: 163840,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 500 },
            inputs: [
                { ingredient: { item: 'mekanism_extras:alloy_radiance' }, count: 4 },
                { ingredient: { item: 'mekanism_extras:enriched_thermonuclear' }, count: 4 },
                { ingredient: { item: 'entropic_research:orbital_alloy_t8' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'mekanism_extras:alloy_thermonuclear', count: 4 } }
            ]
        }).id('beyond_entropy:expert/mek_extras_alloy_thermonuclear')

        event.shaped('mekanism_extras:supreme_control_circuit', [
            'TQT',
            'ASA',
            'NQN'
        ], {
            T: 'mekanism_extras:alloy_thermonuclear',
            Q: 'entropic_research:cryogenic_quantum_chip',
            A: 'mekanism_extras:absolute_control_circuit',
            S: 'entropic_research:stellar_navigation_core_t8',
            N: 'mekanism_extras:ingot_naquadah'
        }).id('beyond_entropy:expert/mek_extras_circuit_supreme')

        // --- T9 : Shining Alloy, Cosmic Control Circuit & Naquadah Reactor Controller ---
        event.remove({ id: 'mekanism_extras:metallurgic_infusing/alloy/shining' })
        event.remove({ id: 'mekanism_extras:control_circuit/cosmic' })
        event.remove({ id: 'mekanism_extras:control_circuit/infused_cosmic' })

        event.custom({
            type: 'entropic_research:exotic_forging',
            duration: 240,
            energy_per_tick: 327680,
            min_tier: 5,
            catalyst: { ingredient: { item: 'entropic_research:graviton_crucible' } },
            inputs: [
                { ingredient: { item: 'mekanism_extras:alloy_thermonuclear' }, count: 4 },
                { ingredient: { item: 'mekanism_extras:enriched_shining' }, count: 4 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:quark_plasma', amount: 1000 }
            ],
            fluid_outputs: [],
            outputs: [
                { item: { id: 'mekanism_extras:alloy_shining', count: 4 } }
            ]
        }).id('beyond_entropy:expert/mek_extras_alloy_shining')

        event.shaped('mekanism_extras:cosmic_control_circuit', [
            'HRH',
            'SDS',
            'WRW'
        ], {
            H: 'mekanism_extras:alloy_shining',
            R: 'entropic_research:draconic_resonance_coil',
            S: 'mekanism_extras:supreme_control_circuit',
            D: 'entropic_research:draconic_singularity_core_t9',
            W: hasDraconic ? 'draconicevolution:awakened_core' : 'entropic_research:chaotic_flux_stabilizer'
        }).id('beyond_entropy:expert/mek_extras_circuit_cosmic')

        if (hasMekGen) {
            event.remove({ id: 'mekanism_extras:naquadah_reactor/controller' })
            event.shaped('mekanism_extras:naquadah_reactor_controller', [
                'CDC',
                'FTF',
                'FXF'
            ], {
                C: 'mekanism_extras:cosmic_control_circuit',
                D: 'entropic_research:draconic_singularity_core_t9',
                F: 'mekanism_extras:naquadah_reactor_casing',
                T: 'mekanism_extras:absolute_chemical_tank',
                X: 'entropic_research:chaotic_flux_stabilizer'
            }).id('beyond_entropy:expert/mek_extras_naquadah_reactor_controller')
        }

        // --- T10 : Spectrum Alloy & Infinite Control Circuit ---
        event.remove({ id: 'mekanism_extras:metallurgic_infusing/alloy/spectrum' })
        event.remove({ id: 'mekanism_extras:control_circuit/infinite' })
        event.remove({ id: 'mekanism_extras:control_circuit/infused_infinite' })

        event.custom({
            type: 'entropic_research:quantum_stabilization',
            duration: 280,
            energy_per_tick: 458752,
            min_tier: 5,
            catalyst: { ingredient: { item: 'entropic_research:spacetime_anchor' } },
            inputs: [
                { ingredient: { item: 'mekanism_extras:alloy_shining' }, count: 4 },
                { ingredient: { item: 'mekanism_extras:enriched_spectrum' }, count: 4 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:temporal_fluid', amount: 1000 },
                { id: 'entropic_research:quark_plasma', amount: 500 }
            ],
            fluid_outputs: [],
            outputs: [
                { item: { id: 'mekanism_extras:alloy_spectrum', count: 4 } }
            ]
        }).id('beyond_entropy:expert/mek_extras_alloy_spectrum')

        event.shaped('mekanism_extras:infinite_control_circuit', [
            'PMP',
            'CEC',
            'QMQ'
        ], {
            P: 'mekanism_extras:alloy_spectrum',
            M: hasAvaritia ? 'avaritia:crystal_matrix_ingot' : 'entropic_research:transfinite_logic_cube',
            C: 'mekanism_extras:cosmic_control_circuit',
            E: 'entropic_research:eternal_convergence_matrix_t10',
            Q: 'entropic_research:quantum_capacitor'
        }).id('beyond_entropy:expert/mek_extras_circuit_infinite')
    }

    // =========================================================================
    // 2. T7-T8 — AD ASTRA (Refonte complète NASA Workbench, Moteurs & 4 Fusées)
    // =========================================================================
    if (hasAdAstra) {
        // NASA Workbench : Nanoprocesseur T7 + Ultimate Circuit + Nitro + Quantum Alloy Plate + Crystal Assembler
        event.remove({ output: 'ad_astra:nasa_workbench' })
        event.shaped('ad_astra:nasa_workbench', [
            'PNP',
            'UCU',
            'QAQ'
        ], {
            P: 'entropic_research:nanocarbon_lattice',
            N: 'entropic_research:nano_processor_t7',
            U: hasMek ? 'mekanism:ultimate_control_circuit' : 'entropic_research:arcane_processor_t5',
            C: hasExtAE ? 'extendedae:crystal_assembler' : 'minecraft:crafting_table',
            Q: hasAdvAE ? 'advanced_ae:quantum_alloy_plate' : '#c:plates/steel',
            A: hasPowah ? 'powah:crystal_nitro' : 'entropic_research:stabilized_plasma_cell'
        }).id('beyond_entropy:expert/ad_astra_nasa_workbench')

        // Oxygen Loader & Fuel Refinery ancrés T7
        event.remove({ output: 'ad_astra:oxygen_loader' })
        event.shaped('ad_astra:oxygen_loader', [
            'LFL',
            'GEG',
            'LNL'
        ], {
            L: 'entropic_research:nanocarbon_lattice',
            F: 'ad_astra:fan',
            G: 'ad_astra:gas_tank',
            E: hasMek ? 'mekanism:electrolytic_separator' : 'minecraft:lightning_rod',
            N: 'entropic_research:nano_processor_t7'
        }).id('beyond_entropy:expert/ad_astra_oxygen_loader')

        event.remove({ output: 'ad_astra:fuel_refinery' })
        event.shaped('ad_astra:fuel_refinery', [
            'LNL',
            'TPT',
            'LDL'
        ], {
            L: 'entropic_research:nanocarbon_lattice',
            N: 'entropic_research:nano_processor_t7',
            T: 'ad_astra:steel_tank',
            P: hasMek ? 'mekanism:pressurized_reaction_chamber' : 'entropic_research:chemical_reactor',
            D: 'entropic_research:distillation_tower_controller'
        }).id('beyond_entropy:expert/ad_astra_fuel_refinery')

        // Moteur Tier 1 (Lune) : Steel Plates + Nanocarbon + Nitro + Nano Processor T7
        event.remove({ output: 'ad_astra:steel_engine' })
        event.shaped('ad_astra:steel_engine', [
            'SNS',
            'PEP',
            'CFC'
        ], {
            S: '#c:plates/steel',
            N: 'entropic_research:nano_processor_t7',
            P: 'entropic_research:nanocarbon_lattice',
            E: 'ad_astra:engine_frame',
            C: hasPowah ? 'powah:crystal_nitro' : 'entropic_research:stabilized_plasma_cell',
            F: 'ad_astra:fan'
        }).id('beyond_entropy:expert/ad_astra_steel_engine')

        // Moteur Tier 2 (Mars) : Desh + Steel Engine + Gaia Ingot + Conduit de singularité T6 + Photonic Wafer
        event.remove({ output: 'ad_astra:desh_engine' })
        event.shaped('ad_astra:desh_engine', [
            'DWD',
            'GEI',
            'DFD'
        ], {
            D: '#ad_astra:desh_plates',
            W: 'entropic_research:photonic_wafer_t7',
            G: hasBotania ? 'botania:gaia_ingot' : 'entropic_research:arcane_processor_t5',
            E: 'ad_astra:steel_engine',
            I: 'entropic_research:singularity_conduit_t6',
            F: 'ad_astra:fan'
        }).id('beyond_entropy:expert/ad_astra_desh_engine')

        // Moteur Tier 3 (Vénus/Mercure) : Ostrum + Desh Engine + Aimant supraconducteur T7 + Antimatter + Cryogenic Quantum Chip
        event.remove({ output: 'ad_astra:ostrum_engine' })
        event.shaped('ad_astra:ostrum_engine', [
            'OCO',
            'WEA',
            'OFO'
        ], {
            O: '#ad_astra:ostrum_plates',
            C: 'entropic_research:cryogenic_quantum_chip',
            W: 'entropic_research:superconducting_magnet',
            E: 'ad_astra:desh_engine',
            A: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst',
            F: 'ad_astra:fan'
        }).id('beyond_entropy:expert/ad_astra_ostrum_engine')

        // Moteur Tier 4 (Glacio) : Calorite + Ostrum Engine + Brin génomique draconique T8 + Stellar Emitter T8 + Quantum Core
        event.remove({ output: 'ad_astra:calorite_engine' })
        event.shaped('ad_astra:calorite_engine', [
            'COC',
            'VEQ',
            'CFC'
        ], {
            C: '#ad_astra:calorite_plates',
            O: 'entropic_research:stellar_emitter',
            V: 'entropic_research:draconic_genome_strand',
            E: 'ad_astra:ostrum_engine',
            Q: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:singularity_conduit_t6',
            F: 'ad_astra:fan'
        }).id('beyond_entropy:expert/ad_astra_calorite_engine')

        // Fusées T1 -> T4 dans la NASA Workbench enrichies avec les composants T7-T8
        var makeRocket = (id, output, hull, core, tank, engine) => {
            event.remove({ output: output })
            event.custom({
                type: 'ad_astra:nasa_workbench',
                ingredients: [
                    { item: 'ad_astra:rocket_nose_cone' },
                    hull, hull,
                    { item: core }, { item: core },
                    hull, hull,
                    { item: 'ad_astra:rocket_fin' },
                    { item: tank }, { item: tank },
                    { item: 'ad_astra:rocket_fin' },
                    { item: 'ad_astra:rocket_fin' },
                    { item: engine },
                    { item: 'ad_astra:rocket_fin' }
                ],
                result: { id: output, count: 1 }
            }).id('beyond_entropy:expert/' + id)
        }

        makeRocket('rocket_t1', 'ad_astra:tier_1_rocket', { tag: 'c:storage_blocks/steel' }, 'entropic_research:nanocarbon_lattice', 'ad_astra:steel_tank', 'ad_astra:steel_engine')
        makeRocket('rocket_t2', 'ad_astra:tier_2_rocket', { tag: 'ad_astra:desh_blocks' }, 'entropic_research:nano_processor_t7', 'ad_astra:desh_tank', 'ad_astra:desh_engine')
        makeRocket('rocket_t3', 'ad_astra:tier_3_rocket', { tag: 'ad_astra:ostrum_blocks' }, 'entropic_research:cryogenic_quantum_chip', 'ad_astra:ostrum_tank', 'ad_astra:ostrum_engine')
        makeRocket('rocket_t4', 'ad_astra:tier_4_rocket', { tag: 'ad_astra:calorite_blocks' }, 'entropic_research:orbital_alloy_t8', 'ad_astra:calorite_tank', 'ad_astra:calorite_engine')
    }

    // =========================================================================
    // 3. T7-T10 — OMNISEQUENCE: TRANSFINITE (Gates échelonnés T7 -> T10)
    // =========================================================================
    if (hasOmni) {
        event.remove({ id: 'molecularmanipulator:star_chart_calibrator' })
        event.shaped('molecularmanipulator:star_chart_calibrator', [
            'NON',
            'QCQ',
            'NAN'
        ], {
            N: 'entropic_research:nano_processor_t7',
            O: 'entropic_research:orbital_alloy_t8',
            Q: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:singularity_conduit_t6',
            C: 'molecularmanipulator:matter_fabrication_controller',
            A: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst'
        }).id('beyond_entropy:expert/omni_star_chart_calibrator')

        event.remove({ id: 'molecularmanipulator:star_sea_calculation_mainframe' })
        event.shaped('molecularmanipulator:star_sea_calculation_mainframe', [
            'SCS',
            'DMD',
            'SKS'
        ], {
            S: 'molecularmanipulator:star_marrow_crystal_block',
            C: 'entropic_research:stellar_navigation_core_t8',
            D: hasDraconic ? 'draconicevolution:awakened_core' : 'entropic_research:draconic_resonance_coil',
            M: 'molecularmanipulator:star_chart_calibrator',
            K: 'entropic_research:cryogenic_quantum_chip'
        }).id('beyond_entropy:expert/omni_star_sea_mainframe')

        event.remove({ id: 'molecularmanipulator:star_computation_engine_core' })
        event.shaped('molecularmanipulator:star_computation_engine_core', [
            'SDS',
            'CMC',
            'SDS'
        ], {
            S: 'molecularmanipulator:star_marrow_alloy_ingot',
            D: 'entropic_research:draconic_singularity_core_t9',
            C: hasDraconic ? 'draconicevolution:chaotic_core' : 'entropic_research:chaotic_flux_stabilizer',
            M: 'molecularmanipulator:star_sea_calculation_mainframe'
        }).id('beyond_entropy:expert/omni_star_computation_core')
    }

    // =========================================================================
    // 4. T9 — DRACONIC EVOLUTION (Refonte intégrale en Fusion Crafting croisé)
    // =========================================================================
    if (hasDraconic) {
        // Draconium Core : dans le Powah Energizing Orb (5M FE) avec Brin génomique draconique + Orbital Alloy T8 + Gaia + Nitro !
        if (hasPowah) {
            event.remove({ id: 'draconicevolution:components/draconium_core' })
            event.custom({
                type: 'powah:energizing',
                energy: 5000000,
                ingredients: [
                    { tag: 'c:ingots/draconium' },
                    { tag: 'c:ingots/draconium' },
                    { item: 'entropic_research:orbital_alloy_t8' },
                    { item: 'powah:crystal_nitro' },
                    { item: hasBotania ? 'botania:gaia_ingot' : 'entropic_research:convergence_core_t5' },
                    { item: 'entropic_research:draconic_genome_strand' }
                ],
                result: { id: 'draconicevolution:draconium_core', count: 1 }
            }).id('beyond_entropy:expert/draconic_draconium_core')
        }

        // Basic Crafting Injector : Draconium Core + Quantum Coil T6 + Shielded Casing + Calorite + Ultimate Circuit + Nitro Rod
        event.remove({ id: 'draconicevolution:machines/basic_crafting_injector' })
        event.shaped('draconicevolution:basic_crafting_injector', [
            'CDC',
            'QUS',
            'NRN'
        ], {
            C: hasAdAstra ? 'ad_astra:calorite_plate' : 'entropic_research:orbital_alloy_t8',
            D: 'draconicevolution:draconium_core',
            Q: 'entropic_research:quantum_coil',
            S: 'entropic_research:shielded_casing',
            U: hasMek ? 'mekanism:ultimate_control_circuit' : 'entropic_research:nano_processor_t7',
            N: hasPowah ? 'powah:energizing_rod_nitro' : 'entropic_research:singularity_conduit_t6',
            R: 'draconicevolution:draconium_block'
        }).id('beyond_entropy:expert/draconic_basic_injector')

        // Fusion Crafting Core : Draconium Core + Stellar Emitter T8 + Stellar Navigation Core T8 + Creuset à gravitons + Nucleosynthesizer + Quantum Core
        event.remove({ id: 'draconicevolution:machines/crafting_core' })
        event.shaped('draconicevolution:crafting_core', [
            'EVE',
            'SNQ',
            'DCD'
        ], {
            E: 'entropic_research:stellar_emitter',
            D: 'draconicevolution:draconium_core',
            V: 'entropic_research:graviton_crucible',
            S: 'entropic_research:stellar_navigation_core_t8',
            N: hasMek ? 'mekanism:antiprotonic_nucleosynthesizer' : 'entropic_research:plasma_synthesizer_controller',
            Q: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:singularity_conduit_t6',
            C: hasAdAstra ? 'ad_astra:calorite_plate' : 'entropic_research:orbital_alloy_t8'
        }).id('beyond_entropy:expert/draconic_crafting_core')

        // Wyvern Core : déplacé en Fusion Crafting (tier draconium, 25M FE) !
        event.remove({ id: 'draconicevolution:components/wyvern_core' })
        event.custom({
            type: 'draconicevolution:fusion_crafting',
            catalyst: { item: 'entropic_research:stellar_navigation_core_t8' },
            ingredients: [
                { consume: true, ingredient: { item: 'draconicevolution:draconium_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:draconium_core' } },
                { consume: true, ingredient: { item: 'entropic_research:stellar_emitter' } },
                { consume: true, ingredient: { item: 'entropic_research:stellar_emitter' } },
                { consume: true, ingredient: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' } },
                { consume: true, ingredient: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' } },
                { consume: true, ingredient: { item: 'entropic_research:cryogenic_quantum_chip' } },
                { consume: true, ingredient: { item: hasHNN ? 'hostilenetworks:end_prediction' : 'minecraft:dragon_breath' } }
            ],
            result: { id: 'draconicevolution:wyvern_core', count: 1 },
            techLevel: 'draconium',
            totalEnergy: 25000000
        }).id('beyond_entropy:expert/draconic_wyvern_core')

        // Awakened Draconium Block (x4 = 36 lingots par fusion, ancré sur l'Alliage exotique T9 de la Forge exotique !)
        event.remove({ id: 'draconicevolution:awakened_draconium_block' })
        event.custom({
            type: 'draconicevolution:fusion_crafting',
            catalyst: { type: 'draconicevolution:stack', count: 4, items: 'draconicevolution:draconium_block' },
            ingredients: [
                { consume: true, ingredient: { item: 'draconicevolution:dragon_heart' } },
                { consume: true, ingredient: { item: 'draconicevolution:draconium_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:draconium_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:draconium_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:draconium_core' } },
                { consume: true, ingredient: { item: 'entropic_research:exotic_alloy_ingot' } },
                { consume: true, ingredient: { item: 'entropic_research:orbital_alloy_t8' } },
                { consume: true, ingredient: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' } }
            ],
            result: { id: 'draconicevolution:awakened_draconium_block', count: 4 },
            techLevel: 'wyvern',
            totalEnergy: 500000000
        }).id('beyond_entropy:expert/draconic_awakened_blocks')

        // Awakened Core : Fusion Crafting (wyvern, 250M FE) avec Matrice chaotique (Forge T9) + Gaia + Source Gem Block + Resonance Coil
        event.remove({ id: 'draconicevolution:components/awakened_core' })
        event.custom({
            type: 'draconicevolution:fusion_crafting',
            catalyst: { item: 'entropic_research:draconic_resonance_coil' },
            ingredients: [
                { consume: true, ingredient: { item: 'draconicevolution:wyvern_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:wyvern_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:wyvern_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:wyvern_core' } },
                { consume: true, ingredient: { tag: 'c:ingots/draconium_awakened' } },
                { consume: true, ingredient: { tag: 'c:ingots/draconium_awakened' } },
                { consume: true, ingredient: { item: 'entropic_research:chaotic_matrix' } },
                { consume: true, ingredient: { item: 'entropic_research:chaotic_matrix' } },
                { consume: true, ingredient: { item: hasBotania ? 'botania:gaia_ingot' : 'entropic_research:convergence_core_t5' } },
                { consume: true, ingredient: { item: hasArs ? 'ars_nouveau:source_gem_block' : 'entropic_research:entropic_infusion_matrix' } }
            ],
            result: { id: 'draconicevolution:awakened_core', count: 1 },
            techLevel: 'wyvern',
            totalEnergy: 250000000
        }).id('beyond_entropy:expert/draconic_awakened_core')

        // Chaotic Core : Fusion Crafting (draconic, 2G FE) unissant Chaos Shard + Awakened Core + Stabilizer + Condensateur quantique + Star Marrow !
        event.remove({ id: 'draconicevolution:components/chaotic_core' })
        event.custom({
            type: 'draconicevolution:fusion_crafting',
            catalyst: { item: 'draconicevolution:chaos_shard' },
            ingredients: [
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'entropic_research:chaotic_flux_stabilizer' } },
                { consume: true, ingredient: { item: 'entropic_research:chaotic_flux_stabilizer' } },
                { consume: true, ingredient: { item: 'entropic_research:draconic_resonance_coil' } },
                { consume: true, ingredient: { item: 'entropic_research:draconic_resonance_coil' } },
                { consume: true, ingredient: { item: 'draconicevolution:large_chaos_frag' } },
                { consume: true, ingredient: { item: 'draconicevolution:large_chaos_frag' } },
                { consume: true, ingredient: { item: 'entropic_research:quantum_capacitor' } },
                { consume: true, ingredient: { item: hasOmni ? 'molecularmanipulator:star_marrow_crystal' : 'entropic_research:stellar_navigation_core_t8' } }
            ],
            result: { id: 'draconicevolution:chaotic_core', count: 1 },
            techLevel: 'draconic',
            totalEnergy: 2000000000
        }).id('beyond_entropy:expert/draconic_chaotic_core')

        // Draconic Reactor Core : Fusion Crafting (draconic, 1G FE) ancré sur Fusion Mekanism + Powah Nitro Reactor + Singularity Core T9
        event.remove({ id: 'draconicevolution:machines/reactor_core' })
        event.custom({
            type: 'draconicevolution:fusion_crafting',
            catalyst: { item: 'draconicevolution:chaotic_core' },
            ingredients: [
                { consume: true, ingredient: { item: 'entropic_research:draconic_singularity_core_t9' } },
                { consume: true, ingredient: { item: 'entropic_research:draconic_singularity_core_t9' } },
                { consume: true, ingredient: { tag: 'c:storage_blocks/draconium_awakened' } },
                { consume: true, ingredient: { tag: 'c:storage_blocks/draconium_awakened' } },
                { consume: true, ingredient: { item: hasMekGen ? 'mekanismgenerators:fusion_reactor_controller' : 'entropic_research:plasma_synthesizer_controller' } },
                { consume: true, ingredient: { item: hasPowah ? 'powah:reactor_nitro' : 'entropic_research:stabilized_plasma_cell' } },
                { consume: true, ingredient: { item: 'draconicevolution:large_chaos_frag' } },
                { consume: true, ingredient: { item: 'draconicevolution:large_chaos_frag' } }
            ],
            result: { id: 'draconicevolution:reactor_core', count: 1 },
            techLevel: 'draconic',
            totalEnergy: 1000000000
        }).id('beyond_entropy:expert/draconic_reactor_core')

        // Multiblock T9 d'automatisation Draconic Fusion x AE2 (garde les gates Draconic : exige Crafting Core + Injectors + Awakened Core !)
        event.remove({ id: 'entropic_research:crafting/fusion_matrix_core' })
        event.custom({
            type: 'draconicevolution:fusion_crafting',
            catalyst: { item: 'draconicevolution:crafting_core' },
            ingredients: [
                { consume: true, ingredient: { item: 'draconicevolution:basic_crafting_injector' } },
                { consume: true, ingredient: { item: 'draconicevolution:basic_crafting_injector' } },
                { consume: true, ingredient: { item: 'draconicevolution:basic_crafting_injector' } },
                { consume: true, ingredient: { item: 'draconicevolution:basic_crafting_injector' } },
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'entropic_research:draconic_resonance_coil' } },
                { consume: true, ingredient: { item: 'entropic_research:draconic_resonance_coil' } }
            ],
            result: { id: 'entropic_research:fusion_matrix_core', count: 1 },
            techLevel: 'wyvern',
            totalEnergy: 250000000
        }).id('beyond_entropy:expert/t9_fusion_matrix_core')

        event.remove({ id: 'entropic_research:crafting/fusion_chamber_controller' })
        event.custom({
            type: 'draconicevolution:fusion_crafting',
            catalyst: { item: 'entropic_research:fusion_matrix_core' },
            ingredients: [
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'draconicevolution:awakened_core' } },
                { consume: true, ingredient: { item: 'entropic_research:draconic_singularity_core_t9' } },
                { consume: true, ingredient: { item: 'entropic_research:draconic_singularity_core_t9' } },
                { consume: true, ingredient: { item: hasExtAE ? 'extendedae:assembler_matrix_crafter' : (hasAE2 ? 'ae2:molecular_assembler' : 'entropic_research:shielded_casing') } },
                { consume: true, ingredient: { item: hasAE2 ? 'ae2:pattern_provider' : 'entropic_research:shielded_casing' } },
                { consume: true, ingredient: { item: 'entropic_research:shielded_casing' } },
                { consume: true, ingredient: { item: 'entropic_research:shielded_casing' } }
            ],
            result: { id: 'entropic_research:fusion_chamber_controller', count: 1 },
            techLevel: 'wyvern',
            totalEnergy: 250000000
        }).id('beyond_entropy:expert/t9_fusion_chamber_controller')
    }

    // =========================================================================
    // 5. T10-T12 — RE-AVARITIA (4 Tables + Extreme 9x9 Expert + Synthèse active Neutronium + Entropy Reverser)
    // =========================================================================
    if (hasAvaritia) {
        // --- Escalier des 4 Tables Avaritia (T9 -> T10) ---
        // Tier 1 : Sculk Crafting Table (3x3)
        event.remove({ id: 'avaritia:sculk_crafting_table' })
        event.shaped('avaritia:sculk_crafting_table', [
            'QWQ',
            'CXC',
            'QVQ'
        ], {
            Q: 'entropic_research:cryogenic_quantum_chip',
            W: hasDraconic ? 'draconicevolution:wyvern_core' : 'entropic_research:stellar_navigation_core_t8',
            C: 'minecraft:sculk_catalyst',
            X: 'avaritia:double_compressed_crafting_table',
            V: 'entropic_research:graviton_crucible'
        }).id('beyond_entropy:expert/avaritia_sculk_table')

        // Tier 2 : Nether Crafting Table (craftée en table Tier 1)
        event.remove({ id: 'avaritia:nether_crafting_table' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 1,
            pattern: [
                'IAI',
                'NSN',
                'MPM'
            ],
            key: {
                I: { item: 'entropic_research:exotic_alloy_ingot' },
                A: { item: hasDraconic ? 'draconicevolution:awakened_core' : 'entropic_research:draconic_resonance_coil' },
                N: { item: hasPowah ? 'powah:crystal_nitro' : 'minecraft:nether_star' },
                S: { item: 'avaritia:sculk_crafting_table' },
                M: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' },
                P: { item: 'entropic_research:draconic_resonance_coil' }
            },
            result: { id: 'avaritia:nether_crafting_table', count: 1 }
        }).id('beyond_entropy:expert/avaritia_nether_table')

        // Tier 3 : End Crafting Table (5x5 dans la Nether Crafting Table, tier 2)
        event.remove({ id: 'avaritia:end_crafting_table' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 2,
            pattern: [
                'CDGDC',
                'DKBKD',
                'GBNBG',
                'DKBKD',
                'CDADC'
            ],
            key: {
                C: { item: hasAdAstra ? 'ad_astra:calorite_plate' : 'entropic_research:orbital_alloy_t8' },
                D: { item: hasBees ? 'productivebees:draconic_chunk' : 'minecraft:dragon_breath' },
                G: { item: hasBotania ? 'botania:gaia_ingot' : 'entropic_research:convergence_core_t5' },
                K: { item: hasDraconic ? 'draconicevolution:chaotic_core' : 'entropic_research:chaotic_flux_stabilizer' },
                B: { item: 'entropic_research:draconic_singularity_core_t9' },
                N: { item: 'avaritia:nether_crafting_table' },
                A: { item: hasArs ? 'ars_nouveau:source_gem_block' : 'entropic_research:entropic_infusion_matrix' }
            },
            result: { id: 'avaritia:end_crafting_table', count: 1 }
        }).id('beyond_entropy:expert/avaritia_end_table')

        // Crystal Matrix Ingot : supprime la recette vanilla 3x3 trop facile -> 5x5 (tier 2) donnant 2 lingots !
        event.remove({ id: 'avaritia:crystal_matrix_ingot' })
        event.remove({ id: 'avaritia:crystal_matrix_ingot_normal' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 2,
            pattern: [
                'LDNDL',
                'DRARD',
                'NAXAN',
                'DRARD',
                'LDNDL'
            ],
            key: {
                L: { item: 'avaritia:diamond_lattice' },
                D: { item: hasDraconic ? 'draconicevolution:awakened_draconium_ingot' : 'entropic_research:orbital_alloy_t8' },
                N: { item: 'minecraft:nether_star' },
                R: { item: 'entropic_research:draconic_resonance_coil' },
                A: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' },
                X: { item: hasDraconic ? 'draconicevolution:awakened_core' : 'entropic_research:draconic_singularity_core_t9' }
            },
            result: { id: 'avaritia:crystal_matrix_ingot', count: 2 }
        }).id('beyond_entropy:expert/avaritia_crystal_matrix_ingot')

        // Tier 4 : Extreme Crafting Table (7x7 dans la End Crafting Table, tier 3)
        event.remove({ id: 'avaritia:extreme_crafting_table' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 3,
            pattern: [
                'CMMSMMC',
                'MIKQKIM',
                'MKDADKM',
                'SQAEAQS',
                'MKDADKM',
                'MCKQKCM',
                'CMMMMMC'
            ],
            key: {
                C: { item: 'entropic_research:chaotic_matrix' },
                M: { item: 'avaritia:crystal_matrix_ingot' },
                S: { item: hasOmni ? 'molecularmanipulator:star_marrow_crystal_block' : 'avaritia:crystal_matrix' },
                I: { item: 'entropic_research:quantum_capacitor' },
                K: { item: hasDraconic ? 'draconicevolution:chaotic_core' : 'entropic_research:chaotic_flux_stabilizer' },
                Q: { item: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:singularity_conduit_t6' },
                D: { item: 'entropic_research:draconic_singularity_core_t9' },
                A: { item: hasMek ? 'mekanism:antiprotonic_nucleosynthesizer' : 'entropic_research:plasma_synthesizer_controller' },
                E: { item: 'avaritia:end_crafting_table' }
            },
            result: { id: 'avaritia:extreme_crafting_table', count: 1 }
        }).id('beyond_entropy:expert/avaritia_extreme_table')

        // Neutron Collector (9x9 Extreme Crafting, tier 4)
        event.remove({ id: 'avaritia:neutron_collector' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                'CCSSSSSCC',
                'C QQQQQ C',
                'S QAAAQ S',
                'S QADAQ S',
                'S QDRDQ S',
                'S QADAQ S',
                'S QAAAQ S',
                'C QQQQQ C',
                'CCSMMSMCC'
            ],
            key: {
                C: { item: hasAdAstra ? 'ad_astra:calorite_plateblock' : 'entropic_research:shielded_casing' },
                S: { item: hasMek ? 'mekanism:sps_casing' : 'entropic_research:shielded_casing' },
                Q: { item: 'avaritia:crystal_matrix_ingot' },
                A: { item: hasDraconic ? 'draconicevolution:awakened_core' : 'entropic_research:draconic_resonance_coil' },
                D: { item: 'entropic_research:draconic_singularity_core_t9' },
                R: { item: hasPowah ? 'powah:reactor_nitro' : 'entropic_research:plasma_synthesizer_controller' },
                M: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' }
            },
            result: { id: 'avaritia:neutron_collector', count: 1 }
        }).id('beyond_entropy:expert/avaritia_neutron_collector')

        // SYNTHÈSE ACTIVE DU NEUTRONIUM (règle anti-AFK : une fois ton 1er lingot obtenu, tu peux scaler activement
        // au Plasma Synthesizer à 10 s / craft au lieu d'attendre passivement des heures !)
        event.custom({
            type: 'entropic_research:high_energy_synthesis',
            duration: 200,
            energy_per_tick: 393216,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 1000 },
            inputs: [
                { ingredient: { item: 'avaritia:neutron_ingot' }, count: 1 },
                { ingredient: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' }, count: 2 },
                { ingredient: { item: hasDraconic ? 'draconicevolution:awakened_draconium_ingot' : 'entropic_research:orbital_alloy_t8' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'avaritia:neutron_ingot', count: 2 } }
            ]
        }).id('beyond_entropy:expert/active_neutronium_amplification')

        // Neutron Compressor (9x9 Extreme Crafting, tier 4)
        event.remove({ id: 'avaritia:neutron_compressor' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                'NNMMMMMNN',
                'N T   T N',
                'M T K T M',
                'M A X A M',
                'M KXOXK M',
                'M A X A M',
                'M T K T M',
                'N T   T N',
                'NNMMMMMNN'
            ],
            key: {
                N: { item: 'avaritia:neutron_ingot' },
                M: { item: 'avaritia:crystal_matrix' },
                T: { item: 'entropic_research:transfinite_logic_cube' },
                K: { item: hasDraconic ? 'draconicevolution:chaotic_core' : 'entropic_research:draconic_singularity_core_t9' },
                A: { item: hasExtAE ? 'extendedae:assembler_matrix_crafter' : 'ae2:molecular_assembler' },
                X: { item: hasMek ? 'mekanism:antiprotonic_nucleosynthesizer' : 'entropic_research:plasma_synthesizer_controller' },
                O: { item: 'avaritia:neutron' }
            },
            result: { id: 'avaritia:neutron_compressor', count: 1 }
        }).id('beyond_entropy:expert/avaritia_neutron_compressor')

        // --- INFINITY CATALYST (9x9 Extreme Crafting : GRANDE CONVERGENCE DES 15 MODS DU PACK !) ---
        event.remove({ output: 'avaritia:infinity_catalyst' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                'NMWBTBWMN',
                'MC12345CM',
                'W6QZEZQ7W',
                'M8OPLPO9M',
                'KRUXSXURK',
                'M8OPLPO9M',
                'W6QAEAQ7W',
                'MC54321CM',
                'NMWBTBWMN'
            ],
            key: {
                N: { item: 'avaritia:neutron_ingot' },
                M: { item: 'avaritia:crystal_matrix_ingot' },
                W: { item: hasDraconic ? 'draconicevolution:awakened_core' : 'entropic_research:draconic_resonance_coil' },
                K: { item: hasDraconic ? 'draconicevolution:chaotic_core' : 'entropic_research:draconic_singularity_core_t9' },
                B: { item: hasBotania ? 'botania:gaia_ingot' : 'entropic_research:convergence_core_t5' },
                T: { item: 'entropic_research:eternal_convergence_matrix_t10' },
                C: { item: hasDraconic ? 'draconicevolution:chaos_shard' : 'avaritia:endest_pearl' },
                1: { item: 'entropic_research:exotic_alloy_ingot' },
                2: { item: 'entropic_research:chaotic_matrix' },
                3: { item: 'entropic_research:degenerate_matter' },
                4: { item: 'entropic_research:spacetime_anchor' },
                5: { item: hasAdAstra ? 'ad_astra:calorite_engine' : 'entropic_research:orbital_alloy_t8' },
                6: { item: hasBees ? 'productivebees:draconic_chunk' : 'minecraft:dragon_egg' },
                7: { item: hasHNN ? 'hostilenetworks:end_prediction' : 'minecraft:nether_star' },
                8: { item: hasPowah ? 'powah:crystal_nitro' : 'entropic_research:stabilized_plasma_cell' },
                9: { item: hasFlux ? 'fluxnetworks:flux_controller' : 'entropic_research:singularity_conduit_t6' },
                Q: { item: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:singularity_conduit_t6' },
                A: { item: hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst' },
                Z: { item: hasMekExtras ? 'mekanism_extras:infinite_control_circuit' : (hasMek ? 'mekanism:pellet_antimatter' : 'entropic_research:antimatter_catalyst') },
                E: { item: hasExtAE ? 'extendedae:assembler_matrix_crafter' : 'ae2:controller' },
                O: { item: hasOmni ? 'molecularmanipulator:star_marrow_crystal_block' : 'avaritia:crystal_matrix' },
                P: { item: hasArs ? 'ars_nouveau:source_gem_block' : 'entropic_research:entropic_infusion_matrix' },
                L: { item: hasAppFlux ? 'appflux:core_256m' : 'ae2:cell_component_256k' },
                R: { item: 'avaritia:endest_pearl' },
                U: { item: hasOmni ? 'molecularmanipulator:miniature_supernova' : 'entropic_research:draconic_singularity_core_t9' },
                X: { item: 'avaritia:cosmic_meatballs' },
                S: { item: 'avaritia:eternal_singularity' }
            },
            result: { id: 'avaritia:infinity_catalyst', count: 1 }
        }).id('beyond_entropy:expert/avaritia_infinity_catalyst_grand_convergence')

        // --- INFINITY INGOT (9x9 Extreme Crafting — utilise Event Horizon Shard + Chaotic Core + Gravity Crystal) ---
        event.remove({ id: 'avaritia:infinity_ingot' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                'NNNNNNNNN',
                'NHCXGXCHN',
                'NXCKCKCNX',
                'NHCXGXCHN',
                'NNNNNNNNN'
            ],
            key: {
                N: { item: 'avaritia:neutron_ingot' },
                H: { item: 'entropic_research:event_horizon_shard' },
                X: { item: 'avaritia:infinity_catalyst' },
                G: { item: hasOmni ? 'molecularmanipulator:gravity_crystal' : 'avaritia:eternal_singularity' },
                C: { item: 'avaritia:crystal_matrix_ingot' },
                K: { item: hasDraconic ? 'draconicevolution:chaotic_core' : 'entropic_research:draconic_singularity_core_t9' }
            },
            result: { id: 'avaritia:infinity_ingot', count: 1 }
        }).id('beyond_entropy:expert/avaritia_infinity_ingot_expert')

        // --- T10 MULTIBLOCK D'AUTOMATISATION AVARITIA 9x9 x AE2 (garde les gates : exige Extreme Crafting Table + Transfinite Logic Cube !) ---
        event.remove({ id: 'entropic_research:crafting/extreme_assembly_core' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                'NNMMMMMNN',
                'N TAAAT N',
                'M TCTCT M',
                'M AQPQA M',
                'M CPXPC M',
                'M AQPQA M',
                'M TCTCT M',
                'N TAAAT N',
                'NNMMMMMNN'
            ],
            key: {
                N: { item: 'avaritia:neutron_ingot' },
                M: { item: 'avaritia:crystal_matrix' },
                T: { item: 'entropic_research:transfinite_logic_cube' },
                A: { item: hasExtAE ? 'extendedae:assembler_matrix_crafter' : (hasAE2 ? 'ae2:molecular_assembler' : 'entropic_research:shielded_casing') },
                C: { item: 'entropic_research:draconic_singularity_core_t9' },
                Q: { item: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:singularity_conduit_t6' },
                P: { item: hasAE2 ? 'ae2:pattern_provider' : 'entropic_research:cleanroom_casing' },
                X: { item: 'avaritia:extreme_crafting_table' }
            },
            result: { id: 'entropic_research:extreme_assembly_core', count: 1 }
        }).id('beyond_entropy:expert/t10_extreme_assembly_core')

        event.remove({ id: 'entropic_research:crafting/extreme_assembler_controller' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                'SSMMMMMSS',
                'S TAAAT S',
                'M TCTCT M',
                'M AQPQA M',
                'M CPKPC M',
                'M AQPQA M',
                'M TCTCT M',
                'S TAAAT S',
                'SSMMMMMSS'
            ],
            key: {
                S: { item: 'entropic_research:shielded_casing' },
                M: { item: hasOmni ? 'molecularmanipulator:star_marrow_crystal_block' : 'avaritia:crystal_matrix' },
                T: { item: 'entropic_research:transfinite_logic_cube' },
                A: { item: hasExtAE ? 'extendedae:assembler_matrix_crafter' : (hasAE2 ? 'ae2:molecular_assembler' : 'entropic_research:cleanroom_casing') },
                C: { item: 'entropic_research:draconic_singularity_core_t9' },
                Q: { item: hasAdvAE ? 'advanced_ae:quantum_core' : 'entropic_research:singularity_conduit_t6' },
                P: { item: hasAE2 ? 'ae2:pattern_provider' : 'entropic_research:cleanroom_casing' },
                K: { item: 'entropic_research:extreme_assembly_core' }
            },
            result: { id: 'entropic_research:extreme_assembler_controller', count: 1 }
        }).id('beyond_entropy:expert/t10_extreme_assembler_controller')

        // --- T12 ENTROPY REVERSER CONTROLLER & SINGULARITY STABILIZER CORE (9x9 Extreme Crafting) ---
        event.remove({ id: 'entropic_research:crafting/entropy_reverser_controller' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                '  IIIII  ',
                ' RCRRRCR ',
                'RRHEDEHRR',
                'RRRRSRRRR',
                'IRRRXRRRI',
                'RRRRSRRRR',
                'RRHEDEHRR',
                ' RCRRRCR ',
                '  IIIII  '
            ],
            key: {
                I: { item: 'avaritia:infinity_ingot' },
                C: { item: 'entropic_research:chronos_stabilizer_t11' },
                R: { item: 'entropic_research:entropic_casing' },
                H: { item: 'entropic_research:entropic_inversion_cell' },
                S: { item: 'entropic_research:singularity_stabilizer_core' },
                D: { item: hasDraconic ? 'draconicevolution:reactor_core' : 'entropic_research:draconic_singularity_core_t9' },
                E: { item: 'avaritia:eternal_singularity' },
                X: { item: hasOmni ? 'molecularmanipulator:event_horizon_singularity_hub' : 'entropic_research:plasma_synthesizer_controller' }
            },
            result: { id: 'entropic_research:entropy_reverser_controller', count: 1 }
        }).id('beyond_entropy:expert/t12_entropy_reverser_controller')

        event.remove({ id: 'entropic_research:crafting/singularity_stabilizer_core' })
        event.custom({
            type: 'avaritia:shaped_table',
            tier: 4,
            pattern: [
                '  INNNI  ',
                ' NCCCCCN ',
                'NCCHHHCCN',
                'NCEEXEECN',
                'NCHSKSHCN',
                'NCEEXEECN',
                'NCCHHHCCN',
                ' NCCCCCN ',
                '  INNNI  '
            ],
            key: {
                I: { item: 'avaritia:infinity_ingot' },
                N: { item: 'avaritia:neutron' },
                C: { item: 'entropic_research:entropic_casing' },
                H: { item: 'entropic_research:event_horizon_shard' },
                E: { item: 'entropic_research:draconic_singularity_core_t9' },
                S: { item: 'entropic_research:chronos_stabilizer_t11' },
                X: { item: 'entropic_research:entropic_inversion_cell' },
                K: { item: hasDraconic ? 'draconicevolution:chaotic_core' : 'avaritia:infinity_catalyst' }
            },
            result: { id: 'entropic_research:singularity_stabilizer_core', count: 1 }
        }).id('beyond_entropy:expert/t12_singularity_stabilizer_core')

        // --- POST-GAME CREATIVE ITEMS (Verrouillés derrière Zero Entropy Crystal & Heart of Beyond Entropy T12 !) ---
        // Ferme également toutes les variantes natives créatives de Botania Revived (terra_plate & extreme)
        if (hasBotania) {
            event.remove({ id: 'botania:creative/terra_plate/creative_pool' })
            event.remove({ id: 'botania:creative/creative_pool_extreme' })
            event.remove({ id: 'botania:creative/terra_plate/creative_mana_tablet' })
            event.remove({ id: 'botania:creative/creative_mana_tablet_extreme' })
            event.remove({ id: 'botania:creative/terra_plate/creative_corporea_spark' })
            event.remove({ id: 'botania:creative/creative_corporea_spark_extreme' })
            event.remove({ id: 'avaritia:botania_mana_tablet' })
            event.custom({
                type: 'avaritia:shaped_table',
                tier: 4,
                pattern: [
                    '  IIIII  ',
                    ' ZNNNNNZ ',
                    ' NNNHNNN ',
                    'INNBBBNNI',
                    'INNBBBNNI',
                    'INNBBBNNI',
                    ' NNNHNNN ',
                    ' ZNNNNNZ ',
                    '  IIIII  '
                ],
                key: {
                    I: { item: 'avaritia:infinity_ingot' },
                    N: { item: 'avaritia:neutron_ingot' },
                    Z: { item: 'entropic_research:zero_entropy_crystal' },
                    B: { item: 'botania:mana_tablet' },
                    H: { item: 'entropic_research:heart_of_beyond_entropy' }
                },
                result: {
                    id: 'botania:mana_tablet',
                    count: 1,
                    // Note : à vérifier en jeu avec Botania Revived 1.21.1 (minecraft:custom_data vs DataComponentType dédié botania:*)
                    components: {
                        'minecraft:custom_data': { creative: 1, mana: 500000 },
                        'minecraft:rarity': 'epic'
                    }
                }
            }).id('beyond_entropy:postgame/creative_mana_tablet')
        }
        // [oldId, outputItem, baseItem, extraComponents]
        var creativeGates = [
            ['avaritia:ae2_creative_energy_cell', 'ae2:creative_energy_cell', 'ae2:dense_energy_cell', null],
            ['avaritia:botania_creative_pool', 'botania:creative_pool', 'botania:fabulous_pool', null],
            ['avaritia:botania_corporea_spark_creative', 'botania:corporea_spark_creative', 'botania:corporea_spark_master', null],
            [
                'avaritia:mek_creative_energy_cube',
                'mekanism:creative_energy_cube',
                'mekanism:ultimate_energy_cube',
                // Mekanism 1.21.1 (AttachedEnergy) : energy_containers non vide => source infinie (sinon cube vide = puits d'énergie).
                // Utilise Number.MAX_SAFE_INTEGER (exact en JS/Rhino/JSON) — vérifier en jeu si Mekanism 10.7 affiche "Infinite" ou exige Long.MAX_VALUE.
                { 'mekanism:energy': { energy_containers: [9007199254740991] } }
            ],
            ['avaritia:mek_creative_fluid_tank', 'mekanism:creative_fluid_tank', 'mekanism:ultimate_fluid_tank', null],
            ['avaritia:mek_creative_chemical_tank', 'mekanism:creative_chemical_tank', 'mekanism:ultimate_chemical_tank', null],
            ['avaritia:mek_creative_bin', 'mekanism:creative_bin', 'mekanism:ultimate_bin', null],
            ['avaritia:de_creative_capacitor', 'draconicevolution:creative_capacitor', 'draconicevolution:chaotic_capacitor', null],
            ['avaritia:de_creative_op_capacitor', 'draconicevolution:creative_op_capacitor', 'draconicevolution:chaotic_core', null]
        ]
        creativeGates.forEach(([oldId, outputItem, baseItem, extraComponents]) => {
            var ns = outputItem.split(':')[0]
            if (Platform.isLoaded(ns)) {
                event.remove({ id: oldId })
                event.remove({ output: outputItem })
                var resultObj = { id: outputItem, count: 1 }
                if (extraComponents) {
                    resultObj.components = extraComponents
                }
                var itemName = outputItem.split(':')[1]
                var recipeSuffix = itemName.indexOf('creative') !== -1 ? itemName : 'creative_' + itemName
                event.custom({
                    type: 'avaritia:shaped_table',
                    tier: 4,
                    pattern: [
                        '  IIIII  ',
                        ' ZNNNNNZ ',
                        ' NNNHNNN ',
                        'INNBBBNNI',
                        'INNBBBNNI',
                        'INNBBBNNI',
                        ' NNNHNNN ',
                        ' ZNNNNNZ ',
                        '  IIIII  '
                    ],
                    key: {
                        I: { item: 'avaritia:infinity_ingot' },
                        N: { item: 'avaritia:neutron_ingot' },
                        Z: { item: 'entropic_research:zero_entropy_crystal' },
                        B: { item: baseItem },
                        H: { item: 'entropic_research:heart_of_beyond_entropy' }
                    },
                    result: resultObj
                }).id('beyond_entropy:postgame/' + recipeSuffix)
            }
        })
    }

    console.info('[Beyond Entropy] Expert T6 -> T12 Endgame (Mekanism Nuclear, Ad Astra, Draconic Fusion, Avaritia 9x9) applied.')
})
