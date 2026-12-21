package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.DistillationRecipe;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public final class DistillationEmiRecipe extends BasicEmiRecipe {
    private final DistillationRecipe recipe;

    public DistillationEmiRecipe(ResourceLocation id, DistillationRecipe recipe) {
        super(EREmiPlugin.DISTILLATION_TOWER_CATEGORY, id, 160, 48);
        this.recipe = recipe;

        this.inputs = List.of(EmiStack.of(recipe.fluidInput().getFluid(), recipe.fluidInput().getAmount()));

        List<EmiStack> outs = new ArrayList<>();
        for (FluidStack f : recipe.fluidOutputs()) {
            outs.add(EmiStack.of(f.getFluid(), f.getAmount()));
        }
        for (ChanceOutput itemOut : recipe.itemOutputs()) {
            EmiStack stack = EmiStack.of(itemOut.stack());
            if (itemOut.chance() < 1.0F) {
                stack.setChance(itemOut.chance());
            }
            outs.add(stack);
        }
        this.outputs = outs;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addSlot(inputs.getFirst(), 12, 6);
        widgets.addFillingArrow(42, 7, recipe.durationTicks() * 50);

        for (int i = 0; i < outputs.size(); i++) {
            widgets.addSlot(outputs.get(i), 78 + i * 22, 6).recipeContext(this);
        }

        String seconds = String.format("%.1fs", recipe.durationTicks() / 20.0);
        Component info = Component.literal("3x5x3  |  " + seconds + "  |  " + recipe.energyPerTick() + " FE/t");
        widgets.addText(info, 6, 32, 0xFF404040, false);
    }
}
