package com.beyondentropy.entropicresearch.client;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Registre client thread-safe mémorisant quelles positions appartiennent actuellement à un multiblock formé.
 * - Interrogé sans blocage depuis les threads de maillage de chunks (Vanilla & Sodium/Embeddium).
 * - Déclenche un re-maillage local (setBlocksDirty) uniquement lorsque l'état formé change réellement.
 */
public final class FormedStructureClientCache {
    private static final Map<ResourceKey<Level>, ConcurrentHashMap<Long, Long>> BLOCK_TO_CONTROLLER =
            new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Map<BlockPos, Set<BlockPos>>> CONTROLLER_TO_BLOCKS =
            new ConcurrentHashMap<>();

    private FormedStructureClientCache() {}

    public static void updateStructure(Level level, BlockPos controllerPos, boolean formed, Set<BlockPos> newPositions) {
        ResourceKey<Level> dim = level.dimension();
        Map<BlockPos, Set<BlockPos>> byController =
                CONTROLLER_TO_BLOCKS.computeIfAbsent(dim, k -> new ConcurrentHashMap<>());
        ConcurrentHashMap<Long, Long> byBlock =
                BLOCK_TO_CONTROLLER.computeIfAbsent(dim, k -> new ConcurrentHashMap<>());

        BlockPos key = controllerPos.immutable();
        Set<BlockPos> previous = byController.get(key);

        if (!formed || newPositions.isEmpty()) {
            if (previous == null || previous.isEmpty()) {
                return; // Déjà non enregistré : zéro remesh inutile
            }
            byController.remove(key);
            long ctrlLong = key.asLong();
            for (BlockPos p : previous) {
                byBlock.remove(p.asLong(), ctrlLong);
            }
            markDirtyBounds(previous);
            return;
        }

        if (previous != null && previous.equals(newPositions)) {
            return; // Structure identique déjà enregistrée : zéro remesh inutile
        }

        long ctrlLong = key.asLong();
        if (previous != null) {
            for (BlockPos p : previous) {
                byBlock.remove(p.asLong(), ctrlLong);
            }
        }
        Set<BlockPos> immutable = Set.copyOf(newPositions);
        byController.put(key, immutable);
        for (BlockPos p : immutable) {
            byBlock.put(p.asLong(), ctrlLong);
        }

        markDirtyBounds(immutable);
        if (previous != null && !previous.isEmpty()) {
            markDirtyBounds(previous);
        }
    }

    /**
     * Retourne l'identifiant (BlockPos.asLong()) du contrôleur du multiblock formé contenant pos, ou null.
     */
    @Nullable
    public static Long getFormedController(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        ConcurrentHashMap<Long, Long> byBlock = BLOCK_TO_CONTROLLER.get(mc.level.dimension());
        if (byBlock == null || byBlock.isEmpty()) {
            return null;
        }
        return byBlock.get(pos.asLong());
    }

    public static void clear() {
        BLOCK_TO_CONTROLLER.clear();
        CONTROLLER_TO_BLOCKS.clear();
    }

    private static void markDirtyBounds(Set<BlockPos> positions) {
        if (positions.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.levelRenderer == null) return;

        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : positions) {
            if (p.getX() < minX) minX = p.getX();
            if (p.getY() < minY) minY = p.getY();
            if (p.getZ() < minZ) minZ = p.getZ();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getY() > maxY) maxY = p.getY();
            if (p.getZ() > maxZ) maxZ = p.getZ();
        }
        mc.levelRenderer.setBlocksDirty(minX - 1, minY - 1, minZ - 1, maxX + 1, maxY + 1, maxZ + 1);
    }
}
