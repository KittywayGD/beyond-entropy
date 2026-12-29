package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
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

/**
 * Renderer 3D unifié pilotant les 14 animations signature des multiblocks d'Entropic Research
 * (en complément du renderer monumental dédié de l'Inverseur d'Entropie 9x9x9).
 */
public final class MultiblockVisualRenderer<T extends AbstractMultiblockControllerBlockEntity>
        implements BlockEntityRenderer<T> {

    public enum Style {
        BLAST_FURNACE(1.4f, 1.5f),
        DISTILLATION_TOWER(4.2f, 2.5f),
        CLEANROOM(1.8f, 4.2f),
        PETROCHEMICAL(3.2f, 5.2f),
        PHOTOLITHOGRAPHY(3.2f, 4.8f),
        CONVERGENCE(4.2f, 5.2f),
        CRYOGENIC(3.2f, 6.2f),
        PLASMA(6.0f, 5.2f),
        BIOREACTOR(4.2f, 6.2f),
        PARTICLE_ACCELERATOR(3.4f, 14.5f),
        EXOTIC_FORGE(11.0f, 9.2f),
        FUSION_CHAMBER(12.5f, 12.0f),
        EXTREME_ASSEMBLER(9.0f, 14.0f),
        QUANTUM_STABILIZER(17.5f, 14.5f);

        final float bootHalfHeight;
        final float bootScanRadius;

        Style(float bootHalfHeight, float bootScanRadius) {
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

        Direction facing = be.getBlockState().getValue(AbstractMachineBlock.FACING);
        Vec3 center = be.getPattern().resolvePrimaryCenterOffset(facing);
        float cx = (float) center.x;
        float cy = (float) center.y;
        float cz = (float) center.z;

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
                case CLEANROOM -> renderCleanroom(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working);
                case PETROCHEMICAL -> renderPetrochemical(be, facing, center, poseStack, glow, spin, time, intensity, working, partialTick);
                case PHOTOLITHOGRAPHY -> renderPhotolithography(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working);
                case CONVERGENCE -> renderConvergence(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse);
                case CRYOGENIC -> renderCryogenic(be, facing, center, poseStack, glow, spin, time, intensity, working);
                case PLASMA -> renderPlasma(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse);
                case BIOREACTOR -> renderBioreactor(be, facing, center, poseStack, glow, spin, time, intensity, working);
                case PARTICLE_ACCELERATOR -> renderParticleAccelerator(be, facing, center, poseStack, glow, spin, time, intensity, working, pulse, partialTick);
                case EXOTIC_FORGE -> renderExoticForge(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse);
                case FUSION_CHAMBER -> renderFusionChamber(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
                case EXTREME_ASSEMBLER -> renderExtremeAssembler(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, partialTick);
                case QUANTUM_STABILIZER -> renderQuantumStabilizer(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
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

    // 2. Tour de distillation 5x9x5 : anneaux de vapeur fractionnée montant le long des 3 étages + conduites
    private void renderDistillationTower(
            PoseStack poseStack, VertexConsumer glow,
            float time, float intensity, boolean working
    ) {
        if (!working && intensity < 0.05f) return;
        for (int i = 0; i < 4; i++) {
            float cycle = ((time * 0.032f + i / 4.0f) % 1.0f);
            float y = -2.8f + cycle * 6.0f;
            float fade = Mth.sin(cycle * (float) Math.PI) * intensity;
            poseStack.pushPose();
            poseStack.translate(0.0f, y, 0.0f);
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.22f, 0.56f, 20, time, 0.02f,
                    0.35f, 0.92f, 0.96f, 0.45f * fade,
                    0.96f, 0.80f, 0.28f, 0.14f * fade);
            poseStack.popPose();
        }
    }

    // 3. Salle blanche horizontale 9x4x7 : rideaux laminaires + 2 postes wafer actifs
    private void renderCleanroom(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        float curtainAlpha = 0.12f + 0.20f * intensity;
        List<Vec3> stations = be.getPattern().resolveAnchorOffsets("station", facing);
        for (Vec3 st : stations) {
            float sx = (float) (st.x - center.x);
            float sy = (float) (st.y - center.y);
            float sz = (float) (st.z - center.z);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    sx, sy + 1.0f, sz, sx, sy - 0.6f, sz,
                    0.04f + 0.02f * intensity, 0.42f, 0.94f, 1.00f, curtainAlpha * 1.4f);
            poseStack.pushPose();
            poseStack.translate(sx, sy - 0.2f + Mth.sin(time * 0.09f) * 0.05f, sz);
            poseStack.mulPose(Axis.YP.rotationDegrees(spin * 0.9f));
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.05f, 0.52f, 20, 0.0f, 0.0f,
                    0.75f, 0.96f, 1.00f, 0.32f + 0.35f * intensity,
                    0.22f, 0.78f, 0.98f, 0.18f + 0.25f * intensity);
            poseStack.popPose();
        }

        if (working || intensity > 0.08f) {
            float sweep = Mth.sin(time * 0.18f) * 2.4f;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    sweep, 0.85f, -1.2f, sweep, 0.85f, 1.2f,
                    0.030f, 0.20f, 0.95f, 1.00f, 0.52f * intensity);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 1.45f, 0.70f, 0.14f, 0.42f, true, 0.35f, 0.90f, 1.0f);
    }

    // 4. Raffinerie pétrochimique asymétrique 11x7x7 : réacteur central + flux le long des conduites inter-modules
    private void renderPetrochemical(
            T be, Direction facing, Vec3 center, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float partialTick
    ) {
        float alpha = 0.26f + 0.54f * intensity;
        for (int i = 0; i < 3; i++) {
            float cycle = ((time * (working ? 0.045f : 0.014f) + i / 3.0f) % 1.0f);
            float y = -1.5f + cycle * 3.0f;
            float env = Mth.sin(cycle * (float) Math.PI);
            poseStack.pushPose();
            poseStack.translate(0.0f, y, 0.0f);
            MultiblockRenderHelper.renderGyroRing(poseStack, glow, 0.92f, 0.042f, 24,
                    0.0f, 0.0f, 0.0f, spin * (i % 2 == 0 ? 1.1f : -1.1f),
                    i == 1 ? 0.22f : 1.00f, i == 1 ? 0.85f : 0.58f, i == 1 ? 0.92f : 0.12f,
                    alpha * (0.4f + 0.6f * env), false);
            poseStack.popPose();
        }
        // Flux lumineux reliant le module gauche (préparation) -> réacteur central -> module droit (séparation)
        List<Vec3> lefts = be.getPattern().resolveAnchorOffsets("module_left", facing);
        List<Vec3> rights = be.getPattern().resolveAnchorOffsets("module_right", facing);
        if (!lefts.isEmpty()) {
            Vec3 l = lefts.getFirst().subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) l.x, (float) l.y + 1.2f, (float) l.z, 0, 0.8f, 0,
                    0.045f + 0.03f * intensity, 1.00f, 0.60f, 0.14f, 0.25f + 0.55f * intensity);
        }
        if (!rights.isEmpty()) {
            Vec3 r = rights.getFirst().subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    0, 1.4f, 0, (float) r.x, (float) r.y + 1.4f, (float) r.z,
                    0.045f + 0.03f * intensity, 0.22f, 0.88f, 0.96f, 0.25f + 0.55f * intensity);
        }
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 2.4f, 1.0f, 0.62f, 0.16f);
        }
    }

    // 5. Chaîne optique de photolithographie 7x7x11 : faisceau EUV source -> colonne de lentilles -> balayage wafer
    private void renderPhotolithography(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        StructuralTier tier = be.getStructuralTier();
        float lr, lg, lb;
        if (tier.level() >= StructuralTier.T11_TRANSFINITE.level()) {
            lr = 1.00f; lg = 0.86f; lb = 0.25f;
        } else if (tier.level() >= StructuralTier.T9_DRACONIC.level()) {
            lr = 1.00f; lg = 0.45f; lb = 0.14f;
        } else if (tier.level() >= StructuralTier.T7_SUPERCONDUCTING.level()) {
            lr = 0.52f; lg = 0.48f; lb = 1.00f;
        } else {
            lr = 0.18f; lg = 0.90f; lb = 1.00f;
        }

        List<Vec3> sources = be.getPattern().resolveAnchorOffsets("source", facing);
        List<Vec3> lenses = be.getPattern().resolveAnchorOffsets("lens", facing);
        Vec3 lensRel = lenses.isEmpty() ? new Vec3(0, 2.0, 0) : lenses.getFirst().subtract(center);
        float beamW = 0.028f + 0.040f * intensity;
        float beamA = 0.28f + 0.68f * intensity;

        if (!sources.isEmpty()) {
            Vec3 srcRel = sources.getFirst().subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) srcRel.x, (float) srcRel.y, (float) srcRel.z,
                    (float) lensRel.x, (float) lensRel.y + 0.6f, (float) lensRel.z,
                    beamW * 1.15f, lr, lg, lb, beamA);
        }

        poseStack.pushPose();
        poseStack.translate(0.0f, -0.55f, 0.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 1.4f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.02f, 0.78f, 24, 0.0f, 0.0f,
                lr, lg, lb, 0.40f + 0.35f * intensity,
                0.85f, 0.95f, 1.00f, 0.20f + 0.25f * intensity);
        if (be.getClientDisplayItemCount() > 0) {
            ItemStack wafer = be.getClientDisplayItem(0);
            if (!wafer.isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(0.0f, 0.14f, 0.0f);
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
                poseStack.scale(0.72f, 0.72f, 0.72f);
                itemRenderer.renderStatic(wafer, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, poseStack, bufferSource, be.getLevel(), 0);
                poseStack.popPose();
            }
        }
        poseStack.popPose();

        float fx = working ? Mth.sin(time * 0.42f) * 0.48f : 0.0f;
        float fz = working ? Mth.cos(time * 0.63f) * 0.48f : 0.0f;
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                (float) lensRel.x, (float) lensRel.y, (float) lensRel.z,
                fx, -0.52f, fz, beamW, lr, lg, lb, beamA);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                (float) lensRel.x, (float) lensRel.y, (float) lensRel.z,
                fx, -0.52f, fz, beamW * 0.42f, 1.0f, 1.0f, 1.0f, beamA);

        poseStack.pushPose();
        poseStack.translate(fx, -0.50f, fz);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.10f + 0.09f * intensity, 6, 10, 1.0f, 0.98f, 0.90f, 0.50f + 0.45f * intensity);
        poseStack.popPose();
    }

    // 6. Sanctuaire de convergence arcanique 11x9x11 : flux Mana/Source depuis les 4 obélisques vers le Focus
    private void renderConvergence(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse
    ) {
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.85f, 0.056f, 32,
                28.0f, 0.0f, 18.0f, spin * 1.3f,
                0.20f, 0.92f, 0.58f, 0.45f + 0.35f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 2.35f, 0.062f, 32,
                -32.0f, 20.0f, -24.0f, -spin * 1.05f,
                0.76f, 0.34f, 1.00f, 0.45f + 0.35f * intensity, true);

        float beamA = 0.24f + 0.56f * intensity;
        List<Vec3> obelisks = be.getPattern().resolveAnchorOffsets("obelisk", facing);
        for (int i = 0; i < obelisks.size(); i++) {
            Vec3 ob = obelisks.get(i).subtract(center);
            boolean mana = (i == 0 || i == 3);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) ob.x, (float) ob.y, (float) ob.z, 0.0f, 0.0f, 0.0f,
                    0.045f + 0.040f * intensity,
                    mana ? 0.20f : 0.78f, mana ? 0.92f : 0.36f, mana ? 0.62f : 1.00f, beamA);
        }
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.85f + 0.22f * intensity + 0.04f * pulse, 10, 14,
                0.76f, 0.42f, 1.00f, 0.18f + 0.24f * intensity);
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 2.15f, 0.95f, 0.24f, 0.52f, true, 0.78f, 0.45f, 1.00f);
    }

    // 7. Centrale cryogénique à cuves jumelles 13x7x9 : vortex glacés dans les 2 cuves + transfert échangeur
    private void renderCryogenic(
            T be, Direction facing, Vec3 center, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        float alpha = 0.28f + 0.52f * intensity;
        List<Vec3> tanks = be.getPattern().resolveAnchorOffsets("tank", facing);
        for (Vec3 t : tanks) {
            Vec3 rel = t.subtract(center);
            poseStack.pushPose();
            poseStack.translate(rel.x, rel.y, rel.z);
            for (int i = 0; i < 3; i++) {
                float cycle = 1.0f - ((time * (working ? 0.042f : 0.015f) + i / 3.0f) % 1.0f);
                float y = -1.6f + cycle * 3.2f;
                float env = Mth.sin(cycle * (float) Math.PI);
                poseStack.pushPose();
                poseStack.translate(0.0f, y, 0.0f);
                MultiblockRenderHelper.renderGyroRing(poseStack, glow, 1.15f, 0.045f, 24,
                        0.0f, 0.0f, 0.0f, (i % 2 == 0 ? 1.0f : -1.0f) * spin * 0.9f,
                        0.42f, 0.88f, 1.00f, alpha * (0.4f + 0.6f * env), false);
                poseStack.popPose();
            }
            poseStack.popPose();
            // Conduite lumineuse glacée reliant la cuve à l'échangeur central
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) rel.x, (float) rel.y + 1.4f, (float) rel.z, 0.0f, 1.4f, 0.0f,
                    0.055f + 0.03f * intensity, 0.52f, 0.92f, 1.00f, 0.24f + 0.45f * intensity);
        }
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, -1.6f, 0, 0, 1.6f, 0,
                0.72f + 0.14f * intensity, 0.48f, 0.88f, 1.00f, 0.14f + 0.18f * intensity);
    }

    // 8. Synthétiseur à plasma électromagnétique vertical 11x13x11 : colonne tendue entre les 2 bobines
    private void renderPlasma(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse
    ) {
        List<Vec3> bot = be.getPattern().resolveAnchorOffsets("coil_bottom", facing);
        List<Vec3> top = be.getPattern().resolveAnchorOffsets("coil_top", facing);
        float y0 = bot.isEmpty() ? -3.5f : (float) (bot.getFirst().y - center.y);
        float y1 = top.isEmpty() ? 3.5f : (float) (top.getFirst().y - center.y);

        // Colonne de plasma tendue entre les deux solénoïdes
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, y0, 0, 0, y1, 0,
                0.34f + 0.28f * intensity + 0.04f * pulse, 0.18f, 0.86f, 1.00f, 0.36f + 0.46f * intensity);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, y0, 0, 0, y1, 0,
                0.14f + 0.12f * intensity, 0.94f, 0.98f, 1.00f, 0.55f + 0.40f * intensity);

        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.05f + 0.32f * intensity + 0.06f * pulse, 10, 16,
                0.18f, 0.84f, 1.00f, 0.28f + 0.34f * intensity);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 2.20f, 0.064f, 32,
                32.0f, 0.0f, -20.0f, spin * 1.9f,
                0.24f, 0.90f, 1.00f, 0.50f + 0.35f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 2.65f, 0.064f, 32,
                -36.0f, 26.0f, 24.0f, -spin * 1.5f,
                0.76f, 0.38f, 1.00f, 0.42f + 0.34f * intensity, true);

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 2.35f, 1.10f, 0.25f, 0.54f, true, 0.30f, 0.92f, 1.00f);
    }

    // 9. Dôme Bioréacteur technomagique 13x9x13 : double hélice ADN + impulsions de biomasse depuis les 4 pods
    private void renderBioreactor(
            T be, Direction facing, Vec3 center, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working
    ) {
        float phase = (float) Math.toRadians(spin * 1.4f);
        float alpha = 0.38f + 0.48f * intensity;
        MultiblockRenderHelper.renderDoubleHelix(poseStack, glow,
                1.35f, 4.4f, 2.2f, 32, phase,
                0.048f + 0.022f * intensity, true,
                0.18f, 0.92f, 0.58f,
                0.76f, 0.36f, 1.00f,
                alpha);
        List<Vec3> pods = be.getPattern().resolveAnchorOffsets("pod", facing);
        for (Vec3 pod : pods) {
            Vec3 rel = pod.subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) rel.x, (float) rel.y, (float) rel.z, 0.0f, -1.2f, 0.0f,
                    0.048f + 0.030f * intensity, 0.22f, 0.94f, 0.54f, 0.24f + 0.46f * intensity);
        }
        poseStack.pushPose();
        poseStack.translate(0.0f, -2.2f, 0.0f);
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 1.2f, 2.6f, 32, time, 0.02f,
                0.18f, 0.88f, 0.55f, 0.28f + 0.25f * intensity,
                0.18f, 0.88f, 0.55f, 0.0f);
        poseStack.popPose();
    }

    // 10. Synchrotron 31x7x31 (T7-T8) : faisceau relativiste rayon 12.5 + 8 aimants + chambre de collision !
    private void renderParticleAccelerator(
            T be, Direction facing, Vec3 center, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        float torusR = 12.5f;
        boolean light = ERConfig.lightweightRenderMode();
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, torusR - 0.36f, torusR + 0.36f, light ? 40 : 72, time, 0.015f,
                0.30f, 0.78f, 1.00f, 0.34f + 0.44f * intensity,
                0.58f, 0.34f, 1.00f, 0.10f + 0.26f * intensity);

        int bunches = light ? 4 : 8;
        float beamSpeed = working ? (spin * 7.8f) : (spin * 1.6f);
        for (int p = 0; p < bunches; p++) {
            float headRad = (float) Math.toRadians(beamSpeed + (360.0f * p) / bunches);
            float hx = Mth.cos(headRad) * torusR;
            float hz = Mth.sin(headRad) * torusR;
            poseStack.pushPose();
            poseStack.translate(hx, 0.0f, hz);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.34f + 0.22f * intensity, 6, 10,
                    0.88f, 0.97f, 1.00f, 0.70f + 0.30f * intensity);
            poseStack.popPose();

            int trail = light ? 4 : 7;
            for (int seg = 0; seg < trail; seg++) {
                float a0 = headRad - seg * 0.055f;
                float a1 = headRad - (seg + 1) * 0.055f;
                float fade = (1.0f - seg / (float) trail) * (0.48f + 0.50f * intensity);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        Mth.cos(a0) * torusR, 0.0f, Mth.sin(a0) * torusR,
                        Mth.cos(a1) * torusR, 0.0f, Mth.sin(a1) * torusR,
                        (0.18f + 0.10f * intensity) * (1.0f - seg * 0.11f),
                        0.40f, 0.86f, 1.00f, fade);
            }
        }

        // Halos sur les 8 stations magnétiques + flash dans la chambre de collision
        List<Vec3> magnets = be.getPattern().resolveAnchorOffsets("magnet", facing);
        for (Vec3 m : magnets) {
            Vec3 rel = m.subtract(center);
            poseStack.pushPose();
            poseStack.translate(rel.x, rel.y, rel.z);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.85f + 0.25f * intensity + 0.04f * pulse, 6, 10,
                    0.38f, 0.62f, 1.00f, 0.20f + 0.26f * intensity);
            poseStack.popPose();
        }
        List<Vec3> collisions = be.getPattern().resolveAnchorOffsets("collision", facing);
        if (!collisions.isEmpty() && (working || be.isBurstActive())) {
            Vec3 col = collisions.getFirst().subtract(center);
            poseStack.pushPose();
            poseStack.translate(col.x, col.y, col.z);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.25f + 0.70f * intensity + 0.12f * pulse, 10, 14,
                    0.75f, 0.94f, 1.00f, 0.35f + 0.45f * intensity);
            if (be.isBurstActive()) {
                MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 7.5f, 0.45f, 0.86f, 1.00f);
            }
            poseStack.popPose();
        }
    }

    // 11. Creuset vertical Forge de matière exotique 19x23x19 (T8-T9) : injection verticale -> creuset suspendu
    private void renderExoticForge(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse
    ) {
        List<Vec3> topInj = be.getPattern().resolveAnchorOffsets("injector_top", facing);
        List<Vec3> botCruc = be.getPattern().resolveAnchorOffsets("crucible_bottom", facing);
        float yTop = topInj.isEmpty() ? 8.0f : (float) (topInj.getFirst().y - center.y);
        float yBot = botCruc.isEmpty() ? -4.5f : (float) (botCruc.getFirst().y - center.y);

        // Jet vertical de matière exotique versé depuis la tête d'injection sommitale dans le creuset
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yTop, 0, 0, yBot, 0,
                0.42f + 0.34f * intensity + 0.05f * pulse, 1.00f, 0.48f, 0.10f, 0.38f + 0.48f * intensity);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yTop, 0, 0, yBot, 0,
                0.18f + 0.14f * intensity, 1.00f, 0.94f, 0.60f, 0.55f + 0.40f * intensity);

        float phase = (float) Math.toRadians(spin * 1.8f);
        MultiblockRenderHelper.renderDoubleHelix(poseStack, glow,
                2.20f, 7.2f, 2.5f, 32, phase,
                0.068f + 0.036f * intensity, false,
                1.00f, 0.44f, 0.10f,
                1.00f, 0.86f, 0.28f,
                0.42f + 0.48f * intensity);

        // Faisceaux de compression depuis les 4 bras porteurs géants vers le creuset
        List<Vec3> arms = be.getPattern().resolveAnchorOffsets("arm", facing);
        for (Vec3 arm : arms) {
            Vec3 rel = arm.subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) rel.x, (float) rel.y, (float) rel.z, 0, 0, 0,
                    0.065f + 0.055f * intensity, 1.00f, 0.62f, 0.16f, 0.24f + 0.52f * intensity);
        }

        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.45f + 0.45f * intensity + 0.08f * pulse, 10, 16,
                1.00f, 0.66f, 0.18f, 0.26f + 0.32f * intensity);
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 3.2f, 1.5f, 0.35f, 0.72f, true, 1.00f, 0.56f, 0.14f);
    }

    // 12. Cathédrale de fusion draconique 21x27x33 (T9) : 8 injecteurs de nef -> noyau draconique central
    private void renderFusionChamber(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.65f + 0.55f * intensity + 0.09f * pulse, 12, 18,
                1.00f, 0.52f, 0.12f, 0.32f + 0.42f * intensity);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 2.35f + 0.65f * intensity, 10, 14,
                0.86f, 0.28f, 1.00f, 0.15f + 0.24f * intensity);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 3.25f, 0.095f, 36,
                32.0f, 0.0f, -24.0f, spin * 1.65f,
                1.00f, 0.66f, 0.16f, 0.54f + 0.34f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 4.35f, 0.088f, 40,
                -28.0f, 22.0f, 38.0f, -spin * 1.10f,
                0.84f, 0.32f, 1.00f, 0.44f + 0.34f * intensity, true);

        float beamA = 0.28f + 0.64f * intensity;
        List<Vec3> injectors = be.getPattern().resolveAnchorOffsets("injector", facing);
        for (int i = 0; i < injectors.size(); i++) {
            Vec3 rel = injectors.get(i).subtract(center);
            boolean warm = (i % 2 == 0);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) rel.x, (float) rel.y, (float) rel.z, 0, 0, 0,
                    0.075f + 0.085f * intensity,
                    warm ? 1.00f : 0.84f, warm ? 0.56f : 0.30f, warm ? 0.14f : 1.00f, beamA);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) rel.x, (float) rel.y, (float) rel.z, 0, 0, 0,
                    0.032f + 0.035f * intensity, 1.00f, 0.96f, 0.85f, beamA);
        }
        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin * 1.25f, time, intensity, 4.4f, 2.0f, 0.55f, 0.92f, true, 1.00f, 0.66f, 0.22f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 8.5f, 1.00f, 0.62f, 0.16f);
        }
    }

    // 13. Plateforme Assembleur transfini 31x19x31 (T10) : tesseract 4D colossal + 12 faisceaux d'injecteurs
    private void renderExtremeAssembler(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float partialTick
    ) {
        // Grand hypercube externe rotatif cyan/or
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 0.95f));
        poseStack.mulPose(Axis.XP.rotationDegrees(26.0f + spin * 0.38f));
        MultiblockRenderHelper.renderWireframeCube(poseStack, glow, 3.85f, 0.075f + 0.045f * intensity,
                0.35f, 0.88f, 1.00f, 0.45f + 0.42f * intensity);
        poseStack.popPose();

        // Cube interne contre-rotatif or/violet (tesseract 4D géant !)
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-spin * 1.45f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(35.0f - spin * 0.55f));
        MultiblockRenderHelper.renderWireframeCube(poseStack, glow, 2.35f, 0.062f + 0.036f * intensity,
                1.00f, 0.86f, 0.30f, 0.52f + 0.42f * intensity);
        poseStack.popPose();

        // Faisceaux d'assemblage depuis les stations périphériques & cadres brisés
        List<Vec3> injectors = be.getPattern().resolveAnchorOffsets("injector", facing);
        float beamA = 0.22f + 0.56f * intensity;
        for (int i = 0; i < injectors.size(); i++) {
            Vec3 rel = injectors.get(i).subtract(center);
            boolean gold = (i % 2 == 0);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) rel.x, (float) rel.y, (float) rel.z, 0, 0, 0,
                    0.052f + 0.052f * intensity,
                    gold ? 1.00f : 0.38f, gold ? 0.84f : 0.86f, gold ? 0.28f : 1.00f, beamA);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 4.8f, 2.2f, 0.55f, 1.05f, true, 0.50f, 0.90f, 1.00f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 10.5f, 0.55f, 0.92f, 1.00f);
        }
    }

    // 14. Observatoire & Flèche temporelle 31x37x31 (T10-T11) : grande cage armillaire gyroscopique + flèche verticale
    private void renderQuantumStabilizer(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        boolean light = ERConfig.lightweightRenderMode();
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 4.2f, 0.11f, light ? 28 : 44,
                30.0f, 0.0f, 18.0f, spin * 1.35f,
                1.00f, 0.84f, 0.26f, 0.54f + 0.34f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 5.6f, 0.12f, light ? 30 : 48,
                -38.0f, 22.0f, 46.0f, -spin * 0.98f,
                0.78f, 0.42f, 1.00f, 0.50f + 0.35f * intensity, true);
        if (!light) {
            MultiblockRenderHelper.renderGyroRing(poseStack, glow, 7.0f, 0.13f, 52,
                    16.0f, -25.0f, -28.0f, spin * 0.68f,
                    0.44f, 0.88f, 1.00f, 0.44f + 0.34f * intensity, true);
            MultiblockRenderHelper.renderGyroRing(poseStack, glow, 8.2f, 0.11f, 56,
                    -14.0f, 42.0f, 12.0f, -spin * 0.44f,
                    0.96f, 0.88f, 1.00f, 0.32f + 0.30f * intensity, true);
        }

        // Flèche temporelle verticale continue de la base au sommet (y=4.5 -> y=36.5)
        List<Vec3> base = be.getPattern().resolveAnchorOffsets("spire_base", facing);
        List<Vec3> tip = be.getPattern().resolveAnchorOffsets("spire_tip", facing);
        float yBase = base.isEmpty() ? -19.5f : (float) (base.getFirst().y - center.y);
        float yTip = tip.isEmpty() ? 12.5f : (float) (tip.getFirst().y - center.y);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yBase, 0, 0, yTip, 0,
                0.78f + 0.32f * intensity + 0.06f * pulse, 0.76f, 0.44f, 1.00f, 0.22f + 0.28f * intensity);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yBase, 0, 0, yTip, 0,
                0.24f + 0.16f * intensity, 1.00f, 0.94f, 0.75f, 0.42f + 0.44f * intensity);

        // Arcs depuis les 4 pylônes courbes vers le cœur de l'observatoire
        float arcA = 0.26f + 0.56f * intensity;
        List<Vec3> pylons = be.getPattern().resolveAnchorOffsets("pylon", facing);
        for (Vec3 p : pylons) {
            Vec3 rel = p.subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) rel.x, (float) rel.y, (float) rel.z, 0, 0, 0,
                    0.075f + 0.075f * intensity, 0.82f, 0.48f, 1.00f, arcA);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 5.8f, 2.6f, 0.65f, 1.10f, true, 0.90f, 0.70f, 1.00f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderBurstShockwave(poseStack, glow, be.getInterpolatedBurstProgress(partialTick), 12.0f, 0.84f, 0.58f, 1.00f);
        }
    }

    @Override
    public AABB getRenderBoundingBox(T be) {
        Direction facing = be.getBlockState().hasProperty(AbstractMachineBlock.FACING)
                ? be.getBlockState().getValue(AbstractMachineBlock.FACING)
                : Direction.SOUTH;
        return be.getPattern().computeRenderBounds(be.getBlockPos(), facing, 4.0);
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
