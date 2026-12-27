package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMachine;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMenu;
import com.beyondentropy.entropicresearch.machine.RelativeSide;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Panneau latéral repliable de configuration d'Auto-Output par face relative (style Mekanism).
 * S'ancre sur le bord gauche de tout {@link AbstractContainerScreen} dont le menu implémente {@link IAutoOutputMenu}.
 */
public final class SideConfigWidget extends AbstractWidget {
    private static final int TAB_W = 22;
    private static final int TAB_H = 20;
    private static final int PANEL_W = 84;
    private static final int PANEL_H = 116;
    private static final int TOP_OFFSET = 6;

    private static final int GRID_OFFSET_X = 13;
    private static final int GRID_OFFSET_Y = 18;
    private static final int CELL_SIZE = 18;
    private static final int CELL_STEP = 20;

    private static final int CLOSE_OFFSET_X = PANEL_W - 15;
    private static final int CLOSE_OFFSET_Y = 3;
    private static final int CLOSE_W = 12;
    private static final int CLOSE_H = 11;

    private static final int AUTO_OFFSET_X = 6;
    private static final int AUTO_OFFSET_Y = 81;
    private static final int AUTO_W = 72;
    private static final int AUTO_H = 14;

    private static final int QUICK_OFFSET_Y = 98;
    private static final int QUICK_W = 34;
    private static final int QUICK_H = 13;
    private static final int ALL_OFFSET_X = 6;
    private static final int CLEAR_OFFSET_X = 44;

    private final AbstractContainerScreen<?> screen;
    private final IAutoOutputMenu menu;
    private final int guiLeft;
    private final int guiTop;
    private boolean expanded;

    public SideConfigWidget(
            AbstractContainerScreen<?> screen,
            IAutoOutputMenu menu,
            int guiLeft,
            int guiTop,
            boolean initiallyExpanded
    ) {
        super(0, 0, TAB_W, TAB_H, Component.translatable("gui.entropic_research.side_config.title"));
        this.screen = screen;
        this.menu = menu;
        this.guiLeft = guiLeft;
        this.guiTop = guiTop;
        this.expanded = initiallyExpanded;
        updateBounds();
    }

    public boolean isExpanded() {
        return expanded;
    }

    private void setExpanded(boolean expanded) {
        this.expanded = expanded;
        updateBounds();
    }

    private void updateBounds() {
        int targetW = expanded ? PANEL_W : TAB_W;
        int targetH = expanded ? PANEL_H : TAB_H;
        setX(Math.max(2, guiLeft - targetW + 1));
        setY(guiTop + TOP_OFFSET);
        setWidth(targetW);
        setHeight(targetH);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int packed = menu.getAutoOutputPacked();
        boolean autoOn = AutoOutputConfig.isPackedAutoEnabled(packed);
        Font font = Minecraft.getInstance().font;

        if (!expanded) {
            renderCollapsedTab(graphics, packed, autoOn, mouseX, mouseY);
        } else {
            renderExpandedPanel(graphics, font, packed, autoOn, mouseX, mouseY);
        }
    }

    private void renderCollapsedTab(GuiGraphics graphics, int packed, boolean autoOn, int mouseX, int mouseY) {
        int x = getX();
        int y = getY();
        boolean hovered = isHovered();

        int bg = hovered ? 0xFFD4D4D4 : 0xFFC6C6C6;
        graphics.fill(x, y, x + TAB_W, y + TAB_H, bg);
        graphics.renderOutline(x, y, TAB_W, TAB_H, 0xFF373737);
        // Fondre le bord droit avec la fenêtre principale
        graphics.fill(x + TAB_W - 1, y + 1, x + TAB_W, y + TAB_H - 1, bg);
        // Reflet supérieur / gauche
        graphics.fill(x + 1, y + 1, x + TAB_W - 1, y + 2, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 2, y + TAB_H - 1, 0xFFFFFFFF);

        // Mini-grille 3x3 des 6 faces actives
        int mx = x + 4;
        int my = y + 3;
        drawMiniCell(graphics, mx + 5, my + 0, packed, RelativeSide.TOP, autoOn);
        drawMiniCell(graphics, mx + 0, my + 5, packed, RelativeSide.LEFT, autoOn);
        drawMiniCell(graphics, mx + 5, my + 5, packed, RelativeSide.FRONT, autoOn);
        drawMiniCell(graphics, mx + 10, my + 5, packed, RelativeSide.RIGHT, autoOn);
        drawMiniCell(graphics, mx + 5, my + 10, packed, RelativeSide.BOTTOM, autoOn);
        drawMiniCell(graphics, mx + 10, my + 10, packed, RelativeSide.BACK, autoOn);

        // Pastille d'état Auto ON / OFF dans le coin bas-gauche de la mini-grille
        int dotColor = autoOn ? 0xFF4CAF50 : 0xFFE53935;
        graphics.fill(mx + 1, my + 11, mx + 4, my + 14, dotColor);
    }

