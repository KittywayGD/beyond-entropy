package com.beyondentropy.entropicresearch.machine;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Vue exposée à l'automatisation (tuyaux, trémies, AE2) empêchant l'insertion dans les sorties
 * et l'extraction prématurée des entrées (CORE-05).
 */
public final class SidedItemHandler implements IItemHandler {
    private final ItemStackHandler delegate;
    private final int inputSlotCount;

    public SidedItemHandler(ItemStackHandler delegate, int inputSlotCount) {
        this.delegate = delegate;
        this.inputSlotCount = inputSlotCount;
    }

    @Override
    public int getSlots() {
        return delegate.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return delegate.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot < 0 || slot >= inputSlotCount) {
            return stack;
        }
        return delegate.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < inputSlotCount || slot >= delegate.getSlots()) {
            return ItemStack.EMPTY;
        }
        return delegate.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return delegate.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < inputSlotCount && delegate.isItemValid(slot, stack);
    }
}
