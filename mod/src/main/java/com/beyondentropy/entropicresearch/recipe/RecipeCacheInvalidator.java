package com.beyondentropy.entropicresearch.recipe;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * Invalide proprement les caches de recettes des machines lors d'un /reload (CORE-10).
 */
@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class RecipeCacheInvalidator {
    private static final AtomicLong EPOCH = new AtomicLong(0L);

    private RecipeCacheInvalidator() {}

    public static long currentEpoch() {
        return EPOCH.get();
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener((ResourceManagerReloadListener) resourceManager -> {
            long next = EPOCH.incrementAndGet();
            EntropicResearch.LOGGER.debug("Invalidated machine recipe caches (epoch={})", next);
        });
    }
}
