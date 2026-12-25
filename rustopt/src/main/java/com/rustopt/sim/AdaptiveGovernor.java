package com.rustopt.sim;

import com.rustopt.RustOptConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Hysteresis-protected adaptive MSPT / FPS governor for heavy late-game modded bases.
 *
 * <p>Leaves all settings untouched while the game is smooth ({@code MSPT < targetHighMspt}
 * and {@code FPS >= targetLowFps}). Under sustained load, progressively tightens non-breaking
 * knobs (AE2 background diff cadence, distant AI intervals, particle & crowd budgets) and
 * automatically relaxes them once load subsides.
 */
public final class AdaptiveGovernor {
    private static final int SERVER_ESCALATE_TICKS = 20;
    private static final int SERVER_RECOVER_TICKS = 40;
    private static final int CLIENT_ESCALATE_FRAMES = 60;
    private static final int CLIENT_RECOVER_FRAMES = 120;

    private static volatile int serverPressure = 0; // 0 = nominal, 1 = moderate, 2 = high
    private static volatile int clientPressure = 0; // 0 = nominal, 1 = moderate, 2 = high
    private static volatile double lastServerMspt = 0.0;
    private static volatile double lastClientFps = 0.0;

    private static long lastServerSampleTick = Long.MIN_VALUE;
    private static int serverHighStreak = 0;
    private static int serverLowStreak = 0;
    private static int clientLowStreak = 0;
    private static int clientHighStreak = 0;

    private AdaptiveGovernor() {
    }

    public static boolean isActive() {
        return RustOptConfig.isAdaptiveGovernorActive();
    }

    public static void onServerLevelTick(ServerLevel level) {
        if (!isActive() || level == null) {
            serverPressure = 0;
            return;
        }
        long gameTime = level.getGameTime();
        if (gameTime == lastServerSampleTick) {
            return;
        }
        lastServerSampleTick = gameTime;

        MinecraftServer server = level.getServer();
        if (server == null) {
            return;
        }
        double mspt = server.getAverageTickTimeNanos() / 1_000_000.0;
        if (mspt <= 0.0 || !Double.isFinite(mspt)) {
            return;
        }
        lastServerMspt = mspt;

        double high = RustOptConfig.ADAPTIVE_HIGH_MSPT.get();
        double critical = high + 8.0;
        double recover = RustOptConfig.ADAPTIVE_RECOVER_MSPT.get();

        if (serverPressure == 0) {
            if (mspt >= high) {
                if (++serverHighStreak >= SERVER_ESCALATE_TICKS) {
                    serverPressure = mspt >= critical ? 2 : 1;
                    serverHighStreak = 0;
                    serverLowStreak = 0;
                }
            } else {
                serverHighStreak = 0;
            }
        } else if (serverPressure == 1) {
            if (mspt >= critical) {
                serverLowStreak = 0;
                if (++serverHighStreak >= SERVER_ESCALATE_TICKS) {
                    serverPressure = 2;
                    serverHighStreak = 0;
                }
            } else if (mspt <= recover) {
                serverHighStreak = 0;
                if (++serverLowStreak >= SERVER_RECOVER_TICKS) {
                    serverPressure = 0;
                    serverLowStreak = 0;
                }
            } else {
                serverHighStreak = 0;
                serverLowStreak = 0;
            }
        } else {
            if (mspt <= high) {
                if (++serverLowStreak >= SERVER_RECOVER_TICKS) {
                    serverPressure = (mspt <= recover) ? 0 : 1;
                    serverLowStreak = 0;
                    serverHighStreak = 0;
                }
            } else {
                serverLowStreak = 0;
            }
        }
    }

    public static void onClientFrame(double avgFps) {
        if (!isActive()) {
            clientPressure = 0;
            return;
        }
        if (avgFps <= 0.1 || !Double.isFinite(avgFps)) {
            return;
        }
        lastClientFps = avgFps;

        double low = RustOptConfig.ADAPTIVE_LOW_FPS.get();
        double critical = Math.max(15.0, low * 0.67);
        double recover = RustOptConfig.ADAPTIVE_RECOVER_FPS.get();

        if (clientPressure == 0) {
            if (avgFps < low) {
                if (++clientLowStreak >= CLIENT_ESCALATE_FRAMES) {
                    clientPressure = avgFps < critical ? 2 : 1;
                    clientLowStreak = 0;
                    clientHighStreak = 0;
                }
            } else {
                clientLowStreak = 0;
            }
        } else if (clientPressure == 1) {
            if (avgFps < critical) {
                clientHighStreak = 0;
                if (++clientLowStreak >= CLIENT_ESCALATE_FRAMES) {
                    clientPressure = 2;
                    clientLowStreak = 0;
                }
            } else if (avgFps >= recover) {
                clientLowStreak = 0;
                if (++clientHighStreak >= CLIENT_RECOVER_FRAMES) {
                    clientPressure = 0;
                    clientHighStreak = 0;
                }
            } else {
                clientLowStreak = 0;
                clientHighStreak = 0;
            }
        } else {
            if (avgFps >= low) {
                if (++clientHighStreak >= CLIENT_RECOVER_FRAMES) {
                    clientPressure = (avgFps >= recover) ? 0 : 1;
                    clientHighStreak = 0;
                    clientLowStreak = 0;
                }
            } else {
                clientHighStreak = 0;
            }
        }
    }

    public static int effectiveAe2RefreshInterval(int configured) {
        if (!isActive() || serverPressure == 0) {
            return configured;
        }
        return serverPressure >= 2 ? Math.max(configured, 3) : Math.max(configured, 2);
    }

    public static int effectiveAiMidInterval(int configured) {
        if (!isActive() || serverPressure == 0) {
            return configured;
        }
        return Math.min(10, configured + serverPressure);
    }

    public static int effectiveAiFarInterval(int configured) {
        if (!isActive() || serverPressure == 0) {
            return configured;
        }
        return Math.min(20, configured + serverPressure * 2);
    }

    public static int effectiveMaxParticles(int configured) {
        if (configured <= 0 || !isActive() || clientPressure == 0) {
            return configured;
        }
        double factor = clientPressure >= 2 ? 0.35 : 0.60;
        return Math.max(100, (int) Math.round(configured * factor));
    }

    public static double effectiveParticleMaxDist(double configured) {
        if (!isActive() || clientPressure == 0) {
            return configured;
        }
        double factor = clientPressure >= 2 ? 0.65 : 0.80;
        return Math.max(8.0, configured * factor);
    }

    public static int effectiveMaxEntitiesPerCell(int configured) {
        if (configured <= 0 || !isActive() || clientPressure == 0) {
            return configured;
        }
        double factor = clientPressure >= 2 ? 0.50 : 0.70;
        return Math.max(6, (int) Math.round(configured * factor));
    }

    public static int getServerPressure() {
        return isActive() ? serverPressure : 0;
    }

    public static int getClientPressure() {
        return isActive() ? clientPressure : 0;
    }

    public static double getLastServerMspt() {
        return lastServerMspt;
    }

    public static double getLastClientFps() {
        return lastClientFps;
    }

    public static void reset() {
        serverPressure = 0;
        clientPressure = 0;
        lastServerMspt = 0.0;
        lastClientFps = 0.0;
        lastServerSampleTick = Long.MIN_VALUE;
        serverHighStreak = 0;
        serverLowStreak = 0;
        clientLowStreak = 0;
        clientHighStreak = 0;
    }
}
