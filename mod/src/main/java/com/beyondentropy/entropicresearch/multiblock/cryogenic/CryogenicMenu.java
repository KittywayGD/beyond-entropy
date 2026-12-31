package com.beyondentropy.entropicresearch.multiblock.cryogenic;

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

public final class CryogenicMenu extends AbstractContainerMenu implements DiagnosticMenu {
    private static final int MACHINE_SLOTS = CryogenicPlantBlockEntity.SLOT_COUNT;
    private static final int PLAYER_INV_START = MACHINE_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final ContainerData data;
    private final CryogenicPlantBlockEntity diagnosisSource;
    private final ContainerLevelAccess levelAccess;

    public CryogenicMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(CryogenicPlantBlockEntity.DATA_COUNT)
        );
    }

    public CryogenicMenu(
            int containerId,
            Inventory playerInventory,
            CryogenicPlantBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.CRYOGENIC_PLANT.get(), containerId);
        this.diagnosisSource = blockEntity;
        checkContainerDataCount(data, CryogenicPlantBlockEntity.DATA_COUNT);

        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        addSlot(new SlotItemHandler(blockEntity.getInventory(), CryogenicPlantBlockEntity.INPUT_SLOT_0, 50, 22));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), CryogenicPlantBlockEntity.INPUT_SLOT_1, 50, 44));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), CryogenicPlantBlockEntity.OUTPUT_SLOT_0, 108, 22) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new SlotItemHandler(blockEntity.getInventory(), CryogenicPlantBlockEntity.OUTPUT_SLOT_1, 108, 44) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int i = 0; i < CryogenicPlantBlockEntity.CATALYST_SLOT_COUNT; i++) {
            addSlot(new SlotItemHandler(blockEntity.getInventory(), CryogenicPlantBlockEntity.CATALYST_SLOT + i, 52 + i * 18, 74));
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

    private static CryogenicPlantBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof CryogenicPlantBlockEntity plant) {
            return plant;
        }
        throw new IllegalStateException("Expected CryogenicPlantBlockEntity");
    }

    public int getInFluid0() { return data.get(CryogenicPlantBlockEntity.DATA_IN_FLUID_0); }
    public int getInFluid1() { return data.get(CryogenicPlantBlockEntity.DATA_IN_FLUID_1); }
    public int getOutFluid0() { return data.get(CryogenicPlantBlockEntity.DATA_OUT_FLUID_0); }
    public int getOutFluid1() { return data.get(CryogenicPlantBlockEntity.DATA_OUT_FLUID_1); }
    public int getEnergyPct() { return data.get(CryogenicPlantBlockEntity.DATA_ENERGY_PCT); }
    public MachineState getMachineState() { return MachineState.byOrdinal(data.get(CryogenicPlantBlockEntity.DATA_STATE)); }
    public StructuralTier getStructuralTier() { return StructuralTier.byLevel(data.get(CryogenicPlantBlockEntity.DATA_TIER)); }

    public int getScaledProgress(int pixels) {
        int max = data.get(CryogenicPlantBlockEntity.DATA_MAX_PROGRESS);
        if (max <= 0) return 0;
        return Math.min(pixels, (data.get(CryogenicPlantBlockEntity.DATA_PROGRESS) * pixels) / max);
    }

    public int getScaledFluid(int amount, int pixels) {
        return Math.min(pixels, (amount * pixels) / CryogenicPlantBlockEntity.FLUID_CAPACITY);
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
        } else if (!moveItemStackTo(source, CryogenicPlantBlockEntity.INPUT_SLOT_0, CryogenicPlantBlockEntity.INPUT_SLOT_1 + 1, false)) {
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
        return stillValid(levelAccess, player, ERBlocks.CRYOGENIC_CONTROLLER.get());
    }
}
