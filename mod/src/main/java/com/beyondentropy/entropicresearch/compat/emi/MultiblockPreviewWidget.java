package com.beyondentropy.entropicresearch.compat.emi;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * Widget EMI interactif affichant une preview 3D complète d'un multiblock :
 * - Rotation libre à la souris (clic gauche + glisser) ou rotation automatique douce
 * - Découpe couche par couche (Y = 1..H) ou vue complète ("All")
 * - Auto-centrage et auto-échelle adaptés à n'importe quelle taille (3x3x3, 3x5x3, 5x4x5, etc.)
 */
public final class MultiblockPreviewWidget extends Widget {
    private static final float DEFAULT_YAW = -32.0F;
    private static final float DEFAULT_PITCH = 26.0F;
    private static final float AUTO_SPIN_DEG_PER_SEC = 22.0F;

    private final MultiblockPreviewSpec spec;
    private final int viewX;
    private final int viewY;
    private final int viewW;
    private final int viewH;
    private final int ctrlX;
    private final Bounds bounds;

    private final Bounds btnPrevLayer;
    private final Bounds btnNextLayer;
    private final Bounds btnAllLayers;
    private final Bounds btnSpin;
    private final Bounds btnReset;
    private final Bounds btnHelp;

    private float yaw = DEFAULT_YAW;
    private float pitch = DEFAULT_PITCH;
    private int activeLayer = -1; // -1 = toutes les couches
    private boolean autoRotate = true;
    private boolean dragging = false;
    private int lastMouseX = 0;
    private int lastMouseY = 0;
    private long lastFrameMs = 0L;

    public MultiblockPreviewWidget(MultiblockPreviewSpec spec, int viewX, int viewY, int viewW, int viewH) {
        this.spec = spec;
        this.viewX = viewX;
        this.viewY = viewY;
        this.viewW = viewW;
        this.viewH = viewH;
        this.ctrlX = viewX + viewW + 4;
        this.bounds = new Bounds(viewX, viewY, viewW + 4 + 54, viewH);

        this.btnPrevLayer = new Bounds(ctrlX, viewY + 26, 25, 15);
        this.btnNextLayer = new Bounds(ctrlX + 29, viewY + 26, 25, 15);
        this.btnAllLayers = new Bounds(ctrlX, viewY + 45, 54, 15);
        this.btnSpin = new Bounds(ctrlX, viewY + 64, 25, 15);
        this.btnReset = new Bounds(ctrlX + 29, viewY + 64, 25, 15);
        this.btnHelp = new Bounds(ctrlX, viewY + 84, 54, 15);
    }

    @Override
    public Bounds getBounds() {
        return bounds;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        updateCamera(mouseX, mouseY);

        // 1. Fond blueprint du viewport 3D
        graphics.fill(viewX, viewY, viewX + viewW, viewY + viewH, 0xFF141B24);
        graphics.renderOutline(viewX, viewY, viewW, viewH, 0xFF334155);

        // Grille technique discrète au fond
        for (int gx = viewX + 12; gx < viewX + viewW - 2; gx += 12) {
            graphics.fill(gx, viewY + 1, gx + 1, viewY + viewH - 1, 0x16FFFFFF);
        }
        for (int gy = viewY + 12; gy < viewY + viewH - 2; gy += 12) {
            graphics.fill(viewX + 1, gy, viewX + viewW - 1, gy + 1, 0x16FFFFFF);
        }

        // 2. Rendu 3D du multiblock
        renderMultiblock3D(graphics);

        // 3. Petit texte discret en bas du viewport
        Font font = Minecraft.getInstance().font;
        String sizeText = spec.width() + "x" + spec.height() + "x" + spec.depth();
        graphics.drawString(font, sizeText, viewX + 4, viewY + viewH - 10, 0xFF94A3B8, false);

        // 4. Panneau de contrôle à droite
        Component layerLabel = (activeLayer < 0)
                ? Component.translatable("emi.entropic_research.multiblock.all_layers")
                : Component.translatable("emi.entropic_research.multiblock.layer", activeLayer + 1, spec.height());
        int labelW = font.width(layerLabel);
        graphics.drawString(font, layerLabel, ctrlX + Math.max(0, (54 - labelW) / 2), viewY + 8, 0xFF1E293B, false);

        drawButton(graphics, font, btnPrevLayer, "-", mouseX, mouseY, false);
        drawButton(graphics, font, btnNextLayer, "+", mouseX, mouseY, false);
        drawButton(graphics, font, btnAllLayers, Component.translatable("emi.entropic_research.multiblock.all_btn").getString(),
                mouseX, mouseY, activeLayer < 0);
        drawButton(graphics, font, btnSpin, autoRotate ? "||" : ">", mouseX, mouseY, autoRotate);
        drawButton(graphics, font, btnReset, "R", mouseX, mouseY, false);
        drawButton(graphics, font, btnHelp, "? " + Component.translatable("emi.entropic_research.multiblock.help_btn").getString(),
                mouseX, mouseY, false);
    }

