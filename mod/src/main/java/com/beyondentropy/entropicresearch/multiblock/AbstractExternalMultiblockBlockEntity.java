package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.SidedItemHandler;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Socle partagé pour les multiblocks d'automatisation de recettes externes AE2
 * (Chambre de Fusion Draconique T9 & Assembleur Transfini T10, Phase A.5).
 */
public abstract class AbstractExternalMultiblockBlockEntity<E> extends AbstractMultiblockControllerBlockEntity {
    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_ENERGY_PCT = 2;
    public static final int DATA_FORMED = 3;
    public static final int DATA_STATE = 4;
    public static final int DATA_COUNT = 5;

    protected final int inputSlotCount;
    protected final int outputSlotStart;
    protected final int outputSlotCount;

    protected final ItemStackHandler inventory;
    protected final ItemStackHandler filterInventory;
    protected final IItemHandler automationHandler;

    @Nullable
    protected E cachedRecipe;

    protected final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_ENERGY_PCT -> cachedEnergyPct;
                case DATA_FORMED -> formed ? 1 : 0;
                case DATA_STATE -> machineState.ordinal();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_ENERGY_PCT -> cachedEnergyPct = value;
                case DATA_FORMED -> formed = value != 0;
                case DATA_STATE -> machineState = MachineState.byOrdinal(value);
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    protected AbstractExternalMultiblockBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int inputSlotCount,
            int outputSlotCount
    ) {
        super(type, pos, state);
        this.inputSlotCount = inputSlotCount;
        this.outputSlotStart = inputSlotCount;
        this.outputSlotCount = outputSlotCount;

        this.inventory = new ItemStackHandler(inputSlotCount + outputSlotCount) {
            @Override
            protected void onContentsChanged(int slot) {
                if (slot < inputSlotCount) {
                    recipeDirty = true;
                }
                setChanged();
            }
        };

        this.filterInventory = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                recipeDirty = true;
                setChanged();
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };

        this.automationHandler = new SidedItemHandler(inventory, inputSlotCount);
    }

    @Nullable
    protected abstract E findMatchingRecipe(Level level, ItemStack filter);

    protected abstract List<ExternalRecipeBridge.IngredientReq> requirementsOf(E entry);

    protected abstract ItemStack resultOf(E entry);

    protected abstract int durationTicksOf(E entry);

    protected abstract int energyPerTickOf(E entry);

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStackHandler getFilterInventory() {
        return filterInventory;
    }

    @Nullable
    public IItemHandler getAutomationItemHandler(@Nullable Direction side) {
        return formed ? automationHandler : null;
    }

    @Override
    protected void collectDisplayItems(List<ItemStack> out) {
        for (int slot = 0; slot < inputSlotCount && out.size() < MAX_DISPLAY_ITEMS; slot++) {
            ItemStack st = inventory.getStackInSlot(slot);
            if (!st.isEmpty()) {
                out.add(st);
            }
        }
    }

    @Override
    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }

        tickStructureCheck(level, state);

        if (!formed) {
            resetProgress();
            cachedEnergyPct = 0;
            updateState(level, pos, state, MachineState.IDLE);
            tickClientSync(level);
            return;
        }

        if (tickBootSequence(level, pos, state)) {
            return;
        }

        if (isRedstonePaused(level)) {
            updateState(level, pos, state, MachineState.PAUSED);
            updateRedstonePorts(level);
            tickClientSync(level);
            return;
        }

        if ((level.getGameTime() % 5L) == 0L) {
            syncPortsAndPushOutputs(level, pos);
            updateEnergyPercent(level);
        }

        E recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            updateRedstonePorts(level);
            tickClientSync(level);
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(durationTicksOf(recipe));

        ItemStack result = resultOf(recipe);
        if (!canAcceptOutputStack(inventory, outputSlotStart, outputSlotStart + outputSlotCount, result)) {
            updateState(level, pos, state, MachineState.BLOCKED_OUTPUT);
            tickClientSync(level);
            return;
        }

        List<ExternalRecipeBridge.IngredientReq> reqs = requirementsOf(recipe);
        int availableBatch = ExternalRecipeBridge.computeMaxBatch(reqs, inventory, inputSlotCount, upgrades.maxParallel());
        if (availableBatch <= 0) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            tickClientSync(level);
            return;
        }

        int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
        int baseFe = energyPerTickOf(recipe);
        int energyCost = upgrades.effectiveEnergy(baseFe, batch);
        if (!consumeStructureEnergy(level, energyCost)) {
            if (progress == 0 && batch > 1) {
                int affordable = findAffordableBatch(level, baseFe, batch);
                if (affordable > 0 && consumeStructureEnergy(level, upgrades.effectiveEnergy(baseFe, affordable))) {
                    batch = affordable;
                } else {
                    updateState(level, pos, state, MachineState.NO_ENERGY);
                    tickClientSync(level);
                    return;
                }
            } else {
                updateState(level, pos, state, MachineState.NO_ENERGY);
                tickClientSync(level);
                return;
            }
        }

        activeBatch = batch;
        progress++;
        updateState(level, pos, state, MachineState.WORKING);
        updateRedstonePorts(level);

        if (progress >= maxProgress) {
            int maxExec = Math.max(1, activeBatch);
            int executed = 0;
            for (int i = 0; i < maxExec; i++) {
                if (!ExternalRecipeBridge.matchesAll(reqs, inventory, inputSlotCount)
                        || !canAcceptOutputStack(inventory, outputSlotStart, outputSlotStart + outputSlotCount, result)) {
                    break;
                }
                ExternalRecipeBridge.consumeRequirements(reqs, inventory, inputSlotCount);
                insertIntoOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, result.copy());
                executed++;
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            syncPortsAndPushOutputs(level, pos);
            if (executed > 0) {
                triggerCompletionBurst(level);
            }
        }

        tickClientSync(level);
        setChanged();
    }

    protected void syncPortsAndPushOutputs(Level level, BlockPos pos) {
        pullItemsFromPorts(level, inventory, 0, inputSlotCount);
        pushItemsToPorts(level, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
        pushItemsToAdjacentInventories(level, pos, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
    }

    @Nullable
    protected E resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        ItemStack filter = filterInventory.getStackInSlot(0);
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            if ((filter.isEmpty() || ItemStack.isSameItem(resultOf(cachedRecipe), filter))
                    && ExternalRecipeBridge.matchesAll(requirementsOf(cachedRecipe), inventory, inputSlotCount)) {
                return cachedRecipe;
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        cachedRecipe = findMatchingRecipe(level, filter);
        return cachedRecipe;
    }

    @Override
    public void dropContents(Level level, BlockPos pos) {
        dropInventoriesAndUpgrades(level, pos, inventory, filterInventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Filter", filterInventory.serializeNBT(registries));
        saveBaseMultiblockData(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        if (tag.contains("Filter")) filterInventory.deserializeNBT(registries, tag.getCompound("Filter"));
        loadBaseMultiblockData(tag);
    }
}
