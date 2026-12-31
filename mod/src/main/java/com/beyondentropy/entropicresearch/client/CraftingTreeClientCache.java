package com.beyondentropy.entropicresearch.client;

import com.beyondentropy.entropicresearch.compat.ae2.CraftingTreeNodeData;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jetbrains.annotations.Nullable;

/**
 * Client-side cache of the latest AE2 crafting tree synced from the server for the currently open
 * {@code CraftConfirmMenu}.
 */
public final class CraftingTreeClientCache {
    private static int cachedContainerId = -1;
    private static boolean cachedHasAnalyzer;
    private static @Nullable CraftingTreeNodeData cachedRoot;

    private CraftingTreeClientCache() {}

    public static synchronized void update(
            int containerId,
            boolean hasAnalyzer,
            @Nullable CraftingTreeNodeData root
    ) {
        cachedContainerId = containerId;
        cachedHasAnalyzer = hasAnalyzer && root != null;
        cachedRoot = cachedHasAnalyzer ? root : null;
    }

    public static synchronized void clear() {
        cachedContainerId = -1;
        cachedHasAnalyzer = false;
        cachedRoot = null;
    }

    public static synchronized boolean hasTreeForScreen(@Nullable Screen screen) {
        return getTreeForScreen(screen) != null;
    }

    public static synchronized @Nullable CraftingTreeNodeData getTreeForScreen(@Nullable Screen screen) {
        if (!cachedHasAnalyzer || cachedRoot == null) {
            return null;
        }
        if (screen instanceof AbstractContainerScreen<?> containerScreen
                && containerScreen.getMenu().containerId == cachedContainerId) {
            return cachedRoot;
        }
        return null;
    }
}
