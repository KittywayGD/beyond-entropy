package com.beyondentropy.entropicresearch.gametest;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.MagicFluidBridge;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.item.MultiblockBuilderItem;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.press.MechanicalPressBlockEntity;
import com.beyondentropy.entropicresearch.machine.upgrade.UpgradeType;
import com.beyondentropy.entropicresearch.multiblock.IMultiblockController;
import com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprint;
import com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprints;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.multiblock.accelerator.ParticleAcceleratorBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.bioreactor.BioreactorBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cryogenic.CryogenicPlantBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.exoticforge.ExoticForgeBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.petrochemical.PetrochemicalComplexBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.photolithography.PhotolithographyUnitBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.quantumstabilizer.QuantumStabilizerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlock;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.EnergyPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.RedstonePortBlockEntity;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.material.MaterialForm;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Tests de bout en bout du cycle de vie des 15 multiblocks, de leur orientation,
 * des grades structurels, de la persistance NBT et de la non-duplication au démontage
 * ({@code ./gradlew runGameTestServer}).
 */
@GameTestHolder(EntropicResearch.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MultiblockLifecycleGameTests {
    private static final String TEMPLATE_9 = "empty_9x9x9";
    private static final String TEMPLATE_15 = "empty_15x15x15";

    private MultiblockLifecycleGameTests() {}

    @GameTest(template = TEMPLATE_15)
    public static void allMultiblocksHaveZeroFloatingBlocks(GameTestHelper helper) {
        java.util.Map<String, MultiblockPattern> patterns = new java.util.LinkedHashMap<>();
        patterns.put("blast_furnace", BlastFurnaceControllerBlockEntity.PATTERN);
        patterns.put("distillation_tower", DistillationTowerBlockEntity.PATTERN);
        patterns.put("cleanroom", CleanroomBlockEntity.PATTERN);
        patterns.put("petrochemical_complex", PetrochemicalComplexBlockEntity.PATTERN);
        patterns.put("photolithography_unit", PhotolithographyUnitBlockEntity.PATTERN);
        patterns.put("convergence_chamber", ConvergenceChamberBlockEntity.PATTERN);
        patterns.put("cryogenic_plant", CryogenicPlantBlockEntity.PATTERN);
        patterns.put("plasma_synthesizer", PlasmaSynthesizerBlockEntity.PATTERN);
        patterns.put("technomagic_bioreactor", BioreactorBlockEntity.PATTERN);
        patterns.put("particle_accelerator", ParticleAcceleratorBlockEntity.PATTERN);
        patterns.put("exotic_matter_forge", ExoticForgeBlockEntity.PATTERN);
        patterns.put("fusion_chamber", FusionChamberBlockEntity.PATTERN);
        patterns.put("extreme_assembler", ExtremeAssemblerBlockEntity.PATTERN);
        patterns.put("quantum_stabilizer", QuantumStabilizerBlockEntity.PATTERN);
        patterns.put("entropy_reverser", EntropyReverserBlockEntity.PATTERN);

        StringBuilder failures = new StringBuilder();
        for (var entry : patterns.entrySet()) {
            List<MultiblockPattern.Cell> floating = entry.getValue().findDisconnectedCells();
            if (!floating.isEmpty()) {
                failures.append(entry.getKey()).append(" has ").append(floating.size()).append(" disconnected cells (first 5: ");
                for (int i = 0; i < Math.min(5, floating.size()); i++) {
                    var c = floating.get(i);
                    if (i > 0) failures.append(", ");
                    failures.append(c.symbol()).append("@(").append(c.x()).append(',').append(c.y()).append(',').append(c.z()).append(')');
                }
                failures.append("); ");
            }
        }
        helper.assertTrue(failures.isEmpty(), "Floating / non-6-connected blocks detected: " + failures);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void compactMultiblocksFormFromBlueprints(GameTestHelper helper) {
        List<Block> compactControllers = List.of(
                ERBlocks.BLAST_FURNACE_CONTROLLER.get(),
                ERBlocks.DISTILLATION_TOWER_CONTROLLER.get(),
                ERBlocks.CLEANROOM_CONTROLLER.get(),
                ERBlocks.PETROCHEMICAL_CONTROLLER.get(),
                ERBlocks.PHOTOLITHOGRAPHY_CONTROLLER.get(),
                ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get(),
                ERBlocks.CRYOGENIC_CONTROLLER.get(),
                ERBlocks.PLASMA_SYNTHESIZER_CONTROLLER.get(),
                ERBlocks.BIOREACTOR_CONTROLLER.get()
        );
        for (Block controllerBlock : compactControllers) {
            clearBox(helper, 15);
            BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
            IMultiblockController ctrl = requireController(helper, anchor);
            helper.assertTrue(ctrl.isFormed(), "Multiblock failed to form: " + ctrl.getMultiblockId());
            helper.assertTrue(ctrl.getStructuralTier() != StructuralTier.NONE,
                    "Formed multiblock should have a structural tier: " + ctrl.getMultiblockId());
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void fusionChamberFormsFromBlueprint(GameTestHelper helper) {
        assertLargeMonumentForms(helper, ERBlocks.FUSION_CHAMBER_CONTROLLER.get(), StructuralTier.T7_SUPERCONDUCTING);
    }

    @GameTest(template = TEMPLATE_15)
    public static void quantumStabilizerFormsFromBlueprint(GameTestHelper helper) {
        assertLargeMonumentForms(helper, ERBlocks.QUANTUM_STABILIZER_CONTROLLER.get(), StructuralTier.T9_DRACONIC);
    }

    @GameTest(template = TEMPLATE_15)
    public static void particleAcceleratorFormsFromBlueprint(GameTestHelper helper) {
        assertLargeMonumentForms(helper, ERBlocks.ACCELERATOR_CONTROLLER.get(), StructuralTier.T7_SUPERCONDUCTING);
    }

    @GameTest(template = TEMPLATE_15)
    public static void exoticForgeAndExtremeAssemblerFormFromBlueprints(GameTestHelper helper) {
        assertLargeMonumentFormsNoSucceed(helper, ERBlocks.EXOTIC_FORGE_CONTROLLER.get(), StructuralTier.T7_SUPERCONDUCTING);
        assertLargeMonumentFormsNoSucceed(helper, ERBlocks.EXTREME_ASSEMBLER_CONTROLLER.get(), StructuralTier.T7_SUPERCONDUCTING);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void entropyReverser65x49x65FormsAndDisassemblesCleanly(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.ENTROPY_REVERSER_CONTROLLER.get();
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        BlockPos absAnchor = helper.absolutePos(new BlockPos(7, 2, 7)).above(80);
        var level = helper.getLevel();
        java.util.List<BlockPos> placed = new java.util.ArrayList<>();
        try {
            buildAbsFromBlueprint(level, absAnchor, controllerBlock, Direction.NORTH, placed);
            IMultiblockController ctrl = (IMultiblockController) level.getBlockEntity(absAnchor);
            helper.assertTrue(ctrl != null && ctrl.isFormed(), "Entropy Reverser 65x49x65 should form");
            helper.assertTrue(ctrl.getStructuralTier().meets(StructuralTier.T9_DRACONIC),
                    "Entropy Reverser tier too low: " + ctrl.getStructuralTier());

            MultiblockBlueprint.Slot casingSlot = bp.slots().stream()
                    .filter(s -> !s.requireAir() && s.primaryState() != null
                            && s.primaryState().is(ERBlocks.ENTROPIC_CASING.get()))
                    .findFirst()
                    .orElseThrow();
            BlockPos casingPos = bp.toWorldPos(absAnchor, Direction.NORTH, casingSlot.x(), casingSlot.y(), casingSlot.z());

            level.setBlock(casingPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            ctrl.validateStructure(level, level.getBlockState(absAnchor));
            helper.assertFalse(ctrl.isFormed(), "Entropy Reverser should unform when a casing is broken");

            level.setBlock(casingPos, ERBlocks.ENTROPIC_CASING.get().defaultBlockState(), Block.UPDATE_ALL);
            ctrl.validateStructure(level, level.getBlockState(absAnchor));
            helper.assertTrue(ctrl.isFormed(), "Entropy Reverser should re-form when the casing is restored");
        } finally {
            for (BlockPos p : placed) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void multiblocksFormInAllFourOrientations(GameTestHelper helper) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            clearBox(helper, 15);
            BlockPos anchor = buildFromBlueprint(helper, ERBlocks.PETROCHEMICAL_CONTROLLER.get(), facing);
            IMultiblockController ctrl = requireController(helper, anchor);
            helper.assertTrue(ctrl.isFormed(), "Petrochemical Complex failed to form facing " + facing);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void blastFurnaceReflectsStructuralTierUpgrades(GameTestHelper helper) {
        BlockPos anchor = buildFromBlueprint(helper, ERBlocks.BLAST_FURNACE_CONTROLLER.get(), Direction.NORTH);
        BlastFurnaceControllerBlockEntity bf = helper.getBlockEntity(anchor);
        helper.assertTrue(bf.isFormed(), "Blast furnace should form with firebrick");
        helper.assertTrue(bf.getStructuralTier() == StructuralTier.T1_STEEL,
                "Expected T1_STEEL, got " + bf.getStructuralTier());

        replaceWalls(helper, anchor, ERBlocks.BLAST_FURNACE_CONTROLLER.get(),
                ERBlocks.FIREBRICK_CASING.get(), ERBlocks.REINFORCED_ALLOY_CASING.get());
        bf.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(bf.isFormed() && bf.getStructuralTier() == StructuralTier.T3_REINFORCED,
                "Expected T3_REINFORCED after upgrade, got " + bf.getStructuralTier());

        replaceWalls(helper, anchor, ERBlocks.BLAST_FURNACE_CONTROLLER.get(),
                ERBlocks.REINFORCED_ALLOY_CASING.get(), ERBlocks.CERAMIC_COMPOSITE_CASING.get());
        bf.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(bf.isFormed() && bf.getStructuralTier() == StructuralTier.T5_CERAMIC,
                "Expected T5_CERAMIC after upgrade, got " + bf.getStructuralTier());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void multiblockNbtRoundTripAndDropContentsNeverDuplicate(GameTestHelper helper) {
        BlockPos anchor = buildFromBlueprint(helper, ERBlocks.PETROCHEMICAL_CONTROLLER.get(), Direction.NORTH);
        PetrochemicalComplexBlockEntity complex = helper.getBlockEntity(anchor);
        helper.assertTrue(complex.isFormed(), "Complex should be formed");

        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_0,
                new ItemStack(ERItems.POLYMER_PELLET.get(), 12));
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT,
                new ItemStack(ERItems.CATALYTIC_BED.get(), 1));
        complex.getInputTanks().get(0).fill(
                new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 3_500), IFluidHandler.FluidAction.EXECUTE);
        complex.getUpgrades().tryInstall(UpgradeType.SPEED);
        complex.getUpgrades().tryInstall(UpgradeType.EFFICIENCY);
        complex.getUpgrades().tryInstall(UpgradeType.PARALLEL_T2);

        // 1. Round-trip NBT complet (simulation sauvegarde / rechargement monde)
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CompoundTag saved = complex.saveWithFullMetadata(registries);
        PetrochemicalComplexBlockEntity reloaded = new PetrochemicalComplexBlockEntity(
                helper.absolutePos(anchor), helper.getBlockState(anchor));
        reloaded.loadWithComponents(saved, registries);

        helper.assertTrue(reloaded.getInventory().getStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_0).getCount() == 12,
                "Input stack count lost across NBT reload");
        helper.assertTrue(reloaded.getInventory().getStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT).is(ERItems.CATALYTIC_BED.get()),
                "Catalyst lost across NBT reload");
        helper.assertTrue(reloaded.getInputTanks().get(0).getFluidAmount() == 3_500,
                "Input fluid amount lost across NBT reload");
        helper.assertTrue(reloaded.getUpgrades().speedCount() == 1
                        && reloaded.getUpgrades().efficiencyCount() == 1
                        && reloaded.getUpgrades().parallelTier() == 2,
                "Upgrades lost across NBT reload");

        // 2. dropContents doit vider l'inventaire et les upgrades : un 2e appel ne doit rien dupliquer
        BlockPos absAnchor = helper.absolutePos(anchor);
        complex.dropContents(helper.getLevel(), absAnchor);
        int droppedOnce = countDroppedItems(helper, absAnchor);
        helper.assertTrue(droppedOnce == 12 + 1 + 3,
                "Expected 16 total dropped items (12 pellets + 1 catalyst + 3 upgrades), got " + droppedOnce);

        complex.dropContents(helper.getLevel(), absAnchor);
        int droppedTwice = countDroppedItems(helper, absAnchor);
        helper.assertTrue(droppedTwice == droppedOnce,
                "Second dropContents duplicated items: before=" + droppedOnce + ", after=" + droppedTwice);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void singleBlockMachineNbtAndDropAreLosslessAndIdempotent(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, ERBlocks.MECHANICAL_PRESS.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        MechanicalPressBlockEntity press = helper.getBlockEntity(pos);

        press.getInventory().setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 8));
        press.getUpgrades().tryInstall(UpgradeType.SPEED);
        press.getUpgrades().tryInstall(UpgradeType.PARALLEL_T1);
        int received = press.getEnergyStorage(null).receiveEnergy(4_000, false);
        helper.assertTrue(received == 4_000, "Expected 4000 FE accepted, got " + received);

        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CompoundTag saved = press.saveWithFullMetadata(registries);
        MechanicalPressBlockEntity reloaded = new MechanicalPressBlockEntity(
                helper.absolutePos(pos), helper.getBlockState(pos));
        reloaded.loadWithComponents(saved, registries);

        helper.assertTrue(reloaded.getInventory().getStackInSlot(0).getCount() == 8, "Press input lost on reload");
        helper.assertTrue(reloaded.getEnergyStorage(null).getEnergyStored() == 4_000, "Press energy lost on reload");
        helper.assertTrue(reloaded.getUpgrades().speedCount() == 1 && reloaded.getUpgrades().parallelTier() == 1,
                "Press upgrades lost on reload");

        BlockPos absPos = helper.absolutePos(pos);
        press.dropContents(helper.getLevel(), absPos);
        int firstDrop = countDroppedItems(helper, absPos);
        helper.assertTrue(firstDrop == 8 + 2, "Expected 10 dropped items, got " + firstDrop);
        press.dropContents(helper.getLevel(), absPos);
        int secondDrop = countDroppedItems(helper, absPos);
        helper.assertTrue(secondDrop == firstDrop, "Press dropContents duplicated items on second call");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void redstonePortAcceptsAnyCasingSlotAndControlsPause(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.PETROCHEMICAL_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        PetrochemicalComplexBlockEntity complex = helper.getBlockEntity(anchor);
        helper.assertTrue(complex.isFormed(), "Complex should form before adding Redstone Port");
        StructuralTier tierBefore = complex.getStructuralTier();

        // Remplace un revêtement arrière (z=6) par un Port Redstone
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        MultiblockBlueprint.Slot wallSlot = bp.slots().stream()
                .filter(s -> !s.requireAir() && s.primaryState() != null
                        && s.primaryState().is(ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                        && s.y() == 1 && s.z() == 6)
                .findFirst()
                .orElseThrow();
        BlockPos portPos = bp.toWorldPos(anchor, Direction.NORTH, wallSlot.x(), wallSlot.y(), wallSlot.z());
        helper.setBlock(portPos, ERBlocks.REDSTONE_PORT.get().defaultBlockState());

        complex.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(complex.isFormed(), "Complex must stay formed with Redstone Port on wall");
        helper.assertTrue(complex.getStructuralTier() == tierBefore,
                "Redstone Port must not downgrade structural tier");

        RedstonePortBlockEntity rsPort = helper.getBlockEntity(portPos);
        helper.assertFalse(rsPort.shouldPause(helper.getLevel()), "Unpowered PAUSE_ON_HIGH should not pause");

        // Alimente le Port Redstone avec un bloc de redstone juste derrière
        BlockPos redstoneBlockPos = portPos.south();
        helper.setBlock(redstoneBlockPos, Blocks.REDSTONE_BLOCK.defaultBlockState());
        helper.assertTrue(rsPort.shouldPause(helper.getLevel()), "Powered PAUSE_ON_HIGH should pause");

        // En mode ACTIVE_ON_HIGH, alimenté ne doit plus mettre en pause
        rsPort.cycleMode();
        helper.assertFalse(rsPort.shouldPause(helper.getLevel()), "Powered ACTIVE_ON_HIGH should run");
        helper.setBlock(redstoneBlockPos, Blocks.AIR);
        helper.assertTrue(rsPort.shouldPause(helper.getLevel()), "Unpowered ACTIVE_ON_HIGH should pause");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void fluidPurgeDrainsControllerAndStructurePorts(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.PETROCHEMICAL_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        PetrochemicalComplexBlockEntity complex = helper.getBlockEntity(anchor);
        helper.assertTrue(complex.isFormed(), "Complex should be formed");

        complex.getInputTanks().get(0).fill(
                new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 4_000), IFluidHandler.FluidAction.EXECUTE);
        complex.getOutputTanks().get(0).fill(
                new FluidStack(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 2_000), IFluidHandler.FluidAction.EXECUTE);

        // Remplit aussi un port fluide de la structure
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        MultiblockBlueprint.Slot fluidPortSlot = bp.slots().stream()
                .filter(s -> s.primaryState() != null && s.primaryState().is(ERBlocks.FLUID_INPUT_PORT.get()))
                .findFirst()
                .orElseThrow();
        BlockPos fpPos = bp.toWorldPos(anchor, Direction.NORTH, fluidPortSlot.x(), fluidPortSlot.y(), fluidPortSlot.z());
        FluidPortBlockEntity fp = helper.getBlockEntity(fpPos);
        fp.getInternalTank().fill(
                new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 3_000), IFluidHandler.FluidAction.EXECUTE);

        complex.purgeAllFluids();
        helper.assertTrue(complex.getInputTanks().get(0).isEmpty(), "Controller input tank should be empty after purge");
        helper.assertTrue(complex.getOutputTanks().get(0).isEmpty(), "Controller output tank should be empty after purge");
        helper.assertTrue(fp.getInternalTank().isEmpty(), "Structure fluid port tank should be empty after purge");

        // Vérifie aussi la persistance du mode Démontage du Constructeur
        ItemStack builder = new ItemStack(ERItems.MULTIBLOCK_BUILDER.get());
        helper.assertFalse(MultiblockBuilderItem.isDismantleMode(builder), "Builder should default to Build mode");
        MultiblockBuilderItem.setDismantleMode(builder, true);
        helper.assertTrue(MultiblockBuilderItem.isDismantleMode(builder), "Builder should toggle to Dismantle mode");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void electricHeaterPortHeatsBlastFurnaceOnDemandOnly(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.BLAST_FURNACE_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        BlastFurnaceControllerBlockEntity bf = helper.getBlockEntity(anchor);
        helper.assertTrue(bf.isFormed(), "Blast furnace should form before adding Electric Heater Port");
        StructuralTier tierBefore = bf.getStructuralTier();

        // Remplace une brique réfractaire de mur par un Port de chauffage électrique
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        MultiblockBlueprint.Slot wallSlot = bp.slots().stream()
                .filter(s -> !s.requireAir() && s.primaryState() != null
                        && s.primaryState().is(ERBlocks.FIREBRICK_CASING.get())
                        && s.y() == 1)
                .findFirst()
                .orElseThrow();
        BlockPos heaterPos = bp.toWorldPos(anchor, Direction.NORTH, wallSlot.x(), wallSlot.y(), wallSlot.z());
        helper.setBlock(heaterPos, ERBlocks.ELECTRIC_HEATER_PORT.get().defaultBlockState());

        bf.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(bf.isFormed(), "Blast furnace must stay formed with Electric Heater Port");
        helper.assertTrue(bf.hasElectricHeater(), "Blast furnace must detect Electric Heater Port");
        helper.assertTrue(bf.getStructuralTier() == tierBefore,
                "Electric Heater Port must not downgrade structural tier");

        ElectricHeaterPortBlockEntity heater = helper.getBlockEntity(heaterPos);
        int initialEnergy = 0;
        for (int k = 0; k < 8; k++) {
            initialEnergy += heater.getEnergyStorage(null).receiveEnergy(ElectricHeaterPortBlockEntity.MAX_RECEIVE, false);
        }
        helper.assertTrue(initialEnergy >= 500_000, "Heater should accept FE, got " + initialEnergy);

        // 1) Sans recette active : après la séquence de démarrage, ne doit PAS chauffer et consommer 0 FE
        BlockPos absAnchor = helper.absolutePos(anchor);
        for (int i = 0; i < 120; i++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
        }
        helper.assertTrue(bf.getTemperature() == BlastFurnaceControllerBlockEntity.AMBIENT_TEMP,
                "Without active recipe, blast furnace must stay at ambient temp, got " + bf.getTemperature());
        helper.assertTrue(heater.getEnergyStored() == initialEnergy,
                "Without active recipe, electric heater must consume 0 FE");
        helper.assertFalse(helper.getBlockState(heaterPos).getValue(ElectricHeaterPortBlock.LIT),
                "Without active recipe, electric heater must stay unlit");

        // 2) Recette Fonte (1x Fer + 1x Charbon -> 900 °C) : chauffe électriquement à exactement 900 °C sans combustible
        bf.getInventory().setStackInSlot(BlastFurnaceControllerBlockEntity.INPUT_SLOT_0, new ItemStack(Items.IRON_INGOT, 1));
        bf.getInventory().setStackInSlot(BlastFurnaceControllerBlockEntity.INPUT_SLOT_1, new ItemStack(Items.COAL, 1));
        for (int i = 0; i < 100; i++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
        }
        helper.assertTrue(bf.getTemperature() == 900,
                "Electric heater must clamp temperature to exact recipe target (900 °C), got " + bf.getTemperature());
        helper.assertTrue(heater.getEnergyStored() < initialEnergy,
                "Electric heater must consume FE while heating/holding recipe");
        helper.assertTrue(helper.getBlockState(heaterPos).getValue(ElectricHeaterPortBlock.LIT),
                "Electric heater must be lit while active");

        // 3) Fin de recette : sortie produite (dans le contrôleur ou poussée vers l'ItemOutputPort), puis coupure électrique (0 FE/t)
        for (int i = 0; i < 240; i++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
        }
        boolean produced = !bf.getInventory().getStackInSlot(BlastFurnaceControllerBlockEntity.OUTPUT_SLOT).isEmpty();
        if (!produced) {
            for (MultiblockBlueprint.Slot s : bp.slots()) {
                if (s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_OUTPUT_PORT.get())) {
                    BlockPos outPos = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                    if (helper.getBlockEntity(outPos) instanceof MultiblockPortBlockEntity outPort) {
                        for (int slot = 0; slot < outPort.getInternalInventory().getSlots(); slot++) {
                            if (!outPort.getInternalInventory().getStackInSlot(slot).isEmpty()) {
                                produced = true;
                                break;
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(produced,
                "Blast furnace should produce Cast Iron electrically without solid fuel");
        int energyAfterDone = heater.getEnergyStored();
        for (int i = 0; i < 20; i++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
        }
        helper.assertTrue(heater.getEnergyStored() == energyAfterDone,
                "Once recipe finishes, electric heater must stop consuming FE");
        helper.assertFalse(helper.getBlockState(heaterPos).getValue(ElectricHeaterPortBlock.LIT),
                "Once recipe finishes, electric heater must turn off");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void blastFurnacePrefersHighestTierRecipeWhenOverlapping(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.BLAST_FURNACE_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        BlastFurnaceControllerBlockEntity bf = helper.getBlockEntity(anchor);
        helper.assertTrue(bf.isFormed(), "Blast furnace should form");

        // Ajoute un Port de chauffage électrique pour chauffer rapidement à 1400°C
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        MultiblockBlueprint.Slot wallSlot = bp.slots().stream()
                .filter(s -> !s.requireAir() && s.primaryState() != null
                        && s.primaryState().is(ERBlocks.FIREBRICK_CASING.get())
                        && s.y() == 1)
                .findFirst()
                .orElseThrow();
        BlockPos heaterPos = bp.toWorldPos(anchor, Direction.NORTH, wallSlot.x(), wallSlot.y(), wallSlot.z());
        helper.setBlock(heaterPos, ERBlocks.ELECTRIC_HEATER_PORT.get().defaultBlockState());

        // Améliore la structure au grade T3 (Alliage renforcé) : direct_steel_t3 (T3) et cast_iron_ingot (T1) correspondent tous les 2 !
        replaceWalls(helper, anchor, controllerBlock,
                ERBlocks.FIREBRICK_CASING.get(), ERBlocks.REINFORCED_ALLOY_CASING.get());
        bf.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(bf.isFormed() && bf.getStructuralTier() == StructuralTier.T3_REINFORCED,
                "Expected T3_REINFORCED, got " + bf.getStructuralTier());

        ElectricHeaterPortBlockEntity heater = helper.getBlockEntity(heaterPos);
        heater.getEnergyStorage(null).receiveEnergy(200_000, false);

        // 2x Iron Ingot + 2x Coal : doit choisir direct_steel_t3 (T3 -> 2x Steel Ingot), jamais cast_iron_ingot (T1)
        bf.getInventory().setStackInSlot(BlastFurnaceControllerBlockEntity.INPUT_SLOT_0, new ItemStack(Items.IRON_INGOT, 2));
        bf.getInventory().setStackInSlot(BlastFurnaceControllerBlockEntity.INPUT_SLOT_1, new ItemStack(Items.COAL, 2));

        BlockPos absAnchor = helper.absolutePos(anchor);
        var steelItem = ERMaterials.STEEL.requireItem(MaterialForm.INGOT).get();
        ItemStack produced = ItemStack.EMPTY;
        for (int i = 0; i < 600 && produced.isEmpty(); i++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            ItemStack ctrlOut = bf.getInventory().getStackInSlot(BlastFurnaceControllerBlockEntity.OUTPUT_SLOT);
            if (!ctrlOut.isEmpty()) {
                produced = ctrlOut.copy();
                break;
            }
            for (MultiblockBlueprint.Slot s : bp.slots()) {
                if (s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_OUTPUT_PORT.get())) {
                    BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                    if (helper.getBlockEntity(p) instanceof MultiblockPortBlockEntity port) {
                        for (int k = 0; k < port.getInternalInventory().getSlots(); k++) {
                            ItemStack st = port.getInternalInventory().getStackInSlot(k);
                            if (!st.isEmpty()) {
                                produced = st.copy();
                                break;
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(!produced.isEmpty() && produced.is(steelItem) && produced.getCount() == 2,
                "T3 Blast Furnace with 2x Iron + 2x Coal must run direct_steel_t3 (2x Steel), got: " + produced);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void petrochemicalOrderIndependentFluidsItemsAndMultiCatalyst(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.PETROCHEMICAL_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        PetrochemicalComplexBlockEntity complex = helper.getBlockEntity(anchor);
        helper.assertTrue(complex.isFormed(), "Petrochemical Complex should form");

        // Upgrade walls to T3 Reinforced so min_tier=2 recipes (engineering_polymer & etching_acid) run
        replaceWalls(helper, anchor, controllerBlock,
                ERBlocks.INDUSTRIAL_STEEL_CASING.get(), ERBlocks.REINFORCED_ALLOY_CASING.get());
        complex.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(complex.isFormed() && complex.getStructuralTier().meets(StructuralTier.T3_REINFORCED),
                "Petrochemical Complex should reach T3_REINFORCED, got " + complex.getStructuralTier());

        // Charge all Energy Input Ports
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        for (MultiblockBlueprint.Slot s : bp.slots()) {
            if (s.primaryState() != null && s.primaryState().is(ERBlocks.ENERGY_INPUT_PORT.get())) {
                BlockPos epPos = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                if (helper.getBlockEntity(epPos) instanceof EnergyPortBlockEntity ep) {
                    for (int k = 0; k < 20; k++) {
                        ep.getEnergyStorage(null).receiveEnergy(EnergyPortBlockEntity.MAX_RECEIVE, false);
                    }
                }
            }
        }

        // 1) Multi-catalyseurs simultanés : catalytic_membrane en slot 4, catalytic_bed en slot 6
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT,
                new ItemStack(ERItems.CATALYTIC_MEMBRANE.get(), 1));
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT + 2,
                new ItemStack(ERItems.CATALYTIC_BED.get(), 1));

        // Vérifie que l'automatisation (AE2/pipes) ne peut PAS extraire les catalyseurs (slots 4..7)
        var autoItems = complex.getAutomationItemHandler(Direction.NORTH);
        helper.assertTrue(autoItems != null, "Formed controller must expose automation item handler");
        for (int slot = PetrochemicalComplexBlockEntity.CATALYST_SLOT;
             slot < PetrochemicalComplexBlockEntity.SLOT_COUNT; slot++) {
            helper.assertTrue(autoItems.extractItem(slot, 1, true).isEmpty(),
                    "Automation must never extract catalyst from slot " + slot);
        }

        // 2) Un SEUL Fluid Input Port reçoit les 2 fluides en ordre INVERSÉ (solvent AVANT cracked_hydrocarbon)
        MultiblockBlueprint.Slot fluidPortSlot = bp.slots().stream()
                .filter(s -> s.primaryState() != null && s.primaryState().is(ERBlocks.FLUID_INPUT_PORT.get()))
                .findFirst()
                .orElseThrow();
        BlockPos fpPos = bp.toWorldPos(anchor, Direction.NORTH, fluidPortSlot.x(), fluidPortSlot.y(), fluidPortSlot.z());
        FluidPortBlockEntity fp = helper.getBlockEntity(fpPos);
        IFluidHandler portHandler = fp.getExternalFluidHandler(Direction.NORTH);
        int f1 = portHandler.fill(new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250), IFluidHandler.FluidAction.EXECUTE);
        int f2 = portHandler.fill(new FluidStack(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(f1 == 250 && f2 == 500,
                "Single FluidInputPort must accept 2 distinct fluids without jamming: f1=" + f1 + ", f2=" + f2);

        // Items en ordre INVERSÉ pour engineering_polymer (coal en slot 0, polymer_pellet en slot 1)
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_0,
                new ItemStack(Items.COAL, 2));
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_1,
                new ItemStack(ERItems.POLYMER_PELLET.get(), 4));

        BlockPos absAnchor = helper.absolutePos(anchor);
        ItemStack producedItem = ItemStack.EMPTY;
        for (int i = 0; i < 400 && producedItem.isEmpty(); i++) {
            complex.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            for (int outSlot = PetrochemicalComplexBlockEntity.OUTPUT_SLOT_0;
                 outSlot <= PetrochemicalComplexBlockEntity.OUTPUT_SLOT_1; outSlot++) {
                ItemStack st = complex.getInventory().getStackInSlot(outSlot);
                if (!st.isEmpty()) {
                    producedItem = st.copy();
                    break;
                }
            }
            if (producedItem.isEmpty()) {
                for (MultiblockBlueprint.Slot s : bp.slots()) {
                    if (s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_OUTPUT_PORT.get())) {
                        BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                        if (helper.getBlockEntity(p) instanceof MultiblockPortBlockEntity port) {
                            for (int k = 0; k < port.getInternalInventory().getSlots(); k++) {
                                ItemStack st = port.getInternalInventory().getStackInSlot(k);
                                if (!st.isEmpty()) {
                                    producedItem = st.copy();
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(producedItem.is(ERItems.ENGINEERING_POLYMER.get()) && producedItem.getCount() == 4,
                "Expected 4x engineering_polymer with swapped fluids/items and catalyst in slot 6, got: " + producedItem);

        // 3) Enchaîne directement etching_acid (catalytic_membrane en slot 4) via IFluidHandler DIRECT du contrôleur
        // (simulation Pattern Provider AE2 collé au contrôleur), fluides encore en ordre INVERSÉ !
        complex.purgeAllFluids();
        IFluidHandler ctrlFluids = complex.getAutomationFluidHandler(Direction.NORTH);
        helper.assertTrue(ctrlFluids != null, "Formed controller must expose automation fluid handler");
        int cf1 = ctrlFluids.fill(new FluidStack(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE);
        int cf2 = ctrlFluids.fill(new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(cf1 == 500 && cf2 == 500,
                "Controller automation fluid handler must accept both fluids regardless of order: cf1=" + cf1 + ", cf2=" + cf2);

        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_0, new ItemStack(Items.QUARTZ, 2));
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_1, new ItemStack(Items.REDSTONE, 4));

        boolean etchingProduced = false;
        for (int i = 0; i < 400 && !etchingProduced; i++) {
            complex.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            for (var tank : complex.getOutputTanks()) {
                if (tank.getFluid().is(ERFluids.ETCHING_ACID_SOURCE.get()) && tank.getFluidAmount() >= 1_000) {
                    etchingProduced = true;
                    break;
                }
            }
            if (!etchingProduced) {
                for (MultiblockBlueprint.Slot s : bp.slots()) {
                    if (s.primaryState() != null && s.primaryState().is(ERBlocks.FLUID_OUTPUT_PORT.get())) {
                        BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                        if (helper.getBlockEntity(p) instanceof FluidPortBlockEntity outFp) {
                            for (var t : outFp.getInternalTanks()) {
                                if (t.getFluid().is(ERFluids.ETCHING_ACID_SOURCE.get()) && t.getFluidAmount() >= 1_000) {
                                    etchingProduced = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(etchingProduced,
                "Expected etching_acid produced using catalytic_membrane in slot 4 without swapping catalysts");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void legacyFiveSlotInventoryUpgradesCleanlyToMultiCatalyst(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 4);
        BlockState state = ERBlocks.PETROCHEMICAL_CONTROLLER.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH);
        HolderLookup.Provider registries = helper.getLevel().registryAccess();

        // Simule une sauvegarde legacy à 5 slots (Size=5) avec un catalyseur dans l'ancien slot 4
        net.neoforged.neoforge.items.ItemStackHandler legacyInv = new net.neoforged.neoforge.items.ItemStackHandler(5);
        legacyInv.setStackInSlot(0, new ItemStack(ERItems.POLYMER_PELLET.get(), 6));
        legacyInv.setStackInSlot(4, new ItemStack(ERItems.CATALYTIC_BED.get(), 1));

        CompoundTag saved = new CompoundTag();
        saved.put("Inventory", legacyInv.serializeNBT(registries));

        PetrochemicalComplexBlockEntity reloaded = new PetrochemicalComplexBlockEntity(
                helper.absolutePos(pos), state);
        reloaded.loadWithComponents(saved, registries);

        helper.assertTrue(reloaded.getInventory().getSlots() == PetrochemicalComplexBlockEntity.SLOT_COUNT,
                "Reloaded inventory must preserve 8 slots, got " + reloaded.getInventory().getSlots());
        helper.assertTrue(reloaded.getInventory().getStackInSlot(0).getCount() == 6,
                "Legacy slot 0 item must be preserved");
        helper.assertTrue(reloaded.getInventory().getStackInSlot(4).is(ERItems.CATALYTIC_BED.get()),
                "Legacy slot 4 catalyst must be preserved");
        reloaded.getInventory().setStackInSlot(7, new ItemStack(ERItems.CATALYTIC_MEMBRANE.get(), 1));
        helper.assertTrue(reloaded.getInventory().getStackInSlot(7).is(ERItems.CATALYTIC_MEMBRANE.get()),
                "New catalyst slot 7 must be writable after legacy reload");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void magicFluidBridgeAdaptsManaAndSourceLosslessly(GameTestHelper helper) {
        // 1) Mana Pool (1 mB = 1 Mana, lecture/insertion/extraction + rejet fluide étranger)
        final int[] poolMana = { 250_000 };
        final int poolCap = 1_000_000;
        IFluidHandler manaPool = MagicFluidBridge.wrapManaStorage(new MagicFluidBridge.ManaBacking() {
            @Override public int getCurrentMana() { return poolMana[0]; }
            @Override public int getCapacity() { return poolCap; }
            @Override public int getAvailableSpace() { return poolCap - poolMana[0]; }
            @Override public boolean isFull() { return poolMana[0] >= poolCap; }
            @Override public boolean canExtract() { return true; }
            @Override public void receiveMana(int delta) { poolMana[0] = Math.max(0, Math.min(poolCap, poolMana[0] + delta)); }
        });

        helper.assertTrue(manaPool.getFluidInTank(0).is(ERFluids.LIQUID_MANA_SOURCE.get())
                        && manaPool.getFluidInTank(0).getAmount() == 250_000,
                "Mana pool fluid view must report 250000 mB Liquid Mana");
        helper.assertTrue(manaPool.fill(new FluidStack(ERFluids.LIQUID_SOURCE_SOURCE.get(), 1_000),
                        IFluidHandler.FluidAction.EXECUTE) == 0,
                "Mana pool must reject Liquid Source");

        int simFill = manaPool.fill(new FluidStack(ERFluids.LIQUID_MANA_SOURCE.get(), 50_000),
                IFluidHandler.FluidAction.SIMULATE);
        helper.assertTrue(simFill == 50_000 && poolMana[0] == 250_000,
                "SIMULATE fill must not mutate mana pool");
        int realFill = manaPool.fill(new FluidStack(ERFluids.LIQUID_MANA_SOURCE.get(), 50_000),
                IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(realFill == 50_000 && poolMana[0] == 300_000,
                "EXECUTE fill must increase mana to 300000, got " + poolMana[0]);

        FluidStack drained = manaPool.drain(120_000, IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(drained.is(ERFluids.LIQUID_MANA_SOURCE.get())
                        && drained.getAmount() == 120_000 && poolMana[0] == 180_000,
                "Drain must extract 120000 mB Liquid Mana leaving 180000");

        // 2) Machine consommatrice (Runic Altar / Terra Plate) : insertion OK, extraction bloquée
        final int[] altarMana = { 5_000 };
        IFluidHandler altar = MagicFluidBridge.wrapManaStorage(new MagicFluidBridge.ManaBacking() {
            @Override public int getCurrentMana() { return altarMana[0]; }
            @Override public int getCapacity() { return 10_000; }
            @Override public int getAvailableSpace() { return 10_000 - altarMana[0]; }
            @Override public boolean isFull() { return altarMana[0] >= 10_000; }
            @Override public boolean canExtract() { return false; }
            @Override public void receiveMana(int delta) { altarMana[0] = Math.max(0, Math.min(10_000, altarMana[0] + delta)); }
        });
        helper.assertTrue(altar.drain(1_000, IFluidHandler.FluidAction.EXECUTE).isEmpty(),
                "Crafting Mana consumer must never allow pipes to drain mana out");
        helper.assertTrue(altar.fill(new FluidStack(ERFluids.LIQUID_MANA_SOURCE.get(), 8_000),
                        IFluidHandler.FluidAction.EXECUTE) == 5_000 && altarMana[0] == 10_000,
                "Altar must accept remaining 5000 mB up to target capacity");

        // 3) Source Jar (1 mB = 1 Source, round-trip lossless via FluidPort)
        final int[] jarSource = { 4_000 };
        final int jarCap = 10_000;
        IFluidHandler sourceJar = MagicFluidBridge.wrapSourceStorage(new MagicFluidBridge.SourceBacking() {
            @Override public int getSource() { return jarSource[0]; }
            @Override public int getCapacity() { return jarCap; }
            @Override public boolean canReceive() { return true; }
            @Override public boolean canExtract() { return true; }
            @Override public int receiveSource(int amount, boolean simulate) {
                int accepted = Math.min(amount, jarCap - jarSource[0]);
                if (!simulate) jarSource[0] += accepted;
                return accepted;
            }
            @Override public int extractSource(int amount, boolean simulate) {
                int extracted = Math.min(amount, jarSource[0]);
                if (!simulate) jarSource[0] -= extracted;
                return extracted;
            }
        });
        helper.assertTrue(sourceJar.fill(new FluidStack(ERFluids.LIQUID_MANA_SOURCE.get(), 500),
                        IFluidHandler.FluidAction.EXECUTE) == 0,
                "Source Jar must reject Liquid Mana");
        FluidStack pulledSource = sourceJar.drain(2_500, IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(pulledSource.is(ERFluids.LIQUID_SOURCE_SOURCE.get())
                        && pulledSource.getAmount() == 2_500 && jarSource[0] == 1_500,
                "Source Jar drain must extract 2500 mB Liquid Source");
        int refilled = sourceJar.fill(pulledSource, IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(refilled == 2_500 && jarSource[0] == 4_000,
                "Source Jar round-trip must be 100% lossless");

        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void forgeHammerCannotBeDuplicatedByVanillaRepair(GameTestHelper helper) {
        ItemStack h1 = new ItemStack(ERItems.FORGE_HAMMER.get());
        ItemStack h2 = new ItemStack(ERItems.FORGE_HAMMER.get());
        h1.setDamageValue(10);
        h2.setDamageValue(12);
        helper.assertFalse(h1.isRepairable(), "ForgeHammer must not be repairable in crafting grid (would duplicate via remaining item)");
        var craftInput = net.minecraft.world.item.crafting.CraftingInput.of(2, 1, List.of(h1, h2));
        var match = helper.getLevel().getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, craftInput, helper.getLevel());
        helper.assertTrue(match.isEmpty(), "Combining two damaged Forge Hammers in crafting grid must not match RepairItemRecipe");
        helper.succeed();
    }

    private static void assertLargeMonumentForms(GameTestHelper helper, Block controllerBlock, StructuralTier minTier) {
        assertLargeMonumentFormsNoSucceed(helper, controllerBlock, minTier);
        helper.succeed();
    }

    private static void assertLargeMonumentFormsNoSucceed(GameTestHelper helper, Block controllerBlock, StructuralTier minTier) {
        BlockPos absAnchor = helper.absolutePos(new BlockPos(7, 2, 7)).above(80);
        var level = helper.getLevel();
        java.util.List<BlockPos> placed = new java.util.ArrayList<>();
        try {
            buildAbsFromBlueprint(level, absAnchor, controllerBlock, Direction.NORTH, placed);
            IMultiblockController ctrl = (IMultiblockController) level.getBlockEntity(absAnchor);
            helper.assertTrue(ctrl != null && ctrl.isFormed(), "Megastructure failed to form: " + controllerBlock);
            helper.assertTrue(ctrl.getStructuralTier().meets(minTier),
                    ctrl.getMultiblockId() + " tier expected >= " + minTier + " but was " + ctrl.getStructuralTier());
        } finally {
            for (BlockPos p : placed) {
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void buildAbsFromBlueprint(
            net.minecraft.server.level.ServerLevel level,
            BlockPos absAnchor,
            Block controllerBlock,
            Direction facing,
            java.util.List<BlockPos> placed
    ) {
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock)
                .orElseThrow(() -> new IllegalStateException("Missing blueprint for " + controllerBlock));
        BlockState ctrlState = controllerBlock.defaultBlockState();
        if (ctrlState.hasProperty(AbstractMachineBlock.FACING)) {
            ctrlState = ctrlState.setValue(AbstractMachineBlock.FACING, facing);
        }
        level.setBlock(absAnchor, ctrlState, Block.UPDATE_CLIENTS);
        placed.add(absAnchor);
        for (MultiblockBlueprint.Slot slot : bp.slots()) {
            BlockPos pos = bp.toWorldPos(absAnchor, facing, slot.x(), slot.y(), slot.z());
            if (slot.requireAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            } else if (slot.primaryState() != null) {
                level.setBlock(pos, MultiblockBlueprint.rotateFromSouth(slot.primaryState(), facing), Block.UPDATE_CLIENTS);
                placed.add(pos);
            }
        }
        IMultiblockController ctrl = (IMultiblockController) level.getBlockEntity(absAnchor);
        if (ctrl != null) {
            ctrl.validateStructure(level, level.getBlockState(absAnchor));
        }
    }

    private static BlockPos buildFromBlueprint(GameTestHelper helper, Block controllerBlock, Direction facing) {
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock)
                .orElseThrow(() -> new IllegalStateException("Missing blueprint for " + controllerBlock));

        // Calcule automatiquement le décalage pour que toute la structure reste dans [1..size-2]
        int minX = 0;
        int minY = 0;
        int minZ = 0;
        for (MultiblockBlueprint.Slot slot : bp.slots()) {
            BlockPos rel = bp.toWorldPos(BlockPos.ZERO, facing, slot.x(), slot.y(), slot.z());
            minX = Math.min(minX, rel.getX());
            minY = Math.min(minY, rel.getY());
            minZ = Math.min(minZ, rel.getZ());
        }
        BlockPos anchor = new BlockPos(1 - minX, 1 - minY, 1 - minZ);

        BlockState ctrlState = controllerBlock.defaultBlockState();
        if (ctrlState.hasProperty(AbstractMachineBlock.FACING)) {
            ctrlState = ctrlState.setValue(AbstractMachineBlock.FACING, facing);
        }
        helper.setBlock(anchor, ctrlState);

        for (MultiblockBlueprint.Slot slot : bp.slots()) {
            BlockPos pos = bp.toWorldPos(anchor, facing, slot.x(), slot.y(), slot.z());
            if (slot.requireAir()) {
                helper.setBlock(pos, Blocks.AIR);
            } else if (slot.primaryState() != null) {
                helper.setBlock(pos, MultiblockBlueprint.rotateFromSouth(slot.primaryState(), facing));
            }
        }

        IMultiblockController ctrl = requireController(helper, anchor);
        ctrl.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        return anchor;
    }

    private static void replaceWalls(
            GameTestHelper helper,
            BlockPos anchor,
            Block controllerBlock,
            Block fromBlock,
            Block toBlock
    ) {
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        for (MultiblockBlueprint.Slot slot : bp.slots()) {
            BlockPos pos = bp.toWorldPos(anchor, Direction.NORTH, slot.x(), slot.y(), slot.z());
            if (helper.getBlockState(pos).is(fromBlock)) {
                helper.setBlock(pos, toBlock.defaultBlockState());
            }
        }
    }

    private static IMultiblockController requireController(GameTestHelper helper, BlockPos anchor) {
        if (helper.getBlockEntity(anchor) instanceof IMultiblockController ctrl) {
            return ctrl;
        }
        throw new AssertionError("Expected IMultiblockController at " + anchor);
    }

    private static void clearBox(GameTestHelper helper, int size) {
        for (int y = 0; y < size; y++) {
            for (int z = 0; z < size; z++) {
                for (int x = 0; x < size; x++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                }
            }
        }
    }

    private static int countDroppedItems(GameTestHelper helper, BlockPos absCenter) {
        AABB box = new AABB(absCenter).inflate(4.0);
        return helper.getLevel().getEntities(EntityType.ITEM, box, e -> true).stream()
                .mapToInt(e -> e.getItem().getCount())
                .sum();
    }
}
