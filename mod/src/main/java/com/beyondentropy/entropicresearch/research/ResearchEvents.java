package com.beyondentropy.entropicresearch.research;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.advancement.ERTriggers;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Resynchronise de façon idempotente les Advancements de recherche à la connexion du joueur.
 * Garantit qu'aucun joueur ne reste bloqué si une analyse du Banc de recherche s'est terminée
 * pendant son absence (chunk maintenu chargé en multijoueur).
 */
@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class ResearchEvents {
    private ResearchEvents() {}

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Set<String> completed = ResearchSavedData.get(player.server).getCompleted(player.getUUID());
        for (String researchId : completed) {
            ERTriggers.RESEARCH_COMPLETED.get().trigger(player, researchId);
        }
    }
}
