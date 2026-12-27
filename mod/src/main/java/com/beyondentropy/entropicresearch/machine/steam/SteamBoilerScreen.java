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

public final class SteamBoilerScreen extends AbstractContainerScreen<SteamBoilerMenu> implements IHasSideConfigWidget {
    private static final int WATER_X = 18;
    private static final int STEAM_X = 144;
    private static final int TANK_Y = 18;
    private static final int TANK_W = 14;
    private static final int TANK_H = 52;

    private SideConfigWidget sideConfig;

    public SteamBoilerScreen(SteamBoilerMenu menu, Inventory playerInventory, Component title) {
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

        drawSlotBox(graphics, x + 79, y + 43);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141);
        }

        // Réservoir Eau
        graphics.fill(x + WATER_X, y + TANK_Y, x + WATER_X + TANK_W, y + TANK_Y + TANK_H, 0xFF2B2B2B);
        int waterH = menu.getScaledWater(TANK_H);
        if (waterH > 0) {
            graphics.fill(
                    x + WATER_X + 1,
                    y + TANK_Y + (TANK_H - waterH),
                    x + WATER_X + TANK_W - 1,
                    y + TANK_Y + TANK_H - 1,
                    0xFF2196F3
            );
        }

        // Réservoir Vapeur
        graphics.fill(x + STEAM_X, y + TANK_Y, x + STEAM_X + TANK_W, y + TANK_Y + TANK_H, 0xFF2B2B2B);
        int steamH = menu.getScaledSteam(TANK_H);
        if (steamH > 0) {
            graphics.fill(
                    x + STEAM_X + 1,
                    y + TANK_Y + (TANK_H - steamH),
                    x + STEAM_X + TANK_W - 1,
                    y + TANK_Y + TANK_H - 1,
                    0xFFDCEBF5
            );
        }

        // Jauge de combustion
        graphics.fill(x + 84, y + 25, x + 92, y + 39, 0xFF3A3A3A);
        int burnH = menu.getScaledBurn(14);
        if (burnH > 0) {
            graphics.fill(x + 85, y + 39 - burnH, x + 91, y + 39, 0xFFFF6F00);
        }

        int temp = menu.getTemperature();
        int tempColor = temp >= SteamBoilerBlockEntity.BOIL_TEMP ? 0xFFD84315 : 0x404040;
        graphics.drawString(font, temp + " °C", x + 72, y + 65, tempColor, false);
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
        if (isHovering(WATER_X, TANK_Y, TANK_W, TANK_H, mouseX, mouseY)) {
            Component tip = Component.translatable(
                    "tooltip.entropic_research.water",
                    menu.getWaterAmount(),
                    SteamBoilerBlockEntity.WATER_CAPACITY
            );
            graphics.renderTooltip(font, List.of(tip), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(STEAM_X, TANK_Y, TANK_W, TANK_H, mouseX, mouseY)) {
            Component tip = Component.translatable(
                    "tooltip.entropic_research.steam",
                    menu.getSteamAmount(),
                    SteamBoilerBlockEntity.STEAM_CAPACITY
            );
            graphics.renderTooltip(font, List.of(tip), Optional.empty(), mouseX, mouseY);
        }
    }
}
