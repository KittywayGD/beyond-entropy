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
    private final int extractEndExclusive;

    public SidedItemHandler(ItemStackHandler delegate, int inputSlotCount) {
        this(delegate, inputSlotCount, delegate.getSlots());
    }

    public SidedItemHandler(ItemStackHandler delegate, int inputSlotCount, int extractEndExclusive) {
        this.delegate = delegate;
        this.inputSlotCount = inputSlotCount;
        this.extractEndExclusive = Math.min(extractEndExclusive, delegate.getSlots());
    }

    @Override
    public int getSlots() {
        return extractEndExclusive;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= extractEndExclusive) {
            return ItemStack.EMPTY;
        }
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
        if (slot < inputSlotCount || slot >= extractEndExclusive) {
            return ItemStack.EMPTY;
        }
        return delegate.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        if (slot < 0 || slot >= extractEndExclusive) {
            return 0;
        }
        return delegate.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < inputSlotCount && delegate.isItemValid(slot, stack);
    }
}
