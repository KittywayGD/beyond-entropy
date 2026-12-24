package com.beyondentropy.entropicresearch.multiblock;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Pont commun (serveur-safe) notifiant le cache client lorsqu'un multiblock change d'état formé/déformé.
 * L'implémentation cliente (FormedStructureClientCache) est branchée côté Dist.CLIENT par ERClientEvents.
 */
public final class MultiblockClientSync {
    @FunctionalInterface
    public interface Listener {
        void onStructureFormedChanged(Level level, BlockPos controllerPos, boolean formed, Set<BlockPos> positions);
    }

    private static volatile Listener listener = (level, pos, formed, positions) -> {};

    private MultiblockClientSync() {}

    public static void setListener(Listener newListener) {
        listener = newListener != null ? newListener : (level, pos, formed, positions) -> {};
    }

    public static void notifyFormedState(Level level, BlockPos controllerPos, boolean formed, Set<BlockPos> positions) {
        if (level != null && level.isClientSide) {
            listener.onStructureFormedChanged(level, controllerPos, formed, positions);
        }
    }
}