    private void drawMiniCell(
            GuiGraphics graphics,
            int cx,
            int cy,
            int packed,
            RelativeSide side,
            boolean autoOn
    ) {
        boolean enabled = AutoOutputConfig.isPackedSideEnabled(packed, side);
        int color = enabled
                ? (autoOn ? 0xFF1E88E5 : 0xFF546E7A)
                : (side == RelativeSide.FRONT ? 0xFF757575 : 0xFF525252);
        graphics.fill(cx, cy, cx + 4, cy + 4, color);
        if (enabled && autoOn) {
            graphics.fill(cx + 1, cy + 1, cx + 3, cy + 3, 0xFF64B5F6);
        }
    }

    private void renderExpandedPanel(
            GuiGraphics graphics,
            Font font,
            int packed,
            boolean autoOn,
            int mouseX,
            int mouseY
    ) {
        int x = getX();
        int y = getY();

        // Cadre principal assorti aux écrans mono-bloc
        graphics.fill(x, y, x + PANEL_W, y + PANEL_H, 0xFFC6C6C6);
        graphics.renderOutline(x, y, PANEL_W, PANEL_H, 0xFF373737);
        graphics.fill(x + 1, y + 1, x + PANEL_W - 1, y + 2, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 2, y + PANEL_H - 1, 0xFFFFFFFF);
        graphics.fill(x + 1, y + PANEL_H - 2, x + PANEL_W - 1, y + PANEL_H - 1, 0xFF555555);

        // Titre
        Component title = Component.translatable("gui.entropic_research.side_config.title");
        graphics.drawString(font, title, x + 5, y + 5, 0xFF2B2B2B, false);

        // Bouton fermer [x]
        int closeX = x + CLOSE_OFFSET_X;
        int closeY = y + CLOSE_OFFSET_Y;
        boolean closeHover = inside(mouseX, mouseY, closeX, closeY, CLOSE_W, CLOSE_H);
        graphics.fill(closeX, closeY, closeX + CLOSE_W, closeY + CLOSE_H, closeHover ? 0xFFE57373 : 0xFF9E9E9E);
        graphics.renderOutline(closeX, closeY, CLOSE_W, CLOSE_H, 0xFF373737);
        graphics.drawCenteredString(font, "x", closeX + CLOSE_W / 2, closeY + 1, 0xFFFFFFFF);

        // Croix 3x3 des 6 faces relatives (disposition Mekanism)
        for (RelativeSide side : RelativeSide.VALUES) {
            int sx = faceX(side);
            int sy = faceY(side);
            boolean enabled = AutoOutputConfig.isPackedSideEnabled(packed, side);
            boolean hover = inside(mouseX, mouseY, sx, sy, CELL_SIZE, CELL_SIZE);

            int fill;
            int border;
            if (enabled) {
                if (autoOn) {
                    fill = hover ? 0xFF42A5F5 : 0xFF1E88E5;
                    border = 0xFF90CAF9;
                } else {
                    fill = hover ? 0xFF607D8B : 0xFF4F6D7A;
                    border = 0xFF90A4AE;
                }
            } else {
                fill = hover ? 0xFF8A8A8A : 0xFF6B6B6B;
                border = side == RelativeSide.FRONT ? 0xFFB0BEC5 : 0xFF373737;
            }

            graphics.fill(sx, sy, sx + CELL_SIZE, sy + CELL_SIZE, fill);
            graphics.renderOutline(sx, sy, CELL_SIZE, CELL_SIZE, border);

            // Repère discret sur la face Avant
            if (side == RelativeSide.FRONT) {
                graphics.fill(sx + 2, sy + 2, sx + 4, sy + 4, enabled ? 0xFFFFFFFF : 0xFFFFD54F);
            }

            String shortLabel = Component.translatable(side.shortLabelKey()).getString();
            int textColor = enabled ? 0xFFFFFFFF : 0xFFE0E0E0;
            graphics.drawCenteredString(font, shortLabel, sx + CELL_SIZE / 2, sy + 5, textColor);
        }

        // Interrupteur maître Auto-Output ON / OFF
        int autoX = x + AUTO_OFFSET_X;
        int autoY = y + AUTO_OFFSET_Y;
        boolean autoHover = inside(mouseX, mouseY, autoX, autoY, AUTO_W, AUTO_H);
        int autoBg = autoOn
                ? (autoHover ? 0xFF43A047 : 0xFF2E7D32)
                : (autoHover ? 0xFF757575 : 0xFF5A5A5A);
        graphics.fill(autoX, autoY, autoX + AUTO_W, autoY + AUTO_H, autoBg);
        graphics.renderOutline(autoX, autoY, AUTO_W, AUTO_H, 0xFF373737);
        graphics.fill(autoX + 2, autoY + 3, autoX + 5, autoY + AUTO_H - 3, autoOn ? 0xFF69F0AE : 0xFFEF5350);
        Component autoLabel = Component.translatable(
                autoOn ? "gui.entropic_research.side_config.auto_on" : "gui.entropic_research.side_config.auto_off"
        );
        graphics.drawCenteredString(font, autoLabel, autoX + AUTO_W / 2 + 2, autoY + 3, 0xFFFFFFFF);

        // Boutons rapides Tout / Aucun
        drawSmallButton(
                graphics, font,
                x + ALL_OFFSET_X, y + QUICK_OFFSET_Y, QUICK_W, QUICK_H,
                Component.translatable("gui.entropic_research.side_config.all"),
                mouseX, mouseY
        );
        drawSmallButton(
                graphics, font,
                x + CLEAR_OFFSET_X, y + QUICK_OFFSET_Y, QUICK_W, QUICK_H,
                Component.translatable("gui.entropic_research.side_config.clear"),
                mouseX, mouseY
        );
    }

