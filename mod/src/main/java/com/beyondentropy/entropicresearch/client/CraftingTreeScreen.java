package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.compat.ae2.CraftingTreeNodeData;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Interactive top-down crafting tree visualizer for AE2 crafting plans.
 * Supports mouse-drag panning, cursor-centered scroll zooming, "Missing Only" filtering,
 * and rich per-node tooltips without closing the underlying AE2 {@code CraftConfirmMenu}.
 */
public final class CraftingTreeScreen extends Screen {
    private static final int HEADER_HEIGHT = 36;
    private static final int NODE_W = 54;
    private static final int NODE_H = 42;
    private static final int H_GAP = 14;
    private static final int V_GAP = 28;
    private static final float MIN_ZOOM = 0.35F;
    private static final float MAX_ZOOM = 2.0F;

    private static final int COLOR_BG = 0xFF070B14;
    private static final int COLOR_GRID = 0xFF10192A;
    private static final int COLOR_HEADER_BG = 0xEE0B1220;
    private static final int COLOR_HEADER_BORDER = 0xFF1E3A5F;
    private static final int COLOR_CARD_BG = 0xFF111827;
    private static final int COLOR_CARD_HOVER = 0xFF1B2842;

    private static final int COLOR_MISSING = 0xFFE05252;
    private static final int COLOR_CRAFT = 0xFF38BDF8;
    private static final int COLOR_STORED = 0xFF34D399;
    private static final int COLOR_NEUTRAL = 0xFF64748B;

    private final Screen parentScreen;
    private final CraftingTreeNodeData fullRoot;
    private final int totalNodeCount;
    private final long totalToCraft;
    private final long totalMissing;

    private boolean missingOnly;
    private @Nullable LayoutNode layoutRoot;
    private final List<LayoutNode> allLayoutNodes = new ArrayList<>();
    private float treeMinX;
    private float treeMaxX;
    private float treeMinY;
    private float treeMaxY;

    private float panX;
    private float panY;
    private float zoom = 1.0F;
    private boolean initializedView;

    private @Nullable Button missingOnlyButton;

    public CraftingTreeScreen(Screen parentScreen, CraftingTreeNodeData root) {
        super(Component.translatable("screen.entropic_research.crafting_tree.title"));
        this.parentScreen = parentScreen;
        this.fullRoot = root;
        this.totalNodeCount = root.countNodes();
        this.totalToCraft = root.totalToCraftInSubtree();
        this.totalMissing = root.totalMissingInSubtree();
        rebuildLayout();
    }

    @Override
    protected void init() {
        int btnY = 8;
        int btnH = 20;
        int backW = 54;
        int resetW = 74;
        int missingW = 92;

        int backX = this.width - backW - 8;
        int resetX = backX - resetW - 4;
        int missingX = resetX - missingW - 4;

        this.missingOnlyButton = addRenderableWidget(Button.builder(
                        missingOnlyLabel(),
                        btn -> {
                            this.missingOnly = !this.missingOnly;
                            btn.setMessage(missingOnlyLabel());
                            rebuildLayout();
                            resetView();
                        }
                )
                .bounds(missingX, btnY, missingW, btnH)
                .build());

        addRenderableWidget(Button.builder(
                        Component.translatable("screen.entropic_research.crafting_tree.reset_view"),
                        btn -> resetView()
                )
                .bounds(resetX, btnY, resetW, btnH)
                .build());

        addRenderableWidget(Button.builder(
                        Component.translatable("screen.entropic_research.crafting_tree.back"),
                        btn -> onClose()
                )
                .bounds(backX, btnY, backW, btnH)
                .build());

        if (!initializedView) {
            resetView();
            initializedView = true;
        }
    }

    private Component missingOnlyLabel() {
        return Component.translatable(
                missingOnly
                        ? "screen.entropic_research.crafting_tree.missing_only_on"
                        : "screen.entropic_research.crafting_tree.missing_only_off"
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parentScreen);
        }
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Custom crisp dark sci-fi canvas rendered in render() without vanilla blur.
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 1. Dark sci-fi canvas + pan/zoom-aware subtle grid
        guiGraphics.fill(0, 0, this.width, this.height, COLOR_BG);
        drawCanvasGrid(guiGraphics);

