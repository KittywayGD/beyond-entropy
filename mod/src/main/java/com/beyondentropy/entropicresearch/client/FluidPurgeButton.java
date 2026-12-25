package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;

/**
 * Bouton compact « Purge » partagé par tous les écrans de machines et multiblocks à fluides.
 * Utilise le mécanisme natif {@code clickMenuButton} sans paquet réseau custom.
 */
public final class FluidPurgeButton {
    public static final int WIDTH = 40;
    public static final int HEIGHT = 11;

    private FluidPurgeButton() {}

    public static Button create(AbstractContainerScreen<?> screen, int leftPos, int topPos, int imageWidth) {
        return Button.builder(Component.translatable("gui.entropic_research.purge"), btn -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.gameMode != null) {
                        mc.gameMode.handleInventoryButtonClick(
                                screen.getMenu().containerId,
                                IFluidPurgeable.PURGE_ALL_BUTTON
                        );
                    }
                })
                .bounds(leftPos + imageWidth - WIDTH - 6, topPos + 71, WIDTH, HEIGHT)
                .tooltip(Tooltip.create(Component.translatable("tooltip.entropic_research.purge_fluids")))
                .build();
    }
}
