package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.HashSet;
import java.util.Set;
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
            Set<TagKey<Item>> linkedSpecificTags = new HashSet<>();
            material.items().forEach((form, itemHolder) -> {
                TagKey<Item> specific = material.commonItemTag(form);
                TagKey<Item> parent = commonParentTag(form);
                tag(specific).add(itemHolder.get());
                if (linkedSpecificTags.add(specific)) {
                    tag(parent).addTag(specific);
                }
            });

            material.blocks().forEach((form, blockHolder) -> {
                TagKey<Item> specific = material.commonItemTag(form);
                TagKey<Item> parent = commonParentTag(form);
                tag(specific).add(blockHolder.asItem());
                if (linkedSpecificTags.add(specific)) {
                    tag(parent).addTag(specific);
                }
            });
        }

        // Compatibilité directe AE2 / mods tiers pour le silicium (#c:silicon)
        tag(commonTag("silicon")).add(ERMaterials.SILICON.requireItem(MaterialForm.INGOT).get());

        // Tags #c:buckets et #c:buckets/<fluide> pour les 15 seaux de fluides d'Entropic Research
        registerBucketTag("steam", ERFluids.STEAM_BUCKET.get());
        registerBucketTag("chemical_solvent", ERFluids.SOLVENT_BUCKET.get());
        registerBucketTag("photoresist_resin", ERFluids.PHOTORESIST_BUCKET.get());
        registerBucketTag("lubricant_oil", ERFluids.LUBRICANT_BUCKET.get());
        registerBucketTag("cracked_hydrocarbon", ERFluids.CRACKED_HYDROCARBON_BUCKET.get());
        registerBucketTag("etching_acid", ERFluids.ETCHING_ACID_BUCKET.get());
        registerBucketTag("purified_coolant", ERFluids.PURIFIED_COOLANT_BUCKET.get());
        registerBucketTag("liquid_nitrogen", ERFluids.LIQUID_NITROGEN_BUCKET.get());
        registerBucketTag("nitrogen_gas", ERFluids.NITROGEN_GAS_BUCKET.get());
        registerBucketTag("liquid_helium", ERFluids.LIQUID_HELIUM_BUCKET.get());
        registerBucketTag("arcane_biomass", ERFluids.ARCANE_BIOMASS_BUCKET.get());
        registerBucketTag("quark_plasma", ERFluids.QUARK_PLASMA_BUCKET.get());
        registerBucketTag("temporal_fluid", ERFluids.TEMPORAL_FLUID_BUCKET.get());
        registerBucketTag("liquid_mana", ERFluids.LIQUID_MANA_BUCKET.get());
        registerBucketTag("liquid_source", ERFluids.LIQUID_SOURCE_BUCKET.get());

        // Tags de sols Botany Pots pour les terres fertiles améliorables (T1 -> T9)
        Item enriched = ERBlocks.ENRICHED_FARMLAND.asItem();
        Item catalytic = ERBlocks.CATALYTIC_FARMLAND.asItem();
        Item arcane = ERBlocks.ARCANE_FARMLAND.asItem();
        Item bioquantum = ERBlocks.BIOQUANTUM_FARMLAND.asItem();
        Item entropic = ERBlocks.ENTROPIC_FARMLAND.asItem();

        for (String soil : new String[]{"dirt", "moss", "mushroom"}) {
            tag(botanySoilTag(soil)).add(enriched, catalytic, arcane, bioquantum, entropic);
        }
        for (String soil : new String[]{"sand", "nether", "soul_sand"}) {
            tag(botanySoilTag(soil)).add(catalytic, arcane, bioquantum, entropic);
        }
        for (String soil : new String[]{"end", "sculk", "snow", "water", "jungle_log"}) {
            tag(botanySoilTag(soil)).add(arcane, bioquantum, entropic);
        }
    }

    private static TagKey<Item> botanySoilTag(String soil) {
        return TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("botanypots", "soil/" + soil)
        );
    }

    private void registerBucketTag(String fluidPath, Item bucketItem) {
        TagKey<Item> specific = commonTag("buckets/" + fluidPath);
        tag(specific).add(bucketItem);
        tag(commonTag("buckets")).addTag(specific);
    }

    private static TagKey<Item> commonTag(String path) {
        return TagKey.create(
                Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("c", path)
        );
    }

    private static TagKey<Item> commonParentTag(MaterialForm form) {
        return commonTag(form.commonTagFolder());
    }
}
