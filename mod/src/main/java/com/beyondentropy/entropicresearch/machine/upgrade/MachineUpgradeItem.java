package com.beyondentropy.entropicresearch.machine.upgrade;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Item d'upgrade installable par clic droit sur n'importe quelle machine ou contrôleur multiblock d'Entropic Research.
 */
public final class MachineUpgradeItem extends Item {
    private final UpgradeType upgradeType;

    public MachineUpgradeItem(UpgradeType upgradeType, Properties properties) {
        super(properties);
        this.upgradeType = upgradeType;
    }

    public UpgradeType getUpgradeType() {
        return upgradeType;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.entropic_research.upgrade." + upgradeType.id())
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.entropic_research.upgrade.usage")
                .withStyle(ChatFormatting.GRAY));
    }
}