        // 2. Tree graph inside clipped viewport below header
        LayoutNode hovered = null;
        if (mouseY >= HEADER_HEIGHT) {
            float worldMouseX = (mouseX - panX) / zoom;
            float worldMouseY = (mouseY - panY) / zoom;
            hovered = findHoveredNode(worldMouseX, worldMouseY);
        }

        guiGraphics.enableScissor(0, HEADER_HEIGHT, this.width, this.height);
        if (layoutRoot != null) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(panX, panY, 0.0F);
            guiGraphics.pose().scale(zoom, zoom, 1.0F);

            drawEdges(guiGraphics, layoutRoot);
            for (LayoutNode node : allLayoutNodes) {
                drawNodeCard(guiGraphics, node, node == hovered);
            }

            guiGraphics.pose().popPose();
        } else {
            Component emptyMsg = Component.translatable("screen.entropic_research.crafting_tree.no_missing")
                    .withStyle(ChatFormatting.GREEN);
            guiGraphics.drawCenteredString(
                    this.font,
                    emptyMsg,
                    this.width / 2,
                    HEADER_HEIGHT + (this.height - HEADER_HEIGHT) / 2 - 4,
                    COLOR_STORED
            );
        }
        guiGraphics.disableScissor();

        // 3. Header bar
        drawHeader(guiGraphics);

        // 4. Widgets (buttons on top of header)
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        // 5. Compact legend & controls bar at bottom-left
        drawLegend(guiGraphics);

        // 6. Hovered node tooltip
        if (hovered != null) {
            guiGraphics.renderComponentTooltip(this.font, buildTooltip(hovered.data), mouseX, mouseY);
        }
    }

    private void drawCanvasGrid(GuiGraphics guiGraphics) {
        float step = Math.max(12.0F, 24.0F * zoom);
        float offsetX = ((panX % step) + step) % step;
        float offsetY = ((panY % step) + step) % step;

        for (float x = offsetX; x < this.width; x += step) {
            int ix = Math.round(x);
            guiGraphics.fill(ix, HEADER_HEIGHT, ix + 1, this.height, COLOR_GRID);
        }
        for (float y = offsetY; y < this.height; y += step) {
            int iy = Math.round(y);
            if (iy >= HEADER_HEIGHT) {
                guiGraphics.fill(0, iy, this.width, iy + 1, COLOR_GRID);
            }
        }
    }

    private void drawHeader(GuiGraphics guiGraphics) {
        guiGraphics.fill(0, 0, this.width, HEADER_HEIGHT, COLOR_HEADER_BG);
        guiGraphics.fill(0, HEADER_HEIGHT - 1, this.width, HEADER_HEIGHT, COLOR_HEADER_BORDER);

        // Root icon
        renderKeyIcon(guiGraphics, fullRoot, 10, 10);

        // Title + target count
        String rootAmountText = formatCount(fullRoot.requested(), fullRoot.isFluid());
        Component titleLine = Component.literal(fullRoot.label() + " ")
                .withStyle(ChatFormatting.WHITE)
                .append(Component.literal("(" + rootAmountText + ")").withStyle(ChatFormatting.AQUA));
        guiGraphics.drawString(this.font, titleLine, 32, 7, 0xFFFFFFFF, true);

        // Summary line
        Component summary;
        if (totalMissing > 0L) {
            summary = Component.translatable(
                    "screen.entropic_research.crafting_tree.summary_missing",
                    totalNodeCount,
                    formatCount(totalToCraft, false),
                    formatCount(totalMissing, false)
            ).withStyle(ChatFormatting.RED);
        } else {
            summary = Component.translatable(
                    "screen.entropic_research.crafting_tree.summary_ok",
                    totalNodeCount,
                    formatCount(totalToCraft, false)
            ).withStyle(ChatFormatting.GRAY);
        }
        guiGraphics.drawString(this.font, summary, 32, 20, 0xFFCBD5E1, false);
    }

    private void drawLegend(GuiGraphics guiGraphics) {
        int barH = 16;
        int y = this.height - barH - 6;
        int x = 8;

        Component controls = Component.translatable("screen.entropic_research.crafting_tree.controls");
        Component legMissing = Component.translatable("screen.entropic_research.crafting_tree.legend_missing");
        Component legCraft = Component.translatable("screen.entropic_research.crafting_tree.legend_craft");
        Component legStored = Component.translatable("screen.entropic_research.crafting_tree.legend_stored");

        int w = 10
                + 8 + font.width(legMissing) + 10
                + 8 + font.width(legCraft) + 10
                + 8 + font.width(legStored) + 14
                + font.width(controls) + 8;

        guiGraphics.fill(x, y, x + w, y + barH, 0xCC0B1220);
        drawOutline(guiGraphics, x, y, w, barH, COLOR_HEADER_BORDER);

        int cx = x + 6;
        int cy = y + 4;
        cx = drawLegendSwatch(guiGraphics, cx, cy, COLOR_MISSING, legMissing) + 8;
        cx = drawLegendSwatch(guiGraphics, cx, cy, COLOR_CRAFT, legCraft) + 8;
        cx = drawLegendSwatch(guiGraphics, cx, cy, COLOR_STORED, legStored) + 12;
        guiGraphics.drawString(this.font, controls, cx, cy, 0xFF94A3B8, false);
    }

    private int drawLegendSwatch(GuiGraphics guiGraphics, int x, int y, int color, Component label) {
        guiGraphics.fill(x, y + 1, x + 6, y + 7, color);
        guiGraphics.drawString(this.font, label, x + 9, y, 0xFFE2E8F0, false);
        return x + 9 + font.width(label);
    }

    private void drawEdges(GuiGraphics guiGraphics, LayoutNode parent) {
        if (parent.children.isEmpty()) {
            return;
        }
        int px = Math.round(parent.x + NODE_W / 2.0F);
        int py = Math.round(parent.y + NODE_H);
        int midY = py + V_GAP / 2;

        // Vertical stem down from parent
        int stemColor = edgeColorFor(parent.data);
        guiGraphics.fill(px, py, px + 1, midY + 1, stemColor);

        int minChildX = Integer.MAX_VALUE;
        int maxChildX = Integer.MIN_VALUE;
        for (LayoutNode child : parent.children) {
            int cx = Math.round(child.x + NODE_W / 2.0F);
            minChildX = Math.min(minChildX, cx);
            maxChildX = Math.max(maxChildX, cx);
        }

        // Horizontal bus spanning all children
        if (minChildX < maxChildX) {
            guiGraphics.fill(minChildX, midY, maxChildX + 1, midY + 1, 0xFF334155);
        }

        // Individual colored horizontal segments + vertical drops to each child
        for (LayoutNode child : parent.children) {
            int cx = Math.round(child.x + NODE_W / 2.0F);
            int cy = Math.round(child.y);
            int cColor = edgeColorFor(child.data);
            int x0 = Math.min(px, cx);
            int x1 = Math.max(px, cx);
            guiGraphics.fill(x0, midY, x1 + 1, midY + 1, cColor);
            guiGraphics.fill(cx, midY, cx + 1, cy, cColor);
            drawEdges(guiGraphics, child);
        }
    }

    private void drawNodeCard(GuiGraphics guiGraphics, LayoutNode layoutNode, boolean hovered) {
        CraftingTreeNodeData node = layoutNode.data;
        int x = Math.round(layoutNode.x);
        int y = Math.round(layoutNode.y);
        int borderColor = borderColorFor(node);

        // Card fill & border
        guiGraphics.fill(x, y, x + NODE_W, y + NODE_H, hovered ? COLOR_CARD_HOVER : COLOR_CARD_BG);
        drawOutline(guiGraphics, x, y, NODE_W, NODE_H, borderColor);
        // Top accent bar (2px)
        guiGraphics.fill(x + 1, y + 1, x + NODE_W - 1, y + 3, borderColor);

        // Item or fluid icon
        int iconX = x + (NODE_W - 16) / 2;
        int iconY = y + 5;
        renderKeyIcon(guiGraphics, node, iconX, iconY);

        // Compact count badge
        String badge = formatCount(node.requested(), node.isFluid());
        int textW = this.font.width(badge);
        int textX = x + (NODE_W - textW) / 2;
        int textY = y + 24;
        guiGraphics.drawString(this.font, badge, textX, textY, 0xFFF1F5F9, false);

        // Mini proportional status strip along bottom
        drawStatusStrip(guiGraphics, x + 3, y + NODE_H - 5, NODE_W - 6, 3, node);

        // Truncated indicator
        if (node.truncated()) {
            guiGraphics.drawString(this.font, "...", x + NODE_W - 10, y + 4, 0xFFFACC15, false);
        }
    }

    private void drawStatusStrip(
            GuiGraphics guiGraphics,
            int x,
            int y,
            int width,
            int height,
            CraftingTreeNodeData node
    ) {
        guiGraphics.fill(x, y, x + width, y + height, 0xFF1E293B);
        long stored = Math.max(0L, node.fromStorage());
        long craft = Math.max(0L, node.toCraft());
        long miss = Math.max(0L, node.missing());
        long total = stored + craft + miss;
        if (total <= 0L) {
            return;
        }

        int storedW = stored > 0L ? Math.max(1, (int) Math.round((double) width * stored / total)) : 0;
        int craftW = craft > 0L ? Math.max(1, (int) Math.round((double) width * craft / total)) : 0;
        int missW = miss > 0L ? Math.max(1, width - storedW - craftW) : 0;

        // Clamp combined width to strip width
        int overflow = (storedW + craftW + missW) - width;
        if (overflow > 0) {
            if (storedW >= craftW && storedW >= missW) {
                storedW = Math.max(0, storedW - overflow);
            } else if (craftW >= missW) {
                craftW = Math.max(0, craftW - overflow);
            } else {
                missW = Math.max(0, missW - overflow);
            }
        }

        int cx = x;
        if (storedW > 0) {
            guiGraphics.fill(cx, y, cx + storedW, y + height, COLOR_STORED);
            cx += storedW;
        }
        if (craftW > 0) {
            guiGraphics.fill(cx, y, cx + craftW, y + height, COLOR_CRAFT);
            cx += craftW;
        }
        if (missW > 0) {
            guiGraphics.fill(cx, y, Math.min(x + width, cx + missW), y + height, COLOR_MISSING);
        }
    }

    private void renderKeyIcon(GuiGraphics guiGraphics, CraftingTreeNodeData node, int x, int y) {
        ResourceLocation id = node.keyId();
        if (node.isFluid()) {
            Optional<Fluid> fluidOpt = BuiltInRegistries.FLUID.getOptional(id);
            if (fluidOpt.isPresent()) {
                Fluid fluid = fluidOpt.get();
                Item bucket = fluid.getBucket();
                if (bucket != Items.AIR) {
                    guiGraphics.renderItem(new ItemStack(bucket), x, y);
                    return;
                }
                int tint = 0xFF38BDF8;
                try {
                    int extTint = IClientFluidTypeExtensions.of(fluid).getTintColor();
                    if ((extTint & 0x00FFFFFF) != 0) {
                        tint = 0xFF000000 | (extTint & 0x00FFFFFF);
                    }
                } catch (Throwable ignored) {
                }
                guiGraphics.fill(x + 2, y + 2, x + 14, y + 14, tint);
                drawOutline(guiGraphics, x + 2, y + 2, 12, 12, 0xFFE2E8F0);
                return;
            }
            guiGraphics.renderItem(new ItemStack(Items.WATER_BUCKET), x, y);
            return;
        }

        Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(Items.BARRIER);
        if (item == Items.AIR) {
            item = Items.BARRIER;
        }
        guiGraphics.renderItem(new ItemStack(item), x, y);
    }

    private List<Component> buildTooltip(CraftingTreeNodeData node) {
        List<Component> lines = new ArrayList<>();
        if (node.isFluid()) {
            lines.add(Component.literal(node.label())
                    .withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD)
                    .append(Component.literal(" ")
                            .append(Component.translatable("screen.entropic_research.crafting_tree.fluid_tag")
                                    .withStyle(ChatFormatting.AQUA))));
        } else {
            lines.add(Component.literal(node.label()).withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD));
        }

        lines.add(Component.translatable(
                "screen.entropic_research.crafting_tree.tooltip_requested",
                formatExact(node.requested(), node.isFluid())
        ).withStyle(ChatFormatting.GRAY));

        if (node.fromStorage() > 0L) {
            lines.add(Component.translatable(
                    "screen.entropic_research.crafting_tree.tooltip_stored",
                    formatExact(node.fromStorage(), node.isFluid())
            ).withStyle(ChatFormatting.GREEN));
        }
        if (node.toCraft() > 0L) {
            lines.add(Component.translatable(
                    "screen.entropic_research.crafting_tree.tooltip_to_craft",
                    formatExact(node.toCraft(), node.isFluid())
            ).withStyle(ChatFormatting.AQUA));
        }
        if (node.missing() > 0L) {
            lines.add(Component.translatable(
                    "screen.entropic_research.crafting_tree.tooltip_missing",
                    formatExact(node.missing(), node.isFluid())
            ).withStyle(ChatFormatting.RED));
        }
        if (node.truncated()) {
            lines.add(Component.translatable("screen.entropic_research.crafting_tree.tooltip_truncated")
                    .withStyle(ChatFormatting.YELLOW));
        }
        return lines;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            panX += (float) dragX;
            panY += (float) dragY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0D) {
            float oldZoom = zoom;
            float factor = scrollY > 0.0D ? 1.12F : 1.0F / 1.12F;
            float newZoom = Mth.clamp(oldZoom * factor, MIN_ZOOM, MAX_ZOOM);
            if (newZoom != oldZoom) {
                float worldX = ((float) mouseX - panX) / oldZoom;
                float worldY = ((float) mouseY - panY) / oldZoom;
                zoom = newZoom;
                panX = (float) mouseX - worldX * newZoom;
                panY = (float) mouseY - worldY * newZoom;
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_R) {
            resetView();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_M && missingOnlyButton != null) {
            this.missingOnly = !this.missingOnly;
            this.missingOnlyButton.setMessage(missingOnlyLabel());
            rebuildLayout();
            resetView();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void rebuildLayout() {
        allLayoutNodes.clear();
        CraftingTreeNodeData effectiveRoot = missingOnly ? filterMissing(fullRoot) : fullRoot;
        if (effectiveRoot == null) {
            layoutRoot = null;
            treeMinX = 0.0F;
            treeMaxX = NODE_W;
            treeMinY = 0.0F;
            treeMaxY = NODE_H;
            return;
        }

        layoutRoot = measureSubtree(effectiveRoot);
        treeMinX = Float.MAX_VALUE;
        treeMaxX = -Float.MAX_VALUE;
        treeMinY = Float.MAX_VALUE;
        treeMaxY = -Float.MAX_VALUE;
        assignPositions(layoutRoot, 0.0F, 0);
    }

    private @Nullable CraftingTreeNodeData filterMissing(CraftingTreeNodeData node) {
        if (!node.hasMissingInSubtree()) {
            return null;
        }
        List<CraftingTreeNodeData> filteredChildren = new ArrayList<>();
        for (CraftingTreeNodeData child : node.children()) {
            CraftingTreeNodeData fc = filterMissing(child);
            if (fc != null) {
                filteredChildren.add(fc);
            }
        }
        return new CraftingTreeNodeData(
                node.keyId(),
                node.isFluid(),
                node.label(),
                node.requested(),
                node.fromStorage(),
                node.toCraft(),
                node.missing(),
                filteredChildren,
                node.truncated()
        );
    }

    private LayoutNode measureSubtree(CraftingTreeNodeData data) {
        List<LayoutNode> childLayouts = new ArrayList<>(data.children().size());
        float childrenTotalW = 0.0F;
        for (int i = 0; i < data.children().size(); i++) {
            LayoutNode child = measureSubtree(data.children().get(i));
            childLayouts.add(child);
            if (i > 0) {
                childrenTotalW += H_GAP;
            }
            childrenTotalW += child.subtreeWidth;
        }
        float subtreeW = Math.max(NODE_W, childrenTotalW);
        return new LayoutNode(data, childLayouts, subtreeW);
    }

    private void assignPositions(LayoutNode node, float leftX, int depth) {
        node.x = leftX + (node.subtreeWidth - NODE_W) / 2.0F;
        node.y = depth * (NODE_H + V_GAP);
        allLayoutNodes.add(node);

        treeMinX = Math.min(treeMinX, node.x);
        treeMaxX = Math.max(treeMaxX, node.x + NODE_W);
        treeMinY = Math.min(treeMinY, node.y);
        treeMaxY = Math.max(treeMaxY, node.y + NODE_H);

        float childX = leftX;
        float childrenSpan = 0.0F;
        for (int i = 0; i < node.children.size(); i++) {
            if (i > 0) {
                childrenSpan += H_GAP;
            }
            childrenSpan += node.children.get(i).subtreeWidth;
        }
        if (childrenSpan < node.subtreeWidth) {
            childX += (node.subtreeWidth - childrenSpan) / 2.0F;
        }

        for (LayoutNode child : node.children) {
            assignPositions(child, childX, depth + 1);
            childX += child.subtreeWidth + H_GAP;
        }
    }

    private void resetView() {
        float viewW = Math.max(100.0F, this.width - 32.0F);
        float viewH = Math.max(100.0F, this.height - HEADER_HEIGHT - 44.0F);
        float treeW = Math.max(NODE_W, treeMaxX - treeMinX);
        float treeH = Math.max(NODE_H, treeMaxY - treeMinY);

        float fitZoom = Math.min(viewW / treeW, viewH / treeH);
        this.zoom = Mth.clamp(Math.min(1.15F, fitZoom), MIN_ZOOM, MAX_ZOOM);

        float treeCenterX = (treeMinX + treeMaxX) / 2.0F;
        this.panX = this.width / 2.0F - treeCenterX * this.zoom;
        this.panY = HEADER_HEIGHT + 18.0F - treeMinY * this.zoom;
    }

    private @Nullable LayoutNode findHoveredNode(float worldX, float worldY) {
        for (int i = allLayoutNodes.size() - 1; i >= 0; i--) {
            LayoutNode n = allLayoutNodes.get(i);
            if (worldX >= n.x && worldX <= n.x + NODE_W
                    && worldY >= n.y && worldY <= n.y + NODE_H) {
                return n;
            }
        }
        return null;
    }

    private static int borderColorFor(CraftingTreeNodeData node) {
        if (node.missing() > 0L) {
            return COLOR_MISSING;
        }
        if (node.toCraft() > 0L) {
            return COLOR_CRAFT;
        }
        if (node.fromStorage() > 0L) {
            return COLOR_STORED;
        }
        return COLOR_NEUTRAL;
    }

    private static int edgeColorFor(CraftingTreeNodeData node) {
        if (node.hasMissingInSubtree()) {
            return 0xFF993838;
        }
        if (node.toCraft() > 0L) {
            return 0xFF1F7EA8;
        }
        return 0xFF237D5F;
    }

    private static void drawOutline(GuiGraphics guiGraphics, int x, int y, int w, int h, int color) {
        guiGraphics.fill(x, y, x + w, y + 1, color);
        guiGraphics.fill(x, y + h - 1, x + w, y + h, color);
        guiGraphics.fill(x, y, x + 1, y + h, color);
        guiGraphics.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static String formatCount(long amount, boolean isFluid) {
        if (isFluid) {
            if (amount < 1_000L) {
                return amount + "mB";
            }
            double buckets = amount / 1_000.0D;
            if (buckets < 1_000.0D) {
                return trimOneDecimal(buckets) + "B";
            }
            if (buckets < 1_000_000.0D) {
                return trimOneDecimal(buckets / 1_000.0D) + "kB";
            }
            return trimOneDecimal(buckets / 1_000_000.0D) + "MB";
        }
        if (amount < 1_000L) {
            return "x" + amount;
        }
        if (amount < 1_000_000L) {
            return trimOneDecimal(amount / 1_000.0D) + "k";
        }
        if (amount < 1_000_000_000L) {
            return trimOneDecimal(amount / 1_000_000.0D) + "M";
        }
        return trimOneDecimal(amount / 1_000_000_000.0D) + "G";
    }

    private static String trimOneDecimal(double value) {
        String s = String.format(Locale.ROOT, "%.1f", value);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    private static String formatExact(long amount, boolean isFluid) {
        String formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount);
        return isFluid ? formatted + " mB" : formatted;
    }

    private static final class LayoutNode {
        final CraftingTreeNodeData data;
        final List<LayoutNode> children;
        final float subtreeWidth;
        float x;
        float y;

        LayoutNode(CraftingTreeNodeData data, List<LayoutNode> children, float subtreeWidth) {
            this.data = data;
            this.children = children;
            this.subtreeWidth = subtreeWidth;
        }
    }
}
