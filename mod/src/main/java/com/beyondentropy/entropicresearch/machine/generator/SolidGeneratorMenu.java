package com.beyondentropy.entropicresearch.machine.generator;

import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMachine;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMenu;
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

public final class SolidGeneratorMenu extends AbstractContainerMenu implements IAutoOutputMenu {
    private static final int GENERATOR_SLOTS = 1;
    private static final int PLAYER_INV_START = GENERATOR_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final BlockPos machinePos;
    private final ContainerData data;
    private final ContainerLevelAccess levelAccess;

    public SolidGeneratorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(SolidGeneratorBlockEntity.DATA_COUNT)
        );
    }

    public SolidGeneratorMenu(
            int containerId,
            Inventory playerInventory,
            SolidGeneratorBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.SOLID_GENERATOR.get(), containerId);
        checkContainerDataCount(data, SolidGeneratorBlockEntity.DATA_COUNT);

        this.machinePos = blockEntity.getBlockPos();
        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        addSlot(new SlotItemHandler(blockEntity.getInventory(), SolidGeneratorBlockEntity.FUEL_SLOT, 80, 35));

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

    private static SolidGeneratorBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof SolidGeneratorBlockEntity gen) {
            return gen;
        }
        throw new IllegalStateException("Expected SolidGeneratorBlockEntity");
    }

    public int getEnergy() {
        int lo = data.get(SolidGeneratorBlockEntity.DATA_ENERGY_LO) & 0xFFFF;
        int hi = data.get(SolidGeneratorBlockEntity.DATA_ENERGY_HI) & 0xFFFF;
        return (hi << 16) | lo;
    }

    public int getMaxEnergy() {
        int lo = data.get(SolidGeneratorBlockEntity.DATA_MAX_ENERGY_LO) & 0xFFFF;
        int hi = data.get(SolidGeneratorBlockEntity.DATA_MAX_ENERGY_HI) & 0xFFFF;
        int synced = (hi << 16) | lo;
        return synced > 0 ? synced : SolidGeneratorBlockEntity.ENERGY_CAPACITY;
    }

    public int getScaledEnergy(int pixels) {
        int max = getMaxEnergy();
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (int) (((long) getEnergy() * pixels) / max));
    }

    public int getScaledBurn(int pixels) {
        int max = data.get(SolidGeneratorBlockEntity.DATA_MAX_BURN_TIME);
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (data.get(SolidGeneratorBlockEntity.DATA_BURN_TIME) * pixels) / max);
    }

    public boolean isBurning() {
        return data.get(SolidGeneratorBlockEntity.DATA_BURN_TIME) > 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();

        if (index < GENERATOR_SLOTS) {
            if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, SolidGeneratorBlockEntity.FUEL_SLOT, SolidGeneratorBlockEntity.FUEL_SLOT + 1, false)) {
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
        return data.get(SolidGeneratorBlockEntity.DATA_AUTO_OUTPUT);
    }

    @Override
    public BlockPos getMachinePos() {
        return machinePos;
    }

    @Override
    public AutoOutputConfig.OutputKind getAutoOutputKind() {
        return AutoOutputConfig.OutputKind.ENERGY;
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
        return stillValid(levelAccess, player, ERBlocks.SOLID_GENERATOR.get());
    }
}
