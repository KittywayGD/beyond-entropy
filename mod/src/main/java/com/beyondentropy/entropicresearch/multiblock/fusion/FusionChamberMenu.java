package com.beyondentropy.entropicresearch.multiblock.fusion;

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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public final class FusionChamberMenu extends AbstractContainerMenu {
    private static final int TOTAL_MACHINE_SLOTS = FusionChamberBlockEntity.SLOT_COUNT + 1;
    private final ContainerData data;
    private final ContainerLevelAccess levelAccess;

    public FusionChamberMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveEntity(playerInventory, extraData),
                new SimpleContainerData(FusionChamberBlockEntity.DATA_COUNT)
        );
    }

    public FusionChamberMenu(
            int containerId,
            Inventory playerInventory,
            FusionChamberBlockEntity controller,
            ContainerData data
    ) {
        super(ERMenus.FUSION_CHAMBER.get(), containerId);
        this.data = data;
        this.levelAccess = controller != null && controller.getLevel() != null
                ? ContainerLevelAccess.create(controller.getLevel(), controller.getBlockPos())
                : ContainerLevelAccess.NULL;

        ItemStackHandler inv = controller != null
                ? controller.getInventory()
                : new ItemStackHandler(FusionChamberBlockEntity.SLOT_COUNT);
        ItemStackHandler filter = controller != null
                ? controller.getFilterInventory()
                : new ItemStackHandler(1);

        // 18 slots d'entrée en grille 3x6
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 6; col++) {
                addSlot(new SlotItemHandler(inv, row * 6 + col, 26 + col * 18, 18 + row * 18));
            }
        }

        // 2 sorties
        addSlot(new SlotItemHandler(inv, FusionChamberBlockEntity.OUTPUT_SLOT_0, 152, 24) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(inv, FusionChamberBlockEntity.OUTPUT_SLOT_1, 152, 46) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // 1 slot filtre optionnel (recette cible)
        addSlot(new SlotItemHandler(filter, 0, 152, 68));

        // Inventaire joueur
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 102 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 160));
        }

        addDataSlots(data);
    }

    private static FusionChamberBlockEntity resolveEntity(Inventory inv, FriendlyByteBuf buf) {
        if (inv.player.level().getBlockEntity(buf.readBlockPos()) instanceof FusionChamberBlockEntity be) {
            return be;
        }
        return null;
    }

    public int getScaledProgress(int maxPixels) {
        int progress = data.get(FusionChamberBlockEntity.DATA_PROGRESS);
        int max = data.get(FusionChamberBlockEntity.DATA_MAX_PROGRESS);
        return max > 0 ? Math.min(maxPixels, (progress * maxPixels) / max) : 0;
    }

    public int getEnergyPct() {
        return data.get(FusionChamberBlockEntity.DATA_ENERGY_PCT);
    }

    public MachineState getMachineState() {
        return MachineState.byOrdinal(data.get(FusionChamberBlockEntity.DATA_STATE));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < TOTAL_MACHINE_SLOTS) {
                if (!moveItemStackTo(stack, TOTAL_MACHINE_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 0, FusionChamberBlockEntity.INPUT_SLOT_COUNT, false)) {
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
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ERBlocks.FUSION_CHAMBER_CONTROLLER.get());
    }
}
