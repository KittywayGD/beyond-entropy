package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.recipe.AbstractProcessingRecipe;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Affichage EMI générique pour les machines de transformation (Presse mécanique, Broyeur, etc.).
 * Supporte entrées multiples, sorties probabilistes et arbre de craft EMI (recipeContext).
 */
public final class ProcessingEmiRecipe extends BasicEmiRecipe {
    private final AbstractProcessingRecipe recipe;

    public ProcessingEmiRecipe(EmiRecipeCategory category, ResourceLocation id, AbstractProcessingRecipe recipe) {
        super(category, id, 136, 44);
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
        // Entrées
        for (int i = 0; i < inputs.size(); i++) {
            widgets.addSlot(inputs.get(i), 8 + i * 20, 6);
        }

        // Flèche animée à la vraie durée de la recette
        int arrowX = Math.max(36, 12 + inputs.size() * 20);
        widgets.addFillingArrow(arrowX, 7, recipe.durationTicks() * 50);

        // Sorties (marquées recipeContext pour l'arbre de recettes EMI)
        int outStartX = arrowX + 30;
        for (int i = 0; i < outputs.size(); i++) {
            widgets.addSlot(outputs.get(i), outStartX + i * 20, 6).recipeContext(this);
        }

        // Infos durée + énergie FE
        String seconds = String.format("%.1fs", recipe.durationTicks() / 20.0);
        Component info = Component.literal(seconds + "  |  " + recipe.energyPerTick() + " FE/t (" + recipe.totalEnergy() + " FE)");
        widgets.addText(info, 6, 30, 0xFF404040, false);
    }
}
