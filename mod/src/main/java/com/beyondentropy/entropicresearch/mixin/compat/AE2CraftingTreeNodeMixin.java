package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.compat.ae2.AE2CyclicCraftingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Priorise et résout proprement les crafts cycliques dans le solveur AE2 ({@code CraftingTreeNode}) :
 * 1. Crafts cycliques productifs en premier (préservation de graine + amorçage automatique via craft de secours si stock = 0)
 * 2. Autres crafts disponibles en repli si le craft cyclique n'est pas faisable ou manque d'ingrédients
 * 3. Rapport propre des ingrédients manquants si aucun chemin n'est craftable.
 */
@Mixin(targets = "appeng.crafting.CraftingTreeNode")
public abstract class AE2CraftingTreeNodeMixin implements AE2CyclicCraftingHelper.CyclicNodeAccess {
    @Unique
    private boolean er$skipInitialStock;

    @Override
    public boolean er$isSkipInitialStock() {
        return er$skipInitialStock;
    }

    @Override
    public void er$setSkipInitialStock(boolean skip) {
        this.er$skipInitialStock = skip;
    }

    @Inject(method = "buildChildPatterns()V", at = @At("TAIL"))
    private void entropic_research$prioritizeCyclicPatterns(CallbackInfo ci) {
        AE2CyclicCraftingHelper.postBuildChildPatterns(this);
    }

    @Inject(
            method = "request(Lappeng/crafting/inv/CraftingSimulationState;JLappeng/api/stacks/KeyCounter;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void entropic_research$handleCyclicRequest(
            @Coerce Object inv,
            long requestedAmount,
            @Coerce Object containerItems,
            CallbackInfo ci
    ) {
        if (AE2CyclicCraftingHelper.handleRequest(this, inv, requestedAmount, containerItems)) {
            ci.cancel();
        }
    }
}
