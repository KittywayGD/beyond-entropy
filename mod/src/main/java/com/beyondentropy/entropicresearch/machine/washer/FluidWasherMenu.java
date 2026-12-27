package com.beyondentropy.entropicresearch.machine.washer;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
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

public final class FluidWasherMenu extends AbstractContainerMenu implements IAutoOutputMenu {
    private static final int MACHINE_SLOTS = 3;
    private static final int PLAYER_INV_START = MACHINE_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final BlockPos machinePos;
    private final ContainerData data;
    private final ContainerLevelAccess levelAccess;

    public FluidWasherMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(FluidWasherBlockEntity.DATA_COUNT)
        );
    }

    public FluidWasherMenu(
            int containerId,
            Inventory playerInventory,
            FluidWasherBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.FLUID_WASHER.get(), containerId);
        checkContainerDataCount(data, FluidWasherBlockEntity.DATA_COUNT);

        this.machinePos = blockEntity.getBlockPos();
        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        addSlot(new SlotItemHandler(blockEntity.getInventory(), FluidWasherBlockEntity.INPUT_SLOT, 56, 35));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), FluidWasherBlockEntity.OUTPUT_SLOT_0, 114, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), FluidWasherBlockEntity.OUTPUT_SLOT_1, 136, 35) {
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

    private static FluidWasherBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof FluidWasherBlockEntity washer) {
            return washer;
        }
        throw new IllegalStateException("Expected FluidWasherBlockEntity");
    }

    public int getEnergy() {
        int lo = data.get(FluidWasherBlockEntity.DATA_ENERGY_LO) & 0xFFFF;
        int hi = data.get(FluidWasherBlockEntity.DATA_ENERGY_HI) & 0xFFFF;
        return (hi << 16) | lo;
    }

    public int getFluidAmount() {
        return data.get(FluidWasherBlockEntity.DATA_FLUID);
    }

    public MachineState getMachineState() {
        return MachineState.byOrdinal(data.get(FluidWasherBlockEntity.DATA_STATE));
    }

    public int getScaledProgress(int pixels) {
        int max = data.get(FluidWasherBlockEntity.DATA_MAX_PROGRESS);
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (data.get(FluidWasherBlockEntity.DATA_PROGRESS) * pixels) / max);
    }

    public int getScaledEnergy(int pixels) {
        return Math.min(pixels, (int) (((long) getEnergy() * pixels) / FluidWasherBlockEntity.ENERGY_CAPACITY));
    }

    public int getScaledFluid(int pixels) {
        return Math.min(pixels, (getFluidAmount() * pixels) / FluidWasherBlockEntity.FLUID_CAPACITY);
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
        } else if (!moveItemStackTo(source, FluidWasherBlockEntity.INPUT_SLOT, FluidWasherBlockEntity.INPUT_SLOT + 1, false)) {
            if (index < PLAYER_INV_END) {
                if (!moveItemStackTo(source, PLAYER_INV_END, PLAYER_HOTBAR_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_INV_END, false)) {
                return ItemStack.EMPTY;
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
        return data.get(FluidWasherBlockEntity.DATA_AUTO_OUTPUT);
    }

    @Override
    public BlockPos getMachinePos() {
        return machinePos;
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
        if (id == IFluidPurgeable.PURGE_ALL_BUTTON) {
            levelAccess.execute((level, pos) -> {
                if (level.getBlockEntity(pos) instanceof IFluidPurgeable purgeable) {
                    purgeable.purgeAllFluids();
                }
            });
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ERBlocks.FLUID_WASHER.get());
    }
}
