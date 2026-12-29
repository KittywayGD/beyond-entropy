package com.beyondentropy.entropicresearch.multiblock.entropy;

import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Rendu 3D temps réel du Monument Inverseur d'Entropie 9x9x9 (T12 — Beyond Entropy).
 * Affiche au cœur de la cavité vitrée :
 * - Un trou noir sphérique utilisant le shader étoilé endPortal()
 * - Une sphère de photons + halo gravitationnel pulsant
 * - Un disque d'accrétion incliné à 3 bandes de plasma tournoyantes
 * - 3 anneaux gyroscopiques 3D imbriqués avec nœuds cardinaux lumineux
 * - 8 faisceaux de confinement depuis les 4 pylônes haut/bas + rayon du piédestal + jet polaire en fin de cycle
 * - Les 4 objets d'entrée en orbite 3D spiralant vers la singularité
 * - Une onde de choc lumineuse sphérique + équatoriale à chaque fin d'inversion
 */
public final class EntropyReverserRenderer implements BlockEntityRenderer<EntropyReverserBlockEntity> {
    private static final float[][] PYLON_OFFSETS = {
            { -3.0f, -2.8f, -3.0f },
            {  3.0f, -2.8f, -3.0f },
            { -3.0f, -2.8f,  3.0f },
            {  3.0f, -2.8f,  3.0f },
            { -3.0f,  2.8f, -3.0f },
            {  3.0f,  2.8f, -3.0f },
            { -3.0f,  2.8f,  3.0f },
            {  3.0f,  2.8f,  3.0f }
    };

    private final ItemRenderer itemRenderer;

    public EntropyReverserRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
            EntropyReverserBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (!ERConfig.enableMultiblockAnimations() || !be.isFormed() || be.getLevel() == null) {
            return;
        }
        boolean lightweight = ERConfig.lightweightRenderMode();

        Direction facing = be.getBlockState().getValue(AbstractMachineBlock.FACING);
        Vec3 center = be.getPattern().resolvePrimaryCenterOffset(facing);
        float cx = (float) center.x;
        float cy = (float) center.y;
        float cz = (float) center.z;

        float time = (be.getLevel().getGameTime() % 24000L) + partialTick;
        float spin = be.getInterpolatedSpin(partialTick);
        float intensity = be.getInterpolatedIntensity(partialTick);
        float progressRatio = be.getProgressRatio();
        boolean working = be.getMachineState() == MachineState.WORKING;
        boolean booting = be.isBooting();
        float boot = be.getBootProgress(partialTick);
        float pulse = Mth.sin(time * 0.14f);

        poseStack.pushPose();
        poseStack.translate(cx, cy, cz);

        // Facteurs de déploiement progressif durant la séquence de démarrage (5 s -> clac final)
        float coreDeploy = booting ? Mth.clamp((boot - 0.30f) / 0.70f, 0.0f, 1.0f) : 1.0f;
        coreDeploy = 1.0f - (1.0f - coreDeploy) * (1.0f - coreDeploy) * (1.0f - coreDeploy);
        float ringDeploy = booting ? Mth.clamp((boot - 0.20f) / 0.75f, 0.0f, 1.0f) : 1.0f;

        // 1. Trou noir central cosmique (sphère géodésique en shader endPortal à l'échelle 65x49x65 !)
        float coreRadius = (2.65f + 1.15f * intensity + 0.14f * pulse) * coreDeploy;
        if (coreRadius > 0.04f) {
            renderPortalSphere(poseStack, bufferSource.getBuffer(RenderType.endPortal()), coreRadius,
                    lightweight ? 7 : 14, lightweight ? 12 : 24);
        }

        // 2. Effets additifs lumineux (onde de boot, sphère de photons, disque d'accrétion, 3 anneaux, faisceaux satellites)
        VertexConsumer glow = bufferSource.getBuffer(RenderType.lightning());

        if (booting) {
            // Vague d'initialisation dorée/violette balayant le monument 65x49x65 du socle au zénith
            float scanY = Mth.lerp(boot, -23.0f, 23.0f);
            float scanFade = Mth.sin(boot * (float) Math.PI);
            poseStack.pushPose();
            poseStack.translate(0.0f, scanY, 0.0f);
            renderAccretionBand(poseStack, glow, 13.0f, 16.5f, 48, time, 0.04f,
                    1.00f, 0.86f, 0.32f, 0.65f * scanFade,
                    0.74f, 0.34f, 1.00f, 0.25f * scanFade);
            poseStack.popPose();
        }

