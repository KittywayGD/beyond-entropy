package com.beyondentropy.entropicresearch.research;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class ResearchBenchScreen extends AbstractContainerScreen<ResearchBenchMenu> {
    public ResearchBenchScreen(ResearchBenchMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 180;
        this.inventoryLabelY = 87;
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(Button.builder(Component.literal("<"), b -> sendButton(ResearchBenchMenu.BUTTON_PREV))
                .bounds(leftPos + 8, topPos + 18, 16, 16)
                .build());

        addRenderableWidget(Button.builder(Component.literal(">"), b -> sendButton(ResearchBenchMenu.BUTTON_NEXT))
                .bounds(leftPos + 152, topPos + 18, 16, 16)
                .build());

        addRenderableWidget(Button.builder(
                        Component.translatable("gui.entropic_research.analyze"),
                        b -> sendButton(ResearchBenchMenu.BUTTON_ANALYZE)
                )
                .bounds(leftPos + 92, topPos + 52, 74, 18)
                .build());
    }

    private void sendButton(int buttonId) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFF373737);

        // Slots échantillons
        drawSlotBox(graphics, x + 17, y + 51);
        drawSlotBox(graphics, x + 39, y + 51);

        // Inventaire joueur
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 97 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 155);
        }

        // Nom & tier de la recherche sélectionnée
        ResearchDefinition def = menu.getSelectedResearch();
        Component header = Component.literal("[" + def.tierLabel() + "] ")
                .append(Component.translatable(def.titleKey()));
        graphics.drawString(font, header, x + 28, y + 22, 0x1F2937, false);

        // Aperçu des échantillons requis
        ItemStack reqA = def.sampleA().get();
        ItemStack reqB = def.sampleB().get();
        graphics.renderItem(reqA, x + 18, y + 34);
        graphics.renderItemDecorations(font, reqA, x + 18, y + 34);
        graphics.renderItem(reqB, x + 40, y + 34);
        graphics.renderItemDecorations(font, reqB, x + 40, y + 34);

        // Barre de progression
        graphics.fill(x + 92, y + 40, x + 166, y + 47, 0xFF3F3F3F);
        int progW = menu.getScaledProgress(74);
        if (progW > 0) {
            graphics.fill(x + 92, y + 40, x + 92 + progW, y + 47, 0xFF2196F3);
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
    }
}
