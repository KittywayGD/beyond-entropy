package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.research.ResearchDefinition;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.List;
import net.minecraft.network.chat.Component;

/**
 * Permet de consulter tous les nœuds de recherche et leurs échantillons directement dans EMI.
 */
public final class ResearchEmiRecipe extends BasicEmiRecipe {
    private final ResearchDefinition research;

    public ResearchEmiRecipe(ResearchDefinition research) {
        super(EREmiPlugin.RESEARCH_CATEGORY, EntropicResearch.id("/research/" + research.id()), 148, 48);
        this.research = research;
        this.inputs = List.of(
                EmiStack.of(research.sampleA().get()),
                EmiStack.of(research.sampleB().get())
        );
        this.outputs = List.of();
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        Component header = Component.literal("[" + research.tierLabel() + "] ")
                .append(Component.translatable(research.titleKey()));
        widgets.addText(header, 4, 3, 0xFF1F2937, false);

        widgets.addSlot(inputs.get(0), 6, 18);
        widgets.addSlot(inputs.get(1), 28, 18);
        widgets.addFillingArrow(52, 19, research.durationTicks() * 50);

        String seconds = String.format("%.1fs", research.durationTicks() / 20.0);
        widgets.addText(Component.literal(seconds), 84, 23, 0xFF404040, false);

        if (!research.prerequisites().isEmpty()) {
            Component prereq = Component.translatable(
                    "emi.entropic_research.prereq",
                    Component.translatable("research.entropic_research." + research.prerequisites().getFirst() + ".title")
            );
            widgets.addText(prereq, 4, 39, 0xFF555555, false);
        }
    }
}
