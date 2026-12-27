package com.beyondentropy.entropicresearch.multiblock.blastfurnace;

import com.beyondentropy.entropicresearch.client.MachineStatusText;
import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class BlastFurnaceScreen extends AbstractContainerScreen<BlastFurnaceMenu> {
    private static final int TEMP_X = 14;
    private static final int TEMP_Y = 18;
    private static final int TEMP_W = 12;
    private static final int TEMP_H = 52;

    private static final int PROGRESS_X = 86;
    private static final int PROGRESS_Y = 38;
    private static final int PROGRESS_W = 28;
    private static final int PROGRESS_H = 8;

    public BlastFurnaceScreen(BlastFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFF373737);

        // Slots machine (le slot combustible disparaît dès qu'un Port de chauffage électrique est installé)
        boolean electric = menu.hasElectricHeater();
        boolean showFuel = menu.showFuelSlot();
        drawSlotBox(graphics, x + 39, y + 21);
        drawSlotBox(graphics, x + 59, y + 21);
        if (showFuel) {
            drawSlotBox(graphics, x + 49, y + 49);
        }
        drawSlotBox(graphics, x + 121, y + 33);

        // Inventaire joueur
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141);
        }

        // Jauge de température
        graphics.fill(x + TEMP_X, y + TEMP_Y, x + TEMP_X + TEMP_W, y + TEMP_Y + TEMP_H, 0xFF2B2B2B);
        int tempH = menu.getScaledTemperature(TEMP_H);
        if (tempH > 0) {
            int tempColor = menu.getTemperature() >= 1200 ? 0xFFFF5722
                    : menu.getTemperature() >= 900 ? 0xFFFF9800 : 0xFFFFC107;
            graphics.fill(
                    x + TEMP_X + 1,
                    y + TEMP_Y + (TEMP_H - tempH),
                    x + TEMP_X + TEMP_W - 1,
                    y + TEMP_Y + TEMP_H - 1,
                    tempColor
            );
        }

        // Indicateur de combustion (masqué en mode chauffage électrique -> badge ⚡ FE)
        if (!electric) {
            int burnH = menu.getScaledBurn(14);
            graphics.fill(x + 71, y + 51, x + 76, y + 65, 0xFF3A3A3A);
            if (burnH > 0) {
                graphics.fill(x + 72, y + 65 - burnH, x + 75, y + 65, 0xFFFF6F00);
            }
        } else if (!showFuel) {
            graphics.drawString(font, "⚡ FE", x + 44, y + 54, 0xFFAA4400, false);
        }

        // Barre de progression
        graphics.fill(x + PROGRESS_X, y + PROGRESS_Y, x + PROGRESS_X + PROGRESS_W, y + PROGRESS_Y + PROGRESS_H, 0xFF3F3F3F);
        int progW = menu.getScaledProgress(PROGRESS_W);
        if (progW > 0) {
            graphics.fill(x + PROGRESS_X, y + PROGRESS_Y, x + PROGRESS_X + progW, y + PROGRESS_Y + PROGRESS_H, 0xFFFF7043);
        }

        // Température chiffrée + statut
        graphics.drawString(font, menu.getTemperature() + " °C", x + 86, y + 22, 0x404040, false);
        MachineState state = menu.getMachineState();
        graphics.drawString(font, MachineStatusText.label(state, menu.getDiagnosis()),
                x + 86, y + 56, MachineStatusText.color(state, menu.getDiagnosis()), false);
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        graphics.renderOutline(x, y, 18, 18, 0xFF373737);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        MachineStatusText.renderTooltip(graphics, font, menu.getMachineState(), menu.getDiagnosis(),
                leftPos + 86, topPos + 56, mouseX, mouseY);

        if (isHovering(TEMP_X, TEMP_Y, TEMP_W, TEMP_H, mouseX, mouseY)) {
            Component tooltip = Component.translatable(
                    "tooltip.entropic_research.temperature",
                    menu.getTemperature(),
                    menu.getMaxTemperature()
            );
            graphics.renderTooltip(font, List.of(tooltip), Optional.empty(), mouseX, mouseY);
        }
    }
}
