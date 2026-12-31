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
                case EXOTIC_FORGE -> renderExoticForge(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
                case FUSION_CHAMBER -> renderFusionChamber(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
                case EXTREME_ASSEMBLER -> renderExtremeAssembler(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
                case QUANTUM_STABILIZER -> renderQuantumStabilizer(be, facing, center, poseStack, bufferSource, glow, spin, time, intensity, working, pulse, partialTick);
            }
            poseStack.popPose();
        }

        // Onde de choc de verrouillage universelle au clac final pour les multiblocks sans burst dédié
        if (!booting && be.isBurstActive()
                && style != Style.PARTICLE_ACCELERATOR
                && style != Style.EXOTIC_FORGE
                && style != Style.FUSION_CHAMBER
                && style != Style.EXTREME_ASSEMBLER
                && style != Style.QUANTUM_STABILIZER) {
            MultiblockRenderHelper.renderBurstShockwave(
                    poseStack, bufferSource.getBuffer(RenderType.lightning()),
                    be.getInterpolatedBurstProgress(partialTick),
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

    // 10. Synchrotron 31x7x31 (T7-T8) : double faisceau relativiste ultra-rapide + 8 aimants pulsants + éclairs de collision !
    private void renderParticleAccelerator(
            T be, Direction facing, Vec3 center, PoseStack poseStack, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        float torusR = 12.5f;
        boolean light = ERConfig.lightweightRenderMode();
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, torusR - 0.44f, torusR + 0.44f, light ? 40 : 72, time, 0.02f,
                0.30f, 0.82f, 1.00f, 0.36f + 0.46f * intensity,
                0.68f, 0.32f, 1.00f, 0.14f + 0.30f * intensity);

        // Vitesse relativiste ~4x plus rapide !
        int bunches = light ? 4 : 8;
        float beamSpeed = working ? (spin * 28.0f + time * 24.0f) : (spin * 8.0f + time * 7.5f);
        int trail = light ? 6 : 12;
        for (int p = 0; p < bunches; p++) {
            float headRad = (float) Math.toRadians(beamSpeed + (360.0f * p) / bunches);
            float hx = Mth.cos(headRad) * torusR;
            float hz = Mth.sin(headRad) * torusR;
            poseStack.pushPose();
            poseStack.translate(hx, 0.0f, hz);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.38f + 0.24f * intensity, 6, 10,
                    0.90f, 0.98f, 1.00f, 0.74f + 0.26f * intensity);
            poseStack.popPose();

            for (int seg = 0; seg < trail; seg++) {
                float a0 = headRad - seg * 0.048f;
                float a1 = headRad - (seg + 1) * 0.048f;
                float fade = (1.0f - seg / (float) trail) * (0.54f + 0.46f * intensity);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        Mth.cos(a0) * torusR, 0.0f, Mth.sin(a0) * torusR,
                        Mth.cos(a1) * torusR, 0.0f, Mth.sin(a1) * torusR,
                        (0.20f + 0.12f * intensity) * (1.0f - seg * 0.068f),
                        0.36f, 0.88f, 1.00f, fade);
            }
        }

        // Second faisceau d'antimatière contre-rotatif (violet/magenta) fonçant en sens inverse !
        if (!light) {
            int antiBunches = 6;
            float antiSpeed = -(working ? (spin * 25.0f + time * 21.0f) : (spin * 6.5f + time * 6.0f));
            for (int p = 0; p < antiBunches; p++) {
                float headRad = (float) Math.toRadians(antiSpeed + (360.0f * p) / antiBunches);
                poseStack.pushPose();
                poseStack.translate(Mth.cos(headRad) * torusR, 0.18f, Mth.sin(headRad) * torusR);
                MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.30f + 0.18f * intensity, 5, 8,
                        1.00f, 0.62f, 1.00f, 0.65f + 0.32f * intensity);
                poseStack.popPose();
                for (int seg = 0; seg < 8; seg++) {
                    float a0 = headRad + seg * 0.048f;
                    float a1 = headRad + (seg + 1) * 0.048f;
                    float fade = (1.0f - seg / 8.0f) * (0.44f + 0.48f * intensity);
                    MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                            Mth.cos(a0) * torusR, 0.18f, Mth.sin(a0) * torusR,
                            Mth.cos(a1) * torusR, 0.18f, Mth.sin(a1) * torusR,
                            (0.14f + 0.09f * intensity) * (1.0f - seg * 0.10f),
                            0.86f, 0.30f, 1.00f, fade);
                }
            }
        }

        // Halos & anneaux électromagnétiques pulsants sur les 8 stations magnétiques + éclairs dans la chambre de collision
        List<Vec3> magnets = be.getPattern().resolveAnchorOffsets("magnet", facing);
        for (int i = 0; i < magnets.size(); i++) {
            Vec3 rel = magnets.get(i).subtract(center);
            float magWave = 0.5f + 0.5f * Mth.sin(time * (working ? 0.55f : 0.18f) - i * 0.85f);
            poseStack.pushPose();
            poseStack.translate(rel.x, rel.y, rel.z);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.85f + 0.35f * intensity + 0.22f * magWave, 6, 10,
                    0.38f, 0.72f, 1.00f, 0.22f + 0.34f * magWave * (0.4f + 0.6f * intensity));
            if (!light) {
                MultiblockRenderHelper.renderFlatRing(poseStack, glow, 1.05f, 1.65f + 0.35f * magWave, 16, time, 0.03f,
                        0.42f, 0.90f, 1.00f, 0.25f + 0.40f * magWave * intensity,
                        0.78f, 0.36f, 1.00f, 0.0f);
            }
            poseStack.popPose();
        }
        List<Vec3> collisions = be.getPattern().resolveAnchorOffsets("collision", facing);
        if (!collisions.isEmpty() && (working || be.isBurstActive())) {
            Vec3 col = collisions.getFirst().subtract(center);
            float cxCol = (float) col.x, cyCol = (float) col.y, czCol = (float) col.z;
            poseStack.pushPose();
            poseStack.translate(cxCol, cyCol, czCol);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.35f + 0.80f * intensity + 0.16f * pulse, 10, 14,
                    0.78f, 0.95f, 1.00f, 0.38f + 0.48f * intensity);
            if (!light && working) {
                int cTick = (int) (time * 0.8f);
                MultiblockRenderHelper.renderLightningArc(poseStack, glow,
                        -2.2f, 0.0f, 0.0f, 2.2f, 0.0f, 0.0f,
                        6, 0.55f, 0.055f, cTick * 17,
                        0.42f, 0.92f, 1.00f, 0.55f + 0.40f * intensity);
                MultiblockRenderHelper.renderLightningArc(poseStack, glow,
                        0.0f, 0.0f, -2.2f, 0.0f, 0.0f, 2.2f,
                        6, 0.55f, 0.055f, cTick * 29 + 11,
                        0.88f, 0.36f, 1.00f, 0.50f + 0.40f * intensity);
            }
            if (be.isBurstActive()) {
                MultiblockRenderHelper.renderDualAxisShockwave(poseStack, glow,
                        be.getInterpolatedBurstProgress(partialTick), 8.5f,
                        0.42f, 0.90f, 1.00f, 0.88f, 0.34f, 1.00f);
            }
            poseStack.popPose();
        }
    }

    // 11. Creuset vertical Forge de matière exotique 19x23x19 (T8-T9) : injection en ondes + anneaux magnétiques + arcs plasma
    private void renderExoticForge(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        boolean light = ERConfig.lightweightRenderMode();
        List<Vec3> topInj = be.getPattern().resolveAnchorOffsets("injector_top", facing);
        List<Vec3> botCruc = be.getPattern().resolveAnchorOffsets("crucible_bottom", facing);
        float yTop = topInj.isEmpty() ? 8.0f : (float) (topInj.getFirst().y - center.y);
        float yBot = botCruc.isEmpty() ? -4.5f : (float) (botCruc.getFirst().y - center.y);

        // Jet vertical bi-couche de matière exotique versé depuis la tête d'injection sommitale dans le creuset
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yTop, 0, 0, yBot, 0,
                0.44f + 0.36f * intensity + 0.06f * pulse, 1.00f, 0.46f, 0.08f, 0.38f + 0.48f * intensity);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yTop, 0, 0, yBot, 0,
                0.18f + 0.16f * intensity, 1.00f, 0.95f, 0.68f, 0.58f + 0.40f * intensity);

        // 4 anneaux de compression thermique descendant le long de la colonne d'injection vers le creuset
        int waveCount = light ? 2 : 4;
        float flowSpeed = working ? 0.048f : 0.016f;
        for (int i = 0; i < waveCount; i++) {
            float t = (time * flowSpeed + i / (float) waveCount) % 1.0f;
            float wy = Mth.lerp(t, yTop - 0.5f, yBot + 0.5f);
            float env = Mth.sin(t * (float) Math.PI);
            float rIn = 0.70f + 0.95f * env;
            poseStack.pushPose();
            poseStack.translate(0.0f, wy, 0.0f);
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, rIn, rIn + 0.48f, 28, time, 0.04f,
                    1.00f, 0.88f, 0.38f, (0.36f + 0.44f * intensity) * env,
                    1.00f, 0.36f, 0.06f, 0.06f * env);
            poseStack.popPose();
        }

        // Double hélice incandescente entourant le flux vertical
        float phase = (float) Math.toRadians(spin * 2.0f);
        MultiblockRenderHelper.renderDoubleHelix(poseStack, glow,
                2.25f, 7.8f, 2.75f, light ? 18 : 36, phase,
                0.072f + 0.038f * intensity, false,
                1.00f, 0.42f, 0.08f,
                1.00f, 0.88f, 0.30f,
                0.44f + 0.48f * intensity);

        // 2 anneaux gyroscopiques de confinement magnétique autour du creuset suspendu
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 2.55f, 0.082f, 32,
                24.0f, 0.0f, -18.0f, spin * 1.85f,
                1.00f, 0.62f, 0.14f, 0.48f + 0.38f * intensity, true);
        if (!light) {
            MultiblockRenderHelper.renderGyroRing(poseStack, glow, 3.35f, 0.074f, 36,
                    -30.0f, 20.0f, 28.0f, -spin * 1.25f,
                    1.00f, 0.88f, 0.32f, 0.38f + 0.36f * intensity, true);
            // Halo équatorial incandescent du creuset
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(spin * 0.9f));
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, 1.45f, 3.10f, 32, time, 0.05f,
                    1.00f, 0.90f, 0.50f, 0.28f + 0.30f * intensity,
                    1.00f, 0.38f, 0.06f, 0.0f);
            poseStack.popPose();
        }

        // Faisceaux de compression + paquets d'énergie + arcs plasma crépitants sur TOUTE la structure des 4 bras porteurs !
        List<Vec3> arms = be.getPattern().resolveAnchorOffsets("arm", facing);
        List<Vec3> feet = be.getPattern().resolveAnchorOffsets("foot", facing);
        List<Vec3> crownCorners = be.getPattern().resolveAnchorOffsets("crown_corner", facing);
        List<Vec3> basins = be.getPattern().resolveAnchorOffsets("basin", facing);
        Vec3 basinRel = basins.isEmpty() ? new Vec3(0.0, -9.2, 0.0) : basins.getFirst().subtract(center);
        int arcTick = (int) (time * 0.5f);
        float pulseFlow = time * (working ? 0.055f : 0.018f);
        for (int i = 0; i < arms.size(); i++) {
            Vec3 rel = arms.get(i).subtract(center);
            float ax = (float) rel.x, ay = (float) rel.y, az = (float) rel.z;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    ax, ay, az, 0, 0, 0,
                    0.068f + 0.058f * intensity, 1.00f, 0.60f, 0.14f, 0.26f + 0.52f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                    ax, ay, az, 0, 0, 0,
                    light ? 1 : 2, pulseFlow, i * 0.25f, 0.20f + 0.10f * intensity,
                    1.00f, 0.92f, 0.52f, 0.55f + 0.40f * intensity);
            // Condensateur lumineux sur chaque genou externe (y=12.5)
            poseStack.pushPose();
            poseStack.translate(ax, ay, az);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.48f + 0.24f * intensity + 0.05f * pulse, 6, 10,
                    1.00f, 0.72f, 0.22f, 0.44f + 0.42f * intensity);
            poseStack.popPose();
            if (!light && (working || intensity > 0.20f)) {
                MultiblockRenderHelper.renderLightningArc(poseStack, glow,
                        ax, ay, az, 0, 0, 0,
                        7, 0.45f + 0.30f * intensity, 0.036f + 0.024f * intensity,
                        arcTick * 13 + i * 97,
                        1.00f, 0.72f, 0.20f, 0.32f + 0.52f * intensity);
            }
            // Flux montant depuis chaque pied lourd (y=1.8) -> genou (y=12.5) -> couronne sommitale (y=21.5) + alimentation sol !
            if (i < feet.size()) {
                Vec3 fRel = feet.get(i).subtract(center);
                float fx = (float) fRel.x, fy = (float) fRel.y, fz = (float) fRel.z;
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        fx, fy, fz, ax, ay, az,
                        0.085f + 0.065f * intensity, 1.00f, 0.48f, 0.10f, 0.26f + 0.48f * intensity);
                MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                        fx, fy, fz, ax, ay, az,
                        light ? 1 : 2, pulseFlow, i * 0.25f, 0.24f + 0.10f * intensity,
                        1.00f, 0.86f, 0.34f, 0.56f + 0.40f * intensity);
                // Chaussée diagonale au sol (pied -> bassin central)
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        fx, fy, fz, (float) basinRel.x, (float) basinRel.y, (float) basinRel.z,
                        0.075f + 0.055f * intensity, 1.00f, 0.56f, 0.12f, 0.24f + 0.42f * intensity);
                MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                        fx, fy, fz, (float) basinRel.x, (float) basinRel.y, (float) basinRel.z,
                        light ? 1 : 2, pulseFlow * 0.9f, i * 0.2f, 0.22f + 0.08f * intensity,
                        1.00f, 0.88f, 0.42f, 0.52f + 0.40f * intensity);
            }
            if (i < crownCorners.size()) {
                Vec3 cRel = crownCorners.get(i).subtract(center);
                float ccx = (float) cRel.x, ccy = (float) cRel.y, ccz = (float) cRel.z;
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        ax, ay, az, ccx, ccy, ccz,
                        0.085f + 0.065f * intensity, 1.00f, 0.66f, 0.16f, 0.28f + 0.50f * intensity);
                MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                        ax, ay, az, ccx, ccy, ccz,
                        light ? 1 : 2, pulseFlow, i * 0.25f + 0.5f, 0.24f + 0.10f * intensity,
                        1.00f, 0.94f, 0.55f, 0.58f + 0.38f * intensity);
            }
        }
        // Halo rotatif sur la couronne d'injection sommitale (y=21.5) + périmètre lumineux reliant les 4 genoux externes
        poseStack.pushPose();
        poseStack.translate(0.0f, yTop + 2.4f, 0.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 1.3f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 2.8f, 4.4f, 28, time, 0.06f,
                1.00f, 0.84f, 0.32f, 0.34f + 0.38f * intensity,
                1.00f, 0.40f, 0.08f, 0.04f);
        poseStack.popPose();
        if (!light && arms.size() == 4) {
            int[][] kneeEdges = {{0, 1}, {1, 3}, {3, 2}, {2, 0}};
            for (int e = 0; e < kneeEdges.length; e++) {
                Vec3 a = arms.get(kneeEdges[e][0]).subtract(center);
                Vec3 b = arms.get(kneeEdges[e][1]).subtract(center);
                MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                        (float) a.x, (float) a.y, (float) a.z,
                        (float) b.x, (float) b.y, (float) b.z,
                        2, pulseFlow * 0.7f, e * 0.25f, 0.20f + 0.08f * intensity,
                        1.00f, 0.78f, 0.24f, 0.48f + 0.42f * intensity);
            }
        }

        // Double cœur incandescent (noyau blanc-chaud + couronne solaire) + braises orbitales à traînée
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.85f + 0.25f * intensity + 0.05f * pulse, 8, 12,
                1.00f, 0.96f, 0.78f, 0.55f + 0.38f * intensity);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.55f + 0.48f * intensity + 0.08f * pulse, 10, 16,
                1.00f, 0.56f, 0.12f, 0.28f + 0.34f * intensity);
        if (!light) {
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    4, 3.85f, 18.0f, 0.0f, -22.0f, spin * 2.15f,
                    0.18f + 0.08f * intensity, 5, 0.11f,
                    1.00f, 0.74f, 0.22f, 0.48f + 0.40f * intensity);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 3.2f, 1.5f, 0.35f, 0.72f, true, 1.00f, 0.56f, 0.14f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderDualAxisShockwave(poseStack, glow,
                    be.getInterpolatedBurstProgress(partialTick), 8.0f,
                    1.00f, 0.62f, 0.14f, 1.00f, 0.88f, 0.36f);
        }
    }

    // 12. Cathédrale de fusion draconique 21x27x33 (T9) : singularité stellaire draconique + arcs + satellites plasma
    private void renderFusionChamber(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        boolean light = ERConfig.lightweightRenderMode();
        float progress = be.getProgressRatio();

        // Cœur stellaire noir draconique (shader endPortal) niché dans l'étoile de fusion !
        float portalR = 1.08f + 0.38f * intensity + 0.06f * pulse;
        MultiblockRenderHelper.renderPortalSphere(poseStack, bufferSource.getBuffer(RenderType.endPortal()),
                portalR, light ? 6 : 12, light ? 12 : 20);
        // Re-fetch du buffer additif après le changement de RenderType (100 % sûr sous Sodium/Iris)
        glow = bufferSource.getBuffer(RenderType.lightning());

        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.65f + 0.55f * intensity + 0.09f * pulse, 12, 18,
                1.00f, 0.52f, 0.12f, 0.34f + 0.42f * intensity);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 2.40f + 0.68f * intensity, 10, 14,
                0.86f, 0.28f, 1.00f, 0.16f + 0.24f * intensity);

        // Halo équatorial de fusion + 3 anneaux gyroscopiques de confinement
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(14.0f));
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 1.15f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 1.90f, 4.10f + 0.60f * intensity, light ? 24 : 44, time, 0.08f,
                1.00f, 0.80f, 0.32f, 0.34f + 0.34f * intensity,
                0.84f, 0.26f, 1.00f, 0.02f);
        poseStack.popPose();

        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 3.25f, 0.095f, 36,
                32.0f, 0.0f, -24.0f, spin * 1.75f,
                1.00f, 0.66f, 0.16f, 0.54f + 0.34f * intensity, true);
        MultiblockRenderHelper.renderGyroRing(poseStack, glow, 4.35f, 0.088f, 40,
                -28.0f, 22.0f, 38.0f, -spin * 1.15f,
                0.84f, 0.32f, 1.00f, 0.46f + 0.34f * intensity, true);
        if (!light) {
            MultiblockRenderHelper.renderGyroRing(poseStack, glow, 5.55f, 0.082f, 44,
                    18.0f, -34.0f, 16.0f, spin * 0.72f,
                    1.00f, 0.86f, 0.42f, 0.30f + 0.32f * intensity, true);
        }

        // Décharge polaire verticale s'amplifiant à l'approche de 100 % de fusion
        if (working || intensity > 0.25f) {
            float spireLen = 5.5f + 5.5f * progress + 1.5f * intensity;
            float spireW = 0.14f + 0.24f * progress * intensity;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, -spireLen, 0, 0, spireLen, 0,
                    spireW, 0.90f, 0.36f, 1.00f, 0.26f + 0.44f * intensity);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, -spireLen, 0, 0, spireLen, 0,
                    spireW * 0.42f, 1.00f, 0.96f, 0.84f, 0.42f + 0.48f * intensity);
        }

        // 8 injecteurs de nef : faisceaux + paquets de plasma + arcs draconiques crépitants
        float beamA = 0.28f + 0.64f * intensity;
        float pulseFlow = time * (working ? 0.062f : 0.020f);
        int arcTick = (int) (time * 0.55f);
        List<Vec3> injectors = be.getPattern().resolveAnchorOffsets("injector", facing);
        for (int i = 0; i < injectors.size(); i++) {
            Vec3 rel = injectors.get(i).subtract(center);
            float ix = (float) rel.x, iy = (float) rel.y, iz = (float) rel.z;
            boolean warm = (i % 2 == 0);
            float br = warm ? 1.00f : 0.84f;
            float bg = warm ? 0.56f : 0.30f;
            float bb = warm ? 0.14f : 1.00f;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    ix, iy, iz, 0, 0, 0,
                    0.075f + 0.085f * intensity, br, bg, bb, beamA);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    ix, iy, iz, 0, 0, 0,
                    0.032f + 0.035f * intensity, 1.00f, 0.96f, 0.85f, beamA);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                    ix, iy, iz, 0, 0, 0,
                    light ? 1 : 2, pulseFlow, i * 0.17f, 0.24f + 0.12f * intensity,
                    br, bg, bb, 0.52f + 0.42f * intensity);
            if (!light && (working || intensity > 0.22f) && ((i + arcTick) % 2 == 0)) {
                MultiblockRenderHelper.renderLightningArc(poseStack, glow,
                        ix, iy, iz, 0, 0, 0,
                        8, 0.55f + 0.38f * intensity, 0.042f + 0.028f * intensity,
                        arcTick * 19 + i * 71,
                        br, bg, bb, 0.34f + 0.54f * intensity);
            }
        }

        // 6 satellites plasma draconiques orbitant sur deux plans croisés
        if (!light) {
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    3, 4.95f, 26.0f, 12.0f, -18.0f, spin * 2.10f,
                    0.22f + 0.10f * intensity, 6, 0.11f,
                    1.00f, 0.62f, 0.16f, 0.52f + 0.42f * intensity);
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    3, 5.85f, -34.0f, -20.0f, 28.0f, -spin * 1.65f,
                    0.20f + 0.09f * intensity, 6, 0.10f,
                    0.84f, 0.34f, 1.00f, 0.46f + 0.40f * intensity);
        }

        // Animation de TOUTE la Cathédrale 21x27x33 : flèches jumelles, arête de voûte, 10 arcs-boutants, chœur & nef !
        List<Vec3> frontBases = be.getPattern().resolveAnchorOffsets("front_spire_base", facing);
        List<Vec3> frontTips = be.getPattern().resolveAnchorOffsets("front_spire_tip", facing);
        List<Vec3> vaultKeys = be.getPattern().resolveAnchorOffsets("vault_key", facing);
        List<Vec3> choirSpires = be.getPattern().resolveAnchorOffsets("choir_spire", facing);
        List<Vec3> buttL = be.getPattern().resolveAnchorOffsets("buttress_left", facing);
        List<Vec3> buttR = be.getPattern().resolveAnchorOffsets("buttress_right", facing);
        float catFlow = time * (working ? 0.050f : 0.018f);

        // A) Deux flèches jumelles frontales (y=2..26.5) : anneaux grimpants, conduits & phares
        int spireCount = Math.min(frontBases.size(), frontTips.size());
        for (int i = 0; i < spireCount; i++) {
            Vec3 bRel = frontBases.get(i).subtract(center);
            Vec3 tRel = frontTips.get(i).subtract(center);
            float bx = (float) bRel.x, by = (float) bRel.y, bz = (float) bRel.z;
            float tx = (float) tRel.x, ty = (float) tRel.y, tz = (float) tRel.z;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, bx, by, bz, tx, ty, tz,
                    0.095f + 0.085f * intensity, 1.00f, 0.56f, 0.14f, 0.28f + 0.48f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, bx, by, bz, tx, ty, tz,
                    light ? 1 : 2, catFlow, i * 0.5f, 0.30f + 0.12f * intensity,
                    1.00f, 0.90f, 0.44f, 0.58f + 0.38f * intensity);
            int rings = light ? 1 : 2;
            for (int r = 0; r < rings; r++) {
                float t = (catFlow + i * 0.3f + r / (float) rings) % 1.0f;
                float ry = Mth.lerp(t, by + 2.0f, ty - 1.5f);
                float env = Mth.sin(t * (float) Math.PI);
                poseStack.pushPose();
                poseStack.translate(tx, ry, tz);
                MultiblockRenderHelper.renderFlatRing(poseStack, glow, 0.95f, 1.65f, 18, time, 0.04f,
                        1.00f, 0.68f, 0.18f, (0.38f + 0.44f * intensity) * env,
                        0.86f, 0.30f, 1.00f, 0.04f * env);
                poseStack.popPose();
            }
            poseStack.pushPose();
            poseStack.translate(tx, ty + 0.4f, tz);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.68f + 0.32f * intensity + 0.06f * pulse, 6, 10,
                    1.00f, 0.78f, 0.26f, 0.50f + 0.44f * intensity);
            poseStack.popPose();
            // Faisceaux & arcs reliant les deux flèches frontales à la première clé de voûte
            if (!vaultKeys.isEmpty()) {
                Vec3 v0 = vaultKeys.getFirst().subtract(center);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        tx, ty, tz, (float) v0.x, (float) v0.y, (float) v0.z,
                        0.08f + 0.08f * intensity, 0.88f, 0.34f, 1.00f, 0.28f + 0.48f * intensity);
                if (!light && (working || intensity > 0.20f)) {
                    MultiblockRenderHelper.renderLightningArc(poseStack, glow,
                            tx, ty, tz, (float) v0.x, (float) v0.y, (float) v0.z,
                            6, 0.55f, 0.042f, arcTick * 23 + i * 47,
                            1.00f, 0.72f, 0.20f, 0.36f + 0.50f * intensity);
                }
            }
        }

        // B) Arête longitudinale complète de la nef (5 travées z=6..26) + flèche du chœur + 10 arcs-boutants externes !
        if (vaultKeys.size() >= 2) {
            Vec3 vFirst = vaultKeys.getFirst().subtract(center);
            Vec3 vLast = vaultKeys.getLast().subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) vFirst.x, (float) vFirst.y + 0.5f, (float) vFirst.z,
                    (float) vLast.x, (float) vLast.y + 0.5f, (float) vLast.z,
                    0.12f + 0.12f * intensity, 1.00f, 0.62f, 0.16f, 0.30f + 0.50f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                    (float) vFirst.x, (float) vFirst.y + 0.5f, (float) vFirst.z,
                    (float) vLast.x, (float) vLast.y + 0.5f, (float) vLast.z,
                    light ? 2 : 4, catFlow * 1.1f, 0.0f, 0.34f + 0.14f * intensity,
                    1.00f, 0.90f, 0.46f, 0.60f + 0.36f * intensity);
            if (!choirSpires.isEmpty()) {
                Vec3 ch = choirSpires.getFirst().subtract(center);
                poseStack.pushPose();
                poseStack.translate(ch.x, ch.y + 0.4f, ch.z);
                MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.78f + 0.36f * intensity + 0.07f * pulse, 6, 10,
                        0.92f, 0.40f, 1.00f, 0.52f + 0.44f * intensity);
                poseStack.popPose();
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        (float) vLast.x, (float) vLast.y + 0.5f, (float) vLast.z,
                        (float) ch.x, (float) ch.y, (float) ch.z,
                        0.10f + 0.10f * intensity, 0.88f, 0.34f, 1.00f, 0.32f + 0.50f * intensity);
            }
            // Cascades d'énergie des 10 arcs-boutants externes -> clés de voûte
            for (int b = 0; b < vaultKeys.size(); b++) {
                Vec3 vk = vaultKeys.get(b).subtract(center);
                if (b < buttL.size()) {
                    Vec3 bl = buttL.get(b).subtract(center);
                    MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                            (float) bl.x, (float) bl.y, (float) bl.z,
                            (float) vk.x, (float) vk.y, (float) vk.z,
                            0.06f + 0.05f * intensity, 0.84f, 0.32f, 1.00f, 0.22f + 0.40f * intensity);
                    MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                            (float) bl.x, (float) bl.y, (float) bl.z,
                            (float) vk.x, (float) vk.y, (float) vk.z,
                            1, catFlow, b * 0.2f, 0.24f + 0.09f * intensity,
                            1.00f, 0.72f, 0.24f, 0.52f + 0.40f * intensity);
                }
                if (b < buttR.size()) {
                    Vec3 br = buttR.get(b).subtract(center);
                    MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                            (float) br.x, (float) br.y, (float) br.z,
                            (float) vk.x, (float) vk.y, (float) vk.z,
                            0.06f + 0.05f * intensity, 0.84f, 0.32f, 1.00f, 0.22f + 0.40f * intensity);
                    MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                            (float) br.x, (float) br.y, (float) br.z,
                            (float) vk.x, (float) vk.y, (float) vk.z,
                            1, catFlow, b * 0.2f + 0.5f, 0.24f + 0.09f * intensity,
                            1.00f, 0.72f, 0.24f, 0.52f + 0.40f * intensity);
                }
            }
        }

        // C) Tapis énergétique central au sol de la nef (entrée -> autel central)
        List<Vec3> aisleS = be.getPattern().resolveAnchorOffsets("aisle_start", facing);
        List<Vec3> aisleE = be.getPattern().resolveAnchorOffsets("aisle_end", facing);
        if (!aisleS.isEmpty() && !aisleE.isEmpty()) {
            Vec3 s = aisleS.getFirst().subtract(center);
            Vec3 e = aisleE.getFirst().subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) s.x, (float) s.y, (float) s.z,
                    (float) e.x, (float) e.y, (float) e.z,
                    0.11f + 0.09f * intensity, 1.00f, 0.60f, 0.14f, 0.26f + 0.46f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                    (float) s.x, (float) s.y, (float) s.z,
                    (float) e.x, (float) e.y, (float) e.z,
                    light ? 1 : 3, catFlow * 1.2f, 0.0f, 0.28f + 0.10f * intensity,
                    1.00f, 0.92f, 0.48f, 0.58f + 0.38f * intensity);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin * 1.25f, time, intensity, 4.4f, 2.0f, 0.55f, 0.92f, true, 1.00f, 0.66f, 0.22f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderDualAxisShockwave(poseStack, glow,
                    be.getInterpolatedBurstProgress(partialTick), 10.5f,
                    1.00f, 0.62f, 0.16f, 0.86f, 0.32f, 1.00f);
        }
    }

    // 13. Plateforme Assembleur transfini 31x19x31 (T10) : vrai tesseract 4D + octaèdre cœur + vagues holographiques
    private void renderExtremeAssembler(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        boolean light = ERConfig.lightweightRenderMode();

        // Véritable hypercube Tesseract 4D connecté (8 sommets externes <-> 8 sommets internes en respiration 4D !)
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 0.95f));
        poseStack.mulPose(Axis.XP.rotationDegrees(26.0f + spin * 0.38f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(time * 0.03f) * 18.0f));
        MultiblockRenderHelper.renderTesseract4D(poseStack, glow,
                3.85f, 2.15f, time * (working ? 0.075f : 0.025f),
                0.072f + 0.044f * intensity,
                0.35f, 0.88f, 1.00f,
                1.00f, 0.86f, 0.30f,
                0.48f + 0.44f * intensity);
        poseStack.popPose();

        // 3e structure : octaèdre cristallin interne contre-rotatif + cœur quantique blanc-or
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-spin * 2.15f));
        poseStack.mulPose(Axis.ZP.rotationDegrees(32.0f - spin * 0.72f));
        MultiblockRenderHelper.renderOctahedronWireframe(poseStack, glow,
                1.45f + 0.25f * intensity, 0.056f + 0.032f * intensity,
                0.92f, 0.48f, 1.00f, 0.56f + 0.38f * intensity);
        poseStack.popPose();

        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.62f + 0.26f * intensity + 0.05f * pulse, 8, 12,
                0.86f, 0.98f, 1.00f, 0.52f + 0.40f * intensity);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.15f + 0.38f * intensity, 8, 12,
                0.36f, 0.86f, 1.00f, 0.20f + 0.26f * intensity);

        // Double anneau holographique sacré flottant sous le tesseract + balayage de matrice vertical
        poseStack.pushPose();
        poseStack.translate(0.0f, -3.4f, 0.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 0.65f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 4.6f, 5.4f, light ? 20 : 40, time, 0.05f,
                0.36f, 0.88f, 1.00f, 0.32f + 0.34f * intensity,
                1.00f, 0.86f, 0.32f, 0.08f + 0.20f * intensity);
        poseStack.popPose();

        if (!light) {
            float scanY = Mth.sin(time * (working ? 0.09f : 0.03f)) * 4.2f;
            poseStack.pushPose();
            poseStack.translate(0.0f, scanY, 0.0f);
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, 5.2f, 5.75f, 36, time, 0.03f,
                    1.00f, 0.86f, 0.30f, 0.24f + 0.38f * intensity,
                    0.36f, 0.88f, 1.00f, 0.05f);
            poseStack.popPose();
        }

        // Faisceaux d'assemblage + paquets de données + arcs quantiques depuis les 12 stations périphériques
        List<Vec3> injectors = be.getPattern().resolveAnchorOffsets("injector", facing);
        float beamA = 0.24f + 0.58f * intensity;
        float pulseFlow = time * (working ? 0.068f : 0.020f);
        int arcTick = (int) (time * 0.5f);
        for (int i = 0; i < injectors.size(); i++) {
            Vec3 rel = injectors.get(i).subtract(center);
            float ix = (float) rel.x, iy = (float) rel.y, iz = (float) rel.z;
            boolean gold = (i % 2 == 0);
            float br = gold ? 1.00f : 0.38f;
            float bg = gold ? 0.84f : 0.86f;
            float bb = gold ? 0.28f : 1.00f;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    ix, iy, iz, 0, 0, 0,
                    0.054f + 0.054f * intensity, br, bg, bb, beamA);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                    ix, iy, iz, 0, 0, 0,
                    light ? 1 : 2, pulseFlow, i * 0.13f, 0.20f + 0.10f * intensity,
                    br, bg, bb, 0.54f + 0.42f * intensity);
            if (!light && (working || intensity > 0.22f) && ((i + arcTick) % 3 == 0)) {
                MultiblockRenderHelper.renderLightningArc(poseStack, glow,
                        ix, iy, iz, 0, 0, 0,
                        7, 0.50f + 0.34f * intensity, 0.036f + 0.024f * intensity,
                        arcTick * 23 + i * 53,
                        br, bg, bb, 0.30f + 0.52f * intensity);
            }
        }

        // 6 nœuds transfinis à traînée cométaire autour du tesseract
        if (!light) {
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    6, 5.9f, 22.0f, 0.0f, 16.0f, -spin * 1.55f,
                    0.20f + 0.08f * intensity, 5, 0.095f,
                    0.42f, 0.92f, 1.00f, 0.46f + 0.42f * intensity);
        }

        // Animation de TOUTE la plateforme 31x19x31 : 4 tours d'angle, rail périmétrique 26x26, ponts zénith, 4 pylônes & chaussées sol !
        List<Vec3> cornerBases = be.getPattern().resolveAnchorOffsets("corner_base", facing);
        List<Vec3> cornerTops = be.getPattern().resolveAnchorOffsets("corner_top", facing);
        List<Vec3> cardBases = be.getPattern().resolveAnchorOffsets("cardinal_base", facing);
        List<Vec3> cardTops = be.getPattern().resolveAnchorOffsets("cardinal_top", facing);
        List<Vec3> zeniths = be.getPattern().resolveAnchorOffsets("zenith", facing);
        List<Vec3> floorCenters = be.getPattern().resolveAnchorOffsets("floor_center", facing);
        Vec3 zRel = zeniths.isEmpty() ? new Vec3(0.0, 9.5, 0.0) : zeniths.getFirst().subtract(center);
        Vec3 fRel = floorCenters.isEmpty() ? new Vec3(0.0, -7.4, 0.0) : floorCenters.getFirst().subtract(center);
        float extFlow = time * (working ? 0.055f : 0.020f);

        int cCount = Math.min(cornerBases.size(), cornerTops.size());
        for (int i = 0; i < cCount; i++) {
            Vec3 cb = cornerBases.get(i).subtract(center);
            Vec3 ct = cornerTops.get(i).subtract(center);
            float bx = (float) cb.x, by = (float) cb.y, bz = (float) cb.z;
            float tx = (float) ct.x, ty = (float) ct.y, tz = (float) ct.z;

            // Conduit vertical + anneaux montants sur chaque tour portique d'angle (y=1..18)
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, bx, by, bz, tx, ty, tz,
                    0.09f + 0.08f * intensity, 0.36f, 0.88f, 1.00f, 0.28f + 0.48f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, bx, by, bz, tx, ty, tz,
                    light ? 1 : 2, extFlow, i * 0.25f, 0.28f + 0.12f * intensity,
                    1.00f, 0.88f, 0.36f, 0.58f + 0.38f * intensity);
            int rings = light ? 1 : 2;
            for (int r = 0; r < rings; r++) {
                float t = (extFlow + i * 0.25f + r / (float) rings) % 1.0f;
                float ry = Mth.lerp(t, by + 1.5f, ty - 1.0f);
                float env = Mth.sin(t * (float) Math.PI);
                poseStack.pushPose();
                poseStack.translate(tx, ry, tz);
                MultiblockRenderHelper.renderFlatRing(poseStack, glow, 1.15f, 1.85f, 16, time, 0.03f,
                        0.38f, 0.90f, 1.00f, (0.36f + 0.44f * intensity) * env,
                        1.00f, 0.86f, 0.30f, 0.04f * env);
                poseStack.popPose();
            }
            // Phare sommital doré sur les 4 coins (y=18.5)
            poseStack.pushPose();
            poseStack.translate(tx, ty + 0.4f, tz);
            MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.65f + 0.30f * intensity + 0.05f * pulse, 6, 10,
                    1.00f, 0.88f, 0.34f, 0.50f + 0.42f * intensity);
            poseStack.popPose();
            // Pont supérieur diagonal (sommet coin -> couronne zénithale) + chaussée diagonale au sol (base coin -> centre sol)
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, tx, ty, tz, (float) zRel.x, (float) zRel.y, (float) zRel.z,
                    0.085f + 0.075f * intensity, 1.00f, 0.86f, 0.32f, 0.26f + 0.48f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, tx, ty, tz, (float) zRel.x, (float) zRel.y, (float) zRel.z,
                    light ? 1 : 2, extFlow, i * 0.25f, 0.26f + 0.10f * intensity,
                    0.46f, 0.94f, 1.00f, 0.56f + 0.38f * intensity);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, bx, by, bz, (float) fRel.x, (float) fRel.y, (float) fRel.z,
                    0.085f + 0.065f * intensity, 0.36f, 0.86f, 1.00f, 0.24f + 0.42f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, bx, by, bz, (float) fRel.x, (float) fRel.y, (float) fRel.z,
                    light ? 1 : 2, extFlow, i * 0.25f, 0.24f + 0.10f * intensity,
                    0.60f, 0.96f, 1.00f, 0.54f + 0.38f * intensity);
        }

        // Rail laser périmétrique 26x26 au sommet (y=18.5) reliant les 4 tours d'angle
        if (cornerTops.size() == 4) {
            int[][] topEdges = {{0, 2}, {2, 3}, {3, 1}, {1, 0}};
            for (int e = 0; e < topEdges.length; e++) {
                Vec3 a = cornerTops.get(topEdges[e][0]).subtract(center);
                Vec3 b = cornerTops.get(topEdges[e][1]).subtract(center);
                MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                        (float) a.x, (float) a.y, (float) a.z,
                        (float) b.x, (float) b.y, (float) b.z,
                        0.08f + 0.08f * intensity, 0.38f, 0.90f, 1.00f, 0.28f + 0.46f * intensity);
                MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                        (float) a.x, (float) a.y, (float) a.z,
                        (float) b.x, (float) b.y, (float) b.z,
                        light ? 1 : 3, extFlow * 0.85f, e * 0.25f, 0.28f + 0.12f * intensity,
                        1.00f, 0.90f, 0.38f, 0.56f + 0.40f * intensity);
            }
        }

        // Couronne zénithale rotative (y=18.5) + 4 pylônes cardinaux lumineux
        poseStack.pushPose();
        poseStack.translate(zRel.x, zRel.y, zRel.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(-spin * 1.2f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 4.4f, 5.4f, 28, time, 0.05f,
                1.00f, 0.86f, 0.30f, 0.34f + 0.38f * intensity,
                0.38f, 0.90f, 1.00f, 0.06f);
        poseStack.popPose();
        int cardCount = Math.min(cardBases.size(), cardTops.size());
        for (int i = 0; i < cardCount; i++) {
            Vec3 b = cardBases.get(i).subtract(center);
            Vec3 t = cardTops.get(i).subtract(center);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    (float) b.x, (float) b.y, (float) b.z,
                    (float) t.x, (float) t.y, (float) t.z,
                    0.075f + 0.065f * intensity, 1.00f, 0.84f, 0.30f, 0.26f + 0.44f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                    (float) b.x, (float) b.y, (float) b.z,
                    (float) t.x, (float) t.y, (float) t.z,
                    light ? 1 : 2, extFlow, i * 0.25f, 0.24f + 0.10f * intensity,
                    0.46f, 0.94f, 1.00f, 0.56f + 0.38f * intensity);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 4.8f, 2.2f, 0.55f, 1.05f, true, 0.50f, 0.90f, 1.00f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderDualAxisShockwave(poseStack, glow,
                    be.getInterpolatedBurstProgress(partialTick), 12.0f,
                    0.42f, 0.92f, 1.00f, 1.00f, 0.86f, 0.32f);
        }
    }

    // 14. Observatoire & Flèche temporelle 31x37x31 (T10-T11) : cœur stellaire + double hélice 32 blocs + vagues chronales
    private void renderQuantumStabilizer(
            T be, Direction facing, Vec3 center, PoseStack poseStack, MultiBufferSource bufferSource, VertexConsumer glow,
            float spin, float time, float intensity, boolean working, float pulse, float partialTick
    ) {
        boolean light = ERConfig.lightweightRenderMode();

        // Cœur chronal stellaire (shader endPortal) au centre de la cage armillaire !
        MultiblockRenderHelper.renderPortalSphere(poseStack, bufferSource.getBuffer(RenderType.endPortal()),
                1.35f + 0.42f * intensity + 0.07f * pulse, light ? 6 : 12, light ? 12 : 20);
        glow = bufferSource.getBuffer(RenderType.lightning());

        // Octaèdre doré de précision entourant la singularité temporelle + halo interne
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(spin * 1.9f));
        poseStack.mulPose(Axis.XP.rotationDegrees(22.0f - spin * 0.65f));
        MultiblockRenderHelper.renderOctahedronWireframe(poseStack, glow,
                2.45f + 0.30f * intensity, 0.072f + 0.036f * intensity,
                1.00f, 0.88f, 0.38f, 0.54f + 0.38f * intensity);
        poseStack.popPose();
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 1.85f + 0.48f * intensity + 0.06f * pulse, 10, 16,
                0.78f, 0.46f, 1.00f, 0.24f + 0.28f * intensity);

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

        // Flèche temporelle verticale continue de la base au sommet + double hélice chronale + 5 vagues ascendantes !
        List<Vec3> base = be.getPattern().resolveAnchorOffsets("spire_base", facing);
        List<Vec3> tip = be.getPattern().resolveAnchorOffsets("spire_tip", facing);
        float yBase = base.isEmpty() ? -19.5f : (float) (base.getFirst().y - center.y);
        float yTip = tip.isEmpty() ? 12.5f : (float) (tip.getFirst().y - center.y);
        float spireH = Math.max(4.0f, yTip - yBase);
        float spireMidY = (yBase + yTip) * 0.5f;

        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yBase, 0, 0, yTip, 0,
                0.78f + 0.34f * intensity + 0.06f * pulse, 0.76f, 0.44f, 1.00f, 0.24f + 0.30f * intensity);
        MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, 0, yBase, 0, 0, yTip, 0,
                0.24f + 0.18f * intensity, 1.00f, 0.94f, 0.75f, 0.44f + 0.46f * intensity);

        if (!light) {
            poseStack.pushPose();
            poseStack.translate(0.0f, spireMidY, 0.0f);
            MultiblockRenderHelper.renderDoubleHelix(poseStack, glow,
                    1.65f + 0.35f * intensity, spireH, 4.5f, 48, (float) Math.toRadians(spin * 2.2f),
                    0.072f + 0.036f * intensity, false,
                    0.78f, 0.44f, 1.00f,
                    1.00f, 0.86f, 0.32f,
                    0.34f + 0.46f * intensity);
            poseStack.popPose();
        }

        int chronalWaves = light ? 2 : 5;
        float waveFlow = time * (working ? 0.042f : 0.014f);
        for (int i = 0; i < chronalWaves; i++) {
            float t = (waveFlow + i / (float) chronalWaves) % 1.0f;
            float wy = Mth.lerp(t, yBase + 1.0f, yTip - 0.5f);
            float env = Mth.sin(t * (float) Math.PI);
            float rad = 1.2f + 2.2f * env;
            poseStack.pushPose();
            poseStack.translate(0.0f, wy, 0.0f);
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, rad * 0.72f, rad, 28, time, 0.04f,
                    0.82f, 0.52f, 1.00f, (0.34f + 0.44f * intensity) * env,
                    1.00f, 0.88f, 0.36f, 0.05f * env);
            poseStack.popPose();
        }

        // Couronne zénithale lumineuse au sommet de la flèche temporelle
        poseStack.pushPose();
        poseStack.translate(0.0f, yTip, 0.0f);
        MultiblockRenderHelper.renderGlowSphere(poseStack, glow, 0.85f + 0.45f * intensity + 0.08f * pulse, 8, 12,
                1.00f, 0.92f, 0.62f, 0.46f + 0.44f * intensity);
        poseStack.mulPose(Axis.YP.rotationDegrees(-spin * 1.4f));
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 1.1f, 2.6f + 0.8f * intensity, 28, time, 0.06f,
                0.78f, 0.48f, 1.00f, 0.36f + 0.38f * intensity,
                0.44f, 0.88f, 1.00f, 0.0f);
        poseStack.popPose();

        // Arcs + impulsions + chrono-éclairs depuis les 4 pylônes courbes vers le cœur de l'observatoire
        float arcA = 0.26f + 0.56f * intensity;
        float pulseFlow = time * (working ? 0.058f : 0.018f);
        int arcTick = (int) (time * 0.5f);
        List<Vec3> pylons = be.getPattern().resolveAnchorOffsets("pylon", facing);
        for (int i = 0; i < pylons.size(); i++) {
            Vec3 rel = pylons.get(i).subtract(center);
            float px = (float) rel.x, py = (float) rel.y, pz = (float) rel.z;
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow,
                    px, py, pz, 0, 0, 0,
                    0.075f + 0.075f * intensity, 0.82f, 0.48f, 1.00f, arcA);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow,
                    px, py, pz, 0, 0, 0,
                    light ? 1 : 2, pulseFlow, i * 0.25f, 0.26f + 0.12f * intensity,
                    1.00f, 0.88f, 0.42f, 0.55f + 0.40f * intensity);
            if (!light && (working || intensity > 0.20f)) {
                MultiblockRenderHelper.renderLightningArc(poseStack, glow,
                        px, py, pz, 0, 0, 0,
                        8, 0.62f + 0.36f * intensity, 0.044f + 0.026f * intensity,
                        arcTick * 17 + i * 83,
                        0.74f, 0.52f, 1.00f, 0.34f + 0.52f * intensity);
            }
        }

        // 6 nœuds chronaux orbitaux à traînée cométaire
        if (!light) {
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    3, 6.2f, 34.0f, 0.0f, -24.0f, spin * 1.85f,
                    0.24f + 0.10f * intensity, 6, 0.10f,
                    1.00f, 0.84f, 0.28f, 0.50f + 0.40f * intensity);
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    3, 7.6f, -26.0f, 30.0f, 22.0f, -spin * 1.35f,
                    0.22f + 0.09f * intensity, 6, 0.09f,
                    0.46f, 0.90f, 1.00f, 0.44f + 0.40f * intensity);
        }

        // Animation de TOUTE l'Observatoire 31x37x31 : 4 contreforts/arches, grand anneau physique r=10, 2 méridiens & sol !
        List<Vec3> bBases = be.getPattern().resolveAnchorOffsets("buttress_base", facing);
        List<Vec3> bKnees = be.getPattern().resolveAnchorOffsets("buttress_knee", facing);
        List<Vec3> bElbows = be.getPattern().resolveAnchorOffsets("buttress_elbow", facing);
        float obsFlow = time * (working ? 0.052f : 0.018f);

        int butCount = Math.min(bBases.size(), Math.min(bKnees.size(), bElbows.size()));
        for (int i = 0; i < butCount; i++) {
            Vec3 bs = bBases.get(i).subtract(center);
            Vec3 kn = bKnees.get(i).subtract(center);
            Vec3 el = bElbows.get(i).subtract(center);
            float bx = (float) bs.x, by = (float) bs.y, bz = (float) bs.z;
            float kx = (float) kn.x, ky = (float) kn.y, kz = (float) kn.z;
            float ex = (float) el.x, ey = (float) el.y, ez = (float) el.z;

            // Pilier de contrefort -> genou (y=1..10.5) avec anneau chronal grimpant
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, bx, by, bz, kx, ky, kz,
                    0.09f + 0.08f * intensity, 0.78f, 0.44f, 1.00f, 0.28f + 0.46f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, bx, by, bz, kx, ky, kz,
                    1, obsFlow, i * 0.25f, 0.28f + 0.12f * intensity,
                    1.00f, 0.88f, 0.36f, 0.56f + 0.40f * intensity);
            float rt = (obsFlow + i * 0.25f) % 1.0f;
            float renv = Mth.sin(rt * (float) Math.PI);
            poseStack.pushPose();
            poseStack.translate(bx, Mth.lerp(rt, by + 1.0f, ky - 0.5f), bz);
            MultiblockRenderHelper.renderFlatRing(poseStack, glow, 1.15f, 1.85f, 16, time, 0.03f,
                    0.82f, 0.48f, 1.00f, (0.36f + 0.44f * intensity) * renv,
                    0.44f, 0.90f, 1.00f, 0.04f * renv);
            poseStack.popPose();

            // Arche diagonale montant du genou (y=10.5) -> coude armillaire (y=24) -> dôme sommital (y=34)
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, kx, ky, kz, ex, ey, ez,
                    0.095f + 0.08f * intensity, 0.82f, 0.46f, 1.00f, 0.28f + 0.48f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, kx, ky, kz, ex, ey, ez,
                    light ? 1 : 2, obsFlow, i * 0.25f + 0.3f, 0.30f + 0.12f * intensity,
                    0.48f, 0.92f, 1.00f, 0.58f + 0.38f * intensity);
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, ex, ey, ez, 0.0f, yTip - 2.0f, 0.0f,
                    0.09f + 0.075f * intensity, 1.00f, 0.84f, 0.30f, 0.26f + 0.46f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, ex, ey, ez, 0.0f, yTip - 2.0f, 0.0f,
                    light ? 1 : 2, obsFlow, i * 0.25f + 0.6f, 0.28f + 0.11f * intensity,
                    1.00f, 0.92f, 0.52f, 0.58f + 0.38f * intensity);

            // Chaussée diagonale au sol (base contrefort -> pied de flèche)
            MultiblockRenderHelper.renderEnergyBeam(poseStack, glow, bx, by, bz, 0.0f, yBase - 3.0f, 0.0f,
                    0.085f + 0.065f * intensity, 0.46f, 0.88f, 1.00f, 0.24f + 0.42f * intensity);
            MultiblockRenderHelper.renderBeamPulses(poseStack, glow, bx, by, bz, 0.0f, yBase - 3.0f, 0.0f,
                    light ? 1 : 2, obsFlow, i * 0.25f, 0.26f + 0.10f * intensity,
                    0.82f, 0.52f, 1.00f, 0.54f + 0.38f * intensity);
        }

        // Grand anneau équatorial physique r=10.2 (y=24) + 2 grands méridiens verticaux r=10.2 parcourus par des comètes chronales !
        MultiblockRenderHelper.renderFlatRing(poseStack, glow, 9.5f, 10.8f, light ? 28 : 56, time, 0.06f,
                0.80f, 0.48f, 1.00f, 0.26f + 0.36f * intensity,
                0.44f, 0.88f, 1.00f, 0.12f + 0.24f * intensity);
        MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                light ? 4 : 8, 10.2f, 0.0f, 0.0f, 0.0f, spin * 2.1f,
                0.32f + 0.14f * intensity, light ? 3 : 6, 0.075f,
                1.00f, 0.86f, 0.32f, 0.56f + 0.40f * intensity);
        if (!light) {
            // Comètes gravissant les 2 grands anneaux méridiens verticaux (r=10.2)
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    4, 10.2f, 90.0f, 0.0f, 0.0f, spin * 1.65f,
                    0.28f + 0.12f * intensity, 5, 0.08f,
                    0.82f, 0.46f, 1.00f, 0.50f + 0.42f * intensity);
            MultiblockRenderHelper.renderOrbitingNodes(poseStack, glow,
                    4, 10.2f, 0.0f, 0.0f, 90.0f, -spin * 1.65f,
                    0.28f + 0.12f * intensity, 5, 0.08f,
                    0.44f, 0.90f, 1.00f, 0.50f + 0.42f * intensity);
        }

        MultiblockRenderHelper.renderOrbitingItems(be, itemRenderer, poseStack, bufferSource, glow,
                spin, time, intensity, 5.8f, 2.6f, 0.65f, 1.10f, true, 0.90f, 0.70f, 1.00f);
        if (be.isBurstActive()) {
            MultiblockRenderHelper.renderDualAxisShockwave(poseStack, glow,
                    be.getInterpolatedBurstProgress(partialTick), 14.0f,
                    0.84f, 0.52f, 1.00f, 1.00f, 0.86f, 0.32f);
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
