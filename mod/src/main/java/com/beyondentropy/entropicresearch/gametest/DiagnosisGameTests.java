package com.beyondentropy.entropicresearch.gametest;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.multiblock.MachineDiagnosis;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.RecipeDiagnostics;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.multiblock.petrochemical.PetrochemicalComplexBlockEntity;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.PetrochemicalRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERItems;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Diagnostic de blocage des multiblocks ({@code ./gradlew runGameTestServer}). */
@GameTestHolder(EntropicResearch.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DiagnosisGameTests {
    private static final String TEMPLATE = "empty_9x9x9";

    private DiagnosisGameTests() {}

    @GameTest(template = TEMPLATE)
    public static void namesTheMissingCatalyst(GameTestHelper helper) {
        expect(helper, diagnose(helper, polymerInputs(), fullTanks(), ItemStack.EMPTY, StructuralTier.T3_REINFORCED),
                MachineDiagnosis.Cause.CATALYST);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void namesTheMissingFluid(GameTestHelper helper) {
        List<FluidTank> tanks = tanks(solvent(), FluidStack.EMPTY);
        expect(helper, diagnose(helper, polymerInputs(), tanks, catalyst(), StructuralTier.T3_REINFORCED),
                MachineDiagnosis.Cause.FLUID);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void namesEveryProblemInOrder(GameTestHelper helper) {
        List<FluidTank> tanks = tanks(solvent(), FluidStack.EMPTY);
        expect(helper, diagnose(helper, polymerInputs(), tanks, ItemStack.EMPTY, StructuralTier.T1_STEEL),
                MachineDiagnosis.Cause.TIER, MachineDiagnosis.Cause.CATALYST, MachineDiagnosis.Cause.FLUID);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void staysQuietWhenNothingPointsToARecipe(GameTestHelper helper) {
        List<FluidTank> empty = tanks(FluidStack.EMPTY, FluidStack.EMPTY);
        MachineRecipeInput nothing = new MachineRecipeInput(List.of(ItemStack.EMPTY, ItemStack.EMPTY));
        expect(helper, diagnose(helper, nothing, empty, ItemStack.EMPTY, StructuralTier.T3_REINFORCED));
        // Un catalyseur laissé en place ne désigne pas de recette.
        expect(helper, diagnose(helper, nothing, empty, catalyst(), StructuralTier.T3_REINFORCED));
        // Des objets incomplets ne doivent pas faire accuser un fluide d'une autre recette.
        MachineRecipeInput partial = new MachineRecipeInput(
                List.of(new ItemStack(ERItems.POLYMER_PELLET.get(), 4), ItemStack.EMPTY));
        expect(helper, diagnose(helper, partial, fullTanks(), catalyst(), StructuralTier.T3_REINFORCED));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void staysQuietWhenTheRecipeCanRun(GameTestHelper helper) {
        expect(helper, diagnose(helper, polymerInputs(), fullTanks(), catalyst(), StructuralTier.T3_REINFORCED));
        helper.succeed();
    }

    /** Bout en bout : structure réelle, tick serveur, données de synchronisation et Jade. */
    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void formedComplexPublishesItsDiagnosis(GameTestHelper helper) {
        BlockPos controller = new BlockPos(4, 2, 2);
        helper.setBlock(controller, ERBlocks.PETROCHEMICAL_CONTROLLER.get().defaultBlockState()
                .setValue(AbstractMachineBlock.FACING, Direction.NORTH));
        PetrochemicalComplexBlockEntity complex = helper.getBlockEntity(controller);
        build(helper, controller, complex.getPattern());
        complex.validateStructure(helper.getLevel(), helper.getBlockState(controller));
        helper.assertTrue(complex.isFormed(), "complex should be formed");

        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_0,
                new ItemStack(ERItems.POLYMER_PELLET.get(), 4));
        complex.getInventory().setStackInSlot(PetrochemicalComplexBlockEntity.INPUT_SLOT_1,
                new ItemStack(Items.COAL, 2));
        complex.getInputTanks().get(0).fill(solvent(), IFluidHandler.FluidAction.EXECUTE);
        complex.getInputTanks().get(1).fill(cracked(), IFluidHandler.FluidAction.EXECUTE);

        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(complex.getDiagnosis() != null, "no diagnosis yet"))
                .thenExecute(() -> {
                    expect(helper, complex.getDiagnosis(), MachineDiagnosis.Cause.CATALYST);
                    CompoundTag sync = complex.getUpdateTag(helper.getLevel().registryAccess());
                    helper.assertTrue(complex.getDiagnosis().equals(MachineDiagnosis.load(
                            sync, "Diagnosis", helper.getLevel().registryAccess())), "sync round trip");
                    CompoundTag jade = new CompoundTag();
                    complex.appendJadeData(jade);
                    helper.assertTrue(jade.contains("er_diagnosis"), "Jade data");
                    complex.getInventory().setStackInSlot(
                            PetrochemicalComplexBlockEntity.CATALYST_SLOT, catalyst());
                })
                .thenWaitUntil(() -> helper.assertTrue(complex.getDiagnosis() == null, "diagnosis not cleared"))
                .thenSucceed();
    }

    private static void build(GameTestHelper helper, BlockPos controller, MultiblockPattern pattern) {
        Direction back = Direction.SOUTH;
        Direction right = Direction.WEST;
        for (int y = 0; y < pattern.height(); y++) {
            for (int z = 0; z < pattern.depth(); z++) {
                for (int x = 0; x < pattern.width(); x++) {
                    BlockState state = switch (pattern.layers().get(y)[z].charAt(x)) {
                        case 'S', 'G' -> ERBlocks.INDUSTRIAL_STEEL_CASING.get().defaultBlockState();
                        case 'K' -> ERBlocks.PETROCHEMICAL_CORE.get().defaultBlockState();
                        case ' ' -> Blocks.AIR.defaultBlockState();
                        default -> null;
                    };
                    if (state != null) {
                        helper.setBlock(controller
                                .relative(right, x - pattern.controllerX())
                                .above(y - pattern.controllerY())
                                .relative(back, z - pattern.controllerZ()), state);
                    }
                }
            }
        }
    }

    private static MachineDiagnosis diagnose(
            GameTestHelper helper,
            MachineRecipeInput input,
            List<FluidTank> tanks,
            ItemStack catalyst,
            StructuralTier tier
    ) {
        List<PetrochemicalRecipe> recipes = helper.getLevel().getRecipeManager()
                .getAllRecipesFor(ERRecipes.PETROCHEMICAL_TYPE.get()).stream()
                .map(RecipeHolder::value)
                .toList();
        return RecipeDiagnostics.diagnose(recipes, input, tanks, catalyst, tier, helper.getLevel());
    }

    private static void expect(GameTestHelper helper, MachineDiagnosis actual, MachineDiagnosis.Cause... causes) {
        List<MachineDiagnosis.Cause> found = actual == null
                ? List.of()
                : actual.problems().stream().map(MachineDiagnosis.Problem::cause).toList();
        helper.assertTrue(found.equals(List.of(causes)), "expected " + List.of(causes) + " but was " + found);
    }

    private static MachineRecipeInput polymerInputs() {
        return new MachineRecipeInput(List.of(
                new ItemStack(ERItems.POLYMER_PELLET.get(), 4), new ItemStack(Items.COAL, 2)));
    }

    private static ItemStack catalyst() {
        return new ItemStack(ERItems.CATALYTIC_BED.get());
    }

    private static FluidStack solvent() {
        return fluid(ERFluids.CHEMICAL_SOLVENT_SOURCE.get());
    }

    private static FluidStack cracked() {
        return fluid(ERFluids.CRACKED_HYDROCARBON_SOURCE.get());
    }

    private static FluidStack fluid(Fluid type) {
        return new FluidStack(type, 4_000);
    }

    private static List<FluidTank> fullTanks() {
        return tanks(solvent(), cracked());
    }

    private static List<FluidTank> tanks(FluidStack first, FluidStack second) {
        FluidTank a = new FluidTank(16_000);
        FluidTank b = new FluidTank(16_000);
        a.setFluid(first);
        b.setFluid(second);
        return List.of(a, b);
    }
}
