package com.beyondentropy.entropicresearch.network;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers custom NeoForge network payloads for Entropic Research.
 */
public final class ERNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private ERNetwork() {}

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(
                CraftingTreeSyncPayload.TYPE,
                CraftingTreeSyncPayload.STREAM_CODEC,
                ERNetwork::handleCraftingTreeSync
        );
    }

    private static void handleCraftingTreeSync(CraftingTreeSyncPayload payload, IPayloadContext context) {
        if (!FMLEnvironment.dist.isClient()) {
            return;
        }
        context.enqueueWork(() -> com.beyondentropy.entropicresearch.client.CraftingTreeClientCache.update(
                payload.containerId(),
                payload.hasAnalyzer(),
                payload.root()
        ));
    }
}
