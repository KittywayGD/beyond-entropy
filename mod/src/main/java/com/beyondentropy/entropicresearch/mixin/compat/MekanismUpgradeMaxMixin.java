package com.beyondentropy.entropicresearch.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Porte de 8 à 16 le nombre maximal d'améliorations empilables par catégorie dans Mekanism
 * (Speed, Energy, Chemical — ainsi que Stack de Mekanism Extras s'il utilise la limite de 8),
 * tout en préservant les limites propres aux upgrades uniques (Filter, Anchor, Stone Generator,
 * Ionic Membrane = 1) et Muffling (4).
 *
 * Couplé à {@code maxUpgradeMultiplier = 100} dans {@code config/Mekanism/general.toml} :
 * - 8/16 upgrades = 100^0.5 = x10 (identique au vanilla 8/8, aucun nerf)
 * - 16/16 upgrades = 100^1.0 = x100 (10x plus rapide que le cap vanilla).
 */
@Mixin(targets = "mekanism.api.Upgrade", remap = false)
public abstract class MekanismUpgradeMaxMixin {
    @Inject(method = "getMax()I", at = @At("RETURN"), cancellable = true)
    private void entropic_research$raiseMaxUpgradesTo16(CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValueI() == 8) {
            cir.setReturnValue(16);
        }
    }
}
