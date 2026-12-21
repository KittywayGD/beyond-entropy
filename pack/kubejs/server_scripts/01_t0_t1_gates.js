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
        console.info('[Beyond Entropy] Ad Astra early steel bypass gated behind T1 Blast Furnace & T2 coils.')
    }
})
