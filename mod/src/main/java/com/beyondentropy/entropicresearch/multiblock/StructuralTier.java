package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Grades structurels industriels des multiblocks d'Entropic Research (Phase A.5 / Section 6).
 * Le grade effectif d'une structure est le grade minimal parmi ses blocs structurels critiques :
 * - Obligatoire pour débloquer les recettes de grade >= min_tier (non contournable par les upgrades).
 * - Confère un bonus passif léger de vitesse (-15% durée / palier, cap -50%) et d'efficacité (-10% FE / palier, cap -40%)
 *   lorsque la structure surclasse la recette exécutée.
 */
public enum StructuralTier {
    NONE(0, "none", 0xFF9E9E9E),
    T1_STEEL(1, "steel", 0xFFB0BEC5),
    T3_REINFORCED(2, "reinforced_alloy", 0xFF78909C),
    T5_CERAMIC(3, "ceramic_composite", 0xFF80DEEA),
    T7_SUPERCONDUCTING(4, "superconducting", 0xFF38BDF8),
    T9_DRACONIC(5, "draconic", 0xFFFF8A65),
    T11_TRANSFINITE(6, "transfinite", 0xFFFFD54F);

    private static final Map<Block, StructuralTier> BLOCK_TIERS = new HashMap<>();
    private static boolean defaultsInitialized = false;

    private final int level;
    private final String id;
    private final int color;

    StructuralTier(int level, String id, int color) {
        this.level = level;
        this.id = id;
        this.color = color;
    }

    public int level() {
        return level;
    }

    public String id() {
        return id;
    }

    public int color() {
        return color;
    }

    public String translationKey() {
        return "tier.entropic_research.structural." + id;
    }

    public boolean meets(StructuralTier required) {
        return this.level >= required.level;
    }

    /**
     * Bonus passif de durée lorsque le grade de la structure dépasse le grade minimal requis.
     */
    public float durationMultiplierFor(StructuralTier required) {
        if (required == NONE || this.level <= required.level) {
            return 1.0f;
        }
        int delta = this.level - required.level;
        return Math.max(0.50f, 1.0f - 0.15f * delta);
    }

    /**
     * Bonus passif énergétique lorsque le grade de la structure dépasse le grade minimal requis.
     */
    public float energyMultiplierFor(StructuralTier required) {
        if (required == NONE || this.level <= required.level) {
            return 1.0f;
        }
        int delta = this.level - required.level;
        return Math.max(0.60f, 1.0f - 0.10f * delta);
    }

    public static StructuralTier byLevel(int level) {
        for (StructuralTier tier : values()) {
            if (tier.level == level) {
                return tier;
            }
        }
        return level <= 0 ? NONE : T11_TRANSFINITE;
    }

    public static StructuralTier minNonNone(StructuralTier a, StructuralTier b) {
        if (a == NONE) return b;
        if (b == NONE) return a;
        return a.level <= b.level ? a : b;
    }

    public static void register(Block block, StructuralTier tier) {
        ensureDefaults();
        BLOCK_TIERS.put(block, tier);
    }

    public static StructuralTier ofBlock(BlockState state) {
        ensureDefaults();
        return BLOCK_TIERS.getOrDefault(state.getBlock(), NONE);
    }

    public static StructuralTier ofBlock(Block block) {
        ensureDefaults();
        return BLOCK_TIERS.getOrDefault(block, NONE);
    }

    private static void ensureDefaults() {
        if (defaultsInitialized) {
            return;
        }
        defaultsInitialized = true;
        BLOCK_TIERS.put(ERBlocks.FIREBRICK_CASING.get(), T1_STEEL);
        BLOCK_TIERS.put(ERBlocks.INDUSTRIAL_STEEL_CASING.get(), T3_REINFORCED);
        BLOCK_TIERS.put(ERBlocks.REINFORCED_ALLOY_CASING.get(), T3_REINFORCED);
        BLOCK_TIERS.put(ERBlocks.CLEANROOM_CASING.get(), T5_CERAMIC);
        BLOCK_TIERS.put(ERBlocks.CERAMIC_COMPOSITE_CASING.get(), T5_CERAMIC);
        BLOCK_TIERS.put(ERBlocks.ARCANE_CASING.get(), T5_CERAMIC);
        BLOCK_TIERS.put(ERBlocks.SHIELDED_CASING.get(), T7_SUPERCONDUCTING);
        BLOCK_TIERS.put(ERBlocks.SUPERCONDUCTING_CASING.get(), T7_SUPERCONDUCTING);
        BLOCK_TIERS.put(ERBlocks.DRACONIC_CASING.get(), T9_DRACONIC);
        BLOCK_TIERS.put(ERBlocks.FUSION_MATRIX_CORE.get(), T9_DRACONIC);
        BLOCK_TIERS.put(ERBlocks.ENTROPIC_CASING.get(), T11_TRANSFINITE);
        BLOCK_TIERS.put(ERBlocks.EXTREME_ASSEMBLY_CORE.get(), T11_TRANSFINITE);
    }
}
