package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.compat.BeePollinateGoalBridge;
import java.util.function.Predicate;
import net.minecraft.world.entity.animal.Bee;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Capture le Predicate<BlockPos> de Productive Bees AVANT que Botania Revived (priorité 1000)
 * n'y chaîne un Predicate<BlockState> incompatible.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.Bee$BeePollinateGoal", priority = 500)
public abstract class BeePollinateGoalCaptureMixin implements BeePollinateGoalBridge {
    @Shadow
    @Final
    @Mutable
    private Predicate<?> VALID_POLLINATION_BLOCKS;

    @Unique
    private Predicate<?> entropic_research$capturedPredicate;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void entropic_research$captureProductiveBeesPredicate(Bee bee, CallbackInfo ci) {
        this.entropic_research$capturedPredicate = this.VALID_POLLINATION_BLOCKS;
    }

    @Override
    public void entropic_research$setCapturedPredicate(Predicate<?> predicate) {
        this.entropic_research$capturedPredicate = predicate;
    }

    @Override
    public Predicate<?> entropic_research$getCapturedPredicate() {
        return this.entropic_research$capturedPredicate;
    }
}
