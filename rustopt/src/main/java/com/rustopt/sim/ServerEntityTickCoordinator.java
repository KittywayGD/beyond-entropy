package com.rustopt.sim;

import com.rustopt.RustOptConfig;
import com.rustopt.RustOptMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.entity.EntityTickList;

/**
 * Unified single-pass server entity snapshot coordinator.
 *
 * <p>Replaces 3 separate {@code EntityTickList#forEach} iterations per tick with a single
 * cache-friendly sweep feeding {@link EntityBatchOffloader}, {@link AiThrottleOffloader},
 * and {@link ItemXpMergeOffloader} simultaneously.
 */
public final class ServerEntityTickCoordinator {
    private ServerEntityTickCoordinator() {
    }

    public static void beginLevelTick(ServerLevel level, EntityTickList entityTickList) {
        AdaptiveGovernor.onServerLevelTick(level);

        boolean nativeReady = RustOptMod.isNativeReady();
        boolean runPhysics = nativeReady && RustOptConfig.isOffloadingActive();
        boolean runAi = nativeReady && RustOptConfig.isAiThrottleActive();
        boolean runMerge = nativeReady && RustOptConfig.isItemMergeActive();

        EntityBatchOffloader.prepareTick();
        AiThrottleOffloader.prepareTick();
        ItemXpMergeOffloader.prepareTick();

        if (!runPhysics && !runAi && !runMerge) {
            return;
        }

        final long snapshotStart = System.nanoTime();
        final boolean applyDamping = runPhysics && RustOptConfig.VELOCITY_DAMPING.get() > 0.0;

        entityTickList.forEach(entity -> {
            if (level.tickRateManager().isEntityFrozen(entity)) {
                return;
            }
            if (runPhysics) {
                EntityBatchOffloader.collectEntity(entity, applyDamping);
            }
            if (runAi) {
                AiThrottleOffloader.collectEntity(entity);
            }
            if (runMerge) {
                ItemXpMergeOffloader.collectEntity(entity);
            }
        });

        if (runPhysics) {
            EntityBatchOffloader.executeCollected(level, snapshotStart);
        }
        if (runAi) {
            AiThrottleOffloader.executeCollected(level);
        }
        if (runMerge) {
            ItemXpMergeOffloader.executeCollected(level);
        }
    }

    public static void endLevelTick() {
        EntityBatchOffloader.endLevelTick();
        AiThrottleOffloader.endLevelTick();
        ItemXpMergeOffloader.endLevelTick();
    }
}
