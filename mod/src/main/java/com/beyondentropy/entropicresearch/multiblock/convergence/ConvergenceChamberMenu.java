package com.beyondentropy.entropicresearch.multiblock.convergence;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public final class ConvergenceChamberMenu extends AbstractContainerMenu implements DiagnosticMenu {
    private final ContainerData data;
    private final ConvergenceChamberBlockEntity diagnosisSource;
    private final ContainerLevelAccess levelAccess;

    public ConvergenceChamberMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveEntity(playerInventory, extraData),
                new SimpleContainerData(ConvergenceChamberBlockEntity.DATA_COUNT)
        );
    }

    public ConvergenceChamberMenu(
            int containerId,
            Inventory playerInventory,
            ConvergenceChamberBlockEntity controller,
            ContainerData data
    ) {
        super(ERMenus.CONVERGENCE_CHAMBER.get(), containerId);
        this.diagnosisSource = controller;
        this.data = data;
        this.levelAccess = controller != null && controller.getLevel() != null
                ? ContainerLevelAccess.create(controller.getLevel(), controller.getBlockPos())
                : ContainerLevelAccess.NULL;

        ItemStackHandler inv = controller != null
                ? controller.getInventory()
                : new ItemStackHandler(ConvergenceChamberBlockEntity.SLOT_COUNT);

        // 3 entrées items (Tech + Botania + Ars)
        addSlot(new SlotItemHandler(inv, ConvergenceChamberBlockEntity.INPUT_SLOT_0, 48, 17));
        addSlot(new SlotItemHandler(inv, ConvergenceChamberBlockEntity.INPUT_SLOT_1, 48, 36));
        addSlot(new SlotItemHandler(inv, ConvergenceChamberBlockEntity.INPUT_SLOT_2, 48, 55));

        // 2 sorties items
        addSlot(new SlotItemHandler(inv, ConvergenceChamberBlockEntity.OUTPUT_SLOT_0, 120, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(inv, ConvergenceChamberBlockEntity.OUTPUT_SLOT_1, 142, 36) {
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

    private static ConvergenceChamberBlockEntity resolveEntity(Inventory inv, FriendlyByteBuf buf) {
        if (inv.player.level().getBlockEntity(buf.readBlockPos()) instanceof ConvergenceChamberBlockEntity be) {
            return be;
        }
        return null;
    }

    public int getScaledProgress(int maxPixels) {
        int progress = data.get(ConvergenceChamberBlockEntity.DATA_PROGRESS);
        int max = data.get(ConvergenceChamberBlockEntity.DATA_MAX_PROGRESS);
        return max > 0 ? Math.min(maxPixels, (progress * maxPixels) / max) : 0;
    }

    public int getInputFluid() {
        return data.get(ConvergenceChamberBlockEntity.DATA_IN_FLUID);
    }

    public int getScaledFluid(int maxPixels) {
        return Math.min(maxPixels, (getInputFluid() * maxPixels) / ConvergenceChamberBlockEntity.FLUID_CAPACITY);
    }

    public int getEnergyPct() {
        return data.get(ConvergenceChamberBlockEntity.DATA_ENERGY_PCT);
    }

    public MachineState getMachineState() {
        return MachineState.byOrdinal(data.get(ConvergenceChamberBlockEntity.DATA_STATE));
    }

    @Override
    @Nullable
    public MachineDiagnosis getDiagnosis() {
        return diagnosisSource == null ? null : diagnosisSource.getDiagnosis();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            int machineSlots = ConvergenceChamberBlockEntity.SLOT_COUNT;
            if (index < machineSlots) {
                if (!moveItemStackTo(stack, machineSlots, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 0, ConvergenceChamberBlockEntity.OUTPUT_SLOT_0, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return copy;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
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
        return stillValid(levelAccess, player, ERBlocks.CONVERGENCE_CHAMBER_CONTROLLER.get());
    }
}
