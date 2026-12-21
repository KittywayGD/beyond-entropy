package com.beyondentropy.entropicresearch.material;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public final class MaterialEntry {
    private final String id;
    private final String englishName;
    private final String frenchName;
    private final int harvestTier;
    private final Map<MaterialForm, DeferredItem<Item>> items;
    private final Map<MaterialForm, DeferredBlock<Block>> blocks;

    MaterialEntry(
            String id,
            String englishName,
            String frenchName,
            int harvestTier,
            Map<MaterialForm, DeferredItem<Item>> items,
            Map<MaterialForm, DeferredBlock<Block>> blocks
    ) {
        this.id = id;
        this.englishName = englishName;
        this.frenchName = frenchName;
        this.harvestTier = harvestTier;
        this.items = Collections.unmodifiableMap(new EnumMap<>(items));
        this.blocks = Collections.unmodifiableMap(new EnumMap<>(blocks));
    }

    public String id() {
        return id;
    }

    public String englishName() {
        return englishName;
    }

    public String frenchName() {
        return frenchName;
    }

    /**
     * 0 = wood/any pickaxe, 1 = stone, 2 = iron, 3 = diamond.
     */
    public int harvestTier() {
        return harvestTier;
    }

    public boolean hasItem(MaterialForm form) {
        return items.containsKey(form);
    }

    public boolean hasBlock(MaterialForm form) {
        return blocks.containsKey(form);
    }

    public Optional<DeferredItem<Item>> item(MaterialForm form) {
        return Optional.ofNullable(items.get(form));
    }

    public Optional<DeferredBlock<Block>> block(MaterialForm form) {
        return Optional.ofNullable(blocks.get(form));
    }

    public DeferredItem<Item> requireItem(MaterialForm form) {
        DeferredItem<Item> item = items.get(form);
        if (item == null) {
            throw new IllegalStateException("Material '" + id + "' does not define item form " + form);
        }
        return item;
    }

    public DeferredBlock<Block> requireBlock(MaterialForm form) {
        DeferredBlock<Block> block = blocks.get(form);
        if (block == null) {
            throw new IllegalStateException("Material '" + id + "' does not define block form " + form);
        }
        return block;
    }

    public Map<MaterialForm, DeferredItem<Item>> items() {
        return items;
    }

    public Map<MaterialForm, DeferredBlock<Block>> blocks() {
        return blocks;
    }

    public TagKey<Item> commonItemTag(MaterialForm form) {
        return TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("c", form.commonTagFolder() + "/" + id)
        );
    }

    public TagKey<Block> commonBlockTag(MaterialForm form) {
        return TagKey.create(
                Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath("c", form.commonTagFolder() + "/" + id)
        );
    }
}
