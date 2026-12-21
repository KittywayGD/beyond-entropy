package com.beyondentropy.entropicresearch.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

/**
 * Déclencheur d'Advancement vanilla émis quand un joueur complète une recherche (CORE-14 / RES-08).
 */
public final class ResearchCompletedTrigger extends SimpleCriterionTrigger<ResearchCompletedTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, String researchId) {
        trigger(player, instance -> instance.matches(researchId));
    }

    public record TriggerInstance(
            Optional<ContextAwarePredicate> player,
            String researchId
    ) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.STRING.fieldOf("research_id").forGetter(TriggerInstance::researchId)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(String completedId) {
            return researchId.isEmpty() || researchId.equals(completedId);
        }

        public static Criterion<TriggerInstance> of(String researchId) {
            return ERTriggers.RESEARCH_COMPLETED.get().createCriterion(
                    new TriggerInstance(Optional.empty(), researchId)
            );
        }
    }
}