        // 2a. Sphère de photons violet -> or intense + couronne externe
        if (coreRadius > 0.04f) {
            float photonR = Mth.lerp(intensity, 0.62f, 1.00f);
            float photonG = Mth.lerp(intensity, 0.26f, 0.82f);
            float photonB = Mth.lerp(intensity, 1.00f, 0.35f);
            renderGlowSphere(poseStack, glow, coreRadius * 1.18f,
                    lightweight ? 6 : 12, lightweight ? 10 : 20, photonR, photonG, photonB, 0.36f + 0.28f * intensity);
            if (!lightweight) {
                renderGlowSphere(poseStack, glow, coreRadius * 1.48f, 10, 18, 1.00f, 0.78f, 0.20f, 0.14f + 0.18f * intensity);
            }

            // 2b. Disque d'accrétion incliné à 3 bandes de plasma cosmiques
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotationDegrees(20.0f));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-12.0f));
            poseStack.mulPose(Axis.YP.rotationDegrees(spin * 1.35f));
            int bandSegs = lightweight ? 24 : 48;
            renderAccretionBand(poseStack, glow, coreRadius * 1.24f, coreRadius * 2.05f, bandSegs, time, 0.06f,
                    1.00f, 0.94f, 0.62f, (0.50f + 0.30f * intensity) * coreDeploy,
                    0.98f, 0.60f, 0.14f, (0.32f + 0.28f * intensity) * coreDeploy);
            if (!lightweight) {
                renderAccretionBand(poseStack, glow, coreRadius * 1.95f, coreRadius * 2.85f, bandSegs, -time * 1.2f, 0.10f,
                        0.86f, 0.30f, 0.96f, (0.28f + 0.26f * intensity) * coreDeploy,
                        0.48f, 0.18f, 0.90f, (0.12f + 0.16f * intensity) * coreDeploy);
                renderAccretionBand(poseStack, glow, coreRadius * 2.75f, coreRadius * 3.65f, bandSegs, time * 0.7f, 0.08f,
                        0.28f, 0.80f, 0.98f, (0.12f + 0.16f * intensity) * coreDeploy,
                        0.28f, 0.80f, 0.98f, 0.0f);
            }
            poseStack.popPose();
        }

        // 2c. 3 Anneaux gyroscopiques 3D colossaux (rayons 7.2 -> 12.2)
        if (ringDeploy > 0.02f) {
            renderGyroRing(poseStack, glow, 7.2f * ringDeploy, 0.18f, lightweight ? 24 : 48,
                    34.0f, 0.0f, 22.0f, spin * 1.25f,
                    1.00f, 0.82f, 0.22f, (0.58f + 0.28f * intensity) * ringDeploy);
            if (!lightweight) {
                renderGyroRing(poseStack, glow, 9.6f * ringDeploy, 0.20f, 52,
                        -42.0f, 26.0f, 54.0f, -spin * 0.88f,
                        0.78f, 0.44f, 1.00f, (0.48f + 0.30f * intensity) * ringDeploy);
                renderGyroRing(poseStack, glow, 12.2f * ringDeploy, 0.22f, 56,
                        18.0f, -28.0f, -26.0f, spin * 0.56f,
                        Mth.lerp(intensity, 0.34f, 1.00f),
                        Mth.lerp(intensity, 0.84f, 0.86f),
                        Mth.lerp(intensity, 0.98f, 0.38f),
                        (0.42f + 0.30f * intensity) * ringDeploy);
            }
        }

        // 2d. 8 faisceaux de confinement depuis les bras des 4 satellites (ancres "satellite" orientées !)
        float beamThick = 0.14f + 0.22f * intensity + 0.025f * pulse;
        float beamAlpha = 0.26f + 0.58f * intensity;
        List<Vec3> satAnchors = be.getPattern().resolveAnchorOffsets("satellite", facing);
        for (int i = 0; i < satAnchors.size(); i++) {
            float beamActivation = booting ? Mth.clamp((boot - (0.06f + i * 0.07f)) / 0.18f, 0.0f, 1.0f) : 1.0f;
            if (beamActivation <= 0.01f) continue;
            Vec3 rel = satAnchors.get(i).subtract(center);
            boolean upper = (i % 2 == 1);
            float br = upper ? 0.78f : 1.00f;
            float bg = upper ? 0.40f : 0.76f;
            float bb = upper ? 1.00f : 0.24f;
            float tx = Mth.lerp(beamActivation, (float) rel.x, 0.0f);
            float ty = Mth.lerp(beamActivation, (float) rel.y, 0.0f);
            float tz = Mth.lerp(beamActivation, (float) rel.z, 0.0f);
            renderEnergyBeam(poseStack, glow, (float) rel.x, (float) rel.y, (float) rel.z, tx, ty, tz, beamThick, br, bg, bb, beamAlpha * beamActivation);
            renderEnergyBeam(poseStack, glow, (float) rel.x, (float) rel.y, (float) rel.z, tx, ty, tz, beamThick * 0.42f, 1.0f, 0.97f, 0.85f, beamAlpha * beamActivation);
        }

        // 2e. Rayon vertical du piédestal central (Singularity Stabilizer Core -> centre)
        float pedestalAct = booting ? Mth.clamp(boot / 0.35f, 0.0f, 1.0f) : 1.0f;
        List<Vec3> pedestals = be.getPattern().resolveAnchorOffsets("pedestal", facing);
        float pedY = pedestals.isEmpty() ? -20.0f : (float) (pedestals.getFirst().y - center.y);
        if (pedestalAct > 0.01f) {
            float coreBeamThick = 0.22f + 0.30f * intensity;
            float topY = Mth.lerp(pedestalAct, pedY, 0.0f);
            renderEnergyBeam(poseStack, glow, 0.0f, pedY, 0.0f, 0.0f, topY, 0.0f, coreBeamThick, 1.00f, 0.84f, 0.26f, (0.38f + 0.50f * intensity) * pedestalAct);
            renderEnergyBeam(poseStack, glow, 0.0f, pedY, 0.0f, 0.0f, topY, 0.0f, coreBeamThick * 0.45f, 1.00f, 0.98f, 0.92f, (0.48f + 0.50f * intensity) * pedestalAct);
        }

        // 2f. Jet polaire céleste traversant la couronne zénithale vers le ciel !
        if (!booting && intensity > 0.45f) {
            float jetStrength = Mth.clamp((intensity - 0.45f) / 0.55f, 0.0f, 1.0f);
            float jetHeight = 24.0f + jetStrength * 32.0f;
            float jetRadius = 0.45f + 0.65f * jetStrength;
            renderEnergyBeam(poseStack, glow, 0.0f, 0.0f, 0.0f, 0.0f, jetHeight, 0.0f, jetRadius, 0.82f, 0.48f, 1.00f, 0.44f * jetStrength);
            renderEnergyBeam(poseStack, glow, 0.0f, 0.0f, 0.0f, 0.0f, jetHeight, 0.0f, jetRadius * 0.45f, 1.00f, 0.96f, 0.78f, 0.72f * jetStrength);
        }

        // 2g. Onde de choc cosmique au verrouillage final & à chaque inversion d'entropie
        if (be.isBurstActive()) {
            float burst = be.getInterpolatedBurstProgress(partialTick);
            float fade = (1.0f - burst) * (1.0f - burst);
            float shockR = 3.2f + burst * 18.0f;
            renderGlowSphere(poseStack, glow, shockR, 14, 24, 1.00f, 0.92f, 0.58f, 0.58f * fade);
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotationDegrees(15.0f));
            renderAccretionBand(poseStack, glow, shockR * 0.82f, shockR * 1.18f, 48, time, 0.0f,
                    1.00f, 0.96f, 0.78f, 0.75f * fade,
                    0.78f, 0.36f, 1.00f, 0.0f);
            poseStack.popPose();
        }

        // 3. Les 4 objets d'entrée flottant et spiralant en orbite 3D autour du trou noir !
        int presentCount = 0;
        if (!lightweight) {
            for (int i = 0; i < 4; i++) {
                if (!be.getClientOrbitItem(i).isEmpty()) {
                    presentCount++;
                }
            }
        }
        if (!booting && presentCount > 0) {
            float orbitRadius = working ? Mth.lerp(progressRatio, 9.5f, 3.8f) : 9.5f;
            int idx = 0;
            for (int i = 0; i < 4; i++) {
                ItemStack stack = be.getClientOrbitItem(i);
                if (stack.isEmpty()) continue;
                float angleRad = (float) Math.toRadians(spin * 1.05f + (360.0f * idx) / presentCount);
                float ix = Mth.cos(angleRad) * orbitRadius;
                float iz = Mth.sin(angleRad) * orbitRadius;
                float iy = Mth.sin(time * 0.09f + idx * 1.57f) * 1.4f + Mth.cos(angleRad) * 1.2f;

                if (working) {
                    renderEnergyBeam(poseStack, glow, ix, iy, iz, 0.0f, 0.0f, 0.0f,
                            0.09f + 0.08f * intensity, 1.00f, 0.88f, 0.42f, 0.38f + 0.42f * intensity);
                }

                poseStack.pushPose();
                poseStack.translate(ix, iy, iz);
                poseStack.mulPose(Axis.YP.rotationDegrees(-spin * 2.2f + idx * 90.0f));
                poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(time * 0.07f + idx) * 14.0f));
                float scale = working ? Mth.lerp(progressRatio, 2.2f, 1.3f) : 2.2f;
                poseStack.scale(scale, scale, scale);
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
                idx++;
            }
        }

        poseStack.popPose();
    }

    private static void renderPortalSphere(
            PoseStack poseStack,
            VertexConsumer vc,
            float radius,
            int stacks,
            int slices
    ) {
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

                vc.addVertex(mat, r0 * c0, y0, r0 * s0);
                vc.addVertex(mat, r0 * c1, y0, r0 * s1);
                vc.addVertex(mat, r1 * c1, y1, r1 * s1);
                vc.addVertex(mat, r1 * c0, y1, r1 * s0);
            }
        }
    }

    private static void renderGlowSphere(
            PoseStack poseStack,
            VertexConsumer vc,
            float radius,
            int stacks,
            int slices,
            float r,
            float g,
            float b,
            float a
    ) {
        if (a <= 0.005f) return;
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

    private static void renderAccretionBand(
            PoseStack poseStack,
            VertexConsumer vc,
            float innerR,
            float outerR,
            int segments,
            float waveTime,
            float waveAmp,
            float ir, float ig, float ib, float ia,
            float or, float og, float ob, float oa
    ) {
        Matrix4f mat = poseStack.last().pose();
        for (int i = 0; i < segments; i++) {
            float th0 = (float) (2.0 * Math.PI * i / segments);
            float th1 = (float) (2.0 * Math.PI * (i + 1) / segments);
            float c0 = Mth.cos(th0), s0 = Mth.sin(th0);
            float c1 = Mth.cos(th1), s1 = Mth.sin(th1);
            float w0 = waveAmp * Mth.sin(th0 * 3.0f + waveTime * 0.15f);
            float w1 = waveAmp * Mth.sin(th1 * 3.0f + waveTime * 0.15f);

            // Face supérieure
            vc.addVertex(mat, innerR * c0, w0 * 0.3f, innerR * s0).setColor(ir, ig, ib, ia);
            vc.addVertex(mat, innerR * c1, w1 * 0.3f, innerR * s1).setColor(ir, ig, ib, ia);
            vc.addVertex(mat, outerR * c1, w1, outerR * s1).setColor(or, og, ob, oa);
            vc.addVertex(mat, outerR * c0, w0, outerR * s0).setColor(or, og, ob, oa);

            // Face inférieure (visible d'en dessous)
            vc.addVertex(mat, outerR * c0, w0, outerR * s0).setColor(or, og, ob, oa);
            vc.addVertex(mat, outerR * c1, w1, outerR * s1).setColor(or, og, ob, oa);
            vc.addVertex(mat, innerR * c1, w1 * 0.3f, innerR * s1).setColor(ir, ig, ib, ia);
            vc.addVertex(mat, innerR * c0, w0 * 0.3f, innerR * s0).setColor(ir, ig, ib, ia);
        }
    }

    private static void renderGyroRing(
            PoseStack poseStack,
            VertexConsumer vc,
            float radius,
            float halfThick,
            int segments,
            float tiltX,
            float tiltY,
            float tiltZ,
            float spinDeg,
            float r,
            float g,
            float b,
            float a
    ) {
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

            // Léger motif de segmentation lumineuse (style astrolabe)
            float segBoost = (i % 4 == 0) ? 1.0f : 0.72f;
            float sa = a * segBoost;

            // Face supérieure
            addColorQuad(vc, mat,
                    rIn * c0, halfThick, rIn * s0,
                    rIn * c1, halfThick, rIn * s1,
                    rOut * c1, halfThick, rOut * s1,
                    rOut * c0, halfThick, rOut * s0,
                    r, g, b, sa);
            // Face inférieure
            addColorQuad(vc, mat,
                    rOut * c0, -halfThick, rOut * s0,
                    rOut * c1, -halfThick, rOut * s1,
                    rIn * c1, -halfThick, rIn * s1,
                    rIn * c0, -halfThick, rIn * s0,
                    r, g, b, sa);
            // Face extérieure
            addColorQuad(vc, mat,
                    rOut * c0, -halfThick, rOut * s0,
                    rOut * c0, halfThick, rOut * s0,
                    rOut * c1, halfThick, rOut * s1,
                    rOut * c1, -halfThick, rOut * s1,
                    r, g, b, sa);
            // Face intérieure
            addColorQuad(vc, mat,
                    rIn * c1, -halfThick, rIn * s1,
                    rIn * c1, halfThick, rIn * s1,
                    rIn * c0, halfThick, rIn * s0,
                    rIn * c0, -halfThick, rIn * s0,
                    r, g, b, sa);
        }

        // 4 nœuds cardinaux lumineux sur l'anneau
        for (int k = 0; k < 4; k++) {
            float th = (float) (Math.PI * 0.5 * k);
            poseStack.pushPose();
            poseStack.translate(radius * Mth.cos(th), 0.0f, radius * Mth.sin(th));
            renderGlowSphere(poseStack, vc, halfThick * 1.9f, 5, 8, 1.0f, 0.96f, 0.75f, Math.min(1.0f, a * 1.25f));
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void renderEnergyBeam(
            PoseStack poseStack,
            VertexConsumer vc,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float halfWidth,
            float r, float g, float b, float a
    ) {
        if (a <= 0.005f) return;
        Vector3f dir = new Vector3f(x1 - x0, y1 - y0, z1 - z0);
        if (dir.lengthSquared() < 1e-6f) return;
        dir.normalize();

        Vector3f up = Math.abs(dir.y) < 0.95f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0);
        Vector3f perp1 = new Vector3f(dir).cross(up).normalize().mul(halfWidth);
        Vector3f perp2 = new Vector3f(dir).cross(perp1).normalize().mul(halfWidth);

        Matrix4f mat = poseStack.last().pose();
        // 2 plans orthogonaux croisés (double face) = faisceau volumétrique parfait sous tous les angles
        addDoubleSidedQuad(vc, mat,
                x0 - perp1.x, y0 - perp1.y, z0 - perp1.z,
                x0 + perp1.x, y0 + perp1.y, z0 + perp1.z,
                x1 + perp1.x, y1 + perp1.y, z1 + perp1.z,
                x1 - perp1.x, y1 - perp1.y, z1 - perp1.z,
                r, g, b, a);
        addDoubleSidedQuad(vc, mat,
                x0 - perp2.x, y0 - perp2.y, z0 - perp2.z,
                x0 + perp2.x, y0 + perp2.y, z0 + perp2.z,
                x1 + perp2.x, y1 + perp2.y, z1 + perp2.z,
                x1 - perp2.x, y1 - perp2.y, z1 - perp2.z,
                r, g, b, a);
    }

    private static void addDoubleSidedQuad(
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

    private static void addColorQuad(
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

    @Override
    public AABB getRenderBoundingBox(EntropyReverserBlockEntity be) {
        Direction facing = be.getBlockState().hasProperty(AbstractMachineBlock.FACING)
                ? be.getBlockState().getValue(AbstractMachineBlock.FACING)
                : Direction.SOUTH;
        return be.getPattern().computeRenderBounds(be.getBlockPos(), facing, 14.0);
    }

    @Override
    public boolean shouldRenderOffScreen(EntropyReverserBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return ERConfig.multiblockRenderDistance();
    }
}
