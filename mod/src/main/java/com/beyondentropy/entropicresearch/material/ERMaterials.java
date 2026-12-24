package com.beyondentropy.entropicresearch.material;

import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registre déclaratif des matériaux d'Entropic Research (CORE-02).
 * Chaque matériau génère uniquement les formes absentes de vanilla,
 * puis alimente automatiquement le DataGen (tags c:, loot tables, recettes, traductions).
 */
public final class ERMaterials {
    private static final Map<String, MaterialEntry> ALL = new LinkedHashMap<>();

    // --- T0-T1 : Métallurgie primitive & vapeur ---
    public static final MaterialEntry TIN = register(
            "tin", "Tin", "Étain", 1, MapColor.COLOR_LIGHT_GRAY,
            MaterialForm.RAW, MaterialForm.INGOT, MaterialForm.NUGGET, MaterialForm.DUST,
            MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR,
            MaterialForm.STORAGE_BLOCK, MaterialForm.ORE, MaterialForm.DEEPSLATE_ORE
    );

    public static final MaterialEntry BRONZE = register(
            "bronze", "Bronze", "Bronze", 1, MapColor.COLOR_ORANGE,
            MaterialForm.INGOT, MaterialForm.NUGGET, MaterialForm.DUST,
            MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR,
            MaterialForm.STORAGE_BLOCK
    );

    public static final MaterialEntry CAST_IRON = register(
            "cast_iron", "Cast Iron", "Fonte", 1, MapColor.COLOR_GRAY,
            MaterialForm.INGOT, MaterialForm.NUGGET, MaterialForm.DUST,
            MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.STORAGE_BLOCK
    );

    public static final MaterialEntry STEEL = register(
            "steel", "Steel", "Acier", 2, MapColor.METAL,
            MaterialForm.INGOT, MaterialForm.NUGGET, MaterialForm.DUST,
            MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR,
            MaterialForm.STORAGE_BLOCK
    );

    // --- Compléments industriels pour les métaux vanilla (zéro doublon avec vanilla) ---
    public static final MaterialEntry COPPER = register(
            "copper", "Copper", "Cuivre", 1, MapColor.COLOR_ORANGE,
            MaterialForm.DUST, MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR
    );

    public static final MaterialEntry IRON = register(
            "iron", "Iron", "Fer", 1, MapColor.METAL,
            MaterialForm.DUST, MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR
    );

    public static final MaterialEntry GOLD = register(
            "gold", "Gold", "Or", 2, MapColor.GOLD,
            MaterialForm.DUST, MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR
    );

    // --- Préparation T2-T4 : Électronique / Silicium ---
    public static final MaterialEntry SILICON = register(
            "silicon", "Silicon", "Silicium", 2, MapColor.COLOR_BLACK,
            MaterialForm.DUST, MaterialForm.INGOT, MaterialForm.PLATE
    );

    // --- Phase B (T3-T6) : Métallurgie haute température & revêtements évolutifs ---
    public static final MaterialEntry TITANIUM = register(
            "titanium", "Titanium", "Titane", 3, MapColor.COLOR_LIGHT_BLUE,
            MaterialForm.INGOT, MaterialForm.NUGGET, MaterialForm.DUST,
            MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR,
            MaterialForm.STORAGE_BLOCK
    );

    // --- Phase C (T6-T9) : Cryogénie, supraconductivité & physique des particules ---
    public static final MaterialEntry SUPERCONDUCTOR_ALLOY = register(
            "superconductor_alloy", "Superconducting Alloy", "Alliage supraconducteur", 3, MapColor.COLOR_CYAN,
            MaterialForm.INGOT, MaterialForm.NUGGET, MaterialForm.DUST,
            MaterialForm.PLATE, MaterialForm.ROD, MaterialForm.GEAR,
            MaterialForm.STORAGE_BLOCK
    );

    private ERMaterials() {}

    private static MaterialEntry register(
            String id,
            String englishName,
            String frenchName,
            int harvestTier,
            MapColor mapColor,
            MaterialForm... forms
    ) {
        Map<MaterialForm, DeferredItem<Item>> items = new EnumMap<>(MaterialForm.class);
        Map<MaterialForm, DeferredBlock<Block>> blocks = new EnumMap<>(MaterialForm.class);

        for (MaterialForm form : forms) {
            String registryName = form.registryName(id);
            if (form.isBlockForm()) {
                DeferredBlock<Block> block = ERBlocks.registerBlockWithItem(
                        registryName,
                        () -> new Block(blockPropertiesFor(form, mapColor))
                );
                blocks.put(form, block);
            } else {
                DeferredItem<Item> item = ERItems.ITEMS.registerSimpleItem(registryName);
                items.put(form, item);
            }
        }

        MaterialEntry entry = new MaterialEntry(id, englishName, frenchName, harvestTier, items, blocks);
        ALL.put(id, entry);
        return entry;
    }

    private static BlockBehaviour.Properties blockPropertiesFor(MaterialForm form, MapColor mapColor) {
        return switch (form) {
            case STORAGE_BLOCK -> BlockBehaviour.Properties.of()
                    .mapColor(mapColor)
                    .strength(5.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL);
            case DEEPSLATE_ORE -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(4.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE);
            case ORE -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE);
            default -> throw new IllegalArgumentException("Not a block form: " + form);
        };
    }

    public static Collection<MaterialEntry> all() {
        return Collections.unmodifiableCollection(ALL.values());
    }

    /**
     * Force le chargement statique de la classe lors de l'initialisation du mod.
     */
    public static void bootstrap() {
        // Trigger static initialization before DeferredRegister registration completes.
    }
}
