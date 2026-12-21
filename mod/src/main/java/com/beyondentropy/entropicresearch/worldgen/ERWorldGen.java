package com.beyondentropy.entropicresearch.worldgen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Worldgen data-driven de l'étain dans l'Overworld (T0).
 */
public final class ERWorldGen {
    public static final ResourceKey<ConfiguredFeature<?, ?>> TIN_ORE_CONFIGURED = ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            EntropicResearch.id("tin_ore")
    );

    public static final ResourceKey<PlacedFeature> TIN_ORE_PLACED = ResourceKey.create(
            Registries.PLACED_FEATURE,
            EntropicResearch.id("tin_ore")
    );

    public static final ResourceKey<BiomeModifier> ADD_TIN_ORE = ResourceKey.create(
            NeoForgeRegistries.Keys.BIOME_MODIFIERS,
            EntropicResearch.id("add_tin_ore")
    );

    private ERWorldGen() {}

    public static void bootstrapConfiguredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        var stoneRule = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        var deepslateRule = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        List<OreConfiguration.TargetBlockState> targets = List.of(
                OreConfiguration.target(
                        stoneRule,
                        ERMaterials.TIN.requireBlock(MaterialForm.ORE).get().defaultBlockState()
                ),
                OreConfiguration.target(
                        deepslateRule,
                        ERMaterials.TIN.requireBlock(MaterialForm.DEEPSLATE_ORE).get().defaultBlockState()
                )
        );

        context.register(TIN_ORE_CONFIGURED, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(targets, 9)));
    }

    public static void bootstrapPlacedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(
                TIN_ORE_PLACED,
                new PlacedFeature(
                        configured.getOrThrow(TIN_ORE_CONFIGURED),
                        List.of(
                                CountPlacement.of(12),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.triangle(
                                        VerticalAnchor.absolute(-16),
                                        VerticalAnchor.absolute(96)
                                ),
                                BiomeFilter.biome()
                        )
                )
        );
    }

    public static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);

        context.register(
                ADD_TIN_ORE,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(placed.getOrThrow(TIN_ORE_PLACED)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );
    }
}
