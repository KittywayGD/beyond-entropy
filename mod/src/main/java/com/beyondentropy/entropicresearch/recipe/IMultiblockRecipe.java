package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Contrat unifié pour les recettes de multiblocks industriels (Phase A.5).
 * Supporte 0..N items d'entrée, 0..1 catalyseur dédié, 0..N fluides d'entrée,
 * 0..M items de sortie, 0..M fluides de sortie et un grade structurel minimal ({@link StructuralTier}).
 */
public interface IMultiblockRecipe extends Recipe<MachineRecipeInput> {
    List<IngredientWithCount> inputs();

    List<ChanceOutput> outputs();

    List<FluidStack> fluidInputs();

    List<FluidStack> fluidOutputs();

    Optional<CatalystRequirement> catalyst();

    int durationTicks();

    int energyPerTick();

    StructuralTier minTier();

    default boolean matchesTier(StructuralTier structureTier) {
        return structureTier.meets(minTier());
    }

    default boolean matchesCatalyst(ItemStack catalystStack) {
        return catalyst().map(req -> req.matches(catalystStack)).orElse(true);
    }

    default boolean matchesCatalyst(List<ItemStack> catalystStacks) {
        Optional<CatalystRequirement> reqOpt = catalyst();
        if (reqOpt.isEmpty()) {
            return true;
        }
        CatalystRequirement req = reqOpt.get();
        for (ItemStack stack : catalystStacks) {
            if (req.matches(stack)) {
                return true;
            }
        }
        return false;
    }

    default boolean matchesFluids(List<FluidTank> inputTanks) {
        return firstMissingFluid(inputTanks).isEmpty();
    }

    /**
     * Appariement biparti exact (sans ordre imposé) des fluides requis aux cuves d'entrée.
     * Retourne les indices de cuves assignés dans l'ordre de {@link #fluidInputs()}, ou {@code null} si incomplet.
     */
    default int[] matchFluidTanks(List<FluidTank> inputTanks) {
        List<FluidStack> reqs = fluidInputs();
        int[] assigned = new int[reqs.size()];
        boolean[] used = new boolean[inputTanks.size()];
        return backtrackFluids(reqs, inputTanks, 0, used, assigned) ? assigned : null;
    }

    private static boolean backtrackFluids(
            List<FluidStack> reqs,
            List<FluidTank> inputTanks,
            int idx,
            boolean[] used,
            int[] assigned
    ) {
        if (idx >= reqs.size()) {
            return true;
        }
        FluidStack req = reqs.get(idx);
        if (req.isEmpty()) {
            assigned[idx] = -1;
            return backtrackFluids(reqs, inputTanks, idx + 1, used, assigned);
        }
        for (int i = 0; i < inputTanks.size(); i++) {
            if (used[i]) continue;
            FluidStack present = inputTanks.get(i).getFluid();
            if (!present.isEmpty()
                    && FluidStack.isSameFluidSameComponents(present, req)
                    && present.getAmount() >= req.getAmount()) {
                used[i] = true;
                assigned[idx] = i;
                if (backtrackFluids(reqs, inputTanks, idx + 1, used, assigned)) {
                    return true;
                }
                used[i] = false;
            }
        }
        return false;
    }

    /** Premier fluide requis qu'aucune cuve libre ne fournit en quantité suffisante, ou vide. */
    default FluidStack firstMissingFluid(List<FluidTank> inputTanks) {
        if (matchFluidTanks(inputTanks) != null) {
            return FluidStack.EMPTY;
        }
        boolean[] used = new boolean[inputTanks.size()];
        for (FluidStack req : fluidInputs()) {
            if (req.isEmpty()) continue;
            boolean found = false;
            for (int i = 0; i < inputTanks.size(); i++) {
                if (used[i]) continue;
                FluidStack present = inputTanks.get(i).getFluid();
                if (!present.isEmpty()
                        && FluidStack.isSameFluidSameComponents(present, req)
                        && present.getAmount() >= req.getAmount()) {
                    used[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) {
                return req;
            }
        }
        return FluidStack.EMPTY;
    }
}
