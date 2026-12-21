package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class ERDataGenerators {
    private ERDataGenerators() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        // --- Data serveur (tags, loot tables, recettes, advancements) ---
        ERBlockTagsProvider blockTags = new ERBlockTagsProvider(packOutput, lookupProvider, existingFileHelper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(
                event.includeServer(),
                new ERItemTagsProvider(packOutput, lookupProvider, blockTags.contentsGetter(), existingFileHelper)
        );
        generator.addProvider(
                event.includeServer(),
                new ERFluidTagsProvider(packOutput, lookupProvider, existingFileHelper)
        );
        generator.addProvider(
                event.includeServer(),
                new LootTableProvider(
                        packOutput,
                        Collections.emptySet(),
                        List.of(new LootTableProvider.SubProviderEntry(
                                ERBlockLootTableProvider::new,
                                LootContextParamSets.BLOCK
                        )),
                        lookupProvider
                )
        );
        generator.addProvider(event.includeServer(), new ERRecipeProvider(packOutput, lookupProvider));
        generator.addProvider(event.includeServer(), new ERAdvancementProvider(packOutput, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new ERWorldGenProvider(packOutput, lookupProvider));

        // --- Assets client (blockstates, modèles blocs & items, traductions EN/FR) ---
        generator.addProvider(event.includeClient(), new ERBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new ERItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new ERLanguageProvider(packOutput, "en_us"));
        generator.addProvider(event.includeClient(), new ERLanguageProvider(packOutput, "fr_fr"));
    }
}
