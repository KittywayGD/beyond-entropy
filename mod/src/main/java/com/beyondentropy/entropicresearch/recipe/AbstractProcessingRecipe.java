package com.beyondentropy.entropicresearch.recipe;

import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

/**
 * Socle de recette pilotée par données pour les machines d'Entropic Research (CORE-03).
 * Supporte entrées multiples avec quantités, sorties multiples avec probabilité, durée et FE/tick.
 */
public abstract class AbstractProcessingRecipe implements Recipe<MachineRecipeInput> {
    private final List<IngredientWithCount> inputs;
    private final List<ChanceOutput> outputs;
    private final int durationTicks;
    private final int energyPerTick;

    protected AbstractProcessingRecipe(
            List<IngredientWithCount> inputs,
            List<ChanceOutput> outputs,
            int durationTicks,
            int energyPerTick
    ) {
        if (durationTicks <= 0) {
            throw new IllegalArgumentException("durationTicks must be > 0");
        }
        if (energyPerTick < 0) {
            throw new IllegalArgumentException("energyPerTick must be >= 0");
        }
        this.inputs = List.copyOf(inputs);
        this.outputs = List.copyOf(outputs);
        this.durationTicks = durationTicks;
        this.energyPerTick = energyPerTick;
    }

    public List<IngredientWithCount> inputs() {
        return inputs;
    }

    public List<ChanceOutput> outputs() {
        return outputs;
    }

    public int durationTicks() {
        return durationTicks;
    }

    public int energyPerTick() {
        return energyPerTick;
    }

    public int totalEnergy() {
        return durationTicks * energyPerTick;
    }

    @Override
    public boolean matches(MachineRecipeInput input, Level level) {
        return matchSlots(input) != null;
    }

    /**
     * Appariement biparti exact (sans ordre imposé) associant chaque ingrédient requis à un slot distinct.
     * Garantit qu'aucun tag/ingrédient chevauchant ne peut échouer selon l'ordre des slots.
     */
    public int[] matchSlots(MachineRecipeInput input) {
        if (input.size() < inputs.size()) {
            return null;
        }
        int[] assigned = new int[inputs.size()];
        boolean[] usedSlots = new boolean[input.size()];
        return backtrackMatch(input, 0, usedSlots, assigned) ? assigned : null;
    }

    private boolean backtrackMatch(MachineRecipeInput input, int reqIdx, boolean[] usedSlots, int[] assigned) {
        if (reqIdx >= inputs.size()) {
            return true;
        }
        IngredientWithCount required = inputs.get(reqIdx);
        for (int slot = 0; slot < input.size(); slot++) {
            if (!usedSlots[slot] && required.test(input.getItem(slot))) {
                usedSlots[slot] = true;
                assigned[reqIdx] = slot;
                if (backtrackMatch(input, reqIdx + 1, usedSlots, assigned)) {
                    return true;
                }
                usedSlots[slot] = false;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(MachineRecipeInput input, HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst().stack().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst().stack().copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (IngredientWithCount required : inputs) {
            list.add(required.ingredient());
        }
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
