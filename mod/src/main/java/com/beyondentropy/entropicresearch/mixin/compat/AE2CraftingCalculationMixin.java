package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.compat.ae2.AE2CyclicCraftingHelper;
import com.beyondentropy.entropicresearch.compat.ae2.AE2FastCraftingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Optimisations et compatibilité du calculateur d'autocrafting AE2 ({@code CraftingCalculation}) :
 * 1. Voie rapide mathématique $O(|V| + |E|)$ par tri topologique sur DAG ({@link AE2FastCraftingHelper}),
 *    indépendante de la quantité demandée et du nombre de bytes, avec repli transparent sur AE2 vanilla.
 * 2. Préservation du stock racine pour les crafts cycliques productifs ({@link AE2CyclicCraftingHelper}).
 */
@Mixin(targets = "appeng.crafting.CraftingCalculation")
public abstract class AE2CraftingCalculationMixin {
    @Inject(
            method = "computePlan()Lappeng/api/networking/crafting/ICraftingPlan;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void entropic_research$tryFastDagPlan(CallbackInfoReturnable<Object> cir) {
        Object fastPlan = AE2FastCraftingHelper.tryComputeFastPlan(this);
        if (fastPlan != null) {
            cir.setReturnValue(fastPlan);
        }
    }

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
