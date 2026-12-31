package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.compat.ArsApparatusAutomationBridge;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Complète {@link ArsApparatusAutomationBridge} sur l'Enchanting Apparatus d'Ars Nouveau :
 * - À la fin d'un rituel ({@code isCrafting: true -> false}), pousse automatiquement le résultat
 *   vers le ME Pattern Provider / inventaire externe adjacent.
 * - Si un lot automatisé attend que la Source Jar se recharge, retente le lancement toutes les 20 ticks.
 */
@Mixin(targets = "com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile", remap = false)
public abstract class ArsApparatusAutomationMixin implements ArsApparatusAutomationBridge.AutomationState {
    @Shadow
    public boolean isCrafting;

    @Unique
    private boolean er$wasCrafting;

    @Unique
    private boolean er$automatedPending;

    @Unique
    private int er$retryCooldown;

    @Override
    public boolean er$isAutomatedPending() {
        return er$automatedPending;
    }

    @Override
    public void er$setAutomatedPending(boolean pending) {
        this.er$automatedPending = pending;
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void entropic_research$beforeTick(CallbackInfo ci) {
        this.er$wasCrafting = this.isCrafting;
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void entropic_research$afterTick(CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }
        if (this.er$wasCrafting && !this.isCrafting) {
            this.er$automatedPending = false;
            ArsApparatusAutomationBridge.autoPushResult(self);
            return;
        }
        if (!this.isCrafting && this.er$automatedPending) {
            if (++this.er$retryCooldown >= 20) {
                this.er$retryCooldown = 0;
                ArsApparatusAutomationBridge.tryAutoArrangeAndCraft(self);
            }
        } else {
            this.er$retryCooldown = 0;
        }
    }
}
