package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.SieveRecipe;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class SieveEmiRecipe extends BasicEmiRecipe {
    private final SieveRecipe recipe;

    public SieveEmiRecipe(ResourceLocation id, SieveRecipe recipe) {
        super(EREmiPlugin.SIEVE_CATEGORY, id, 168, recipe.outputs().size() > 6 ? 60 : 42);
        this.recipe = recipe;
        this.inputs = List.of(EmiIngredient.of(recipe.input()));

        List<EmiStack> mapped = new ArrayList<>();
        for (ChanceOutput out : recipe.outputs()) {
            EmiStack stack = EmiStack.of(out.stack());
            if (out.chance() < 1.0F) {
                stack.setChance(out.chance());
            }
            mapped.add(stack);
        }
        this.outputs = List.copyOf(mapped);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(inputs.get(0), 4, 12);
        widgets.addFillingArrow(26, 13, recipe.durationTicks() * 50);

        int maxSlots = Math.min(outputs.size(), 12);
        for (int i = 0; i < maxSlots; i++) {
            int col = i % 6;
            int row = i / 6;
            widgets.addSlot(outputs.get(i), 54 + col * 19, 3 + row * 19).recipeContext(this);
        }

        int infoY = outputs.size() > 6 ? 46 : 31;
        Component info = Component.translatable("emi.entropic_research.sieve_hint", recipe.energyPerTick());
        widgets.addText(info, 4, infoY, 0xFF475569, false);
    }
}
