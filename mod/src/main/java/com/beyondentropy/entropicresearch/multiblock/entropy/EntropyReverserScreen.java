package com.beyondentropy.entropicresearch.multiblock.entropy;

import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class EntropyReverserScreen extends AbstractContainerScreen<EntropyReverserMenu> {
    private static final int ENERGY_X = 8;
    private static final int FLUID_X = 24;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 12;
    private static final int BAR_H = 52;

    private static final int PROG_X = 86;
    private static final int PROG_Y = 39;
    private static final int PROG_W = 32;
    private static final int PROG_H = 8;

    public EntropyReverserScreen(EntropyReverserMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Thème T12 Beyond Entropy : cosmos noir profond + bordure or stellaire
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF0E0B16);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFFFACC15);

        drawSlotBox(graphics, x + 43, y + 23);
        drawSlotBox(graphics, x + 63, y + 23);
        drawSlotBox(graphics, x + 43, y + 43);
        drawSlotBox(graphics, x + 63, y + 43);
        drawSlotBox(graphics, x + 123, y + 33);
        drawSlotBox(graphics, x + 145, y + 33);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141);
        }

        int energyH = (menu.getEnergyPct() * BAR_H) / 100;
        drawBar(graphics, x + ENERGY_X, y + BAR_Y, energyH, 0xFFFACC15);
        drawBar(graphics, x + FLUID_X, y + BAR_Y, menu.getScaledFluid(BAR_H), 0xFFE879F9);

        graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + PROG_W, y + PROG_Y + PROG_H, 0xFF1F1630);
        int progW = menu.getScaledProgress(PROG_W);
        if (progW > 0) {
            graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + progW, y + PROG_Y + PROG_H, 0xFFFDE047);
        }

        MachineState state = menu.getMachineState();
        graphics.drawString(font, Component.translatable(state.translationKey()), x + 86, y + 60, state.colorRgb(), false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFEF08A, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFE9D5FF, false);
    }

    private void drawBar(GuiGraphics graphics, int bx, int by, int fillH, int color) {
        graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF1F1630);
        if (fillH > 0) {
            graphics.fill(bx + 1, by + (BAR_H - fillH), bx + BAR_W - 1, by + BAR_H - 1, color);
        }
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF1E1630);
        graphics.renderOutline(x, y, 18, 18, 0xFFCA8A04);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.energy_pct", menu.getEnergyPct())), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(FLUID_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_in", menu.getInputFluid(), EntropyReverserBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        }
    }
}
