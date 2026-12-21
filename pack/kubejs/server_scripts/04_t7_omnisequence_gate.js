// Beyond Entropy — Gate Endgame AE2 (T7–T10) : OmniSequence: Transfinite (modid: molecularmanipulator)
// Verrouille l'entrée d'OmniSequence: Transfinite derrière l'Antimatière (Mekanism T6),
// le Quantum Computer (AdvancedAE T5+), l'Assembler Matrix (ExtendedAE) et les Cœurs neuraux
// afin d'éviter un accès prématuré dès le Palier 2 tout en libérant l'échelle des milliards de crafts en T8–T10.

ServerEvents.recipes(event => {
    if (Platform.isLoaded('molecularmanipulator')) {
        var quantumCore = Platform.isLoaded('advanced_ae') ? 'advanced_ae:quantum_core' : 'ae2:quantum_link'
        var antimatter = Platform.isLoaded('mekanism') ? 'mekanism:pellet_antimatter' : 'powah:crystal_nitro'
        var matrixCore = Platform.isLoaded('extendedae') ? 'extendedae:assembler_matrix_crafter' : 'ae2:controller'

        // Porte d'entrée principale : Matter Fabrication Controller (pont direct T6 Criticality -> T7 OmniSequence)
        event.remove({ id: 'molecularmanipulator:matter_fabrication_controller' })
        event.shaped('molecularmanipulator:matter_fabrication_controller', [
            'QAQ',
            'SCS',
            'QAQ'
        ], {
            Q: quantumCore,
            A: antimatter,
            S: 'entropic_research:singularity_conduit_t6',
            C: matrixCore
        }).id('beyond_entropy:compat/omnisequence_matter_fabrication_controller')

        // Sequence Wireless Hub : ancré sur AdvancedAE + Cœurs neuraux
        if (Platform.isLoaded('advanced_ae')) {
            event.replaceInput(
                { id: 'molecularmanipulator:sequence_wireless_hub' },
                'ae2:quantum_link',
                'advanced_ae:quantum_core'
            )
        }

        console.info('[Beyond Entropy] OmniSequence: Transfinite T7-T8 endgame gate applied.')
    }

    if (Platform.isLoaded('appliedenhancements')) {
        // Aligne les bus haute performance d'Applied Enhancements sur les Feuilles de polymère T3+
        event.replaceInput({ mod: 'appliedenhancements' }, '#c:ingots/iron', 'entropic_research:polymer_sheet')
        console.info('[Beyond Entropy] Applied Enhancements T3+ integration applied.')
    }
})
