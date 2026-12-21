package com.beyondentropy.entropicresearch;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ERConfig {
    public static final ModConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SERVER = new Server(builder);
        SERVER_SPEC = builder.build();
    }

    private ERConfig() {}

    public static final class Server {
        public final ModConfigSpec.BooleanValue enableDebugLogging;

        private Server(ModConfigSpec.Builder builder) {
            builder.push("diagnostics");
            enableDebugLogging = builder
                    .comment("Enable verbose diagnostic logging for machines, multiblocks, and research systems.")
                    .define("enableDebugLogging", false);
            builder.pop();
        }
    }
}
