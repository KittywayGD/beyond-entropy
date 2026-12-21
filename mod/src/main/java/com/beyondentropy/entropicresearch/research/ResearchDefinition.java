package com.beyondentropy.entropicresearch.research;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

/**
 * Définition d'un nœud de recherche d'Entropic Research (RES-01).
 */
public record ResearchDefinition(
        String id,
        String tierLabel,
        List<String> prerequisites,
        Supplier<ItemStack> sampleA,
        Supplier<ItemStack> sampleB,
        int durationTicks
) {
    public String titleKey() {
        return "research.entropic_research." + id + ".title";
    }

    public String descriptionKey() {
        return "research.entropic_research." + id + ".desc";
    }
}
