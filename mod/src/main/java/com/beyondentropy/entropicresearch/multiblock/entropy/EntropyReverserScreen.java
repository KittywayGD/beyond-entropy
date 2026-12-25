package com.beyondentropy.entropicresearch.multiblock.entropy;

import com.beyondentropy.entropicresearch.client.FluidPurgeButton;
import com.beyondentropy.entropicresearch.client.MachineStatusText;
import com.beyondentropy.entropicresearch.machine.MachineState;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class EntropyReverserScreen extends AbstractContainerScreen<EntropyReverserMenu> {
    private static final int ENERGY_X = 8;
    private static final int FLUID_X = 24;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 12;
    private static final int BAR_H = 52;

    private static final int PROG_X = 84;
    private static final int PROG_Y = 53;
    private static final int PROG_W = 36;
    private static final int PROG_H = 6;

    private static final int[][] STARS = {
            { 14, 12 }, { 42, 14 }, { 92, 13 }, { 132, 15 }, { 161, 14 },
            { 86, 24 }, { 116, 22 }, { 148, 22 }, { 164, 29 }, { 91, 46 },
            { 115, 47 }, { 155, 58 }, { 40, 68 }, { 130, 68 }, { 165, 67 }
    };

    public EntropyReverserScreen(EntropyReverserMenu menu, Inventory playerInventory, Component title) {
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
        float t = (Util.getMillis() % 600000L) * 0.001f;
        MachineState state = menu.getMachineState();
        int pct = menu.getProgressPct();
        boolean working = state == MachineState.WORKING;

        // Fond cosmique dégradé profond + double cadre or stellaire
        graphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF090612, 0xFF160E28);
        graphics.renderOutline(x, y, imageWidth, imageHeight, 0xFFFACC15);
        graphics.renderOutline(x + 2, y + 2, imageWidth - 4, imageHeight - 4, 0x667E22CE);

        // Champ d'étoiles scintillantes dans la partie haute
        for (int i = 0; i < STARS.length; i++) {
            float twinkle = 0.45f + 0.55f * Mth.sin(t * (2.2f + (i % 4) * 0.6f) + i * 1.7f);
            int alpha = (int) (twinkle * 210);
            int col = (alpha << 24) | ((i % 3 == 0) ? 0xFEF08A : ((i % 3 == 1) ? 0xE9D5FF : 0xBAE6FD));
            graphics.fill(x + STARS[i][0], y + STARS[i][1], x + STARS[i][0] + 1, y + STARS[i][1] + 1, col);
        }

        // Slots entrées 2x2 & sorties 2x1
        drawSlotBox(graphics, x + 43, y + 23, working ? 0xFFFACC15 : 0xFFCA8A04);
        drawSlotBox(graphics, x + 63, y + 23, working ? 0xFFFACC15 : 0xFFCA8A04);
        drawSlotBox(graphics, x + 43, y + 43, working ? 0xFFFACC15 : 0xFFCA8A04);
        drawSlotBox(graphics, x + 63, y + 43, working ? 0xFFFACC15 : 0xFFCA8A04);
        drawSlotBox(graphics, x + 123, y + 33, 0xFFC084FC);
        drawSlotBox(graphics, x + 145, y + 33, 0xFFC084FC);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 83 + row * 18, 0xFF7E5A1E);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 141, 0xFF7E5A1E);
        }

        // Jauges Énergie (or) & Fluide (violet temporel/résine)
        int energyH = (menu.getEnergyPct() * BAR_H) / 100;
        drawBar(graphics, x + ENERGY_X, y + BAR_Y, energyH, 0xFFFACC15, 0xFFCA8A04);
        drawBar(graphics, x + FLUID_X, y + BAR_Y, menu.getScaledFluid(BAR_H), 0xFFE879F9, 0xFF9333EA);

        // Mini-singularité cosmique animée au centre (102, 34)
        renderMiniSingularity(graphics, x + 102, y + 34, t, working, pct / 100.0f);

        // Barre de progression lumineuse
        graphics.fill(x + PROG_X, y + PROG_Y, x + PROG_X + PROG_W, y + PROG_Y + PROG_H, 0xFF1D1333);
        graphics.renderOutline(x + PROG_X - 1, y + PROG_Y - 1, PROG_W + 2, PROG_H + 2, 0xFF7E22CE);
        int progW = menu.getScaledProgress(PROG_W);
        if (progW > 0) {
            graphics.fillGradient(x + PROG_X, y + PROG_Y, x + PROG_X + progW, y + PROG_Y + PROG_H, 0xFFFDE047, 0xFFC084FC);
        }

        // Phase active d'inversion + pourcentage en direct
        Component phaseLabel = working
                ? Component.translatable(phaseKeyFor(pct), pct)
                : MachineStatusText.label(state, menu.getDiagnosis());
        int labelColor = working ? 0xFFFEF08A : MachineStatusText.color(state, menu.getDiagnosis());
        graphics.drawCenteredString(font, phaseLabel, x + 102, y + 63, labelColor);
    }

    private static String phaseKeyFor(int pct) {
        if (pct < 25) return "gui.entropic_research.entropy_phase.ignition";
        if (pct < 60) return "gui.entropic_research.entropy_phase.compression";
        if (pct < 85) return "gui.entropic_research.entropy_phase.lock";
        return "gui.entropic_research.entropy_phase.inversion";
    }

    private static void renderMiniSingularity(
            GuiGraphics graphics,
            int cx,
            int cy,
            float t,
            boolean working,
            float progress
    ) {
        float speed = working ? (2.0f + progress * 5.0f) : 0.7f;
        // Halo pulsant
        int haloR = working ? (10 + (int) (2 * Mth.sin(t * 6.0f))) : 9;
        graphics.fill(cx - haloR, cy - haloR, cx + haloR + 1, cy + haloR + 1, working ? 0x33FACC15 : 0x229333EA);
        graphics.fill(cx - 6, cy - 6, cx + 7, cy + 7, working ? 0x66C084FC : 0x447E22CE);

        // Anneau extérieur rotatif (12 points or/violet)
        for (int i = 0; i < 12; i++) {
            float a = t * speed + (float) (i * Math.PI * 2.0 / 12.0);
            int px = cx + Math.round(Mth.cos(a) * 13.0f);
            int py = cy + Math.round(Mth.sin(a) * 8.0f);
            int col = (i % 3 == 0) ? 0xFFFDE047 : 0xFFC084FC;
            graphics.fill(px, py, px + 2, py + 2, col);
        }

        // Anneau intérieur contre-rotatif (8 points)
        for (int i = 0; i < 8; i++) {
            float a = -t * speed * 1.6f + (float) (i * Math.PI * 2.0 / 8.0);
            int px = cx + Math.round(Mth.cos(a) * 8.0f);
            int py = cy + Math.round(Mth.sin(a) * 11.0f);
            int col = (i % 2 == 0) ? 0xFF67E8F9 : 0xFFFACC15;
            graphics.fill(px, py, px + 1, py + 1, col);
        }

        // Cœur noir de l'horizon des événements + liséré lumineux
        graphics.fill(cx - 4, cy - 4, cx + 5, cy + 5, working ? 0xFFFDE047 : 0xFFA855F7);
        graphics.fill(cx - 3, cy - 3, cx + 4, cy + 4, 0xFF05020A);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFEF08A, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFE9D5FF, false);
    }

    private void drawBar(GuiGraphics graphics, int bx, int by, int fillH, int topColor, int botColor) {
        graphics.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF1B1230);
        graphics.renderOutline(bx, by, BAR_W, BAR_H, 0xFF4C1D95);
        if (fillH > 0) {
            graphics.fillGradient(bx + 1, by + (BAR_H - fillH), bx + BAR_W - 1, by + BAR_H - 1, topColor, botColor);
        }
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y, int outline) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF1A122B);
        graphics.renderOutline(x, y, 18, 18, outline);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        MachineState status = menu.getMachineState();
        int statusWidth = font.width(MachineStatusText.label(status, menu.getDiagnosis()));
        MachineStatusText.renderTooltip(graphics, font, status, menu.getDiagnosis(),
                leftPos + 102 - statusWidth / 2, topPos + 63, mouseX, mouseY);

        if (isHovering(ENERGY_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.energy_pct", menu.getEnergyPct())), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(FLUID_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, List.of(Component.translatable("tooltip.entropic_research.fluid_in", menu.getInputFluid(), EntropyReverserBlockEntity.FLUID_CAPACITY)), Optional.empty(), mouseX, mouseY);
        }
    }
}
