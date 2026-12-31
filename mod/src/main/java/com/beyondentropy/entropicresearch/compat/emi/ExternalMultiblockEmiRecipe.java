package com.beyondentropy.entropicresearch.compat.emi;

import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Rendu EMI pour les multiblocks d'automatisation externe (Chambre de Fusion Draconique & Assembleur Transfini).
 * Affiche tous les ingrédients regroupés avec leurs quantités exactes (prêt pour les Processing Patterns AE2)
 * ainsi que la durée, la consommation FE/t et le palier de la recette.
 */
public final class ExternalMultiblockEmiRecipe extends BasicEmiRecipe {
    private static final int MAX_COLS = 6;
    private static final int SLOT_STEP = 18;

    private final List<DisplayEntry> entries;
    private final String sizeLabel;
    private final int durationTicks;
    private final int energyPerTick;
    private final Component tierLabel;
    private final int accentColor;

    private record DisplayEntry(EmiIngredient ingredient, boolean consume) {}

    public static ExternalMultiblockEmiRecipe forFusion(
            EmiRecipeCategory category,
            ResourceLocation emiId,
            ExternalRecipeBridge.FusionEntry entry
    ) {
        int tier = Math.max(1, Math.min(4, entry.tier()));
        int color = switch (tier) {
            case 4 -> 0xFFB91C1C;
            case 3 -> 0xFFD97706;
            case 2 -> 0xFF7C3AED;
            default -> 0xFF2563EB;
        };
        return new ExternalMultiblockEmiRecipe(
                category,
                emiId,
                entry.requirements(),
                entry.result(),
                "21x27x33",
                entry.durationTicks(),
                entry.energyPerTick(),
                Component.translatable("emi.entropic_research.fusion_tier." + tier),
                color
        );
    }

    public static ExternalMultiblockEmiRecipe forExtreme(
            EmiRecipeCategory category,
            ResourceLocation emiId,
            ExternalRecipeBridge.ExtremeTableEntry entry
    ) {
        int tier = Math.max(1, Math.min(4, entry.tier()));
        int color = switch (tier) {
            case 4 -> 0xFFCA8A04;
            case 3 -> 0xFF9333EA;
            case 2 -> 0xFF0284C7;
            default -> 0xFF15803D;
        };
        return new ExternalMultiblockEmiRecipe(
                category,
                emiId,
                entry.requirements(),
                entry.result(),
                "17x17x17",
                entry.durationTicks(),
                entry.energyPerTick(),
                Component.translatable("emi.entropic_research.extreme_tier." + tier),
                color
        );
    }

    private ExternalMultiblockEmiRecipe(
            EmiRecipeCategory category,
            ResourceLocation id,
            List<ExternalRecipeBridge.IngredientReq> requirements,
            ItemStack result,
            String sizeLabel,
            int durationTicks,
            int energyPerTick,
            Component tierLabel,
            int accentColor
    ) {
        super(category, id, computeWidth(requirements.size()), computeHeight(requirements.size()));
        this.sizeLabel = sizeLabel;
        this.durationTicks = Math.max(1, durationTicks);
        this.energyPerTick = Math.max(1, energyPerTick);
        this.tierLabel = tierLabel;
        this.accentColor = accentColor;

        List<DisplayEntry> display = new ArrayList<>(requirements.size());
        List<EmiIngredient> consumedInputs = new ArrayList<>();
        List<EmiIngredient> reusableCatalysts = new ArrayList<>();
        for (ExternalRecipeBridge.IngredientReq req : requirements) {
            EmiIngredient ing = EmiIngredient.of(req.ingredient(), req.count());
            display.add(new DisplayEntry(ing, req.consume()));
            if (req.consume()) {
                consumedInputs.add(ing);
            } else {
                reusableCatalysts.add(ing);
            }
        }
        this.entries = List.copyOf(display);
        this.inputs = List.copyOf(consumedInputs);
        this.catalysts = List.copyOf(reusableCatalysts);
        this.outputs = List.of(EmiStack.of(result));
    }

    private static int computeWidth(int reqCount) {
        int cols = Math.max(1, Math.min(MAX_COLS, reqCount));
        int needed = 4 + cols * SLOT_STEP + 6 + 24 + 6 + 22 + 4;
        return Math.max(166, needed);
    }

    private static int computeHeight(int reqCount) {
        int rows = Math.max(1, (reqCount + MAX_COLS - 1) / MAX_COLS);
        return Math.max(54, 6 + rows * SLOT_STEP + 24);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int cols = Math.max(1, Math.min(MAX_COLS, entries.size()));
        int rows = Math.max(1, (entries.size() + MAX_COLS - 1) / MAX_COLS);

        for (int i = 0; i < entries.size(); i++) {
            DisplayEntry entry = entries.get(i);
            int col = i % MAX_COLS;
            int row = i / MAX_COLS;
            var slot = widgets.addSlot(entry.ingredient(), 4 + col * SLOT_STEP, 4 + row * SLOT_STEP);
            if (!entry.consume()) {
                slot.catalyst(true);
                slot.appendTooltip(Component.translatable("emi.entropic_research.catalyst_reusable", 0)
                        .withStyle(ChatFormatting.AQUA));
            }
        }

        int gridWidth = cols * SLOT_STEP;
        int gridHeight = rows * SLOT_STEP;
        int midY = 4 + Math.max(0, (gridHeight - 18) / 2);

        int arrowX = 4 + gridWidth + 6;
        widgets.addFillingArrow(arrowX, midY + 1, durationTicks * 50);

        int outX = arrowX + 30;
        widgets.addSlot(outputs.getFirst(), outX, midY).large(true).recipeContext(this);

        int infoY = 4 + gridHeight + 4;
        String seconds = String.format(Locale.ROOT, "%.1fs", durationTicks / 20.0);
        Component line1 = Component.literal(sizeLabel + "  |  " + seconds + "  |  " + formatEnergy(energyPerTick) + " FE/t");
        widgets.addText(line1, 4, infoY, accentColor, false);
        widgets.addText(tierLabel, 4, infoY + 10, 0xFF555555, false);
    }

    private static String formatEnergy(int fePerTick) {
        if (fePerTick >= 1_000_000) {
            return String.format(Locale.ROOT, "%.2fM", fePerTick / 1_000_000.0);
        }
        if (fePerTick >= 1_000) {
            return String.format(Locale.ROOT, "%.1fk", fePerTick / 1_000.0);
        }
        return Integer.toString(fePerTick);
    }
}
