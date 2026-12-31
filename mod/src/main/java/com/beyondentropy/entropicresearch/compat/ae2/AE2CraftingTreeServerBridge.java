package com.beyondentropy.entropicresearch.compat.ae2;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.network.CraftingTreeSyncPayload;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Server-side bridge invoked from {@code AE2CraftConfirmMenuMixin} whenever an AE2 crafting plan
 * finishes calculating. Checks whether an active {@link MECraftingTreeAnalyzerBlockEntity} is
 * connected to the crafting grid and syncs the hierarchical tree to the viewing player.
 */
public final class AE2CraftingTreeServerBridge {
    private static volatile boolean initialized;
    private static volatile boolean failed;

    private static Field fResult;
    private static Method mGetGrid;
    private static Method mGetPlayerInventory;

    private AE2CraftingTreeServerBridge() {}

    /**
     * Called at the tail of {@code CraftConfirmMenu#broadcastChanges()}.
     *
     * @return the updated {@code lastSentPlan} reference to store on the menu instance.
     */
    public static @Nullable Object onBroadcastChanges(Object menu, @Nullable Object lastSentPlan) {
        if (!ensureReflection(menu)) {
            return lastSentPlan;
        }
        try {
            Object result = fResult.get(menu);
            if (result != null && result != lastSentPlan) {
                onPlanReady(menu, result);
                return result;
            }
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[AE2CraftingTreeServerBridge] Failed inspecting CraftConfirmMenu", t);
        }
        return lastSentPlan;
    }

    public static void onPlanReady(Object menu, Object plan) {
        if (!ensureReflection(menu)) {
            return;
        }
        try {
            if (!(menu instanceof AbstractContainerMenu containerMenu)) {
                return;
            }
            Object invObj = mGetPlayerInventory.invoke(menu);
            if (!(invObj instanceof Inventory inventory) || !(inventory.player instanceof ServerPlayer serverPlayer)) {
                return;
            }
            Object grid = mGetGrid.invoke(menu);
            int containerId = containerMenu.containerId;

            if (grid != null && MECraftingTreeAnalyzerBlockEntity.hasActiveAnalyzerOnGrid(grid)) {
                CraftingTreeNodeData root = AE2CraftingTreeBuilder.buildFromPlan(plan);
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new CraftingTreeSyncPayload(containerId, root != null, root)
                );
            } else {
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new CraftingTreeSyncPayload(containerId, false, null)
                );
            }
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("[AE2CraftingTreeServerBridge] Failed syncing crafting tree", t);
        }
    }

    private static boolean ensureReflection(Object menu) {
        if (failed) {
            return false;
        }
        if (initialized) {
            return true;
        }
        synchronized (AE2CraftingTreeServerBridge.class) {
            if (failed) {
                return false;
            }
            if (initialized) {
                return true;
            }
            try {
                Class<?> cConfirmMenu = menu.getClass();
                Class<?> target = findDeclaringClass(cConfirmMenu, "result");
                if (target == null) {
                    target = Class.forName("appeng.menu.me.crafting.CraftConfirmMenu");
                }
                fResult = target.getDeclaredField("result");
                fResult.setAccessible(true);

                mGetGrid = target.getDeclaredMethod("getGrid");
                mGetGrid.setAccessible(true);

                mGetPlayerInventory = target.getMethod("getPlayerInventory");
                mGetPlayerInventory.setAccessible(true);

                initialized = true;
                return true;
            } catch (Throwable t) {
                failed = true;
                EntropicResearch.LOGGER.error("[AE2CraftingTreeServerBridge] Unable to initialize CraftConfirmMenu reflection", t);
                return false;
            }
        }
    }

    private static @Nullable Class<?> findDeclaringClass(Class<?> start, String fieldName) {
        Class<?> current = start;
        while (current != null && current != Object.class) {
            try {
                current.getDeclaredField(fieldName);
                return current;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
