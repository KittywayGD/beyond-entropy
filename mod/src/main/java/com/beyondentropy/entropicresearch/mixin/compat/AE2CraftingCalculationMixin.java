package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.compat.ae2.AE2CyclicCraftingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Empêche {@code CraftingCalculation#runCraftAttempt} de masquer le stock ME de l'item cible via
 * {@code inv.ignore(output)} lorsque le nœud racine dispose d'un craft cyclique productif :
 * la graine déjà présente dans le ME reste ainsi empruntable (puis restituée en fin de cycle),
 * tandis que le nœud racine est forcé de crafter la quantité neuve demandée.
 */
@Mixin(targets = "appeng.crafting.CraftingCalculation")
public abstract class AE2CraftingCalculationMixin {
    @Redirect(
            method = "runCraftAttempt(ZJ)Lappeng/crafting/CraftingPlan;",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/crafting/inv/ChildCraftingSimulationState;ignore(Lappeng/api/stacks/AEKey;)V"
            )
    )
    private void entropic_research$preserveCyclicRootStock(@Coerce Object inv, @Coerce Object output) {
        if (!AE2CyclicCraftingHelper.shouldPreserveRootStockFromCalc(this)) {
            AE2CyclicCraftingHelper.invokeIgnore(inv, output);
        }
    }
}
