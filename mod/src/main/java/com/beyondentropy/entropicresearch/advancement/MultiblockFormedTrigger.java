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
 * Déclencheur d'Advancement vanilla émis quand un joueur forme un multiblock (CORE-14).
 * Permet à FTB Quests de valider la formation sans dépendance Java.
 */
public final class MultiblockFormedTrigger extends SimpleCriterionTrigger<MultiblockFormedTrigger.TriggerInstance> {
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, String multiblockId) {
        trigger(player, instance -> instance.matches(multiblockId));
    }

    public record TriggerInstance(
            Optional<ContextAwarePredicate> player,
            String multiblockId
    ) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.STRING.fieldOf("multiblock_id").forGetter(TriggerInstance::multiblockId)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(String formedId) {
            return multiblockId.isEmpty() || multiblockId.equals(formedId);
        }

        public static Criterion<TriggerInstance> of(String multiblockId) {
            return ERTriggers.MULTIBLOCK_FORMED.get().createCriterion(
                    new TriggerInstance(Optional.empty(), multiblockId)
            );
        }
    }
}
