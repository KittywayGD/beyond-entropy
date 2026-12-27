package com.beyondentropy.entropicresearch.gametest;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.RelativeSide;
import com.beyondentropy.entropicresearch.machine.crusher.CrusherBlockEntity;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorBlockEntity;
import com.beyondentropy.entropicresearch.machine.press.MechanicalPressBlockEntity;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineBlockEntity;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

    private static void tickCrusher(GameTestHelper helper, BlockPos relPos, CrusherBlockEntity crusher, int ticks) {
        BlockPos absPos = helper.absolutePos(relPos);
        for (int i = 0; i < ticks; i++) {
            crusher.serverTick(helper.getLevel(), absPos, helper.getBlockState(relPos));
        }
    }
}
