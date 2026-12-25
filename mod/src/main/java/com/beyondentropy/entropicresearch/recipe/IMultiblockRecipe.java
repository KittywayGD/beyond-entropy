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

    default boolean matchesFluids(List<FluidTank> inputTanks) {
        return firstMissingFluid(inputTanks).isEmpty();
    }

    /** Premier fluide requis qu'aucune cuve libre ne fournit en quantité suffisante, ou vide. */
    default FluidStack firstMissingFluid(List<FluidTank> inputTanks) {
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
