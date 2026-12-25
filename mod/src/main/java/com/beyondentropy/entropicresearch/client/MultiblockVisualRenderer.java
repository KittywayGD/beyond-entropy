package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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

/**
 * Renderer 3D unifié pilotant les 14 animations signature des multiblocks d'Entropic Research
 * (en complément du renderer monumental dédié de l'Inverseur d'Entropie 9x9x9).
 */
public final class MultiblockVisualRenderer<T extends AbstractMultiblockControllerBlockEntity>
        implements BlockEntityRenderer<T> {

    public enum Style {
        BLAST_FURNACE(1.0f, 0.5f, 3.0, 1.4f, 1.5f),
        DISTILLATION_TOWER(1.0f, 1.5f, 4.0, 2.3f, 1.5f),
        CLEANROOM(2.0f, 1.0f, 4.0, 1.8f, 2.4f),
        PETROCHEMICAL(2.0f, 1.5f, 4.0, 2.2f, 2.4f),
        PHOTOLITHOGRAPHY(2.0f, 1.0f, 4.0, 1.8f, 2.4f),
        CONVERGENCE(2.0f, 1.5f, 4.0, 2.2f, 2.4f),
        CRYOGENIC(2.0f, 1.5f, 4.0, 2.2f, 2.4f),
        PLASMA(2.0f, 1.5f, 4.0, 2.2f, 2.4f),
        BIOREACTOR(2.0f, 1.5f, 4.0, 2.2f, 2.4f),
        PARTICLE_ACCELERATOR(6.0f, 1.5f, 9.0, 2.2f, 6.1f),
        EXOTIC_FORGE(2.0f, 1.5f, 4.5, 2.2f, 2.4f),
        FUSION_CHAMBER(4.0f, 3.5f, 7.0, 4.1f, 4.2f),
        EXTREME_ASSEMBLER(2.0f, 1.5f, 4.5, 2.2f, 2.4f),
        QUANTUM_STABILIZER(5.0f, 3.5f, 8.0, 4.1f, 5.2f);

        final float depthOffset;
        final float yOffset;
        final double boundsRadius;
        final float bootHalfHeight;
        final float bootScanRadius;

        Style(float depthOffset, float yOffset, double boundsRadius, float bootHalfHeight, float bootScanRadius) {
            this.depthOffset = depthOffset;
            this.yOffset = yOffset;
            this.boundsRadius = boundsRadius;
            this.bootHalfHeight = bootHalfHeight;
            this.bootScanRadius = bootScanRadius;
        }
    }

    private final Style style;
    private final ItemRenderer itemRenderer;

    public MultiblockVisualRenderer(BlockEntityRendererProvider.Context context, Style style) {
        this.style = style;
        this.itemRenderer = context.getItemRenderer();
    }

    public static <T extends AbstractMultiblockControllerBlockEntity> BlockEntityRendererProvider<T> provider(Style style) {
        return ctx -> new MultiblockVisualRenderer<>(ctx, style);
    }

    @Override
    public void render(
            T be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (!ERConfig.enableMultiblockAnimations()
                || !be.isFormed()
                || be.getLevel() == null
                || !be.getBlockState().hasProperty(AbstractMachineBlock.FACING)) {
            return;
        }

        Direction back = be.getBlockState().getValue(AbstractMachineBlock.FACING).getOpposite();
        float cx = 0.5f + back.getStepX() * style.depthOffset;
        float cy = style.yOffset;
        float cz = 0.5f + back.getStepZ() * style.depthOffset;

        float time = (be.getLevel().getGameTime() % 24000L) + partialTick;
        float spin = be.getInterpolatedSpin(partialTick);
        float intensity = be.getInterpolatedIntensity(partialTick);
        boolean working = be.getMachineState() == MachineState.WORKING;
        boolean booting = be.isBooting();
        float boot = be.getBootProgress(partialTick);
        float pulse = Mth.sin(time * 0.16f);

        VertexConsumer glow = bufferSource.getBuffer(RenderType.lightning());

        poseStack.pushPose();
        poseStack.translate(cx, cy, cz);

        if (booting) {
            renderBootSequenceOverlay(poseStack, glow, time, boot, style.bootHalfHeight, style.bootScanRadius);
        }

        float deployScale = booting
                ? Mth.clamp((boot - 0.18f) / 0.82f, 0.0f, 1.0f)
                : 1.0f;
        // Courbe ease-out cubique pour un déploiement fluide du cœur 3D avant le clac final
        deployScale = 1.0f - (1.0f - deployScale) * (1.0f - deployScale) * (1.0f - deployScale);

        if (deployScale > 0.02f) {
            poseStack.pushPose();
            if (booting) {
                float s = 0.25f + 0.75f * deployScale;
                poseStack.scale(s, s, s);
            }
            switch (style) {
                case BLAST_FURNACE -> renderBlastFurnace(be, poseStack, glow, time, intensity, working, pulse);
                case DISTILLATION_TOWER -> renderDistillationTower(poseStack, glow, time, intensity, working);
                case CLEANROOM -> renderCleanroom(be, poseStack, bufferSource, glow, spin, time, intensity, working);
                case PETROCHEMICAL -> renderPetrochemical(be, poseStack, glow, spin, time, intensity, working, partialTick);
                case PHOTOLITHOGRAPHY -> renderPhotolithography(be, poseStack, bufferSource, glow, spin, time, intensity, working);
                case CONVERGENCE -> renderConvergence(be, poseStack, bufferSource, glow, spin, time, intensity, working, pulse);
                case CRYOGENIC -> renderCryogenic(be, poseStack, glow, spin, time, intensity, working);
                case PLASMA -> renderPlasma(be, poseStack, bufferSource, glow, spin, time, intensity, working, pulse);
                case BIOREACTOR -> renderBioreactor(be, poseStack, glow, spin, time, intensity, working);
                case PARTICLE_ACCELERATOR -> renderParticleAccelerator(be, poseStack, glow, spin, time, intensity, working, pulse, partialTick);
                case EXOTIC_FORGE -> renderExoticForge(be, poseStack, bufferSource, glow, spin, time, intensity, working, pulse);
                case FUSION_CHAMBER -> renderFusionChamber(be, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
                case EXTREME_ASSEMBLER -> renderExtremeAssembler(be, poseStack, bufferSource, glow, spin, time, intensity, working, partialTick);
                case QUANTUM_STABILIZER -> renderQuantumStabilizer(be, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
            }
            poseStack.popPose();
        }

        // Onde de choc de verrouillage universelle au clac final pour les multiblocks sans burst dédié
        if (!booting && be.isBurstActive()
                && style != Style.PARTICLE_ACCELERATOR
                && style != Style.FUSION_CHAMBER
                && style != Style.EXTREME_ASSEMBLER
                && style != Style.QUANTUM_STABILIZER) {
            MultiblockRenderHelper.renderBurstShockwave(
                    poseStack, glow, be.getInterpolatedBurstProgress(partialTick),
                    style.bootScanRadius * 0.95f, 0.42f, 0.88f, 1.00f);
        }

        poseStack.popPose();
    }

    private static void renderBootSequenceOverlay(
            PoseStack poseStack,
            VertexConsumer glow,
            float time,
            float boot,
            float halfHeight,
            float scanRadius
    ) {
        // 1. Anneau holographique de scan qui balaie la structure du sol au sommet
        float scanY = Mth.lerp(boot, -halfHeight, halfHeight);
        float fade = Mth.sin(boot * (float) Math.PI);
        float ringAlpha = 0.25f + 0.55f * fade;
        poseStack.pushPose();
        poseStack.translate(0.0f, scanY, 0.0f);
        MultiblockRenderHelper.renderFlatRing(poseStack, glow,
                Math.max(0.4f, scanRadius * 0.86f), scanRadius * 1.02f, 40, time, 0.02f,
                0.30f, 0.90f, 1.00f, ringAlpha,
                1.00f, 0.86f, 0.35f, ringAlpha * 0.35f);
        poseStack.popPose();

        // 2. 4 faisceaux de calibration diagonaux convergeant vers le cœur à l'approche du verrouillage
        float lockRamp = Mth.clamp((boot - 0.15f) / 0.85f, 0.0f, 1.0f);
        float cornerR = scanRadius * 0.72f;
        float thick = 0.024f + 0.048f * lockRamp;
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * cornerR, -halfHeight * 0.85f, sz * cornerR,
                        0.0f, 0.0f, 0.0f,
                        thick, 0.36f, 0.86f, 1.00f, 0.18f + 0.52f * lockRamp);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * cornerR, halfHeight * 0.85f, sz * cornerR,
                        0.0f, 0.0f, 0.0f,
                        thick * 0.8f, 1.00f, 0.82f, 0.28f, 0.14f + 0.48f * lockRamp);
            }
        }

        // 3. Noyau d'allumage central qui se comprime juste avant le clac final
        float coreR = (0.18f + 0.42f * lockRamp) * (1.0f + 0.12f * Mth.sin(time * 0.65f));
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, coreR, 8, 12,
                Mth.lerp(lockRamp, 0.32f, 1.00f),
                Mth.lerp(lockRamp, 0.86f, 0.94f),
                Mth.lerp(lockRamp, 1.00f, 0.65f),
                0.22f + 0.50f * lockRamp);
    }

    // 1. Haut-Fourneau 3x3x3 : cœur de fusion incandescent dont la couleur évolue avec le grade T1 -> T3 -> T5
    private void renderBlastFurnace(
            T be, PoseStack poseStack, VertexConsumer glow,
            float time, float intensity, boolean working, float pulse
    ) {
        if (!working && intensity < 0.05f) return;
        StructuralTier tier = be.getStructuralTier();
        float r, g, b;
        if (tier.level() >= StructuralTier.T5_CERAMIC.level()) {
            r = 0.55f; g = 0.90f; b = 1.00f; // 2800°C bleu-blanc plasma
        } else if (tier.level() >= StructuralTier.T3_REINFORCED.level()) {
            r = 1.00f; g = 0.92f; b = 0.45f; // 2200°C solaire or-blanc
        } else {
            r = 1.00f; g = 0.44f; b = 0.08f; // 1600°C orange incandescent
        }
        float rad = 0.34f + 0.10f * intensity + 0.03f * pulse;
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, rad, 8, 12, r, g, b, 0.55f * intensity);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, -0.3f, 0, 0, 1.55f, 0,
                0.14f + 0.06f * intensity, r, g, b, 0.30f * intensity);
    }

    // 2. Tour de distillation 3x5x3 : anneaux de vapeur fractionnée montant le long du conduit
    private void renderDistillationTower(
            PoseStack poseStack, VertexConsumer glow,
            float time, float intensity, boolean working
    ) {
        if (!working && intensity < 0.05f) return;
        for (int i = 0; i < 3; i++) {
            float cycle = ((time * 0.035f + i / 3.0f) % 1.0f);
            float y = -1.2f + cycle * 2.6f;
            float fade = Mth.sin(cycle * (float) Math.PI) * intensity;
            poseStack.pushPose();
            poseStack.translate(0.0f, y, 0.0f);
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.16f, 0.42f, 18, time, 0.02f,
                    0.35f, 0.92f, 0.96f, 0.45f * fade,
                    0.96f, 0.80f, 0.28f, 0.12f * fade);
            poseStack.popPose();
        }
    }

    // 3. Salle blanche 5x4x5 : wafer holographique en lévitation + scanner laser laminaire
    private void renderCleanroom(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        // Rideaux laminaires cyan très fins aux 4 coins intérieurs
        float curtainAlpha = 0.12f + 0.18f * intensity;
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 1.25f, 0.85f, sz * 1.25f,
                        sx * 1.25f, -0.85f, sz * 1.25f,
                        0.022f, 0.45f, 0.92f, 1.00f, curtainAlpha);
            }
        }

        // Wafer central holographique rotatif
        poseStack.pushPose();
        poseStack.translate(0.0f, -0.15f + Mth.sin(time * 0.08f) * 0.06f, 0.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 0.9f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.04f, 0.58f, 24, 0.0f, 0.0f,
                0.75f, 0.96f, 1.00f, 0.35f + 0.35f * intensity,
                0.22f, 0.78f, 0.98f, 0.20f + 0.25f * intensity);
        poseStack.popPose();

        // Scanner laser horizontal balayant le wafer quand la Salle blanche travaille
        if (working || intensity > 0.08f) {
            float sweep = Mth.sin(time * 0.18f) * 0.75f;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    -0.75f, 0.55f, sweep, 0.75f, 0.55f, sweep,
                    0.028f, 0.20f, 0.95f, 1.00f, 0.55f * intensity);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    0.0f, 0.55f, sweep, 0.0f, -0.15f, sweep * 0.6f,
                    0.024f, 0.80f, 0.98f, 1.00f, 0.65f * intensity);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 1.05f, 0.60f, 0.14f, 0.42f, true, 0.35f, 0.90f, 1.0f);
    }

    // 4. Complexe pétrochimique 5x5x5 : 3 anneaux catalytiques ambre/cyan montant le long des colonnes
    private void renderPetrochemical(
            T be, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float partialTick
    ) {
        float alpha = 0.26f + 0.54f * intensity;
        for (int i = 0; i < 3; i++) {
            float cycle = ((time * (working ? 0.045f : 0.014f) + i / 3.0f) % 1.0f);
            float y = -1.25f + cycle * 2.50f;
            float env = Mth.sin(cycle * (float) Math.PI);
            poseStack.pushPose();
            poseStack.translate(0.0f, y, 0.0f);
            MultiblockRenderHelper.renderGyroRing(poseStack, glow, 0.82f, 0.040f, 24,
                    0.0f, 0.0f, 0.0f, spin * (i % 2 == 0 ? 1.1f : -1.1f),
                    i == 1 ? 0.22f : 1.00f, i == 1 ? 0.85f : 0.58f, i == 1 ? 0.92f : 0.12f,
                    alpha * (0.4f + 0.6f * env), false);
            poseStack.popPose();
        }
        if (intensity > 0.1f) {
            MultiblockRenderHelper.renderDoubleHelix(poseStack, glow, 0.92f, 2.55f, 1.5f, 18,
                    (float) Math.toRadians(spin * 1.4f), 0.025f, false,
                    1.00f, 0.52f, 0.12f, 0.65f, 0.95f, 0.18f, 0.35f * intensity);
        }
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 1.6f, 1.0f, 0.62f, 0.16f);
        }
    }

    // 5. Unité de photolithographie 5x4x5 : laser optique de précision gravant un wafer rotatif en Lissajous
    private void renderPhotolithography(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        StructuralTier tier = be.getStructuralTier();
        float lr, lg, lb;
        if (tier.level() >= StructuralTier.T11_TRANSFINITE.level()) {
            lr = 1.00f; lg = 0.86f; lb = 0.25f; // T11 Or transfini
        } else if (tier.level() >= StructuralTier.T9_DRACONIC.level()) {
            lr = 1.00f; lg = 0.45f; lb = 0.14f; // T9 Ambre draconique
        } else if (tier.level() >= StructuralTier.T7_SUPERCONDUCTING.level()) {
            lr = 0.52f; lg = 0.48f; lb = 1.00f; // T7 Saphir-violet EUV
        } else {
            lr = 0.18f; lg = 0.90f; lb = 1.00f; // T5 Cyan UV
        }

        // Plateau wafer en lévitation juste sous l'optique (y = -0.72)
        poseStack.pushPose();
        poseStack.translate(0.0f, -0.72f, 0.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 1.4f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.02f, 0.62f, 24, 0.0f, 0.0f,
                lr, lg, lb, 0.40f + 0.35f * intensity,
                0.85f, 0.95f, 1.00f, 0.20f + 0.25f * intensity);
        if (be.getClientDisplayItemCount() > 0) {
            ItemStack wafer = be.getClientDisplayItem(0);
            if (!wafer.isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(0.0f, 0.12f, 0.0f);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
                poseStack.scale(0.65f, 0.65f, 0.65f);
                itemRenderer.renderStatic(wafer, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), 0);
                poseStack.popPose();
            }
        }
        poseStack.popPose();

        // Faisceau laser de gravure (optique en y=0.05 -> point de focalisation Lissajous sur le wafer y=-0.68)
        float fx = working ? Mth.sin(time * 0.42f) * 0.38f : 0.0f;
        float fz = working ? Mth.cos(time * 0.63f) * 0.38f : 0.0f;
        float beamW = 0.022f + 0.036f * intensity;
        float beamA = 0.25f + 0.68f * intensity;
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0.0f, 0.05f, 0.0f, fx, -0.68f, fz, beamW, lr, lg, lb, beamA);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0.0f, 0.05f, 0.0f, fx, -0.68f, fz, beamW * 0.4f, 1.0f, 1.0f, 1.0f, beamA);

        // Point d'impact incandescent sur le wafer
        poseStack.pushPose();
        poseStack.translate(fx, -0.66f, fz);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.08f + 0.08f * intensity, 6, 10, 1.0f, 0.98f, 0.90f, 0.50f + 0.45f * intensity);
        poseStack.popPose();
    }

    // 6. Chambre de convergence 5x5x5 (T5 ARCANA) : 2 anneaux runiques Mana/Source + 4 faisceaux + items en orbite
    private void renderConvergence(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse
    ) {
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.05f, 0.042f, 28,
                28.0f, 0.0f, 18.0f, spin * 1.3f,
                0.20f, 0.92f, 0.58f, 0.45f + 0.35f * intensity, true); // Botania Mana émeraude
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.28f, 0.046f, 28,
                -32.0f, 20.0f, -24.0f, -spin * 1.05f,
                0.76f, 0.34f, 1.00f, 0.45f + 0.35f * intensity, true); // Ars Nouveau Source violet

        float beamA = 0.22f + 0.50f * intensity;
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                boolean mana = (sx * sz) > 0;
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 1.45f, -1.15f, sz * 1.45f, 0.0f, 0.0f, 0.0f,
                        0.025f + 0.025f * intensity,
                        mana ? 0.20f : 0.78f, mana ? 0.92f : 0.36f, mana ? 0.62f : 1.00f, beamA);
            }
        }
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.62f + 0.14f * intensity + 0.02f * pulse, 8, 12,
                0.76f, 0.42f, 1.00f, 0.16f + 0.22f * intensity);
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 1.20f, 0.68f, 0.20f, 0.44f, true, 0.78f, 0.45f, 1.00f);
    }

    // 7. Centrale cryogénique 5x5x5 : anneaux de givre descendant + halo sub-zéro N2/He
    private void renderCryogenic(
            T be, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        float alpha = 0.28f + 0.52f * intensity;
        for (int i = 0; i < 3; i++) {
            float cycle = 1.0f - ((time * (working ? 0.042f : 0.015f) + i / 3.0f) % 1.0f);
            float y = -1.25f + cycle * 2.50f;
            float env = Mth.sin(cycle * (float) Math.PI);
            poseStack.pushPose();
            poseStack.translate(0.0f, y, 0.0f);
            MultiblockRenderHelper.renderGyroRing(poseStack, glow, 0.85f + 0.15f * (1.0f - cycle), 0.040f, 24,
                    0.0f, 0.0f, 0.0f, (i % 2 == 0 ? 1.0f : -1.0f) * spin * 0.9f,
                    i == 2 ? 0.68f : 0.42f, i == 2 ? 0.72f : 0.88f, 1.00f,
                    alpha * (0.4f + 0.6f * env), false);
            poseStack.popPose();
        }
        // Aura glacée verticale autour de la colonne
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, -1.35f, 0, 0, 1.35f, 0,
                0.62f + 0.10f * intensity, 0.48f, 0.88f, 1.00f, 0.10f + 0.14f * intensity);
    }

    // 8. Synthétiseur à plasma 5x5x5 (T6) : sphère Cherenkov pulsante + 2 bobines électromagnétiques + 4 arcs
    private void renderPlasma(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse
    ) {
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.68f + 0.18f * intensity + 0.04f * pulse, 10, 16,
                0.15f, 0.84f, 1.00f, 0.28f + 0.34f * intensity);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.12f, 0.048f, 28,
                38.0f, 0.0f, -22.0f, spin * 1.9f,
                0.24f, 0.90f, 1.00f, 0.50f + 0.35f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.34f, 0.050f, 28,
                -40.0f, 30.0f, 28.0f, -spin * 1.5f,
                0.85f, 0.96f, 1.00f, 0.42f + 0.34f * intensity, true);

        float arcA = 0.22f + 0.58f * intensity;
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 1.45f, (sx * sz > 0 ? 1.15f : -1.15f), sz * 1.45f, 0, 0, 0,
                        0.025f + 0.035f * intensity, 0.25f, 0.90f, 1.00f, arcA);
            }
        }
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 1.22f, 0.72f, 0.18f, 0.44f, true, 0.30f, 0.92f, 1.00f);
    }

    // 9. Bioréacteur technomagique 5x5x5 : double hélice ADN émeraude/violet ascendante autour de la colonne !
    private void renderBioreactor(
            T be, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        float phase = (float) Math.toRadians(spin * 1.4f);
        float alpha = 0.38f + 0.48f * intensity;
        MultiblockRenderHelper.renderDoubleHelix(poseStack, glow,
                0.92f, 2.65f, 2.0f, 28, phase,
                0.036f + 0.018f * intensity, true,
                0.18f, 0.92f, 0.58f, // Brin ADN émeraude
                0.76f, 0.36f, 1.00f, // Brin ADN arcanique violet
                alpha);
        // Anneau basal de biomasse lumineuse
        poseStack.pushPose();
        poseStack.translate(0.0f, -1.22f, 0.0f);
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.55f, 1.15f, 24, time, 0.02f,
                0.18f, 0.88f, 0.55f, 0.28f + 0.25f * intensity,
                0.18f, 0.88f, 0.55f, 0.0f);
        poseStack.popPose();
    }

    // 10. Accélérateur de particules toroïdal 7x3x7 : faisceau relativiste tournant à haute vitesse dans l'anneau !
    // 10. Accélérateur de particules Synchrotron 13x5x13 (T7-T8) : faisceau relativiste géant dans le tunnel vitré !
    private void renderParticleAccelerator(
            T be, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        float torusR = 4.85f;
        // Anneau lumineux continu du faisceau dans la chambre synchrotron 13x13
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, torusR - 0.24f, torusR + 0.24f, 64, time, 0.018f,
                0.30f, 0.78f, 1.00f, 0.34f + 0.44f * intensity,
                0.58f, 0.34f, 1.00f, 0.10f + 0.26f * intensity);

        // 6 paquets de particules relativistes fonçant dans l'anneau + longues traînées plasma !
        float beamSpeed = working ? (spin * 7.2f) : (spin * 1.6f);
        for (int p = 0; p < 6; p++) {
            float headRad = (float) Math.toRadians(beamSpeed + p * 60.0f);
            float hx = Mth.cos(headRad) * torusR;
            float hz = Mth.sin(headRad) * torusR;
            poseStack.pushPose();
            poseStack.translate(hx, 0.0f, hz);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.22f + 0.16f * intensity, 6, 10,
                    0.88f, 0.97f, 1.00f, 0.70f + 0.30f * intensity);
            poseStack.popPose();

            for (int seg = 0; seg < 7; seg++) {
                float a0 = headRad - seg * 0.085f;
                float a1 = headRad - (seg + 1) * 0.085f;
                float fade = (1.0f - seg / 7.0f) * (0.48f + 0.50f * intensity);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        Mth.cos(a0) * torusR, 0.0f, Mth.sin(a0) * torusR,
                        Mth.cos(a1) * torusR, 0.0f, Mth.sin(a1) * torusR,
                        (0.12f + 0.08f * intensity) * (1.0f - seg * 0.11f),
                        0.40f, 0.86f, 1.00f, fade);
            }
        }

        // 4 champs magnétiques dipolaires pulsants autour des 4 Accelerator Cores en (+-4, 0, +-4)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                poseStack.pushPose();
                poseStack.translate(sx * 4.0f, 0.0f, sz * 4.0f);
                MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.88f + 0.16f * intensity + 0.03f * pulse, 8, 12,
                        0.38f, 0.56f, 1.00f, 0.20f + 0.28f * intensity);
                poseStack.popPose();
            }
        }

        // Décharges de confinement traversant la cour centrale 5x5 à pleine charge
        if (intensity > 0.30f) {
            float arcAlpha = (intensity - 0.30f) * 0.55f;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, -3.5f, 0.0f, -3.5f, 3.5f, 0.0f, 3.5f,
                    0.045f + 0.03f * pulse, 0.45f, 0.85f, 1.00f, arcAlpha);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, -3.5f, 0.0f, 3.5f, 3.5f, 0.0f, -3.5f,
                    0.045f - 0.03f * pulse, 0.68f, 0.45f, 1.00f, arcAlpha);
        }

        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 5.8f, 0.45f, 0.86f, 1.00f);
        }
    }

    // 11. Forge de matière exotique 5x5x5 (T8-T9) : vortex solaire de plasma de quarks + 2 anneaux draconiques
    private void renderExoticForge(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse
    ) {
        float phase = (float) Math.toRadians(spin * 1.8f);
        MultiblockRenderHelper.renderDoubleHelix(poseStack, glow,
                0.96f, 2.60f, 2.2f, 26, phase,
                0.042f + 0.026f * intensity, false,
                1.00f, 0.44f, 0.10f, // Plasma de quarks orange solaire
                1.00f, 0.86f, 0.28f, // Or draconique
                0.42f + 0.48f * intensity);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.24f, 0.052f, 28,
                25.0f, 0.0f, 18.0f, spin * 1.4f,
                1.00f, 0.56f, 0.14f, 0.48f + 0.36f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.38f, 0.046f, 28,
                -28.0f, 15.0f, -22.0f, -spin * 1.1f,
                0.96f, 0.22f, 0.30f, 0.42f + 0.36f * intensity, true);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.65f + 0.18f * intensity + 0.03f * pulse, 8, 12,
                1.00f, 0.66f, 0.18f, 0.20f + 0.28f * intensity);
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 1.35f, 0.85f, 0.20f, 0.44f, true, 1.00f, 0.56f, 0.14f);
    }

    // 12. Cathédrale de fusion draconique 9x9x9 (T9) : 8 faisceaux d'arches + orbe draconique + 6 items AE2 en orbite !
    private void renderFusionChamber(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.96f + 0.34f * intensity + 0.05f * pulse, 12, 18,
                1.00f, 0.52f, 0.12f, 0.30f + 0.40f * intensity);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.28f + 0.38f * intensity, 10, 14,
                0.86f, 0.28f, 1.00f, 0.14f + 0.22f * intensity);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.78f, 0.068f, 34,
                32.0f, 0.0f, -24.0f, spin * 1.65f,
                1.00f, 0.66f, 0.16f, 0.54f + 0.34f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 2.38f, 0.062f, 36,
                -28.0f, 22.0f, 38.0f, -spin * 1.10f,
                0.84f, 0.32f, 1.00f, 0.44f + 0.34f * intensity, true);

        float beamA = 0.28f + 0.62f * intensity;
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // Faisceaux depuis les 4 arches d'injection basses & hautes (+-2.0, +-1.8, +-2.0)
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 2.0f, -1.85f, sz * 2.0f, 0, 0, 0,
                        0.048f + 0.058f * intensity, 1.00f, 0.54f, 0.12f, beamA);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 2.0f, 1.85f, sz * 2.0f, 0, 0, 0,
                        0.044f + 0.052f * intensity, 0.82f, 0.28f, 1.00f, beamA);
                // Arcs secondaires reliant les piliers d'angle aux arches
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 3.0f, -2.9f, sz * 3.0f, sx * 2.0f, -1.85f, sz * 2.0f,
                        0.030f + 0.028f * intensity, 1.00f, 0.78f, 0.28f, beamA * 0.75f);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 3.0f, 2.9f, sz * 3.0f, sx * 2.0f, 1.85f, sz * 2.0f,
                        0.030f + 0.028f * intensity, 0.88f, 0.45f, 1.00f, beamA * 0.75f);
            }
        }
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin * 1.25f, time, intensity, 2.55f, 1.25f, 0.36f, 0.62f, true, 1.00f, 0.66f, 0.22f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 4.2f, 1.00f, 0.62f, 0.16f);
        }
    }

    // 13. Assembleur transfini 5x5x5 (T10) : tesseract / hypercube 3D holographique + 6 items AE2 en orbite !
    private void renderExtremeAssembler(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float partialTick
    ) {
        // Cube externe rotatif or/cyan
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 1.1f));
        poseStack.mulPose(Axis.XP.rotationDegrees(26.0f + spin * 0.45f));
        MultiblockRenderHelper.renderWireframeCube(poseStack, glow, 1.02f, 0.026f + 0.014f * intensity,
                0.35f, 0.88f, 1.00f, 0.45f + 0.40f * intensity);
        poseStack.popPose();

        // Cube interne contre-rotatif or/violet (effet tesseract 4D !)
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-spin * 1.65f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(35.0f - spin * 0.65f));
        MultiblockRenderHelper.renderWireframeCube(poseStack, glow, 0.70f, 0.022f + 0.012f * intensity,
                1.00f, 0.86f, 0.30f, 0.50f + 0.42f * intensity);
        poseStack.popPose();

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 1.32f, 0.76f, 0.24f, 0.42f, true, 0.50f, 0.90f, 1.00f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 2.1f, 0.55f, 0.92f, 1.00f);
        }
    }

    // 14. Observatoire / Stabilisateur quantique 11x9x11 (T10-T11) : orrery monumental à 4 anneaux + flèche temporelle
    private void renderQuantumStabilizer(
            T be, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.65f, 0.062f, 36,
                30.0f, 0.0f, 18.0f, spin * 1.45f,
                1.00f, 0.84f, 0.26f, 0.54f + 0.34f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 2.30f, 0.070f, 40,
                -38.0f, 22.0f, 46.0f, -spin * 1.05f,
                0.78f, 0.42f, 1.00f, 0.50f + 0.35f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 2.95f, 0.076f, 44,
                16.0f, -25.0f, -28.0f, spin * 0.72f,
                0.44f, 0.88f, 1.00f, 0.44f + 0.34f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 3.55f, 0.068f, 48,
                -14.0f, 42.0f, 12.0f, -spin * 0.48f,
                0.96f, 0.88f, 1.00f, 0.32f + 0.30f * intensity, true);

        // Colonne d'aura temporelle enveloppant les 3 noyaux suspendus + 8 arcs depuis les 4 colonnes internes
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, -2.75f, 0, 0, 2.75f, 0,
                0.74f + 0.20f * intensity + 0.04f * pulse, 0.76f, 0.44f, 1.00f, 0.20f + 0.26f * intensity);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, -3.6f, 0, 0, 3.6f, 0,
                0.16f + 0.12f * intensity, 1.00f, 0.92f, 0.65f, 0.32f + 0.42f * intensity);

        float arcA = 0.24f + 0.56f * intensity;
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 3.0f, -2.2f, sz * 3.0f, 0, 0, 0,
                        0.038f + 0.044f * intensity, 0.82f, 0.48f, 1.00f, arcA);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        sx * 3.0f, 2.2f, sz * 3.0f, 0, 0, 0,
                        0.034f + 0.040f * intensity, 1.00f, 0.84f, 0.28f, arcA);
            }
        }
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 3.05f, 1.45f, 0.42f, 0.68f, true, 0.90f, 0.70f, 1.00f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 5.2f, 0.84f, 0.58f, 1.00f);
        }
    }

    @Override
    public AABB getRenderBoundingBox(T be) {
        Direction back = be.getBlockState().hasProperty(AbstractMachineBlock.FACING)
                ? be.getBlockState().getValue(AbstractMachineBlock.FACING).getOpposite()
                : Direction.SOUTH;
        double cx = be.getBlockPos().getX() + 0.5 + back.getStepX() * style.depthOffset;
        double cy = be.getBlockPos().getY() + style.yOffset;
        double cz = be.getBlockPos().getZ() + 0.5 + back.getStepZ() * style.depthOffset;
        double r = style.boundsRadius;
        return new AABB(cx - r, cy - r, cz - r, cx + r, cy + r, cz + r);
    }

    @Override
    public boolean shouldRenderOffScreen(T be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return ERConfig.multiblockRenderDistance();
    }
}
