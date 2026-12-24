package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.recipe.CatalystRequirement;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IMultiblockRecipe;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Rendu EMI générique pour tous les multiblocks industriels (Phase A.5).
 * Affiche automatiquement multi-items, multi-fluides (entrée & sortie), catalyseur dédié
 * (avec info non consommé / durabilité) et grade structurel minimal ({@link StructuralTier}).
 */
public final class MultiblockEmiRecipe extends BasicEmiRecipe {
    private final IMultiblockRecipe recipe;
    private final String sizeLabel;
    private final int accentColor;
    private final List<EmiIngredient> catalystSlots;

    public MultiblockEmiRecipe(
            EmiRecipeCategory category,
            ResourceLocation id,
            IMultiblockRecipe recipe,
            String sizeLabel,
            int accentColor
    ) {
        super(category, id, computeWidth(recipe), computeHeight(recipe));
        this.recipe = recipe;
        this.sizeLabel = sizeLabel;
        this.accentColor = accentColor;

        List<EmiIngredient> mappedInputs = new ArrayList<>();
        for (IngredientWithCount req : recipe.inputs()) {
            mappedInputs.add(EmiIngredient.of(req.ingredient(), req.count()));
        }
        for (FluidStack f : recipe.fluidInputs()) {
            if (!f.isEmpty()) {
                mappedInputs.add(EmiStack.of(f.getFluid(), f.getAmount()));
            }
        }
        this.inputs = mappedInputs;

        List<EmiIngredient> cats = new ArrayList<>();
        recipe.catalyst().ifPresent(cat -> cats.add(EmiIngredient.of(cat.ingredient(), 1)));
        this.catalystSlots = cats;
        this.catalysts = cats;

        List<EmiStack> mappedOutputs = new ArrayList<>();
        for (FluidStack f : recipe.fluidOutputs()) {
            if (!f.isEmpty()) {
                mappedOutputs.add(EmiStack.of(f.getFluid(), f.getAmount()));
            }
        }
        for (ChanceOutput out : recipe.outputs()) {
            EmiStack stack = EmiStack.of(out.stack());
            if (out.chance() < 1.0F) {
                stack.setChance(out.chance());
            }
            mappedOutputs.add(stack);
        }
        this.outputs = mappedOutputs;
    }

    private static int computeWidth(IMultiblockRecipe recipe) {
        int inCount = recipe.inputs().size() + recipe.fluidInputs().size() + (recipe.catalyst().isPresent() ? 1 : 0);
        int outCount = recipe.outputs().size() + recipe.fluidOutputs().size();
        int needed = 8 + inCount * 19 + 30 + outCount * 20;
        return Math.max(160, needed);
    }

    private static int computeHeight(IMultiblockRecipe recipe) {
        return recipe.minTier() != StructuralTier.NONE ? 58 : 48;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int x = 4;
        for (EmiIngredient in : inputs) {
            widgets.addSlot(in, x, 6);
            x += 19;
        }

        if (!catalystSlots.isEmpty()) {
            CatalystRequirement cat = recipe.catalyst().orElseThrow();
            var slot = widgets.addSlot(catalystSlots.getFirst(), x, 6).catalyst(true);
            slot.appendTooltip(Component.translatable(
                    cat.consumeDurability()
                            ? "emi.entropic_research.catalyst_durable"
                            : "emi.entropic_research.catalyst_reusable",
                    cat.durabilityCost()
            ).withStyle(ChatFormatting.AQUA));
            x += 19;
        }

        int arrowX = Math.max(x + 4, 72);
        widgets.addFillingArrow(arrowX, 7, recipe.durationTicks() * 50);

        int outX = arrowX + 30;
        for (EmiStack out : outputs) {
            widgets.addSlot(out, outX, 6).recipeContext(this);
            outX += 20;
        }

        String seconds = String.format("%.1fs", recipe.durationTicks() / 20.0);
        Component info = Component.literal(sizeLabel + "  |  " + seconds + "  |  " + recipe.energyPerTick() + " FE/t");
        widgets.addText(info, 4, 32, accentColor, false);

        if (recipe.minTier() != StructuralTier.NONE) {
            Component tierLine = Component.translatable(
                    "emi.entropic_research.min_tier",
                    Component.translatable(recipe.minTier().translationKey())
            );
            widgets.addText(tierLine, 4, 44, recipe.minTier().color(), false);
        }
    }
}
