// Beyond Entropy — Tooltips bilingues (EN/FR via clés de traduction beyond_entropy)

ItemEvents.modifyTooltips(event => {
    event.add('entropic_research:forge_hammer', [
        Text.translate('tooltip.beyond_entropy.tier.t0').gray(),
        Text.translate('tooltip.beyond_entropy.hammer_hint').gold()
    ])

    event.add([
        'entropic_research:research_bench',
        'entropic_research:solid_generator',
        'entropic_research:crusher',
        'entropic_research:mechanical_press',
        'entropic_research:crushed_dust'
    ], Text.translate('tooltip.beyond_entropy.tier.t0').gray())

    event.add('entropic_research:entropic_sieve', [
        Text.translate('tooltip.beyond_entropy.tier.t0').gray(),
        Text.translate('tooltip.beyond_entropy.sieve_hint').gold()
    ])

    event.add([
        'entropic_research:steam_boiler',
        'entropic_research:steam_turbine',
        'entropic_research:water_pump',
        'entropic_research:fluid_washer'
    ], Text.translate('tooltip.beyond_entropy.tier.t1').gray())

    event.add([
        'entropic_research:blast_furnace_controller',
        'entropic_research:firebrick_casing',
        'entropic_research:item_input_port',
        'entropic_research:item_output_port'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t1').gray(),
        Text.translate('tooltip.beyond_entropy.multiblock.blast_furnace').gold()
    ])

    event.add([
        'entropic_research:copper_coil',
        'entropic_research:electric_motor',
        'entropic_research:basic_circuit'
    ], Text.translate('tooltip.beyond_entropy.tier.t2').aqua())

    event.add('entropic_research:circuit_assembler', [
        Text.translate('tooltip.beyond_entropy.tier.t2').aqua(),
        Text.translate('tooltip.beyond_entropy.assembler_hint').gold()
    ])

    event.add([
        'entropic_research:chemical_catalyst',
        'entropic_research:polymer_pellet',
        'entropic_research:polymer_sheet',
        'entropic_research:dna_sample_empty',
        'entropic_research:dna_sample_sequenced',
        'entropic_research:neural_data_core',
        'entropic_research:solvent_bucket'
    ], Text.translate('tooltip.beyond_entropy.tier.t3').green())

    event.add('entropic_research:chemical_reactor', [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
        Text.translate('tooltip.beyond_entropy.reactor_hint').gold()
    ])

    event.add([
        'entropic_research:distillation_tower_controller',
        'entropic_research:industrial_steel_casing',
        'entropic_research:fluid_input_port',
        'entropic_research:fluid_output_port',
        'entropic_research:energy_input_port',
        'entropic_research:photoresist_bucket',
        'entropic_research:lubricant_bucket'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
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
        'entropic_research:monocrystal_silicon_boule',
        'entropic_research:silicon_wafer',
        'entropic_research:etched_wafer',
        'entropic_research:logic_die',
        'entropic_research:microprocessor_t4',
        'entropic_research:lithography_mask'
    ], Text.translate('tooltip.beyond_entropy.tier.t4').lightPurple())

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
        'entropic_research:arcane_substrate',
        'entropic_research:arcane_processor_t5',
        'entropic_research:entropic_infusion_matrix',
        'entropic_research:convergence_core_t5'
    ], Text.translate('tooltip.beyond_entropy.tier.t5').darkPurple())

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
        'entropic_research:enriched_actinide_pellet',
        'entropic_research:stabilized_plasma_cell',
        'entropic_research:antimatter_catalyst',
        'entropic_research:singularity_conduit_t6'
    ], Text.translate('tooltip.beyond_entropy.tier.t6').aqua())

    event.add([
        'entropic_research:nanocarbon_lattice',
        'entropic_research:photonic_wafer_t7',
        'entropic_research:nano_processor_t7'
    ], Text.translate('tooltip.beyond_entropy.tier.t7').green())

    event.add([
        'entropic_research:orbital_alloy_t8',
        'entropic_research:cryogenic_quantum_chip',
        'entropic_research:stellar_navigation_core_t8'
    ], Text.translate('tooltip.beyond_entropy.tier.t8').gold())

    event.add([
        'entropic_research:draconic_resonance_coil',
        'entropic_research:chaotic_flux_stabilizer',
        'entropic_research:draconic_singularity_core_t9'
    ], Text.translate('tooltip.beyond_entropy.tier.t9').red())

    event.add([
        'entropic_research:fusion_chamber_controller',
        'entropic_research:fusion_matrix_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t9').red(),
        Text.translate('tooltip.beyond_entropy.multiblock.fusion_chamber').gold()
    ])

    event.add([
        'entropic_research:neutronium_wafer',
        'entropic_research:transfinite_logic_cube',
        'entropic_research:eternal_convergence_matrix_t10'
    ], Text.translate('tooltip.beyond_entropy.tier.t10').lightPurple())

    event.add([
        'entropic_research:extreme_assembler_controller',
        'entropic_research:extreme_assembly_core'
    ], [
        Text.translate('tooltip.beyond_entropy.tier.t10').lightPurple(),
        Text.translate('tooltip.beyond_entropy.multiblock.extreme_assembler').gold()
    ])

    event.add([
        'entropic_research:event_horizon_shard',
        'entropic_research:entropic_inversion_cell',
        'entropic_research:chronos_stabilizer_t11'
    ], Text.translate('tooltip.beyond_entropy.tier.t11').darkPurple())

    event.add([
        'entropic_research:entropy_reverser_controller',
        'entropic_research:entropic_casing',
        'entropic_research:entropic_glass',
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

    // Terres fertiles améliorables pour Botany Pots (T1 -> T9)
    event.add('entropic_research:enriched_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t1').gray(),
        Text.translate('tooltip.beyond_entropy.farmland.t1').gold()
    ])
    event.add('entropic_research:catalytic_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t3').green(),
        Text.translate('tooltip.beyond_entropy.farmland.t3').gold()
    ])
    event.add('entropic_research:arcane_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t5').darkPurple(),
        Text.translate('tooltip.beyond_entropy.farmland.t5').gold()
    ])
    event.add('entropic_research:bioquantum_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t7').aqua(),
        Text.translate('tooltip.beyond_entropy.farmland.t7').gold()
    ])
    event.add('entropic_research:entropic_farmland', [
        Text.translate('tooltip.beyond_entropy.tier.t9').red(),
        Text.translate('tooltip.beyond_entropy.farmland.t9').gold()
    ])

    event.add('entropic_research:electric_heater_port', [
        Text.translate('tooltip.beyond_entropy.tier.t2').aqua(),
        Text.translate('tooltip.beyond_entropy.electric_heater_hint').gold()
    ])
})
