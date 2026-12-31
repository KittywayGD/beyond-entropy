package com.beyondentropy.entropicresearch.multiblock.petrochemical;

import com.beyondentropy.entropicresearch.client.FluidPurgeButton;
import com.beyondentropy.entropicresearch.client.MachineStatusText;
import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class PetrochemicalScreen extends AbstractContainerScreen<PetrochemicalMenu> {
    private static final int ENERGY_X = 8;
    private static final int IN_F0_X = 22;
    private static final int IN_F1_X = 35;
    private static final int OUT_F0_X = 136;
    private static final int OUT_F1_X = 150;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 10;
    private static final int BAR_H = 52;

    private static final int PROG_X = 72;
    private static final int PROG_Y = 36;
    private static final int PROG_W = 30;
    private static final int PROG_H = 8;

    private static final int CAT_RACK_X = 51;
    private static final int CAT_RACK_Y = 73;

    public PetrochemicalScreen(PetrochemicalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 186;
        this.inventoryLabelY = 93;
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

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFDAD5CE);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFF4E342E);

        drawSlotBox(graphics, x + 49, y + 21, 0xFF8D8D8D, 0xFF4E342E);
        drawSlotBox(graphics, x + 49, y + 43, 0xFF8D8D8D, 0xFF4E342E);
        drawSlotBox(graphics, x + 107, y + 21, 0xFF8D8D8D, 0xFF4E342E);
        drawSlotBox(graphics, x + 107, y + 43, 0xFF8D8D8D, 0xFF4E342E);
        // Rack catalyseurs dédié (4 slots) mis en valeur
        for (int i = 0; i < PetrochemicalComplexBlockEntity.CATALYST_SLOT_COUNT; i++) {
            drawSlotBox(graphics, x + CAT_RACK_X + i * 18, y + CAT_RACK_Y, 0xFFB58900, 0xFFE65100);
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 103 + row * 18, 0xFF8D8D8D, 0xFF4E342E);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 161, 0xFF8D8D8D, 0xFF4E342E);
        }

        int energyH = (menu.getEnergyPct() * BAR_H) / 100;
        drawBar(graphics, x + ENERGY_X, y + BAR_Y, energyH, 0xFFE53935);
        drawBar(graphics, x + IN_F0_X, y + BAR_Y, menu.getScaledFluid(menu.getInFluid0(), BAR_H), 0xFFD4AC0D);
        drawBar(graphics, x + IN_F1_X, y + BAR_Y, menu.getScaledFluid(menu.getInFluid1(), BAR_H), 0xFF38B2AC);
        drawBar(graphics, x + OUT_F0_X, y + BAR_Y, menu.getScaledFluid(menu.getOutFluid0(), BAR_H), 0xFFC96A1E);
        drawBar(graphics, x + OUT_F1_X, y + BAR_Y, menu.getScaledFluid(menu.getOutFluid1(), BAR_H), 0xFFB7E328);

        graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + PROG_W, y + PROG_Y + PROG_H, 0xFF3F3F3F);
        int progW = menu.getScaledProgress(PROG_W);
        if (progW > 0) {
            graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + progW, y + PROG_Y + PROG_H, 0xFFE65100);
        }

        MachineState state = menu.getMachineState();
        graphics.drawString(font, MachineStatusText.label(state, menu.getDiagnosis()),
                x + 68, y + 53, MachineStatusText.color(state, menu.getDiagnosis()), false);
    }

    private void drawBar(GuiGraphics graphics, int bx, int by, int fillH, int color) {
        graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF2B2B2B);
        if (fillH > 0) {
            graphics.fill(bx + 1, by + (BAR_H - fillH), bx + BAR_W - 1, by + BAR_H - 1, color);
        }
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y, int fill, int outline) {
        graphics.fill(x, y, x + 18, y + 18, fill);
        graphics.renderOutline(x, y, 18, 18, outline);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        MachineStatusText.renderTooltip(graphics, font, menu.getMachineState(), menu.getDiagnosis(),
                leftPos + 68, topPos + 53, mouseX, mouseY);

        if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.energy_pct", menu.getEnergyPct())), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(IN_F0_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_in", menu.getInFluid0(), PetrochemicalComplexBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(IN_F1_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_in", menu.getInFluid1(), PetrochemicalComplexBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(OUT_F0_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_out", menu.getOutFluid0(), PetrochemicalComplexBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(OUT_F1_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_out", menu.getOutFluid1(), PetrochemicalComplexBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        } else {
            for (int i = 0; i < PetrochemicalComplexBlockEntity.CATALYST_SLOT_COUNT; i++) {
                if (isHovering(CAT_RACK_X + i * 18, CAT_RACK_Y, 18, 18, mouseX, mouseY)
                        && menu.getSlot(PetrochemicalComplexBlockEntity.CATALYST_SLOT + i).getItem().isEmpty()) {
                    graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.catalyst_slot")), Optional.empty(), mouseX, mouseY);
                    break;
                }
            }
        }
    }
}
