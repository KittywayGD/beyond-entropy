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
import com.beyondentropy.entropicresearch.research.ERResearches;
import com.beyondentropy.entropicresearch.research.ResearchBenchBlockEntity;
import com.beyondentropy.entropicresearch.research.ResearchDefinition;
import com.beyondentropy.entropicresearch.research.ResearchSavedData;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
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

    @GameTest(template = TEMPLATE_9)
    public static void multiblockSimultaneousMultiRecipeDumpCraftsBothWithoutDeadlock(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.BLAST_FURNACE_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        BlastFurnaceControllerBlockEntity bf = helper.getBlockEntity(anchor);
        helper.assertTrue(bf.isFormed(), "Blast furnace should form");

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
        helper.assertTrue(bf.isFormed() && bf.hasElectricHeater(), "Blast furnace must form with Electric Heater Port");

        var autoCtrl = bf.getAutomationItemHandler(Direction.NORTH);
        helper.assertTrue(autoCtrl != null && autoCtrl.getSlots() == 2 + BlastFurnaceControllerBlockEntity.AUTO_INPUT_BUFFER_SLOTS + 1,
                "Blast furnace controller must expose 2 GUI + 27 buffer + 1 output automation slots");

        ElectricHeaterPortBlockEntity heater = helper.getBlockEntity(heaterPos);
        for (int k = 0; k < 16; k++) {
            heater.getEnergyStorage(null).receiveEnergy(ElectricHeaterPortBlockEntity.MAX_RECEIVE, false);
        }

        MultiblockBlueprint.Slot inPortSlot = bp.slots().stream()
                .filter(s -> s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_INPUT_PORT.get()))
                .findFirst()
                .orElseThrow();
        BlockPos inPortPos = bp.toWorldPos(anchor, Direction.NORTH, inPortSlot.x(), inPortSlot.y(), inPortSlot.z());
        MultiblockPortBlockEntity inPort = helper.getBlockEntity(inPortPos);
        var extIn = inPort.getExternalItemHandler(Direction.NORTH);
        helper.assertTrue(extIn.getSlots() == MultiblockPortBlockEntity.SLOT_COUNT && extIn.getSlots() == 27,
                "ITEM_INPUT port must expose 27 slots, got " + extIn.getSlots());

        // Simule un Pattern Provider AE2 qui balance 2 recettes différentes + 1 item étranger en même temps !
        var tinIngot = ERMaterials.TIN.requireItem(MaterialForm.INGOT).get();
        var bronzeIngot = ERMaterials.BRONZE.requireItem(MaterialForm.INGOT).get();
        var castIronIngot = ERMaterials.CAST_IRON.requireItem(MaterialForm.INGOT).get();

        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.DIAMOND, 1), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.COPPER_INGOT, 3), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.IRON_INGOT, 1), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(tinIngot, 1), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.COAL, 1), false);

        BlockPos absAnchor = helper.absolutePos(anchor);
        int bronzeProduced = 0;
        int castIronProduced = 0;
        for (int tick = 0; tick < 900 && (bronzeProduced < 4 || castIronProduced < 1); tick++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            // Compte les sorties accumulées dans le contrôleur et les ITEM_OUTPUT ports
            int b = 0;
            int c = 0;
            ItemStack ctrlOut = bf.getInventory().getStackInSlot(BlastFurnaceControllerBlockEntity.OUTPUT_SLOT);
            if (ctrlOut.is(bronzeIngot)) b += ctrlOut.getCount();
            if (ctrlOut.is(castIronIngot)) c += ctrlOut.getCount();
            for (MultiblockBlueprint.Slot s : bp.slots()) {
                if (s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_OUTPUT_PORT.get())) {
                    BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                    if (helper.getBlockEntity(p) instanceof MultiblockPortBlockEntity outPort) {
                        for (int slot = 0; slot < outPort.getInternalInventory().getSlots(); slot++) {
                            ItemStack st = outPort.getInternalInventory().getStackInSlot(slot);
                            if (st.is(bronzeIngot)) b += st.getCount();
                            if (st.is(castIronIngot)) c += st.getCount();
                        }
                    }
                }
            }
            bronzeProduced = b;
            castIronProduced = c;
        }

        helper.assertTrue(bronzeProduced == 4 && castIronProduced == 1,
                "Both dumped recipes must craft cleanly without deadlock (expected 4 Bronze + 1 Cast Iron, got bronze="
                        + bronzeProduced + ", castIron=" + castIronProduced + ")");

        // L'item étranger (1x Diamond) doit rester 100 % intact, et tous les ingrédients de recettes doivent être consommés
        int remainingDiamonds = 0;
        int remainingOther = 0;
        for (int s = 0; s < inPort.getInternalInventory().getSlots(); s++) {
            ItemStack st = inPort.getInternalInventory().getStackInSlot(s);
            if (st.is(Items.DIAMOND)) remainingDiamonds += st.getCount();
            else if (!st.isEmpty()) remainingOther += st.getCount();
        }
        helper.assertTrue(remainingDiamonds == 1 && remainingOther == 0,
                "Unrelated item must remain untouched and recipe inputs fully consumed: diamonds="
                        + remainingDiamonds + ", other=" + remainingOther);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void ae2BlockingModePortStaysNonEmptyWhileCraftingAndEmptiesOnCompletion(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.BLAST_FURNACE_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        BlastFurnaceControllerBlockEntity bf = helper.getBlockEntity(anchor);
        helper.assertTrue(bf.isFormed(), "Blast furnace should form");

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

        ElectricHeaterPortBlockEntity heater = helper.getBlockEntity(heaterPos);
        for (int k = 0; k < 8; k++) {
            heater.getEnergyStorage(null).receiveEnergy(ElectricHeaterPortBlockEntity.MAX_RECEIVE, false);
        }

        // Termine d'abord la séquence de démarrage (boot)
        BlockPos absAnchor = helper.absolutePos(anchor);
        for (int i = 0; i < 80; i++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
        }
        helper.assertTrue(bf.isBootComplete(), "Blast furnace should have completed boot");

        MultiblockBlueprint.Slot inPortSlot = bp.slots().stream()
                .filter(s -> s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_INPUT_PORT.get()))
                .findFirst()
                .orElseThrow();
        BlockPos inPortPos = bp.toWorldPos(anchor, Direction.NORTH, inPortSlot.x(), inPortSlot.y(), inPortSlot.z());
        MultiblockPortBlockEntity inPort = helper.getBlockEntity(inPortPos);
        var extIn = inPort.getExternalItemHandler(Direction.NORTH);

        // Insère la recette Bronze (3x Copper + 1x Tin) dans le port d'entrée
        var tinIngot = ERMaterials.TIN.requireItem(MaterialForm.INGOT).get();
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.COPPER_INGOT, 3), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(tinIngot, 1), false);

        // Avance jusqu'à ce que la machine soit en cours de craft (WORKING avec progress > 0)
        boolean sawMidCraftNonEmptyPort = false;
        for (int tick = 0; tick < 160; tick++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            if (bf.getMachineState() == MachineState.WORKING && bf.getProgress() > 5) {
                int itemsInPort = 0;
                for (int s = 0; s < extIn.getSlots(); s++) {
                    itemsInPort += extIn.getStackInSlot(s).getCount();
                }
                helper.assertTrue(itemsInPort == 4,
                        "AE2 Blocking Mode contract: ITEM_INPUT port must stay non-empty (4 items) while crafting, got " + itemsInPort);
                sawMidCraftNonEmptyPort = true;
                break;
            }
        }
        helper.assertTrue(sawMidCraftNonEmptyPort, "Blast furnace should enter WORKING state with items remaining in port");

        // Termine le craft et vérifie que le port se vide proprement dès la fin de la recette
        for (int tick = 0; tick < 200; tick++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            int itemsInPort = 0;
            for (int s = 0; s < extIn.getSlots(); s++) {
                itemsInPort += extIn.getStackInSlot(s).getCount();
            }
            if (itemsInPort == 0) {
                helper.succeed();
                return;
            }
        }
        helper.fail("ITEM_INPUT port did not empty upon recipe completion");
    }

    @GameTest(template = TEMPLATE_15)
    public static void multiFluidAndMultiRecipeBufferCraftsSimultaneousPetrochemicalRecipes(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.PETROCHEMICAL_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        PetrochemicalComplexBlockEntity complex = helper.getBlockEntity(anchor);
        helper.assertTrue(complex.isFormed(), "Petrochemical Complex should form");

        replaceWalls(helper, anchor, controllerBlock,
                ERBlocks.INDUSTRIAL_STEEL_CASING.get(), ERBlocks.REINFORCED_ALLOY_CASING.get());
        complex.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(complex.isFormed() && complex.getStructuralTier().meets(StructuralTier.T3_REINFORCED),
                "Petrochemical Complex should reach T3_REINFORCED");

        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        for (MultiblockBlueprint.Slot s : bp.slots()) {
            if (s.primaryState() != null && s.primaryState().is(ERBlocks.ENERGY_INPUT_PORT.get())) {
                BlockPos epPos = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                if (helper.getBlockEntity(epPos) instanceof EnergyPortBlockEntity ep) {
                    for (int k = 0; k < 25; k++) {
                        ep.getEnergyStorage(null).receiveEnergy(EnergyPortBlockEntity.MAX_RECEIVE, false);
                    }
                }
            }
        }

        // Installe les 2 catalyseurs simultanément
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT,
                new ItemStack(ERItems.CATALYTIC_BED.get(), 1));
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT + 1,
                new ItemStack(ERItems.CATALYTIC_MEMBRANE.get(), 1));

        // 4 fluides distincts pour 2 recettes différentes dans un SEUL Fluid Input Port (6 cuves) !
        MultiblockBlueprint.Slot fluidPortSlot = bp.slots().stream()
                .filter(s -> s.primaryState() != null && s.primaryState().is(ERBlocks.FLUID_INPUT_PORT.get()))
                .findFirst()
                .orElseThrow();
        BlockPos fpPos = bp.toWorldPos(anchor, Direction.NORTH, fluidPortSlot.x(), fluidPortSlot.y(), fluidPortSlot.z());
        FluidPortBlockEntity fp = helper.getBlockEntity(fpPos);
        IFluidHandler portFluids = fp.getExternalFluidHandler(Direction.NORTH);
        helper.assertTrue(portFluids.getTanks() == FluidPortBlockEntity.TANK_COUNT && portFluids.getTanks() == 6,
                "FluidPort must expose 6 tanks, got " + portFluids.getTanks());

        int r1f1 = portFluids.fill(new FluidStack(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE);
        int r1f2 = portFluids.fill(new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 250), IFluidHandler.FluidAction.EXECUTE);
        int r2f1 = portFluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1_000), IFluidHandler.FluidAction.EXECUTE);
        int r2f2 = portFluids.fill(new FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(r1f1 == 500 && r1f2 == 250 && r2f1 == 1_000 && r2f2 == 500,
                "Single 6-tank Fluid Input Port must accept 4 distinct fluids simultaneously");

        // Tous les items des 2 recettes balancés simultanément via l'IItemHandler du contrôleur (GUI + tampon 27 slots)
        var ctrlItems = complex.getAutomationItemHandler(Direction.NORTH);
        helper.assertTrue(ctrlItems != null, "Controller must expose automation item handler");
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(ctrlItems, new ItemStack(ERItems.POLYMER_PELLET.get(), 6), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(ctrlItems, new ItemStack(Items.COAL, 2), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(ctrlItems, new ItemStack(Items.LAPIS_LAZULI, 2), false);

        BlockPos absAnchor = helper.absolutePos(anchor);
        boolean engPolymerDone = false;
        boolean coolantDone = false;
        for (int tick = 0; tick < 800 && (!engPolymerDone || !coolantDone); tick++) {
            complex.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            if (!engPolymerDone) {
                for (int outSlot = PetrochemicalComplexBlockEntity.OUTPUT_SLOT_0;
                     outSlot <= PetrochemicalComplexBlockEntity.OUTPUT_SLOT_1; outSlot++) {
                    ItemStack st = complex.getInventory().getStackInSlot(outSlot);
                    if (st.is(ERItems.ENGINEERING_POLYMER.get()) && st.getCount() >= 4) {
                        engPolymerDone = true;
                        break;
                    }
                }
                if (!engPolymerDone) {
                    for (MultiblockBlueprint.Slot s : bp.slots()) {
                        if (s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_OUTPUT_PORT.get())) {
                            BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                            if (helper.getBlockEntity(p) instanceof MultiblockPortBlockEntity outPort) {
                                for (int k = 0; k < outPort.getInternalInventory().getSlots(); k++) {
                                    ItemStack st = outPort.getInternalInventory().getStackInSlot(k);
                                    if (st.is(ERItems.ENGINEERING_POLYMER.get()) && st.getCount() >= 4) {
                                        engPolymerDone = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (!coolantDone) {
                for (var t : complex.getOutputTanks()) {
                    if (t.getFluid().is(ERFluids.PURIFIED_COOLANT_SOURCE.get()) && t.getFluidAmount() >= 1_000) {
                        coolantDone = true;
                        break;
                    }
                }
                if (!coolantDone) {
                    for (MultiblockBlueprint.Slot s : bp.slots()) {
                        if (s.primaryState() != null && s.primaryState().is(ERBlocks.FLUID_OUTPUT_PORT.get())) {
                            BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                            if (helper.getBlockEntity(p) instanceof FluidPortBlockEntity outFp) {
                                for (var t : outFp.getInternalTanks()) {
                                    if (t.getFluid().is(ERFluids.PURIFIED_COOLANT_SOURCE.get()) && t.getFluidAmount() >= 1_000) {
                                        coolantDone = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(engPolymerDone && coolantDone,
                "Both simultaneous multi-fluid recipes must complete cleanly: engPolymer="
                        + engPolymerDone + ", coolant=" + coolantDone);

        // Vérifie aussi que le tampon fluide interne du contrôleur accepte 4+ fluides distincts et est purgé par purgeAllFluids
        IFluidHandler ctrlFluids = complex.getAutomationFluidHandler(Direction.NORTH);
        helper.assertTrue(ctrlFluids != null, "Controller must expose automation fluid handler");
        helper.assertTrue(ctrlFluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE) == 500, "Water fill");
        helper.assertTrue(ctrlFluids.fill(new FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE) == 500, "Lubricant fill");
        helper.assertTrue(ctrlFluids.fill(new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE) == 500, "Solvent fill");
        helper.assertTrue(ctrlFluids.fill(new FluidStack(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE) == 500, "Hydrocarbon fill");
        complex.purgeAllFluids();
        for (var t : complex.getAutomationInputTanks()) {
            helper.assertTrue(t.isEmpty(), "Automation input tank must be empty after purgeAllFluids");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void legacyFourSlotPortAndTwoTankFluidPortMigrateCleanly(GameTestHelper helper) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        BlockPos absPos = helper.absolutePos(new BlockPos(4, 2, 4));

        // 1) Migration NBT d'un ancien MultiblockPortBlockEntity à 4 slots (Size=4) -> 27 slots sans perte
        net.neoforged.neoforge.items.ItemStackHandler legacyPortInv = new net.neoforged.neoforge.items.ItemStackHandler(4);
        legacyPortInv.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 16));
        legacyPortInv.setStackInSlot(3, new ItemStack(Items.COAL, 8));
        CompoundTag legacyItemPortTag = new CompoundTag();
        legacyItemPortTag.put("Inventory", legacyPortInv.serializeNBT(registries));

        MultiblockPortBlockEntity migratedItemPort = new MultiblockPortBlockEntity(
                absPos, ERBlocks.ITEM_INPUT_PORT.get().defaultBlockState());
        migratedItemPort.loadWithComponents(legacyItemPortTag, registries);

        helper.assertTrue(migratedItemPort.getInternalInventory().getSlots() == MultiblockPortBlockEntity.SLOT_COUNT
                        && migratedItemPort.getInternalInventory().getSlots() == 27,
                "Migrated item port must have 27 slots, got " + migratedItemPort.getInternalInventory().getSlots());
        helper.assertTrue(migratedItemPort.getInternalInventory().getStackInSlot(0).is(Items.IRON_INGOT)
                        && migratedItemPort.getInternalInventory().getStackInSlot(0).getCount() == 16,
                "Legacy slot 0 item must be preserved");
        helper.assertTrue(migratedItemPort.getInternalInventory().getStackInSlot(3).is(Items.COAL)
                        && migratedItemPort.getInternalInventory().getStackInSlot(3).getCount() == 8,
                "Legacy slot 3 item must be preserved");
        migratedItemPort.getInternalInventory().setStackInSlot(26, new ItemStack(Items.DIAMOND, 3));
        helper.assertTrue(migratedItemPort.getInternalInventory().getStackInSlot(26).getCount() == 3,
                "New slot 26 must be writable after migration");

        // 2) Migration NBT d'un ancien FluidPortBlockEntity à 2 cuves (Tank & Tank1) -> 6 cuves sans perte
        CompoundTag legacyFluidPortTag = new CompoundTag();
        var t0 = new net.neoforged.neoforge.fluids.capability.templates.FluidTank(FluidPortBlockEntity.CAPACITY);
        t0.setFluid(new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 4_000));
        var t1 = new net.neoforged.neoforge.fluids.capability.templates.FluidTank(FluidPortBlockEntity.CAPACITY);
        t1.setFluid(new FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 2_500));
        legacyFluidPortTag.put("Tank", t0.writeToNBT(registries, new CompoundTag()));
        legacyFluidPortTag.put("Tank1", t1.writeToNBT(registries, new CompoundTag()));

        FluidPortBlockEntity migratedFluidPort = new FluidPortBlockEntity(
                absPos, ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState());
        migratedFluidPort.loadWithComponents(legacyFluidPortTag, registries);

        helper.assertTrue(migratedFluidPort.getInternalTanks().size() == 6,
                "Migrated fluid port must have 6 tanks, got " + migratedFluidPort.getInternalTanks().size());
        helper.assertTrue(migratedFluidPort.getInternalTanks().get(0).getFluidAmount() == 4_000
                        && migratedFluidPort.getInternalTanks().get(1).getFluidAmount() == 2_500,
                "Legacy Tank and Tank1 fluids must be preserved");
        for (int i = 2; i < 6; i++) {
            helper.assertTrue(migratedFluidPort.getInternalTanks().get(i).isEmpty(),
                    "New fluid port tank " + i + " must start empty after 2-tank migration");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_15)
    public static void parallelUpgradeExecutesMultipleDistinctRecipesInSingleCycle(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.PETROCHEMICAL_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        PetrochemicalComplexBlockEntity complex = helper.getBlockEntity(anchor);
        helper.assertTrue(complex.isFormed(), "Petrochemical Complex should form");

        replaceWalls(helper, anchor, controllerBlock,
                ERBlocks.INDUSTRIAL_STEEL_CASING.get(), ERBlocks.REINFORCED_ALLOY_CASING.get());
        complex.validateStructure(helper.getLevel(), helper.getBlockState(anchor));
        helper.assertTrue(complex.isFormed() && complex.getStructuralTier().meets(StructuralTier.T3_REINFORCED),
                "Petrochemical Complex should reach T3_REINFORCED");

        // Installe Parallel Mk.II (x4) : doit exécuter 2x Engineering Polymer + 2x Purified Coolant EN UN SEUL CYCLE !
        complex.getUpgrades().tryInstall(UpgradeType.PARALLEL_T2);
        helper.assertTrue(complex.getUpgrades().maxParallel() == 4, "Parallel Mk.II must give x4");

        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(controllerBlock).orElseThrow();
        for (MultiblockBlueprint.Slot s : bp.slots()) {
            if (s.primaryState() != null && s.primaryState().is(ERBlocks.ENERGY_INPUT_PORT.get())) {
                BlockPos epPos = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                if (helper.getBlockEntity(epPos) instanceof EnergyPortBlockEntity ep) {
                    for (int k = 0; k < 25; k++) {
                        ep.getEnergyStorage(null).receiveEnergy(EnergyPortBlockEntity.MAX_RECEIVE, false);
                    }
                }
            }
        }

        // Termine d'abord le boot pour mesurer exactement 1 seul cycle de craft
        BlockPos absAnchor = helper.absolutePos(anchor);
        for (int i = 0; i < 80; i++) {
            complex.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
        }
        helper.assertTrue(complex.isBootComplete(), "Complex should have completed boot");

        // Installe les 2 catalyseurs simultanément
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT,
                new ItemStack(ERItems.CATALYTIC_BED.get(), 1));
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT + 1,
                new ItemStack(ERItems.CATALYTIC_MEMBRANE.get(), 1));

        // 2x recette 1 + 2x recette 2 (= 4 crafts au total) balancés en même temps
        MultiblockBlueprint.Slot fluidPortSlot = bp.slots().stream()
                .filter(s -> s.primaryState() != null && s.primaryState().is(ERBlocks.FLUID_INPUT_PORT.get()))
                .findFirst()
                .orElseThrow();
        BlockPos fpPos = bp.toWorldPos(anchor, Direction.NORTH, fluidPortSlot.x(), fluidPortSlot.y(), fluidPortSlot.z());
        FluidPortBlockEntity fp = helper.getBlockEntity(fpPos);
        IFluidHandler portFluids = fp.getExternalFluidHandler(Direction.NORTH);
        portFluids.fill(new FluidStack(ERFluids.CRACKED_HYDROCARBON_SOURCE.get(), 1_000), IFluidHandler.FluidAction.EXECUTE);
        portFluids.fill(new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 500), IFluidHandler.FluidAction.EXECUTE);
        portFluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 2_000), IFluidHandler.FluidAction.EXECUTE);
        portFluids.fill(new FluidStack(ERFluids.LUBRICANT_SOURCE.get(), 1_000), IFluidHandler.FluidAction.EXECUTE);

        var ctrlItems = complex.getAutomationItemHandler(Direction.NORTH);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(ctrlItems, new ItemStack(ERItems.POLYMER_PELLET.get(), 12), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(ctrlItems, new ItemStack(Items.COAL, 4), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(ctrlItems, new ItemStack(Items.LAPIS_LAZULI, 4), false);

        // Avance jusqu'à la TOUTE PREMIÈRE complétion de cycle (progress passe > 0 puis revient à 0)
        boolean sawWorking = false;
        boolean finishedFirstCycle = false;
        for (int tick = 0; tick < 400; tick++) {
            complex.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            if (complex.getProgress() > 0) {
                sawWorking = true;
            } else if (sawWorking) {
                finishedFirstCycle = true;
                break;
            }
        }
        helper.assertTrue(finishedFirstCycle, "Complex must finish its first parallel cycle");

        int engPolymer = 0;
        for (int outSlot = PetrochemicalComplexBlockEntity.OUTPUT_SLOT_0;
             outSlot <= PetrochemicalComplexBlockEntity.OUTPUT_SLOT_1; outSlot++) {
            ItemStack st = complex.getInventory().getStackInSlot(outSlot);
            if (st.is(ERItems.ENGINEERING_POLYMER.get())) engPolymer += st.getCount();
        }
        for (MultiblockBlueprint.Slot s : bp.slots()) {
            if (s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_OUTPUT_PORT.get())) {
                BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                if (helper.getBlockEntity(p) instanceof MultiblockPortBlockEntity outPort) {
                    for (int k = 0; k < outPort.getInternalInventory().getSlots(); k++) {
                        ItemStack st = outPort.getInternalInventory().getStackInSlot(k);
                        if (st.is(ERItems.ENGINEERING_POLYMER.get())) engPolymer += st.getCount();
                    }
                }
            }
        }
        int coolantMb = 0;
        for (var t : complex.getOutputTanks()) {
            if (t.getFluid().is(ERFluids.PURIFIED_COOLANT_SOURCE.get())) coolantMb += t.getFluidAmount();
        }
        for (MultiblockBlueprint.Slot s : bp.slots()) {
            if (s.primaryState() != null && s.primaryState().is(ERBlocks.FLUID_OUTPUT_PORT.get())) {
                BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                if (helper.getBlockEntity(p) instanceof FluidPortBlockEntity outFp) {
                    for (var t : outFp.getInternalTanks()) {
                        if (t.getFluid().is(ERFluids.PURIFIED_COOLANT_SOURCE.get())) coolantMb += t.getFluidAmount();
                    }
                }
            }
        }
        helper.assertTrue(engPolymer == 8 && coolantMb == 2_000,
                "All 4 parallel crafts across 2 distinct recipes must finish in ONE single cycle! Got engPolymer="
                        + engPolymer + " (expected 8), coolantMb=" + coolantMb + " (expected 2000)");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void parallelUpgradeExpandsStaggeredArrivalsAndFlushesSingleOutputSlot(GameTestHelper helper) {
        Block controllerBlock = ERBlocks.BLAST_FURNACE_CONTROLLER.get();
        BlockPos anchor = buildFromBlueprint(helper, controllerBlock, Direction.NORTH);
        BlastFurnaceControllerBlockEntity bf = helper.getBlockEntity(anchor);
        helper.assertTrue(bf.isFormed(), "Blast furnace should form");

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

        // Installe Parallel Mk.IV (x16) sur le Haut-Fourneau (qui n'a qu'UN SEUL slot de sortie interne !)
        bf.getUpgrades().tryInstall(UpgradeType.PARALLEL_T4);
        helper.assertTrue(bf.getUpgrades().maxParallel() == 16, "Parallel Mk.IV must give x16");

        ElectricHeaterPortBlockEntity heater = helper.getBlockEntity(heaterPos);
        for (int k = 0; k < 25; k++) {
            heater.getEnergyStorage(null).receiveEnergy(ElectricHeaterPortBlockEntity.MAX_RECEIVE, false);
        }

        BlockPos absAnchor = helper.absolutePos(anchor);
        for (int i = 0; i < 80; i++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
        }
        helper.assertTrue(bf.isBootComplete(), "Blast furnace must complete boot");

        MultiblockBlueprint.Slot inPortSlot = bp.slots().stream()
                .filter(s -> s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_INPUT_PORT.get()))
                .findFirst()
                .orElseThrow();
        BlockPos inPortPos = bp.toWorldPos(anchor, Direction.NORTH, inPortSlot.x(), inPortSlot.y(), inPortSlot.z());
        MultiblockPortBlockEntity inPort = helper.getBlockEntity(inPortPos);
        var extIn = inPort.getExternalItemHandler(Direction.NORTH);

        var tinIngot = ERMaterials.TIN.requireItem(MaterialForm.INGOT).get();
        var bronzeIngot = ERMaterials.BRONZE.requireItem(MaterialForm.INGOT).get();
        var castIronIngot = ERMaterials.CAST_IRON.requireItem(MaterialForm.INGOT).get();

        // Phase 1 : insère 1x Bronze pour faire monter la température et démarrer le cycle (progress > 0, activeBatch = 1)
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.COPPER_INGOT, 3), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(tinIngot, 1), false);

        boolean started = false;
        for (int tick = 0; tick < 200; tick++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            if (bf.getProgress() >= 2) {
                started = true;
                break;
            }
        }
        helper.assertTrue(started, "Blast furnace should start crafting the first Bronze batch");

        // Phase 2 (en plein début de cycle, simule AE2 Pattern Provider qui pousse sur plusieurs ticks !) :
        // Ajoute 7x Bronze supplémentaires + 8x Cast Iron (= 16 crafts au total, 2 sorties différentes !)
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.COPPER_INGOT, 21), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(tinIngot, 7), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.IRON_INGOT, 8), false);
        net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(extIn, new ItemStack(Items.COAL, 8), false);

        // Avance jusqu'à la fin de CE MÊME cycle (progress revient à 0)
        boolean completed = false;
        for (int tick = 0; tick < 400; tick++) {
            bf.serverTick(helper.getLevel(), absAnchor, helper.getBlockState(anchor));
            if (bf.getProgress() == 0) {
                completed = true;
                break;
            }
        }
        helper.assertTrue(completed, "Blast furnace must complete the expanded parallel cycle");

        int bronzeTotal = 0;
        int castIronTotal = 0;
        ItemStack ctrlOut = bf.getInventory().getStackInSlot(BlastFurnaceControllerBlockEntity.OUTPUT_SLOT);
        if (ctrlOut.is(bronzeIngot)) bronzeTotal += ctrlOut.getCount();
        if (ctrlOut.is(castIronIngot)) castIronTotal += ctrlOut.getCount();
        for (MultiblockBlueprint.Slot s : bp.slots()) {
            if (s.primaryState() != null && s.primaryState().is(ERBlocks.ITEM_OUTPUT_PORT.get())) {
                BlockPos p = bp.toWorldPos(anchor, Direction.NORTH, s.x(), s.y(), s.z());
                if (helper.getBlockEntity(p) instanceof MultiblockPortBlockEntity outPort) {
                    for (int slot = 0; slot < outPort.getInternalInventory().getSlots(); slot++) {
                        ItemStack st = outPort.getInternalInventory().getStackInSlot(slot);
                        if (st.is(bronzeIngot)) bronzeTotal += st.getCount();
                        if (st.is(castIronIngot)) castIronTotal += st.getCount();
                    }
                }
            }
        }

        helper.assertTrue(bronzeTotal == 32 && castIronTotal == 8,
                "Expanded x16 parallel cycle must flush mid-loop and produce ALL 32 Bronze + 8 Cast Iron in 1 cycle! Got bronze="
                        + bronzeTotal + ", castIron=" + castIronTotal);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void fluidInputPortOverflowsLargeParallelBatchAcrossMultipleTanks(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, ERBlocks.FLUID_INPUT_PORT.get().defaultBlockState());
        FluidPortBlockEntity port = helper.getBlockEntity(pos);
        IFluidHandler ext = port.getExternalFluidHandler(Direction.NORTH);

        // Un lot parallèle x16 peut pousser 48 000 mB d'un même fluide (> 32 000 mB par cuve)
        int simAccepted = ext.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 48_000),
                IFluidHandler.FluidAction.SIMULATE);
        helper.assertTrue(simAccepted == 48_000, "SIMULATE fill should accept 48000 mB across 2 tanks, got " + simAccepted);

        int accepted = ext.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 48_000),
                IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(accepted == 48_000, "EXECUTE fill should accept 48000 mB across 2 tanks, got " + accepted);
        helper.assertTrue(port.getInternalTanks().get(0).getFluidAmount() == 32_000
                        && port.getInternalTanks().get(1).getFluidAmount() == 16_000,
                "Expected 32000 mB in tank 0 and 16000 mB in tank 1");

        int solventAccepted = ext.fill(new FluidStack(ERFluids.CHEMICAL_SOLVENT_SOURCE.get(), 10_000),
                IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(solventAccepted == 10_000
                        && port.getInternalTanks().get(2).getFluidAmount() == 10_000,
                "Second distinct fluid must fill tank 2 cleanly, got " + solventAccepted);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void multiblockBuilderConservesItemsOnCanceledPlaceAndBreak(GameTestHelper helper) {
        // Régression Audit #3 : en survie, un refus de pose (EntityPlaceEvent annulé) doit rembourser le bloc,
        // et un refus de démontage (BreakEvent annulé) ne doit ni dupliquer le bloc ni vider le port.
        BlockPos relAnchor = new BlockPos(4, 2, 4);
        BlockPos absAnchor = helper.absolutePos(relAnchor);
        helper.setBlock(relAnchor, ERBlocks.BLAST_FURNACE_CONTROLLER.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));

        ServerPlayer survivalPlayer = FakePlayerFactory.get(
                helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "BuilderAuditTest")
        );
        survivalPlayer.getAbilities().instabuild = false;
        survivalPlayer.getInventory().clearContent();

        ItemStack builder = new ItemStack(ERItems.MULTIBLOCK_BUILDER.get());
        survivalPlayer.setItemInHand(InteractionHand.MAIN_HAND, builder);
        survivalPlayer.getInventory().add(new ItemStack(ERBlocks.FIREBRICK_CASING.get(), 30));
        survivalPlayer.getInventory().add(new ItemStack(ERBlocks.ITEM_INPUT_PORT.get(), 2));
        survivalPlayer.getInventory().add(new ItemStack(ERBlocks.ITEM_OUTPUT_PORT.get(), 2));

        // Protège une coordonnée précise contre toute pose (simule une frontière FTB Chunks)
        BlockPos blockedPlaceAbs = absAnchor.west();
        Consumer<BlockEvent.EntityPlaceEvent> denyPlace = event -> {
            if (event.getPos().equals(blockedPlaceAbs)) {
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(denyPlace);
        try {
            UseOnContext ctx = new UseOnContext(
                    helper.getLevel(), survivalPlayer, InteractionHand.MAIN_HAND, builder,
                    new BlockHitResult(Vec3.atCenterOf(absAnchor), Direction.NORTH, absAnchor, false)
            );
            builder.getItem().onItemUseFirst(builder, ctx);
        } finally {
            NeoForge.EVENT_BUS.unregister(denyPlace);
        }

        // Vérifie la conservation stricte : (blocs posés dans le monde) + (blocs restants en inventaire) == stock initial !
        helper.assertTrue(helper.getLevel().getBlockState(blockedPlaceAbs).isAir(),
                "Blocked position must stay air when EntityPlaceEvent is canceled");
        int worldCasing = 0;
        int worldPorts = 0;
        MultiblockBlueprint bp = MultiblockBlueprints.findByAnchor(ERBlocks.BLAST_FURNACE_CONTROLLER.get()).orElseThrow();
        for (MultiblockBlueprint.Slot s : bp.slots()) {
            if (s.requireAir()) continue;
            BlockPos wp = bp.toWorldPos(absAnchor, Direction.NORTH, s.x(), s.y(), s.z());
            BlockState st = helper.getLevel().getBlockState(wp);
            if (st.is(ERBlocks.FIREBRICK_CASING.get())) worldCasing++;
            if (st.is(ERBlocks.ITEM_INPUT_PORT.get()) || st.is(ERBlocks.ITEM_OUTPUT_PORT.get())) worldPorts++;
        }
        int invCasing = countInPlayerInventory(survivalPlayer, ERBlocks.FIREBRICK_CASING.get().asItem());
        int invPorts = countInPlayerInventory(survivalPlayer, ERBlocks.ITEM_INPUT_PORT.get().asItem())
                + countInPlayerInventory(survivalPlayer, ERBlocks.ITEM_OUTPUT_PORT.get().asItem());
        helper.assertTrue(worldCasing + invCasing == 30 && worldPorts + invPorts == 4,
                "Strict block conservation violated after canceled place: casing=" + worldCasing + "+" + invCasing
                        + " (exp 30), ports=" + worldPorts + "+" + invPorts + " (exp 4)");

        // Démontage avec BreakEvent annulé sur toute la zone : aucun bloc cassé, aucune duplication, port intact !
        MultiblockBuilderItem.setDismantleMode(builder, true);
        int beforeInvCasing = invCasing;
        int beforeInvPorts = invPorts;
        Consumer<BlockEvent.BreakEvent> denyAllBreak = event -> event.setCanceled(true);
        NeoForge.EVENT_BUS.addListener(denyAllBreak);
        try {
            UseOnContext ctx = new UseOnContext(
                    helper.getLevel(), survivalPlayer, InteractionHand.MAIN_HAND, builder,
                    new BlockHitResult(Vec3.atCenterOf(absAnchor), Direction.NORTH, absAnchor, false)
            );
            builder.getItem().onItemUseFirst(builder, ctx);
        } finally {
            NeoForge.EVENT_BUS.unregister(denyAllBreak);
        }
        int afterInvCasing = countInPlayerInventory(survivalPlayer, ERBlocks.FIREBRICK_CASING.get().asItem());
        int afterInvPorts = countInPlayerInventory(survivalPlayer, ERBlocks.ITEM_INPUT_PORT.get().asItem())
                + countInPlayerInventory(survivalPlayer, ERBlocks.ITEM_OUTPUT_PORT.get().asItem());
        helper.assertTrue(afterInvCasing == beforeInvCasing && afterInvPorts == beforeInvPorts,
                "Canceled dismantle must not duplicate or refund unremoved blocks");
        helper.assertTrue(helper.getLevel().getBlockState(absAnchor).is(ERBlocks.BLAST_FURNACE_CONTROLLER.get()),
                "Controller must remain when dismantle is denied");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE_9)
    public static void researchBenchLocksConcurrentResearchPerPlayerAndReleasesOnBreak(GameTestHelper helper) {
        // Régression Audit #6 : deux bancs ne peuvent pas débiter simultanément la même recherche pour un même joueur,
        // un 2e joueur peut la lancer en parallèle, et détruire le banc 1 libère immédiatement le verrou.
        BlockPos pos1 = new BlockPos(2, 2, 4);
        BlockPos pos2 = new BlockPos(6, 2, 4);
        helper.setBlock(pos1, ERBlocks.RESEARCH_BENCH.get());
        helper.setBlock(pos2, ERBlocks.RESEARCH_BENCH.get());

        ResearchBenchBlockEntity bench1 = helper.getBlockEntity(pos1);
        ResearchBenchBlockEntity bench2 = helper.getBlockEntity(pos2);

        ResearchDefinition def = ERResearches.byIndex(0);
        ItemStack reqA = def.sampleA().get();
        ItemStack reqB = def.sampleB().get();
        bench1.getInventory().setStackInSlot(ResearchBenchBlockEntity.SAMPLE_SLOT_A, reqA.copy());
        bench1.getInventory().setStackInSlot(ResearchBenchBlockEntity.SAMPLE_SLOT_B, reqB.copy());
        bench2.getInventory().setStackInSlot(ResearchBenchBlockEntity.SAMPLE_SLOT_A, reqA.copy());
        bench2.getInventory().setStackInSlot(ResearchBenchBlockEntity.SAMPLE_SLOT_B, reqB.copy());

        ServerPlayer playerA = FakePlayerFactory.get(
                helper.getLevel(), new GameProfile(UUID.randomUUID(), "ResearcherA"));
        ServerPlayer playerB = FakePlayerFactory.get(
                helper.getLevel(), new GameProfile(UUID.randomUUID(), "ResearcherB"));

        ResearchSavedData savedData = ResearchSavedData.get(helper.getLevel().getServer());

        // 1. Joueur A démarre sur banc 1 -> succès et verrou posé
        helper.assertTrue(bench1.tryStartResearch(playerA), "Bench 1 should start research for player A");
        helper.assertTrue(savedData.isInProgress(playerA.getUUID(), def.id()),
                "ResearchSavedData must track active reservation for player A");

        // 2. Joueur A tente la MÊME recherche sur banc 2 -> refusé, échantillons du banc 2 intacts !
        helper.assertFalse(bench2.tryStartResearch(playerA),
                "Bench 2 must refuse duplicate concurrent research for player A");
        helper.assertTrue(bench2.getInventory().getStackInSlot(ResearchBenchBlockEntity.SAMPLE_SLOT_A).getCount() == reqA.getCount()
                        && bench2.getInventory().getStackInSlot(ResearchBenchBlockEntity.SAMPLE_SLOT_B).getCount() == reqB.getCount(),
                "Bench 2 samples must stay untouched when reservation is rejected");

        // 3. Round-trip NBT de ResearchSavedData conserve bien les réservations en cours
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        CompoundTag savedTag = savedData.save(new CompoundTag(), registries);
        ResearchSavedData reloaded = ResearchSavedData.load(savedTag, registries);
        helper.assertTrue(reloaded.isInProgress(playerA.getUUID(), def.id()),
                "Active research reservation must survive NBT round-trip");

        // 4. Joueur B peut lancer la même recherche sur banc 2 sans conflit avec Joueur A
        helper.assertTrue(bench2.tryStartResearch(playerB),
                "Player B must be able to run the same research concurrently on bench 2");

        // 5. Détruire le banc 1 libère le verrou de Joueur A
        helper.setBlock(pos1, Blocks.AIR);
        helper.assertFalse(savedData.isInProgress(playerA.getUUID(), def.id()),
                "Destroying bench 1 must release player A's research reservation");

        // Nettoyage du verrou de joueur B
        savedData.releaseReservation(playerB.getUUID(), def.id(),
                GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(pos2)));
        helper.succeed();
    }

    private static int countInPlayerInventory(ServerPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(item)) {
                total += s.getCount();
            }
        }
        return total;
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
