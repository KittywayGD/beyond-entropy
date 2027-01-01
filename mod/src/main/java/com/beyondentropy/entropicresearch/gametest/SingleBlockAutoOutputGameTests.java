package com.beyondentropy.entropicresearch.gametest;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.RelativeSide;
import com.beyondentropy.entropicresearch.machine.crusher.CrusherBlockEntity;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorBlockEntity;
import com.beyondentropy.entropicresearch.machine.press.MechanicalPressBlockEntity;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineBlockEntity;
import com.beyondentropy.entropicresearch.machine.upgrade.UpgradeType;
import com.beyondentropy.entropicresearch.machine.washer.FluidWasherBlockEntity;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.ChemicalReactorRecipe;
import com.beyondentropy.entropicresearch.recipe.CircuitAssemblerRecipe;
import com.beyondentropy.entropicresearch.recipe.DistillationRecipe;
import com.beyondentropy.entropicresearch.recipe.FluidWashingRecipe;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.SieveRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Tests GameTest de la configuration d'auto-output par face relative (style Mekanism)
 * sur les machines mono-bloc ({@code ./gradlew runGameTestServer}).
 */
@GameTestHolder(EntropicResearch.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SingleBlockAutoOutputGameTests {
    private static final String TEMPLATE = "empty_9x9x9";

    private SingleBlockAutoOutputGameTests() {}

    @GameTest(template = TEMPLATE)
    public static void relativeSideMappingMatchesMekanismFacing(GameTestHelper helper) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            helper.assertTrue(RelativeSide.TOP.toWorldDirection(facing) == Direction.UP, "TOP must be UP");
            helper.assertTrue(RelativeSide.BOTTOM.toWorldDirection(facing) == Direction.DOWN, "BOTTOM must be DOWN");
            helper.assertTrue(RelativeSide.FRONT.toWorldDirection(facing) == facing, "FRONT must match facing");
            helper.assertTrue(RelativeSide.BACK.toWorldDirection(facing) == facing.getOpposite(), "BACK must be opposite");
            helper.assertTrue(RelativeSide.LEFT.toWorldDirection(facing) == facing.getClockWise(), "LEFT must be CW");
            helper.assertTrue(RelativeSide.RIGHT.toWorldDirection(facing) == facing.getCounterClockWise(), "RIGHT must be CCW");

            for (RelativeSide side : RelativeSide.VALUES) {
                Direction worldDir = side.toWorldDirection(facing);
                helper.assertTrue(
                        RelativeSide.fromWorldDirection(facing, worldDir) == side,
                        "Round-trip failed for " + side + " facing " + facing
                );
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void crusherAutoOutputsItemsOnlyToConfiguredSide(GameTestHelper helper) {
        BlockPos center = new BlockPos(4, 2, 4);
        // Facing NORTH -> RIGHT = WEST, LEFT = EAST
        BlockPos rightPos = center.west();
        BlockPos leftPos = center.east();

        helper.setBlock(center, ERBlocks.CRUSHER.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        helper.setBlock(rightPos, Blocks.CHEST);
        helper.setBlock(leftPos, Blocks.CHEST);

        CrusherBlockEntity crusher = helper.getBlockEntity(center);
        ChestBlockEntity rightChest = helper.getBlockEntity(rightPos);
        ChestBlockEntity leftChest = helper.getBlockEntity(leftPos);

        // Par défaut aucune face activée : rien ne doit sortir
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY, new ItemStack(Items.IRON_INGOT, 4));
        tickCrusher(helper, center, crusher, 6);
        helper.assertTrue(rightChest.getItem(0).isEmpty(), "Default config must not output to right chest");
        helper.assertTrue(leftChest.getItem(0).isEmpty(), "Default config must not output to left chest");

        // Activer uniquement la face DROITE (Ouest)
        crusher.getAutoOutputConfig().handleButton(AutoOutputConfig.sideButtonId(RelativeSide.RIGHT));
        crusher.onAutoOutputConfigChanged();
        tickCrusher(helper, center, crusher, 2);

        helper.assertTrue(rightChest.getItem(0).is(Items.IRON_INGOT) && rightChest.getItem(0).getCount() == 4,
                "Configured RIGHT side should receive the 4 iron ingots");
        helper.assertTrue(leftChest.getItem(0).isEmpty(),
                "Unconfigured LEFT side must stay empty");
        helper.assertTrue(crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY).isEmpty(),
                "Crusher output slot should be emptied");

        // Couper l'interrupteur maître Auto-Output (OFF) -> ne doit plus pousser
        crusher.getAutoOutputConfig().handleButton(AutoOutputConfig.BUTTON_TOGGLE_AUTO);
        crusher.onAutoOutputConfigChanged();
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY, new ItemStack(Items.GOLD_INGOT, 2));
        tickCrusher(helper, center, crusher, 6);
        helper.assertTrue(crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY).getCount() == 2,
                "When Auto-Output is OFF, items must stay in machine");

        // Réactiver Auto-Output (ON) -> pousse immédiatement
        crusher.getAutoOutputConfig().handleButton(AutoOutputConfig.BUTTON_TOGGLE_AUTO);
        crusher.onAutoOutputConfigChanged();
        tickCrusher(helper, center, crusher, 2);
        helper.assertTrue(crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY).isEmpty(),
                "Re-enabling Auto-Output should push waiting items");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void machineChainsDirectlyIntoAdjacentMachine(GameTestHelper helper) {
        BlockPos crusherPos = new BlockPos(4, 2, 4);
        BlockPos pressPos = crusherPos.west(); // RIGHT of NORTH-facing crusher

        helper.setBlock(crusherPos, ERBlocks.CRUSHER.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        helper.setBlock(pressPos, ERBlocks.MECHANICAL_PRESS.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));

        CrusherBlockEntity crusher = helper.getBlockEntity(crusherPos);
        MechanicalPressBlockEntity press = helper.getBlockEntity(pressPos);

        crusher.getAutoOutputConfig().handleButton(AutoOutputConfig.sideButtonId(RelativeSide.RIGHT));
        crusher.onAutoOutputConfigChanged();
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY, new ItemStack(Items.COPPER_INGOT, 3));

        tickCrusher(helper, crusherPos, crusher, 2);

        ItemStack pressInput = press.getInventory().getStackInSlot(MechanicalPressBlockEntity.INPUT_SLOT);
        helper.assertTrue(pressInput.is(Items.COPPER_INGOT) && pressInput.getCount() == 3,
                "Crusher should auto-output directly into adjacent Mechanical Press input slot");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void generatorBoilerAndReactorRespectOutputSides(GameTestHelper helper) {
        // 1. SolidGenerator (FE) : pousse uniquement vers LEFT (EAST)
        BlockPos genPos = new BlockPos(4, 2, 4);
        BlockPos eastPressPos = genPos.east();
        BlockPos westPressPos = genPos.west();

        helper.setBlock(genPos, ERBlocks.SOLID_GENERATOR.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        helper.setBlock(eastPressPos, ERBlocks.MECHANICAL_PRESS.get().defaultBlockState());
        helper.setBlock(westPressPos, ERBlocks.MECHANICAL_PRESS.get().defaultBlockState());

        SolidGeneratorBlockEntity gen = helper.getBlockEntity(genPos);
        MechanicalPressBlockEntity eastPress = helper.getBlockEntity(eastPressPos);
        MechanicalPressBlockEntity westPress = helper.getBlockEntity(westPressPos);

        gen.getInventory().setStackInSlot(SolidGeneratorBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL, 1));
        gen.getAutoOutputConfig().handleButton(AutoOutputConfig.BUTTON_CLEAR_SIDES);
        gen.getAutoOutputConfig().handleButton(AutoOutputConfig.sideButtonId(RelativeSide.LEFT));
        gen.onAutoOutputConfigChanged();

        for (int i = 0; i < 5; i++) {
            gen.serverTick(helper.getLevel(), helper.absolutePos(genPos), helper.getBlockState(genPos));
        }

        helper.assertTrue(eastPress.getEnergyStorage(null).getEnergyStored() > 0,
                "Configured LEFT (EAST) press should receive FE from generator");
        helper.assertTrue(westPress.getEnergyStorage(null).getEnergyStored() == 0,
                "Unconfigured RIGHT (WEST) press must not receive FE");

        // 2. SteamBoiler (Vapeur) : pousse uniquement vers TOP (UP)
        BlockPos boilerPos = new BlockPos(4, 2, 2);
        BlockPos topTurbinePos = boilerPos.above();
        BlockPos southTurbinePos = boilerPos.south();

        helper.setBlock(boilerPos, ERBlocks.STEAM_BOILER.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        helper.setBlock(topTurbinePos, ERBlocks.STEAM_TURBINE.get().defaultBlockState());
        helper.setBlock(southTurbinePos, ERBlocks.STEAM_TURBINE.get().defaultBlockState());

        SteamBoilerBlockEntity boiler = helper.getBlockEntity(boilerPos);
        SteamTurbineBlockEntity topTurbine = helper.getBlockEntity(topTurbinePos);
        SteamTurbineBlockEntity southTurbine = helper.getBlockEntity(southTurbinePos);

        boiler.getSteamTank().fill(new FluidStack(ERFluids.STEAM_SOURCE.get(), 1_000), IFluidHandler.FluidAction.EXECUTE);
        boiler.getAutoOutputConfig().handleButton(AutoOutputConfig.BUTTON_CLEAR_SIDES);
        boiler.getAutoOutputConfig().handleButton(AutoOutputConfig.sideButtonId(RelativeSide.TOP));
        boiler.onAutoOutputConfigChanged();
        boiler.serverTick(helper.getLevel(), helper.absolutePos(boilerPos), helper.getBlockState(boilerPos));

        helper.assertTrue(topTurbine.getSteamTank().getFluidAmount() > 0,
                "Configured TOP turbine should receive steam");
        helper.assertTrue(southTurbine.getSteamTank().getFluidAmount() == 0,
                "Unconfigured BACK turbine must not receive steam");

        // 3. ChemicalReactor (Items & Fluide) : pousse uniquement vers BACK (SOUTH)
        BlockPos reactorPos = new BlockPos(2, 2, 4);
        BlockPos backChestPos = reactorPos.south();
        BlockPos leftChestPos = reactorPos.east();

        helper.setBlock(reactorPos, ERBlocks.CHEMICAL_REACTOR.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        helper.setBlock(backChestPos, Blocks.CHEST);
        helper.setBlock(leftChestPos, Blocks.CHEST);

        ChemicalReactorBlockEntity reactor = helper.getBlockEntity(reactorPos);
        ChestBlockEntity backChest = helper.getBlockEntity(backChestPos);
        ChestBlockEntity leftChest = helper.getBlockEntity(leftChestPos);

        reactor.getInventory().setStackInSlot(ChemicalReactorBlockEntity.OUTPUT_SLOT, new ItemStack(Items.REDSTONE, 5));
        reactor.getAutoOutputConfig().handleButton(AutoOutputConfig.sideButtonId(RelativeSide.BACK));
        reactor.onAutoOutputConfigChanged();
        reactor.serverTick(helper.getLevel(), helper.absolutePos(reactorPos), helper.getBlockState(reactorPos));

        helper.assertTrue(backChest.getItem(0).is(Items.REDSTONE) && backChest.getItem(0).getCount() == 5,
                "Configured BACK chest should receive Chemical Reactor output item");
        helper.assertTrue(leftChest.getItem(0).isEmpty(),
                "Unconfigured LEFT chest must remain empty");

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void autoOutputConfigPersistsAcrossNbtRoundTrip(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, ERBlocks.MECHANICAL_PRESS.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.EAST));
        MechanicalPressBlockEntity press = helper.getBlockEntity(pos);

        press.getAutoOutputConfig().handleButton(AutoOutputConfig.sideButtonId(RelativeSide.LEFT));
        press.getAutoOutputConfig().handleButton(AutoOutputConfig.sideButtonId(RelativeSide.BOTTOM));
        press.getAutoOutputConfig().handleButton(AutoOutputConfig.BUTTON_TOGGLE_AUTO);
        int expectedPacked = press.getAutoOutputConfig().pack();

        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CompoundTag saved = press.saveWithFullMetadata(registries);
        MechanicalPressBlockEntity reloaded = new MechanicalPressBlockEntity(
                helper.absolutePos(pos), helper.getBlockState(pos));
        reloaded.loadWithComponents(saved, registries);

        helper.assertTrue(reloaded.getAutoOutputConfig().pack() == expectedPacked,
                "AutoOutputConfig packed mask must survive NBT round-trip");
        helper.assertTrue(reloaded.getAutoOutputConfig().isSideEnabled(RelativeSide.LEFT), "LEFT should remain enabled");
        helper.assertTrue(reloaded.getAutoOutputConfig().isSideEnabled(RelativeSide.BOTTOM), "BOTTOM should remain enabled");
        helper.assertFalse(reloaded.getAutoOutputConfig().isAutoOutputEnabled(), "Auto-Output OFF state should persist");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void crusherCraftsDustsFromRawOresIngotsAndSand(GameTestHelper helper) {
        int crushingCount = helper.getLevel().getRecipeManager()
                .getAllRecipesFor(ERRecipes.CRUSHER_TYPE.get()).size();
        helper.assertTrue(crushingCount >= 18,
                "Expected at least 18 Crusher recipes loaded, found " + crushingCount);

        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, ERBlocks.CRUSHER.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        CrusherBlockEntity crusher = helper.getBlockEntity(pos);
        crusher.getEnergyStorage(null).receiveEnergy(CrusherBlockEntity.ENERGY_CAPACITY, false);

        Item ironDust = ERMaterials.IRON.requireItem(MaterialForm.DUST).get();
        Item tinDust = ERMaterials.TIN.requireItem(MaterialForm.DUST).get();
        Item tinIngot = ERMaterials.TIN.requireItem(MaterialForm.INGOT).get();

        // 1. Raw Iron -> 2x Iron Dust
        crusher.getEnergyStorage(null).receiveEnergy(CrusherBlockEntity.ENERGY_CAPACITY, false);
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.INPUT_SLOT, new ItemStack(Items.RAW_IRON, 1));
        tickCrusher(helper, pos, crusher, 130);
        ItemStack out1 = crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY);
        helper.assertTrue(out1.is(ironDust) && out1.getCount() == 2,
                "Crusher should crush raw_iron into 2x iron_dust, got " + out1);
        clearCrusherSlots(crusher);

        // 2. Iron Ingot (#c:ingots/iron) -> 1x Iron Dust
        crusher.getEnergyStorage(null).receiveEnergy(CrusherBlockEntity.ENERGY_CAPACITY, false);
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.INPUT_SLOT, new ItemStack(Items.IRON_INGOT, 1));
        tickCrusher(helper, pos, crusher, 90);
        ItemStack out2 = crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY);
        helper.assertTrue(out2.is(ironDust) && out2.getCount() == 1,
                "Crusher should crush iron_ingot into 1x iron_dust, got " + out2);
        clearCrusherSlots(crusher);

        // 3. Tin Ingot (#c:ingots/tin) -> 1x Tin Dust
        crusher.getEnergyStorage(null).receiveEnergy(CrusherBlockEntity.ENERGY_CAPACITY, false);
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.INPUT_SLOT, new ItemStack(tinIngot, 1));
        tickCrusher(helper, pos, crusher, 90);
        ItemStack out3 = crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY);
        helper.assertTrue(out3.is(tinDust) && out3.getCount() == 1,
                "Crusher should crush tin_ingot into 1x tin_dust, got " + out3);
        clearCrusherSlots(crusher);

        // 4. Sand -> 1x Crushed Dust
        crusher.getEnergyStorage(null).receiveEnergy(CrusherBlockEntity.ENERGY_CAPACITY, false);
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.INPUT_SLOT, new ItemStack(Items.SAND, 1));
        tickCrusher(helper, pos, crusher, 50);
        ItemStack out4 = crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY);
        helper.assertTrue(out4.is(ERBlocks.CRUSHED_DUST.asItem()) && out4.getCount() == 1,
                "Crusher should crush sand into 1x crushed_dust, got " + out4);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void singleBlockMachinesPreferMoreSpecificRecipe(GameTestHelper helper) {
        FluidStack solvent = new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250);
        RecipeHolder<ChemicalReactorRecipe> subset = new RecipeHolder<>(
                ResourceLocation.fromNamespaceAndPath("test", "a_subset_lapis"),
                new ChemicalReactorRecipe(
                        List.of(new IngredientWithCount(Ingredient.of(Items.LAPIS_LAZULI), 2)),
                        solvent,
                        List.of(ChanceOutput.guaranteed(new ItemStack(Items.AMETHYST_SHARD))),
                        FluidStack.EMPTY,
                        100,
                        40
                )
        );
        RecipeHolder<ChemicalReactorRecipe> superset = new RecipeHolder<>(
                ResourceLocation.fromNamespaceAndPath("test", "z_superset_fluorite"),
                new ChemicalReactorRecipe(
                        List.of(
                                new IngredientWithCount(Ingredient.of(Items.QUARTZ), 4),
                                new IngredientWithCount(Ingredient.of(Items.LAPIS_LAZULI), 2)
                        ),
                        solvent,
                        List.of(ChanceOutput.guaranteed(new ItemStack(Items.DIAMOND))),
                        FluidStack.EMPTY,
                        100,
                        40
                )
        );
        helper.assertTrue(ChemicalReactorBlockEntity.compareRecipeSpecificity(superset, subset) < 0,
                "ChemicalReactor must prioritize superset recipe over subset recipe regardless of ID order");

        RecipeHolder<CircuitAssemblerRecipe> procSubset = new RecipeHolder<>(
                ResourceLocation.fromNamespaceAndPath("test", "a_one_input"),
                new CircuitAssemblerRecipe(
                        List.of(new IngredientWithCount(Ingredient.of(Items.REDSTONE), 1)),
                        List.of(ChanceOutput.guaranteed(new ItemStack(Items.IRON_NUGGET))),
                        60,
                        20
                )
        );
        RecipeHolder<CircuitAssemblerRecipe> procSuperset = new RecipeHolder<>(
                ResourceLocation.fromNamespaceAndPath("test", "z_two_inputs"),
                new CircuitAssemblerRecipe(
                        List.of(
                                new IngredientWithCount(Ingredient.of(Items.REDSTONE), 1),
                                new IngredientWithCount(Ingredient.of(Items.GOLD_INGOT), 2)
                        ),
                        List.of(ChanceOutput.guaranteed(new ItemStack(Items.GOLD_NUGGET))),
                        60,
                        20
                )
        );
        helper.assertTrue(AbstractMachineBlockEntity.compareRecipeSpecificity(procSuperset, procSubset) < 0,
                "AbstractMachine must prioritize recipe with more required input slots");

        RecipeHolder<FluidWashingRecipe> washSmall = new RecipeHolder<>(
                ResourceLocation.fromNamespaceAndPath("test", "a_small_wash"),
                new FluidWashingRecipe(
                        List.of(new IngredientWithCount(Ingredient.of(Items.SAND), 1)),
                        new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 100),
                        List.of(ChanceOutput.guaranteed(new ItemStack(Items.CLAY_BALL))),
                        60,
                        20
                )
        );
        RecipeHolder<FluidWashingRecipe> washLarge = new RecipeHolder<>(
                ResourceLocation.fromNamespaceAndPath("test", "z_large_wash"),
                new FluidWashingRecipe(
                        List.of(new IngredientWithCount(Ingredient.of(Items.SAND), 2)),
                        new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250),
                        List.of(ChanceOutput.guaranteed(new ItemStack(Items.CLAY))),
                        60,
                        20
                )
        );
        helper.assertTrue(FluidWasherBlockEntity.compareRecipeSpecificity(washLarge, washSmall) < 0,
                "FluidWasher must prioritize more specific recipe with higher input requirements");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void highTierDustsCannotBypassBlastFurnaceInVanillaFurnace(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var level = helper.getLevel();

        List<Item> gatedDusts = List.of(
                ERMaterials.CAST_IRON.requireItem(MaterialForm.DUST).get(),
                ERMaterials.STEEL.requireItem(MaterialForm.DUST).get(),
                ERMaterials.TITANIUM.requireItem(MaterialForm.DUST).get(),
                ERMaterials.SUPERCONDUCTOR_ALLOY.requireItem(MaterialForm.DUST).get()
        );
        for (Item dust : gatedDusts) {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(dust));
            helper.assertTrue(recipes.getRecipeFor(RecipeType.SMELTING, input, level).isEmpty(),
                    "Gated dust must not smelt in vanilla furnace: " + dust);
            helper.assertTrue(recipes.getRecipeFor(RecipeType.BLASTING, input, level).isEmpty(),
                    "Gated dust must not blast in vanilla blast furnace: " + dust);
        }

        List<Item> earlyDusts = List.of(
                ERMaterials.IRON.requireItem(MaterialForm.DUST).get(),
                ERMaterials.COPPER.requireItem(MaterialForm.DUST).get(),
                ERMaterials.GOLD.requireItem(MaterialForm.DUST).get(),
                ERMaterials.TIN.requireItem(MaterialForm.DUST).get(),
                ERMaterials.BRONZE.requireItem(MaterialForm.DUST).get(),
                ERMaterials.SILICON.requireItem(MaterialForm.DUST).get()
        );
        for (Item dust : earlyDusts) {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(dust));
            helper.assertTrue(recipes.getRecipeFor(RecipeType.SMELTING, input, level).isPresent(),
                    "Early dust must keep vanilla smelting recipe: " + dust);
            helper.assertTrue(recipes.getRecipeFor(RecipeType.BLASTING, input, level).isPresent(),
                    "Early dust must keep vanilla blasting recipe: " + dust);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void parallelCrusherNeverOverbillsWhenOutputSlotsAreNearlyFull(GameTestHelper helper) {
        // Régression Audit #2 : Broyeur parallèle T1 (x2) avec 63 graviers + 64 terres en sortie.
        // Avec 1 OU 2 pierres en entrée, seule 1 sortie tient -> la machine doit facturer EXACTEMENT 800 FE dans les deux cas.
        for (int n = 1; n <= 2; n++) {
            BlockPos p = new BlockPos(n * 2, 2, 4);
            helper.setBlock(p, ERBlocks.CRUSHER.get());
            CrusherBlockEntity crusher = helper.getBlockEntity(p);
            crusher.getUpgrades().tryInstall(UpgradeType.PARALLEL_T1);
            crusher.getInventory().setStackInSlot(CrusherBlockEntity.INPUT_SLOT, new ItemStack(Items.COBBLESTONE, n));
            crusher.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY, new ItemStack(Items.GRAVEL, 63));
            crusher.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_SECONDARY, new ItemStack(Items.DIRT, 64));
            var energy = crusher.getEnergyStorage(null);
            int start = energy.receiveEnergy(4096, false);
            tickCrusher(helper, p, crusher, 40);
            int spent = start - energy.getEnergyStored();
            int remaining = crusher.getInventory().getStackInSlot(CrusherBlockEntity.INPUT_SLOT).getCount();
            int gravel = crusher.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY).getCount();
            helper.assertTrue(spent == 800,
                    "Parallel crusher must bill 800 FE when only 1 output fits (inputs=" + n + "), got " + spent);
            helper.assertTrue(remaining == n - 1 && gravel == 64,
                    "Expected remaining=" + (n - 1) + " and gravel=64, got rem=" + remaining + ", gravel=" + gravel);
        }

        // Quand le 2e slot de sortie est libre (63 graviers + vide), le lot x2 complet doit tourner (1600 FE, 0 restant, 65 graviers)
        BlockPos p2 = new BlockPos(6, 2, 4);
        helper.setBlock(p2, ERBlocks.CRUSHER.get());
        CrusherBlockEntity c2 = helper.getBlockEntity(p2);
        c2.getUpgrades().tryInstall(UpgradeType.PARALLEL_T1);
        c2.getInventory().setStackInSlot(CrusherBlockEntity.INPUT_SLOT, new ItemStack(Items.COBBLESTONE, 2));
        c2.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY, new ItemStack(Items.GRAVEL, 63));
        var e2 = c2.getEnergyStorage(null);
        int start2 = e2.receiveEnergy(4096, false);
        tickCrusher(helper, p2, c2, 40);
        int spent2 = start2 - e2.getEnergyStored();
        int rem2 = c2.getInventory().getStackInSlot(CrusherBlockEntity.INPUT_SLOT).getCount();
        int totalGravel = c2.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY).getCount()
                + c2.getInventory().getStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_SECONDARY).getCount();
        helper.assertTrue(spent2 == 1600 && rem2 == 0 && totalGravel == 65,
                "Expected full x2 batch (1600 FE, 0 rem, 65 gravel), got FE=" + spent2 + ", rem=" + rem2 + ", gravel=" + totalGravel);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void distillationAndSieveRejectInvalidBounds(GameTestHelper helper) {
        FluidStack water = new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 100);
        assertThrowsIllegalArgument(helper, "DistillationRecipe duration <= 0",
                () -> new DistillationRecipe(water, List.of(water), List.of(), 0, 10));
        assertThrowsIllegalArgument(helper, "DistillationRecipe energy < 0",
                () -> new DistillationRecipe(water, List.of(water), List.of(), 20, -1));
        assertThrowsIllegalArgument(helper, "SieveRecipe duration <= 0",
                () -> new SieveRecipe(Ingredient.of(Items.DIRT), List.of(), 0, 10));
        assertThrowsIllegalArgument(helper, "SieveRecipe energy < 0",
                () -> new SieveRecipe(Ingredient.of(Items.DIRT), List.of(), 20, -1));
        helper.succeed();
    }

    private static void assertThrowsIllegalArgument(GameTestHelper helper, String label, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        helper.fail("Expected IllegalArgumentException for " + label);
    }

    private static void clearCrusherSlots(CrusherBlockEntity crusher) {
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.INPUT_SLOT, ItemStack.EMPTY);
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_PRIMARY, ItemStack.EMPTY);
        crusher.getInventory().setStackInSlot(CrusherBlockEntity.OUTPUT_SLOT_SECONDARY, ItemStack.EMPTY);
    }

    private static void tickCrusher(GameTestHelper helper, BlockPos relPos, CrusherBlockEntity crusher, int ticks) {
        BlockPos absPos = helper.absolutePos(relPos);
        for (int i = 0; i < ticks; i++) {
            crusher.serverTick(helper.getLevel(), absPos, helper.getBlockState(relPos));
        }
    }
}
