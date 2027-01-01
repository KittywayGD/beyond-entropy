package com.beyondentropy.entropicresearch.research;

import com.beyondentropy.entropicresearch.advancement.ERTriggers;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Banc de recherche d'Entropic Research (RES-02 / RES-07 / RES-08).
 * Consomme atomiquement les échantillons requis, exécute l'analyse côté serveur,
 * puis enregistre la découverte dans ResearchSavedData et émet un Advancement pour FTB Quests.
 */
public final class ResearchBenchBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SAMPLE_SLOT_A = 0;
    public static final int SAMPLE_SLOT_B = 1;
    public static final int SLOT_COUNT = 2;

    public static final int DATA_SELECTED_INDEX = 0;
    public static final int DATA_PROGRESS = 1;
    public static final int DATA_MAX_PROGRESS = 2;
    public static final int DATA_ACTIVE = 3;
    public static final int DATA_COUNT = 4;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int selectedIndex = 0;
    private int progress = 0;
    private int maxProgress = 0;
    private boolean researching = false;
    @Nullable
    private String activeResearchId;
    @Nullable
    private UUID activePlayerId;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_SELECTED_INDEX -> selectedIndex;
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_ACTIVE -> researching ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_SELECTED_INDEX -> selectedIndex = value;
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_ACTIVE -> researching = value != 0;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public ResearchBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.RESEARCH_BENCH.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public boolean isResearching() {
        return researching;
    }

    public boolean isResearchingFor(UUID playerId, String researchId) {
        return researching && playerId.equals(activePlayerId) && researchId.equals(activeResearchId);
    }

    public void selectDelta(int delta) {
        if (researching) {
            return;
        }
        this.selectedIndex = Math.floorMod(this.selectedIndex + delta, ERResearches.all().size());
        setChanged();
    }

    public boolean tryStartResearch(ServerPlayer player) {
        if (researching || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }

        ResearchDefinition def = ERResearches.byIndex(selectedIndex);
        ResearchSavedData savedData = ResearchSavedData.get(serverLevel.getServer());

        if (savedData.isCompleted(player.getUUID(), def.id())) {
            player.displayClientMessage(Component.translatable("message.entropic_research.research_already_done"), true);
            return false;
        }

        if (!savedData.hasPrerequisites(player.getUUID(), def)) {
            player.displayClientMessage(Component.translatable("message.entropic_research.research_missing_prereq"), true);
            return false;
        }

        ItemStack reqA = def.sampleA().get();
        ItemStack reqB = def.sampleB().get();
        ItemStack slotA = inventory.getStackInSlot(SAMPLE_SLOT_A);
        ItemStack slotB = inventory.getStackInSlot(SAMPLE_SLOT_B);

        boolean directMatch = matchesSample(slotA, reqA) && matchesSample(slotB, reqB);
        boolean swappedMatch = matchesSample(slotA, reqB) && matchesSample(slotB, reqA);

        if (!directMatch && !swappedMatch) {
            player.displayClientMessage(Component.translatable("message.entropic_research.research_missing_samples"), true);
            return false;
        }

        // Réserve atomiquement le couple (joueur, recherche) AVANT toute consommation d'échantillons
        if (!savedData.tryReserve(serverLevel, player.getUUID(), def.id(), worldPosition)) {
            player.displayClientMessage(Component.translatable("message.entropic_research.research_already_done"), true);
            return false;
        }

        // Consommation atomique des échantillons
        if (directMatch) {
            inventory.extractItem(SAMPLE_SLOT_A, reqA.getCount(), false);
            inventory.extractItem(SAMPLE_SLOT_B, reqB.getCount(), false);
        } else {
            inventory.extractItem(SAMPLE_SLOT_A, reqB.getCount(), false);
            inventory.extractItem(SAMPLE_SLOT_B, reqA.getCount(), false);
        }

        this.activeResearchId = def.id();
        this.activePlayerId = player.getUUID();
        this.progress = 0;
        this.maxProgress = def.durationTicks();
        this.researching = true;
        setChanged();
        return true;
    }

    private static boolean matchesSample(ItemStack present, ItemStack required) {
        return !present.isEmpty()
                && present.is(required.getItem())
                && present.getCount() >= required.getCount();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !researching || activeResearchId == null) {
            return;
        }

        progress++;
        if (progress >= maxProgress) {
            finishResearch(level);
        }
        setChanged();
    }

    private void finishResearch(Level level) {
        String completedId = this.activeResearchId;
        UUID ownerId = this.activePlayerId;

        this.researching = false;
        this.progress = 0;
        this.maxProgress = 0;
        this.activeResearchId = null;
        this.activePlayerId = null;

        if (level instanceof ServerLevel serverLevel && completedId != null && ownerId != null) {
            ResearchSavedData savedData = ResearchSavedData.get(serverLevel.getServer());
            boolean newlyCompleted = savedData.completeAndRelease(
                    ownerId, completedId, GlobalPos.of(serverLevel.dimension(), worldPosition));

            if (newlyCompleted) {
                ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(ownerId);
                if (player != null) {
                    ERTriggers.RESEARCH_COMPLETED.get().trigger(player, completedId);
                    ERResearches.byId(completedId).ifPresent(def ->
                            player.displayClientMessage(
                                    Component.translatable(
                                            "message.entropic_research.research_completed",
                                            Component.translatable(def.titleKey())
                                    ),
                                    false
                            )
                    );
                }
            }
        }
    }

    public void releaseActiveReservation(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel && researching && activePlayerId != null && activeResearchId != null) {
            ResearchSavedData.get(serverLevel.getServer())
                    .releaseReservation(activePlayerId, activeResearchId, GlobalPos.of(serverLevel.dimension(), pos));
        }
        this.researching = false;
        this.progress = 0;
        this.maxProgress = 0;
        this.activeResearchId = null;
        this.activePlayerId = null;
    }

    public void dropContents(Level level, BlockPos pos) {
        SimpleContainer container = new SimpleContainer(inventory.getSlots());
        for (int i = 0; i < inventory.getSlots(); i++) {
            container.setItem(i, inventory.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, container);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("SelectedIndex", selectedIndex);
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putBoolean("Researching", researching);
        if (activeResearchId != null) {
            tag.putString("ActiveResearchId", activeResearchId);
        }
        if (activePlayerId != null) {
            tag.putUUID("ActivePlayerId", activePlayerId);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.selectedIndex = Math.floorMod(tag.getInt("SelectedIndex"), ERResearches.all().size());
        this.progress = tag.getInt("Progress");
        this.maxProgress = tag.getInt("MaxProgress");
        this.researching = tag.getBoolean("Researching");
        this.activeResearchId = tag.contains("ActiveResearchId") ? tag.getString("ActiveResearchId") : null;
        this.activePlayerId = tag.hasUUID("ActivePlayerId") ? tag.getUUID("ActivePlayerId") : null;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.research_bench");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ResearchBenchMenu(containerId, playerInventory, this, containerData);
    }
}
