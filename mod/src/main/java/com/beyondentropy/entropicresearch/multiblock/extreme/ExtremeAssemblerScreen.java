package com.beyondentropy.entropicresearch.multiblock.extreme;

import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ExtremeAssemblerScreen extends AbstractContainerScreen<ExtremeAssemblerMenu> {
    private static final int ENERGY_X = 8;
    private static final int ENERGY_Y = 98;
    private static final int ENERGY_W = 46;
    private static final int ENERGY_H = 8;

    private static final int PROG_X = 60;
    private static final int PROG_Y = 98;
    private static final int PROG_W = 48;
    private static final int PROG_H = 8;

    public ExtremeAssemblerScreen(ExtremeAssemblerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 216;
        this.inventoryLabelY = 123;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Thème T10 Transfinite / Avaritia : cosmos indigo + bordure or/cyan
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF0E1324);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFFFACC15);

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 17 + row * 18, 0xFF38BDF8);
            }
        }

        drawSlotBox(graphics, x + 115, y + 97, 0xFFFACC15);
        drawSlotBox(graphics, x + 135, y + 97, 0xFFFACC15);
        drawSlotBox(graphics, x + 155, y + 97, 0xFFC084FC);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 133 + row * 18, 0xFF1D4ED8);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 191, 0xFF1D4ED8);
        }

        // Barre FE horizontale
        graphics.fill(x + ENERGY_X, y + ENERGY_Y, x + ENERGY_X + ENERGY_W, y + ENERGY_Y + ENERGY_H, 0xFF070A14);
        int energyW = (menu.getEnergyPct() * ENERGY_W) / 100;
        if (energyW > 0) {
            graphics.fill(x + ENERGY_X, y + ENERGY_Y, x + ENERGY_X + energyW, y + ENERGY_Y + ENERGY_H, 0xFF38BDF8);
        }

        // Barre de progression horizontale
        graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + PROG_W, y + PROG_Y + PROG_H, 0xFF070A14);
        int progW = menu.getScaledProgress(PROG_W);
        if (progW > 0) {
            graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + progW, y + PROG_Y + PROG_H, 0xFFFACC15);
        }

        MachineState state = menu.getMachineState();
        graphics.drawString(font, Component.translatable(state.translationKey()), x + 8, y + 110, state.colorRgb(), false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFEF08A, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF93C5FD, false);
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y, int border) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF172038);
        graphics.renderOutline(x, y, 18, 18, border);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(ENERGY_X, ENERGY_Y, ENERGY_W, ENERGY_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.energy_pct", menu.getEnergyPct())), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(155, 97, 18, 18, mouseX, mouseY) && menu.getSlot(ExtremeAssemblerBlockEntity.SLOT_COUNT).getItem().isEmpty()) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.target_filter")), Optional.empty(), mouseX, mouseY);
        }
    }
}
