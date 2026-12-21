package com.beyondentropy.entropicresearch.machine.upgrade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Interface implémentée par toutes les machines et contrôleurs multiblocks compatibles avec les Upgrades d'Entropic Research.
 */
public interface IUpgradeableMachine {
    MachineUpgradeContainer getUpgrades();

    void onUpgradesChanged();

    /**
     * Gère l'installation (clic droit avec module) ou l'extraction (Shift + clic droit main vide).
     * Retourne PASS_TO_DEFAULT_BLOCK_INTERACTION si l'interaction ne concerne pas les upgrades.
     */
    static ItemInteractionResult handleInteraction(
            IUpgradeableMachine machine,
            ItemStack held,
            Level level,
            BlockPos pos,
            Player player
    ) {
        if (held.getItem() instanceof MachineUpgradeItem upgradeItem) {
            if (!level.isClientSide) {
                ItemStack replaced = machine.getUpgrades().tryInstall(upgradeItem.getUpgradeType());
                if (replaced == null) {
                    player.displayClientMessage(
                            Component.translatable("message.entropic_research.upgrade.full")
                                    .withStyle(ChatFormatting.YELLOW),
                            true
                    );
                    return ItemInteractionResult.CONSUME;
                }
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                if (!replaced.isEmpty() && !player.addItem(replaced)) {
                    player.drop(replaced, false);
                }
                machine.onUpgradesChanged();
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.35f);
                MachineUpgradeContainer u = machine.getUpgrades();
                player.displayClientMessage(
                        Component.translatable(
                                "message.entropic_research.upgrade.installed",
                                u.speedCount(),
                                u.efficiencyCount(),
                                u.maxParallel()
                        ).withStyle(ChatFormatting.AQUA),
                        true
                );
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (player.isShiftKeyDown() && held.isEmpty() && machine.getUpgrades().hasAny()) {
            if (!level.isClientSide) {
                ItemStack extracted = machine.getUpgrades().extractLast();
                if (!extracted.isEmpty()) {
                    if (!player.addItem(extracted)) {
                        player.drop(extracted, false);
                    }
                    machine.onUpgradesChanged();
                    level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 0.9f);
                    player.displayClientMessage(
                            Component.translatable("message.entropic_research.upgrade.removed", extracted.getHoverName())
                                    .withStyle(ChatFormatting.GOLD),
                            true
                    );
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
