package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.recipe.IMultiblockRecipe;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Choisit la recette que le contenu de la machine désigne et liste ce qui lui manque
 * (grade, catalyseur, fluide). Des objets absents ou en quantité insuffisante ne sont pas
 * diagnostiqués : ils ne désignent aucune recette de façon fiable.
 */
public final class RecipeDiagnostics {
    private RecipeDiagnostics() {}

    @Nullable
    public static <R extends IMultiblockRecipe> MachineDiagnosis diagnose(
            Iterable<R> recipes,
            MachineRecipeInput input,
            List<FluidTank> inputTanks,
            ItemStack catalyst,
            StructuralTier structureTier,
            Level level
    ) {
        return diagnose(recipes, input, inputTanks, List.of(catalyst), structureTier, level);
    }

    @Nullable
    public static <R extends IMultiblockRecipe> MachineDiagnosis diagnose(
            Iterable<R> recipes,
            MachineRecipeInput input,
            List<FluidTank> inputTanks,
            List<ItemStack> catalysts,
            StructuralTier structureTier,
            Level level
    ) {
        boolean hasItems = false;
        for (int slot = 0; slot < input.size(); slot++) {
            hasItems |= !input.getItem(slot).isEmpty();
        }

        List<MachineDiagnosis.Problem> best = null;
        int bestSatisfied = -1;
        for (R recipe : recipes) {
            // Avec des objets, seules les recettes à objets comptent : sinon une recette
            // purement fluide accuserait un fluide alors que le joueur vise autre chose.
            if (recipe.inputs().isEmpty() == hasItems || !recipe.matches(input, level)) {
                continue;
            }
            List<FluidStack> required = recipe.fluidInputs();
            if (!hasItems && required.stream().noneMatch(fluid -> isPresent(inputTanks, fluid))) {
                continue;
            }

            List<MachineDiagnosis.Problem> problems = new ArrayList<>(3);
            if (!recipe.matchesTier(structureTier)) {
                problems.add(MachineDiagnosis.tier(recipe.minTier()));
            }
            if (!recipe.matchesCatalyst(catalysts)) {
                recipe.catalyst().ifPresent(req -> problems.add(MachineDiagnosis.catalyst(req)));
            }
            FluidStack missing = recipe.firstMissingFluid(inputTanks);
            if (!missing.isEmpty()) {
                problems.add(MachineDiagnosis.fluid(missing));
            }
            if (problems.isEmpty()) {
                return null;
            }

            int satisfied = recipe.inputs().size() + (int) required.stream()
                    .filter(fluid -> inputTanks.stream().anyMatch(tank ->
                            FluidStack.isSameFluidSameComponents(tank.getFluid(), fluid)
                                    && tank.getFluidAmount() >= fluid.getAmount()))
                    .count();
            if (satisfied > bestSatisfied || (satisfied == bestSatisfied && problems.size() < best.size())) {
                best = problems;
                bestSatisfied = satisfied;
            }
        }
        return best == null ? null : new MachineDiagnosis(best);
    }

    @Nullable
    public static <R extends IMultiblockRecipe> MachineDiagnosis diagnose(
            Iterable<R> recipes,
            MultiblockInputPool.ItemPool itemPool,
            MultiblockInputPool.FluidPool fluidPool,
            List<ItemStack> catalysts,
            StructuralTier structureTier,
            Level level
    ) {
        boolean hasItems = !itemPool.isEmpty();
        List<FluidTank> aggregatedTanks = fluidPool.asAggregatedVirtualTanks();

        List<MachineDiagnosis.Problem> best = null;
        int bestSatisfied = -1;
        for (R recipe : recipes) {
            // Avec des objets, seules les recettes à objets comptent : sinon une recette
            // purement fluide accuserait un fluide alors que le joueur vise autre chose.
            if (recipe.inputs().isEmpty() == hasItems || !itemPool.matchesInputs(recipe.inputs())) {
                continue;
            }
            List<FluidStack> required = recipe.fluidInputs();
            if (!hasItems && required.stream().noneMatch(fluid -> isPresent(aggregatedTanks, fluid))) {
                continue;
            }

            List<MachineDiagnosis.Problem> problems = new ArrayList<>(3);
            if (!recipe.matchesTier(structureTier)) {
                problems.add(MachineDiagnosis.tier(recipe.minTier()));
            }
            if (!recipe.matchesCatalyst(catalysts)) {
                recipe.catalyst().ifPresent(req -> problems.add(MachineDiagnosis.catalyst(req)));
            }
            FluidStack missing = recipe.firstMissingFluid(aggregatedTanks);
            if (!missing.isEmpty()) {
                problems.add(MachineDiagnosis.fluid(missing));
            }
            if (problems.isEmpty()) {
                return null;
            }

            int satisfied = recipe.inputs().size() + (int) required.stream()
                    .filter(fluid -> aggregatedTanks.stream().anyMatch(tank ->
                            FluidStack.isSameFluidSameComponents(tank.getFluid(), fluid)
                                    && tank.getFluidAmount() >= fluid.getAmount()))
                    .count();
            if (satisfied > bestSatisfied || (satisfied == bestSatisfied && problems.size() < best.size())) {
                best = problems;
                bestSatisfied = satisfied;
            }
        }
        return best == null ? null : new MachineDiagnosis(best);
    }

    private static boolean isPresent(List<FluidTank> tanks, FluidStack fluid) {
        return tanks.stream().anyMatch(tank -> !tank.getFluid().isEmpty()
                && FluidStack.isSameFluidSameComponents(tank.getFluid(), fluid));
    }
}
