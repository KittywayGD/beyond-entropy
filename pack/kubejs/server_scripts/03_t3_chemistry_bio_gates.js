// Beyond Entropy — T3 Chimie, Bio-ADN (Bees), Simulation (HNN), Ars Nouveau & Gating Addons AE2 (T5)
// Chaque intégration est protégée par Platform.isLoaded(...) pour éviter tout crash si un mod manque.

ServerEvents.recipes(event => {
    // =========================================================================
    // 1. Gating AE2 P2P (ELEC-09 — T3/T4 P2P ; les machines ExtendedAE/AdvancedAE/Applied Flux sont dans 10_expert)
    // =========================================================================
    if (Platform.isLoaded('ae2')) {
        // P2P Tunnels ancrés sur les feuilles de polymère T3 (prêts pour le scaling T3-T4)
        event.replaceInput({ id: 'ae2:network/parts/tunnels_me' }, '#c:ingots/iron', 'entropic_research:polymer_sheet')
    }

    // =========================================================================
    // 2. LaserIO (T3 Logistique fine)
    // =========================================================================
    if (Platform.isLoaded('laserio')) {
        event.replaceInput({ id: 'laserio:logic_chip_raw' }, 'minecraft:clay_ball', 'entropic_research:polymer_pellet')
        console.info('[Beyond Entropy] LaserIO T3 polymer integration applied.')
    }

    // =========================================================================
    // 3. Productive Bees — Branche ADN T3
    // =========================================================================
    if (Platform.isLoaded('productivebees')) {
        event.replaceInput({ id: 'productivebees:centrifuge' }, '#c:ingots/iron', '#c:plates/steel')
        event.replaceInput({ id: 'productivebees:gene_indexer' }, '#c:ingots/iron', 'entropic_research:polymer_sheet')
        event.replaceInput({ id: 'productivebees:incubator' }, '#c:ingots/iron', 'entropic_research:polymer_sheet')
        console.info('[Beyond Entropy] Productive Bees T3 DNA integration applied.')
    }

    // =========================================================================
    // 4. Hostile Neural Networks — Model Framework T3 (Sim Chamber & Loot Fabricator sont dans 10_expert)
    // =========================================================================
    if (Platform.isLoaded('hostilenetworks')) {
        event.replaceInput({ id: 'hostilenetworks:framework' }, 'minecraft:smooth_stone', 'entropic_research:polymer_sheet')
        console.info('[Beyond Entropy] Hostile Neural Networks T3 framework integration applied.')
    }

    // =========================================================================
    // 5. Phase B — Synergies Complexe pétrochimique (Mekanism HDPE & Ad Astra Fuel)
    // =========================================================================
    if (Platform.isLoaded('mekanism')) {
        event.custom({
            type: 'entropic_research:petrochemical_processing',
            duration: 180,
            energy_per_tick: 384,
            min_tier: 2,
            catalyst: { ingredient: { item: 'entropic_research:catalytic_bed' } },
            inputs: [
                { ingredient: { item: 'entropic_research:engineering_polymer' }, count: 2 },
                { ingredient: { item: 'mekanism:substrate' }, count: 2 }
            ],
            fluid_inputs: [
                { id: 'entropic_research:cracked_hydrocarbon', amount: 500 },
                { id: 'entropic_research:chemical_solvent', amount: 250 }
            ],
            fluid_outputs: [
                { id: 'entropic_research:lubricant_oil', amount: 250 }
            ],
            outputs: [
                { item: { id: 'mekanism:hdpe_pellet', count: 8 } }
            ]
        }).id('beyond_entropy:phase_b/petrochemical_mek_hdpe')
    }

    if (Platform.isLoaded('ad_astra')) {
        event.custom({
            type: 'entropic_research:petrochemical_processing',
            duration: 160,
            energy_per_tick: 320,
            min_tier: 2,
            catalyst: { ingredient: { item: 'entropic_research:catalytic_bed' } },
            fluid_inputs: [
                { id: 'entropic_research:cracked_hydrocarbon', amount: 1000 },
                { id: 'entropic_research:chemical_solvent', amount: 500 }
            ],
            fluid_outputs: [
                { id: 'ad_astra:fuel', amount: 1000 },
                { id: 'entropic_research:lubricant_oil', amount: 250 }
            ]
        }).id('beyond_entropy:phase_b/petrochemical_ad_astra_fuel')
    }
})
