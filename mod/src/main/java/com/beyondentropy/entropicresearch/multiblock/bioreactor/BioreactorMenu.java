package com.beyondentropy.entropicresearch.multiblock.bioreactor;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.DiagnosticMenu;
import com.beyondentropy.entropicresearch.multiblock.MachineDiagnosis;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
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

public final class BioreactorMenu extends AbstractContainerMenu implements DiagnosticMenu {
    private static final int MACHINE_SLOTS = BioreactorBlockEntity.SLOT_COUNT;
    private static final int PLAYER_INV_START = MACHINE_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final ContainerData data;
    private final BioreactorBlockEntity diagnosisSource;
    private final ContainerLevelAccess levelAccess;

    public BioreactorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(BioreactorBlockEntity.DATA_COUNT)
        );
    }

    public BioreactorMenu(
            int containerId,
            Inventory playerInventory,
            BioreactorBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.TECHNOMAGIC_BIOREACTOR.get(), containerId);
        this.diagnosisSource = blockEntity;
        checkContainerDataCount(data, BioreactorBlockEntity.DATA_COUNT);

        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        addSlot(new SlotItemHandler(blockEntity.getInventory(), BioreactorBlockEntity.INPUT_SLOT_0, 50, 22));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), BioreactorBlockEntity.INPUT_SLOT_1, 50, 44));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), BioreactorBlockEntity.OUTPUT_SLOT_0, 108, 22) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), BioreactorBlockEntity.OUTPUT_SLOT_1, 108, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int i = 0; i < BioreactorBlockEntity.CATALYST_SLOT_COUNT; i++) {
            addSlot(new SlotItemHandler(blockEntity.getInventory(), BioreactorBlockEntity.CATALYST_SLOT + i, 52 + i * 18, 74));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 104 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 162));
        }

        addDataSlots(data);
    }

    private static BioreactorBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof BioreactorBlockEntity bio) {
            return bio;
        }
        throw new IllegalStateException("Expected BioreactorBlockEntity");
    }

    public int getInFluid0() { return data.get(BioreactorBlockEntity.DATA_IN_FLUID_0); }
    public int getInFluid1() { return data.get(BioreactorBlockEntity.DATA_IN_FLUID_1); }
    public int getOutFluid0() { return data.get(BioreactorBlockEntity.DATA_OUT_FLUID_0); }
    public int getOutFluid1() { return data.get(BioreactorBlockEntity.DATA_OUT_FLUID_1); }
    public int getEnergyPct() { return data.get(BioreactorBlockEntity.DATA_ENERGY_PCT); }
    public MachineState getMachineState() { return MachineState.byOrdinal(data.get(BioreactorBlockEntity.DATA_STATE)); }
    public StructuralTier getStructuralTier() { return StructuralTier.byLevel(data.get(BioreactorBlockEntity.DATA_TIER)); }

    public int getScaledProgress(int pixels) {
        int max = data.get(BioreactorBlockEntity.DATA_MAX_PROGRESS);
        if (max <= 0) return 0;
        return Math.min(pixels, (data.get(BioreactorBlockEntity.DATA_PROGRESS) * pixels) / max);
    }

    public int getScaledFluid(int amount, int pixels) {
        return Math.min(pixels, (amount * pixels) / BioreactorBlockEntity.FLUID_CAPACITY);
    }

    @Override
    @Nullable
    public MachineDiagnosis getDiagnosis() {
        return diagnosisSource == null ? null : diagnosisSource.getDiagnosis();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_HOTBAR_END, true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(source, BioreactorBlockEntity.INPUT_SLOT_0, BioreactorBlockEntity.INPUT_SLOT_1 + 1, false)) {
            if (index < PLAYER_INV_END) {
                if (!moveItemStackTo(source, PLAYER_INV_END, PLAYER_HOTBAR_END, false)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_INV_END, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (source.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, source);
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
        return stillValid(levelAccess, player, ERBlocks.BIOREACTOR_CONTROLLER.get());
    }
}
