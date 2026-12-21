package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.EntropyReversalRecipe;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public final class EntropyReversalEmiRecipe extends BasicEmiRecipe {
    private final EntropyReversalRecipe recipe;

    public EntropyReversalEmiRecipe(ResourceLocation id, EntropyReversalRecipe recipe) {
        super(EREmiPlugin.ENTROPY_REVERSAL_CATEGORY, id, 174, 52);
        this.recipe = recipe;

        List<EmiIngredient> mappedInputs = new ArrayList<>();
        for (IngredientWithCount req : recipe.inputs()) {
            mappedInputs.add(EmiIngredient.of(req.ingredient(), req.count()));
        }
        FluidStack inFluid = recipe.fluidInput();
        if (!inFluid.isEmpty()) {
            mappedInputs.add(EmiStack.of(inFluid.getFluid(), inFluid.getAmount()));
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
            widgets.addSlot(inputs.get(i), 2 + i * 19, 6);
        }

        widgets.addFillingArrow(102, 7, recipe.durationTicks() * 50);

        for (int i = 0; i < outputs.size(); i++) {
            widgets.addSlot(outputs.get(i), 132 + i * 20, 6).recipeContext(this);
        }

        String seconds = String.format("%.1fs", recipe.durationTicks() / 20.0);
        Component info = Component.literal("7x7x7  |  " + seconds + "  |  " + recipe.energyPerTick() + " FE/t");
        widgets.addText(info, 4, 35, 0xFFCA8A04, false);
    }
}
