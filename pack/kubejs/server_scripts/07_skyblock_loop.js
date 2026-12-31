// Beyond Entropy — Boucle complète Skyblock (zéro softlock T0 -> T10)
// Enrichit les tables du Tamis entropique (AE2, Mekanism, Botania, Ars Nouveau, Productive Bees)
// et ajoute tous les crafts indispensables en monde vide (Terre, Argile, Presses AE2, End Portal Frame, etc.).

ServerEvents.recipes(event => {
    // 1. Crafts de survie Skyblock T0 (Terre, Ficelle, Argile, Cuir, Slime, Netherrack, Soul Sand, End Stone)
    event.shapeless('2x minecraft:dirt', [
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves'
    ]).id('beyond_entropy:skyblock/dirt_from_leaves')

    event.shapeless('minecraft:string', [
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves',
        '#minecraft:leaves'
    ]).id('beyond_entropy:skyblock/string_from_leaves')

    event.shapeless('minecraft:clay', ['entropic_research:crushed_dust', 'minecraft:water_bucket'])
        .replaceIngredient('minecraft:water_bucket', 'minecraft:bucket')
        .id('beyond_entropy:skyblock/clay_from_crushed_dust')

    // Lave renouvelable early game (T0 -> T2) : anti-softlock + dripstone + fusion en Haut-Fourneau / Réacteur
    event.shaped('minecraft:lava_bucket', [
        'CKC',
        'KBK',
        'CKC'
    ], {
        C: 'minecraft:cobblestone',
        K: '#minecraft:coals',
        B: 'minecraft:bucket'
    }).id('beyond_entropy:skyblock/lava_bucket_t0_coal')

    event.shapeless('minecraft:lava_bucket', [
        'minecraft:bucket',
        'minecraft:cobblestone',
        'minecraft:cobblestone',
        'minecraft:cobblestone',
        'minecraft:cobblestone',
        'minecraft:blaze_powder'
    ]).id('beyond_entropy:skyblock/lava_bucket_t0_blaze')

    event.shaped('4x minecraft:pointed_dripstone', [
        'C',
        'C',
        'G'
    ], {
        C: 'minecraft:cobblestone',
        G: 'minecraft:gravel'
    }).id('beyond_entropy:skyblock/pointed_dripstone')

    event.custom({
        type: 'entropic_research:blast_furnace',
        duration: 120,
        min_temperature: 900,
        min_tier: 0,
        inputs: [
            { ingredient: { item: 'minecraft:cobblestone' }, count: 4 },
            { ingredient: { item: 'minecraft:bucket' }, count: 1 }
        ],
        outputs: [
            { item: { id: 'minecraft:lava_bucket', count: 1 }, chance: 1.0 }
        ]
    }).id('beyond_entropy:skyblock/lava_bucket_blast_furnace')

    event.custom({
        type: 'entropic_research:chemical_reaction',
        duration: 100,
        energy_per_tick: 60,
        inputs: [
            { ingredient: { item: 'minecraft:cobblestone' }, count: 4 }
        ],
        outputs: [],
        fluid_output: { id: 'minecraft:lava', amount: 1000 }
    }).id('beyond_entropy:skyblock/lava_fluid_chemical_reactor')

    event.smelting('minecraft:leather', 'minecraft:rotten_flesh').xp(0.35).cookingTime(100)
        .id('beyond_entropy:skyblock/leather_from_rotten_flesh')

    event.shapeless('2x minecraft:slime_ball', ['minecraft:clay_ball', 'minecraft:cactus'])
        .id('beyond_entropy:skyblock/slime_from_clay_cactus')

    event.shaped('4x minecraft:netherrack', [
        'CC',
        'CB'
    ], {
        C: 'minecraft:cobblestone',
        B: 'minecraft:blaze_powder'
    }).id('beyond_entropy:skyblock/netherrack')

    event.shapeless('minecraft:soul_sand', ['minecraft:sand', 'minecraft:bone_meal'])
        .id('beyond_entropy:skyblock/soul_sand')

    // Ressources du Nether synthétisables en Skyblock (le Nether est scellé dans Beyond Entropy)
    event.shapeless('2x minecraft:soul_soil', ['minecraft:soul_sand', 'minecraft:dirt'])
        .id('beyond_entropy:skyblock/soul_soil')

    event.shaped('4x minecraft:basalt', [
        'CS',
        'SC'
    ], {
        C: 'minecraft:cobblestone',
        S: 'minecraft:soul_soil'
    }).id('beyond_entropy:skyblock/basalt')

    event.shaped('4x minecraft:blackstone', [
        'CK',
        'KC'
    ], {
        C: 'minecraft:cobblestone',
        K: '#minecraft:coals'
    }).id('beyond_entropy:skyblock/blackstone')

    event.shapeless('minecraft:crimson_nylium', ['minecraft:netherrack', 'minecraft:crimson_fungus'])
        .id('beyond_entropy:skyblock/crimson_nylium')

    event.shapeless('minecraft:warped_nylium', ['minecraft:netherrack', 'minecraft:warped_fungus'])
        .id('beyond_entropy:skyblock/warped_nylium')

    // Blaze Rod industriel (Presse mécanique : 4 Poudres -> 1 Bâton, non exploitable car 1 bâton = 2 poudres)
    event.custom({
        type: 'entropic_research:mechanical_pressing',
        duration: 80,
        energy_per_tick: 30,
        inputs: [
            { ingredient: { item: 'minecraft:blaze_powder' }, count: 4 }
        ],
        outputs: [
            { item: { id: 'minecraft:blaze_rod', count: 1 }, chance: 1.0 }
        ]
    }).id('beyond_entropy:skyblock/blaze_rod_pressing')

    // Larme de Ghast industrielle (T3 Réacteur chimique)
    event.custom({
        type: 'entropic_research:chemical_reaction',
        duration: 140,
        energy_per_tick: 120,
        fluid_input: { id: 'entropic_research:chemical_solvent', amount: 250 },
        inputs: [
            { ingredient: { item: 'minecraft:gunpowder' }, count: 4 },
            { ingredient: { item: 'minecraft:soul_sand' }, count: 2 }
        ],
        outputs: [
            { item: { id: 'minecraft:ghast_tear', count: 2 }, chance: 1.0 }
        ]
    }).id('beyond_entropy:skyblock/ghast_tear_chemical')

    // Crâne de Wither Squelette (Haut-Fourneau 1200 °C : permet d'invoquer le Wither directement en Overworld)
    event.custom({
        type: 'entropic_research:blast_furnace',
        duration: 240,
        min_temperature: 1200,
        min_tier: 1,
        inputs: [
            { ingredient: { item: 'minecraft:skeleton_skull' }, count: 1 },
            { ingredient: { item: 'minecraft:coal_block' }, count: 4 }
        ],
        outputs: [
            { item: { id: 'minecraft:wither_skeleton_skull', count: 1 }, chance: 1.0 }
        ]
    }).id('beyond_entropy:skyblock/wither_skull_blast_furnace')

    // Débris antiques (Haut-Fourneau Grade T3 Alliage renforcé, 2000 °C : Obsidienne + Titane -> métallurgie T3-T4)
    event.custom({
        type: 'entropic_research:blast_furnace',
        duration: 320,
        min_temperature: 2000,
        min_tier: 2,
        inputs: [
            { ingredient: { item: 'minecraft:obsidian' }, count: 4 },
            { ingredient: { tag: 'c:ingots/titanium' }, count: 2 }
        ],
        outputs: [
            { item: { id: 'minecraft:ancient_debris', count: 1 }, chance: 1.0 }
        ]
    }).id('beyond_entropy:skyblock/ancient_debris_t3_blast_furnace')

    event.shaped('4x minecraft:end_stone', [
        'SS',
        'SG'
    ], {
        S: 'minecraft:sandstone',
        G: 'minecraft:glowstone_dust'
    }).id('beyond_entropy:skyblock/end_stone')

    // Accès à l'End en Skyblock (pas de Stronghold dans le vide Overworld -> cadres d'End Portal craftables dès T3 !)
    event.shaped('minecraft:end_portal_frame', [
        'EPE',
        'OSO',
        'EEE'
    ], {
        E: 'minecraft:end_stone',
        P: 'entropic_research:polymer_sheet',
        O: 'minecraft:obsidian',
        S: 'minecraft:ender_pearl'
    }).id('beyond_entropy:skyblock/end_portal_frame')

    // Nid d'abeilles craftable sans collision avec la Ruche vanilla (PPP/HHH/PPP)
    event.shaped('minecraft:bee_nest', [
        'PHP',
        'HSH',
        'PHP'
    ], {
        P: '#minecraft:planks',
        H: 'minecraft:honeycomb',
        S: '#minecraft:saplings'
    }).id('beyond_entropy:skyblock/bee_nest')

    // Sturdy Bee Cage craftable dès T3 en Skyblock (évite de dépendre uniquement du butin de village / Hero of the Village)
    if (Platform.isLoaded('productivebees')) {
        event.shaped('productivebees:sturdy_bee_cage', [
            'SPS',
            'DCD',
            'SPS'
        ], {
            S: '#c:plates/steel',
            P: 'entropic_research:polymer_sheet',
            D: '#c:gems/diamond',
            C: 'productivebees:bee_cage'
        }).id('beyond_entropy:skyblock/sturdy_bee_cage')

        // Fiole de miel craftable en Skyblock à partir des rayons tamisés sur la Terre (amorçage Honey Treats & Bee Cages sans RNG)
        event.shapeless('minecraft:honey_bottle', [
            'minecraft:glass_bottle',
            'minecraft:honeycomb',
            'minecraft:honeycomb',
            'minecraft:honeycomb',
            'minecraft:honeycomb'
        ]).id('beyond_entropy:skyblock/honey_bottle_from_honeycomb')

        // En Skyblock, débloque tous les nids Overworld verrouillés par biome (Sable, Gravier, Slime, Neige, Bourdon)
        // pour qu'ils fonctionnent directement sur l'île dans n'importe quel biome Overworld (#c:is_overworld).
        var skyblockOverworldNests = [
            ['productivebees:bee_spawning/ashy_mining_gravel_nest', 'productivebees:gravel_nest', ['productivebees:ashy_mining_bee']],
            ['productivebees:bee_spawning/ashy_mining_sand_nest', 'productivebees:sand_nest', ['productivebees:ashy_mining_bee']],
            ['productivebees:bee_spawning/chocolate_mining_gravel_nest', 'productivebees:gravel_nest', ['productivebees:chocolate_mining_bee']],
            ['productivebees:bee_spawning/chocolate_mining_sand_nest', 'productivebees:sand_nest', ['productivebees:chocolate_mining_bee']],
            ['productivebees:bee_spawning/digger_gravel_nest', 'productivebees:gravel_nest', ['productivebees:digger_bee']],
            ['productivebees:bee_spawning/slimy_slimy_nest', 'productivebees:slimy_nest', ['productivebees:slimy']],
            ['productivebees:bee_spawning/sweat_snow_nest', 'productivebees:snow_nest', ['productivebees:sweat_bee']],
            ['productivebees:bee_spawning/bumble_bee_bumble_bee_nest', 'productivebees:bumble_bee_nest', ['productivebees:bumble_bee']]
        ]
        skyblockOverworldNests.forEach(entry => {
            var origId = entry[0]
            var nestItem = entry[1]
            var beeResults = entry[2]
            var shortName = origId.split('/')[1]
            event.remove({ id: origId })
            event.custom({
                type: 'productivebees:bee_spawning',
                ingredient: { item: nestItem },
                results: beeResults,
                biomes: '#c:is_overworld'
            }).id('beyond_entropy:skyblock/bee_spawning_' + shortName)
        })

        // Autorise également les 7 nids du Nether et de l'End à fonctionner directement dans l'Overworld
        // (en conservant leurs recettes d'origine dans le Nether / l'End).
        var skyblockDimNestsInOverworld = [
            ['crystalline_nether_quartz_nest', 'productivebees:nether_quartz_nest', ['productivebees:crystalline'], { tag: 'c:gems/quartz' }],
            ['glowing_glowstone_nest', 'productivebees:glowstone_nest', ['productivebees:glowing'], { tag: 'c:dusts/glowstone' }],
            ['gold_nether_gold_nest', 'productivebees:nether_gold_nest', ['productivebees:gold'], { tag: 'c:ingots/gold' }],
            ['ghostly_soul_sand_nest', 'productivebees:soul_sand_nest', ['productivebees:ghostly'], { item: 'minecraft:ghast_tear' }],
            ['magmatic_nether_brick_nest', 'productivebees:nether_brick_nest', ['productivebees:magmatic'], { item: 'minecraft:magma_cream' }],
            ['ender_end_stone_nest', 'productivebees:end_stone_nest', ['productivebees:ender'], { item: 'minecraft:popped_chorus_fruit' }],
            ['draconic_obsidian_nest', 'productivebees:obsidian_nest', ['productivebees:draconic'], { item: 'minecraft:dragon_breath' }]
        ]
        skyblockDimNestsInOverworld.forEach(entry => {
            var shortName = entry[0]
            var nestItem = entry[1]
            var beeResults = entry[2]
            var spawnItem = entry[3]
            event.custom({
                type: 'productivebees:bee_spawning',
                ingredient: { item: nestItem },
                spawn_item: spawnItem,
                results: beeResults,
                biomes: '#c:is_overworld'
            }).id('beyond_entropy:skyblock/bee_spawning_overworld_' + shortName)
        })

        // Prismarine Bee obtenable sans pêcher en Skyblock (croisement Crystalline + Slimy OU conversion via Prismarine Shard)
        event.custom({
            type: 'productivebees:bee_breeding',
            parent1: 'productivebees:crystalline',
            parent2: 'productivebees:slimy',
            offspring: 'productivebees:prismarine'
        }).id('beyond_entropy:skyblock/bee_breeding_prismarine')

        event.custom({
            type: 'productivebees:bee_conversion',
            source: 'productivebees:crystalline',
            result: 'productivebees:prismarine',
            item: { item: 'minecraft:prismarine_shard' }
        }).id('beyond_entropy:skyblock/bee_conversion_prismarine')
    }

    // Pétrole brut renouvelable en Skyblock pour le 1er décollage Ad Astra (pas de puits océaniques dans le vide Overworld)
    if (Platform.isLoaded('ad_astra')) {
        // Voie fluide continue en Tour de distillation : Résine photorésist -> Pétrole brut Ad Astra + Lubrifiant
        event.custom({
            type: 'entropic_research:distillation',
            duration: 140,
            energy_per_tick: 160,
            fluid_input: { id: 'entropic_research:photoresist_resin', amount: 1000 },
            fluid_outputs: [
                { id: 'ad_astra:oil', amount: 750 },
                { id: 'entropic_research:lubricant_oil', amount: 250 }
            ],
            item_outputs: [
                { item: { id: 'minecraft:coal', count: 1 }, chance: 0.5 }
            ]
        }).id('beyond_entropy:skyblock/distillation_synthetic_oil')

        // Voie Fischer-Tropsch en Réacteur chimique : Liquéfaction du charbon -> Seau de pétrole Ad Astra
        event.custom({
            type: 'entropic_research:chemical_reaction',
            duration: 120,
            energy_per_tick: 160,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
            inputs: [
                { ingredient: { item: 'minecraft:bucket' }, count: 1 },
                { ingredient: { tag: 'minecraft:coals' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'ad_astra:oil_bucket', count: 1 } }
            ]
        }).id('beyond_entropy:skyblock/fischer_tropsch_oil_bucket')
    }

    // Synthèse pré-Avaritia du Sculk Catalyst & des Echo Shards en Skyblock (pas de Deep Dark dans le vide Overworld)
    event.custom({
        type: 'entropic_research:arcane_convergence',
        duration: 220,
        energy_per_tick: 2048,
        fluid_input: { id: 'entropic_research:chemical_solvent', amount: 500 },
        inputs: [
            { ingredient: { item: 'minecraft:bone_block' }, count: 1 },
            { ingredient: { item: 'minecraft:soul_sand' }, count: 4 },
            { ingredient: { item: 'entropic_research:arcane_substrate' }, count: 2 }
        ],
        outputs: [
            { item: { id: 'minecraft:sculk_catalyst', count: 2 } }
        ]
    }).id('beyond_entropy:skyblock/sculk_catalyst_convergence')

    event.custom({
        type: 'entropic_research:arcane_convergence',
        duration: 180,
        energy_per_tick: 1536,
        fluid_input: { id: 'entropic_research:photoresist_resin', amount: 250 },
        inputs: [
            { ingredient: { item: 'minecraft:sculk_catalyst' }, count: 1 },
            { ingredient: { item: 'minecraft:amethyst_shard' }, count: 4 },
            { ingredient: { item: 'entropic_research:neural_data_core' }, count: 1 }
        ],
        outputs: [
            { item: { id: 'minecraft:echo_shard', count: 4 } }
        ]
    }).id('beyond_entropy:skyblock/echo_shard_convergence')

    // 2. Ponts Skyblock AE2 (plus besoin de chasser des météorites dans le vide !)
    if (Platform.isLoaded('ae2')) {
        event.shaped('8x ae2:sky_stone_block', [
            'SSS',
            'SDS',
            'SSS'
        ], {
            S: 'minecraft:stone',
            D: 'ae2:sky_dust'
        }).id('beyond_entropy:skyblock/ae2_sky_stone')

        event.shaped('ae2:flawed_budding_quartz', [
            'CQC',
            'QSQ',
            'CQC'
        ], {
            C: 'ae2:charged_certus_quartz_crystal',
            Q: 'ae2:quartz_block',
            S: 'ae2:sky_stone_block'
        }).id('beyond_entropy:skyblock/ae2_budding_quartz')

        // 4 Presses d'Inscriber craftables en Skyblock
        var presses = [
            ['ae2:calculation_processor_press', 'ae2:certus_quartz_crystal'],
            ['ae2:engineering_processor_press', '#c:gems/diamond'],
            ['ae2:logic_processor_press', '#c:ingots/gold'],
            ['ae2:silicon_press', '#c:silicon']
        ]
        presses.forEach(([press, core]) => {
            event.shaped(press, [
                'III',
                'ICI',
                'III'
            ], {
                I: '#c:ingots/iron',
                C: core
            }).id('beyond_entropy:skyblock/' + press.split(':')[1])
        })
    }

    // 3. Tables enrichies du Tamis entropique (remplacent les tables de base pour intégrer tous les mods dans EMI)
    const hasAE2 = Platform.isLoaded('ae2')
    const hasMek = Platform.isLoaded('mekanism')
    const hasBotania = Platform.isLoaded('botania')
    const hasArs = Platform.isLoaded('ars_nouveau')

    // Terre : Cobble + Pousses + Graines + Archwoods Ars + Honeycomb
    const dirtDrops = [
        { item: { id: 'minecraft:cobblestone', count: 2 }, chance: 1.0 },
        { item: { id: 'minecraft:oak_sapling', count: 1 }, chance: 0.25 },
        { item: { id: 'minecraft:spruce_sapling', count: 1 }, chance: 0.15 },
        { item: { id: 'minecraft:birch_sapling', count: 1 }, chance: 0.15 },
        { item: { id: 'minecraft:wheat_seeds', count: 1 }, chance: 0.25 },
        { item: { id: 'minecraft:sugar_cane', count: 1 }, chance: 0.15 },
        { item: { id: 'minecraft:bone_meal', count: 1 }, chance: 0.25 },
        { item: { id: 'minecraft:string', count: 1 }, chance: 0.20 },
        { item: { id: 'minecraft:honeycomb', count: 1 }, chance: 0.15 }
    ]
    if (hasArs) {
        dirtDrops.push({ item: { id: 'ars_nouveau:blue_archwood_sapling', count: 1 }, chance: 0.15 })
        dirtDrops.push({ item: { id: 'ars_nouveau:purple_archwood_sapling', count: 1 }, chance: 0.12 })
        dirtDrops.push({ item: { id: 'ars_nouveau:red_archwood_sapling', count: 1 }, chance: 0.10 })
    }
    event.remove({ id: 'entropic_research:sieving/dirt' })
    event.custom({
        type: 'entropic_research:sieving',
        duration: 20,
        energy_per_tick: 20,
        input: { item: 'minecraft:dirt' },
        outputs: dirtDrops
    }).id('beyond_entropy:skyblock/sieve_dirt')

    // Gravier : Fer, Cuivre, Étain, Charbon, Silex, Lapis, Diamant, Émeraude + Osmium, Plomb (Mekanism)
    // (Uranium & Fluorite déplacés vers la synthèse chimique T3+ pour éviter l'abondance nucléaire dès T0)
    const gravelDrops = [
        { item: { id: 'minecraft:raw_iron', count: 1 }, chance: 0.30 },
        { item: { id: 'minecraft:raw_copper', count: 1 }, chance: 0.30 },
        { item: { id: 'entropic_research:raw_tin', count: 1 }, chance: 0.25 },
        { item: { id: 'minecraft:coal', count: 1 }, chance: 0.30 },
        { item: { id: 'minecraft:flint', count: 1 }, chance: 0.25 },
        { item: { id: 'minecraft:lapis_lazuli', count: 1 }, chance: 0.12 },
        { item: { id: 'minecraft:diamond', count: 1 }, chance: 0.025 },
        { item: { id: 'minecraft:emerald', count: 1 }, chance: 0.02 }
    ]
    if (hasMek) {
        gravelDrops.push({ item: { id: 'mekanism:raw_osmium', count: 1 }, chance: 0.22 })
        gravelDrops.push({ item: { id: 'mekanism:raw_lead', count: 1 }, chance: 0.16 })

        // Voies renouvelables T3+ au Réacteur chimique pour l'Uranium et la Fluorite (zéro softlock Skyblock)
        event.custom({
            type: 'entropic_research:chemical_reaction',
            duration: 140,
            energy_per_tick: 120,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 250 },
            inputs: [
                { ingredient: { item: 'mekanism:raw_lead' }, count: 2 },
                { ingredient: { item: 'minecraft:glowstone_dust' }, count: 2 }
            ],
            outputs: [
                { item: { id: 'mekanism:raw_uranium', count: 2 } }
            ]
        }).id('beyond_entropy:skyblock/chemical_uranium_leaching')

        event.custom({
            type: 'entropic_research:chemical_reaction',
            duration: 120,
            energy_per_tick: 100,
            fluid_input: { id: 'entropic_research:chemical_solvent', amount: 250 },
            inputs: [
                { ingredient: { tag: 'c:gems/quartz' }, count: 4 },
                { ingredient: { item: 'minecraft:bone_meal' }, count: 4 }
            ],
            outputs: [
                { item: { id: 'mekanism:fluorite_gem', count: 4 } }
            ]
        }).id('beyond_entropy:skyblock/chemical_fluorite_synthesis')
    }
    event.remove({ id: 'entropic_research:sieving/gravel' })
    event.custom({
        type: 'entropic_research:sieving',
        duration: 20,
        energy_per_tick: 20,
        input: { item: 'minecraft:gravel' },
        outputs: gravelDrops
    }).id('beyond_entropy:skyblock/sieve_gravel')

    // Sable : Or, Cuivre, Étain, Quartz, Cactus, Kelp, Cacao + Certus Quartz & Sky Dust (AE2) + Sel (Mekanism)
    const sandDrops = [
        { item: { id: 'minecraft:raw_gold', count: 1 }, chance: 0.32 },
        { item: { id: 'minecraft:raw_copper', count: 1 }, chance: 0.30 },
        { item: { id: 'entropic_research:raw_tin', count: 1 }, chance: 0.28 },
        { item: { id: 'minecraft:quartz', count: 1 }, chance: 0.28 },
        { item: { id: 'minecraft:cactus', count: 1 }, chance: 0.12 },
        { item: { id: 'minecraft:kelp', count: 1 }, chance: 0.12 },
        { item: { id: 'minecraft:cocoa_beans', count: 1 }, chance: 0.10 }
    ]
    if (hasAE2) {
        sandDrops.push({ item: { id: 'ae2:certus_quartz_crystal', count: 1 }, chance: 0.35 })
        sandDrops.push({ item: { id: 'ae2:sky_dust', count: 1 }, chance: 0.25 })
    }
    if (hasMek) {
        sandDrops.push({ item: { id: 'mekanism:salt', count: 1 }, chance: 0.28 })
    }
    event.remove({ id: 'entropic_research:sieving/sand' })
    event.custom({
        type: 'entropic_research:sieving',
        duration: 20,
        energy_per_tick: 20,
        input: { item: 'minecraft:sand' },
        outputs: sandDrops
    }).id('beyond_entropy:skyblock/sieve_sand')

    // Poussière minérale : Redstone, Argile, Bone Meal, Glowstone, Poudre, Améthyste, Blaze + Engrais Botania + Source/Magebloom Ars
    const dustDrops = [
        { item: { id: 'minecraft:redstone', count: 1 }, chance: 0.55 },
        { item: { id: 'minecraft:clay_ball', count: 2 }, chance: 0.50 },
        { item: { id: 'minecraft:bone_meal', count: 1 }, chance: 0.40 },
        { item: { id: 'minecraft:glowstone_dust', count: 1 }, chance: 0.30 },
        { item: { id: 'minecraft:gunpowder', count: 1 }, chance: 0.25 },
        { item: { id: 'minecraft:amethyst_shard', count: 1 }, chance: 0.18 },
        { item: { id: 'minecraft:blaze_powder', count: 1 }, chance: 0.12 }
    ]
    if (hasBotania) {
        dustDrops.push({ item: { id: 'botania:fertilizer', count: 1 }, chance: 0.28 })
    }
    if (hasArs) {
        dustDrops.push({ item: { id: 'ars_nouveau:source_gem', count: 1 }, chance: 0.18 })
        dustDrops.push({ item: { id: 'ars_nouveau:magebloom_crop', count: 1 }, chance: 0.12 })
    }
    event.remove({ id: 'entropic_research:sieving/crushed_dust' })
    event.custom({
        type: 'entropic_research:sieving',
        duration: 20,
        energy_per_tick: 20,
        input: { item: 'entropic_research:crushed_dust' },
        outputs: dustDrops
    }).id('beyond_entropy:skyblock/sieve_crushed_dust')

    // Sable des âmes : Verrues du Nether, Quartz, Flore du Nether (Crimson/Warped), Shroomlight, Larmes de Ghast rares
    // (Débris antiques verrouillés derrière le Haut-Fourneau Grade T3 à 2000 °C — zéro bypass T0)
    event.remove({ id: 'entropic_research:sieving/soul_sand' })
    event.custom({
        type: 'entropic_research:sieving',
        duration: 25,
        energy_per_tick: 25,
        input: { item: 'minecraft:soul_sand' },
        outputs: [
            { item: { id: 'minecraft:quartz', count: 1 }, chance: 0.25 },
            { item: { id: 'minecraft:nether_wart', count: 1 }, chance: 0.18 },
            { item: { id: 'minecraft:bone_meal', count: 1 }, chance: 0.20 },
            { item: { id: 'minecraft:gunpowder', count: 1 }, chance: 0.15 },
            { item: { id: 'minecraft:crimson_fungus', count: 1 }, chance: 0.08 },
            { item: { id: 'minecraft:warped_fungus', count: 1 }, chance: 0.08 },
            { item: { id: 'minecraft:weeping_vines', count: 1 }, chance: 0.06 },
            { item: { id: 'minecraft:twisting_vines', count: 1 }, chance: 0.06 },
            { item: { id: 'minecraft:shroomlight', count: 1 }, chance: 0.04 },
            { item: { id: 'minecraft:ghast_tear', count: 1 }, chance: 0.03 }
        ]
    }).id('beyond_entropy:skyblock/sieve_soul_sand')

    // 4. Cobblegen Galore (Skyblock : générateurs échelonnés T0 -> T5 + Gravier/Sable/Poussière/End Stone auto)
    if (Platform.isLoaded('cobblegengalore')) {
        // Tier 1 (Stone) reste 100 % accessible dès T0 ; les tiers suivants s'améliorent en escalier sans bloquer la cobble
        event.remove({ output: 'cobblegengalore:block_gen_copper' })
        event.shaped('cobblegengalore:block_gen_copper', [
            'CCC',
            'GSG',
            'CRC'
        ], {
            C: '#c:plates/copper',
            G: '#c:glass_blocks',
            S: 'cobblegengalore:block_gen_stone',
            R: '#c:gears/copper'
        }).id('beyond_entropy:skyblock/cobblegen_copper')

        event.remove({ output: 'cobblegengalore:block_gen_iron' })
        event.shaped('cobblegengalore:block_gen_iron', [
            'BBB',
            'GCG',
            'SSS'
        ], {
            B: '#c:plates/bronze',
            G: '#c:glass_blocks',
            C: 'cobblegengalore:block_gen_copper',
            S: '#c:plates/steel'
        }).id('beyond_entropy:skyblock/cobblegen_iron')

        event.remove({ output: 'cobblegengalore:block_gen_gold' })
        event.shaped('cobblegengalore:block_gen_gold', [
            'PBP',
            'GIG',
            'PMP'
        ], {
            P: '#c:plates/gold',
            B: 'entropic_research:basic_circuit',
            G: '#c:glass_blocks',
            I: 'cobblegengalore:block_gen_iron',
            M: 'entropic_research:electric_motor'
        }).id('beyond_entropy:skyblock/cobblegen_gold')

        event.remove({ output: 'cobblegengalore:block_gen_emerald' })
        event.shaped('cobblegengalore:block_gen_emerald', [
            'EPE',
            'GOG',
            'EPE'
        ], {
            E: '#c:gems/emerald',
            P: 'entropic_research:polymer_sheet',
            G: '#c:glass_blocks',
            O: 'cobblegengalore:block_gen_gold'
        }).id('beyond_entropy:skyblock/cobblegen_emerald')

        event.remove({ output: 'cobblegengalore:block_gen_diamond' })
        event.shaped('cobblegengalore:block_gen_diamond', [
            'DMD',
            'GEG',
            'DMD'
        ], {
            D: '#c:gems/diamond',
            M: 'entropic_research:microprocessor_t4',
            G: '#c:glass_blocks',
            E: 'cobblegengalore:block_gen_emerald'
        }).id('beyond_entropy:skyblock/cobblegen_diamond')

        event.remove({ output: 'cobblegengalore:block_gen_netherite' })
        event.shaped('cobblegengalore:block_gen_netherite', [
            'NAN',
            'GDG',
            'NAN'
        ], {
            N: '#c:ingots/netherite',
            A: 'entropic_research:arcane_processor_t5',
            G: '#c:glass_blocks',
            D: 'cobblegengalore:block_gen_diamond'
        }).id('beyond_entropy:skyblock/cobblegen_netherite')

        // Blocs Skyblock renouvelables au Cobblegen Galore une fois le bloc modificateur posé dessous
        // (Gravier, Sable, Poussière broyée, Terre, Soul Sand, Argile et End Stone)
        event.remove({ type: 'cobblegengalore:blockgen', output: 'minecraft:end_stone' })
        var skyblockGens = [
            ['gravel', 'minecraft:gravel'],
            ['sand', 'minecraft:sand'],
            ['crushed_dust', 'entropic_research:crushed_dust'],
            ['dirt', 'minecraft:dirt'],
            ['soul_sand', 'minecraft:soul_sand'],
            ['clay', 'minecraft:clay'],
            ['end_stone', 'minecraft:end_stone']
        ];
        skyblockGens.forEach(function (entry) {
            event.custom({
                type: 'cobblegengalore:blockgen',
                result: { id: entry[1], count: 1 },
                speed: 2,
                left: { Name: 'minecraft:water' },
                right: { Name: 'minecraft:lava' },
                modifier: { Name: entry[1] }
            }).id('beyond_entropy:skyblock/blockgen_' + entry[0])
        })

        console.info('[Beyond Entropy] Cobblegen Galore T0-T5 integration & Skyblock blockgen recipes applied.')
    }

    console.info('[Beyond Entropy] Skyblock loop & enriched Entropic Sieve tables applied.')
})