    private void updateCamera(int mouseX, int mouseY) {
        long now = System.currentTimeMillis();
        float dtSec = (lastFrameMs == 0L) ? 0.0F : Math.min(0.1F, (now - lastFrameMs) / 1000.0F);
        lastFrameMs = now;

        if (dragging) {
            long window = Minecraft.getInstance().getWindow().getWindow();
            if (GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) {
                dragging = false;
            } else {
                int dx = mouseX - lastMouseX;
                int dy = mouseY - lastMouseY;
                yaw = (yaw + dx * 1.15F) % 360.0F;
                pitch = Mth.clamp(pitch + dy * 1.0F, -70.0F, 80.0F);
                lastMouseX = mouseX;
                lastMouseY = mouseY;
            }
        } else if (autoRotate && dtSec > 0.0F) {
            yaw = (yaw + AUTO_SPIN_DEG_PER_SEC * dtSec) % 360.0F;
        }
    }

    private void renderMultiblock3D(GuiGraphics graphics) {
        graphics.flush();

        PoseStack pose = graphics.pose();
        Matrix4f currentMat = pose.last().pose();
        Vector3f minPt = currentMat.transformPosition(viewX + 1.0F, viewY + 1.0F, 0.0F, new Vector3f());
        Vector3f maxPt = currentMat.transformPosition(viewX + viewW - 1.0F, viewY + viewH - 1.0F, 0.0F, new Vector3f());
        graphics.enableScissor(
                Math.round(Math.min(minPt.x, maxPt.x)),
                Math.round(Math.min(minPt.y, maxPt.y)),
                Math.round(Math.max(minPt.x, maxPt.x)),
                Math.round(Math.max(minPt.y, maxPt.y))
        );

        pose.pushPose();
        pose.translate(viewX + viewW * 0.5F, viewY + viewH * 0.48F, 150.0F);

        int w = spec.width();
        int h = spec.height();
        int d = spec.depth();
        float effectiveH = (activeLayer >= 0) ? 1.5F : h;
        float diagonal = (float) Math.sqrt(w * w + effectiveH * effectiveH + d * d);
        float scale = (Math.min(viewW, viewH) * 0.78F) / Math.max(diagonal, 2.5F);

        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));

        RenderSystem.enableDepthTest();
        Lighting.setupFor3DItems();

        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        var bufferSource = graphics.bufferSource();

        // Passe 1 : blocs opaques
        renderBlockPass(pose, dispatcher, bufferSource, true);
        // Passe 2 : blocs transparents / vitres (Cleanroom Glass)
        renderBlockPass(pose, dispatcher, bufferSource, false);

        graphics.flush();
        pose.popPose();
        graphics.disableScissor();
    }

    private void renderBlockPass(
            PoseStack pose,
            BlockRenderDispatcher dispatcher,
            net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource,
            boolean opaquePass
    ) {
        int w = spec.width();
        int h = spec.height();
        int d = spec.depth();
        boolean fullOverview = activeLayer < 0;
        List<MultiblockPreviewSpec.BlockEntry> source = fullOverview ? spec.overviewBlocks() : spec.blocks();
        float blockScale = fullOverview ? spec.overviewBlockScale() : 1.0F;

        for (MultiblockPreviewSpec.BlockEntry entry : source) {
            if (!fullOverview && entry.y() != activeLayer) {
                continue;
            }
            boolean isOpaque = entry.state().canOcclude();
            if (isOpaque != opaquePass) {
                continue;
            }

            float bx = entry.x() - w * 0.5F;
            float by = fullOverview ? (entry.y() - h * 0.5F) : -0.5F;
            // z = 0 est la face avant (+Z vers la caméra), z = d - 1 est l'arrière (-Z)
            float bz = (d - 1 - entry.z()) - d * 0.5F;

            pose.pushPose();
            pose.translate(bx, by, bz);
            if (blockScale != 1.0F) {
                pose.scale(blockScale, blockScale, blockScale);
            }
            dispatcher.renderSingleBlock(
                    entry.state(),
                    pose,
                    bufferSource,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY
            );
            pose.popPose();
        }
    }

    private void drawButton(
            GuiGraphics graphics,
            Font font,
            Bounds b,
            String label,
            int mouseX,
            int mouseY,
            boolean active
    ) {
        boolean hovered = b.contains(mouseX, mouseY);
        int bg;
        int border;
        if (active) {
            bg = hovered ? 0xFF0E7490 : 0xFF155E75;
            border = 0xFF22D3EE;
        } else {
            bg = hovered ? 0xFF475569 : 0xFF334155;
            border = hovered ? 0xFF94A3B8 : 0xFF1E293B;
        }
        graphics.fill(b.x(), b.y(), b.right(), b.bottom(), bg);
        graphics.renderOutline(b.x(), b.y(), b.width(), b.height(), border);
        int tw = font.width(label);
        graphics.drawString(font, label, b.x() + (b.width() - tw) / 2, b.y() + (b.height() - 7) / 2, 0xFFF8FAFC, false);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) {
            return false;
        }

        if (mouseX >= viewX && mouseX < viewX + viewW && mouseY >= viewY && mouseY < viewY + viewH) {
            dragging = true;
            autoRotate = false;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }

        int step = (spec.height() > 16 && Screen.hasShiftDown()) ? 5 : 1;

        if (btnPrevLayer.contains(mouseX, mouseY)) {
            if (activeLayer < 0) {
                activeLayer = spec.height() - 1;
            } else if (activeLayer - step < 0) {
                activeLayer = (activeLayer == 0) ? -1 : 0;
            } else {
                activeLayer -= step;
            }
            playClick();
            return true;
        }

        if (btnNextLayer.contains(mouseX, mouseY)) {
            if (activeLayer < 0) {
                activeLayer = 0;
            } else if (activeLayer + step >= spec.height()) {
                activeLayer = (activeLayer == spec.height() - 1) ? -1 : spec.height() - 1;
            } else {
                activeLayer += step;
            }
            playClick();
            return true;
        }

        if (btnAllLayers.contains(mouseX, mouseY)) {
            activeLayer = -1;
            playClick();
            return true;
        }

        if (btnSpin.contains(mouseX, mouseY)) {
            autoRotate = !autoRotate;
            playClick();
            return true;
        }

        if (btnReset.contains(mouseX, mouseY)) {
            yaw = DEFAULT_YAW;
            pitch = DEFAULT_PITCH;
            activeLayer = -1;
            autoRotate = true;
            playClick();
            return true;
        }

        return false;
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
        if (btnPrevLayer.contains(mouseX, mouseY)) {
            return tip("emi.entropic_research.multiblock.tip.prev_layer");
        }
        if (btnNextLayer.contains(mouseX, mouseY)) {
            return tip("emi.entropic_research.multiblock.tip.next_layer");
        }
        if (btnAllLayers.contains(mouseX, mouseY)) {
            return tip("emi.entropic_research.multiblock.tip.all_layers");
        }
        if (btnSpin.contains(mouseX, mouseY)) {
            return tip("emi.entropic_research.multiblock.tip.spin");
        }
        if (btnReset.contains(mouseX, mouseY)) {
            return tip("emi.entropic_research.multiblock.tip.reset");
        }
        if (btnHelp.contains(mouseX, mouseY)) {
            Font font = Minecraft.getInstance().font;
            java.util.List<ClientTooltipComponent> lines = new java.util.ArrayList<>();
            for (Component c : List.of(
                    Component.translatable("emi.entropic_research.multiblock.tip.drag"),
                    Component.translatable(spec.noteKey()),
                    Component.translatable("emi.entropic_research.multiblock.tip.particles")
            )) {
                for (var seq : font.split(c, 190)) {
                    lines.add(ClientTooltipComponent.create(seq));
                }
            }
            return lines;
        }
        return List.of();
    }

    private static List<ClientTooltipComponent> tip(String key) {
        return List.of(ClientTooltipComponent.create(Component.translatable(key).getVisualOrderText()));
    }

    private static void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
