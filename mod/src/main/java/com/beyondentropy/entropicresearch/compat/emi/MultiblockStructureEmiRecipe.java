package com.beyondentropy.entropicresearch.compat.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

/**
 * Recette EMI "Structure Multiblock" :
 * - Affiche la preview 3D interactive + découpe par couche (MultiblockPreviewWidget)
 * - Affiche la liste complète des blocs requis (BOM) cliquables dans EMI
 * - Accessible via R sur le Contrôleur ou U sur n'importe quel Casing / Vitre / Port
 */
public final class MultiblockStructureEmiRecipe extends BasicEmiRecipe {
    private final MultiblockPreviewSpec spec;
    private final List<EmiStack> bomSlots;

    public MultiblockStructureEmiRecipe(MultiblockPreviewSpec spec) {
        super(EREmiPlugin.MULTIBLOCK_CATEGORY, spec.id(), 166, spec.billOfMaterials().size() > 8 ? 164 : 144);
        this.spec = spec;

        List<EmiIngredient> recipeInputs = new ArrayList<>();
        List<EmiStack> allBom = new ArrayList<>();
        for (Map.Entry<Block, Integer> entry : spec.billOfMaterials().entrySet()) {
            if (entry.getValue() <= 0) {
                continue;
            }
            EmiStack stack = EmiStack.of(entry.getKey(), entry.getValue());
            allBom.add(stack);
            if (entry.getKey() != spec.controllerBlock()) {
                recipeInputs.add(stack);
            }
        }
        this.bomSlots = List.copyOf(allBom);
        this.inputs = List.copyOf(recipeInputs);
        this.catalysts = List.of(EmiStack.of(spec.controllerBlock()));
        this.outputs = List.of(EmiStack.of(spec.controllerBlock()));
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public boolean hideCraftable() {
        return true;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        // Titre du multiblock en haut
        Component title = Component.translatable(spec.controllerBlock().getDescriptionId());
        widgets.addText(title, 3, 3, 0xFF0F172A, false);

        // Preview 3D interactive + boutons couche/rotation
        widgets.add(new MultiblockPreviewWidget(spec, 2, 16, 104, 100));

        // Grille BOM en bas (1 ou 2 lignes de 8 slots cliquables = jusqu'à 16 types de blocs)
        int maxSlots = Math.min(bomSlots.size(), 16);
        for (int i = 0; i < maxSlots; i++) {
            int col = i % 8;
            int row = i / 8;
            var slot = widgets.addSlot(bomSlots.get(i), 2 + col * 20, 122 + row * 20);
            if (i == 0) {
                slot.recipeContext(this);
            }
        }
    }
}
