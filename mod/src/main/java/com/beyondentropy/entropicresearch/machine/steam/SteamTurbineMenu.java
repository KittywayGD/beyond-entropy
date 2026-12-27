package com.beyondentropy.entropicresearch.machine.steam;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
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

public final class SteamTurbineMenu extends AbstractContainerMenu implements IAutoOutputMenu {
    private final BlockPos machinePos;
    private final ContainerData data;
    private final ContainerLevelAccess levelAccess;

    public SteamTurbineMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(SteamTurbineBlockEntity.DATA_COUNT)
        );
    }

    public SteamTurbineMenu(
            int containerId,
            Inventory playerInventory,
            SteamTurbineBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.STEAM_TURBINE.get(), containerId);
        checkContainerDataCount(data, SteamTurbineBlockEntity.DATA_COUNT);

        this.machinePos = blockEntity.getBlockPos();
        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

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

    private static SteamTurbineBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof SteamTurbineBlockEntity turbine) {
            return turbine;
        }
        throw new IllegalStateException("Expected SteamTurbineBlockEntity");
    }

    public int getSteamAmount() {
        return data.get(SteamTurbineBlockEntity.DATA_STEAM);
    }

    public int getEnergy() {
        int lo = data.get(SteamTurbineBlockEntity.DATA_ENERGY_LO) & 0xFFFF;
        int hi = data.get(SteamTurbineBlockEntity.DATA_ENERGY_HI) & 0xFFFF;
        return (hi << 16) | lo;
    }

    public boolean isActive() {
        return data.get(SteamTurbineBlockEntity.DATA_ACTIVE) != 0;
    }

    public int getScaledSteam(int pixels) {
        return Math.min(pixels, (getSteamAmount() * pixels) / SteamTurbineBlockEntity.STEAM_CAPACITY);
    }

    public int getScaledEnergy(int pixels) {
        return Math.min(pixels, (int) (((long) getEnergy() * pixels) / SteamTurbineBlockEntity.ENERGY_CAPACITY));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getAutoOutputPacked() {
        return data.get(SteamTurbineBlockEntity.DATA_AUTO_OUTPUT);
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
        return stillValid(levelAccess, player, ERBlocks.STEAM_TURBINE.get());
    }
}