    private void drawSmallButton(
            GuiGraphics graphics,
            Font font,
            int bx,
            int by,
            int bw,
            int bh,
            Component label,
            int mouseX,
            int mouseY
    ) {
        boolean hover = inside(mouseX, mouseY, bx, by, bw, bh);
        graphics.fill(bx, by, bx + bw, by + bh, hover ? 0xFF9E9E9E : 0xFF7D7D7D);
        graphics.renderOutline(bx, by, bw, bh, 0xFF373737);
        graphics.drawCenteredString(font, label, bx + bw / 2, by + 3, 0xFFFFFFFF);
    }

    public void renderTooltips(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
        if (!visible || !inside(mouseX, mouseY, getX(), getY(), width, height)) {
            return;
        }
        int packed = menu.getAutoOutputPacked();
        boolean autoOn = AutoOutputConfig.isPackedAutoEnabled(packed);

        if (!expanded) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("tooltip.entropic_research.side_config.tab_title")
                    .withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable(menu.getAutoOutputKind().translationKey())
                    .withStyle(ChatFormatting.GRAY));
            int enabledCount = Integer.bitCount(packed & AutoOutputConfig.ALL_SIDES_MASK);
            lines.add(Component.translatable(
                    autoOn
                            ? "tooltip.entropic_research.side_config.summary_on"
                            : "tooltip.entropic_research.side_config.summary_off",
                    enabledCount
            ).withStyle(autoOn ? ChatFormatting.GREEN : ChatFormatting.RED));
            lines.add(Component.translatable("tooltip.entropic_research.side_config.click_open")
                    .withStyle(ChatFormatting.DARK_GRAY));
            graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
            return;
        }

        // Infobulle de chaque face
        Direction facing = resolveFacing();
        Level level = Minecraft.getInstance().level;
        BlockPos machinePos = menu.getMachinePos();

        for (RelativeSide side : RelativeSide.VALUES) {
            if (inside(mouseX, mouseY, faceX(side), faceY(side), CELL_SIZE, CELL_SIZE)) {
                Direction worldDir = side.toWorldDirection(facing);
                boolean enabled = AutoOutputConfig.isPackedSideEnabled(packed, side);
                List<Component> lines = new ArrayList<>();
                lines.add(Component.translatable(
                        "tooltip.entropic_research.side_config.face_header",
                        Component.translatable(side.translationKey()),
                        Component.translatable(RelativeSide.worldDirectionKey(worldDir))
                ).withStyle(ChatFormatting.WHITE));

                if (enabled) {
                    if (autoOn) {
                        lines.add(Component.translatable("tooltip.entropic_research.side_config.side_output")
                                .withStyle(ChatFormatting.AQUA));
                    } else {
                        lines.add(Component.translatable("tooltip.entropic_research.side_config.side_paused")
                                .withStyle(ChatFormatting.GOLD));
                    }
                } else {
                    lines.add(Component.translatable("tooltip.entropic_research.side_config.side_off")
                            .withStyle(ChatFormatting.GRAY));
                }

                if (level != null && machinePos != null) {
                    BlockState neighbor = level.getBlockState(machinePos.relative(worldDir));
                    if (!neighbor.isAir()) {
                        lines.add(Component.translatable(
                                "tooltip.entropic_research.side_config.neighbor",
                                neighbor.getBlock().getName()
                        ).withStyle(ChatFormatting.YELLOW));
                    }
                }

                lines.add(Component.translatable("tooltip.entropic_research.side_config.click_toggle")
                        .withStyle(ChatFormatting.DARK_GRAY));
                graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
                return;
            }
        }

        int x = getX();
        int y = getY();
        if (inside(mouseX, mouseY, x + AUTO_OFFSET_X, y + AUTO_OFFSET_Y, AUTO_W, AUTO_H)) {
            List<Component> lines = List.of(
                    Component.translatable(
                            autoOn
                                    ? "tooltip.entropic_research.side_config.auto_toggle_on"
                                    : "tooltip.entropic_research.side_config.auto_toggle_off"
                    ).withStyle(autoOn ? ChatFormatting.GREEN : ChatFormatting.RED),
                    Component.translatable(menu.getAutoOutputKind().translationKey())
                            .withStyle(ChatFormatting.GRAY)
            );
            graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
        } else if (inside(mouseX, mouseY, x + ALL_OFFSET_X, y + QUICK_OFFSET_Y, QUICK_W, QUICK_H)) {
            graphics.renderTooltip(
                    font,
                    List.of(Component.translatable("tooltip.entropic_research.side_config.all_tip")),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        } else if (inside(mouseX, mouseY, x + CLEAR_OFFSET_X, y + QUICK_OFFSET_Y, QUICK_W, QUICK_H)) {
            graphics.renderTooltip(
                    font,
                    List.of(Component.translatable("tooltip.entropic_research.side_config.clear_tip")),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!active || !visible || !inside(mouseX, mouseY, getX(), getY(), width, height)) {
            return false;
        }
        if (button != 0 && button != 1) {
            return true;
        }

        if (!expanded) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            setExpanded(true);
            return true;
        }

        int x = getX();
        int y = getY();

        if (inside(mouseX, mouseY, x + CLOSE_OFFSET_X, y + CLOSE_OFFSET_Y, CLOSE_W, CLOSE_H)) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            setExpanded(false);
            return true;
        }

        for (RelativeSide side : RelativeSide.VALUES) {
            if (inside(mouseX, mouseY, faceX(side), faceY(side), CELL_SIZE, CELL_SIZE)) {
                playDownSound(Minecraft.getInstance().getSoundManager());
                sendMenuButton(AutoOutputConfig.sideButtonId(side));
                return true;
            }
        }

        if (inside(mouseX, mouseY, x + AUTO_OFFSET_X, y + AUTO_OFFSET_Y, AUTO_W, AUTO_H)) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            sendMenuButton(AutoOutputConfig.BUTTON_TOGGLE_AUTO);
            return true;
        }

        if (inside(mouseX, mouseY, x + ALL_OFFSET_X, y + QUICK_OFFSET_Y, QUICK_W, QUICK_H)) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            sendMenuButton(AutoOutputConfig.BUTTON_ALL_SIDES);
            return true;
        }

        if (inside(mouseX, mouseY, x + CLEAR_OFFSET_X, y + QUICK_OFFSET_Y, QUICK_W, QUICK_H)) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            sendMenuButton(AutoOutputConfig.BUTTON_CLEAR_SIDES);
            return true;
        }

        // Consomme le clic dans le panneau pour éviter de lâcher un item hors du GUI
        return true;
    }

    private void sendMenuButton(int buttonId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameMode != null) {
            mc.gameMode.handleInventoryButtonClick(screen.getMenu().containerId, buttonId);
        }
    }

    private Direction resolveFacing() {
        Level level = Minecraft.getInstance().level;
        BlockPos pos = menu.getMachinePos();
        if (level != null && pos != null) {
            return IAutoOutputMachine.facingOf(level.getBlockState(pos));
        }
        return Direction.NORTH;
    }

    private int faceX(RelativeSide side) {
        int col = switch (side) {
            case LEFT -> 0;
            case TOP, FRONT, BOTTOM -> 1;
            case RIGHT, BACK -> 2;
        };
        return getX() + GRID_OFFSET_X + col * CELL_STEP;
    }

    private int faceY(RelativeSide side) {
        int row = switch (side) {
            case TOP -> 0;
            case LEFT, FRONT, RIGHT -> 1;
            case BOTTOM, BACK -> 2;
        };
        return getY() + GRID_OFFSET_Y + row * CELL_STEP;
    }

    private static boolean inside(double mx, double my, int rx, int ry, int rw, int rh) {
        return mx >= rx && mx < rx + rw && my >= ry && my < ry + rh;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration) {
        defaultButtonNarrationText(narration);
    }
}
