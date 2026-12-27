package com.beyondentropy.entropicresearch.machine.steam;

import com.beyondentropy.entropicresearch.client.FluidPurgeButton;
import com.beyondentropy.entropicresearch.client.IHasSideConfigWidget;
import com.beyondentropy.entropicresearch.client.SideConfigWidget;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

public final class SteamTurbineScreen extends AbstractContainerScreen<SteamTurbineMenu> implements IHasSideConfigWidget {
    private static final int STEAM_X = 22;
    private static final int ENERGY_X = 142;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 14;
    private static final int BAR_H = 52;

    private SideConfigWidget sideConfig;

    public SteamTurbineScreen(SteamTurbineMenu menu, Inventory playerInventory, Component title) {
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

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141);
        }

        // Vapeur
        graphics.fill(x + STEAM_X, y + BAR_Y, x + STEAM_X + BAR_W, y + BAR_Y + BAR_H, 0xFF2B2B2B);
        int steamH = menu.getScaledSteam(BAR_H);
        if (steamH > 0) {
            graphics.fill(
                    x + STEAM_X + 1,
                    y + BAR_Y + (BAR_H - steamH),
                    x + STEAM_X + BAR_W - 1,
                    y + BAR_Y + BAR_H - 1,
                    0xFFDCEBF5
            );
        }

        // Énergie FE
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

        String rate = menu.isActive()
                ? "+" + SteamTurbineBlockEntity.GENERATION_PER_TICK + " FE/t"
                : "0 FE/t";
        graphics.drawString(font, rate, x + 60, y + 36, menu.isActive() ? 0x2E7D32 : 0x555555, false);
        graphics.drawString(font, "-" + (menu.isActive() ? SteamTurbineBlockEntity.STEAM_PER_TICK : 0) + " mB/t", x + 56, y + 48, 0x404040, false);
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
        if (isHovering(STEAM_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            Component tip = Component.translatable(
                    "tooltip.entropic_research.steam",
                    menu.getSteamAmount(),
                    SteamTurbineBlockEntity.STEAM_CAPACITY
            );
            graphics.renderTooltip(font, List.of(tip), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            Component tip = Component.translatable(
                    "tooltip.entropic_research.energy",
                    menu.getEnergy(),
                    SteamTurbineBlockEntity.ENERGY_CAPACITY
            );
            graphics.renderTooltip(font, List.of(tip), Optional.empty(), mouseX, mouseY);
        }
    }
}
