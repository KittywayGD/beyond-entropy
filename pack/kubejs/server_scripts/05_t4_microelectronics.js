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

        console.info('[Beyond Entropy] T4 Wafer -> AE2 Printed Circuit shortcuts applied.')
    }
    // Note : la recette complète d'extendedae:crystal_assembler (Machine Frame T5 + Microprocesseur T4 + Lentille de lithographie)
    // est définie en une seule source de vérité dans 10_expert_t1_t5_crossmod.js.
})
