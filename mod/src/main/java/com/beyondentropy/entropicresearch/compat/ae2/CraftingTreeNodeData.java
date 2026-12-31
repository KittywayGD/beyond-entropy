package com.beyondentropy.entropicresearch.compat.ae2;

import java.util.List;
import net.minecraft.resources.ResourceLocation;

/**
 * Immutable hierarchical node representing one item or fluid step in an AE2 crafting plan.
 */
public record CraftingTreeNodeData(
        ResourceLocation keyId,
        boolean isFluid,
        String label,
        long requested,
        long fromStorage,
        long toCraft,
        long missing,
        List<CraftingTreeNodeData> children,
        boolean truncated
) {
    public CraftingTreeNodeData {
        if (keyId == null) {
            keyId = ResourceLocation.withDefaultNamespace("air");
        }
        if (label == null) {
            label = keyId.toString();
        }
        children = children == null ? List.of() : List.copyOf(children);
    }

    public boolean hasMissingInSubtree() {
        if (missing > 0L) {
            return true;
        }
        for (CraftingTreeNodeData child : children) {
            if (child.hasMissingInSubtree()) {
                return true;
            }
        }
        return false;
    }

    public int countNodes() {
        int count = 1;
        for (CraftingTreeNodeData child : children) {
            count += child.countNodes();
        }
        return count;
    }

    public long totalMissingInSubtree() {
        long sum = Math.max(0L, missing);
        for (CraftingTreeNodeData child : children) {
            sum = safeAdd(sum, child.totalMissingInSubtree());
        }
        return sum;
    }

    public long totalToCraftInSubtree() {
        long sum = Math.max(0L, toCraft);
        for (CraftingTreeNodeData child : children) {
            sum = safeAdd(sum, child.totalToCraftInSubtree());
        }
        return sum;
    }

    private static long safeAdd(long a, long b) {
        long r = a + b;
        if (((a ^ r) & (b ^ r)) < 0L) {
            return Long.MAX_VALUE;
        }
        return r;
    }
}
