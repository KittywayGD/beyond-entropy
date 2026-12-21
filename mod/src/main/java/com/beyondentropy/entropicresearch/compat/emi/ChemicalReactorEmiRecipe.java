package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.ChemicalReactorRecipe;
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

public final class ChemicalReactorEmiRecipe extends BasicEmiRecipe {
    private final ChemicalReactorRecipe recipe;

    public ChemicalReactorEmiRecipe(ResourceLocation id, ChemicalReactorRecipe recipe) {
        super(EREmiPlugin.CHEMICAL_REACTOR_CATEGORY, id, 160, 48);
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
        FluidStack outFluid = recipe.fluidOutput();
        if (!outFluid.isEmpty()) {
            mappedOutputs.add(EmiStack.of(outFluid.getFluid(), outFluid.getAmount()));
        }
        this.outputs = mappedOutputs;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        for (int i = 0; i < inputs.size(); i++) {
            widgets.addSlot(inputs.get(i), 6 + i * 20, 6);
        }

        widgets.addFillingArrow(72, 7, recipe.durationTicks() * 50);

        for (int i = 0; i < outputs.size(); i++) {
            widgets.addSlot(outputs.get(i), 104 + i * 20, 6).recipeContext(this);
        }

        String seconds = String.format("%.1fs", recipe.durationTicks() / 20.0);
        Component info = Component.literal(seconds + "  |  " + recipe.energyPerTick() + " FE/t (" + recipe.totalEnergy() + " FE)");
        widgets.addText(info, 6, 32, 0xFF404040, false);
    }
}
