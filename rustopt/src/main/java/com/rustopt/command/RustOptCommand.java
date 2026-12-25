package com.rustopt.command;

import com.mojang.brigadier.CommandDispatcher;
import com.rustopt.RustOptConfig;
import com.rustopt.RustOptMod;
import com.rustopt.client.ClientRenderCompat;
import com.rustopt.compat.ae2.Ae2Compat;
import com.rustopt.compat.nr.NuclearRadiationCompat;
import com.rustopt.nativebridge.NativeBridge;
import com.rustopt.nativebridge.NativeLoader;
import com.rustopt.sim.AdaptiveGovernor;
import com.rustopt.sim.AiThrottleOffloader;
import com.rustopt.sim.ChunkSendOffloader;
import com.rustopt.sim.EntityBatchOffloader;
import com.rustopt.sim.ItemXpMergeOffloader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Registers the {@code /rustopt} diagnostic and control commands:
 * <ul>
 *   <li>{@code /rustopt stats} — displays native status, Rayon threads, and rolling tick timings in µs.</li>
 *   <li>{@code /rustopt toggle} — toggles Rust offloading live for in-game A/B profiling.</li>
 *   <li>{@code /rustopt reset} — resets rolling performance counters.</li>
 * </ul>
 */
public final class RustOptCommand {
    private RustOptCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("rustopt")
                        .then(Commands.literal("stats")
                                .executes(ctx -> sendStats(ctx.getSource())))
                        .then(Commands.literal("breakdown")
                                .executes(ctx -> sendBreakdown(ctx.getSource())))
                        .then(Commands.literal("toggle")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> toggleOffloading(ctx.getSource())))
                        .then(Commands.literal("reset")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> resetStats(ctx.getSource())))
        );
    }

    private static int sendStats(CommandSourceStack source) {
        boolean nativeReady = RustOptMod.isNativeReady();
        boolean active = nativeReady && RustOptConfig.isOffloadingActive();
        int threads = nativeReady ? NativeBridge.getActiveThreadCount() : 0;
        EntityBatchOffloader.MetricsSnapshot m = EntityBatchOffloader.getMetrics();

        String statusLabel;
        ChatFormatting statusColor;
        if (!nativeReady) {
            statusLabel = "FALLBACK (Vanilla — Native Unavailable)";
            statusColor = ChatFormatting.RED;
        } else if (!active) {
            statusLabel = "PAUSED (Vanilla — Disabled)";
            statusColor = ChatFormatting.YELLOW;
        } else {
            statusLabel = "ACTIVE (Rust Native SIMD + Rayon)";
            statusColor = ChatFormatting.GREEN;
        }

        source.sendSuccess(() -> Component.literal("=== RustOpt Telemetry ===")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

        source.sendSuccess(() -> Component.literal("Status: ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal(statusLabel).withStyle(statusColor)), false);

        source.sendSuccess(() -> Component.literal(String.format(
                Locale.ROOT,
                "Platform: %s | Rayon Threads: %d | Threshold: %d entities",
                NativeLoader.getDetectedPlatform(),
                threads,
                RustOptConfig.MIN_ENTITIES_THRESHOLD.get()
        )).withStyle(ChatFormatting.AQUA), false);

        if (!nativeReady && NativeLoader.getFailureReason() != null) {
            source.sendSuccess(() -> Component.literal("Reason: " + NativeLoader.getFailureReason())
                    .withStyle(ChatFormatting.RED), false);
        }

        source.sendSuccess(() -> Component.literal(String.format(
                Locale.ROOT,
                "Rust Compute: avg %.1f µs | peak %.1f µs (Snapshot: %.1f µs, Apply: %.1f µs)",
                m.avgRustMicros(),
                m.peakRustMicros(),
                m.avgSnapshotMicros(),
                m.avgApplyMicros()
        )).withStyle(ChatFormatting.WHITE), false);

        source.sendSuccess(() -> Component.literal(String.format(
                Locale.ROOT,
                "Entities: last %d | peak %d | Off-heap SoA capacity: %d",
                m.lastEntityCount(),
                m.peakEntityCount(),
                m.offHeapCapacity()
        )).withStyle(ChatFormatting.WHITE), false);

        source.sendSuccess(() -> Component.literal(String.format(
                Locale.ROOT,
                "Ticks: %d offloaded | %d below threshold (vanilla)",
                m.totalOffloadedTicks(),
                m.totalSkippedTicks()
        )).withStyle(ChatFormatting.GRAY), false);

        ChunkSendOffloader.TelemetrySnapshot ch = ChunkSendOffloader.getMetrics();
        if (ch.totalChunksSent() > 0L) {
            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "Chunks (Rust dir-sort): avg %.1f µs | %d sent | %d solo bursts paced (last queue: %d)",
                    ch.avgSortMicros(),
                    ch.totalChunksSent(),
                    ch.totalBatchesPaced(),
                    ch.lastPendingCount()
            )).withStyle(ChatFormatting.AQUA), false);
        }

        AiThrottleOffloader.TelemetrySnapshot ai = AiThrottleOffloader.getMetrics();
        if (ai.lastTotalMobs() > 0 || ai.totalAiTicksSkipped() > 0L) {
            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "AI Throttle (Rust): avg %.1f µs | %d/%d mobs throttled | %d AI ticks saved",
                    ai.avgMicros(),
                    ai.lastThrottledMobs(),
                    ai.lastTotalMobs(),
                    ai.totalAiTicksSkipped()
            )).withStyle(ChatFormatting.WHITE), false);
        }

        ItemXpMergeOffloader.TelemetrySnapshot mg = ItemXpMergeOffloader.getMetrics();
        if (mg.totalItemsMerged() > 0L || mg.totalOrbsMerged() > 0L || mg.lastItemCount() > 0) {
            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "Spatial Merge (Rust): avg %.1f µs | %d items merged | %d XP orbs merged",
                    mg.avgMicros(),
                    mg.totalItemsMerged(),
                    mg.totalOrbsMerged()
            )).withStyle(ChatFormatting.WHITE), false);
        }

        // Only displayed when Nuclear Radiation (nuclear_radiation) is installed in the modpack.
        NuclearRadiationCompat.TelemetrySnapshot nr = NuclearRadiationCompat.getMetricsIfLoaded();
        if (nr != null) {
            boolean nrActive = RustOptConfig.isNuclearRadiationAccelActive();
            source.sendSuccess(() -> Component.literal("--- Nuclear Radiation Compat ---")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), false);

            source.sendSuccess(() -> Component.literal("NR Accel: ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(nrActive
                                    ? (nativeReady ? "ACTIVE (Rust SIMD + O(N) Cache)" : "ACTIVE (Java O(N) Cache)")
                                    : "PAUSED")
                            .withStyle(nrActive ? ChatFormatting.GREEN : ChatFormatting.YELLOW)), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "NR Scan: avg %.1f µs (Rust proximity: %.1f µs) | Ticks: %d",
                    nr.avgTotalMicros(),
                    nr.avgRustProximityMicros(),
                    nr.acceleratedTicks()
            )).withStyle(ChatFormatting.WHITE), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "NR Last: %d entities | %d active sources | %d exposed pairs",
                    nr.lastReceivers(),
                    nr.lastActiveSources(),
                    nr.lastExposedPairs()
            )).withStyle(ChatFormatting.AQUA), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "NR Saved: %d dup rescans | %d 0-source skips | %d mutation skips",
                    nr.skippedDuplicateRescans(),
                    nr.fastZeroSourceLookups(),
                    nr.shortCircuitedMutations()
            )).withStyle(ChatFormatting.GRAY), false);
        }

        // Only displayed when Applied Energistics 2 (ae2) is installed in the modpack.
        Ae2Compat.TelemetrySnapshot ae2 = Ae2Compat.getMetricsIfLoaded();
        if (ae2 != null) {
            boolean ae2Active = RustOptConfig.isAe2AccelActive();
            source.sendSuccess(() -> Component.literal("--- Applied Energistics 2 Compat ---")
                    .withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD), false);

            source.sendSuccess(() -> Component.literal("AE2 Accel: ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(ae2Active
                                    ? (nativeReady ? "ACTIVE (O(W) Watch + Rust SIMD Diff)" : "ACTIVE (Java O(W) Diff)")
                                    : "PAUSED")
                            .withStyle(ae2Active ? ChatFormatting.GREEN : ChatFormatting.YELLOW)), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "AE2 Diff: avg %.1f µs (Rust SIMD: %.1f µs) | Grids: %d | Refresh: %dt",
                    ae2.avgDiffMicros(),
                    ae2.avgRustDiffMicros(),
                    ae2.activeGrids(),
                    RustOptConfig.AE2_CACHE_REFRESH_INTERVAL.get()
            )).withStyle(ChatFormatting.WHITE), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "AE2 Keys: %d tracked | %d watched | %d changed last tick",
                    ae2.lastTrackedKeys(),
                    ae2.lastWatchedKeys(),
                    ae2.lastChangedKeys()
            )).withStyle(ChatFormatting.AQUA), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "AE2 Ticks: %d O(W) fast-path | %d Rust full-diff | %d throttled",
                    ae2.watchedFastPathTicks(),
                    ae2.rustFullDiffTicks(),
                    ae2.throttledRefreshTicks()
            )).withStyle(ChatFormatting.GRAY), false);
        }

        // Only displayed on Client / Integrated Server (never loaded on Dedicated Servers).
        ClientRenderCompat.TelemetrySnapshot client = ClientRenderCompat.getMetricsIfClient();
        if (client != null && client.totalFrames() > 0L) {
            boolean clientActive = RustOptConfig.isClientRenderAccelActive();
            source.sendSuccess(() -> Component.literal("--- Client Render Culling (FPS) ---")
                    .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);

            source.sendSuccess(() -> Component.literal("Render Accel: ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(clientActive
                                    ? (nativeReady ? "ACTIVE (Rust SIMD Frustum + Crowd LOD)" : "ACTIVE (Java Fallback)")
                                    : "PAUSED")
                            .withStyle(clientActive ? ChatFormatting.GREEN : ChatFormatting.YELLOW)), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "FPS: %.1f (%.2f ms/frame) | Rust Cull: avg %.1f µs",
                    client.avgFps(),
                    client.avgFrameMs(),
                    client.avgRustCullMicros()
            )).withStyle(ChatFormatting.WHITE), false);

            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "Culled/frame: %d/%d entities | %d shadows | %d BlockEntities | %d particles",
                    client.lastCulledEntities(),
                    client.lastTotalEntities(),
                    client.lastCulledShadows(),
                    client.lastCulledBlockEntities(),
                    client.lastCulledParticles()
            )).withStyle(ChatFormatting.AQUA), false);
        }

        if (AdaptiveGovernor.isActive()) {
            int sp = AdaptiveGovernor.getServerPressure();
            int cp = AdaptiveGovernor.getClientPressure();
            ChatFormatting govColor = (sp > 0 || cp > 0) ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "Adaptive Governor: Server P%d (%.1f mspt) | Client P%d (%.0f fps)",
                    sp, AdaptiveGovernor.getLastServerMspt(),
                    cp, AdaptiveGovernor.getLastClientFps()
            )).withStyle(govColor), false);
        }

        return 1;
    }

    private static int sendBreakdown(CommandSourceStack source) {
        boolean nativeReady = RustOptMod.isNativeReady();
        EntityBatchOffloader.MetricsSnapshot phys = EntityBatchOffloader.getMetrics();
        AiThrottleOffloader.TelemetrySnapshot ai = AiThrottleOffloader.getMetrics();
        ItemXpMergeOffloader.TelemetrySnapshot mg = ItemXpMergeOffloader.getMetrics();
        ChunkSendOffloader.TelemetrySnapshot ch = ChunkSendOffloader.getMetrics();
        Ae2Compat.TelemetrySnapshot ae2 = Ae2Compat.getMetricsIfLoaded();
        NuclearRadiationCompat.TelemetrySnapshot nr = NuclearRadiationCompat.getMetricsIfLoaded();
        ClientRenderCompat.TelemetrySnapshot client = ClientRenderCompat.getMetricsIfClient();

        double totalServerRustUs = phys.avgRustMicros() + ai.avgMicros() + mg.avgMicros()
                + ch.avgSortMicros()
                + (ae2 != null ? ae2.avgRustDiffMicros() : 0.0)
                + (nr != null ? nr.avgRustProximityMicros() : 0.0);

        source.sendSuccess(() -> Component.literal("=== RustOpt Accelerator Breakdown ===")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

        sendRow(source, "1. Physics Collisions",
                nativeReady && RustOptConfig.isOffloadingActive(),
                String.format(Locale.ROOT, "Rust %.1f µs (Snap %.1f / Apply %.1f) | %d/%d ents",
                        phys.avgRustMicros(), phys.avgSnapshotMicros(), phys.avgApplyMicros(),
                        phys.lastEntityCount(), RustOptConfig.MIN_ENTITIES_THRESHOLD.get()));

        sendRow(source, "2. Mob AI Throttle",
                nativeReady && RustOptConfig.isAiThrottleActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d/%d throttled | %d ticks saved (mid=%dt, far=%dt)",
                        ai.avgMicros(), ai.lastThrottledMobs(), ai.lastTotalMobs(), ai.totalAiTicksSkipped(),
                        AdaptiveGovernor.effectiveAiMidInterval(RustOptConfig.AI_MID_INTERVAL.get()),
                        AdaptiveGovernor.effectiveAiFarInterval(RustOptConfig.AI_FAR_INTERVAL.get())));

        sendRow(source, "3. Item/XP Merge",
                nativeReady && RustOptConfig.isItemMergeActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d items + %d XP merged",
                        mg.avgMicros(), mg.totalItemsMerged(), mg.totalOrbsMerged()));

        sendRow(source, "4. Chunk Priority",
                nativeReady && RustOptConfig.isChunkLoadingAccelActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d sent | %d bursts paced",
                        ch.avgSortMicros(), ch.totalChunksSent(), ch.totalBatchesPaced()));

        if (ae2 != null) {
            sendRow(source, "5. AE2 Storage Diff",
                    RustOptConfig.isAe2AccelActive(),
                    String.format(Locale.ROOT, "Total %.1f µs (Rust %.1f µs) | %d grids | refresh=%dt",
                            ae2.avgDiffMicros(), ae2.avgRustDiffMicros(), ae2.activeGrids(),
                            AdaptiveGovernor.effectiveAe2RefreshInterval(RustOptConfig.AE2_CACHE_REFRESH_INTERVAL.get())));
        }

        if (nr != null) {
            sendRow(source, "6. Nuclear Radiation",
                    RustOptConfig.isNuclearRadiationAccelActive(),
                    String.format(Locale.ROOT, "Total %.1f µs (Rust %.1f µs) | %d exposed pairs",
                            nr.avgTotalMicros(), nr.avgRustProximityMicros(), nr.lastExposedPairs()));
        }

        if (client != null) {
            sendRow(source, "7. Client Render Cull",
                    RustOptConfig.isClientRenderAccelActive(),
                    String.format(Locale.ROOT, "Rust %.1f µs | %.1f FPS | culled %dE / %dS / %dBE / %dP",
                            client.avgRustCullMicros(), client.avgFps(),
                            client.lastCulledEntities(), client.lastCulledShadows(),
                            client.lastCulledBlockEntities(), client.lastCulledParticles()));
        }

        source.sendSuccess(() -> Component.literal(String.format(
                Locale.ROOT,
                "Server Rust Sum: %.1f µs/tick | Adaptive Governor: %s (Srv P%d, Cli P%d)",
                totalServerRustUs,
                AdaptiveGovernor.isActive() ? "ON" : "OFF",
                AdaptiveGovernor.getServerPressure(),
                AdaptiveGovernor.getClientPressure()
        )).withStyle(ChatFormatting.AQUA), false);

        return 1;
    }

    private static void sendRow(CommandSourceStack source, String name, boolean active, String detail) {
        source.sendSuccess(() -> Component.literal(name + " ")
                .withStyle(ChatFormatting.WHITE)
                .append(Component.literal(active ? "[ON] " : "[OFF] ")
                        .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY))
                .append(Component.literal(detail).withStyle(ChatFormatting.GRAY)), false);
    }

    private static int toggleOffloading(CommandSourceStack source) {
        boolean nowEnabled = RustOptConfig.toggleRuntimeEnabled();
        source.sendSuccess(() -> Component.literal("[RustOpt] Offloading is now " + (nowEnabled ? "ENABLED" : "DISABLED") + ".")
                .withStyle(nowEnabled ? ChatFormatting.GREEN : ChatFormatting.YELLOW), true);
        if (AdaptiveGovernor.isActive()) {
            int sp = AdaptiveGovernor.getServerPressure();
            int cp = AdaptiveGovernor.getClientPressure();
            ChatFormatting govColor = (sp > 0 || cp > 0) ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "Adaptive Governor: Server P%d (%.1f mspt) | Client P%d (%.0f fps)",
                    sp, AdaptiveGovernor.getLastServerMspt(),
                    cp, AdaptiveGovernor.getLastClientFps()
            )).withStyle(govColor), false);
        }

        return 1;
    }
    private static int sendBreakdown(CommandSourceStack source) {
        boolean nativeReady = RustOptMod.isNativeReady();
        EntityBatchOffloader.MetricsSnapshot phys = EntityBatchOffloader.getMetrics();
        AiThrottleOffloader.TelemetrySnapshot ai = AiThrottleOffloader.getMetrics();
        ItemXpMergeOffloader.TelemetrySnapshot mg = ItemXpMergeOffloader.getMetrics();
        ChunkSendOffloader.TelemetrySnapshot ch = ChunkSendOffloader.getMetrics();
        Ae2Compat.TelemetrySnapshot ae2 = Ae2Compat.getMetricsIfLoaded();
        NuclearRadiationCompat.TelemetrySnapshot nr = NuclearRadiationCompat.getMetricsIfLoaded();
        ClientRenderCompat.TelemetrySnapshot client = ClientRenderCompat.getMetricsIfClient();

        double totalServerRustUs = phys.avgRustMicros() + ai.avgMicros() + mg.avgMicros()
                + ch.avgSortMicros()
                + (ae2 != null ? ae2.avgRustDiffMicros() : 0.0)
                + (nr != null ? nr.avgRustProximityMicros() : 0.0);

        source.sendSuccess(() -> Component.literal("=== RustOpt Accelerator Breakdown ===")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

        sendRow(source, "1. Physics Collisions",
                nativeReady && RustOptConfig.isOffloadingActive(),
                String.format(Locale.ROOT, "Rust %.1f µs (Snap %.1f / Apply %.1f) | %d/%d ents",
                        phys.avgRustMicros(), phys.avgSnapshotMicros(), phys.avgApplyMicros(),
                        phys.lastEntityCount(), RustOptConfig.MIN_ENTITIES_THRESHOLD.get()));

        sendRow(source, "2. Mob AI Throttle",
                nativeReady && RustOptConfig.isAiThrottleActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d/%d throttled | %d ticks saved (mid=%dt, far=%dt)",
                        ai.avgMicros(), ai.lastThrottledMobs(), ai.lastTotalMobs(), ai.totalAiTicksSkipped(),
                        AdaptiveGovernor.effectiveAiMidInterval(RustOptConfig.AI_MID_INTERVAL.get()),
                        AdaptiveGovernor.effectiveAiFarInterval(RustOptConfig.AI_FAR_INTERVAL.get())));

        sendRow(source, "3. Item/XP Merge",
                nativeReady && RustOptConfig.isItemMergeActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d items + %d XP merged",
                        mg.avgMicros(), mg.totalItemsMerged(), mg.totalOrbsMerged()));

        sendRow(source, "4. Chunk Priority",
                nativeReady && RustOptConfig.isChunkLoadingAccelActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d sent | %d bursts paced",
                        ch.avgSortMicros(), ch.totalChunksSent(), ch.totalBatchesPaced()));

        if (ae2 != null) {
            sendRow(source, "5. AE2 Storage Diff",
                    RustOptConfig.isAe2AccelActive(),
                    String.format(Locale.ROOT, "Total %.1f µs (Rust %.1f µs) | %d grids | refresh=%dt",
                            ae2.avgDiffMicros(), ae2.avgRustDiffMicros(), ae2.activeGrids(),
                            AdaptiveGovernor.effectiveAe2RefreshInterval(RustOptConfig.AE2_CACHE_REFRESH_INTERVAL.get())));
        }

        if (nr != null) {
            sendRow(source, "6. Nuclear Radiation",
                    RustOptConfig.isNuclearRadiationAccelActive(),
                    String.format(Locale.ROOT, "Total %.1f µs (Rust %.1f µs) | %d exposed pairs",
                            nr.avgTotalMicros(), nr.avgRustProximityMicros(), nr.lastExposedPairs()));
        }

        if (client != null) {
            sendRow(source, "7. Client Render Cull",
                    RustOptConfig.isClientRenderAccelActive(),
                    String.format(Locale.ROOT, "Rust %.1f µs | %.1f FPS | culled %dE / %dS / %dBE / %dP",
                            client.avgRustCullMicros(), client.avgFps(),
                            client.lastCulledEntities(), client.lastCulledShadows(),
                            client.lastCulledBlockEntities(), client.lastCulledParticles()));
        }

        source.sendSuccess(() -> Component.literal(String.format(
                Locale.ROOT,
                "Server Rust Sum: %.1f µs/tick | Adaptive Governor: %s (Srv P%d, Cli P%d)",
                totalServerRustUs,
                AdaptiveGovernor.isActive() ? "ON" : "OFF",
                AdaptiveGovernor.getServerPressure(),
                AdaptiveGovernor.getClientPressure()
        )).withStyle(ChatFormatting.AQUA), false);

        return 1;
    }

    private static void sendRow(CommandSourceStack source, String name, boolean active, String detail) {
        source.sendSuccess(() -> Component.literal(name + " ")
                .withStyle(ChatFormatting.WHITE)
                .append(Component.literal(active ? "[ON] " : "[OFF] ")
                        .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY))
                .append(Component.literal(detail).withStyle(ChatFormatting.GRAY)), false);
    }

    private static int resetStats(CommandSourceStack source) {
        EntityBatchOffloader.resetMetrics();
        AiThrottleOffloader.resetMetrics();
        ItemXpMergeOffloader.resetMetrics();
        ChunkSendOffloader.resetMetrics();
        AdaptiveGovernor.reset();
        NuclearRadiationCompat.resetMetricsIfLoaded();
        Ae2Compat.resetMetricsIfLoaded();
        ClientRenderCompat.resetMetricsIfClient();
        source.sendSuccess(() -> Component.literal("[RustOpt] Telemetry counters reset.")
                .withStyle(ChatFormatting.GREEN), false);
        if (AdaptiveGovernor.isActive()) {
            int sp = AdaptiveGovernor.getServerPressure();
            int cp = AdaptiveGovernor.getClientPressure();
            ChatFormatting govColor = (sp > 0 || cp > 0) ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
            source.sendSuccess(() -> Component.literal(String.format(
                    Locale.ROOT,
                    "Adaptive Governor: Server P%d (%.1f mspt) | Client P%d (%.0f fps)",
                    sp, AdaptiveGovernor.getLastServerMspt(),
                    cp, AdaptiveGovernor.getLastClientFps()
            )).withStyle(govColor), false);
        }

        return 1;
    }

    private static int sendBreakdown(CommandSourceStack source) {
        boolean nativeReady = RustOptMod.isNativeReady();
        EntityBatchOffloader.MetricsSnapshot phys = EntityBatchOffloader.getMetrics();
        AiThrottleOffloader.TelemetrySnapshot ai = AiThrottleOffloader.getMetrics();
        ItemXpMergeOffloader.TelemetrySnapshot mg = ItemXpMergeOffloader.getMetrics();
        ChunkSendOffloader.TelemetrySnapshot ch = ChunkSendOffloader.getMetrics();
        Ae2Compat.TelemetrySnapshot ae2 = Ae2Compat.getMetricsIfLoaded();
        NuclearRadiationCompat.TelemetrySnapshot nr = NuclearRadiationCompat.getMetricsIfLoaded();
        ClientRenderCompat.TelemetrySnapshot client = ClientRenderCompat.getMetricsIfClient();

        double totalServerRustUs = phys.avgRustMicros() + ai.avgMicros() + mg.avgMicros()
                + ch.avgSortMicros()
                + (ae2 != null ? ae2.avgRustDiffMicros() : 0.0)
                + (nr != null ? nr.avgRustProximityMicros() : 0.0);

        source.sendSuccess(() -> Component.literal("=== RustOpt Accelerator Breakdown ===")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);

        sendRow(source, "1. Physics Collisions",
                nativeReady && RustOptConfig.isOffloadingActive(),
                String.format(Locale.ROOT, "Rust %.1f µs (Snap %.1f / Apply %.1f) | %d/%d ents",
                        phys.avgRustMicros(), phys.avgSnapshotMicros(), phys.avgApplyMicros(),
                        phys.lastEntityCount(), RustOptConfig.MIN_ENTITIES_THRESHOLD.get()));

        sendRow(source, "2. Mob AI Throttle",
                nativeReady && RustOptConfig.isAiThrottleActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d/%d throttled | %d ticks saved (mid=%dt, far=%dt)",
                        ai.avgMicros(), ai.lastThrottledMobs(), ai.lastTotalMobs(), ai.totalAiTicksSkipped(),
                        AdaptiveGovernor.effectiveAiMidInterval(RustOptConfig.AI_MID_INTERVAL.get()),
                        AdaptiveGovernor.effectiveAiFarInterval(RustOptConfig.AI_FAR_INTERVAL.get())));

        sendRow(source, "3. Item/XP Merge",
                nativeReady && RustOptConfig.isItemMergeActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d items + %d XP merged",
                        mg.avgMicros(), mg.totalItemsMerged(), mg.totalOrbsMerged()));

        sendRow(source, "4. Chunk Priority",
                nativeReady && RustOptConfig.isChunkLoadingAccelActive(),
                String.format(Locale.ROOT, "Rust %.1f µs | %d sent | %d bursts paced",
                        ch.avgSortMicros(), ch.totalChunksSent(), ch.totalBatchesPaced()));

        if (ae2 != null) {
            sendRow(source, "5. AE2 Storage Diff",
                    RustOptConfig.isAe2AccelActive(),
                    String.format(Locale.ROOT, "Total %.1f µs (Rust %.1f µs) | %d grids | refresh=%dt",
                            ae2.avgDiffMicros(), ae2.avgRustDiffMicros(), ae2.activeGrids(),
                            AdaptiveGovernor.effectiveAe2RefreshInterval(RustOptConfig.AE2_CACHE_REFRESH_INTERVAL.get())));
        }

        if (nr != null) {
            sendRow(source, "6. Nuclear Radiation",
                    RustOptConfig.isNuclearRadiationAccelActive(),
                    String.format(Locale.ROOT, "Total %.1f µs (Rust %.1f µs) | %d exposed pairs",
                            nr.avgTotalMicros(), nr.avgRustProximityMicros(), nr.lastExposedPairs()));
        }

        if (client != null) {
            sendRow(source, "7. Client Render Cull",
                    RustOptConfig.isClientRenderAccelActive(),
                    String.format(Locale.ROOT, "Rust %.1f µs | %.1f FPS | culled %dE / %dS / %dBE / %dP",
                            client.avgRustCullMicros(), client.avgFps(),
                            client.lastCulledEntities(), client.lastCulledShadows(),
                            client.lastCulledBlockEntities(), client.lastCulledParticles()));
        }

        source.sendSuccess(() -> Component.literal(String.format(
                Locale.ROOT,
                "Server Rust Sum: %.1f µs/tick | Adaptive Governor: %s (Srv P%d, Cli P%d)",
                totalServerRustUs,
                AdaptiveGovernor.isActive() ? "ON" : "OFF",
                AdaptiveGovernor.getServerPressure(),
                AdaptiveGovernor.getClientPressure()
        )).withStyle(ChatFormatting.AQUA), false);

        return 1;
    }

    private static void sendRow(CommandSourceStack source, String name, boolean active, String detail) {
        source.sendSuccess(() -> Component.literal(name + " ")
                .withStyle(ChatFormatting.WHITE)
                .append(Component.literal(active ? "[ON] " : "[OFF] ")
                        .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY))
                .append(Component.literal(detail).withStyle(ChatFormatting.GRAY)), false);
    }
}
