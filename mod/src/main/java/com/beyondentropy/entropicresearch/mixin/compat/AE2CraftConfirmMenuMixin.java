package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.compat.ae2.AE2CraftingTreeServerBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks AE2's {@code CraftConfirmMenu#broadcastChanges()} to detect when a crafting plan finishes
 * calculating and sync the reconstructed hierarchical crafting tree if an active ME Crafting Tree
 * Analyzer is connected to the grid.
 */
@Mixin(targets = "appeng.menu.me.crafting.CraftConfirmMenu", remap = false)
public abstract class AE2CraftConfirmMenuMixin {
    @Unique
    private Object er$lastSentPlan;

    @Inject(method = "broadcastChanges()V", at = @At("TAIL"), remap = false)
    private void entropic_research$syncCraftingTree(CallbackInfo ci) {
        this.er$lastSentPlan = AE2CraftingTreeServerBridge.onBroadcastChanges(this, this.er$lastSentPlan);
    }
}
