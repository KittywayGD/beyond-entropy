package com.rustopt.mixin;

import com.rustopt.sim.ItemXpMergeOffloader;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips vanilla's O(N^2) orb-merge loop inside {@code ExperienceOrb#scanForEntities()} when
 * already processed by Rust's O(N) spatial merge pass during the current {@code ServerLevel} tick,
 * while preserving the player-tracking ({@code followingPlayer} / {@code XpOrbTargetingEvent})
 * logic that runs at the top of {@code scanForEntities()}.
 */
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
    @Inject(
            method = "scanForEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ExperienceOrb;level()Lnet/minecraft/world/level/Level;",
                    ordinal = 0
            ),
            cancellable = true
    )
    private void rustopt$skipVanillaXpMerge(CallbackInfo ci) {
        if (ItemXpMergeOffloader.isOrbHandledByRust((ExperienceOrb) (Object) this)) {
            ci.cancel();
        }
    }
}
