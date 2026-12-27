package com.beyondentropy.entropicresearch.machine.washer;

import com.beyondentropy.entropicresearch.client.FluidPurgeButton;
import com.beyondentropy.entropicresearch.client.IHasSideConfigWidget;
import com.beyondentropy.entropicresearch.client.SideConfigWidget;
import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

public final class FluidWasherScreen extends AbstractContainerScreen<FluidWasherMenu> implements IHasSideConfigWidget {
    private static final int ENERGY_X = 12;
    private static final int FLUID_X = 30;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 12;
    private static final int BAR_H = 52;

    private static final int PROGRESS_X = 80;
    private static final int PROGRESS_Y = 39;
    private static final int PROGRESS_W = 28;
    private static final int PROGRESS_H = 8;

    private SideConfigWidget sideConfig;

    public FluidWasherScreen(FluidWasherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(FluidPurgeButton.create(this, leftPos, topPos, imageWidth));
        boolean expanded = this.sideConfig != null && this.sideConfig.isExpanded();
        this.sideConfig = addRenderableWidget(new SideConfigWidget(this, menu, leftPos, topPos, expanded));
    }

    @Override
    @Nullable
    public SideConfigWidget getSideConfigWidget() {
        return sideConfig;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFF373737);

        drawSlotBox(graphics, x + 55, y + 34);
        drawSlotBox(graphics, x + 113, y + 34);
        drawSlotBox(graphics, x + 135, y + 34);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141);
        }

        // Barre FE
        graphics.fill(x + ENERGY_X, y + BAR_Y, x + ENERGY_X + BAR_W, y + BAR_Y + BAR_H, 0xFF2B2B2B);
        int energyH = menu.getScaledEnergy(BAR_H);
        if (energyH > 0) {
            graphics.fill(
                    x + ENERGY_X + 1,
                    y + BAR_Y + (BAR_H - energyH),
                    x + ENERGY_X + BAR_W - 1,
                    y + BAR_Y + BAR_H - 1,
                    0xFFE53935
            );
        }

        // Barre Fluide
        graphics.fill(x + FLUID_X, y + BAR_Y, x + FLUID_X + BAR_W, y + BAR_Y + BAR_H, 0xFF2B2B2B);
        int fluidH = menu.getScaledFluid(BAR_H);
        if (fluidH > 0) {
            graphics.fill(
                    x + FLUID_X + 1,
                    y + BAR_Y + (BAR_H - fluidH),
                    x + FLUID_X + BAR_W - 1,
                    y + BAR_Y + BAR_H - 1,
                    0xFF2196F3
            );
        }

        // Progression
        graphics.fill(x + PROGRESS_X, y + PROGRESS_Y, x + PROGRESS_X + PROGRESS_W, y + PROGRESS_Y + PROGRESS_H, 0xFF3F3F3F);
        int progW = menu.getScaledProgress(PROGRESS_W);
        if (progW > 0) {
            graphics.fill(x + PROGRESS_X, y + PROGRESS_Y, x + PROGRESS_X + progW, y + PROGRESS_Y + PROGRESS_H, 0xFF4CAF50);
        }

        MachineState state = menu.getMachineState();
        graphics.drawString(font, Component.translatable(state.translationKey()), x + 52, y + 60, state.colorRgb(), false);
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        graphics.renderOutline(x, y, 18, 18, 0xFF373737);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);

        if (sideConfig != null) {
            sideConfig.renderTooltips(graphics, font, mouseX, mouseY);
        }
        if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            Component tip = Component.translatable(
                    "tooltip.entropic_research.energy",
                    menu.getEnergy(),
                    FluidWasherBlockEntity.ENERGY_CAPACITY
            );
            graphics.renderTooltip(font, List.of(tip), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(FLUID_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            Component tip = Component.translatable(
                    "tooltip.entropic_research.fluid",
                    menu.getFluidAmount(),
                    FluidWasherBlockEntity.FLUID_CAPACITY
            );
            graphics.renderTooltip(font, List.of(tip), Optional.empty(), mouseX, mouseY);
        }
    }
}
