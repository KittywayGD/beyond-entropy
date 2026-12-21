// Beyond Entropy — Intégration T2 : Applied Energistics 2 & Powah! (ELEC-04 / ELEC-07 / ELEC-08)
// - AE2 : stockage de base (1k-16k) + autocrafting initial (Pattern Provider, Molecular Assembler,
//         Crafting Storage 1k/4k, Co-Processor) ouverts dès T2 sans boucle bloquante sur le silicium.
// - Powah! : énergie spécialisée T2+ (Energizing, Thermo, Ender Gates, Reactors) reliée à l'acier
//            et aux circuits de base d'Entropic Research.
// - Addons AE2 (ExtendedAE, AdvancedAE, Applied Flux) : réservés au saut d'échelle T5.

ServerEvents.recipes(event => {
    // =========================================================================
    // Applied Energistics 2 (T2)
    // =========================================================================
    if (Platform.isLoaded('ae2')) {
        // Pont Silicium T1 -> AE2 : permet d'utiliser nos lingots de silicium lavés du sable en T1
        // directement dans l'Inscriber AE2 sans devoir cuire du Certus Quartz.
        event.shapeless('ae2:silicon', ['entropic_research:silicon_ingot'])
            .id('beyond_entropy:compat/ae2_silicon_from_ingot')
        event.shapeless('entropic_research:silicon_ingot', ['ae2:silicon'])
            .id('beyond_entropy:compat/er_silicon_from_ae2')

        // Inscriber : plaques d'acier + moteur électrique T2
        event.replaceInput({ id: 'ae2:network/blocks/inscribers' }, '#c:ingots/iron', '#c:plates/steel')
        event.replaceInput({ id: 'ae2:network/blocks/inscribers' }, '#c:ingots/copper', 'entropic_research:electric_motor')

        // Energy Acceptor : plaques d'acier + bobine de cuivre T2
        event.replaceInput({ id: 'ae2:network/blocks/energy_energy_acceptor' }, '#c:ingots/iron', '#c:plates/steel')
        event.replaceInput({ id: 'ae2:network/blocks/energy_energy_acceptor' }, '#c:ingots/copper', 'entropic_research:copper_coil')

        // ME Drive : plaques d'acier (la recette expert unique du ME Controller est définie dans 10_expert_t1_t5_crossmod.js)
        event.replaceInput({ id: 'ae2:network/blocks/storage_drive' }, '#c:ingots/iron', '#c:plates/steel')

        console.info('[Beyond Entropy] AE2 T2 integration applied (storage + basic autocrafting unlocked).')
    }

    // =========================================================================
    // Powah! (T2+)
    // =========================================================================
    if (Platform.isLoaded('powah')) {
        // Energizing Orb : intègre un Circuit logique de base T2 dans la base de l'orbe
        // (Dielectric Casing est défini dans 10_expert_t1_t5_crossmod.js)
        event.remove({ id: 'powah:crafting/energizing_orb' })
        event.shaped('powah:energizing_orb', [
            'GGG',
            'GCG',
            'RBR'
        ], {
            G: '#c:glass_blocks',
            C: 'powah:dielectric_casing',
            R: 'powah:dielectric_rod_horizontal',
            B: 'entropic_research:basic_circuit'
        }).id('beyond_entropy:compat/powah_energizing_orb')

        console.info('[Beyond Entropy] Powah! T2 integration applied.')
    }

    // =========================================================================
    // Addons AE2 (T5) — détection prête pour le gating microprocesseurs technomagiques T5
    // =========================================================================
    if (Platform.isLoaded('extendedae') || Platform.isLoaded('advanced_ae') || Platform.isLoaded('appflux')) {
        console.info('[Beyond Entropy] AE2 T5 addons detected (ExtendedAE / AdvancedAE / Applied Flux).')
    }
})
