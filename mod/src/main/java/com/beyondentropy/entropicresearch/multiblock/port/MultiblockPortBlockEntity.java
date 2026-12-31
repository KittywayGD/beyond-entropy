package com.beyondentropy.entropicresearch.multiblock.port;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.IMultiblockController;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Port générique d'entrée ou de sortie d'items pour tous les multiblocks (MACH-10 / Phase A.5).
 * En mode ITEM_OUTPUT, pousse automatiquement ses sorties vers les inventaires / Pattern Providers AE2 adjacents.
 */
public final class MultiblockPortBlockEntity extends BlockEntity {
    public enum PortMode {
        ITEM_INPUT,
        ITEM_OUTPUT
    }

    public static final int SLOT_COUNT = 27;

    private final PortMode mode;
    @Nullable
    private BlockPos linkedControllerPos;
    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            pushBackoffTicks = 0;
            currentBackoffInterval = 8;
            setChanged();
            if (mode == PortMode.ITEM_INPUT) {
                notifyLinkedController();
            }
        }
    };

    private final IItemHandler externalHandler;

    public MultiblockPortBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.MULTIBLOCK_PORT.get(), pos, state);
        this.mode = state.getBlock() instanceof MultiblockPortBlock portBlock
                ? portBlock.getMode()
                : PortMode.ITEM_INPUT;
        this.externalHandler = new ExternalPortItemHandler();
    }

    public PortMode getMode() {
        return mode;
    }

    public ItemStackHandler getInternalInventory() {
        return inventory;
    }

    public IItemHandler getExternalItemHandler(@Nullable Direction side) {
        return externalHandler;
    }

    public void setLinkedController(@Nullable BlockPos controllerPos) {
        this.linkedControllerPos = controllerPos;
    }

    public void clearLinkedControllerIfMatches(BlockPos controllerPos) {
        if (controllerPos.equals(this.linkedControllerPos)) {
            this.linkedControllerPos = null;
        }
    }

    private void notifyLinkedController() {
        if (level != null && !level.isClientSide && linkedControllerPos != null && level.isLoaded(linkedControllerPos)) {
            if (level.getBlockEntity(linkedControllerPos) instanceof AbstractMultiblockControllerBlockEntity controller) {
                controller.markRecipeDirty();
            }
        }
    }

    private int pushBackoffTicks = 0;
    private int currentBackoffInterval = 8;

    public void serverTick(Level level, BlockPos pos) {
        if (level.isClientSide || mode != PortMode.ITEM_OUTPUT) {
            return;
        }
        if (pushBackoffTicks > 0) {
            pushBackoffTicks--;
            return;
        }
        boolean hasAny = false;
        for (int s = 0; s < SLOT_COUNT; s++) {
            if (!inventory.getStackInSlot(s).isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (!hasAny) {
            currentBackoffInterval = 8;
            pushBackoffTicks = 16;
            return;
        }
        boolean movedAny = false;
        for (Direction dir : Direction.values()) {
            BlockPos adj = pos.relative(dir);
            BlockEntity adjBe = level.getBlockEntity(adj);
            if (adjBe instanceof MultiblockPortBlockEntity || adjBe instanceof IMultiblockController) {
                continue;
            }
            IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, dir.getOpposite());
            if (target == null) {
                continue;
            }
            for (int slot = 0; slot < SLOT_COUNT; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.isEmpty()) continue;
                ItemStack rem = ItemHandlerHelper.insertItemStacked(target, stack.copy(), false);
                if (rem.getCount() != stack.getCount()) {
                    inventory.setStackInSlot(slot, rem);
                    movedAny = true;
                }
            }
        }
        if (movedAny) {
            currentBackoffInterval = 8;
        } else {
            currentBackoffInterval = Math.min(32, currentBackoffInterval * 2);
        }
        pushBackoffTicks = currentBackoffInterval;
    }

    public void dropContents(Level level, BlockPos pos) {
        SimpleContainer container = new SimpleContainer(inventory.getSlots());
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                container.setItem(i, stack.copy());
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
        Containers.dropContents(level, pos, container);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            // Rétrocompatibilité NBT : migre proprement les anciens ports à 4 slots vers 27 slots
            ItemStackHandler tmp = new ItemStackHandler(SLOT_COUNT);
            tmp.deserializeNBT(registries, tag.getCompound("Inventory"));
            int copySlots = Math.min(SLOT_COUNT, tmp.getSlots());
            for (int i = 0; i < SLOT_COUNT; i++) {
                inventory.setStackInSlot(i, i < copySlots ? tmp.getStackInSlot(i) : ItemStack.EMPTY);
            }
        }
    }

    private final class ExternalPortItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return inventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (mode != PortMode.ITEM_INPUT) {
                return stack;
            }
            return inventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (mode != PortMode.ITEM_OUTPUT) {
                return ItemStack.EMPTY;
            }
            return inventory.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return mode == PortMode.ITEM_INPUT && inventory.isItemValid(slot, stack);
        }
    }
}
