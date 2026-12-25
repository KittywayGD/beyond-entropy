package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Boîte à outils 3D partagée pour tous les renderers de multiblocks d'Entropic Research.
 * Utilise uniquement les primitives VertexConsumer 1.21.1 (RenderType.lightning() / ItemRenderer),
 * 100 % compatible Vanilla, Sodium/Embeddium et Iris.
 */
public final class MultiblockRenderHelper {
    private static final float[][] CUBE_CORNERS = {
            {-1, -1, -1}, { 1, -1, -1}, { 1,  1, -1}, {-1,  1, -1},
            {-1, -1,  1}, { 1, -1,  1}, { 1,  1,  1}, {-1,  1,  1}
    };
    private static final int[][] CUBE_EDGES = {
            {0, 1}, {1, 2}, {2, 3}, {3, 0},
            {4, 5}, {5, 6}, {6, 7}, {7, 4},
            {0, 4}, {1, 5}, {2, 6}, {3, 7}
    };

    private MultiblockRenderHelper() {}

    public static void renderGlowSphere(
            PoseStack poseStack, VertexConsumer vc,
            float radius, int stacks, int slices,
            float r, float g, float b, float a
    ) {
        if (a <= 0.005f || radius <= 0.001f) return;
        if (ERConfig.lightweightRenderMode()) {
            stacks = Math.max(4, stacks / 2);
            slices = Math.max(8, slices / 2);
        }
        Matrix4f mat = poseStack.last().pose();
        for (int i = 0; i < stacks; i++) {
            float phi0 = (float) (Math.PI * i / stacks - Math.PI * 0.5);
            float phi1 = (float) (Math.PI * (i + 1) / stacks - Math.PI * 0.5);
            float y0 = radius * Mth.sin(phi0);
            float y1 = radius * Mth.sin(phi1);
            float r0 = radius * Mth.cos(phi0);
            float r1 = radius * Mth.cos(phi1);
            for (int j = 0; j < slices; j++) {
                float th0 = (float) (2.0 * Math.PI * j / slices);
                float th1 = (float) (2.0 * Math.PI * (j + 1) / slices);
                float c0 = Mth.cos(th0), s0 = Mth.sin(th0);
                float c1 = Mth.cos(th1), s1 = Mth.sin(th1);
                addColorQuad(vc, mat,
                        r0 * c0, y0, r0 * s0,
                        r0 * c1, y0, r0 * s1,
                        r1 * c1, y1, r1 * s1,
                        r1 * c0, y1, r1 * s0,
                        r, g, b, a);
            }
        }
    }

    public static void renderFlatRing(
            PoseStack poseStack, VertexConsumer vc,
            float innerR, float outerR, int segments,
            float waveTime, float waveAmp,
            float ir, float ig, float ib, float ia,
            float or, float og, float ob, float oa
    ) {
        if (ERConfig.lightweightRenderMode()) {
            segments = Math.max(12, segments / 2);
        }
        Matrix4f mat = poseStack.last().pose();
        for (int i = 0; i < segments; i++) {
            float th0 = (float) (2.0 * Math.PI * i / segments);
            float th1 = (float) (2.0 * Math.PI * (i + 1) / segments);
            float c0 = Mth.cos(th0), s0 = Mth.sin(th0);
            float c1 = Mth.cos(th1), s1 = Mth.sin(th1);
            float w0 = waveAmp == 0.0f ? 0.0f : waveAmp * Mth.sin(th0 * 3.0f + waveTime * 0.16f);
            float w1 = waveAmp == 0.0f ? 0.0f : waveAmp * Mth.sin(th1 * 3.0f + waveTime * 0.16f);

            vc.addVertex(mat, innerR * c0, w0 * 0.3f, innerR * s0).setColor(ir, ig, ib, ia);
            vc.addVertex(mat, innerR * c1, w1 * 0.3f, innerR * s1).setColor(ir, ig, ib, ia);
            vc.addVertex(mat, outerR * c1, w1, outerR * s1).setColor(or, og, ob, oa);
            vc.addVertex(mat, outerR * c0, w0, outerR * s0).setColor(or, og, ob, oa);

            vc.addVertex(mat, outerR * c0, w0, outerR * s0).setColor(or, og, ob, oa);
            vc.addVertex(mat, outerR * c1, w1, outerR * s1).setColor(or, og, ob, oa);
            vc.addVertex(mat, innerR * c1, w1 * 0.3f, innerR * s1).setColor(ir, ig, ib, ia);
            vc.addVertex(mat, innerR * c0, w0 * 0.3f, innerR * s0).setColor(ir, ig, ib, ia);
        }
    }

