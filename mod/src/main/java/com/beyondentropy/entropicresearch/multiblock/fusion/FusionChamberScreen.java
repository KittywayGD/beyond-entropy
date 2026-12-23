package com.beyondentropy.entropicresearch.multiblock.fusion;

import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class FusionChamberScreen extends AbstractContainerScreen<FusionChamberMenu> {
    private static final int ENERGY_X = 8;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 12;
    private static final int BAR_H = 54;

    private static final int PROG_X = 26;
    private static final int PROG_Y = 76;
    private static final int PROG_W = 108;
    private static final int PROG_H = 7;

    public FusionChamberScreen(FusionChamberMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 184;
        this.inventoryLabelY = 90;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Thème T9 Draconic Fusion : obsidienne sombre + liseré ambre/magenta
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF14101C);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFFFF8C00);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 6; col++) {
                drawSlotBox(graphics, x + 25 + col * 18, y + 17 + row * 18, 0xFF9333EA);
            }
        }
        drawSlotBox(graphics, x + 151, y + 23, 0xFFFF8C00);
        drawSlotBox(graphics, x + 151, y + 45, 0xFFFF8C00);
        drawSlotBox(graphics, x + 151, y + 67, 0xFF38BDF8);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 101 + row * 18, 0xFF6B21A8);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 159, 0xFF6B21A8);
        }

        int energyH = (menu.getEnergyPct() * BAR_H) / 100;
        graphics.fill(x + ENERGY_X, y + BAR_Y, x + ENERGY_X + BAR_W, y + BAR_Y + BAR_H, 0xFF0A0810);
        if (energyH > 0) {
            graphics.fill(x + ENERGY_X + 1, y + BAR_Y + (BAR_H - energyH), x + ENERGY_X + BAR_W - 1, y + BAR_Y + BAR_H - 1, 0xFFFF8C00);
        }

        graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + PROG_W, y + PROG_Y + PROG_H, 0xFF0A0810);
        int progW = menu.getScaledProgress(PROG_W);
        if (progW > 0) {
            graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + progW, y + PROG_Y + PROG_H, 0xFFE879F9);
        }

        MachineState state = menu.getMachineState();
        graphics.drawString(font, Component.translatable(state.translationKey()), x + 26, y + 86, state.colorRgb(), false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFFD580, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFD8B4FE, false);
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y, int border) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF1F182C);
        graphics.renderOutline(x, y, 18, 18, border);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.energy_pct", menu.getEnergyPct())), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(151, 67, 18, 18, mouseX, mouseY) && menu.getSlot(FusionChamberBlockEntity.SLOT_COUNT).getItem().isEmpty()) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.target_filter")), Optional.empty(), mouseX, mouseY);
        }
    }
}
