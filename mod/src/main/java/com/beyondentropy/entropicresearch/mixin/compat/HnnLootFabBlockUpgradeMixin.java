package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Permet d'installer par clic droit (et retirer par Maj + clic droit main vide) les modules d'upgrades
 * d'Entropic Research directement sur le Loot Fabricator d'Hostile Neural Networks, et restitue tous
 * les modules installés lorsque le bloc est cassé.
 */
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.block.LootFabBlock")
public abstract class HnnLootFabBlockUpgradeMixin {
    @Inject(
            method = "useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/ItemInteractionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void entropic_research$handleUpgradeInstall(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit,
            CallbackInfoReturnable<ItemInteractionResult> cir
    ) {
        if (level.getBlockEntity(pos) instanceof IUpgradeableMachine upgradeable) {
            ItemInteractionResult res = IUpgradeableMachine.handleInteraction(upgradeable, stack, level, pos, player);
            if (res != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
                cir.setReturnValue(res);
            }
        }
    }

    @Inject(
            method = "useWithoutItem(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void entropic_research$handleUpgradeExtract(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (player.isShiftKeyDown()
                && level.getBlockEntity(pos) instanceof IUpgradeableMachine upgradeable
                && upgradeable.getUpgrades().hasAny()) {
            ItemInteractionResult res = IUpgradeableMachine.handleInteraction(
                    upgradeable, ItemStack.EMPTY, level, pos, player);
            if (res != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
                cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
            }
        }
    }

    @Inject(
            method = "onRemove(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V",
            at = @At("HEAD")
    )
    private void entropic_research$dropUpgradesOnBreak(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving,
            CallbackInfo ci
    ) {
        if (!state.is(newState.getBlock())
                && !level.isClientSide
                && level.getBlockEntity(pos) instanceof IUpgradeableMachine upgradeable
                && upgradeable.getUpgrades().hasAny()) {
            for (ItemStack drop : upgradeable.getUpgrades().toItemStacks()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
            }
            upgradeable.getUpgrades().clear();
        }
    }
}
