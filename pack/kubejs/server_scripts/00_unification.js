// Beyond Entropy — Unification des matériaux & tags #c: (MOD-05)
// Priorise Entropic Research comme matériau canonique pour éviter les doublons
// avec Mekanism, Ad Astra, Productive Bees, etc.

ServerEvents.recipes(event => {
    const preferredMaterials = [
        { tag: '#c:raw_materials/tin', item: 'entropic_research:raw_tin' },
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
        { tag: '#c:plates/gold', item: 'entropic_research:gold_plate' },
        { tag: '#c:plates/tin', item: 'entropic_research:tin_plate' },
        { tag: '#c:plates/bronze', item: 'entropic_research:bronze_plate' },
        { tag: '#c:plates/steel', item: 'entropic_research:steel_plate' },
        { tag: '#c:rods/iron', item: 'entropic_research:iron_rod' },
        { tag: '#c:rods/steel', item: 'entropic_research:steel_rod' },
        { tag: '#c:nuggets/tin', item: 'entropic_research:tin_nugget' },
        { tag: '#c:nuggets/bronze', item: 'entropic_research:bronze_nugget' },
        { tag: '#c:nuggets/steel', item: 'entropic_research:steel_nugget' },
        { tag: '#c:storage_blocks/tin', item: 'entropic_research:tin_block' },
        { tag: '#c:storage_blocks/bronze', item: 'entropic_research:bronze_block' },
        { tag: '#c:storage_blocks/steel', item: 'entropic_research:steel_block' },
        { tag: '#c:storage_blocks/cast_iron', item: 'entropic_research:cast_iron_block' }
    ]

    // Unifie uniquement les types de recettes vanilla supportés nativement par KubeJS 7
    // et exclut entropic_research (déjà canonique) afin de ne jamais altérer ni corrompre
    // les recettes codec personnalisées (Broyeur, Presse mécanique, Haut-Fourneau, etc.).
    const safeUnifyTypes = [
        'minecraft:crafting_shaped',
        'minecraft:crafting_shapeless',
        'minecraft:smelting',
        'minecraft:blasting',
        'minecraft:smoking',
        'minecraft:campfire_cooking',
        'minecraft:stonecutting'
    ]

    for (const entry of preferredMaterials) {
        if (Item.exists(entry.item)) {
            for (const recipeType of safeUnifyTypes) {
                event.replaceOutput({ type: recipeType, not: { mod: 'entropic_research' } }, entry.tag, entry.item)
            }
        }
    }

    // Corrige les recettes tierces qui référencent un item spécifique plutôt que le tag #c:
    // (ex. Ad Astra demande ad_astra:iron_rod / ad_astra:steel_rod alors que les sorties sont
    //  unifiées vers entropic_research:iron_rod / entropic_research:steel_rod).
    const hardcodedInputFixes = [
        { from: 'ad_astra:iron_rod', to: '#c:rods/iron' },
        { from: 'ad_astra:steel_rod', to: '#c:rods/steel' }
    ]

    for (const fix of hardcodedInputFixes) {
        if (Item.exists(fix.from)) {
            for (const recipeType of safeUnifyTypes) {
                event.replaceInput({ type: recipeType, not: { mod: 'entropic_research' } }, fix.from, fix.to)
            }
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
            event.smelting(ingot, dust).xp(0.35).cookingTime(200).id('beyond_entropy:unification/' + name + '_ingot_from_dust_smelting')
            event.blasting(ingot, dust).xp(0.35).cookingTime(100).id('beyond_entropy:unification/' + name + '_ingot_from_dust_blasting')
        }
    }

    console.info('[Beyond Entropy] Material output unification applied.')
})