    public static void renderGyroRing(
            PoseStack poseStack, VertexConsumer vc,
            float radius, float halfThick, int segments,
            float tiltX, float tiltY, float tiltZ, float spinDeg,
            float r, float g, float b, float a,
            boolean withNodes
    ) {
        if (a <= 0.005f) return;
        if (ERConfig.lightweightRenderMode()) {
            segments = Math.max(12, segments / 2);
            withNodes = false;
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(tiltX));
        poseStack.mulPose(Axis.YP.rotationDegrees(tiltY));
        poseStack.mulPose(Axis.ZP.rotationDegrees(tiltZ));
        poseStack.mulPose(Axis.YP.rotationDegrees(spinDeg));

        Matrix4f mat = poseStack.last().pose();
        float rIn = radius - halfThick;
        float rOut = radius + halfThick;

        for (int i = 0; i < segments; i++) {
            float th0 = (float) (2.0 * Math.PI * i / segments);
            float th1 = (float) (2.0 * Math.PI * (i + 1) / segments);
            float c0 = Mth.cos(th0), s0 = Mth.sin(th0);
            float c1 = Mth.cos(th1), s1 = Mth.sin(th1);
            float sa = a * ((i % 4 == 0) ? 1.0f : 0.72f);

            addColorQuad(vc, mat,
                    rIn * c0, halfThick, rIn * s0,
                    rIn * c1, halfThick, rIn * s1,
                    rOut * c1, halfThick, rOut * s1,
                    rOut * c0, halfThick, rOut * s0,
                    r, g, b, sa);
            addColorQuad(vc, mat,
                    rOut * c0, -halfThick, rOut * s0,
                    rOut * c1, -halfThick, rOut * s1,
                    rIn * c1, -halfThick, rIn * s1,
                    rIn * c0, -halfThick, rIn * s0,
                    r, g, b, sa);
            addColorQuad(vc, mat,
                    rOut * c0, -halfThick, rOut * s0,
                    rOut * c0, halfThick, rOut * s0,
                    rOut * c1, halfThick, rOut * s1,
                    rOut * c1, -halfThick, rOut * s1,
                    r, g, b, sa);
            addColorQuad(vc, mat,
                    rIn * c1, -halfThick, rIn * s1,
                    rIn * c1, halfThick, rIn * s1,
                    rIn * c0, halfThick, rIn * s0,
                    rIn * c0, -halfThick, rIn * s0,
                    r, g, b, sa);
        }

        if (withNodes) {
            for (int k = 0; k < 4; k++) {
                float th = (float) (Math.PI * 0.5 * k);
                poseStack.pushPose();
                poseStack.translate(radius * Mth.cos(th), 0.0f, radius * Mth.sin(th));
                renderGlowSphere(poseStack, vc, halfThick * 1.85f, 4, 8, 1.0f, 0.96f, 0.80f, Math.min(1.0f, a * 1.25f));
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }

    public static void renderEnergyBeam(
            PoseStack poseStack, VertexConsumer vc,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float halfWidth,
            float r, float g, float b, float a
    ) {
        if (a <= 0.005f || halfWidth <= 0.001f) return;
        Vector3f dir = new Vector3f(x1 - x0, y1 - y0, z1 - z0);
        if (dir.lengthSquared() < 1e-6f) return;
        dir.normalize();

        Vector3f up = Math.abs(dir.y) < 0.95f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0);
        Vector3f p1 = new Vector3f(dir).cross(up).normalize().mul(halfWidth);
        Vector3f p2 = new Vector3f(dir).cross(p1).normalize().mul(halfWidth);

        Matrix4f mat = poseStack.last().pose();
        addDoubleSidedQuad(vc, mat,
                x0 - p1.x, y0 - p1.y, z0 - p1.z,
                x0 + p1.x, y0 + p1.y, z0 + p1.z,
                x1 + p1.x, y1 + p1.y, z1 + p1.z,
                x1 - p1.x, y1 - p1.y, z1 - p1.z,
                r, g, b, a);
        addDoubleSidedQuad(vc, mat,
                x0 - p2.x, y0 - p2.y, z0 - p2.z,
                x0 + p2.x, y0 + p2.y, z0 + p2.z,
                x1 + p2.x, y1 + p2.y, z1 + p2.z,
                x1 - p2.x, y1 - p2.y, z1 - p2.z,
                r, g, b, a);
    }

    public static void renderWireframeCube(
            PoseStack poseStack, VertexConsumer vc,
            float halfSize, float edgeHalfWidth,
            float r, float g, float b, float a
    ) {
        if (a <= 0.005f) return;
        for (int[] edge : CUBE_EDGES) {
            float[] c0 = CUBE_CORNERS[edge[0]];
            float[] c1 = CUBE_CORNERS[edge[1]];
            renderEnergyBeam(poseStack, vc,
                    c0[0] * halfSize, c0[1] * halfSize, c0[2] * halfSize,
                    c1[0] * halfSize, c1[1] * halfSize, c1[2] * halfSize,
                    edgeHalfWidth, r, g, b, a);
        }
    }

    /**
     * Double hélice ascendante (brins ADN / plasma hélicoïdal) avec barreaux lumineux optionnels.
     */
    public static void renderDoubleHelix(
            PoseStack poseStack, VertexConsumer vc,
            float radius, float height, float turns, int steps, float phaseRad,
            float strandWidth, boolean withRungs,
            float r1, float g1, float b1,
            float r2, float g2, float b2,
            float alpha
    ) {
        if (alpha <= 0.005f) return;
        float halfH = height * 0.5f;
        for (int i = 0; i < steps; i++) {
            float t0 = i / (float) steps;
            float t1 = (i + 1) / (float) steps;
            float y0 = -halfH + t0 * height;
            float y1 = -halfH + t1 * height;
            float a0 = phaseRad + t0 * turns * (float) (Math.PI * 2.0);
            float a1 = phaseRad + t1 * turns * (float) (Math.PI * 2.0);

            float x0A = Mth.cos(a0) * radius, z0A = Mth.sin(a0) * radius;
            float x1A = Mth.cos(a1) * radius, z1A = Mth.sin(a1) * radius;
            renderEnergyBeam(poseStack, vc, x0A, y0, z0A, x1A, y1, z1A, strandWidth, r1, g1, b1, alpha);

            float x0B = -x0A, z0B = -z0A;
            float x1B = -x1A, z1B = -z1A;
            renderEnergyBeam(poseStack, vc, x0B, y0, z0B, x1B, y1, z1B, strandWidth, r2, g2, b2, alpha);

            if (withRungs && (i % 3 == 0)) {
                renderEnergyBeam(poseStack, vc, x0A, y0, z0A, x0B, y0, z0B,
                        strandWidth * 0.55f,
                        (r1 + r2) * 0.5f, (g1 + g2) * 0.5f, (b1 + b2) * 0.5f, alpha * 0.55f);
            }
        }
    }

    public static void renderOrbitingItems(
            AbstractMultiblockControllerBlockEntity be,
            ItemRenderer itemRenderer,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            VertexConsumer glow,
            float spin,
            float time,
            float intensity,
            float baseRadius,
            float innerRadius,
            float bobAmp,
            float scale,
            boolean drawTethers,
            float tr, float tg, float tb
    ) {
        if (ERConfig.lightweightRenderMode()) {
            return;
        }
        int count = be.getClientDisplayItemCount();
        if (count <= 0 || be.getLevel() == null) {
            return;
        }
        boolean working = be.getMachineState() == MachineState.WORKING;
        float ratio = be.getProgressRatio();
        float r = working ? Mth.lerp(ratio, baseRadius, innerRadius) : baseRadius;

        for (int i = 0; i < count; i++) {
            ItemStack stack = be.getClientDisplayItem(i);
            if (stack.isEmpty()) continue;

            float angleRad = (float) Math.toRadians(spin * 1.25f + (360.0f * i) / count);
            float ix = Mth.cos(angleRad) * r;
            float iz = Mth.sin(angleRad) * r;
            float iy = Mth.sin(time * 0.10f + i * 1.3f) * bobAmp;

            if (drawTethers && working) {
                renderEnergyBeam(poseStack, glow, ix, iy, iz, 0.0f, 0.0f, 0.0f,
                        0.020f + 0.018f * intensity, tr, tg, tb, 0.30f + 0.35f * intensity);
            }

            poseStack.pushPose();
            poseStack.translate(ix, iy, iz);
            poseStack.mulPose(Axis.YP.rotationDegrees(-spin * 2.1f + i * 60.0f));
            float s = working ? Mth.lerp(ratio, scale, scale * 0.72f) : scale;
            poseStack.scale(s, s, s);
            itemRenderer.renderStatic(
                    stack,
                    ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    bufferSource,
                    be.getLevel(),
                    0
            );
            poseStack.popPose();
        }
    }

    public static void renderBurstShockwave(
            PoseStack poseStack, VertexConsumer glow,
            float burstProgress, float maxRadius,
            float r, float g, float b
    ) {
        float fade = (1.0f - burstProgress) * (1.0f - burstProgress);
        if (fade <= 0.01f) return;
        float rad = 0.35f + burstProgress * maxRadius;
        renderGlowSphere(poseStack, glow, rad, 8, 14, r, g, b, 0.42f * fade);
        renderFlatRing(poseStack, glow, rad * 0.78f, rad * 1.15f, 28, 0.0f, 0.0f,
                1.0f, 0.98f, 0.90f, 0.65f * fade,
                r, g, b, 0.0f);
    }

    public static void addDoubleSidedQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float r, float g, float b, float a
    ) {
        addColorQuad(vc, mat, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3, r, g, b, a);
        addColorQuad(vc, mat, x3, y3, z3, x2, y2, z2, x1, y1, z1, x0, y0, z0, r, g, b, a);
    }

    public static void addColorQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float r, float g, float b, float a
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex(mat, x3, y3, z3).setColor(r, g, b, a);
    }
}
