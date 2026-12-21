package com.beyondentropy.entropicresearch.research;

import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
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

public final class ResearchBenchMenu extends AbstractContainerMenu {
    public static final int BUTTON_PREV = 0;
    public static final int BUTTON_NEXT = 1;
    public static final int BUTTON_ANALYZE = 2;

    private static final int BENCH_SLOTS = ResearchBenchBlockEntity.SLOT_COUNT;
    private static final int PLAYER_INV_START = BENCH_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 27;
    private static final int PLAYER_HOTBAR_END = PLAYER_INV_END + 9;

    private final ResearchBenchBlockEntity blockEntity;
    private final ContainerData data;
    private final ContainerLevelAccess levelAccess;

    public ResearchBenchMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                resolveBlockEntity(playerInventory, extraData),
                new SimpleContainerData(ResearchBenchBlockEntity.DATA_COUNT)
        );
    }

    public ResearchBenchMenu(
            int containerId,
            Inventory playerInventory,
            ResearchBenchBlockEntity blockEntity,
            ContainerData data
    ) {
        super(ERMenus.RESEARCH_BENCH.get(), containerId);
        checkContainerDataCount(data, ResearchBenchBlockEntity.DATA_COUNT);

        this.blockEntity = blockEntity;
        this.data = data;
        this.levelAccess = blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;

        // 2 slots d'échantillons
        addSlot(new SlotItemHandler(blockEntity.getInventory(), ResearchBenchBlockEntity.SAMPLE_SLOT_A, 18, 52));
        addSlot(new SlotItemHandler(blockEntity.getInventory(), ResearchBenchBlockEntity.SAMPLE_SLOT_B, 40, 52));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 98 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 156));
        }

        addDataSlots(data);
    }

    private static ResearchBenchBlockEntity resolveBlockEntity(Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (be instanceof ResearchBenchBlockEntity bench) {
            return bench;
        }
        throw new IllegalStateException("Expected ResearchBenchBlockEntity");
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        return switch (buttonId) {
            case BUTTON_PREV -> {
                blockEntity.selectDelta(-1);
                yield true;
            }
            case BUTTON_NEXT -> {
                blockEntity.selectDelta(1);
                yield true;
            }
            case BUTTON_ANALYZE -> blockEntity.tryStartResearch(serverPlayer);
            default -> false;
        };
    }

    public ResearchDefinition getSelectedResearch() {
        return ERResearches.byIndex(data.get(ResearchBenchBlockEntity.DATA_SELECTED_INDEX));
    }

    public boolean isResearching() {
        return data.get(ResearchBenchBlockEntity.DATA_ACTIVE) != 0;
    }

    public int getScaledProgress(int pixels) {
        int max = data.get(ResearchBenchBlockEntity.DATA_MAX_PROGRESS);
        if (max <= 0) {
            return 0;
        }
        return Math.min(pixels, (data.get(ResearchBenchBlockEntity.DATA_PROGRESS) * pixels) / max);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();

        if (index < BENCH_SLOTS) {
            if (!moveItemStackTo(source, PLAYER_INV_START, PLAYER_HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, BENCH_SLOTS, false)) {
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
    public boolean stillValid(Player player) {
        return stillValid(levelAccess, player, ERBlocks.RESEARCH_BENCH.get());
    }
}
