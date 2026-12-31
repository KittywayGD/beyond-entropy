package com.beyondentropy.entropicresearch.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Outil T0 de métallurgie primitive (EARLY-02 / EARLY-05).
 * Reste dans la grille de craft en perdant 1 point de durabilité :
 * permet d'amorcer poussières (1:1) et plaques (2:1) avant le Broyeur (2:1) et la Presse (1:1).
 */
public final class ForgeHammerItem extends Item {
    public ForgeHammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        // Empêche la recette vanilla RepairItemRecipe (2 marteaux -> 1 réparé) de dupliquer l'outil
        // à cause de getCraftingRemainingItem().
        return false;
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
        ItemStack copy = itemStack.copy();
        int nextDamage = copy.getDamageValue() + 1;
        if (nextDamage >= copy.getMaxDamage()) {
            return ItemStack.EMPTY;
        }
        copy.setDamageValue(nextDamage);
        return copy;
    }
}
