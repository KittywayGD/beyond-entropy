package com.beyondentropy.entropicresearch.multiblock.cleanroom;

import com.beyondentropy.entropicresearch.client.FluidPurgeButton;
import com.beyondentropy.entropicresearch.client.MachineStatusText;
import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class CleanroomScreen extends AbstractContainerScreen<CleanroomMenu> {
    private static final int ENERGY_X = 10;
    private static final int FLUID_X = 28;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 12;
    private static final int BAR_H = 52;

    private static final int PROG_X = 78;
    private static final int PROG_Y = 39;
    private static final int PROG_W = 30;
    private static final int PROG_H = 8;

    public CleanroomScreen(CleanroomMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(FluidPurgeButton.create(this, leftPos, topPos, imageWidth));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFD8E4EC);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFF37474F);

        drawSlotBox(graphics, x + 51, y + 23);
        drawSlotBox(graphics, x + 51, y + 45);
        drawSlotBox(graphics, x + 117, y + 34);
        drawSlotBox(graphics, x + 139, y + 34);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141);
        }

        int energyH = (menu.getEnergyPct() * BAR_H) / 100;
        drawBar(graphics, x + ENERGY_X, y + BAR_Y, energyH, 0xFFE53935);
        drawBar(graphics, x + FLUID_X, y + BAR_Y, menu.getScaledFluid(BAR_H), 0xFF9B59B6);

        graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + PROG_W, y + PROG_Y + PROG_H, 0xFF3F3F3F);
        int progW = menu.getScaledProgress(PROG_W);
        if (progW > 0) {
            graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + progW, y + PROG_Y + PROG_H, 0xFF00ACC1);
        }

        MachineState state = menu.getMachineState();
        graphics.drawString(font, MachineStatusText.label(state, menu.getDiagnosis()),
                x + 74, y + 60, MachineStatusText.color(state, menu.getDiagnosis()), false);
    }

    private void drawBar(GuiGraphics graphics, int bx, int by, int fillH, int color) {
        graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF2B2B2B);
        if (fillH > 0) {
            graphics.fill(bx + 1, by + (BAR_H - fillH), bx + BAR_W - 1, by + BAR_H - 1, color);
        }
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF90A4AE);
        graphics.renderOutline(x, y, 18, 18, 0xFF37474F);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        MachineStatusText.renderTooltip(graphics, font, menu.getMachineState(), menu.getDiagnosis(),
                leftPos + 74, topPos + 60, mouseX, mouseY);

        if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.energy_pct", menu.getEnergyPct())), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(FLUID_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_in", menu.getInputFluid(), CleanroomBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        }
    }
}
