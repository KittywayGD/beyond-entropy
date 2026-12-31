package com.beyondentropy.entropicresearch;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ERConfig {
    public static final ModConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder serverBuilder = new ModConfigSpec.Builder();
        SERVER = new Server(serverBuilder);
        SERVER_SPEC = serverBuilder.build();

        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    private ERConfig() {}

    public static boolean enableMultiblockAnimations() {
        return !CLIENT_SPEC.isLoaded() || CLIENT.enableMultiblockAnimations.get();
    }

    public static boolean enableAmbientParticles() {
        return !CLIENT_SPEC.isLoaded() || CLIENT.enableAmbientParticles.get();
    }

    public static boolean lightweightRenderMode() {
        return CLIENT_SPEC.isLoaded() && CLIENT.lightweightRenderMode.get();
    }

    public static int multiblockRenderDistance() {
        return CLIENT_SPEC.isLoaded() ? CLIENT.multiblockRenderDistance.get() : 160;
    }

    public static boolean isNetherDisabled() {
        return !SERVER_SPEC.isLoaded() || SERVER.disableNether.get();
    }

    public static boolean enableFastAe2Crafting() {
        return !SERVER_SPEC.isLoaded() || SERVER.enableFastAe2Crafting.get();
    }

    public static boolean logFastAe2Crafting() {
        return !SERVER_SPEC.isLoaded() || SERVER.logFastAe2Crafting.get();
    }

    public static final class Server {
        public final ModConfigSpec.BooleanValue enableDebugLogging;
        public final ModConfigSpec.BooleanValue disableNether;
        public final ModConfigSpec.BooleanValue enableFastAe2Crafting;
        public final ModConfigSpec.BooleanValue logFastAe2Crafting;

        private Server(ModConfigSpec.Builder builder) {
            builder.push("diagnostics");
            enableDebugLogging = builder
                    .comment("Enable verbose diagnostic logging for machines, multiblocks, and research systems.")
                    .define("enableDebugLogging", false);
            builder.pop();

            builder.push("skyblock");
            disableNether = builder
                    .comment("Seal the Nether dimension in Beyond Entropy Skyblock (blocks Nether portals and travel to minecraft:the_nether).")
                    .define("disableNether", true);
            builder.pop();

            builder.push("ae2_optimization");
            enableFastAe2Crafting = builder
                    .comment("Enable O(|V|+|E|) topological DAG fast-path solver for AE2 autocrafting calculations (auto-falls back to vanilla AE2 for cyclic or ambiguous graphs).")
                    .define("enableFastAe2Crafting", true);
            logFastAe2Crafting = builder
                    .comment("Log solve time (in ms) for large AE2 autocrafting plans (>= 10,000 bytes or >= 1 ms) solved by the DAG fast-path.")
                    .define("logFastAe2Crafting", true);
            builder.pop();
        }
    }

    public static final class Client {
        public final ModConfigSpec.BooleanValue enableMultiblockAnimations;
        public final ModConfigSpec.BooleanValue enableAmbientParticles;
        public final ModConfigSpec.BooleanValue lightweightRenderMode;
        public final ModConfigSpec.IntValue multiblockRenderDistance;

        private Client(ModConfigSpec.Builder builder) {
            builder.push("rendering");
            enableMultiblockAnimations = builder
                    .comment("Render real-time 3D animations inside formed multiblocks (cores, rings, beams, singularity).")
                    .define("enableMultiblockAnimations", true);
            enableAmbientParticles = builder
                    .comment("Spawn ambient particles around active multiblocks on the client.")
                    .define("enableAmbientParticles", true);
            lightweightRenderMode = builder
                    .comment("Reduce 3D mesh subdivisions, skip orbiting item renders and throttle ambient particles to improve FPS.")
                    .define("lightweightRenderMode", false);
            multiblockRenderDistance = builder
                    .comment("Maximum view distance (in blocks) for multiblock 3D animations.")
                    .defineInRange("multiblockRenderDistance", 160, 16, 384);
            builder.pop();
        }
    }
}
