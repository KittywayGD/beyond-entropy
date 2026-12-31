package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialEntry;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.BlastFurnaceRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.ChemicalReactorRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.CleanroomRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.ConvergenceRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.DistillationRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.EntropyReversalRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.FluidWashingRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.MultiblockRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.PlasmaSynthesisRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.ProcessingRecipeBuilder;
import com.beyondentropy.entropicresearch.recipe.SieveRecipeBuilder;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

public final class ERRecipeProvider extends RecipeProvider implements IConditionBuilder {
    // Alliages/métaux haute température verrouillés derrière le Haut-Fourneau ou machines avancées :
    // interdire la fonte vanilla poussière -> lingot évite tout bypass de progression (M1).
    private static final Set<String> BLAST_FURNACE_ONLY_DUST_SMELTING = Set.of(
            "cast_iron",
            "steel",
            "titanium",
            "superconductor_alloy"
    );

    public ERRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        buildStarterRecipes(output);
        for (MaterialEntry material : ERMaterials.all()) {
            buildMaterialRecipes(output, material);
        }
    }

    private void buildStarterRecipes(RecipeOutput output) {
        // Marteau de forge T0 (amorçage poussières 1:1 et plaques 2:1 avant le Broyeur et la Presse)
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ERItems.FORGE_HAMMER.get())
                .define('I', Items.IRON_INGOT)
                .define('S', Items.STICK)
                .pattern("III")
                .pattern("ISI")
                .pattern(" S ")
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(output, EntropicResearch.id("crafting/forge_hammer"));

        // Tamis entropique T0 (Skyblock : fonctionne à la main ou automatisé à 20 FE/t)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ENTROPIC_SIEVE.get())
                .define('P', ItemTags.PLANKS)
                .define('S', Items.STICK)
                .define('F', Items.STRING)
                .pattern("PFP")
                .pattern("PFP")
                .pattern("S S")
                .unlockedBy("has_planks", has(ItemTags.PLANKS))
                .save(output, EntropicResearch.id("crafting/entropic_sieve"));

        // Boucle Skyblock T0 : Cobble -> Gravier -> Sable -> Poussière minérale (Marteau + Broyeur) -> Argile
        hammerCrush(output, Items.COBBLESTONE, Items.GRAVEL, "gravel_from_cobble_hammer");
        hammerCrush(output, Items.GRAVEL, Items.SAND, "sand_from_gravel_hammer");
        hammerCrush(output, Items.SAND, ERBlocks.CRUSHED_DUST.get(), "crushed_dust_from_sand_hammer");

        ProcessingRecipeBuilder.crusher()
                .input(Items.COBBLESTONE, 1)
                .output(Items.GRAVEL, 1)
                .duration(40)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/gravel_from_cobble"));
        ProcessingRecipeBuilder.crusher()
                .input(Items.GRAVEL, 1)
                .output(Items.SAND, 1)
                .duration(40)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/sand_from_gravel"));
        ProcessingRecipeBuilder.crusher()
                .input(Items.SAND, 1)
                .output(ERBlocks.CRUSHED_DUST.get(), 1)
                .output(ERMaterials.SILICON.requireItem(MaterialForm.DUST).get(), 1, 0.50F)
                .duration(40)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/crushed_dust_from_sand"));

        FluidWashingRecipeBuilder.create()
                .input(ERBlocks.CRUSHED_DUST.get(), 1)
                .fluid(Fluids.WATER, 250)
                .output(Items.CLAY_BALL, 4)
                .duration(60)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("fluid_washing/clay_from_crushed_dust"));

        // Tables de tamisage Skyblock (enrichies par KubeJS pour AE2 / Mekanism / Botania / Ars / Bees)
        SieveRecipeBuilder.of(Items.DIRT)
                .drop(Items.COBBLESTONE, 2, 1.0F)
                .drop(Items.OAK_SAPLING, 0.25F)
                .drop(Items.SPRUCE_SAPLING, 0.15F)
                .drop(Items.BIRCH_SAPLING, 0.15F)
                .drop(Items.WHEAT_SEEDS, 0.30F)
                .drop(Items.SUGAR_CANE, 0.15F)
                .drop(Items.BONE_MEAL, 0.25F)
                .drop(Items.STRING, 0.20F)
                .save(output, EntropicResearch.id("sieving/dirt"));

        SieveRecipeBuilder.of(Items.GRAVEL)
                .drop(Items.RAW_IRON, 0.30F)
                .drop(Items.RAW_COPPER, 0.30F)
                .drop(ERMaterials.TIN.requireItem(MaterialForm.RAW).get(), 0.25F)
                .drop(Items.COAL, 0.30F)
                .drop(Items.FLINT, 0.25F)
                .drop(Items.LAPIS_LAZULI, 0.12F)
                .drop(Items.DIAMOND, 0.025F)
                .drop(Items.EMERALD, 0.02F)
                .save(output, EntropicResearch.id("sieving/gravel"));

        SieveRecipeBuilder.of(Items.SAND)
                .drop(Items.RAW_GOLD, 0.32F)
                .drop(Items.RAW_COPPER, 0.30F)
                .drop(ERMaterials.TIN.requireItem(MaterialForm.RAW).get(), 0.28F)
                .drop(Items.QUARTZ, 0.28F)
                .drop(Items.CACTUS, 0.12F)
                .drop(Items.KELP, 0.12F)
                .drop(Items.COCOA_BEANS, 0.10F)
                .save(output, EntropicResearch.id("sieving/sand"));

        SieveRecipeBuilder.of(ERBlocks.CRUSHED_DUST.get())
                .drop(Items.REDSTONE, 0.55F)
                .drop(Items.CLAY_BALL, 2, 0.50F)
                .drop(Items.BONE_MEAL, 0.40F)
                .drop(Items.GLOWSTONE_DUST, 0.30F)
                .drop(Items.GUNPOWDER, 0.25F)
                .drop(Items.AMETHYST_SHARD, 0.18F)
                .drop(Items.BLAZE_POWDER, 0.12F)
                .save(output, EntropicResearch.id("sieving/crushed_dust"));

        SieveRecipeBuilder.of(Items.SOUL_SAND)
                .drop(Items.QUARTZ, 2, 0.55F)
                .drop(Items.GLOWSTONE_DUST, 0.30F)
                .drop(Items.NETHER_WART, 0.22F)
                .drop(Items.BLAZE_POWDER, 0.20F)
                .drop(Items.GHAST_TEAR, 0.08F)
                .save(output, EntropicResearch.id("sieving/soul_sand"));

        // Constructeur de multiblocks T1 -> Endgame (assemble automatiquement les multiblocks depuis l'inventaire)
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ERItems.MULTIBLOCK_BUILDER.get())
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT))
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .define('S', Items.STICK)
                .pattern(" BR")
                .pattern(" IB")
                .pattern("S  ")
                .unlockedBy("has_bronze_ingot", has(ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT)))
                .save(output, EntropicResearch.id("crafting/multiblock_builder"));

        // Broyage manuel T0 au marteau (1:1 -> permet de fabriquer le premier bronze sans machine)
        hammerCrush(output, Items.RAW_COPPER, ERMaterials.COPPER.requireItem(MaterialForm.DUST).get(), "copper_dust_hammer");
        hammerCrush(output, ERMaterials.TIN.requireItem(MaterialForm.RAW).get(), ERMaterials.TIN.requireItem(MaterialForm.DUST).get(), "tin_dust_hammer");
        hammerCrush(output, Items.RAW_IRON, ERMaterials.IRON.requireItem(MaterialForm.DUST).get(), "iron_dust_hammer");

        // Martelage manuel T0 de plaques (2 lingots -> 1 plaque ; la Presse passe à 1:1 !)
        hammerPlate(output, ERMaterials.IRON, "iron");
        hammerPlate(output, ERMaterials.COPPER, "copper");
        hammerPlate(output, ERMaterials.TIN, "tin");
        hammerPlate(output, ERMaterials.BRONZE, "bronze");
        hammerPlate(output, ERMaterials.STEEL, "steel");

        // Alliage de bronze en poudre (3 cuivre + 1 étain -> 4 bronze)
        ShapelessRecipeBuilder.shapeless(
                        RecipeCategory.MISC,
                        ERMaterials.BRONZE.requireItem(MaterialForm.DUST).get(),
                        4
                )
                .requires(Ingredient.of(ERMaterials.COPPER.commonItemTag(MaterialForm.DUST)), 3)
                .requires(Ingredient.of(ERMaterials.TIN.commonItemTag(MaterialForm.DUST)), 1)
                .unlockedBy("has_tin_dust", has(ERMaterials.TIN.commonItemTag(MaterialForm.DUST)))
                .save(output, EntropicResearch.id("crafting/bronze_dust_blend"));

        // Firebrick Casing (base du haut-fourneau multiblock et des machines T0-T1)
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ERBlocks.FIREBRICK_CASING.get(), 2)
                .define('B', Items.BRICK)
                .define('C', Items.CLAY_BALL)
                .pattern("BCB")
                .pattern("CBC")
                .pattern("BCB")
                .unlockedBy("has_brick", has(Items.BRICK))
                .save(output, EntropicResearch.id("crafting/firebrick_casing"));

        // Générateur à combustible solide (source FE autonome T0-T1)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.SOLID_GENERATOR.get())
                .define('I', ERMaterials.IRON.commonItemTag(MaterialForm.PLATE))
                .define('C', Items.COPPER_INGOT)
                .define('F', Items.FURNACE)
                .define('B', ERBlocks.FIREBRICK_CASING.get())
                .pattern("ICI")
                .pattern("BFB")
                .pattern("ICI")
                .unlockedBy("has_iron_plate", has(ERMaterials.IRON.commonItemTag(MaterialForm.PLATE)))
                .save(output, EntropicResearch.id("crafting/solid_generator"));

        // Broyeur (2x poussières + sous-produits)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CRUSHER.get())
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT))
                .define('F', Items.FLINT)
                .define('P', Items.PISTON)
                .define('C', ERBlocks.FIREBRICK_CASING.get())
                .pattern("BFB")
                .pattern("PCP")
                .pattern("BBB")
                .unlockedBy("has_bronze_ingot", has(ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT)))
                .save(output, EntropicResearch.id("crafting/crusher"));

        // Recettes de Broyeur sur minerais bruts (2x poussières + sous-produit probabiliste) + Silicium
        ProcessingRecipeBuilder.crusher()
                .input(Items.RAW_COPPER, 1)
                .output(ERMaterials.COPPER.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.TIN.requireItem(MaterialForm.DUST).get(), 1, 0.15F)
                .duration(120)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/raw_copper"));

        ProcessingRecipeBuilder.crusher()
                .input(ERMaterials.TIN.commonItemTag(MaterialForm.RAW), 1)
                .output(ERMaterials.TIN.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.IRON.requireItem(MaterialForm.DUST).get(), 1, 0.15F)
                .duration(120)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/raw_tin"));

        ProcessingRecipeBuilder.crusher()
                .input(Items.RAW_IRON, 1)
                .output(ERMaterials.IRON.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.TIN.requireItem(MaterialForm.DUST).get(), 1, 0.10F)
                .duration(120)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/raw_iron"));

        ProcessingRecipeBuilder.crusher()
                .input(Items.RAW_GOLD, 1)
                .output(ERMaterials.GOLD.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.COPPER.requireItem(MaterialForm.DUST).get(), 1, 0.10F)
                .duration(120)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/raw_gold"));

        ProcessingRecipeBuilder.crusher()
                .input(Items.QUARTZ, 1)
                .output(ERMaterials.SILICON.requireItem(MaterialForm.DUST).get(), 1)
                .duration(100)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("crushing/silicon_from_quartz"));

        // Presse mécanique (première machine mono-bloc de référence)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.MECHANICAL_PRESS.get())
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT))
                .define('I', Items.IRON_INGOT)
                .define('P', Items.PISTON)
                .define('C', ERBlocks.FIREBRICK_CASING.get())
                .pattern("BPB")
                .pattern("ICI")
                .pattern("BBB")
                .unlockedBy("has_bronze_ingot", has(ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT)))
                .save(output, EntropicResearch.id("crafting/mechanical_press"));

        // Banc de recherche
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.RESEARCH_BENCH.get())
                .define('P', ItemTags.PLANKS)
                .define('B', Items.PAPER)
                .define('C', ERMaterials.COPPER.commonItemTag(MaterialForm.INGOT))
                .define('T', Items.CRAFTING_TABLE)
                .pattern("CBC")
                .pattern("PTP")
                .pattern("P P")
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output, EntropicResearch.id("crafting/research_bench"));

        // Contrôleur & Ports du Haut-Fourneau multiblock
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.BLAST_FURNACE_CONTROLLER.get())
                .define('F', ERBlocks.FIREBRICK_CASING.get())
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE))
                .define('R', Items.BLAST_FURNACE)
                .pattern("FBF")
                .pattern("BRB")
                .pattern("FBF")
                .unlockedBy("has_firebrick_casing", has(ERBlocks.FIREBRICK_CASING.get()))
                .save(output, EntropicResearch.id("crafting/blast_furnace_controller"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ITEM_INPUT_PORT.get())
                .define('F', ERBlocks.FIREBRICK_CASING.get())
                .define('H', Items.HOPPER)
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT))
                .pattern(" B ")
                .pattern("FHF")
                .pattern(" B ")
                .unlockedBy("has_firebrick_casing", has(ERBlocks.FIREBRICK_CASING.get()))
                .save(output, EntropicResearch.id("crafting/item_input_port"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ITEM_OUTPUT_PORT.get())
                .define('F', ERBlocks.FIREBRICK_CASING.get())
                .define('C', Items.CHEST)
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT))
                .pattern(" B ")
                .pattern("FCF")
                .pattern(" B ")
                .unlockedBy("has_firebrick_casing", has(ERBlocks.FIREBRICK_CASING.get()))
                .save(output, EntropicResearch.id("crafting/item_output_port"));

        // Recettes de Haut-Fourneau multiblock (T1 : Bronze, Fonte, Acier)
        BlastFurnaceRecipeBuilder.create()
                .input(ERMaterials.COPPER.commonItemTag(MaterialForm.INGOT), 3)
                .input(ERMaterials.TIN.commonItemTag(MaterialForm.INGOT), 1)
                .output(ERMaterials.BRONZE.requireItem(MaterialForm.INGOT).get(), 4)
                .duration(120)
                .minTemperature(600)
                .save(output, EntropicResearch.id("blast_furnace/bronze_ingot"));

        BlastFurnaceRecipeBuilder.create()
                .input(ERMaterials.IRON.commonItemTag(MaterialForm.INGOT), 1)
                .input(ItemTags.COALS, 1)
                .output(ERMaterials.CAST_IRON.requireItem(MaterialForm.INGOT).get(), 1)
                .duration(160)
                .minTemperature(900)
                .save(output, EntropicResearch.id("blast_furnace/cast_iron_ingot"));

        BlastFurnaceRecipeBuilder.create()
                .input(ERMaterials.CAST_IRON.commonItemTag(MaterialForm.INGOT), 1)
                .input(ItemTags.COALS, 2)
                .output(ERMaterials.STEEL.requireItem(MaterialForm.INGOT).get(), 1)
                .duration(240)
                .minTemperature(1200)
                .save(output, EntropicResearch.id("blast_furnace/steel_ingot"));

        // Recettes évoluées du Haut-Fourneau (Grades structurels T3 & T5 — Phase B)
        BlastFurnaceRecipeBuilder.create()
                .input(ERMaterials.TITANIUM.commonItemTag(MaterialForm.DUST), 1)
                .input(ItemTags.COALS, 2)
                .output(ERMaterials.TITANIUM.requireItem(MaterialForm.INGOT).get(), 1)
                .duration(220)
                .minTemperature(1400)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("blast_furnace/titanium_ingot"));

        BlastFurnaceRecipeBuilder.create()
                .input(ERMaterials.SILICON.commonItemTag(MaterialForm.INGOT), 2)
                .input(Items.QUARTZ, 2)
                .output(ERItems.HIGH_PURITY_SILICON_INGOT.get(), 2)
                .duration(200)
                .minTemperature(1500)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("blast_furnace/high_purity_silicon"));

        BlastFurnaceRecipeBuilder.create()
                .input(ERMaterials.IRON.commonItemTag(MaterialForm.INGOT), 2)
                .input(ItemTags.COALS, 2)
                .output(ERMaterials.STEEL.requireItem(MaterialForm.INGOT).get(), 2)
                .duration(160)
                .minTemperature(1400)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("blast_furnace/direct_steel_t3"));

        BlastFurnaceRecipeBuilder.create()
                .input(ERMaterials.SILICON.commonItemTag(MaterialForm.DUST), 4)
                .input(ERMaterials.TITANIUM.commonItemTag(MaterialForm.DUST), 1)
                .output(ERItems.HIGH_PURITY_SILICON_INGOT.get(), 4)
                .duration(180)
                .minTemperature(2000)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("blast_furnace/high_purity_silicon_ceramic_t5"));

        // --- Machines T1 Vapeur & Fluides ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.WATER_PUMP.get())
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE))
                .define('G', ERMaterials.COPPER.commonItemTag(MaterialForm.GEAR))
                .define('W', Items.WATER_BUCKET)
                .define('C', ERBlocks.FIREBRICK_CASING.get())
                .pattern("BGB")
                .pattern("WCW")
                .pattern("BBB")
                .unlockedBy("has_bronze_plate", has(ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE)))
                .save(output, EntropicResearch.id("crafting/water_pump"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.STEAM_BOILER.get())
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE))
                .define('C', ERBlocks.FIREBRICK_CASING.get())
                .define('K', Items.BUCKET)
                .define('F', Items.FURNACE)
                .pattern("BKB")
                .pattern("CFC")
                .pattern("BCB")
                .unlockedBy("has_bronze_plate", has(ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE)))
                .save(output, EntropicResearch.id("crafting/steam_boiler"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.STEAM_TURBINE.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('G', ERMaterials.BRONZE.commonItemTag(MaterialForm.GEAR))
                .define('C', ERMaterials.COPPER.commonItemTag(MaterialForm.ROD))
                .define('F', ERBlocks.FIREBRICK_CASING.get())
                .pattern("SCS")
                .pattern("GFG")
                .pattern("SCS")
                .unlockedBy("has_steel_plate", has(ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE)))
                .save(output, EntropicResearch.id("crafting/steam_turbine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.FLUID_WASHER.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.GEAR))
                .define('K', Items.BUCKET)
                .define('C', ERBlocks.CRUSHER.get())
                .pattern("SKS")
                .pattern("BCB")
                .pattern("SSS")
                .unlockedBy("has_steel_plate", has(ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE)))
                .save(output, EntropicResearch.id("crafting/fluid_washer"));

        // Recettes de Laveur à fluides T1 (meilleurs sous-produits + Silicium garanti)
        FluidWashingRecipeBuilder.create()
                .input(Items.RAW_COPPER, 1)
                .fluid(Fluids.WATER, 250)
                .output(ERMaterials.COPPER.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.TIN.requireItem(MaterialForm.DUST).get(), 1, 0.50F)
                .duration(120)
                .energyPerTick(30)
                .save(output, EntropicResearch.id("fluid_washing/raw_copper"));

        FluidWashingRecipeBuilder.create()
                .input(ERMaterials.TIN.commonItemTag(MaterialForm.RAW), 1)
                .fluid(Fluids.WATER, 250)
                .output(ERMaterials.TIN.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.IRON.requireItem(MaterialForm.DUST).get(), 1, 0.50F)
                .duration(120)
                .energyPerTick(30)
                .save(output, EntropicResearch.id("fluid_washing/raw_tin"));

        FluidWashingRecipeBuilder.create()
                .input(Items.RAW_IRON, 1)
                .fluid(Fluids.WATER, 250)
                .output(ERMaterials.IRON.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.TIN.requireItem(MaterialForm.DUST).get(), 1, 0.50F)
                .duration(120)
                .energyPerTick(30)
                .save(output, EntropicResearch.id("fluid_washing/raw_iron"));

        FluidWashingRecipeBuilder.create()
                .input(Items.RAW_GOLD, 1)
                .fluid(Fluids.WATER, 250)
                .output(ERMaterials.GOLD.requireItem(MaterialForm.DUST).get(), 2)
                .output(ERMaterials.COPPER.requireItem(MaterialForm.DUST).get(), 1, 0.50F)
                .duration(120)
                .energyPerTick(30)
                .save(output, EntropicResearch.id("fluid_washing/raw_gold"));

        FluidWashingRecipeBuilder.create()
                .input(Items.SAND, 1)
                .fluid(Fluids.WATER, 250)
                .output(ERMaterials.SILICON.requireItem(MaterialForm.DUST).get(), 1)
                .duration(100)
                .energyPerTick(25)
                .save(output, EntropicResearch.id("fluid_washing/silicon_from_sand"));

        FluidWashingRecipeBuilder.create()
                .input(Items.GRAVEL, 1)
                .fluid(Fluids.WATER, 250)
                .output(Items.FLINT, 1)
                .output(Items.IRON_NUGGET, 2, 0.35F)
                .duration(80)
                .energyPerTick(20)
                .save(output, EntropicResearch.id("fluid_washing/gravel"));

        // --- T2 : Électrification & Assembleur de circuits (ELEC-01 / ELEC-06) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.COPPER_COIL.get(), 2)
                .define('C', ERMaterials.COPPER.commonItemTag(MaterialForm.ROD))
                .define('I', ERMaterials.IRON.commonItemTag(MaterialForm.ROD))
                .pattern(" C ")
                .pattern("CIC")
                .pattern(" C ")
                .unlockedBy("has_copper_rod", has(ERMaterials.COPPER.commonItemTag(MaterialForm.ROD)))
                .save(output, EntropicResearch.id("crafting/copper_coil"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.ELECTRIC_MOTOR.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('C', ERItems.COPPER_COIL.get())
                .define('R', ERMaterials.STEEL.commonItemTag(MaterialForm.ROD))
                .define('D', Items.REDSTONE)
                .pattern("SRS")
                .pattern("CDC")
                .pattern("SRS")
                .unlockedBy("has_copper_coil", has(ERItems.COPPER_COIL.get()))
                .save(output, EntropicResearch.id("crafting/electric_motor"));

        // Craft manuel T2 d'amorçage : 1 Circuit de base (l'Assembleur de circuits en donne 2 !)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.BASIC_CIRCUIT.get(), 1)
                .define('S', ERMaterials.SILICON.commonItemTag(MaterialForm.PLATE))
                .define('C', ERItems.COPPER_COIL.get())
                .define('R', Items.REDSTONE)
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE))
                .pattern("RCR")
                .pattern("BSB")
                .pattern("RCR")
                .unlockedBy("has_silicon_plate", has(ERMaterials.SILICON.commonItemTag(MaterialForm.PLATE)))
                .save(output, EntropicResearch.id("crafting/basic_circuit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CIRCUIT_ASSEMBLER.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('M', ERItems.ELECTRIC_MOTOR.get())
                .define('C', ERItems.BASIC_CIRCUIT.get())
                .define('P', ERBlocks.MECHANICAL_PRESS.get())
                .pattern("SCS")
                .pattern("MPM")
                .pattern("SSS")
                .unlockedBy("has_basic_circuit", has(ERItems.BASIC_CIRCUIT.get()))
                .save(output, EntropicResearch.id("crafting/circuit_assembler"));

        // Recettes de l'Assembleur de circuits (rendement x2 sur les circuits + moteurs automatisables)
        ProcessingRecipeBuilder.circuitAssembler()
                .input(ERMaterials.SILICON.commonItemTag(MaterialForm.PLATE), 1)
                .input(ERItems.COPPER_COIL.get(), 2)
                .output(ERItems.BASIC_CIRCUIT.get(), 2)
                .duration(120)
                .energyPerTick(60)
                .save(output, EntropicResearch.id("circuit_assembly/basic_circuit"));

        ProcessingRecipeBuilder.circuitAssembler()
                .input(ERItems.COPPER_COIL.get(), 2)
                .input(ERMaterials.STEEL.commonItemTag(MaterialForm.ROD), 1)
                .output(ERItems.ELECTRIC_MOTOR.get(), 1)
                .duration(100)
                .energyPerTick(50)
                .save(output, EntropicResearch.id("circuit_assembly/electric_motor"));

        // --- T3 : Chimie moléculaire, Polymères, ADN & Cœur neural ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CHEMICAL_REACTOR.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('G', Items.GLASS)
                .define('C', ERItems.BASIC_CIRCUIT.get())
                .define('M', ERItems.ELECTRIC_MOTOR.get())
                .define('B', Items.BUCKET)
                .pattern("SGS")
                .pattern("CMC")
                .pattern("SBS")
                .unlockedBy("has_basic_circuit", has(ERItems.BASIC_CIRCUIT.get()))
                .save(output, EntropicResearch.id("crafting/chemical_reactor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.DNA_SAMPLE_EMPTY.get(), 4)
                .define('G', Items.GLASS_PANE)
                .define('P', ERItems.POLYMER_PELLET.get())
                .pattern(" P ")
                .pattern("G G")
                .pattern(" G ")
                .unlockedBy("has_polymer_pellet", has(ERItems.POLYMER_PELLET.get()))
                .save(output, EntropicResearch.id("crafting/dna_sample_empty"));

        // Feuilles de polymère à la Presse mécanique
        ProcessingRecipeBuilder.mechanicalPress()
                .input(ERItems.POLYMER_PELLET.get(), 2)
                .output(ERItems.POLYMER_SHEET.get(), 1)
                .duration(100)
                .energyPerTick(40)
                .save(output, EntropicResearch.id("mechanical_pressing/polymer_sheet"));

        // Cœur de données neurales à l'Assembleur de circuits (pont T2 -> T3 HNN & T5 AE2)
        ProcessingRecipeBuilder.circuitAssembler()
                .input(ERItems.BASIC_CIRCUIT.get(), 2)
                .input(ERItems.POLYMER_SHEET.get(), 1)
                .output(ERItems.NEURAL_DATA_CORE.get(), 1)
                .duration(160)
                .energyPerTick(80)
                .save(output, EntropicResearch.id("circuit_assembly/neural_data_core"));

        // Réacteur chimique T3 : Solvant + Catalyseur, Bio-Solvant (recyclage catalyseur), Polymères, Séquençage ADN
        ChemicalReactorRecipeBuilder.create()
                .input(ItemTags.COALS, 2)
                .input(Items.REDSTONE, 1)
                .fluidInput(Fluids.WATER, 1000)
                .output(ERItems.CHEMICAL_CATALYST.get(), 1)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 1000)
                .duration(160)
                .energyPerTick(80)
                .save(output, EntropicResearch.id("chemical_reaction/solvent_synthesis"));

        ChemicalReactorRecipeBuilder.create()
                .input(Items.SUGAR_CANE, 4)
                .input(ERItems.CHEMICAL_CATALYST.get(), 1)
                .fluidInput(Fluids.WATER, 1000)
                .output(ERItems.CHEMICAL_CATALYST.get(), 1)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 1000)
                .duration(140)
                .energyPerTick(60)
                .save(output, EntropicResearch.id("chemical_reaction/bio_solvent_catalyzed"));

        ChemicalReactorRecipeBuilder.create()
                .input(ItemTags.COALS, 2)
                .input(ERMaterials.SILICON.commonItemTag(MaterialForm.INGOT), 1)
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .output(ERItems.POLYMER_PELLET.get(), 4)
                .duration(140)
                .energyPerTick(80)
                .save(output, EntropicResearch.id("chemical_reaction/polymer_pellets"));

        // --- Ports multiblocks universels (Fluides & Énergie) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.FLUID_INPUT_PORT.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .define('B', Items.BUCKET)
                .define('P', ERItems.POLYMER_SHEET.get())
                .pattern(" P ")
                .pattern("CBC")
                .pattern(" P ")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/fluid_input_port"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.FLUID_OUTPUT_PORT.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .define('B', Items.BUCKET)
                .define('G', Items.GLASS)
                .pattern(" G ")
                .pattern("CBC")
                .pattern(" G ")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/fluid_output_port"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ENERGY_INPUT_PORT.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .define('K', ERItems.COPPER_COIL.get())
                .define('R', Items.REDSTONE_BLOCK)
                .pattern(" K ")
                .pattern("CRC")
                .pattern(" K ")
                .unlockedBy("has_copper_coil", has(ERItems.COPPER_COIL.get()))
                .save(output, EntropicResearch.id("crafting/energy_input_port"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.REDSTONE_PORT.get())
                .define('I', ERMaterials.IRON.commonItemTag(MaterialForm.PLATE))
                .define('R', Items.REDSTONE)
                .define('P', Items.REPEATER)
                .pattern("IRI")
                .pattern("RPR")
                .pattern("IRI")
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(output, EntropicResearch.id("crafting/redstone_port"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ELECTRIC_HEATER_PORT.get())
                .define('K', ERItems.COPPER_COIL.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('F', ERBlocks.FIREBRICK_CASING.get())
                .define('C', ERItems.BASIC_CIRCUIT.get())
                .define('R', Items.REDSTONE_BLOCK)
                .pattern("KSK")
                .pattern("FCF")
                .pattern("KRK")
                .unlockedBy("has_basic_circuit", has(ERItems.BASIC_CIRCUIT.get()))
                .save(output, EntropicResearch.id("crafting/electric_heater_port"));

        // --- Multiblock T3 : Tour de distillation 3x5x3 ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.INDUSTRIAL_STEEL_CASING.get(), 4)
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('R', ERMaterials.STEEL.commonItemTag(MaterialForm.ROD))
                .define('P', ERItems.POLYMER_SHEET.get())
                .pattern("SRS")
                .pattern("RPR")
                .pattern("SRS")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/industrial_steel_casing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.DISTILLATION_TOWER_CONTROLLER.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .define('B', ERItems.BASIC_CIRCUIT.get())
                .define('R', ERBlocks.CHEMICAL_REACTOR.get())
                .pattern("CBC")
                .pattern("BRB")
                .pattern("CBC")
                .unlockedBy("has_chemical_reactor", has(ERBlocks.CHEMICAL_REACTOR.get()))
                .save(output, EntropicResearch.id("crafting/distillation_tower_controller"));

        DistillationRecipeBuilder.create()
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 1000)
                .fluidOutput(ERFluids.PHOTORESIST_SOURCE.get(), 500)
                .fluidOutput(ERFluids.LUBRICANT_SOURCE.get(), 500)
                .itemOutput(ERItems.POLYMER_PELLET.get(), 2)
                .duration(160)
                .energyPerTick(160)
                .save(output, EntropicResearch.id("distillation/solvent_fractionation"));

        DistillationRecipeBuilder.create()
                .fluidInput(ERFluids.LUBRICANT_SOURCE.get(), 1000)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .fluidOutput(ERFluids.PHOTORESIST_SOURCE.get(), 250)
                .itemOutput(Items.COAL, 2)
                .duration(140)
                .energyPerTick(140)
                .save(output, EntropicResearch.id("distillation/lubricant_cracking"));

        DistillationRecipeBuilder.create()
                .fluidInput(ERFluids.STEAM_SOURCE.get(), 1000)
                .fluidOutput(Fluids.WATER, 1000)
                .itemOutput(ERMaterials.SILICON.requireItem(MaterialForm.DUST).get(), 1, 0.25F)
                .duration(100)
                .energyPerTick(80)
                .save(output, EntropicResearch.id("distillation/steam_condensation"));

        // --- Multiblock T4 : Salle blanche 5x4x5 & Microélectronique (Silicon Dreams) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CLEANROOM_CASING.get(), 4)
                .define('P', ERItems.POLYMER_SHEET.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('Q', Items.QUARTZ_BLOCK)
                .pattern("PSP")
                .pattern("SQS")
                .pattern("PSP")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/cleanroom_casing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CLEANROOM_GLASS.get(), 4)
                .define('G', Items.GLASS)
                .define('P', ERItems.POLYMER_SHEET.get())
                .pattern("GGG")
                .pattern("GPG")
                .pattern("GGG")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/cleanroom_glass"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CLEANROOM_CONTROLLER.get())
                .define('W', ERBlocks.CLEANROOM_CASING.get())
                .define('N', ERItems.NEURAL_DATA_CORE.get())
                .define('A', ERBlocks.CIRCUIT_ASSEMBLER.get())
                .pattern("WNW")
                .pattern("NAN")
                .pattern("WNW")
                .unlockedBy("has_neural_data_core", has(ERItems.NEURAL_DATA_CORE.get()))
                .save(output, EntropicResearch.id("crafting/cleanroom_controller"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.LITHOGRAPHY_MASK.get())
                .define('G', Items.GLASS_PANE)
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('B', ERItems.BASIC_CIRCUIT.get())
                .pattern("SGS")
                .pattern("GBG")
                .pattern("SGS")
                .unlockedBy("has_neural_data_core", has(ERItems.NEURAL_DATA_CORE.get()))
                .save(output, EntropicResearch.id("crafting/lithography_mask"));

        // Chaîne complète T4 Salle blanche : Boule -> Wafer -> Lithographie (masque recyclé) -> Die -> Microprocesseur T4
        CleanroomRecipeBuilder.create()
                .input(ERMaterials.SILICON.commonItemTag(MaterialForm.INGOT), 4)
                .input(ERItems.CHEMICAL_CATALYST.get(), 1)
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .output(ERItems.MONOCRYSTAL_SILICON_BOULE.get(), 1)
                .output(ERItems.CHEMICAL_CATALYST.get(), 1)
                .duration(200)
                .energyPerTick(240)
                .save(output, EntropicResearch.id("cleanroom/monocrystal_boule"));

        CleanroomRecipeBuilder.create()
                .input(ERItems.MONOCRYSTAL_SILICON_BOULE.get(), 1)
                .input(ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE), 1)
                .fluidInput(ERFluids.LUBRICANT_SOURCE.get(), 500)
                .output(ERItems.SILICON_WAFER.get(), 8)
                .duration(180)
                .energyPerTick(200)
                .save(output, EntropicResearch.id("cleanroom/silicon_wafer_slicing"));

        CleanroomRecipeBuilder.create()
                .input(ERItems.SILICON_WAFER.get(), 2)
                .input(ERItems.LITHOGRAPHY_MASK.get(), 1)
                .fluidInput(ERFluids.PHOTORESIST_SOURCE.get(), 500)
                .output(ERItems.ETCHED_WAFER.get(), 2)
                .output(ERItems.LITHOGRAPHY_MASK.get(), 1)
                .duration(220)
                .energyPerTick(320)
                .save(output, EntropicResearch.id("cleanroom/photolithography"));

        CleanroomRecipeBuilder.create()
                .input(ERItems.ETCHED_WAFER.get(), 1)
                .input(ERMaterials.GOLD.commonItemTag(MaterialForm.INGOT), 2)
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .output(ERItems.LOGIC_DIE.get(), 4)
                .duration(160)
                .energyPerTick(240)
                .save(output, EntropicResearch.id("cleanroom/die_dicing"));

        CleanroomRecipeBuilder.create()
                .input(ERItems.LOGIC_DIE.get(), 2)
                .input(ERItems.POLYMER_SHEET.get(), 1)
                .fluidInput(ERFluids.PHOTORESIST_SOURCE.get(), 250)
                .output(ERItems.MICROPROCESSOR_T4.get(), 2)
                .duration(200)
                .energyPerTick(400)
                .save(output, EntropicResearch.id("cleanroom/microprocessor_t4"));

        // =====================================================================
        // PHASE B — REVÊTEMENTS ÉVOLUTIFS, COMPLEXE PÉTROCHIMIQUE (T3-T5) & PHOTOLITHOGRAPHIE (T4-T10)
        // =====================================================================
        // Composants pétrochimiques & mécaniques multi-usages
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.CATALYTIC_BED.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('C', ERItems.CHEMICAL_CATALYST.get())
                .define('P', ERItems.POLYMER_SHEET.get())
                .pattern("SPS")
                .pattern("CCC")
                .pattern("SPS")
                .unlockedBy("has_chemical_catalyst", has(ERItems.CHEMICAL_CATALYST.get()))
                .save(output, EntropicResearch.id("crafting/catalytic_bed"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.CATALYTIC_MEMBRANE.get())
                .define('P', ERItems.POLYMER_SHEET.get())
                .define('C', ERItems.CHEMICAL_CATALYST.get())
                .define('Q', Items.QUARTZ)
                .pattern("PQP")
                .pattern("QCQ")
                .pattern("PQP")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/catalytic_membrane"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.HIGH_TEMP_SEAL.get(), 4)
                .define('E', ERItems.ENGINEERING_POLYMER.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.ROD))
                .define('B', ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE))
                .pattern("EBE")
                .pattern("BSB")
                .pattern("EBE")
                .unlockedBy("has_engineering_polymer", has(ERItems.ENGINEERING_POLYMER.get()))
                .save(output, EntropicResearch.id("crafting/high_temp_seal"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.HEAT_EXCHANGER.get(), 2)
                .define('C', ERMaterials.COPPER.commonItemTag(MaterialForm.PLATE))
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.ROD))
                .define('H', ERItems.HIGH_TEMP_SEAL.get())
                .define('P', ERItems.PRECISION_PUMP.get())
                .pattern("CHC")
                .pattern("SPS")
                .pattern("CHC")
                .unlockedBy("has_high_temp_seal", has(ERItems.HIGH_TEMP_SEAL.get()))
                .save(output, EntropicResearch.id("crafting/heat_exchanger"));

        // Revêtements structurels évolutifs (Grade T3 Alliage renforcé & Grade T5 Composite céramique)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.REINFORCED_ALLOY_CASING.get(), 4)
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('H', ERItems.HIGH_TEMP_SEAL.get())
                .define('E', ERItems.ENGINEERING_POLYMER.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .pattern("SHS")
                .pattern("ECE")
                .pattern("SHS")
                .unlockedBy("has_high_temp_seal", has(ERItems.HIGH_TEMP_SEAL.get()))
                .save(output, EntropicResearch.id("crafting/reinforced_alloy_casing"));

        // Analyseur d'arbre de craft ME (recette ER T3 par défaut ; remplacée par KubeJS avec des composants AE2 si AE2 est présent)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ME_CRAFTING_TREE_ANALYZER.get())
                .define('P', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('G', Items.GLASS_PANE)
                .define('C', ERItems.BASIC_CIRCUIT.get())
                .define('N', ERItems.NEURAL_DATA_CORE.get())
                .define('M', ERBlocks.REINFORCED_ALLOY_CASING.get())
                .pattern("PGP")
                .pattern("NMN")
                .pattern("PCP")
                .unlockedBy("has_neural_data_core", has(ERItems.NEURAL_DATA_CORE.get()))
                .save(output, EntropicResearch.id("crafting/me_crafting_tree_analyzer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CERAMIC_COMPOSITE_CASING.get(), 4)
                .define('T', ERMaterials.TITANIUM.commonItemTag(MaterialForm.PLATE))
                .define('X', ERItems.HEAT_EXCHANGER.get())
                .define('E', ERItems.ENGINEERING_POLYMER.get())
                .define('C', ERBlocks.REINFORCED_ALLOY_CASING.get())
                .pattern("TXT")
                .pattern("ECE")
                .pattern("TXT")
                .unlockedBy("has_titanium_plate", has(ERMaterials.TITANIUM.commonItemTag(MaterialForm.PLATE)))
                .save(output, EntropicResearch.id("crafting/ceramic_composite_casing"));

        // Complexe pétrochimique 5x5x5 (T3–T5)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.PETROCHEMICAL_CORE.get())
                .define('S', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .define('B', ERItems.CATALYTIC_BED.get())
                .define('M', ERItems.CATALYTIC_MEMBRANE.get())
                .define('P', ERItems.PRECISION_PUMP.get())
                .pattern("SBS")
                .pattern("PMP")
                .pattern("SBS")
                .unlockedBy("has_catalytic_bed", has(ERItems.CATALYTIC_BED.get()))
                .save(output, EntropicResearch.id("crafting/petrochemical_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.PETROCHEMICAL_CONTROLLER.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .define('K', ERBlocks.PETROCHEMICAL_CORE.get())
                .define('N', ERItems.NEURAL_DATA_CORE.get())
                .define('R', ERBlocks.CHEMICAL_REACTOR.get())
                .pattern("CNC")
                .pattern("RKR")
                .pattern("CNC")
                .unlockedBy("has_petrochemical_core", has(ERBlocks.PETROCHEMICAL_CORE.get()))
                .save(output, EntropicResearch.id("crafting/petrochemical_controller"));

        // 6 procédés pétrochimiques multi-fluides avec catalyseurs dédiés & recyclage
        MultiblockRecipeBuilder.petrochemical()
                .fluidInput(ERFluids.LUBRICANT_SOURCE.get(), 1000)
                .fluidInput(ERFluids.STEAM_SOURCE.get(), 1000)
                .catalyst(ERItems.CATALYTIC_BED.get())
                .fluidOutput(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 1000)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .output(ERItems.POLYMER_PELLET.get(), 2)
                .duration(160)
                .energyPerTick(240)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("petrochemical/hydrocracking_lubricant"));

        MultiblockRecipeBuilder.petrochemical()
                .input(ERItems.POLYMER_PELLET.get(), 4)
                .input(ItemTags.COALS, 2)
                .fluidInput(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 500)
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .catalyst(ERItems.CATALYTIC_BED.get())
                .output(ERItems.ENGINEERING_POLYMER.get(), 4)
                .fluidOutput(ERFluids.LUBRICANT_SOURCE.get(), 250)
                .duration(180)
                .energyPerTick(320)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("petrochemical/engineering_polymer"));

        MultiblockRecipeBuilder.petrochemical()
                .input(Items.REDSTONE, 4)
                .input(Items.QUARTZ, 2)
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .fluidInput(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 500)
                .catalyst(ERItems.CATALYTIC_MEMBRANE.get())
                .fluidOutput(ERFluids.ETCHING_ACID_SOURCE.get(), 1000)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .duration(180)
                .energyPerTick(320)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("petrochemical/etching_acid"));

        MultiblockRecipeBuilder.petrochemical()
                .input(Items.SAND, 8)
                .input(Items.RAW_IRON, 2)
                .fluidInput(ERFluids.ETCHING_ACID_SOURCE.get(), 500)
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .catalyst(ERItems.CATALYTIC_MEMBRANE.get())
                .output(ERMaterials.TITANIUM.requireItem(MaterialForm.DUST).get(), 4)
                .output(ERMaterials.SILICON.requireItem(MaterialForm.DUST).get(), 4)
                .duration(200)
                .energyPerTick(384)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("petrochemical/titanium_leaching"));

        MultiblockRecipeBuilder.petrochemical()
                .input(Items.LAPIS_LAZULI, 2)
                .input(ERItems.POLYMER_PELLET.get(), 2)
                .fluidInput(Fluids.WATER, 1000)
                .fluidInput(ERFluids.LUBRICANT_SOURCE.get(), 500)
                .catalyst(ERItems.CATALYTIC_MEMBRANE.get())
                .fluidOutput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 1000)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .duration(160)
                .energyPerTick(280)
                .minTier(StructuralTier.T3_REINFORCED)
                .save(output, EntropicResearch.id("petrochemical/purified_coolant"));

        MultiblockRecipeBuilder.petrochemical()
                .input(ERItems.ENGINEERING_POLYMER.get(), 2)
                .input(Items.AMETHYST_SHARD, 2)
                .fluidInput(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 1000)
                .fluidInput(ERFluids.ETCHING_ACID_SOURCE.get(), 500)
                .catalyst(ERItems.CATALYTIC_BED.get())
                .fluidOutput(ERFluids.PHOTORESIST_SOURCE.get(), 2000)
                .fluidOutput(ERFluids.LUBRICANT_SOURCE.get(), 500)
                .duration(200)
                .energyPerTick(512)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("petrochemical/high_density_photoresist_t5"));

        // Synergies Salle blanche (silicium haute pureté -> 2x Boules + polissage de wafers au caloporteur)
        CleanroomRecipeBuilder.create()
                .input(ERItems.HIGH_PURITY_SILICON_INGOT.get(), 4)
                .input(ERItems.CHEMICAL_CATALYST.get(), 1)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 500)
                .output(ERItems.MONOCRYSTAL_SILICON_BOULE.get(), 2)
                .output(ERItems.CHEMICAL_CATALYST.get(), 1)
                .duration(180)
                .energyPerTick(320)
                .save(output, EntropicResearch.id("cleanroom/monocrystal_boule_high_purity"));

        CleanroomRecipeBuilder.create()
                .input(ERItems.MONOCRYSTAL_SILICON_BOULE.get(), 1)
                .input(ERMaterials.TITANIUM.commonItemTag(MaterialForm.PLATE), 1)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 500)
                .output(ERItems.POLISHED_WAFER.get(), 12)
                .duration(180)
                .energyPerTick(320)
                .save(output, EntropicResearch.id("cleanroom/polished_wafer_from_boule"));

        CleanroomRecipeBuilder.create()
                .input(ERItems.SILICON_WAFER.get(), 4)
                .input(ERItems.ENGINEERING_POLYMER.get(), 1)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 250)
                .output(ERItems.POLISHED_WAFER.get(), 4)
                .duration(140)
                .energyPerTick(240)
                .save(output, EntropicResearch.id("cleanroom/polish_raw_wafers"));

        // Unité de photolithographie 5x4x5 (T4 → T10) & famille de photomasques non consommés
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.PHOTOLITHOGRAPHY_CORE.get())
                .define('L', ERItems.LITHOGRAPHY_LENS.get())
                .define('T', ERMaterials.TITANIUM.commonItemTag(MaterialForm.PLATE))
                .define('X', ERItems.HEAT_EXCHANGER.get())
                .define('M', ERItems.MICROPROCESSOR_T4.get())
                .pattern("TLT")
                .pattern("XMX")
                .pattern("TLT")
                .unlockedBy("has_lithography_lens", has(ERItems.LITHOGRAPHY_LENS.get()))
                .save(output, EntropicResearch.id("crafting/photolithography_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get())
                .define('C', ERBlocks.CLEANROOM_CASING.get())
                .define('H', ERItems.HIGH_TEMP_SEAL.get())
                .define('M', ERItems.MICROPROCESSOR_T4.get())
                .define('K', ERBlocks.PHOTOLITHOGRAPHY_CORE.get())
                .pattern("CMC")
                .pattern("HKH")
                .pattern("CMC")
                .unlockedBy("has_photolithography_core", has(ERBlocks.PHOTOLITHOGRAPHY_CORE.get()))
                .save(output, EntropicResearch.id("crafting/photolithography_controller"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PHOTOMASK_ARCANE.get())
                .define('M', ERItems.LITHOGRAPHY_MASK.get())
                .define('E', ERItems.ENGINEERING_POLYMER.get())
                .define('A', Items.AMETHYST_SHARD)
                .define('L', ERItems.LITHOGRAPHY_LENS.get())
                .pattern("EAE")
                .pattern("LML")
                .pattern("EAE")
                .unlockedBy("has_microprocessor_t4", has(ERItems.MICROPROCESSOR_T4.get()))
                .save(output, EntropicResearch.id("crafting/photomask_arcane"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PHOTOMASK_PHOTONIC.get())
                .define('M', ERItems.PHOTOMASK_ARCANE.get())
                .define('N', ERItems.NANOCARBON_LATTICE.get())
                .define('Q', ERItems.QUANTUM_COIL.get())
                .define('T', ERMaterials.TITANIUM.commonItemTag(MaterialForm.PLATE))
                .pattern("TQT")
                .pattern("NMN")
                .pattern("TQT")
                .unlockedBy("has_nanocarbon_lattice", has(ERItems.NANOCARBON_LATTICE.get()))
                .save(output, EntropicResearch.id("crafting/photomask_photonic"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PHOTOMASK_TRANSFINITE.get())
                .define('M', ERItems.PHOTOMASK_PHOTONIC.get())
                .define('O', ERItems.ORBITAL_ALLOY_T8.get())
                .define('E', ERItems.STELLAR_EMITTER.get())
                .define('D', ERItems.DRACONIC_SINGULARITY_CORE_T9.get())
                .pattern("OEO")
                .pattern("DMD")
                .pattern("OEO")
                .unlockedBy("has_draconic_singularity", has(ERItems.DRACONIC_SINGULARITY_CORE_T9.get()))
                .save(output, EntropicResearch.id("crafting/photomask_transfinite"));

        // Recettes évolutives de l'Unité de photolithographie (T5 -> T7 -> T11) + recyclage de solvant/wafers
        MultiblockRecipeBuilder.photolithography()
                .input(ERItems.POLISHED_WAFER.get(), 4)
                .fluidInput(ERFluids.PHOTORESIST_SOURCE.get(), 500)
                .fluidInput(ERFluids.ETCHING_ACID_SOURCE.get(), 250)
                .catalyst(ERItems.LITHOGRAPHY_MASK.get())
                .output(ERItems.ETCHED_WAFER.get(), 4)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .duration(160)
                .energyPerTick(480)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("photolithography/etched_wafer_precision"));

        MultiblockRecipeBuilder.photolithography()
                .input(ERItems.POLISHED_WAFER.get(), 4)
                .input(ERItems.ENGINEERING_POLYMER.get(), 2)
                .fluidInput(ERFluids.PHOTORESIST_SOURCE.get(), 500)
                .fluidInput(ERFluids.ETCHING_ACID_SOURCE.get(), 250)
                .catalyst(ERItems.PHOTOMASK_ARCANE.get())
                .output(ERItems.ARCANE_SUBSTRATE.get(), 4)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .duration(180)
                .energyPerTick(1024)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("photolithography/arcane_substrate_litho"));

        MultiblockRecipeBuilder.photolithography()
                .input(ERItems.ETCHED_WAFER.get(), 4)
                .input(ERItems.NANOCARBON_LATTICE.get(), 2)
                .fluidInput(ERFluids.PHOTORESIST_SOURCE.get(), 500)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 500)
                .catalyst(ERItems.PHOTOMASK_PHOTONIC.get())
                .output(ERItems.PHOTONIC_WAFER_T7.get(), 4)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .duration(220)
                .energyPerTick(32768)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("photolithography/photonic_wafer_t7_litho"));

        MultiblockRecipeBuilder.photolithography()
                .input(ERItems.PHOTONIC_WAFER_T7.get(), 4)
                .input(ERItems.ORBITAL_ALLOY_T8.get(), 4)
                .fluidInput(ERFluids.ETCHING_ACID_SOURCE.get(), 1000)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 1000)
                .catalyst(ERItems.PHOTOMASK_TRANSFINITE.get())
                .output(ERItems.NEUTRONIUM_WAFER.get(), 4)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .duration(260)
                .energyPerTick(196608)
                .minTier(StructuralTier.T11_TRANSFINITE)
                .save(output, EntropicResearch.id("photolithography/neutronium_wafer_t10_litho"));

        MultiblockRecipeBuilder.photolithography()
                .input(ERItems.ETCHED_WAFER.get(), 2)
                .fluidInput(ERFluids.ETCHING_ACID_SOURCE.get(), 250)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 250)
                .catalyst(ERItems.LITHOGRAPHY_MASK.get())
                .output(ERItems.SILICON_WAFER.get(), 2)
                .output(ERItems.HIGH_PURITY_SILICON_INGOT.get(), 1, 0.50F)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .duration(140)
                .energyPerTick(320)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("photolithography/wafer_reclamation"));

        // =====================================================================
        // PHASE C (T5–T8) — Centrale cryogénique 5x5x5, Bioréacteur technomagique 5x5x5
        //                   & Accélérateur de particules toroïdal 7x3x7
        // =====================================================================
        TagKey<Item> titaniumPlateTag = ERMaterials.TITANIUM.commonItemTag(MaterialForm.PLATE);
        TagKey<Item> titaniumIngotTag = ERMaterials.TITANIUM.commonItemTag(MaterialForm.INGOT);
        TagKey<Item> goldPlateTag = ERMaterials.GOLD.commonItemTag(MaterialForm.PLATE);
        TagKey<Item> superPlateTag = ERMaterials.SUPERCONDUCTOR_ALLOY.commonItemTag(MaterialForm.PLATE);
        TagKey<Item> superIngotTag = ERMaterials.SUPERCONDUCTOR_ALLOY.commonItemTag(MaterialForm.INGOT);
        TagKey<Item> superRodTag = ERMaterials.SUPERCONDUCTOR_ALLOY.commonItemTag(MaterialForm.ROD);
        TagKey<Item> superGearTag = ERMaterials.SUPERCONDUCTOR_ALLOY.commonItemTag(MaterialForm.GEAR);

        // --- C.1 : Composants & Blocs Cryogénie (T5-T7) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.MULTILAYER_INSULATION.get(), 2)
                .define('G', goldPlateTag)
                .define('E', ERItems.ENGINEERING_POLYMER.get())
                .define('H', ERItems.HIGH_TEMP_SEAL.get())
                .pattern("GEG")
                .pattern("EHE")
                .pattern("GEG")
                .unlockedBy("has_engineering_polymer", has(ERItems.ENGINEERING_POLYMER.get()))
                .save(output, EntropicResearch.id("crafting/multilayer_insulation"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.CRYOGENIC_TANK.get(), 2)
                .define('T', titaniumPlateTag)
                .define('I', ERItems.MULTILAYER_INSULATION.get())
                .define('P', ERItems.PRECISION_PUMP.get())
                .pattern("TIT")
                .pattern("IPI")
                .pattern("TIT")
                .unlockedBy("has_multilayer_insulation", has(ERItems.MULTILAYER_INSULATION.get()))
                .save(output, EntropicResearch.id("crafting/cryogenic_tank"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CRYOGENIC_CORE.get())
                .define('K', ERItems.CRYOGENIC_TANK.get())
                .define('X', ERItems.HEAT_EXCHANGER.get())
                .define('I', ERItems.MULTILAYER_INSULATION.get())
                .define('A', ERItems.ARCANE_PROCESSOR_T5.get())
                .pattern("IXI")
                .pattern("KAK")
                .pattern("IXI")
                .unlockedBy("has_cryogenic_tank", has(ERItems.CRYOGENIC_TANK.get()))
                .save(output, EntropicResearch.id("crafting/cryogenic_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CRYOGENIC_CONTROLLER.get())
                .define('C', ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                .define('K', ERItems.CRYOGENIC_TANK.get())
                .define('A', ERItems.ARCANE_PROCESSOR_T5.get())
                .define('Q', ERBlocks.CRYOGENIC_CORE.get())
                .pattern("CAC")
                .pattern("KQK")
                .pattern("CAC")
                .unlockedBy("has_cryogenic_core", has(ERBlocks.CRYOGENIC_CORE.get()))
                .save(output, EntropicResearch.id("crafting/cryogenic_controller"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.SUPERCONDUCTING_COIL.get(), 2)
                .define('R', superRodTag)
                .define('C', ERItems.COPPER_COIL.get())
                .define('I', ERItems.MULTILAYER_INSULATION.get())
                .pattern("RIR")
                .pattern("ICI")
                .pattern("RIR")
                .unlockedBy("has_superconductor_alloy", has(superIngotTag))
                .save(output, EntropicResearch.id("crafting/superconducting_coil"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.SUPERCONDUCTING_CASING.get(), 4)
                .define('P', superPlateTag)
                .define('C', ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                .define('S', ERItems.SUPERCONDUCTING_COIL.get())
                .define('I', ERItems.MULTILAYER_INSULATION.get())
                .pattern("PIP")
                .pattern("SCS")
                .pattern("PIP")
                .unlockedBy("has_superconducting_coil", has(ERItems.SUPERCONDUCTING_COIL.get()))
                .save(output, EntropicResearch.id("crafting/superconducting_casing"));

        // Recettes de la Centrale cryogénique (boucle fermée N2, alliage supraconducteur, Hélium liquide, puces quantiques)
        MultiblockRecipeBuilder.cryogenic()
                .input(Items.BLUE_ICE, 2)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 500)
                .catalyst(ERItems.HEAT_EXCHANGER.get())
                .fluidOutput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 1000)
                .fluidOutput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 250)
                .duration(160)
                .energyPerTick(1024)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("cryogenic/liquid_nitrogen_from_air"));

        MultiblockRecipeBuilder.cryogenic()
                .fluidInput(ERFluids.NITROGEN_GAS_SOURCE.get(), 1000)
                .catalyst(ERItems.HEAT_EXCHANGER.get())
                .fluidOutput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 1000)
                .duration(80)
                .energyPerTick(512)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("cryogenic/recondense_nitrogen_gas"));

        MultiblockRecipeBuilder.cryogenic()
                .input(titaniumIngotTag, 2)
                .input(Items.GOLD_INGOT, 2)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.HEAT_EXCHANGER.get())
                .output(ERMaterials.SUPERCONDUCTOR_ALLOY.requireItem(MaterialForm.INGOT).get(), 2)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(180)
                .energyPerTick(2048)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("cryogenic/superconductor_alloy_quench"));

        MultiblockRecipeBuilder.cryogenic()
                .input(Items.GLOWSTONE_DUST, 4)
                .input(Items.QUARTZ, 4)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 1000)
                .catalyst(ERItems.CATALYTIC_MEMBRANE.get())
                .fluidOutput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 1000)
                .duration(200)
                .energyPerTick(4096)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("cryogenic/liquid_helium_distillation"));

        MultiblockRecipeBuilder.cryogenic()
                .input(ERItems.NANO_PROCESSOR_T7.get(), 2)
                .input(superPlateTag, 2)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.SUPERCONDUCTING_COIL.get())
                .output(ERItems.CRYOGENIC_QUANTUM_CHIP.get(), 4)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(200)
                .energyPerTick(32768)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("cryogenic/cryogenic_quantum_chip_cryo"));

        // --- C.2 : Bioréacteur technomagique 5x5x5 (T6-T7) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.GENETIC_MATRIX.get())
                .define('D', ERItems.DNA_SAMPLE_SEQUENCED.get())
                .define('M', ERItems.ARCANE_MYCELIUM_CULTURE.get())
                .define('N', ERItems.NEURAL_DATA_CORE.get())
                .define('E', ERItems.ENGINEERING_POLYMER.get())
                .pattern("EME")
                .pattern("DND")
                .pattern("EME")
                .unlockedBy("has_arcane_mycelium", has(ERItems.ARCANE_MYCELIUM_CULTURE.get()))
                .save(output, EntropicResearch.id("crafting/genetic_matrix"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.BIOREACTOR_CORE.get())
                .define('G', ERItems.GENETIC_MATRIX.get())
                .define('F', ERBlocks.ARCANE_FOCUS_CORE.get())
                .define('P', ERItems.PRECISION_PUMP.get())
                .define('T', titaniumPlateTag)
                .pattern("TPT")
                .pattern("GFG")
                .pattern("TPT")
                .unlockedBy("has_genetic_matrix", has(ERItems.GENETIC_MATRIX.get()))
                .save(output, EntropicResearch.id("crafting/bioreactor_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.BIOREACTOR_CONTROLLER.get())
                .define('A', ERBlocks.ARCANE_CASING.get())
                .define('G', ERItems.GENETIC_MATRIX.get())
                .define('C', ERItems.CONVERGENCE_CORE_T5.get())
                .define('B', ERBlocks.BIOREACTOR_CORE.get())
                .pattern("ACA")
                .pattern("GBG")
                .pattern("ACA")
                .unlockedBy("has_bioreactor_core", has(ERBlocks.BIOREACTOR_CORE.get()))
                .save(output, EntropicResearch.id("crafting/bioreactor_controller"));

        MultiblockRecipeBuilder.bioreactor()
                .input(ERItems.ARCANE_MYCELIUM_CULTURE.get(), 2)
                .input(Items.HONEYCOMB, 4)
                .fluidInput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500)
                .fluidInput(Fluids.WATER, 1000)
                .catalyst(ERItems.GENETIC_MATRIX.get())
                .output(ERItems.MUTAGENIC_ENZYME.get(), 1, 0.50F)
                .fluidOutput(ERFluids.ARCANE_BIOMASS_SOURCE.get(), 1500)
                .duration(160)
                .energyPerTick(2048)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("bioreactor/arcane_biomass_fermentation"));

        MultiblockRecipeBuilder.bioreactor()
                .input(ERItems.MUTAGENIC_ENZYME.get(), 2)
                .input(ERItems.ARCANE_SUBSTRATE.get(), 2)
                .fluidInput(ERFluids.ARCANE_BIOMASS_SOURCE.get(), 500)
                .catalyst(ERItems.GENETIC_MATRIX.get())
                .output(ERItems.STABILIZED_ENZYME.get(), 4)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .duration(180)
                .energyPerTick(4096)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("bioreactor/stabilized_enzyme_culture"));

        MultiblockRecipeBuilder.bioreactor()
                .input(ERItems.STABILIZED_ENZYME.get(), 2)
                .input(ERItems.ENGINEERING_POLYMER.get(), 2)
                .fluidInput(ERFluids.ARCANE_BIOMASS_SOURCE.get(), 500)
                .fluidInput(ERFluids.PURIFIED_COOLANT_SOURCE.get(), 250)
                .catalyst(ERItems.GENETIC_MATRIX.get())
                .output(ERItems.BIOACTIVE_COMPOSITE.get(), 4)
                .fluidOutput(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250)
                .duration(200)
                .energyPerTick(8192)
                .minTier(StructuralTier.T5_CERAMIC)
                .save(output, EntropicResearch.id("bioreactor/bioactive_composite"));

        MultiblockRecipeBuilder.bioreactor()
                .input(ERItems.STABILIZED_ENZYME.get(), 2)
                .input(ERItems.BIOACTIVE_COMPOSITE.get(), 2)
                .fluidInput(ERFluids.ARCANE_BIOMASS_SOURCE.get(), 1000)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.GENETIC_MATRIX.get())
                .output(ERItems.DRACONIC_GENOME_STRAND.get(), 4)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(220)
                .energyPerTick(16384)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("bioreactor/draconic_genome_amplification"));

        MultiblockRecipeBuilder.bioreactor()
                .input(ERItems.BIOACTIVE_COMPOSITE.get(), 4)
                .input(Items.COAL_BLOCK, 2)
                .fluidInput(ERFluids.ARCANE_BIOMASS_SOURCE.get(), 500)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.GENETIC_MATRIX.get())
                .output(ERItems.NANOCARBON_LATTICE.get(), 4)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(200)
                .energyPerTick(24576)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("bioreactor/nanocarbon_bio_lattice"));

        // --- C.3 : Accélérateur de particules toroïdal 7x3x7 (T7-T8) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.VACUUM_CHAMBER.get(), 2)
                .define('P', superPlateTag)
                .define('K', ERItems.CRYOGENIC_TANK.get())
                .define('I', ERItems.MULTILAYER_INSULATION.get())
                .define('G', ERBlocks.SHIELDED_GLASS.get())
                .pattern("PGP")
                .pattern("IKI")
                .pattern("PGP")
                .unlockedBy("has_superconductor_alloy", has(superIngotTag))
                .save(output, EntropicResearch.id("crafting/vacuum_chamber"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.SUPERCONDUCTING_MAGNET.get(), 2)
                .define('S', ERItems.SUPERCONDUCTING_COIL.get())
                .define('G', superGearTag)
                .define('B', ERItems.BIOACTIVE_COMPOSITE.get())
                .define('Q', ERItems.QUANTUM_COIL.get())
                .pattern("SBS")
                .pattern("GQG")
                .pattern("SBS")
                .unlockedBy("has_superconducting_coil", has(ERItems.SUPERCONDUCTING_COIL.get()))
                .save(output, EntropicResearch.id("crafting/superconducting_magnet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.ISOTOPIC_TARGET.get(), 4)
                .define('A', ERItems.ENRICHED_ACTINIDE_PELLET.get())
                .define('V', ERItems.VACUUM_CHAMBER.get())
                .define('T', titaniumPlateTag)
                .pattern("TAT")
                .pattern("AVA")
                .pattern("TAT")
                .unlockedBy("has_vacuum_chamber", has(ERItems.VACUUM_CHAMBER.get()))
                .save(output, EntropicResearch.id("crafting/isotopic_target"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.TRANSMUTATION_CATALYST.get())
                .define('A', ERItems.ANTIMATTER_CATALYST.get())
                .define('M', ERItems.SUPERCONDUCTING_MAGNET.get())
                .define('E', ERItems.STABILIZED_ENZYME.get())
                .define('N', ERItems.NANO_PROCESSOR_T7.get())
                .pattern("EME")
                .pattern("ANA")
                .pattern("EME")
                .unlockedBy("has_superconducting_magnet", has(ERItems.SUPERCONDUCTING_MAGNET.get()))
                .save(output, EntropicResearch.id("crafting/transmutation_catalyst"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ACCELERATOR_CORE.get(), 2)
                .define('M', ERItems.SUPERCONDUCTING_MAGNET.get())
                .define('V', ERItems.VACUUM_CHAMBER.get())
                .define('C', ERBlocks.SUPERCONDUCTING_CASING.get())
                .define('S', ERItems.SINGULARITY_CONDUIT_T6.get())
                .pattern("MVM")
                .pattern("CSC")
                .pattern("MVM")
                .unlockedBy("has_superconducting_magnet", has(ERItems.SUPERCONDUCTING_MAGNET.get()))
                .save(output, EntropicResearch.id("crafting/accelerator_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ACCELERATOR_CONTROLLER.get())
                .define('C', ERBlocks.SUPERCONDUCTING_CASING.get())
                .define('M', ERItems.SUPERCONDUCTING_MAGNET.get())
                .define('N', ERItems.NANO_PROCESSOR_T7.get())
                .define('K', ERBlocks.ACCELERATOR_CORE.get())
                .pattern("CNC")
                .pattern("MKM")
                .pattern("CNC")
                .unlockedBy("has_accelerator_core", has(ERBlocks.ACCELERATOR_CORE.get()))
                .save(output, EntropicResearch.id("crafting/accelerator_controller"));

        MultiblockRecipeBuilder.particleAccelerator()
                .input(ERItems.ISOTOPIC_TARGET.get(), 2)
                .input(ERItems.BIOACTIVE_COMPOSITE.get(), 2)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.TRANSMUTATION_CATALYST.get())
                .output(ERItems.EXOTIC_ISOTOPE.get(), 2)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(240)
                .energyPerTick(65536)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("accelerator/exotic_isotope_synthesis"));

        MultiblockRecipeBuilder.particleAccelerator()
                .input(ERItems.EXOTIC_ISOTOPE.get(), 2)
                .input(ERItems.STABILIZED_PLASMA_CELL.get(), 2)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.TRANSMUTATION_CATALYST.get())
                .output(ERItems.ANTIMATTER_CATALYST.get(), 4)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(240)
                .energyPerTick(98304)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("accelerator/antimatter_catalyst_beam"));

        MultiblockRecipeBuilder.particleAccelerator()
                .input(ERItems.EXOTIC_ISOTOPE.get(), 2)
                .input(superIngotTag, 4)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.TRANSMUTATION_CATALYST.get())
                .output(ERItems.ORBITAL_ALLOY_T8.get(), 8)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(260)
                .energyPerTick(131072)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("accelerator/orbital_alloy_collider"));

        MultiblockRecipeBuilder.particleAccelerator()
                .input(ERItems.EXOTIC_ISOTOPE.get(), 2)
                .input(ERItems.SUPERCONDUCTING_MAGNET.get(), 2)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.TRANSMUTATION_CATALYST.get())
                .output(ERItems.STELLAR_EMITTER.get(), 4)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(240)
                .energyPerTick(131072)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("accelerator/stellar_emitter_beam"));

        MultiblockRecipeBuilder.particleAccelerator()
                .input(ERItems.EXOTIC_ISOTOPE.get(), 4)
                .input(ERItems.DRACONIC_SINGULARITY_CORE_T9.get(), 1)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 1000)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 1000)
                .catalyst(ERItems.TRANSMUTATION_CATALYST.get())
                .output(ERItems.EVENT_HORIZON_SHARD.get(), 4)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 1000)
                .duration(320)
                .energyPerTick(262144)
                .minTier(StructuralTier.T11_TRANSFINITE)
                .save(output, EntropicResearch.id("accelerator/event_horizon_precursor"));

        // =====================================================================
        // PHASE D (T8–T12) — Forge de matière exotique 5x5x5, Revêtement T9 Draconique
        //                    & Stabilisateur quantique chanfreiné 7x5x7
        // =====================================================================
        // --- D.1 : Composants & Blocs Forge de matière exotique (T8-T9) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.GRAVITON_CRUCIBLE.get())
                .define('I', ERItems.EXOTIC_ISOTOPE.get())
                .define('E', ERItems.STELLAR_EMITTER.get())
                .define('M', ERItems.SUPERCONDUCTING_MAGNET.get())
                .define('O', ERItems.ORBITAL_ALLOY_T8.get())
                .pattern("OMO")
                .pattern("EIE")
                .pattern("OMO")
                .unlockedBy("has_exotic_isotope", has(ERItems.EXOTIC_ISOTOPE.get()))
                .save(output, EntropicResearch.id("crafting/graviton_crucible"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.EXOTIC_FORGE_CORE.get())
                .define('M', ERItems.SUPERCONDUCTING_MAGNET.get())
                .define('E', ERItems.STELLAR_EMITTER.get())
                .define('V', ERItems.VACUUM_CHAMBER.get())
                .define('S', ERItems.SINGULARITY_CONDUIT_T6.get())
                .pattern("EME")
                .pattern("VSV")
                .pattern("EME")
                .unlockedBy("has_stellar_emitter", has(ERItems.STELLAR_EMITTER.get()))
                .save(output, EntropicResearch.id("crafting/exotic_forge_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.EXOTIC_FORGE_CONTROLLER.get())
                .define('C', ERBlocks.SUPERCONDUCTING_CASING.get())
                .define('G', ERItems.GRAVITON_CRUCIBLE.get())
                .define('N', ERItems.STELLAR_NAVIGATION_CORE_T8.get())
                .define('X', ERBlocks.EXOTIC_FORGE_CORE.get())
                .pattern("CNC")
                .pattern("GXG")
                .pattern("CNC")
                .unlockedBy("has_exotic_forge_core", has(ERBlocks.EXOTIC_FORGE_CORE.get()))
                .save(output, EntropicResearch.id("crafting/exotic_forge_controller"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.DRACONIC_CASING.get(), 4)
                .define('A', ERItems.EXOTIC_ALLOY_INGOT.get())
                .define('C', ERBlocks.SUPERCONDUCTING_CASING.get())
                .define('R', ERItems.DRACONIC_RESONANCE_COIL.get())
                .define('E', ERItems.STELLAR_EMITTER.get())
                .pattern("AEA")
                .pattern("RCR")
                .pattern("AEA")
                .unlockedBy("has_exotic_alloy_ingot", has(ERItems.EXOTIC_ALLOY_INGOT.get()))
                .save(output, EntropicResearch.id("crafting/draconic_casing"));

        MultiblockRecipeBuilder.exoticForge()
                .input(ERItems.EXOTIC_ISOTOPE.get(), 2)
                .input(ERItems.ORBITAL_ALLOY_T8.get(), 2)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 1000)
                .catalyst(ERItems.GRAVITON_CRUCIBLE.get())
                .fluidOutput(ERFluids.QUARK_PLASMA_SOURCE.get(), 1000)
                .duration(200)
                .energyPerTick(131072)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("exotic_forge/quark_plasma_ignition"));

        MultiblockRecipeBuilder.exoticForge()
                .input(ERItems.ORBITAL_ALLOY_T8.get(), 2)
                .input(superIngotTag, 4)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 500)
                .fluidInput(ERFluids.LIQUID_NITROGEN_SOURCE.get(), 500)
                .catalyst(ERItems.GRAVITON_CRUCIBLE.get())
                .output(ERItems.EXOTIC_ALLOY_INGOT.get(), 4)
                .fluidOutput(ERFluids.NITROGEN_GAS_SOURCE.get(), 500)
                .duration(220)
                .energyPerTick(196608)
                .minTier(StructuralTier.T7_SUPERCONDUCTING)
                .save(output, EntropicResearch.id("exotic_forge/exotic_alloy_ingot"));

        MultiblockRecipeBuilder.exoticForge()
                .input(ERItems.EXOTIC_ALLOY_INGOT.get(), 2)
                .input(ERItems.DRACONIC_RESONANCE_COIL.get(), 1)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 1000)
                .catalyst(ERItems.GRAVITON_CRUCIBLE.get())
                .output(ERItems.CHAOTIC_MATRIX.get(), 2)
                .duration(260)
                .energyPerTick(262144)
                .minTier(StructuralTier.T9_DRACONIC)
                .save(output, EntropicResearch.id("exotic_forge/chaotic_matrix"));

        MultiblockRecipeBuilder.exoticForge()
                .input(ERItems.EXOTIC_ALLOY_INGOT.get(), 4)
                .input(ERItems.SUPERCONDUCTING_COIL.get(), 4)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 1000)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .catalyst(ERItems.GRAVITON_CRUCIBLE.get())
                .output(ERItems.DRACONIC_RESONANCE_COIL.get(), 4)
                .duration(260)
                .energyPerTick(262144)
                .minTier(StructuralTier.T9_DRACONIC)
                .save(output, EntropicResearch.id("exotic_forge/draconic_resonance_coil_forge"));

        MultiblockRecipeBuilder.exoticForge()
                .input(ERItems.CHAOTIC_MATRIX.get(), 2)
                .input(ERItems.CRYOGENIC_QUANTUM_CHIP.get(), 2)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 1000)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 500)
                .catalyst(ERItems.GRAVITON_CRUCIBLE.get())
                .output(ERItems.CHAOTIC_FLUX_STABILIZER.get(), 4)
                .duration(280)
                .energyPerTick(327680)
                .minTier(StructuralTier.T9_DRACONIC)
                .save(output, EntropicResearch.id("exotic_forge/chaotic_flux_stabilizer_forge"));

        // --- D.2 : Composants & Blocs Stabilisateur quantique 7x5x7 (T10-T11) ---
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.QUANTUM_CONTAINMENT_CHAMBER.get(), 2)
                .define('A', ERItems.EXOTIC_ALLOY_INGOT.get())
                .define('V', ERItems.VACUUM_CHAMBER.get())
                .define('M', ERItems.CHAOTIC_MATRIX.get())
                .define('G', ERBlocks.SHIELDED_GLASS.get())
                .pattern("AGA")
                .pattern("VMV")
                .pattern("AGA")
                .unlockedBy("has_chaotic_matrix", has(ERItems.CHAOTIC_MATRIX.get()))
                .save(output, EntropicResearch.id("crafting/quantum_containment_chamber"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.QUANTUM_CAPACITOR.get(), 2)
                .define('A', ERItems.EXOTIC_ALLOY_INGOT.get())
                .define('S', ERItems.SUPERCONDUCTING_COIL.get())
                .define('Q', ERItems.CRYOGENIC_QUANTUM_CHIP.get())
                .define('C', ERItems.CHAOTIC_FLUX_STABILIZER.get())
                .pattern("ASA")
                .pattern("QCQ")
                .pattern("ASA")
                .unlockedBy("has_chaotic_flux_stabilizer", has(ERItems.CHAOTIC_FLUX_STABILIZER.get()))
                .save(output, EntropicResearch.id("crafting/quantum_capacitor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.SPACETIME_ANCHOR.get())
                .define('G', ERItems.GRAVITON_CRUCIBLE.get())
                .define('K', ERItems.QUANTUM_CAPACITOR.get())
                .define('D', ERItems.DRACONIC_SINGULARITY_CORE_T9.get())
                .define('M', ERItems.CHAOTIC_MATRIX.get())
                .pattern("KMK")
                .pattern("GDG")
                .pattern("KMK")
                .unlockedBy("has_quantum_capacitor", has(ERItems.QUANTUM_CAPACITOR.get()))
                .save(output, EntropicResearch.id("crafting/spacetime_anchor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.QUANTUM_STABILIZER_CORE.get())
                .define('H', ERItems.QUANTUM_CONTAINMENT_CHAMBER.get())
                .define('K', ERItems.QUANTUM_CAPACITOR.get())
                .define('D', ERItems.DRACONIC_SINGULARITY_CORE_T9.get())
                .define('C', ERBlocks.DRACONIC_CASING.get())
                .pattern("CKC")
                .pattern("HDH")
                .pattern("CKC")
                .unlockedBy("has_quantum_containment_chamber", has(ERItems.QUANTUM_CONTAINMENT_CHAMBER.get()))
                .save(output, EntropicResearch.id("crafting/quantum_stabilizer_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get())
                .define('C', ERBlocks.DRACONIC_CASING.get())
                .define('S', ERItems.SPACETIME_ANCHOR.get())
                .define('E', ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get())
                .define('Q', ERBlocks.QUANTUM_STABILIZER_CORE.get())
                .pattern("CEC")
                .pattern("SQS")
                .pattern("CEC")
                .unlockedBy("has_quantum_stabilizer_core", has(ERBlocks.QUANTUM_STABILIZER_CORE.get()))
                .save(output, EntropicResearch.id("crafting/quantum_stabilizer_controller"));

        MultiblockRecipeBuilder.quantumStabilizer()
                .input(ERItems.CHAOTIC_MATRIX.get(), 2)
                .input(ERItems.EXOTIC_ISOTOPE.get(), 2)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 1000)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 1000)
                .catalyst(ERItems.SPACETIME_ANCHOR.get())
                .fluidOutput(ERFluids.TEMPORAL_FLUID_SOURCE.get(), 1500)
                .duration(240)
                .energyPerTick(327680)
                .minTier(StructuralTier.T9_DRACONIC)
                .save(output, EntropicResearch.id("quantum_stabilizer/temporal_fluid_condensation"));

        MultiblockRecipeBuilder.quantumStabilizer()
                .input(ERItems.EXOTIC_ALLOY_INGOT.get(), 4)
                .input(ERItems.CHAOTIC_MATRIX.get(), 2)
                .fluidInput(ERFluids.TEMPORAL_FLUID_SOURCE.get(), 1000)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 500)
                .catalyst(ERItems.SPACETIME_ANCHOR.get())
                .output(ERItems.DEGENERATE_MATTER.get(), 2)
                .duration(280)
                .energyPerTick(458752)
                .minTier(StructuralTier.T9_DRACONIC)
                .save(output, EntropicResearch.id("quantum_stabilizer/degenerate_matter"));

        MultiblockRecipeBuilder.quantumStabilizer()
                .input(ERItems.DEGENERATE_MATTER.get(), 2)
                .input(ERItems.NEUTRONIUM_WAFER.get(), 2)
                .fluidInput(ERFluids.TEMPORAL_FLUID_SOURCE.get(), 1000)
                .catalyst(ERItems.SPACETIME_ANCHOR.get())
                .output(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 4)
                .duration(300)
                .energyPerTick(458752)
                .minTier(StructuralTier.T9_DRACONIC)
                .save(output, EntropicResearch.id("quantum_stabilizer/transfinite_logic_cube_quantum"));

        MultiblockRecipeBuilder.quantumStabilizer()
                .input(ERItems.DEGENERATE_MATTER.get(), 2)
                .input(ERItems.QUANTUM_CONTAINMENT_CHAMBER.get(), 1)
                .fluidInput(ERFluids.TEMPORAL_FLUID_SOURCE.get(), 1500)
                .fluidInput(ERFluids.LIQUID_HELIUM_SOURCE.get(), 1000)
                .catalyst(ERItems.SPACETIME_ANCHOR.get())
                .output(ERItems.STABILIZED_SPACETIME_DEFECT.get(), 2)
                .duration(320)
                .energyPerTick(655360)
                .minTier(StructuralTier.T11_TRANSFINITE)
                .save(output, EntropicResearch.id("quantum_stabilizer/stabilized_spacetime_defect"));

        MultiblockRecipeBuilder.quantumStabilizer()
                .input(ERItems.STABILIZED_SPACETIME_DEFECT.get(), 2)
                .input(ERItems.QUANTUM_CAPACITOR.get(), 2)
                .fluidInput(ERFluids.TEMPORAL_FLUID_SOURCE.get(), 2000)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 1000)
                .catalyst(ERItems.SPACETIME_ANCHOR.get())
                .output(ERItems.CHRONOS_STABILIZER_T11.get(), 2)
                .duration(360)
                .energyPerTick(786432)
                .minTier(StructuralTier.T11_TRANSFINITE)
                .save(output, EntropicResearch.id("quantum_stabilizer/chronos_stabilizer_t11_accelerated"));

        MultiblockRecipeBuilder.quantumStabilizer()
                .input(ERItems.STABILIZED_SPACETIME_DEFECT.get(), 4)
                .input(ERItems.DEGENERATE_MATTER.get(), 4)
                .fluidInput(ERFluids.TEMPORAL_FLUID_SOURCE.get(), 4000)
                .fluidInput(ERFluids.QUARK_PLASMA_SOURCE.get(), 2000)
                .catalyst(ERItems.SPACETIME_ANCHOR.get())
                .output(ERItems.ZERO_ENTROPY_CRYSTAL.get(), 2)
                .duration(440)
                .energyPerTick(1048576)
                .minTier(StructuralTier.T11_TRANSFINITE)
                .save(output, EntropicResearch.id("quantum_stabilizer/zero_entropy_precursor"));

        // =====================================================================
        // T5 — ARCANA : Chambre de convergence arcanique (5x5x5) & composants T5
        // (Les recettes sont enrichies Tech x Botania x Ars Nouveau par KubeJS dans le modpack)
        // =====================================================================
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ARCANE_CASING.get(), 4)
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('G', Items.GOLD_INGOT)
                .define('A', Items.AMETHYST_SHARD)
                .define('P', ERItems.POLYMER_SHEET.get())
                .pattern("SGS")
                .pattern("PAP")
                .pattern("SGS")
                .unlockedBy("has_microprocessor_t4", has(ERItems.MICROPROCESSOR_T4.get()))
                .save(output, EntropicResearch.id("crafting/arcane_casing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ARCANE_GLASS.get(), 4)
                .define('G', ERBlocks.CLEANROOM_GLASS.get())
                .define('A', Items.AMETHYST_SHARD)
                .pattern("GAG")
                .pattern("AGA")
                .pattern("GAG")
                .unlockedBy("has_microprocessor_t4", has(ERItems.MICROPROCESSOR_T4.get()))
                .save(output, EntropicResearch.id("crafting/arcane_glass"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ARCANE_FOCUS_CORE.get())
                .define('M', ERItems.MICROPROCESSOR_T4.get())
                .define('G', Items.GOLD_BLOCK)
                .define('A', Items.AMETHYST_BLOCK)
                .define('N', ERItems.NEURAL_DATA_CORE.get())
                .pattern("GMG")
                .pattern("NAN")
                .pattern("GMG")
                .unlockedBy("has_microprocessor_t4", has(ERItems.MICROPROCESSOR_T4.get()))
                .save(output, EntropicResearch.id("crafting/arcane_focus_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get())
                .define('C', ERBlocks.ARCANE_CASING.get())
                .define('M', ERItems.MICROPROCESSOR_T4.get())
                .define('K', ERBlocks.ARCANE_FOCUS_CORE.get())
                .pattern("CMC")
                .pattern("MKM")
                .pattern("CMC")
                .unlockedBy("has_microprocessor_t4", has(ERItems.MICROPROCESSOR_T4.get()))
                .save(output, EntropicResearch.id("crafting/convergence_chamber_controller"));

        ConvergenceRecipeBuilder.convergence()
                .input(ERItems.ETCHED_WAFER.get(), 2)
                .input(Items.AMETHYST_SHARD, 4)
                .input(Items.GOLD_INGOT, 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 250))
                .output(ERItems.ARCANE_SUBSTRATE.get(), 2)
                .duration(200)
                .energyPerTick(1024)
                .save(output, EntropicResearch.id("arcane_convergence/arcane_substrate"));

        ConvergenceRecipeBuilder.convergence()
                .input(ERItems.MICROPROCESSOR_T4.get(), 2)
                .input(ERItems.ARCANE_SUBSTRATE.get(), 2)
                .input(Items.DIAMOND, 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 500))
                .output(ERItems.ARCANE_PROCESSOR_T5.get(), 2)
                .duration(240)
                .energyPerTick(2048)
                .save(output, EntropicResearch.id("arcane_convergence/arcane_processor_t5"));

        ConvergenceRecipeBuilder.convergence()
                .input(ERItems.ARCANE_PROCESSOR_T5.get(), 2)
                .input(ERItems.NEURAL_DATA_CORE.get(), 1)
                .input(Items.ENDER_PEARL, 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500))
                .output(ERItems.ENTROPIC_INFUSION_MATRIX.get(), 1)
                .duration(280)
                .energyPerTick(3072)
                .save(output, EntropicResearch.id("arcane_convergence/entropic_infusion_matrix"));

        ConvergenceRecipeBuilder.convergence()
                .input(ERItems.ARCANE_PROCESSOR_T5.get(), 2)
                .input(ERItems.ENTROPIC_INFUSION_MATRIX.get(), 2)
                .input(Items.NETHER_STAR, 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 1000))
                .output(ERItems.CONVERGENCE_CORE_T5.get(), 1)
                .duration(360)
                .energyPerTick(4096)
                .save(output, EntropicResearch.id("arcane_convergence/convergence_core_t5"));

        // =====================================================================
        // T6 — Criticality : Synthétiseur à plasma haute énergie (5x5x5) & composants T6
        // (Enrichi avec Fission/Polonium/Plutonium/Antimatière Mekanism via KubeJS 08)
        // =====================================================================
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.SHIELDED_CASING.get(), 4)
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE))
                .define('O', Items.OBSIDIAN)
                .define('P', ERItems.POLYMER_SHEET.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .pattern("SOS")
                .pattern("PCP")
                .pattern("SOS")
                .unlockedBy("has_convergence_core_t5", has(ERItems.CONVERGENCE_CORE_T5.get()))
                .save(output, EntropicResearch.id("crafting/shielded_casing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.SHIELDED_GLASS.get(), 4)
                .define('G', ERBlocks.ARCANE_GLASS.get())
                .define('O', Items.OBSIDIAN)
                .pattern("GOG")
                .pattern("OGO")
                .pattern("GOG")
                .unlockedBy("has_convergence_core_t5", has(ERItems.CONVERGENCE_CORE_T5.get()))
                .save(output, EntropicResearch.id("crafting/shielded_glass"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.PLASMA_CONTAINMENT_CORE.get())
                .define('C', ERItems.CONVERGENCE_CORE_T5.get())
                .define('M', ERItems.ENTROPIC_INFUSION_MATRIX.get())
                .define('S', ERBlocks.SHIELDED_CASING.get())
                .pattern("SMS")
                .pattern("MCM")
                .pattern("SMS")
                .unlockedBy("has_convergence_core_t5", has(ERItems.CONVERGENCE_CORE_T5.get()))
                .save(output, EntropicResearch.id("crafting/plasma_containment_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get())
                .define('S', ERBlocks.SHIELDED_CASING.get())
                .define('A', ERItems.ARCANE_PROCESSOR_T5.get())
                .define('P', ERBlocks.PLASMA_CONTAINMENT_CORE.get())
                .pattern("SAS")
                .pattern("APA")
                .pattern("SAS")
                .unlockedBy("has_convergence_core_t5", has(ERItems.CONVERGENCE_CORE_T5.get()))
                .save(output, EntropicResearch.id("crafting/plasma_synthesizer_controller"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ARCANE_PROCESSOR_T5.get(), 1)
                .input(ERMaterials.STEEL.commonItemTag(MaterialForm.INGOT), 4)
                .input(Items.GLOWSTONE_DUST, 4)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500))
                .output(ERItems.ENRICHED_ACTINIDE_PELLET.get(), 2)
                .duration(200)
                .energyPerTick(16384)
                .save(output, EntropicResearch.id("high_energy_synthesis/enriched_actinide_pellet"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ENRICHED_ACTINIDE_PELLET.get(), 2)
                .input(ERItems.ARCANE_SUBSTRATE.get(), 2)
                .input(Items.BLAZE_POWDER, 4)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 500))
                .output(ERItems.STABILIZED_PLASMA_CELL.get(), 2)
                .duration(240)
                .energyPerTick(24576)
                .save(output, EntropicResearch.id("high_energy_synthesis/stabilized_plasma_cell"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.STABILIZED_PLASMA_CELL.get(), 2)
                .input(ERItems.ENTROPIC_INFUSION_MATRIX.get(), 1)
                .input(Items.NETHER_STAR, 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 500))
                .output(ERItems.ANTIMATTER_CATALYST.get(), 2)
                .duration(280)
                .energyPerTick(40960)
                .save(output, EntropicResearch.id("high_energy_synthesis/antimatter_catalyst"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ANTIMATTER_CATALYST.get(), 2)
                .input(ERItems.STABILIZED_PLASMA_CELL.get(), 2)
                .input(ERItems.CONVERGENCE_CORE_T5.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 1000))
                .output(ERItems.SINGULARITY_CONDUIT_T6.get(), 1)
                .duration(360)
                .energyPerTick(65536)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_conduit_t6"));

        // =====================================================================
        // T7 -> T12 : Nanoscale, Orbital, Draconic, Transfinite, Event Horizon & Beyond Entropy
        // (Recettes standalone sûres, enrichies avec Ad Astra / Draconic / Avaritia / OmniSequence par KubeJS 09..14)
        // =====================================================================
        // T7 Nanoscale
        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.POLYMER_SHEET.get(), 4)
                .input(Items.OBSIDIAN, 4)
                .input(ERItems.ARCANE_SUBSTRATE.get(), 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500))
                .output(ERItems.NANOCARBON_LATTICE.get(), 2)
                .duration(240)
                .energyPerTick(65536)
                .save(output, EntropicResearch.id("high_energy_synthesis/nanocarbon_lattice"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ETCHED_WAFER.get(), 2)
                .input(ERItems.NANOCARBON_LATTICE.get(), 2)
                .input(ERItems.ANTIMATTER_CATALYST.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 500))
                .output(ERItems.PHOTONIC_WAFER_T7.get(), 2)
                .duration(260)
                .energyPerTick(98304)
                .save(output, EntropicResearch.id("high_energy_synthesis/photonic_wafer_t7"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.PHOTONIC_WAFER_T7.get(), 2)
                .input(ERItems.ARCANE_PROCESSOR_T5.get(), 2)
                .input(ERItems.SINGULARITY_CONDUIT_T6.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 500))
                .output(ERItems.NANO_PROCESSOR_T7.get(), 2)
                .duration(300)
                .energyPerTick(131072)
                .save(output, EntropicResearch.id("high_energy_synthesis/nano_processor_t7"));

        // T8 Orbital Horizons
        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.NANOCARBON_LATTICE.get(), 2)
                .input(ERMaterials.STEEL.commonItemTag(MaterialForm.INGOT), 4)
                .input(Items.NETHERITE_INGOT, 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 500))
                .output(ERItems.ORBITAL_ALLOY_T8.get(), 4)
                .duration(260)
                .energyPerTick(131072)
                .save(output, EntropicResearch.id("high_energy_synthesis/orbital_alloy_t8"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.NANO_PROCESSOR_T7.get(), 2)
                .input(Items.BLUE_ICE, 4)
                .input(ERItems.STABILIZED_PLASMA_CELL.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500))
                .output(ERItems.CRYOGENIC_QUANTUM_CHIP.get(), 2)
                .duration(280)
                .energyPerTick(163840)
                .save(output, EntropicResearch.id("high_energy_synthesis/cryogenic_quantum_chip"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ORBITAL_ALLOY_T8.get(), 4)
                .input(ERItems.CRYOGENIC_QUANTUM_CHIP.get(), 2)
                .input(ERItems.SINGULARITY_CONDUIT_T6.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 1000))
                .output(ERItems.STELLAR_NAVIGATION_CORE_T8.get(), 1)
                .duration(320)
                .energyPerTick(196608)
                .save(output, EntropicResearch.id("high_energy_synthesis/stellar_navigation_core_t8"));

        // T9 Draconic Singularity
        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.STELLAR_NAVIGATION_CORE_T8.get(), 1)
                .input(ERItems.COPPER_COIL.get(), 8)
                .input(Items.DRAGON_BREATH, 4)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 1000))
                .output(ERItems.DRACONIC_RESONANCE_COIL.get(), 2)
                .duration(320)
                .energyPerTick(262144)
                .save(output, EntropicResearch.id("high_energy_synthesis/draconic_resonance_coil"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.CRYOGENIC_QUANTUM_CHIP.get(), 2)
                .input(ERItems.ANTIMATTER_CATALYST.get(), 2)
                .input(Items.NETHER_STAR, 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 1000))
                .output(ERItems.CHAOTIC_FLUX_STABILIZER.get(), 2)
                .duration(360)
                .energyPerTick(327680)
                .save(output, EntropicResearch.id("high_energy_synthesis/chaotic_flux_stabilizer"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.DRACONIC_RESONANCE_COIL.get(), 2)
                .input(ERItems.CHAOTIC_FLUX_STABILIZER.get(), 2)
                .input(ERItems.STELLAR_NAVIGATION_CORE_T8.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 1000))
                .output(ERItems.DRACONIC_SINGULARITY_CORE_T9.get(), 1)
                .duration(400)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/draconic_singularity_core_t9"));

        // T10 Transfinite Matter
        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.PHOTONIC_WAFER_T7.get(), 4)
                .input(ERItems.ORBITAL_ALLOY_T8.get(), 4)
                .input(ERItems.DRACONIC_RESONANCE_COIL.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 1000))
                .output(ERItems.NEUTRONIUM_WAFER.get(), 2)
                .duration(360)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/neutronium_wafer"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.NEUTRONIUM_WAFER.get(), 2)
                .input(ERItems.DRACONIC_SINGULARITY_CORE_T9.get(), 1)
                .input(ERItems.NANO_PROCESSOR_T7.get(), 4)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 1000))
                .output(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 2)
                .duration(400)
                .energyPerTick(458752)
                .save(output, EntropicResearch.id("high_energy_synthesis/transfinite_logic_cube"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 2)
                .input(ERItems.ENTROPIC_INFUSION_MATRIX.get(), 4)
                .input(ERItems.DRACONIC_SINGULARITY_CORE_T9.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 2000))
                .output(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get(), 1)
                .duration(440)
                .energyPerTick(524288)
                .save(output, EntropicResearch.id("high_energy_synthesis/eternal_convergence_matrix_t10"));

        // T11 Event Horizon
        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get(), 1)
                .input(ERItems.ANTIMATTER_CATALYST.get(), 4)
                .input(ERItems.CHAOTIC_FLUX_STABILIZER.get(), 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 2000))
                .output(ERItems.EVENT_HORIZON_SHARD.get(), 2)
                .duration(440)
                .energyPerTick(524288)
                .save(output, EntropicResearch.id("high_energy_synthesis/event_horizon_shard"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.EVENT_HORIZON_SHARD.get(), 2)
                .input(ERItems.STABILIZED_PLASMA_CELL.get(), 4)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 2000))
                .output(ERItems.ENTROPIC_INVERSION_CELL.get(), 2)
                .duration(480)
                .energyPerTick(655360)
                .save(output, EntropicResearch.id("high_energy_synthesis/entropic_inversion_cell"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ENTROPIC_INVERSION_CELL.get(), 2)
                .input(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get(), 2)
                .input(ERItems.EVENT_HORIZON_SHARD.get(), 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 2000))
                .output(ERItems.CHRONOS_STABILIZER_T11.get(), 1)
                .duration(520)
                .energyPerTick(786432)
                .save(output, EntropicResearch.id("high_energy_synthesis/chronos_stabilizer_t11"));

        // T9-T10 Multiblocks d'automatisation AE2 (Draconic Fusion & Avaritia 9x9 — recettes expert gatées par KubeJS 11)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.FUSION_MATRIX_CORE.get())
                .define('R', ERItems.DRACONIC_RESONANCE_COIL.get())
                .define('D', ERItems.DRACONIC_SINGULARITY_CORE_T9.get())
                .define('P', ERBlocks.PLASMA_CONTAINMENT_CORE.get())
                .pattern("RDR")
                .pattern("DPD")
                .pattern("RDR")
                .unlockedBy("has_draconic_singularity", has(ERItems.DRACONIC_SINGULARITY_CORE_T9.get()))
                .save(output, EntropicResearch.id("crafting/fusion_matrix_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.FUSION_CHAMBER_CONTROLLER.get())
                .define('S', ERBlocks.SHIELDED_CASING.get())
                .define('C', ERItems.CHAOTIC_FLUX_STABILIZER.get())
                .define('F', ERBlocks.FUSION_MATRIX_CORE.get())
                .pattern("SCS")
                .pattern("CFC")
                .pattern("SCS")
                .unlockedBy("has_draconic_singularity", has(ERItems.DRACONIC_SINGULARITY_CORE_T9.get()))
                .save(output, EntropicResearch.id("crafting/fusion_chamber_controller"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.EXTREME_ASSEMBLY_CORE.get())
                .define('T', ERItems.TRANSFINITE_LOGIC_CUBE.get())
                .define('N', ERItems.NEUTRONIUM_WAFER.get())
                .define('F', ERBlocks.FUSION_MATRIX_CORE.get())
                .pattern("NTN")
                .pattern("TFT")
                .pattern("NTN")
                .unlockedBy("has_transfinite_logic_cube", has(ERItems.TRANSFINITE_LOGIC_CUBE.get()))
                .save(output, EntropicResearch.id("crafting/extreme_assembly_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get())
                .define('S', ERBlocks.SHIELDED_CASING.get())
                .define('T', ERItems.TRANSFINITE_LOGIC_CUBE.get())
                .define('X', ERBlocks.EXTREME_ASSEMBLY_CORE.get())
                .pattern("STS")
                .pattern("TXT")
                .pattern("STS")
                .unlockedBy("has_transfinite_logic_cube", has(ERItems.TRANSFINITE_LOGIC_CUBE.get()))
                .save(output, EntropicResearch.id("crafting/extreme_assembler_controller"));

        // T12 Beyond Entropy — Inverseur d'Entropie 7x7x7 & Finale
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ENTROPIC_CASING.get(), 4)
                .define('S', ERBlocks.SHIELDED_CASING.get())
                .define('A', ERBlocks.ARCANE_CASING.get())
                .define('H', ERItems.EVENT_HORIZON_SHARD.get())
                .define('O', ERItems.ORBITAL_ALLOY_T8.get())
                .pattern("OSO")
                .pattern("AHA")
                .pattern("OSO")
                .unlockedBy("has_chronos_stabilizer_t11", has(ERItems.CHRONOS_STABILIZER_T11.get()))
                .save(output, EntropicResearch.id("crafting/entropic_casing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ENTROPIC_GLASS.get(), 8)
                .define('G', ERBlocks.SHIELDED_GLASS.get())
                .define('H', ERItems.EVENT_HORIZON_SHARD.get())
                .pattern("GGG")
                .pattern("GHG")
                .pattern("GGG")
                .unlockedBy("has_chronos_stabilizer_t11", has(ERItems.CHRONOS_STABILIZER_T11.get()))
                .save(output, EntropicResearch.id("crafting/entropic_glass"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.SINGULARITY_STABILIZER_CORE.get())
                .define('C', ERItems.CHRONOS_STABILIZER_T11.get())
                .define('E', ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get())
                .define('D', ERItems.DRACONIC_SINGULARITY_CORE_T9.get())
                .pattern("EDE")
                .pattern("DCD")
                .pattern("EDE")
                .unlockedBy("has_chronos_stabilizer_t11", has(ERItems.CHRONOS_STABILIZER_T11.get()))
                .save(output, EntropicResearch.id("crafting/singularity_stabilizer_core"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ENTROPY_REVERSER_CONTROLLER.get())
                .define('C', ERBlocks.ENTROPIC_CASING.get())
                .define('K', ERBlocks.SINGULARITY_STABILIZER_CORE.get())
                .define('T', ERItems.CHRONOS_STABILIZER_T11.get())
                .pattern("CTC")
                .pattern("TKT")
                .pattern("CTC")
                .unlockedBy("has_chronos_stabilizer_t11", has(ERItems.CHRONOS_STABILIZER_T11.get()))
                .save(output, EntropicResearch.id("crafting/entropy_reverser_controller"));

        EntropyReversalRecipeBuilder.create()
                .input(ERItems.CHRONOS_STABILIZER_T11.get(), 2)
                .input(ERItems.ENTROPIC_INVERSION_CELL.get(), 2)
                .input(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get(), 2)
                .input(ERItems.DRACONIC_SINGULARITY_CORE_T9.get(), 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 4000))
                .output(ERItems.ZERO_ENTROPY_CRYSTAL.get(), 1)
                .duration(600)
                .energyPerTick(1048576)
                .save(output, EntropicResearch.id("entropy_reversal/zero_entropy_crystal"));

        EntropyReversalRecipeBuilder.create()
                .input(ERItems.MICROPROCESSOR_T4.get(), 16)
                .input(ERItems.CONVERGENCE_CORE_T5.get(), 4)
                .input(ERItems.SINGULARITY_CONDUIT_T6.get(), 4)
                .input(ERItems.STELLAR_NAVIGATION_CORE_T8.get(), 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 4000))
                .output(ERItems.OMNIVERSAL_ARCHIVE.get(), 1)
                .duration(600)
                .energyPerTick(1048576)
                .save(output, EntropicResearch.id("entropy_reversal/omniversal_archive"));

        EntropyReversalRecipeBuilder.create()
                .input(ERItems.ZERO_ENTROPY_CRYSTAL.get(), 2)
                .input(ERItems.OMNIVERSAL_ARCHIVE.get(), 2)
                .input(ERItems.CHRONOS_STABILIZER_T11.get(), 2)
                .input(ERItems.ETERNAL_CONVERGENCE_MATRIX_T10.get(), 2)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 8000))
                .output(ERItems.HEART_OF_BEYOND_ENTROPY.get(), 1)
                .duration(800)
                .energyPerTick(2097152)
                .save(output, EntropicResearch.id("entropy_reversal/heart_of_beyond_entropy"));

        // =========================================================================
        // UPGRADES UNIVERSELS (Vitesse, Efficacité, Parallélisme Mk.I -> Mk.IV)
        // =========================================================================
        TagKey<Item> steelPlateTag = ERMaterials.STEEL.commonItemTag(MaterialForm.PLATE);
        TagKey<Item> steelRodTag = ERMaterials.STEEL.commonItemTag(MaterialForm.ROD);
        TagKey<Item> steelGearTag = ERMaterials.STEEL.commonItemTag(MaterialForm.GEAR);
        TagKey<Item> bronzePlateTag = ERMaterials.BRONZE.commonItemTag(MaterialForm.PLATE);
        TagKey<Item> bronzeGearTag = ERMaterials.BRONZE.commonItemTag(MaterialForm.GEAR);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.INDUSTRIAL_PISTON.get(), 2)
                .define('S', steelPlateTag)
                .define('R', steelRodTag)
                .define('M', ERItems.ELECTRIC_MOTOR.get())
                .define('G', bronzeGearTag)
                .pattern("SSS")
                .pattern("RMR")
                .pattern("SGS")
                .unlockedBy("has_electric_motor", has(ERItems.ELECTRIC_MOTOR.get()))
                .save(output, EntropicResearch.id("crafting/industrial_piston"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PRECISION_PUMP.get(), 2)
                .define('B', bronzePlateTag)
                .define('P', ERItems.POLYMER_SHEET.get())
                .define('M', ERItems.ELECTRIC_MOTOR.get())
                .define('G', steelGearTag)
                .pattern("BPB")
                .pattern("GMG")
                .pattern("BPB")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/precision_pump"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.LITHOGRAPHY_LENS.get(), 2)
                .define('D', Items.DIAMOND)
                .define('G', ERBlocks.CLEANROOM_GLASS.get())
                .define('S', ERItems.SILICON_WAFER.get())
                .define('P', ERItems.POLYMER_SHEET.get())
                .pattern("PGP")
                .pattern("DSD")
                .pattern("PGP")
                .unlockedBy("has_silicon_wafer", has(ERItems.SILICON_WAFER.get()))
                .save(output, EntropicResearch.id("crafting/lithography_lens"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.QUANTUM_COIL.get(), 2)
                .define('C', ERItems.COPPER_COIL.get())
                .define('P', ERItems.STABILIZED_PLASMA_CELL.get())
                .define('A', ERItems.ARCANE_PROCESSOR_T5.get())
                .define('S', ERItems.ENRICHED_ACTINIDE_PELLET.get())
                .pattern("CSC")
                .pattern("APA")
                .pattern("CSC")
                .unlockedBy("has_stabilized_plasma_cell", has(ERItems.STABILIZED_PLASMA_CELL.get()))
                .save(output, EntropicResearch.id("crafting/quantum_coil"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.STELLAR_EMITTER.get(), 2)
                .define('O', ERItems.ORBITAL_ALLOY_T8.get())
                .define('Q', ERItems.QUANTUM_COIL.get())
                .define('C', ERItems.CRYOGENIC_QUANTUM_CHIP.get())
                .define('W', ERItems.PHOTONIC_WAFER_T7.get())
                .pattern("OWO")
                .pattern("QCQ")
                .pattern("OWO")
                .unlockedBy("has_orbital_alloy", has(ERItems.ORBITAL_ALLOY_T8.get()))
                .save(output, EntropicResearch.id("crafting/stellar_emitter"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.SPEED_UPGRADE.get(), 1)
                .define('S', steelPlateTag)
                .define('P', ERItems.INDUSTRIAL_PISTON.get())
                .define('B', ERItems.BASIC_CIRCUIT.get())
                .define('R', Items.REDSTONE_BLOCK)
                .pattern("SRS")
                .pattern("PBP")
                .pattern("SRS")
                .unlockedBy("has_basic_circuit", has(ERItems.BASIC_CIRCUIT.get()))
                .save(output, EntropicResearch.id("crafting/speed_upgrade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.EFFICIENCY_UPGRADE.get(), 1)
                .define('S', steelPlateTag)
                .define('C', ERItems.COPPER_COIL.get())
                .define('B', ERItems.BASIC_CIRCUIT.get())
                .define('L', Items.LAPIS_BLOCK)
                .pattern("SLS")
                .pattern("CBC")
                .pattern("SLS")
                .unlockedBy("has_basic_circuit", has(ERItems.BASIC_CIRCUIT.get()))
                .save(output, EntropicResearch.id("crafting/efficiency_upgrade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PARALLEL_UPGRADE_T1.get(), 1)
                .define('P', ERItems.POLYMER_SHEET.get())
                .define('U', ERItems.PRECISION_PUMP.get())
                .define('N', ERItems.NEURAL_DATA_CORE.get())
                .define('S', ERItems.SPEED_UPGRADE.get())
                .pattern("PUP")
                .pattern("SNS")
                .pattern("PUP")
                .unlockedBy("has_neural_data_core", has(ERItems.NEURAL_DATA_CORE.get()))
                .save(output, EntropicResearch.id("crafting/parallel_upgrade_t1"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PARALLEL_UPGRADE_T2.get(), 1)
                .define('A', ERItems.ARCANE_PROCESSOR_T5.get())
                .define('L', ERItems.LITHOGRAPHY_LENS.get())
                .define('P', ERItems.PARALLEL_UPGRADE_T1.get())
                .define('M', ERItems.ENTROPIC_INFUSION_MATRIX.get())
                .pattern("ALA")
                .pattern("PMP")
                .pattern("ALA")
                .unlockedBy("has_arcane_processor", has(ERItems.ARCANE_PROCESSOR_T5.get()))
                .save(output, EntropicResearch.id("crafting/parallel_upgrade_t2"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PARALLEL_UPGRADE_T3.get(), 1)
                .define('N', ERItems.NANO_PROCESSOR_T7.get())
                .define('Q', ERItems.QUANTUM_COIL.get())
                .define('P', ERItems.PARALLEL_UPGRADE_T2.get())
                .define('S', ERItems.SINGULARITY_CONDUIT_T6.get())
                .pattern("NQN")
                .pattern("PSP")
                .pattern("NQN")
                .unlockedBy("has_nano_processor", has(ERItems.NANO_PROCESSOR_T7.get()))
                .save(output, EntropicResearch.id("crafting/parallel_upgrade_t3"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERItems.PARALLEL_UPGRADE_T4.get(), 1)
                .define('D', ERItems.DRACONIC_SINGULARITY_CORE_T9.get())
                .define('E', ERItems.STELLAR_EMITTER.get())
                .define('P', ERItems.PARALLEL_UPGRADE_T3.get())
                .define('C', ERItems.CHAOTIC_FLUX_STABILIZER.get())
                .pattern("DED")
                .pattern("PCP")
                .pattern("DED")
                .unlockedBy("has_draconic_singularity", has(ERItems.DRACONIC_SINGULARITY_CORE_T9.get()))
                .save(output, EntropicResearch.id("crafting/parallel_upgrade_t4"));

        // =========================================================================
        // SÉQUENCEUR ADN (T3-T8) & EXTRAITS GÉNOMIQUES
        // =========================================================================
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.DNA_SEQUENCER.get(), 1)
                .define('S', steelPlateTag)
                .define('P', ERItems.POLYMER_SHEET.get())
                .define('U', ERItems.PRECISION_PUMP.get())
                .define('B', ERItems.BASIC_CIRCUIT.get())
                .define('D', ERItems.DNA_SAMPLE_EMPTY.get())
                .define('C', ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                .pattern("PDP")
                .pattern("UCU")
                .pattern("SBS")
                .unlockedBy("has_polymer_sheet", has(ERItems.POLYMER_SHEET.get()))
                .save(output, EntropicResearch.id("crafting/dna_sequencer"));

        ProcessingRecipeBuilder.dnaSequencer()
                .input(ERItems.DNA_SAMPLE_EMPTY.get(), 1)
                .input(Items.HONEYCOMB, 2)
                .output(ERItems.DNA_SAMPLE_SEQUENCED.get(), 2)
                .output(ERItems.MUTAGENIC_ENZYME.get(), 1, 0.50f)
                .duration(120)
                .energyPerTick(128)
                .save(output, EntropicResearch.id("dna_sequencing/sequenced_dna_from_honeycomb"));

        ProcessingRecipeBuilder.dnaSequencer()
                .input(ERItems.DNA_SAMPLE_SEQUENCED.get(), 1)
                .input(ERItems.CHEMICAL_CATALYST.get(), 1)
                .output(ERItems.MUTAGENIC_ENZYME.get(), 2)
                .duration(160)
                .energyPerTick(192)
                .save(output, EntropicResearch.id("dna_sequencing/mutagenic_enzyme"));

        ProcessingRecipeBuilder.dnaSequencer()
                .input(ERItems.MUTAGENIC_ENZYME.get(), 2)
                .input(ERItems.ARCANE_SUBSTRATE.get(), 1)
                .output(ERItems.ARCANE_MYCELIUM_CULTURE.get(), 2)
                .duration(200)
                .energyPerTick(384)
                .save(output, EntropicResearch.id("dna_sequencing/arcane_mycelium_culture"));

        ProcessingRecipeBuilder.dnaSequencer()
                .input(ERItems.ARCANE_MYCELIUM_CULTURE.get(), 2)
                .input(Items.DRAGON_BREATH, 1)
                .output(ERItems.DRACONIC_GENOME_STRAND.get(), 2)
                .duration(240)
                .energyPerTick(768)
                .save(output, EntropicResearch.id("dna_sequencing/draconic_genome_strand"));

        // =========================================================================
        // 8 SINGULARITÉS CUSTOM PAR BRANCHE (T10 — recettes de base standalone, enrichies par KubeJS)
        // =========================================================================
        PlasmaSynthesisRecipeBuilder.create()
                .input(ERMaterials.STEEL.requireBlock(MaterialForm.STORAGE_BLOCK).get(), 16)
                .input(ERMaterials.BRONZE.requireBlock(MaterialForm.STORAGE_BLOCK).get(), 16)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 1000))
                .output(ERItems.SINGULARITY_METALLURGY.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_metallurgy"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.POLYMER_SHEET.get(), 32)
                .input(ERItems.CHEMICAL_CATALYST.get(), 16)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 2000))
                .output(ERItems.SINGULARITY_CHEMISTRY.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_chemistry"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.MICROPROCESSOR_T4.get(), 16)
                .input(ERItems.PHOTONIC_WAFER_T7.get(), 8)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 2000))
                .output(ERItems.SINGULARITY_MICROELECTRONICS.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_microelectronics"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ARCANE_PROCESSOR_T5.get(), 16)
                .input(ERItems.CONVERGENCE_CORE_T5.get(), 4)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.PHOTORESIST_SOURCE.get(), 2000))
                .output(ERItems.SINGULARITY_ARCANA.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_arcana"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.DRACONIC_GENOME_STRAND.get(), 8)
                .input(ERItems.ARCANE_MYCELIUM_CULTURE.get(), 16)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 2000))
                .output(ERItems.SINGULARITY_GENETICS.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_genetics"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.NEURAL_DATA_CORE.get(), 32)
                .input(ERItems.NANO_PROCESSOR_T7.get(), 8)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 2000))
                .output(ERItems.SINGULARITY_SIMULATION.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_simulation"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.STABILIZED_PLASMA_CELL.get(), 16)
                .input(ERItems.SINGULARITY_CONDUIT_T6.get(), 4)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 2000))
                .output(ERItems.SINGULARITY_NUCLEAR.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_nuclear"));

        PlasmaSynthesisRecipeBuilder.create()
                .input(ERItems.ORBITAL_ALLOY_T8.get(), 16)
                .input(ERItems.STELLAR_NAVIGATION_CORE_T8.get(), 4)
                .input(ERItems.TRANSFINITE_LOGIC_CUBE.get(), 1)
                .fluidInput(new net.neoforged.neoforge.fluids.FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 2000))
                .output(ERItems.SINGULARITY_ORBITAL.get(), 1)
                .duration(240)
                .energyPerTick(393216)
                .save(output, EntropicResearch.id("high_energy_synthesis/singularity_orbital"));

        // =====================================================================
        // Terres fertiles améliorables pour Botany Pots (T1 -> T3 -> T5 -> T7 -> T9)
        // =====================================================================
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ENRICHED_FARMLAND.get())
                .define('B', Items.BONE_MEAL)
                .define('R', ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT))
                .define('D', Items.DIRT)
                .pattern("BRB")
                .pattern("RDR")
                .pattern("BRB")
                .unlockedBy("has_bronze_ingot", has(ERMaterials.BRONZE.commonItemTag(MaterialForm.INGOT)))
                .save(output, EntropicResearch.id("crafting/enriched_farmland"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.CATALYTIC_FARMLAND.get())
                .define('C', ERItems.CHEMICAL_CATALYST.get())
                .define('P', ERItems.POLYMER_PELLET.get())
                .define('S', ERMaterials.STEEL.commonItemTag(MaterialForm.INGOT))
                .define('F', ERBlocks.ENRICHED_FARMLAND.get())
                .pattern("CPC")
                .pattern("SFS")
                .pattern("CPC")
                .unlockedBy("has_enriched_farmland", has(ERBlocks.ENRICHED_FARMLAND.get()))
                .save(output, EntropicResearch.id("crafting/catalytic_farmland"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ARCANE_FARMLAND.get())
                .define('A', ERItems.ARCANE_SUBSTRATE.get())
                .define('T', ERMaterials.TITANIUM.commonItemTag(MaterialForm.INGOT))
                .define('F', ERBlocks.CATALYTIC_FARMLAND.get())
                .pattern("ATA")
                .pattern("TFT")
                .pattern("ATA")
                .unlockedBy("has_catalytic_farmland", has(ERBlocks.CATALYTIC_FARMLAND.get()))
                .save(output, EntropicResearch.id("crafting/arcane_farmland"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.BIOQUANTUM_FARMLAND.get())
                .define('B', ERItems.BIOACTIVE_COMPOSITE.get())
                .define('S', ERMaterials.SUPERCONDUCTOR_ALLOY.commonItemTag(MaterialForm.INGOT))
                .define('F', ERBlocks.ARCANE_FARMLAND.get())
                .pattern("BSB")
                .pattern("SFS")
                .pattern("BSB")
                .unlockedBy("has_arcane_farmland", has(ERBlocks.ARCANE_FARMLAND.get()))
                .save(output, EntropicResearch.id("crafting/bioquantum_farmland"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ERBlocks.ENTROPIC_FARMLAND.get())
                .define('E', ERItems.EXOTIC_ALLOY_INGOT.get())
                .define('D', ERItems.DRACONIC_RESONANCE_COIL.get())
                .define('F', ERBlocks.BIOQUANTUM_FARMLAND.get())
                .pattern("EDE")
                .pattern("DFD")
                .pattern("EDE")
                .unlockedBy("has_bioquantum_farmland", has(ERBlocks.BIOQUANTUM_FARMLAND.get()))
                .save(output, EntropicResearch.id("crafting/entropic_farmland"));
    }

    private void buildMaterialRecipes(RecipeOutput output, MaterialEntry material) {
        String id = material.id();
        TagKey<Item> ingotTag = material.commonItemTag(MaterialForm.INGOT);

        // Compression / décompression lingot <-> bloc de stockage
        if (material.hasItem(MaterialForm.INGOT) && material.hasBlock(MaterialForm.STORAGE_BLOCK)) {
            ItemLike ingot = material.requireItem(MaterialForm.INGOT).get();
            ItemLike block = material.requireBlock(MaterialForm.STORAGE_BLOCK).get();

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, block)
                    .define('#', ingotTag)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .unlockedBy("has_" + id + "_ingot", has(ingotTag))
                    .save(output, EntropicResearch.id("crafting/" + id + "_block_from_ingots"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ingot, 9)
                    .requires(material.commonItemTag(MaterialForm.STORAGE_BLOCK))
                    .unlockedBy("has_" + id + "_block", has(block))
                    .save(output, EntropicResearch.id("crafting/" + id + "_ingots_from_block"));
        }

        // Compression / décompression lingot <-> pépites
        if (material.hasItem(MaterialForm.INGOT) && material.hasItem(MaterialForm.NUGGET)) {
            ItemLike ingot = material.requireItem(MaterialForm.INGOT).get();
            ItemLike nugget = material.requireItem(MaterialForm.NUGGET).get();
            TagKey<Item> nuggetTag = material.commonItemTag(MaterialForm.NUGGET);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ingot)
                    .define('#', nuggetTag)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .unlockedBy("has_" + id + "_nugget", has(nuggetTag))
                    .save(output, EntropicResearch.id("crafting/" + id + "_ingot_from_nuggets"));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, nugget, 9)
                    .requires(ingotTag)
                    .unlockedBy("has_" + id + "_ingot", has(ingotTag))
                    .save(output, EntropicResearch.id("crafting/" + id + "_nuggets_from_ingot"));
        }

        // Cuisson / haut-fourneau vanilla (brut, minerai, poussière -> lingot, y compris fer/cuivre/or vanilla)
        ItemLike ingotForSmelting = resolveIngot(material);
        if (ingotForSmelting != null) {
            material.item(MaterialForm.RAW).ifPresent(raw ->
                    smeltAndBlast(output, raw.get(), ingotForSmelting, 0.7F, id + "_ingot_from_raw"));

            if (!BLAST_FURNACE_ONLY_DUST_SMELTING.contains(id)) {
                material.item(MaterialForm.DUST).ifPresent(dust ->
                        smeltAndBlast(output, dust.get(), ingotForSmelting, 0.35F, id + "_ingot_from_dust"));
            }

            material.block(MaterialForm.ORE).ifPresent(ore ->
                    smeltAndBlast(output, ore.get(), ingotForSmelting, 0.7F, id + "_ingot_from_ore"));

            material.block(MaterialForm.DEEPSLATE_ORE).ifPresent(ore ->
                    smeltAndBlast(output, ore.get(), ingotForSmelting, 0.7F, id + "_ingot_from_deepslate_ore"));
        }

        // Recette custom de Presse Mécanique : 1 lingot (#c:ingots/<id>) -> 1 plaque
        material.item(MaterialForm.PLATE).ifPresent(plate ->
                ProcessingRecipeBuilder.mechanicalPress()
                        .input(ingotTag, 1)
                        .output(plate.get(), 1)
                        .duration(100)
                        .energyPerTick(20)
                        .save(output, EntropicResearch.id("mechanical_pressing/" + id + "_plate"))
        );

        // Recette custom de Broyeur : 1 lingot (#c:ingots/<id>) -> 1 poussière
        material.item(MaterialForm.DUST).ifPresent(dust ->
                ProcessingRecipeBuilder.crusher()
                        .input(ingotTag, 1)
                        .output(dust.get(), 1)
                        .duration(80)
                        .energyPerTick(20)
                        .save(output, EntropicResearch.id("crushing/" + id + "_dust_from_ingot"))
        );

        // Tiges : 2 lingots verticaux -> 2 tiges (et 1 plaque en Presse -> 2 tiges)
        material.item(MaterialForm.ROD).ifPresent(rod -> {
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, rod.get(), 2)
                    .define('I', ingotTag)
                    .pattern("I")
                    .pattern("I")
                    .unlockedBy("has_" + id + "_ingot", has(ingotTag))
                    .save(output, EntropicResearch.id("crafting/" + id + "_rod"));

            if (material.hasItem(MaterialForm.PLATE)) {
                ProcessingRecipeBuilder.mechanicalPress()
                        .input(material.commonItemTag(MaterialForm.PLATE), 1)
                        .output(rod.get(), 2)
                        .duration(80)
                        .energyPerTick(20)
                        .save(output, EntropicResearch.id("mechanical_pressing/" + id + "_rod"));
            }
        });

        // Engrenages : 4 plaques autour d'une tige -> 1 engrenage
        if (material.hasItem(MaterialForm.GEAR) && material.hasItem(MaterialForm.PLATE) && material.hasItem(MaterialForm.ROD)) {
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, material.requireItem(MaterialForm.GEAR).get(), 1)
                    .define('P', material.commonItemTag(MaterialForm.PLATE))
                    .define('R', material.commonItemTag(MaterialForm.ROD))
                    .pattern(" P ")
                    .pattern("PRP")
                    .pattern(" P ")
                    .unlockedBy("has_" + id + "_plate", has(material.commonItemTag(MaterialForm.PLATE)))
                    .save(output, EntropicResearch.id("crafting/" + id + "_gear"));
        }
    }

    private void hammerCrush(RecipeOutput output, ItemLike rawInput, ItemLike dustResult, String name) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, dustResult, 1)
                .requires(ERItems.FORGE_HAMMER.get())
                .requires(rawInput)
                .unlockedBy("has_forge_hammer", has(ERItems.FORGE_HAMMER.get()))
                .save(output, EntropicResearch.id("crafting/" + name));
    }

    private void hammerPlate(RecipeOutput output, MaterialEntry material, String id) {
        TagKey<Item> ingotTag = material.commonItemTag(MaterialForm.INGOT);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, material.requireItem(MaterialForm.PLATE).get(), 1)
                .requires(ERItems.FORGE_HAMMER.get())
                .requires(Ingredient.of(ingotTag), 2)
                .unlockedBy("has_forge_hammer", has(ERItems.FORGE_HAMMER.get()))
                .save(output, EntropicResearch.id("crafting/" + id + "_plate_hammer"));
    }

    private static ItemLike resolveIngot(MaterialEntry material) {
        if (material.hasItem(MaterialForm.INGOT)) {
            return material.requireItem(MaterialForm.INGOT).get();
        }
        return switch (material.id()) {
            case "iron" -> Items.IRON_INGOT;
            case "copper" -> Items.COPPER_INGOT;
            case "gold" -> Items.GOLD_INGOT;
            default -> null;
        };
    }

    private void smeltAndBlast(
            RecipeOutput output,
            ItemLike input,
            ItemLike result,
            float experience,
            String name
    ) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, result, experience, 200)
                .unlockedBy("has_input", has(input))
                .save(output, EntropicResearch.id("smelting/" + name));

        SimpleCookingRecipeBuilder.blasting(Ingredient.of(input), RecipeCategory.MISC, result, experience, 100)
                .unlockedBy("has_input", has(input))
                .save(output, EntropicResearch.id("blasting/" + name));
    }
}
