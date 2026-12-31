// Beyond Entropy — Refonte Expert T1 -> T5 (style GTNH : ingénierie croisée, zéro AFK-gating sur les minerais primaires)
// Chaque mod majeur exige les composants et machines signatures des autres mods tout en restant 100 % automatisable.
// DAG vérifié sans cycle :
//   T1 Acier -> Botania (Manasteel/Runes) -> T2 Ars + Powah (Steel Energized) + AE2 de base
//   -> T3 Mekanism (Alloys/Circuits/PRC) + Bees/HNN + Botania (Terra Plate via Ars) + Addons AE2 de base (Crystal Assembler / Reaction Chamber / Flux Accessor)
//   -> T4 Cleanroom + Powah Niotic/Spirited + Mek Elite + Flux Core
//   -> T5 Convergence Chamber + Addons AE2 scaling (Assembler Matrix / Quantum Core) + Flux Controller + Powah Nitro + Mek Ultimate.

ServerEvents.recipes(event => {
    const hasBotania = Platform.isLoaded('botania')
    const hasArs = Platform.isLoaded('ars_nouveau')
    const hasPowah = Platform.isLoaded('powah')
    const hasAE2 = Platform.isLoaded('ae2')
    const hasMek = Platform.isLoaded('mekanism')
    const hasBees = Platform.isLoaded('productivebees')
    const hasHNN = Platform.isLoaded('hostilenetworks')
    const hasExtAE = Platform.isLoaded('extendedae')
    const hasAdvAE = Platform.isLoaded('advanced_ae')
    const hasAppFlux = Platform.isLoaded('appflux')
    const hasMERequester = Platform.isLoaded('merequester')
    const hasFlux = Platform.isLoaded('fluxnetworks')

    // =========================================================================
    // 1. BOTANIA (T1 -> T5) — Métallurgie T1/T2 + Ars Nouveau + Industrie
    // =========================================================================
    if (hasBotania) {
        // Mana Spreader : plaques de bronze + engrenage de cuivre (T1)
        event.remove({ id: 'botania:mana_spreader' })
        event.shaped('botania:mana_spreader', [
            'LLL',
            'BPG',
            'LLL'
        ], {
            L: '#botania:livingwood_logs',
            B: '#c:plates/bronze',
            P: '#botania:petals',
            G: '#c:gears/copper'
        }).id('beyond_entropy:expert/botania_mana_spreader')

        // Mana Pool & Diluted Mana Pool : Livingrock + plaques d'acier du Haut-Fourneau T1
        event.remove({ id: 'botania:mana_pool' })
        event.shaped('botania:mana_pool', [
            'LSL',
            'LLL'
        ], {
            L: 'botania:livingrock',
            S: '#c:plates/steel'
        }).id('beyond_entropy:expert/botania_mana_pool')

        event.remove({ output: 'botania:diluted_pool' })
        event.shaped('botania:diluted_pool', [
            'LSL',
            'LLL'
        ], {
            L: 'botania:livingrock_slab',
            S: '#c:plates/steel'
        }).id('beyond_entropy:expert/botania_diluted_pool')

        // Manasteel : exige de l'Acier (et pas du simple fer) — pas de bypass via bloc !
        event.remove({ id: 'botania:mana_infusion/manasteel' })
        event.custom({
            type: 'botania:mana_infusion',
            input: { tag: 'c:ingots/steel' },
            mana: 4000,
            output: { id: 'botania:manasteel_ingot', count: 1 }
        }).id('beyond_entropy:expert/botania_manasteel_from_steel')

        event.remove({ id: 'botania:mana_infusion/manasteel_block' })
        event.custom({
            type: 'botania:mana_infusion',
            input: { tag: 'c:storage_blocks/steel' },
            mana: 36000,
            output: { id: 'botania:manasteel_block', count: 1 }
        }).id('beyond_entropy:expert/botania_manasteel_block_from_steel')

        // Runic Altar (T2) : exige Bobine de cuivre + Acier + Mana Pearl (ferme aussi la variante runic_altar_alt au diamant)
        event.remove({ id: 'botania:runic_altar' })
        event.remove({ id: 'botania:runic_altar_alt' })
        event.shaped('botania:runic_altar', [
            'SCS',
            'LPL',
            'LLL'
        ], {
            L: 'botania:livingrock',
            S: '#c:plates/steel',
            C: 'entropic_research:copper_coil',
            P: 'botania:mana_pearl'
        }).id('beyond_entropy:expert/botania_runic_altar')
    }

    // =========================================================================
    // 2. ARS NOUVEAU (T2) — Croisé avec Botania + T2 Électrification
    // =========================================================================
    if (hasArs) {
        // Source Jar : bronze + archwood + verre
        event.remove({ id: 'ars_nouveau:source_jar' })
        event.shaped('ars_nouveau:source_jar', [
            'BSB',
            'G G',
            'BSB'
        ], {
            B: '#c:plates/bronze',
            S: 'ars_nouveau:archwood_slab',
            G: '#c:glass_blocks'
        }).id('beyond_entropy:expert/ars_source_jar')

        // Imbuement Chamber : Manasteel + Bobine de cuivre + Plaques d'or
        event.remove({ id: 'ars_nouveau:imbuement_chamber' })
        event.shaped('ars_nouveau:imbuement_chamber', [
            'AGA',
            'MCM',
            'AGA'
        ], {
            A: 'ars_nouveau:archwood_planks',
            G: '#c:plates/gold',
            M: hasBotania ? 'botania:manasteel_ingot' : '#c:plates/steel',
            C: 'entropic_research:copper_coil'
        }).id('beyond_entropy:expert/ars_imbuement_chamber')

        // Arcane Core : Moteur électrique T2 + Mana Diamond + Source Gem Block
        event.remove({ id: 'ars_nouveau:arcane_core' })
        event.shaped('ars_nouveau:arcane_core', [
            'SSS',
            'MGE',
            'SSS'
        ], {
            S: 'ars_nouveau:sourcestone',
            M: 'entropic_research:electric_motor',
            G: 'ars_nouveau:source_gem_block',
            E: hasBotania ? 'botania:mana_diamond' : '#c:gems/diamond'
        }).id('beyond_entropy:expert/ars_arcane_core')

        // Enchanting Apparatus : Circuit logique T2 + Rune de Mana + Plaques d'or
        event.remove({ id: 'ars_nouveau:enchanting_apparatus' })
        event.shaped('ars_nouveau:enchanting_apparatus', [
            'GSG',
            'RBR',
            'GSG'
        ], {
            G: '#c:plates/gold',
            S: 'ars_nouveau:sourcestone',
            R: hasBotania ? 'botania:rune_mana' : 'ars_nouveau:source_gem',
            B: 'entropic_research:basic_circuit'
        }).id('beyond_entropy:expert/ars_enchanting_apparatus')

        // Sourcelinks ancrés sur les plaques d'or T2
        var sourcelinkIds = [
            'ars_nouveau:agronomic_sourcelink',
            'ars_nouveau:volcanic_sourcelink',
            'ars_nouveau:alchemical_sourcelink',
            'ars_nouveau:mycelial_sourcelink',
            'ars_nouveau:vitalic_sourcelink'
        ];
        sourcelinkIds.forEach(id => {
            event.replaceInput({ id: id }, '#c:ingots/gold', '#c:plates/gold')
        })
    }

    // =========================================================================
    // 3. POWAH! (T2 -> T6) — Échelle Energizing Orb entièrement croisée
    // =========================================================================
    if (hasPowah) {
        // Dielectric Casing : Acier + Bobine de cuivre + Dielectric Rods
        event.remove({ id: 'powah:crafting/dielectric_casing' })
        event.shaped('powah:dielectric_casing', [
            'SHS',
            'VCV',
            'SHS'
        ], {
            S: '#c:plates/steel',
            H: 'powah:dielectric_rod_horizontal',
            V: 'powah:dielectric_rod',
            C: 'entropic_research:copper_coil'
        }).id('beyond_entropy:expert/powah_dielectric_casing')

        // Energized Steel (T2) : Acier + Or + Manasteel + Source Gem -> 2x
        event.remove({ id: 'powah:energizing/energized_steel' })
        event.custom({
            type: 'powah:energizing',
            energy: 25000,
            ingredients: [
                { tag: 'c:ingots/steel' },
                { tag: 'c:ingots/gold' },
                hasBotania ? { item: 'botania:manasteel_ingot' } : { tag: 'c:ingots/bronze' },
                hasArs ? { item: 'ars_nouveau:source_gem' } : { tag: 'c:dusts/redstone' }
            ],
            result: { id: 'powah:steel_energized', count: 2 }
        }).id('beyond_entropy:expert/powah_energized_steel')

        // Blazing Crystal (T2-T3) : supprime le bypass blaze_crystal_2 ! Exige Fire Essence Ars + Basic Circuit -> 4x
        event.remove({ id: 'powah:energizing/blazing_crystal' })
        event.remove({ id: 'powah:energizing/blazing_crystal_2' })
        event.custom({
            type: 'powah:energizing',
            energy: 150000,
            ingredients: [
                { item: 'minecraft:blaze_rod' },
                { item: 'powah:steel_energized' },
                { item: hasArs ? 'ars_nouveau:fire_essence' : 'minecraft:blaze_powder' },
                { item: 'entropic_research:basic_circuit' }
            ],
            result: { id: 'powah:crystal_blazing', count: 4 }
        }).id('beyond_entropy:expert/powah_blazing_crystal')

        // Niotic Crystal (T3-T4) : Mana Diamond + Blazing + Mekanism Alloy Reinforced + Polymère -> 2x
        event.remove({ id: 'powah:energizing/niotic_crystal' })
        event.custom({
            type: 'powah:energizing',
            energy: 450000,
            ingredients: [
                hasBotania ? { item: 'botania:mana_diamond' } : { tag: 'c:gems/diamond' },
                { item: 'powah:crystal_blazing' },
                { item: hasMek ? 'mekanism:alloy_reinforced' : 'entropic_research:neural_data_core' },
                { item: 'entropic_research:polymer_sheet' }
            ],
            result: { id: 'powah:crystal_niotic', count: 2 }
        }).id('beyond_entropy:expert/powah_niotic_crystal')

        // Spirited Crystal (T4-T5) : Émeraude + Niotic + Terrasteel + Microprocesseur T4 + Manipulation Essence -> 4x
        event.remove({ id: 'powah:energizing/spirited_crystal' })
        event.custom({
            type: 'powah:energizing',
            energy: 1500000,
            ingredients: [
                { tag: 'c:gems/emerald' },
                { item: 'powah:crystal_niotic' },
                hasBotania ? { item: 'botania:terrasteel_ingot' } : { tag: 'c:storage_blocks/diamond' },
                { item: 'entropic_research:microprocessor_t4' },
                { item: hasArs ? 'ars_nouveau:manipulation_essence' : 'entropic_research:neural_data_core' }
            ],
            result: { id: 'powah:crystal_spirited', count: 4 }
        }).id('beyond_entropy:expert/powah_spirited_crystal')

        // Nitro Crystal (T5-T6) : Nether Star + Spirited + Blazing Block + Arcane Processor T5 + Atomic Alloy + Elementium -> 16x
        event.remove({ id: 'powah:energizing/nitro_crystal' })
        event.custom({
            type: 'powah:energizing',
            energy: 25000000,
            ingredients: [
                { tag: 'c:nether_stars' },
                { item: 'powah:crystal_spirited' },
                { item: 'powah:blazing_crystal_block' },
                { item: 'entropic_research:arcane_processor_t5' },
                { item: hasMek ? 'mekanism:alloy_atomic' : 'entropic_research:entropic_infusion_matrix' },
                { item: hasBotania ? 'botania:elementium_ingot' : 'powah:crystal_spirited' }
            ],
            result: { id: 'powah:crystal_nitro', count: 16 }
        }).id('beyond_entropy:expert/powah_nitro_crystal')

        // Ender Core : Conjuration Essence Ars + Mana Pearl + Hardened Capacitor + Dielectric Casing
        event.remove({ id: 'powah:energizing/ender_core' })
        event.custom({
            type: 'powah:energizing',
            energy: 120000,
            ingredients: [
                { item: 'minecraft:ender_eye' },
                { item: 'powah:dielectric_casing' },
                { item: 'powah:capacitor_hardened' },
                { item: hasArs ? 'ars_nouveau:conjuration_essence' : 'minecraft:ender_pearl' },
                { item: hasBotania ? 'botania:mana_pearl' : 'minecraft:ender_pearl' }
            ],
            result: { id: 'powah:ender_core', count: 2 }
        }).id('beyond_entropy:expert/powah_ender_core')
    }

    // =========================================================================
    // 4. APPLIED ENERGISTICS 2 (T2 -> T5) — Autocrafting T2 + Scaling Expert
    // =========================================================================
    if (hasAE2) {
        // ME Controller : Acier + Sky Stone + Energized Steel + Circuit T2 + Source Gem Block + Engineering Processor
        event.remove({ output: 'ae2:controller' })
        event.shaped('ae2:controller', [
            'SBS',
            'EPE',
            'KAK'
        ], {
            S: '#c:plates/steel',
            K: 'ae2:smooth_sky_stone_block',
            B: 'entropic_research:basic_circuit',
            E: hasPowah ? 'powah:steel_energized' : 'ae2:fluix_crystal',
            P: 'ae2:engineering_processor',
            A: hasArs ? 'ars_nouveau:source_gem_block' : 'ae2:fluix_block'
        }).id('beyond_entropy:expert/ae2_controller')

        // Pattern Provider (accessible T2, mais vrai assemblage d'ingénierie)
        event.remove({ id: 'ae2:network/blocks/pattern_providers_interface' })
        event.shaped('ae2:pattern_provider', [
            'SBS',
            'ACF',
            'SPS'
        ], {
            S: '#c:plates/steel',
            B: 'entropic_research:basic_circuit',
            A: 'ae2:annihilation_core',
            C: 'minecraft:crafting_table',
            F: 'ae2:formation_core',
            P: hasPowah ? 'powah:capacitor_basic_large' : 'entropic_research:copper_coil'
        }).id('beyond_entropy:expert/ae2_pattern_provider')

        // Molecular Assembler : Piston industriel T2 + Plaques d'acier + Quartz Glass
        event.remove({ id: 'ae2:network/crafting/molecular_assembler' })
        event.shaped('ae2:molecular_assembler', [
            'SGS',
            'ACF',
            'SMS'
        ], {
            S: '#c:plates/steel',
            G: 'ae2:quartz_glass',
            A: 'ae2:annihilation_core',
            C: 'minecraft:crafting_table',
            F: 'ae2:formation_core',
            M: 'entropic_research:industrial_piston'
        }).id('beyond_entropy:expert/ae2_molecular_assembler')

        // Crafting Unit : Acier + Basic Circuit + Energized Steel + Processeurs
        event.remove({ id: 'ae2:network/crafting/cpu_crafting_unit' })
        event.shaped('ae2:crafting_unit', [
            'SCS',
            'BLB',
            'SES'
        ], {
            S: '#c:plates/steel',
            C: 'ae2:calculation_processor',
            B: 'entropic_research:basic_circuit',
            L: 'ae2:logic_processor',
            E: hasPowah ? 'powah:steel_energized' : 'ae2:fluix_glass_cable'
        }).id('beyond_entropy:expert/ae2_crafting_unit')

        // Cellules de stockage échelonnées : 16k (T3), 64k (T4), 256k (T5)
        event.remove({ id: 'ae2:network/cells/item_storage_components_cell_16k_part' })
        event.shaped('ae2:cell_component_16k', [
            'PBP',
            'CGC',
            'PCP'
        ], {
            P: 'entropic_research:polymer_sheet',
            B: hasPowah ? 'powah:crystal_blazing' : 'minecraft:glowstone_dust',
            C: 'ae2:cell_component_4k',
            G: 'ae2:calculation_processor'
        }).id('beyond_entropy:expert/ae2_cell_16k')

        event.remove({ id: 'ae2:network/cells/item_storage_components_cell_64k_part' })
        event.shaped('ae2:cell_component_64k', [
            'MNM',
            'CGC',
            'MCM'
        ], {
            M: 'entropic_research:microprocessor_t4',
            N: hasPowah ? 'powah:crystal_niotic' : 'minecraft:glowstone_dust',
            C: 'ae2:cell_component_16k',
            G: 'ae2:engineering_processor'
        }).id('beyond_entropy:expert/ae2_cell_64k')

        event.remove({ id: 'ae2:network/cells/item_storage_components_cell_256k_part' })
        event.shaped('ae2:cell_component_256k', [
            'ASA',
            'CGC',
            'ACA'
        ], {
            A: 'entropic_research:arcane_processor_t5',
            S: hasPowah ? 'powah:crystal_spirited' : 'ae2:sky_dust',
            C: 'ae2:cell_component_64k',
            G: 'entropic_research:entropic_infusion_matrix'
        }).id('beyond_entropy:expert/ae2_cell_256k')

        // Quantum Ring & Link Chamber (T5 — pas de téléportation ME gratuite en early !)
        event.remove({ id: 'ae2:network/blocks/quantum_ring' })
        event.shaped('ae2:quantum_ring', [
            'EAE',
            'PMP',
            'EAE'
        ], {
            E: hasBotania ? 'botania:elementium_ingot' : '#c:plates/steel',
            A: hasMek ? 'mekanism:alloy_atomic' : 'ae2:logic_processor',
            P: 'entropic_research:arcane_processor_t5',
            M: 'ae2:dense_energy_cell'
        }).id('beyond_entropy:expert/ae2_quantum_ring')

        event.remove({ id: 'ae2:network/blocks/quantum_link' })
        event.shaped('ae2:quantum_link', [
            'GEG',
            'ECE',
            'GEG'
        ], {
            G: 'ae2:quartz_glass',
            E: 'ae2:fluix_pearl',
            C: hasPowah ? 'powah:ender_core' : 'entropic_research:entropic_infusion_matrix'
        }).id('beyond_entropy:expert/ae2_quantum_link')
    }

    // =========================================================================
    // 5. MEKANISM (T3 -> T5) — Refonte complète des Alliages, Circuits & Machines clés
    // =========================================================================
    if (hasMek) {
        // Metallurgic Infuser : Acier + Moteur T2 + Circuit T2 + Energized Steel + Osmium
        event.remove({ id: 'mekanism:metallurgic_infuser' })
        event.shaped('mekanism:metallurgic_infuser', [
            'SFS',
            'EOE',
            'SBS'
        ], {
            S: '#c:plates/steel',
            F: 'minecraft:blast_furnace',
            E: hasPowah ? 'powah:steel_energized' : '#c:ingots/steel',
            O: '#c:ingots/osmium',
            B: 'entropic_research:basic_circuit'
        }).id('beyond_entropy:expert/mek_metallurgic_infuser')

        // Steel Casing : Acier + Polymère T3 + Dielectric Casing + Manasteel + Osmium
        event.remove({ id: 'mekanism:steel_casing' })
        event.shaped('mekanism:steel_casing', [
            'SPS',
            'MDM',
            'SOS'
        ], {
            S: '#c:plates/steel',
            P: 'entropic_research:polymer_sheet',
            M: hasBotania ? 'botania:manasteel_ingot' : '#c:ingots/osmium',
            D: hasPowah ? 'powah:dielectric_casing' : 'entropic_research:industrial_steel_casing',
            O: '#c:ingots/osmium'
        }).id('beyond_entropy:expert/mek_steel_casing')

        // Infused Alloy : exige Energized Steel (Powah) + 20mB Redstone !
        event.remove({ id: 'mekanism:metallurgic_infusing/alloy/infused' })
        event.custom({
            type: 'mekanism:metallurgic_infusing',
            chemical_input: { amount: 20, tag: 'mekanism:redstone' },
            item_input: hasPowah ? { count: 1, item: 'powah:steel_energized' } : { count: 1, tag: 'c:ingots/steel' },
            output: { count: 1, id: 'mekanism:alloy_infused' },
            per_tick_usage: false
        }).id('beyond_entropy:expert/mek_alloy_infused')

        // Basic Control Circuit : exige Basic Circuit d'Entropic Research + Redstone !
        event.remove({ id: 'mekanism:control_circuit/basic' })
        event.custom({
            type: 'mekanism:metallurgic_infusing',
            chemical_input: { amount: 40, tag: 'mekanism:redstone' },
            item_input: { count: 1, item: 'entropic_research:basic_circuit' },
            output: { count: 1, id: 'mekanism:basic_control_circuit' },
            per_tick_usage: false
        }).id('beyond_entropy:expert/mek_circuit_basic')

        // Supprime les raccourcis d'infusion directe de circuits (pour forcer la vraie pyramide de composants)
        event.remove({ id: 'mekanism:control_circuit/infused_advanced' })
        event.remove({ id: 'mekanism:control_circuit/infused_elite' })
        event.remove({ id: 'mekanism:control_circuit/infused_ultimate' })

        // Advanced Control Circuit (T3) : Polymère + Alloy Infused + Hardened Capacitor + Basic Circuit
        event.remove({ id: 'mekanism:control_circuit/advanced' })
        event.shaped('mekanism:advanced_control_circuit', [
            'PAP',
            'CBC',
            'PAP'
        ], {
            P: 'entropic_research:polymer_sheet',
            A: 'mekanism:alloy_infused',
            C: hasPowah ? 'powah:capacitor_hardened' : 'entropic_research:copper_coil',
            B: 'mekanism:basic_control_circuit'
        }).id('beyond_entropy:expert/mek_circuit_advanced')

        // Elite Control Circuit (T4) : Microprocesseur T4 + Alloy Reinforced + Niotic + Advanced Circuit
        event.remove({ id: 'mekanism:control_circuit/elite' })
        event.shaped('mekanism:elite_control_circuit', [
            'MRM',
            'NAN',
            'MRM'
        ], {
            M: 'entropic_research:microprocessor_t4',
            R: 'mekanism:alloy_reinforced',
            N: hasPowah ? 'powah:crystal_niotic' : 'entropic_research:logic_die',
            A: 'mekanism:advanced_control_circuit'
        }).id('beyond_entropy:expert/mek_circuit_elite')

        // Ultimate Control Circuit (T5) : Arcane Processor T5 + Atomic Alloy + Spirited + Terrasteel + Elite Circuit
        event.remove({ id: 'mekanism:control_circuit/ultimate' })
        event.shaped('mekanism:ultimate_control_circuit', [
            'ATA',
            'EPS',
            'ATA'
        ], {
            A: 'mekanism:alloy_atomic',
            T: hasBotania ? 'botania:terrasteel_ingot' : 'entropic_research:arcane_substrate',
            P: 'entropic_research:arcane_processor_t5',
            S: hasPowah ? 'powah:crystal_spirited' : 'entropic_research:arcane_substrate',
            E: 'mekanism:elite_control_circuit'
        }).id('beyond_entropy:expert/mek_circuit_ultimate')

        // Pressurized Reaction Chamber (PRC — porte HDPE) : Réacteur chimique ER + Pompe de précision T3 + Steel Casing + Advanced Circuit
        event.remove({ id: 'mekanism:pressurized_reaction_chamber' })
        event.shaped('mekanism:pressurized_reaction_chamber', [
            'PAP',
            'RCE',
            'TDT'
        ], {
            P: 'entropic_research:polymer_sheet',
            A: 'mekanism:alloy_infused',
            R: 'entropic_research:chemical_reactor',
            C: 'mekanism:steel_casing',
            E: 'mekanism:enrichment_chamber',
            T: 'entropic_research:precision_pump',
            D: 'mekanism:advanced_control_circuit'
        }).id('beyond_entropy:expert/mek_prc')

        // Digital Miner (T5 — confort massif de minage sur Nether/End/Ad Astra une fois mérité)
        event.remove({ id: 'mekanism:digital_miner' })
        event.shaped('mekanism:digital_miner', [
            'ATA',
            'LRL',
            'MCM'
        ], {
            A: 'mekanism:alloy_atomic',
            T: 'mekanism:teleportation_core',
            L: 'mekanism:logistical_sorter',
            R: 'mekanism:robit',
            M: 'entropic_research:microprocessor_t4',
            C: hasPowah ? 'powah:crystal_spirited' : 'mekanism:elite_control_circuit'
        }).id('beyond_entropy:expert/mek_digital_miner')

        // Mekanism Generators early (T2-T3) : empêche Wind / Solar / Gas-Burning de rendre obsolètes Vapeur ER & Powah
        if (Platform.isLoaded('mekanismgenerators')) {
            event.remove({ id: 'mekanismgenerators:generator/heat' })
            event.shaped('mekanismgenerators:heat_generator', [
                'SSS',
                'BFB',
                'CRC'
            ], {
                S: '#c:plates/steel',
                B: '#c:plates/bronze',
                F: 'entropic_research:solid_generator',
                C: 'entropic_research:copper_coil',
                R: '#c:ingots/osmium'
            }).id('beyond_entropy:expert/mek_heat_generator')

            event.remove({ id: 'mekanismgenerators:generator/solar' })
            event.shaped('mekanismgenerators:solar_generator', [
                'PPP',
                'ABA',
                'SCS'
            ], {
                P: 'mekanismgenerators:solar_panel',
                A: 'mekanism:alloy_infused',
                B: 'entropic_research:basic_circuit',
                S: '#c:plates/steel',
                C: 'entropic_research:copper_coil'
            }).id('beyond_entropy:expert/mek_solar_generator')

            event.remove({ id: 'mekanismgenerators:generator/wind' })
            event.shaped('mekanismgenerators:wind_generator', [
                ' S ',
                'SMS',
                'ABA'
            ], {
                S: '#c:plates/steel',
                M: 'entropic_research:electric_motor',
                A: 'mekanism:alloy_infused',
                B: 'mekanism:basic_control_circuit'
            }).id('beyond_entropy:expert/mek_wind_generator')

            event.remove({ id: 'mekanismgenerators:generator/gas_burning' })
            event.shaped('mekanismgenerators:gas_burning_generator', [
                'PAP',
                'ECE',
                'PBP'
            ], {
                P: 'entropic_research:polymer_sheet',
                A: 'mekanism:alloy_infused',
                E: 'mekanism:electrolytic_core',
                C: 'mekanism:steel_casing',
                B: 'mekanism:advanced_control_circuit'
            }).id('beyond_entropy:expert/mek_gas_burning_generator')
        }
    }

    // =========================================================================
    // 6. BOTANIA MID-GAME (T3 -> T5) — Terra Plate via Ars + Terrasteel croisé + Gaia
    // =========================================================================
    if (hasBotania && hasArs) {
        // Terrestrial Agglomeration Plate : craftée dans l'Enchanting Apparatus d'Ars Nouveau !
        event.remove({ id: 'botania:terra_plate' })
        event.custom({
            type: 'ars_nouveau:enchanting_apparatus',
            keepNbtOfReagent: false,
            reagent: { item: hasPowah ? 'powah:dielectric_casing' : 'entropic_research:industrial_steel_casing' },
            pedestalItems: [
                { item: 'botania:rune_water' },
                { item: 'botania:rune_fire' },
                { item: 'botania:rune_earth' },
                { item: 'botania:rune_air' },
                { item: 'botania:rune_mana' },
                { item: 'entropic_research:polymer_sheet' },
                { item: hasMek ? 'mekanism:alloy_infused' : 'entropic_research:basic_circuit' },
                { item: 'minecraft:lapis_block' }
            ],
            result: { id: 'botania:terra_plate', count: 1 },
            sourceCost: 2000
        }).id('beyond_entropy:expert/botania_terra_plate_apparatus')

        // Terrasteel : Manasteel + Mana Pearl + Mana Diamond + Energized Steel + Source Gem + Polymer Pellet
        event.remove({ id: 'botania:terra_plate/terrasteel_ingot' })
        event.custom({
            type: 'botania:terra_plate',
            ingredients: [
                { item: 'botania:manasteel_ingot' },
                { item: 'botania:mana_pearl' },
                { item: 'botania:mana_diamond' },
                hasPowah ? { item: 'powah:steel_energized' } : { tag: 'c:ingots/steel' },
                { item: 'ars_nouveau:source_gem' },
                { item: 'entropic_research:polymer_pellet' }
            ],
            mana: 500000,
            result: { id: 'botania:terrasteel_ingot', count: 1 }
        }).id('beyond_entropy:expert/botania_terrasteel_expert')

        // Elven Gateway Core (Alfheim Portal) : Terrasteel + Neural Data Core + Conjuration Essence
        event.remove({ id: 'botania:alfheim_portal' })
        event.shaped('botania:alfheim_portal', [
            'LTL',
            'NCN',
            'LTL'
        ], {
            L: 'botania:glimmering_livingwood_log',
            T: 'botania:terrasteel_ingot',
            N: 'entropic_research:neural_data_core',
            C: 'ars_nouveau:conjuration_essence'
        }).id('beyond_entropy:expert/botania_alfheim_portal')

        // Gaia Spirit Ingot : dans l'Enchanting Apparatus (Terrasteel + 4 Life Essence + 2 Arcane Substrate + 2 Spirited)
        event.remove({ id: 'botania:gaia_ingot' })
        event.custom({
            type: 'ars_nouveau:enchanting_apparatus',
            keepNbtOfReagent: false,
            reagent: { item: 'botania:terrasteel_ingot' },
            pedestalItems: [
                { item: 'botania:life_essence' },
                { item: 'botania:life_essence' },
                { item: 'botania:life_essence' },
                { item: 'botania:life_essence' },
                { item: 'entropic_research:arcane_substrate' },
                { item: 'entropic_research:arcane_substrate' },
                { item: hasPowah ? 'powah:crystal_spirited' : 'botania:elementium_ingot' },
                { item: hasPowah ? 'powah:crystal_spirited' : 'botania:elementium_ingot' }
            ],
            result: { id: 'botania:gaia_ingot', count: 1 },
            sourceCost: 5000
        }).id('beyond_entropy:expert/botania_gaia_ingot_apparatus')
    }

    // =========================================================================
    // 7. PRODUCTIVE BEES (ADN T3-T4) & HNN (SIMULATION T3-T4) — Rapides & Obligatoires
    // =========================================================================
    if (hasBees) {
        event.remove({ output: 'productivebees:powered_centrifuge' })
        event.shaped('productivebees:powered_centrifuge', [
            'PMP',
            'SCS',
            'PBP'
        ], {
            P: 'entropic_research:polymer_sheet',
            M: 'entropic_research:precision_pump',
            S: '#c:plates/steel',
            C: 'productivebees:centrifuge',
            B: hasMek ? 'mekanism:basic_control_circuit' : 'entropic_research:basic_circuit'
        }).id('beyond_entropy:expert/bees_powered_centrifuge')

        event.remove({ output: 'productivebees:heated_centrifuge' })
        event.shaped('productivebees:heated_centrifuge', [
            'BMB',
            'ECE',
            'BMB'
        ], {
            B: hasPowah ? 'powah:crystal_blazing' : 'minecraft:blaze_rod',
            M: 'entropic_research:microprocessor_t4',
            E: hasMek ? 'mekanism:elite_control_circuit' : 'entropic_research:neural_data_core',
            C: 'productivebees:powered_centrifuge'
        }).id('beyond_entropy:expert/bees_heated_centrifuge')
    }

    if (hasHNN) {
        event.remove({ output: 'hostilenetworks:sim_chamber' })
        event.shaped('hostilenetworks:sim_chamber', [
            'PCP',
            'NMN',
            'PBP'
        ], {
            P: 'entropic_research:polymer_sheet',
            C: hasAE2 ? 'ae2:calculation_processor' : 'entropic_research:basic_circuit',
            N: 'entropic_research:neural_data_core',
            M: hasMek ? 'mekanism:steel_casing' : 'entropic_research:industrial_steel_casing',
            B: hasPowah ? 'powah:capacitor_blazing' : 'entropic_research:copper_coil'
        }).id('beyond_entropy:expert/hnn_sim_chamber')

        event.remove({ output: 'hostilenetworks:loot_fabricator' })
        event.shaped('hostilenetworks:loot_fabricator', [
            'PEP',
            'NMN',
            'PBP'
        ], {
            P: 'entropic_research:polymer_sheet',
            E: hasAE2 ? 'ae2:engineering_processor' : 'entropic_research:basic_circuit',
            N: 'entropic_research:neural_data_core',
            M: hasMek ? 'mekanism:steel_casing' : 'entropic_research:industrial_steel_casing',
            B: hasPowah ? 'powah:ender_core' : 'minecraft:ender_eye'
        }).id('beyond_entropy:expert/hnn_loot_fabricator')

        // Data Center (25 simulations simultanées — scaling massif T4 pour ne jamais attendre !)
        event.remove({ output: 'hostilenetworks:data_center' })
        event.shaped('hostilenetworks:data_center', [
            'MEM',
            'SCS',
            'MNM'
        ], {
            M: 'entropic_research:microprocessor_t4',
            E: hasMek ? 'mekanism:elite_control_circuit' : 'entropic_research:neural_data_core',
            S: 'hostilenetworks:sim_chamber',
            C: hasAE2 ? 'ae2:controller' : 'entropic_research:industrial_steel_casing',
            N: hasPowah ? 'powah:crystal_niotic' : 'entropic_research:neural_data_core'
        }).id('beyond_entropy:expert/hnn_data_center')

        // Accordement Skyblock des Data Models du Nether (le Nether est scellé dans Beyond Entropy)
        // Permet d'obtenir des modèles Basic (data=6) prêts pour la Simulation Chamber dès le T3
        // afin de produire Nether Predictions, Blaze Rods, Larmes de Ghast, Crânes Wither et Nether Stars.
        var netherModels = [
            ['blaze', 'hostilenetworks:blaze', { item: 'minecraft:blaze_rod' }, { item: 'minecraft:netherrack' }],
            ['wither_skeleton', 'hostilenetworks:wither_skeleton', { item: 'minecraft:coal_block' }, { item: 'minecraft:soul_sand' }],
            ['ghast', 'hostilenetworks:ghast', { item: 'minecraft:ghast_tear' }, { item: 'minecraft:gunpowder' }],
            ['magma_cube', 'hostilenetworks:magma_cube', { item: 'minecraft:magma_cream' }, { item: 'minecraft:magma_block' }],
            ['zombified_piglin', 'hostilenetworks:zombified_piglin', { tag: 'c:ingots/gold' }, { item: 'minecraft:rotten_flesh' }],
            ['hoglin', 'hostilenetworks:hoglin', { item: 'minecraft:crimson_fungus' }, { item: 'minecraft:porkchop' }]
        ];
        netherModels.forEach(function (entry) {
            event.custom({
                type: 'minecraft:crafting_shaped',
                pattern: [
                    'ABA',
                    'NMN',
                    'ABA'
                ],
                key: {
                    A: entry[2],
                    B: entry[3],
                    N: { item: 'entropic_research:neural_data_core' },
                    M: { item: 'hostilenetworks:blank_data_model' }
                },
                result: {
                    id: 'hostilenetworks:data_model',
                    count: 1,
                    components: {
                        'hostilenetworks:data_model': entry[1],
                        'hostilenetworks:data': 6
                    }
                }
            }).id('beyond_entropy:skyblock/hnn_' + entry[0] + '_model')
        })

        // Wither Data Model (Basic, data=6) après un 1er kill légitime du Wither (invoqué en Overworld)
        event.custom({
            type: 'minecraft:crafting_shaped',
            pattern: [
                'SNS',
                'WMW',
                'SRS'
            ],
            key: {
                S: { item: 'minecraft:soul_sand' },
                N: { item: 'minecraft:nether_star' },
                W: { item: 'minecraft:wither_skeleton_skull' },
                M: { item: 'hostilenetworks:blank_data_model' },
                R: { item: 'entropic_research:neural_data_core' }
            },
            result: {
                id: 'hostilenetworks:data_model',
                count: 1,
                components: {
                    'hostilenetworks:data_model': 'hostilenetworks:wither',
                    'hostilenetworks:data': 6
                }
            }
        }).id('beyond_entropy:skyblock/hnn_wither_model')

        // Accordement alternatif des Data Models boss (Gaia Guardian & Chaos Guardian)
        // Permet d'obtenir un modèle Basic (data=6) après un premier kill légitime,
        // sans avoir à clic-droit un boss volant en plein combat.
        if (hasBotania) {
            event.custom({
                type: 'minecraft:crafting_shaped',
                pattern: [
                    'LNL',
                    'TMT',
                    'LPL'
                ],
                key: {
                    L: { item: 'botania:life_essence' },
                    N: { item: 'entropic_research:neural_data_core' },
                    T: { item: 'botania:terrasteel_ingot' },
                    M: { item: 'hostilenetworks:blank_data_model' },
                    P: { item: 'botania:pixie_dust' }
                },
                result: {
                    id: 'hostilenetworks:data_model',
                    count: 1,
                    components: {
                        'hostilenetworks:data_model': 'hostilenetworks:botania/gaia_guardian',
                        'hostilenetworks:data': 6
                    }
                }
            }).id('beyond_entropy:expert/hnn_gaia_guardian_model')
        }

        if (Platform.isLoaded('draconicevolution')) {
            event.custom({
                type: 'minecraft:crafting_shaped',
                pattern: [
                    'ACA',
                    'NMN',
                    'AHA'
                ],
                key: {
                    A: { item: 'draconicevolution:awakened_draconium_ingot' },
                    C: { item: 'draconicevolution:chaos_shard' },
                    N: { item: 'entropic_research:neural_data_core' },
                    M: { item: 'hostilenetworks:blank_data_model' },
                    H: { item: 'draconicevolution:dragon_heart' }
                },
                result: {
                    id: 'hostilenetworks:data_model',
                    count: 1,
                    components: {
                        'hostilenetworks:data_model': 'hostilenetworks:draconicevolution/chaos_guardian',
                        'hostilenetworks:data': 6
                    }
                }
            }).id('beyond_entropy:expert/hnn_chaos_guardian_model')
        }
    }

    // =========================================================================
    // 8. T4 MICROPROCESSEUR & T5 ADDONS AE2 + FLUX NETWORKS
    // =========================================================================
    // Microprocesseur T4 en Salle blanche (2 slots items + fluide) : Logic Die x2 + Powah Niotic Crystal x1 + Photoresist -> 2x
    if (hasPowah) {
        event.remove({ id: 'entropic_research:cleanroom/microprocessor_t4' })
        event.custom({
            type: 'entropic_research:cleanroom_fabrication',
            duration: 180,
            energy_per_tick: 512,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 250 },
            inputs: [
                { ingredient: { item: 'entropic_research:logic_die' }, count: 2 },
                { ingredient: { item: 'powah:crystal_niotic' }, count: 1 }
            ],
            outputs: [
                { item: { id: 'entropic_research:microprocessor_t4', count: 2 } }
            ]
        }).id('beyond_entropy:expert/cleanroom_microprocessor_t4')
    }

    // Flux Networks (T4 -> T5) : Flux Core dès T4 via Powah Energizing, Flux Controller verrouillé T5 (plus de wireless infini gratuit en T1 !)
    if (hasFlux && hasPowah) {
        event.remove({ output: 'fluxnetworks:flux_core' })
        event.custom({
            type: 'powah:energizing',
            energy: 600000,
            ingredients: [
                { item: 'fluxnetworks:flux_dust' },
                { item: 'powah:ender_core' },
                { item: 'entropic_research:microprocessor_t4' },
                { item: hasMek ? 'mekanism:alloy_reinforced' : 'entropic_research:polymer_sheet' },
                { item: hasHNN ? 'hostilenetworks:nether_prediction' : 'minecraft:ender_eye' }
            ],
            result: { id: 'fluxnetworks:flux_core', count: 4 }
        }).id('beyond_entropy:expert/flux_core_energizing')

        event.remove({ output: 'fluxnetworks:flux_controller' })
        event.shaped('fluxnetworks:flux_controller', [
            'BCB',
            'ASA',
            'BBB'
        ], {
            B: 'fluxnetworks:flux_block',
            C: 'fluxnetworks:flux_core',
            A: 'entropic_research:arcane_processor_t5',
            S: 'powah:crystal_spirited'
        }).id('beyond_entropy:expert/flux_controller')
    }

    // ExtendedAE : Machine Frame & Crystal Assembler dès T3 (cohérent avec les quêtes T3 032B/032C) ;
    // l'Assembler Matrix (méga-crafter) reste verrouillé en T5.
    if (hasExtAE && hasAE2) {
        event.remove({ id: 'extendedae:machine_frame' })
        event.remove({ id: 'extendedae:machine_frame_mirror' })
        event.shaped('extendedae:machine_frame', [
            'PEP',
            'NFN',
            'PCP'
        ], {
            P: 'entropic_research:polymer_sheet',
            E: 'ae2:engineering_processor',
            N: 'entropic_research:neural_data_core',
            F: 'ae2:fluix_block',
            C: hasMek ? 'mekanism:advanced_control_circuit' : 'entropic_research:basic_circuit'
        }).id('beyond_entropy:expert/extendedae_machine_frame')

        event.remove({ id: 'extendedae:crystal_assembler' })
        event.shaped('extendedae:crystal_assembler', [
            'GNG',
            'SMS',
            'SCS'
        ], {
            G: 'ae2:quartz_glass',
            N: 'entropic_research:neural_data_core',
            M: 'extendedae:machine_frame',
            S: '#c:plates/steel',
            C: 'ae2:fluix_smart_cable'
        }).id('beyond_entropy:expert/extendedae_crystal_assembler')

        event.remove({ id: 'extendedae:assembler_matrix_frame' })
        event.shaped('4x extendedae:assembler_matrix_frame', [
            'LQL',
            'AMA',
            'LQL'
        ], {
            L: '#c:gems/lapis',
            Q: 'ae2:quartz_glass',
            A: 'entropic_research:arcane_processor_t5',
            M: 'extendedae:machine_frame'
        }).id('beyond_entropy:expert/extendedae_assembler_matrix_frame')
    }

    // AdvancedAE : Reaction Chamber dès T3 (Chemical Reactor + Neural Data Core, cohérent avec quête T3 032C) ;
    // Quantum Alloy & Quantum Core restent en T5 (croisé Mek + Botania + HNN + ER T5).
    if (hasAdvAE && hasAE2) {
        event.remove({ output: 'advanced_ae:reaction_chamber' })
        event.shaped('advanced_ae:reaction_chamber', [
            'NPN',
            'RCM',
            'SBS'
        ], {
            N: 'entropic_research:neural_data_core',
            P: 'entropic_research:polymer_sheet',
            R: 'entropic_research:chemical_reactor',
            C: 'ae2:condenser',
            M: hasExtAE ? 'extendedae:machine_frame' : 'ae2:controller',
            S: '#c:plates/steel',
            B: hasPowah ? 'powah:crystal_blazing' : 'ae2:fluix_block'
        }).id('beyond_entropy:expert/advanced_ae_reaction_chamber')

        // Quantum Alloy : exige Atomic Alloy + Terrasteel + Shattered Singularity + AE2 Singularity
        event.remove({ type: 'advanced_ae:reaction', output: 'advanced_ae:quantum_alloy' })
        event.custom({
            type: 'advanced_ae:reaction',
            input_energy: 500000,
            input_fluid: {
                amount: 1000,
                ingredient: { fluid: 'advanced_ae:quantum_infusion_source' }
            },
            input_items: [
                { amount: 4, ingredient: hasMek ? { item: 'mekanism:alloy_atomic' } : { tag: 'c:ingots/netherite' } },
                { amount: 4, ingredient: { item: 'advanced_ae:shattered_singularity' } },
                { amount: 4, ingredient: { item: 'ae2:singularity' } },
                { amount: 2, ingredient: { item: hasBotania ? 'botania:terrasteel_ingot' : 'entropic_research:arcane_substrate' } }
            ],
            output: { '#': 2, '#t': 'ae2:i', id: 'advanced_ae:quantum_alloy' }
        }).id('beyond_entropy:expert/advanced_ae_quantum_alloy')

        // Quantum Core : Quantum Alloy + Convergence Core T5 + Gaia Ingot + End Prediction HNN + Infusion Matrix
        event.remove({ output: 'advanced_ae:quantum_core' })
        event.shaped('advanced_ae:quantum_core', [
            'AGA',
            'QCM',
            'AEA'
        ], {
            A: 'advanced_ae:quantum_alloy',
            G: hasBotania ? 'botania:gaia_ingot' : 'entropic_research:arcane_processor_t5',
            Q: 'advanced_ae:quantum_processor',
            C: 'entropic_research:convergence_core_t5',
            M: 'entropic_research:entropic_infusion_matrix',
            E: hasHNN ? 'hostilenetworks:end_prediction' : 'ae2:singularity'
        }).id('beyond_entropy:expert/advanced_ae_quantum_core')
    }

    // Applied Flux : Flux Accessor dès T3 (Neural Data Core + Polymer Sheet, cohérent avec quête T3 032C)
    if (hasAppFlux && hasAE2) {
        event.remove({ output: 'appflux:flux_accessor' })
        event.shaped('appflux:flux_accessor', [
            'NPN',
            'CEC',
            'NPN'
        ], {
            N: 'entropic_research:neural_data_core',
            P: 'entropic_research:polymer_sheet',
            C: 'appflux:charged_redstone',
            E: 'ae2:energy_acceptor'
        }).id('beyond_entropy:expert/appflux_flux_accessor')
    }

    // ME Requester : maintien automatique de stocks AE2 dès T3 (Polymer Sheet + Neural Data Core + Crafting Co-Processing Unit)
    if (hasMERequester && hasAE2) {
        event.remove({ output: 'merequester:requester' })
        event.shaped('merequester:requester', [
            'PIP',
            'AEA',
            'NSN'
        ], {
            P: 'entropic_research:polymer_sheet',
            I: '#ae2:interface',
            A: 'ae2:crafting_accelerator',
            E: 'ae2:engineering_processor',
            N: 'entropic_research:neural_data_core',
            S: hasArs ? 'ars_nouveau:source_gem' : '#c:plates/steel'
        }).id('beyond_entropy:expert/merequester_requester')
    }

    // ME Crafting Tree Analyzer : arbre interactif de dépendances d'autocrafting AE2 dès T3
    if (hasAE2) {
        event.remove({ id: 'entropic_research:crafting/me_crafting_tree_analyzer' })
        event.shaped('entropic_research:me_crafting_tree_analyzer', [
            'PMP',
            'CNE',
            'PFP'
        ], {
            P: 'entropic_research:polymer_sheet',
            M: 'ae2:crafting_monitor',
            C: 'ae2:calculation_processor',
            N: 'entropic_research:neural_data_core',
            E: 'ae2:engineering_processor',
            F: 'ae2:fluix_smart_cable'
        }).id('beyond_entropy:expert/me_crafting_tree_analyzer')
    }

    console.info('[Beyond Entropy] Expert T1 -> T5 cross-mod engineering overhaul applied.')
})
