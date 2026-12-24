package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.BlastFurnaceRecipe;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Affichage EMI du Haut-Fourneau multiblock avec température minimale requise (°C) et grade structurel optionnel.
 */
public final class BlastFurnaceEmiRecipe extends BasicEmiRecipe {
    private final BlastFurnaceRecipe recipe;

    public BlastFurnaceEmiRecipe(ResourceLocation id, BlastFurnaceRecipe recipe) {
        super(EREmiPlugin.BLAST_FURNACE_CATEGORY, id, 150, recipe.minTier() != StructuralTier.NONE ? 56 : 46);
        this.recipe = recipe;

        List<EmiIngredient> mappedInputs = new ArrayList<>();
        for (IngredientWithCount req : recipe.inputs()) {
            mappedInputs.add(EmiIngredient.of(req.ingredient(), req.count()));
        }
        this.inputs = mappedInputs;

        List<EmiStack> mappedOutputs = new ArrayList<>();
        for (ChanceOutput out : recipe.outputs()) {
            EmiStack stack = EmiStack.of(out.stack());
            if (out.chance() < 1.0F) {
                stack.setChance(out.chance());
            }
            mappedOutputs.add(stack);
        }
        this.outputs = mappedOutputs;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        for (int i = 0; i < inputs.size(); i++) {
            widgets.addSlot(inputs.get(i), 8 + i * 20, 6);
        }

        widgets.addFillingArrow(54, 7, recipe.durationTicks() * 50);

        for (int i = 0; i < outputs.size(); i++) {
            widgets.addSlot(outputs.get(i), 86 + i * 20, 6).recipeContext(this);
        }

        String seconds = String.format("%.1fs", recipe.durationTicks() / 20.0);
        int tempColor = recipe.minTemperature() >= 1200 ? 0xFFD84315 : 0xFFE65100;
        widgets.addText(Component.literal("≥ " + recipe.minTemperature() + " °C"), 8, 31, tempColor, false);
        widgets.addText(Component.literal(seconds), 86, 31, 0xFF404040, false);

        if (recipe.minTier() != StructuralTier.NONE) {
            widgets.addText(
                    Component.translatable(
                            "emi.entropic_research.min_tier",
                            Component.translatable(recipe.minTier().translationKey())
                    ),
                    8,
                    43,
                    recipe.minTier().color(),
                    false
            );
        }
    }
}
