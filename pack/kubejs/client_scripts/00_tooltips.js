// Beyond Entropy — Tooltips bilingues (EN/FR via clés de traduction beyond_entropy)
// Alignés sur les recettes effectives, les chapitres FTB Quests (T0 -> T12) et les dimensions réelles des multiblocks.

ItemEvents.modifyTooltips(event => {
    // =========================================================================
    // T0 — FROM DUST
    // =========================================================================
    event.add('entropic_research:forge_hammer', [
        Text.translate('tooltip.beyond_entropy.tier.t0').gray(),
        Text.translate('tooltip.beyond_entropy.hammer_hint').gold()
    ])

    event.add([
        'entropic_research:research_bench',
        'entropic_research:solid_generator',
        'entropic_research:crusher',
        'entropic_research:mechanical_press',
        'entropic_research:crushed_dust',
        'entropic_research:multiblock_builder'
    ], Text.translate('tooltip.beyond_entropy.tier.t0').gray())

    event.add('entropic_research:entropic_sieve', [
        Text.translate('tooltip.beyond_entropy.tier.t0').gray(),
        Text.translate('tooltip.beyond_entropy.sieve_hint').gold()
    ])

    event.add([
        'entropic_research:blast_furnace_controller',
        'entropic_research:firebrick_casing'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t0').gray(),
        Text.translate('tooltip.beyond_entropy.multiblock.blast_furnace').gold()
    ])

    event.add([
        'entropic_research:item_input_port',
        'entropic_research:item_output_port',
        'entropic_research:redstone_port'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t0').gray(),
        Text.translate('tooltip.beyond_entropy.multiblock.universal_port').gold()
    ])

    // =========================================================================
    // T1 — UNDER PRESSURE
    // =========================================================================
    event.add([
        'entropic_research:steam_boiler',
        'entropic_research:steam_turbine',
        'entropic_research:water_pump',
        'entropic_research:fluid_washer',
        'entropic_research:steam_bucket'
    ], Text.translate('tooltip.beyond_entropy.tier.t1').gray())

    event.add('entropic_research:enriched_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t1').gray(),
        Text.translate('tooltip.beyond_entropy.farmland.t1').gold()
    ])

    // =========================================================================
    // T2 — DIGITAL DAWN
    // =========================================================================
    event.add([
        'entropic_research:copper_coil',
        'entropic_research:electric_motor',
        'entropic_research:industrial_piston',
        'entropic_research:basic_circuit',
        'entropic_research:speed_upgrade',
        'entropic_research:efficiency_upgrade'
    ], Text.translate('tooltip.beyond_entropy.tier.t2').aqua())

    event.add('entropic_research:circuit_assembler', [
        Text.translate('tooltip.beyond_entropy.tier.t2').aqua(),
        Text.translate('tooltip.beyond_entropy.assembler_hint').gold()
    ])

    event.add('entropic_research:electric_heater_port', [
        Text.translate('tooltip.beyond_entropy.tier.t2').aqua(),
        Text.translate('tooltip.beyond_entropy.electric_heater_hint').gold()
    ])

    // =========================================================================
    // T3 — MOLECULAR ARCHITECTURE
    // =========================================================================
    event.add([
        'entropic_research:chemical_catalyst',
        'entropic_research:polymer_pellet',
        'entropic_research:polymer_sheet',
        'entropic_research:engineering_polymer',
        'entropic_research:dna_sample_empty',
        'entropic_research:dna_sample_sequenced',
        'entropic_research:mutagenic_enzyme',
        'entropic_research:neural_data_core',
        'entropic_research:precision_pump',
        'entropic_research:catalytic_bed',
        'entropic_research:catalytic_membrane',
        'entropic_research:high_temp_seal',
        'entropic_research:heat_exchanger',
        'entropic_research:titanium_ingot',
        'entropic_research:high_purity_silicon_ingot',
        'entropic_research:industrial_steel_casing',
        'entropic_research:reinforced_alloy_casing',
        'entropic_research:parallel_upgrade_t1',
        'entropic_research:solvent_bucket',
        'entropic_research:cracked_hydrocarbon_bucket',
        'entropic_research:etching_acid_bucket',
        'entropic_research:me_crafting_tree_analyzer'
    ], Text.translate('tooltip.beyond_entropy.tier.t3').green())

    event.add('entropic_research:chemical_reactor', [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
        Text.translate('tooltip.beyond_entropy.reactor_hint').gold()
    ])

    event.add('entropic_research:dna_sequencer', [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
        Text.translate('tooltip.beyond_entropy.sequencer_hint').gold()
    ])

    event.add([
        'entropic_research:fluid_input_port',
        'entropic_research:fluid_output_port',
        'entropic_research:energy_input_port'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
        Text.translate('tooltip.beyond_entropy.multiblock.universal_port').gold()
    ])

    event.add([
        'entropic_research:petrochemical_controller',
        'entropic_research:petrochemical_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
        Text.translate('tooltip.beyond_entropy.multiblock.petrochemical').gold()
    ])

    event.add('entropic_research:catalytic_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
        Text.translate('tooltip.beyond_entropy.farmland.t3').gold()
    ])

    // =========================================================================
    // T4 — SILICON DREAMS
    // =========================================================================
    event.add('entropic_research:distillation_tower_controller', [
        Text.translate('tooltip.beyond_entropy.tier.t4').lightPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.distillation').gold()
    ])

    event.add([
        'entropic_research:cleanroom_controller',
        'entropic_research:cleanroom_casing',
        'entropic_research:cleanroom_glass'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t4').lightPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.cleanroom').gold()
    ])

    event.add([
        'entropic_research:photolithography_controller',
        'entropic_research:photolithography_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t4').lightPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.photolithography').gold()
    ])

    event.add([
        'entropic_research:photoresist_bucket',
        'entropic_research:lubricant_bucket',
        'entropic_research:purified_coolant_bucket',
        'entropic_research:monocrystal_silicon_boule',
        'entropic_research:silicon_wafer',
        'entropic_research:polished_wafer',
        'entropic_research:etched_wafer',
        'entropic_research:logic_die',
        'entropic_research:microprocessor_t4',
        'entropic_research:lithography_mask',
        'entropic_research:lithography_lens'
    ], Text.translate('tooltip.beyond_entropy.tier.t4').lightPurple())

    // =========================================================================
    // T5 — ARCANA
    // =========================================================================
    event.add([
        'entropic_research:convergence_chamber_controller',
        'entropic_research:arcane_casing',
        'entropic_research:arcane_glass',
        'entropic_research:arcane_focus_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t5').darkPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.convergence').gold()
    ])

    event.add([
        'entropic_research:cryogenic_controller',
        'entropic_research:cryogenic_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t5').darkPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.cryogenic').gold()
    ])

    event.add([
        'entropic_research:arcane_substrate',
        'entropic_research:arcane_processor_t5',
        'entropic_research:entropic_infusion_matrix',
        'entropic_research:convergence_core_t5',
        'entropic_research:ceramic_composite_casing',
        'entropic_research:photomask_arcane',
        'entropic_research:arcane_mycelium_culture',
        'entropic_research:multilayer_insulation',
        'entropic_research:cryogenic_tank',
        'entropic_research:superconductor_alloy_ingot',
        'entropic_research:liquid_nitrogen_bucket',
        'entropic_research:nitrogen_gas_bucket',
        'entropic_research:liquid_helium_bucket',
        'entropic_research:liquid_mana_bucket',
        'entropic_research:liquid_source_bucket',
        'entropic_research:parallel_upgrade_t2'
    ], Text.translate('tooltip.beyond_entropy.tier.t5').darkPurple())

    event.add('entropic_research:arcane_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t5').darkPurple(),
        Text.translate('tooltip.beyond_entropy.farmland.t5').gold()
    ])

    // =========================================================================
    // T6 — CRITICALITY
    // =========================================================================
    event.add([
        'entropic_research:plasma_synthesizer_controller',
        'entropic_research:shielded_casing',
        'entropic_research:shielded_glass',
        'entropic_research:plasma_containment_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t6').aqua(),
        Text.translate('tooltip.beyond_entropy.multiblock.plasma').gold()
    ])

    event.add([
        'entropic_research:bioreactor_controller',
        'entropic_research:bioreactor_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t6').aqua(),
        Text.translate('tooltip.beyond_entropy.multiblock.bioreactor').gold()
    ])

    event.add([
        'entropic_research:enriched_actinide_pellet',
        'entropic_research:stabilized_plasma_cell',
        'entropic_research:antimatter_catalyst',
        'entropic_research:singularity_conduit_t6',
        'entropic_research:quantum_coil',
        'entropic_research:genetic_matrix',
        'entropic_research:stabilized_enzyme',
        'entropic_research:bioactive_composite',
        'entropic_research:arcane_biomass_bucket',
        'entropic_research:vacuum_chamber'
    ], Text.translate('tooltip.beyond_entropy.tier.t6').aqua())

    // =========================================================================
    // T7 — NANOSCALE
    // =========================================================================
    event.add([
        'entropic_research:accelerator_controller',
        'entropic_research:accelerator_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t7').green(),
        Text.translate('tooltip.beyond_entropy.multiblock.accelerator').gold()
    ])

    event.add([
        'entropic_research:nanocarbon_lattice',
        'entropic_research:photonic_wafer_t7',
        'entropic_research:nano_processor_t7',
        'entropic_research:superconducting_casing',
        'entropic_research:superconducting_coil',
        'entropic_research:superconducting_magnet',
        'entropic_research:isotopic_target',
        'entropic_research:exotic_isotope',
        'entropic_research:transmutation_catalyst',
        'entropic_research:photomask_photonic',
        'entropic_research:parallel_upgrade_t3'
    ], Text.translate('tooltip.beyond_entropy.tier.t7').green())

    event.add('entropic_research:bioquantum_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t7').green(),
        Text.translate('tooltip.beyond_entropy.farmland.t7').gold()
    ])

    // =========================================================================
    // T8 — ORBITAL HORIZONS
    // =========================================================================
    event.add([
        'entropic_research:orbital_alloy_t8',
        'entropic_research:cryogenic_quantum_chip',
        'entropic_research:stellar_navigation_core_t8',
        'entropic_research:stellar_emitter',
        'entropic_research:draconic_genome_strand',
        'entropic_research:graviton_crucible'
    ], Text.translate('tooltip.beyond_entropy.tier.t8').gold())

    // =========================================================================
    // T9 — DRACONIC SINGULARITY
    // =========================================================================
    event.add([
        'entropic_research:draconic_resonance_coil',
        'entropic_research:chaotic_flux_stabilizer',
        'entropic_research:draconic_singularity_core_t9',
        'entropic_research:draconic_casing',
        'entropic_research:exotic_alloy_ingot',
        'entropic_research:chaotic_matrix',
        'entropic_research:quantum_capacitor',
        'entropic_research:quark_plasma_bucket',
        'entropic_research:parallel_upgrade_t4'
    ], Text.translate('tooltip.beyond_entropy.tier.t9').red())

    event.add([
        'entropic_research:fusion_chamber_controller',
        'entropic_research:fusion_matrix_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t9').red(),
        Text.translate('tooltip.beyond_entropy.multiblock.fusion_chamber').gold()
    ])

    event.add([
        'entropic_research:exotic_forge_controller',
        'entropic_research:exotic_forge_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t9').red(),
        Text.translate('tooltip.beyond_entropy.multiblock.exotic_forge').gold()
    ])

    event.add('entropic_research:entropic_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t9').red(),
        Text.translate('tooltip.beyond_entropy.farmland.t9').gold()
    ])

    // =========================================================================
    // T10 — TRANSFINITE MATTER
    // =========================================================================
    event.add([
        'entropic_research:neutronium_wafer',
        'entropic_research:transfinite_logic_cube',
        'entropic_research:eternal_convergence_matrix_t10',
        'entropic_research:quantum_containment_chamber',
        'entropic_research:spacetime_anchor',
        'entropic_research:degenerate_matter',
        'entropic_research:temporal_fluid_bucket',
        'entropic_research:photomask_transfinite',
        'entropic_research:singularity_metallurgy',
        'entropic_research:singularity_chemistry',
        'entropic_research:singularity_microelectronics',
        'entropic_research:singularity_arcana',
        'entropic_research:singularity_genetics',
        'entropic_research:singularity_simulation',
        'entropic_research:singularity_nuclear',
        'entropic_research:singularity_orbital'
    ], Text.translate('tooltip.beyond_entropy.tier.t10').lightPurple())

    event.add([
        'entropic_research:extreme_assembler_controller',
        'entropic_research:extreme_assembly_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t10').lightPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.extreme_assembler').gold()
    ])

    event.add([
        'entropic_research:quantum_stabilizer_controller',
        'entropic_research:quantum_stabilizer_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t10').lightPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.quantum_stabilizer').gold()
    ])

    // =========================================================================
    // T11 — EVENT HORIZON
    // =========================================================================
    event.add([
        'entropic_research:event_horizon_shard',
        'entropic_research:entropic_inversion_cell',
        'entropic_research:chronos_stabilizer_t11',
        'entropic_research:stabilized_spacetime_defect',
        'entropic_research:entropic_casing',
        'entropic_research:entropic_glass'
    ], Text.translate('tooltip.beyond_entropy.tier.t11').darkPurple())

    // =========================================================================
    // T12 — BEYOND ENTROPY
    // =========================================================================
    event.add([
        'entropic_research:entropy_reverser_controller',
        'entropic_research:singularity_stabilizer_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t12').yellow(),
        Text.translate('tooltip.beyond_entropy.multiblock.entropy_reverser').gold()
    ])

    event.add([
        'entropic_research:zero_entropy_crystal',
        'entropic_research:omniversal_archive',
        'entropic_research:heart_of_beyond_entropy'
    ], Text.translate('tooltip.beyond_entropy.tier.t12').yellow())

    // =========================================================================
    // CUSTOM BEYOND ENTROPY ITEMS & SKYBLOCK HINTS
    // =========================================================================
    event.add(
        'beyond_entropy:infinity_matter_ball_cell',
        Text.translate('tooltip.beyond_entropy.tier.t6').darkGreen()
    )

    if (Platform.isLoaded('fluxnetworks')) {
        event.add(
            'fluxnetworks:flux_dust',
            Text.translate('tooltip.beyond_entropy.flux_dust_skyblock').gold()
        )
    }
})
