package com.beyondentropy.entropicresearch.multiblock.distillation;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class DistillationTowerMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = 1;
    private static final int PLAYER_INV_START = MACHINE_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final ContainerData data;
    private final ContainerLevelAccess levelAccess;

    public DistillationTowerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(DistillationTowerBlockEntity.DATA_COUNT)
        );
    }

    public DistillationTowerMenu(
            int containerId,
            Inventory playerInventory,
            DistillationTowerBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.DISTILLATION_TOWER.get(), containerId);
        checkContainerDataCount(data, DistillationTowerBlockEntity.DATA_COUNT);

        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        addSlot(new SlotItemHandler(blockEntity.getInventory(), DistillationTowerBlockEntity.OUTPUT_SLOT, 148, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    private static DistillationTowerBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof DistillationTowerBlockEntity tower) {
            return tower;
        }
        throw new IllegalStateException("Expected DistillationTowerBlockEntity");
    }

    public int getInputFluid() { return data.get(DistillationTowerBlockEntity.DATA_IN_FLUID); }
    public int getOut0Fluid() { return data.get(DistillationTowerBlockEntity.DATA_OUT0_FLUID); }
    public int getOut1Fluid() { return data.get(DistillationTowerBlockEntity.DATA_OUT1_FLUID); }
    public int getEnergyPct() { return data.get(DistillationTowerBlockEntity.DATA_ENERGY_PCT); }
    public MachineState getMachineState() { return MachineState.byOrdinal(data.get(DistillationTowerBlockEntity.DATA_STATE)); }

    public int getScaledProgress(int pixels) {
        int max = data.get(DistillationTowerBlockEntity.DATA_MAX_PROGRESS);
        if (max <= 0) return 0;
        return Math.min(pixels, (data.get(DistillationTowerBlockEntity.DATA_PROGRESS) * pixels) / max);
    }

    public int getScaledFluid(int amount, int pixels) {
        return Math.min(pixels, (amount * pixels) / DistillationTowerBlockEntity.FLUID_CAPACITY);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_HOTBAR_END, true)) return ItemStack.EMPTY;
        } else if (index < PLAYER_INV_END) {
            if (!moveItemStackTo(source, PLAYER_INV_END, PLAYER_HOTBAR_END, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_INV_END, false)) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, source);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ERBlocks.DISTILLATION_TOWER_CONTROLLER.get());
    }
}
