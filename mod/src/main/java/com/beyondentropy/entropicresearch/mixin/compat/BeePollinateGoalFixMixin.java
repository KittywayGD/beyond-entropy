package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.compat.BeePollinateGoalBridge;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Corrige la collision entre Productive Bees (Predicate<BlockPos>) et Botania Revived (Predicate<BlockState>)
 * sur Bee$BeePollinateGoal.VALID_POLLINATION_BLOCKS en conservant les deux comportements sans ClassCastException.
 */
@Mixin(targets = "net.minecraft.world.entity.animal.Bee$BeePollinateGoal", priority = 2000)
public abstract class BeePollinateGoalFixMixin {
    @Unique
    private static final TagKey<Block> ENTROPIC_BOTANIA_SPECIAL_FLOWERS = TagKey.create(
            Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("botania", "special_flowers")
    );

    @Shadow
    @Final
    @Mutable
    private Predicate<Object> VALID_POLLINATION_BLOCKS;

    @SuppressWarnings("unchecked")
    @Inject(method = "<init>", at = @At("TAIL"))
    private void entropic_research$fixCombinedPredicate(Bee bee, CallbackInfo ci) {
        Predicate<Object> captured = (Predicate<Object>) ((BeePollinateGoalBridge) this)
                .entropic_research$getCapturedPredicate();
        if (captured == null) {
            return;
        }
        this.VALID_POLLINATION_BLOCKS = candidate -> {
            if (candidate instanceof BlockPos pos) {
                if (captured.test(pos)) {
                    return true;
                }
                BlockState state = bee.level().getBlockState(pos);
                return state.is(ENTROPIC_BOTANIA_SPECIAL_FLOWERS);
            }
            if (candidate instanceof BlockState state) {
                return state.is(ENTROPIC_BOTANIA_SPECIAL_FLOWERS);
            }
            return false;
        };
    }
}
