// Beyond Entropy — Gates & intégrations T0-T1 (MOD-04 / EARLY-09)
// Chaque intégration est protégée par Platform.isLoaded(...) pour pouvoir tester le pack
// même avec un sous-ensemble de mods pendant le développement.
// Les intégrations T2 (AE2 & Powah) se trouvent dans 02_t2_ae2_powah.js.

ServerEvents.recipes(event => {
    // --- Pipez (T1) : aligne les tuyaux sur le bronze et les plaques d'Entropic Research ---
    if (Platform.isLoaded('pipez')) {
        event.replaceInput({ mod: 'pipez' }, 'minecraft:iron_ingot', '#c:plates/bronze')
        console.info('[Beyond Entropy] Pipez T1 gate applied.')
    }

    // --- Ad Astra (T1 -> T2) : empêche l'Etrionic Blast Furnace de produire de l'acier avant le Haut-Fourneau 3x3x3 T1 ---
    if (Platform.isLoaded('ad_astra')) {
        event.remove({ output: 'ad_astra:etrionic_blast_furnace' })
        event.shaped('ad_astra:etrionic_blast_furnace', [
            'SSS',
            'CBC',
            'SRS'
        ], {
            S: '#c:plates/steel',
            C: 'entropic_research:copper_coil',
            B: 'minecraft:blast_furnace',
            R: 'minecraft:redstone_block'
        }).id('beyond_entropy:t1/ad_astra_etrionic_blast_furnace_gate')

        // Aligne aussi le Coal Generator Ad Astra sur les plaques de bronze/acier T1
        event.remove({ output: 'ad_astra:coal_generator' })
        event.shaped('ad_astra:coal_generator', [
            'BBB',
            'SFS',
            'SRS'
        ], {
            B: '#c:plates/bronze',
            S: '#c:plates/steel',
            F: 'entropic_research:solid_generator',
            R: 'minecraft:redstone'
        }).id('beyond_entropy:t1/ad_astra_coal_generator_gate')

        // Empêche le Compressor Ad Astra de contourner la Presse mécanique ER en T0/T1
        // (ad_astra:water_pump exige déjà du Desh T8 par défaut et reste donc verrouillé)
        event.remove({ output: 'ad_astra:compressor' })
        event.shaped('ad_astra:compressor', [
            'SSS',
            'CPC',
            'SMS'
        ], {
            S: '#c:plates/steel',
            C: 'entropic_research:copper_coil',
            P: 'minecraft:piston',
            M: 'entropic_research:mechanical_press'
        }).id('beyond_entropy:t1/ad_astra_compressor_gate')
        console.info('[Beyond Entropy] Ad Astra early steel, compressor & coal generator gates applied.')
    }

    // --- Iron Furnaces (T0 -> T2) : aligne les fours rapides sur les plaques métalliques ER ---
    if (Platform.isLoaded('ironfurnaces')) {
        event.replaceInput({ mod: 'ironfurnaces' }, '#c:ingots/iron', '#c:plates/iron')
        event.replaceInput({ mod: 'ironfurnaces' }, 'minecraft:iron_ingot', '#c:plates/iron')
        event.replaceInput({ mod: 'ironfurnaces' }, '#c:ingots/copper', '#c:plates/copper')
        event.replaceInput({ mod: 'ironfurnaces' }, 'minecraft:copper_ingot', '#c:plates/copper')
        event.replaceInput({ mod: 'ironfurnaces' }, '#c:ingots/gold', '#c:plates/gold')
        event.replaceInput({ mod: 'ironfurnaces' }, 'minecraft:gold_ingot', '#c:plates/gold')
        console.info('[Beyond Entropy] Iron Furnaces plate gating applied.')
    }
})
