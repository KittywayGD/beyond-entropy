package com.beyondentropy.entropicresearch.machine.press;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMachine;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMenu;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERMenus;
import net.minecraft.core.BlockPos;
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

public final class MechanicalPressMenu extends AbstractContainerMenu implements IAutoOutputMenu {
    private static final int MACHINE_SLOTS = 2;
    private static final int PLAYER_INV_START = MACHINE_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final MechanicalPressBlockEntity blockEntity;
    private final ContainerData data;
    private final ContainerLevelAccess levelAccess;

    // Client constructor (appelé via IMenuTypeExtension)
    public MechanicalPressMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(AbstractMachineBlockEntity.DATA_COUNT)
        );
    }

    // Server constructor
    public MechanicalPressMenu(
            int containerId,
            Inventory playerInventory,
            MechanicalPressBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.MECHANICAL_PRESS.get(), containerId);
        checkContainerDataCount(data, AbstractMachineBlockEntity.DATA_COUNT);

        this.blockEntity = blockEntity;
        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        // Slots de la machine : entrée (56, 35) et sortie (116, 35)
        addSlot(new SlotItemHandler(blockEntity.getInventory(), MechanicalPressBlockEntity.INPUT_SLOT, 56, 35));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), MechanicalPressBlockEntity.OUTPUT_SLOT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static MechanicalPressBlockEntity resolveBlockEntity(Inventory playerInventory, FriendlyByteBuf buf) {
        BlockEntity be = playerInventory.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof MechanicalPressBlockEntity press) {
            return press;
        }
        throw new IllegalStateException("Expected MechanicalPressBlockEntity at synced menu position");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public int getProgress() {
        return data.get(AbstractMachineBlockEntity.DATA_PROGRESS);
    }

    public int getMaxProgress() {
        return data.get(AbstractMachineBlockEntity.DATA_MAX_PROGRESS);
    }

    public int getEnergy() {
        int lo = data.get(AbstractMachineBlockEntity.DATA_ENERGY_LO) & 0xFFFF;
        int hi = data.get(AbstractMachineBlockEntity.DATA_ENERGY_HI) & 0xFFFF;
        return (hi << 16) | lo;
    }

    public int getMaxEnergy() {
        int lo = data.get(AbstractMachineBlockEntity.DATA_MAX_ENERGY_LO) & 0xFFFF;
        int hi = data.get(AbstractMachineBlockEntity.DATA_MAX_ENERGY_HI) & 0xFFFF;
        int synced = (hi << 16) | lo;
        return synced > 0 ? synced : MechanicalPressBlockEntity.ENERGY_CAPACITY;
    }

    public MachineState getMachineState() {
        return MachineState.byOrdinal(data.get(AbstractMachineBlockEntity.DATA_STATE));
    }

    public int getScaledProgress(int pixels) {
        int max = getMaxProgress();
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (getProgress() * pixels) / max);
    }

    public int getScaledEnergy(int pixels) {
        int max = getMaxEnergy();
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (int) (((long) getEnergy() * pixels) / max));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();

        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!moveItemStackTo(source, MechanicalPressBlockEntity.INPUT_SLOT, MechanicalPressBlockEntity.INPUT_SLOT + 1, false)) {
                if (index < PLAYER_INV_END) {
                    if (!moveItemStackTo(source, PLAYER_INV_END, PLAYER_HOTBAR_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_INV_END, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, source);
        return copy;
    }

    @Override
    public int getAutoOutputPacked() {
        return data.get(AbstractMachineBlockEntity.DATA_AUTO_OUTPUT);
    }

    @Override
    public BlockPos getMachinePos() {
        return blockEntity.getBlockPos();
    }

    @Override
    public AutoOutputConfig.OutputKind getAutoOutputKind() {
        return AutoOutputConfig.OutputKind.ITEMS;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (IAutoOutputMachine.handleMenuButton(levelAccess, id)) {
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ERBlocks.MECHANICAL_PRESS.get());
    }

    public MechanicalPressBlockEntity getBlockEntity() {
        return blockEntity;
    }
}
