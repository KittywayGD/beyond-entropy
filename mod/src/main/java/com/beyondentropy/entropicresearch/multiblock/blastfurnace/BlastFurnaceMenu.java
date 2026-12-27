package com.beyondentropy.entropicresearch.multiblock.blastfurnace;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.DiagnosticMenu;
import com.beyondentropy.entropicresearch.multiblock.MachineDiagnosis;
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
import org.jetbrains.annotations.Nullable;

public final class BlastFurnaceMenu extends AbstractContainerMenu implements DiagnosticMenu {
    private static final int MACHINE_SLOTS = BlastFurnaceControllerBlockEntity.SLOT_COUNT;
    private static final int PLAYER_INV_START = MACHINE_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final ContainerData data;
    private final BlastFurnaceControllerBlockEntity diagnosisSource;
    private final ContainerLevelAccess levelAccess;

    public BlastFurnaceMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(BlastFurnaceControllerBlockEntity.DATA_COUNT)
        );
    }

    public BlastFurnaceMenu(
            int containerId,
            Inventory playerInventory,
            BlastFurnaceControllerBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.BLAST_FURNACE.get(), containerId);
        this.diagnosisSource = blockEntity;
        checkContainerDataCount(data, BlastFurnaceControllerBlockEntity.DATA_COUNT);

        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        // 2 entrées (40, 22) & (60, 22), combustible (50, 50 — masqué si un Port de chauffage électrique est installé), sortie (122, 34)
        addSlot(new SlotItemHandler(blockEntity.getInventory(), BlastFurnaceControllerBlockEntity.INPUT_SLOT_0, 40, 22));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), BlastFurnaceControllerBlockEntity.INPUT_SLOT_1, 60, 22));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), BlastFurnaceControllerBlockEntity.FUEL_SLOT, 50, 50) {
            @Override
            public boolean isActive() {
                return showFuelSlot();
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return !hasElectricHeater() && super.mayPlace(stack);
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), BlastFurnaceControllerBlockEntity.OUTPUT_SLOT, 122, 34) {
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

    private static BlastFurnaceControllerBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof BlastFurnaceControllerBlockEntity controller) {
            return controller;
        }
        throw new IllegalStateException("Expected BlastFurnaceControllerBlockEntity");
    }

    public int getTemperature() {
        return data.get(BlastFurnaceControllerBlockEntity.DATA_TEMP);
    }

    public int getMaxTemperature() {
        int max = data.get(BlastFurnaceControllerBlockEntity.DATA_MAX_TEMP);
        return max > BlastFurnaceControllerBlockEntity.AMBIENT_TEMP ? max : BlastFurnaceControllerBlockEntity.MAX_TEMP;
    }

    public boolean hasElectricHeater() {
        return data.get(BlastFurnaceControllerBlockEntity.DATA_ELECTRIC_HEATER) != 0;
    }

    public boolean showFuelSlot() {
        return !hasElectricHeater()
                || !slots.get(BlastFurnaceControllerBlockEntity.FUEL_SLOT).getItem().isEmpty();
    }

    public int getScaledTemperature(int pixels) {
        int temp = Math.max(0, getTemperature() - BlastFurnaceControllerBlockEntity.AMBIENT_TEMP);
        int range = Math.max(1, getMaxTemperature() - BlastFurnaceControllerBlockEntity.AMBIENT_TEMP);
        return Math.min(pixels, (temp * pixels) / range);
    }

    public int getScaledProgress(int pixels) {
        int max = data.get(BlastFurnaceControllerBlockEntity.DATA_MAX_PROGRESS);
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (data.get(BlastFurnaceControllerBlockEntity.DATA_PROGRESS) * pixels) / max);
    }

    public int getScaledBurn(int pixels) {
        int max = data.get(BlastFurnaceControllerBlockEntity.DATA_MAX_BURN_TIME);
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (data.get(BlastFurnaceControllerBlockEntity.DATA_BURN_TIME) * pixels) / max);
    }

    public MachineState getMachineState() {
        return MachineState.byOrdinal(data.get(BlastFurnaceControllerBlockEntity.DATA_STATE));
    }

    @Override
    @Nullable
    public MachineDiagnosis getDiagnosis() {
        return diagnosisSource == null ? null : diagnosisSource.getDiagnosis();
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
            int maxTargetSlot = hasElectricHeater()
                    ? BlastFurnaceControllerBlockEntity.FUEL_SLOT
                    : BlastFurnaceControllerBlockEntity.OUTPUT_SLOT;
            if (!moveItemStackTo(source, 0, maxTargetSlot, false)) {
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
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ERBlocks.BLAST_FURNACE_CONTROLLER.get());
    }
}
