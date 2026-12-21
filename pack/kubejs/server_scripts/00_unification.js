// Beyond Entropy — Unification des matériaux & tags #c: (MOD-05)
// Priorise Entropic Research comme matériau canonique pour éviter les doublons
// avec Mekanism, Ad Astra, Productive Bees, etc.

ServerEvents.recipes(event => {
    const preferredMaterials = [
        { tag: '#c:ingots/tin', item: 'entropic_research:tin_ingot' },
        { tag: '#c:ingots/bronze', item: 'entropic_research:bronze_ingot' },
        { tag: '#c:ingots/steel', item: 'entropic_research:steel_ingot' },
        { tag: '#c:ingots/cast_iron', item: 'entropic_research:cast_iron_ingot' },
        { tag: '#c:dusts/tin', item: 'entropic_research:tin_dust' },
        { tag: '#c:dusts/bronze', item: 'entropic_research:bronze_dust' },
        { tag: '#c:dusts/steel', item: 'entropic_research:steel_dust' },
        { tag: '#c:dusts/copper', item: 'entropic_research:copper_dust' },
        { tag: '#c:dusts/iron', item: 'entropic_research:iron_dust' },
        { tag: '#c:dusts/gold', item: 'entropic_research:gold_dust' },
        { tag: '#c:plates/iron', item: 'entropic_research:iron_plate' },
        { tag: '#c:plates/copper', item: 'entropic_research:copper_plate' },
        { tag: '#c:plates/tin', item: 'entropic_research:tin_plate' },
        { tag: '#c:plates/bronze', item: 'entropic_research:bronze_plate' },
        { tag: '#c:plates/steel', item: 'entropic_research:steel_plate' },
        { tag: '#c:nuggets/tin', item: 'entropic_research:tin_nugget' },
        { tag: '#c:nuggets/bronze', item: 'entropic_research:bronze_nugget' },
        { tag: '#c:nuggets/steel', item: 'entropic_research:steel_nugget' },
        { tag: '#c:storage_blocks/tin', item: 'entropic_research:tin_block' },
        { tag: '#c:storage_blocks/bronze', item: 'entropic_research:bronze_block' },
        { tag: '#c:storage_blocks/steel', item: 'entropic_research:steel_block' },
        { tag: '#c:storage_blocks/cast_iron', item: 'entropic_research:cast_iron_block' }
    ]

    for (const entry of preferredMaterials) {
        if (Item.exists(entry.item)) {
            event.replaceOutput({}, entry.tag, entry.item)
        }
    }

    // Assure la fonte (Four + Haut-fourneau vanilla) des poussières ER de métaux vanilla (fer, cuivre, or)
    const vanillaDustSmelts = [
        ['iron', 'entropic_research:iron_dust', 'minecraft:iron_ingot'],
        ['copper', 'entropic_research:copper_dust', 'minecraft:copper_ingot'],
        ['gold', 'entropic_research:gold_dust', 'minecraft:gold_ingot']
    ]
    for (const [name, dust, ingot] of vanillaDustSmelts) {
        if (Item.exists(dust)) {
            event.remove({ id: 'entropic_research:smelting/' + name + '_ingot_from_dust' })
            event.remove({ id: 'entropic_research:blasting/' + name + '_ingot_from_dust' })
            event.smelting(ingot, dust, 0.35, 200).id('beyond_entropy:unification/' + name + '_ingot_from_dust_smelting')
            event.blasting(ingot, dust, 0.35, 100).id('beyond_entropy:unification/' + name + '_ingot_from_dust_blasting')
        }
    }

    console.info('[Beyond Entropy] Material output unification applied.')
})
