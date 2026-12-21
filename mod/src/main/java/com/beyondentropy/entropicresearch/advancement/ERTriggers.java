package com.beyondentropy.entropicresearch.advancement;

import com.beyondentropy.entropicresearch.EntropicResearch;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ERTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, EntropicResearch.MOD_ID);

    public static final DeferredHolder<CriterionTrigger<?>, MultiblockFormedTrigger> MULTIBLOCK_FORMED =
            TRIGGERS.register("multiblock_formed", MultiblockFormedTrigger::new);

    public static final DeferredHolder<CriterionTrigger<?>, ResearchCompletedTrigger> RESEARCH_COMPLETED =
            TRIGGERS.register("research_completed", ResearchCompletedTrigger::new);

    private ERTriggers() {}

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
