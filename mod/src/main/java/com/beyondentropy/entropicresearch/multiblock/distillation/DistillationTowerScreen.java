package com.beyondentropy.entropicresearch.multiblock.distillation;

import com.beyondentropy.entropicresearch.client.FluidPurgeButton;
import com.beyondentropy.entropicresearch.client.MachineStatusText;
import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DistillationTowerScreen extends AbstractContainerScreen<DistillationTowerMenu> {
    private static final int ENERGY_X = 10;
    private static final int IN_X = 32;
    private static final int OUT0_X = 106;
    private static final int OUT1_X = 124;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 12;
    private static final int BAR_H = 52;

    private static final int PROG_X = 56;
    private static final int PROG_Y = 39;
    private static final int PROG_W = 40;
    private static final int PROG_H = 8;

    public DistillationTowerScreen(DistillationTowerMenu menu, Inventory playerInventory, Component title) {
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

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFF373737);

        drawSlotBox(graphics, x + 147, y + 34);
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
        drawBar(graphics, x + IN_X, y + BAR_Y, menu.getScaledFluid(menu.getInputFluid(), BAR_H), 0xFF26A69A);
        drawBar(graphics, x + OUT0_X, y + BAR_Y, menu.getScaledFluid(menu.getOut0Fluid(), BAR_H), 0xFF9B59B6);
        drawBar(graphics, x + OUT1_X, y + BAR_Y, menu.getScaledFluid(menu.getOut1Fluid(), BAR_H), 0xFFD4AC0D);

        graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + PROG_W, y + PROG_Y + PROG_H, 0xFF3F3F3F);
        int progW = menu.getScaledProgress(PROG_W);
        if (progW > 0) {
            graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + progW, y + PROG_Y + PROG_H, 0xFF4CAF50);
        }

        MachineState state = menu.getMachineState();
        graphics.drawString(font, MachineStatusText.label(state, menu.getDiagnosis()),
                x + 52, y + 58, MachineStatusText.color(state, menu.getDiagnosis()), false);
    }

    private void drawBar(GuiGraphics graphics, int bx, int by, int fillH, int color) {
        graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF2B2B2B);
        if (fillH > 0) {
            graphics.fill(bx + 1, by + (BAR_H - fillH), bx + BAR_W - 1, by + BAR_H - 1, color);
        }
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
                leftPos + 52, topPos + 58, mouseX, mouseY);

        if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.energy_pct", menu.getEnergyPct())), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(IN_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_in", menu.getInputFluid(), DistillationTowerBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(OUT0_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_out", menu.getOut0Fluid(), DistillationTowerBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(OUT1_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_out", menu.getOut1Fluid(), DistillationTowerBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        }
    }
}
