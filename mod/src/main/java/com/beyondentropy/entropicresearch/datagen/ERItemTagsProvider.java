package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public final class ERItemTagsProvider extends ItemTagsProvider {
    public ERItemTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            CompletableFuture<TagLookup<Block>> blockTags,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, blockTags, EntropicResearch.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (MaterialEntry material : ERMaterials.all()) {
            material.items().forEach((form, itemHolder) -> {
                TagKey<Item> specific = material.commonItemTag(form);
                TagKey<Item> parent = commonParentTag(form);
                tag(specific).add(itemHolder.get());
                tag(parent).addTag(specific);
            });

            material.blocks().forEach((form, blockHolder) -> {
                TagKey<Item> specific = material.commonItemTag(form);
                TagKey<Item> parent = commonParentTag(form);
                tag(specific).add(blockHolder.asItem());
                tag(parent).addTag(specific);
            });
        }
    }

    private static TagKey<Item> commonParentTag(MaterialForm form) {
        return TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("c", form.commonTagFolder())
        );
    }
}
