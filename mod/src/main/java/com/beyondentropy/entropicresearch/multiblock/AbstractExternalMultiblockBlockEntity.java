package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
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
    protected static final int AUTO_INPUT_BUFFER_SLOTS = 27;

    protected final int inputSlotCount;
    protected final int outputSlotStart;
    protected final int outputSlotCount;

    protected final ItemStackHandler inventory;
    protected final ItemStackHandler automationInputBuffer;
    protected final ItemStackHandler filterInventory;
    protected final IItemHandler automationHandler;

    protected record ExternalPlanEntry<E>(
            E entry,
            ResourceLocation id,
            int count,
            int effectiveDuration,
            int baseEnergyPerTick
    ) {}

    protected record ExternalParallelPlan<E>(
            List<ExternalPlanEntry<E>> entries,
            int totalBatch,
            int maxDuration,
            int energyCost
    ) {
        public ExternalPlanEntry<E> primary() {
            return entries.getFirst();
        }

        public boolean containsRecipeId(ResourceLocation id) {
            for (ExternalPlanEntry<E> e : entries) {
                if (e.id().equals(id)) {
                    return true;
                }
            }
            return false;
        }
    }

    @Nullable
    protected E cachedRecipe;
    @Nullable
    protected ExternalParallelPlan<E> activePlan;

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

        this.automationInputBuffer = new ItemStackHandler(AUTO_INPUT_BUFFER_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                recipeDirty = true;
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

        this.automationHandler = new MultiblockInputPool.BufferedAutomationItemHandler(
                inventory,
                0,
                inputSlotCount,
                automationInputBuffer,
                outputSlotStart,
                outputSlotCount
        );
    }

    protected abstract List<E> getAllRecipes(Level level);

    protected abstract ResourceLocation idOf(E entry);

    @Nullable
    protected abstract E findMatchingRecipe(Level level, IItemHandler combinedInputs, ItemStack filter);

    protected abstract List<ExternalRecipeBridge.IngredientReq> requirementsOf(E entry);

    protected abstract ItemStack resultOf(E entry);

    protected abstract int durationTicksOf(E entry);

    protected abstract int energyPerTickOf(E entry);

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStackHandler getAutomationInputBuffer() {
        return automationInputBuffer;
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
        for (int slot = 0; slot < automationInputBuffer.getSlots() && out.size() < MAX_DISPLAY_ITEMS; slot++) {
            ItemStack st = automationInputBuffer.getStackInSlot(slot);
            if (!st.isEmpty()) {
                out.add(st);
            }
        }
        if (level != null && out.size() < MAX_DISPLAY_ITEMS) {
            for (BlockPos p : portPositions) {
                if (out.size() >= MAX_DISPLAY_ITEMS) break;
                if (level.isLoaded(p) && level.getBlockEntity(p) instanceof MultiblockPortBlockEntity ip
                        && ip.getMode() == MultiblockPortBlockEntity.PortMode.ITEM_INPUT) {
                    ItemStackHandler portInv = ip.getInternalInventory();
                    for (int slot = 0; slot < portInv.getSlots() && out.size() < MAX_DISPLAY_ITEMS; slot++) {
                        ItemStack st = portInv.getStackInSlot(slot);
                        if (!st.isEmpty()) {
                            out.add(st);
                        }
                    }
                }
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

        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        ItemStack filter = filterInventory.getStackInSlot(0);
        long epoch = RecipeCacheInvalidator.currentEpoch();
        int maxPar = upgrades.maxParallel();
        long availableEnergy = getTotalStructureEnergy(level);

        ExternalParallelPlan<E> plan;
        if (progress == 0 || activePlan == null) {
            int cap = (progress > 0 && progress > Math.max(5, maxProgress / 2))
                    ? Math.min(maxPar, Math.max(1, activeBatch))
                    : maxPar;
            plan = buildExternalPlan(level, itemPool, filter, cap, null);
            recipeDirty = false;
            cachedEpoch = epoch;
            if (plan == null) {
                cachedRecipe = null;
                activePlan = null;
                resetProgress();
                updateState(level, pos, state, MachineState.IDLE);
                updateRedstonePorts(level);
                tickClientSync(level);
                return;
            }
            cachedRecipe = plan.primary().entry();
            ExternalParallelPlan<E> affordable = trimExternalPlanToEnergy(plan, availableEnergy);
            if (affordable == null) {
                this.maxProgress = plan.maxDuration();
                updateState(level, pos, state, MachineState.NO_ENERGY);
                tickClientSync(level);
                return;
            }
            plan = affordable;
            if (progress > 0 && plan.totalBatch() > activeBatch) {
                progress = scaleProgressForExpandedBatch(progress, activeBatch, plan.totalBatch(), plan.maxDuration(), 0);
            }
            activePlan = plan;
            activeBatch = plan.totalBatch();
            maxProgress = plan.maxDuration();
        } else {
            ExternalParallelPlan<E> validated = revalidateExternalPlan(activePlan, itemPool, filter, maxPar);
            if (validated == null) {
                activePlan = null;
                progress = 0;
                activeBatch = 1;
                plan = buildExternalPlan(level, itemPool, filter, maxPar, null);
                recipeDirty = false;
                cachedEpoch = epoch;
                if (plan == null) {
                    cachedRecipe = null;
                    resetProgress();
                    updateState(level, pos, state, MachineState.IDLE);
                    updateRedstonePorts(level);
                    tickClientSync(level);
                    return;
                }
                ExternalParallelPlan<E> affordable = trimExternalPlanToEnergy(plan, availableEnergy);
                if (affordable == null) {
                    this.maxProgress = plan.maxDuration();
                    updateState(level, pos, state, MachineState.NO_ENERGY);
                    tickClientSync(level);
                    return;
                }
                plan = affordable;
                activePlan = plan;
                activeBatch = plan.totalBatch();
                maxProgress = plan.maxDuration();
                cachedRecipe = plan.primary().entry();
            } else {
                plan = validated;
                boolean canExpand = (recipeDirty || cachedEpoch != epoch || (level.getGameTime() % 5L) == 0L)
                        && plan.totalBatch() < maxPar
                        && progress <= Math.max(5, maxProgress / 2);
                if (canExpand) {
                    ExternalParallelPlan<E> expanded = buildExternalPlan(level, itemPool, filter, maxPar, plan);
                    recipeDirty = false;
                    cachedEpoch = epoch;
                    if (expanded != null && expanded.totalBatch() > plan.totalBatch()) {
                        ExternalParallelPlan<E> affordable = trimExternalPlanToEnergy(expanded, availableEnergy);
                        if (affordable != null && affordable.totalBatch() > plan.totalBatch()) {
                            int slowestNewDur = 0;
                            for (ExternalPlanEntry<E> e : affordable.entries()) {
                                if (!plan.containsRecipeId(e.id())) {
                                    slowestNewDur = Math.max(slowestNewDur, e.effectiveDuration());
                                }
                            }
                            progress = scaleProgressForExpandedBatch(
                                    progress, plan.totalBatch(), affordable.totalBatch(),
                                    affordable.maxDuration(), slowestNewDur);
                            plan = affordable;
                        }
                    }
                } else {
                    recipeDirty = false;
                    cachedEpoch = epoch;
                }
                activePlan = plan;
                activeBatch = plan.totalBatch();
                maxProgress = plan.maxDuration();
                cachedRecipe = plan.primary().entry();
            }
        }

        ItemStack primaryResult = resultOf(plan.primary().entry());
        if (!canAcceptOutputStack(inventory, outputSlotStart, outputSlotStart + outputSlotCount, primaryResult)) {
            syncPortsAndPushOutputs(level, pos);
            if (!canAcceptOutputStack(inventory, outputSlotStart, outputSlotStart + outputSlotCount, primaryResult)) {
                updateState(level, pos, state, MachineState.BLOCKED_OUTPUT);
                tickClientSync(level);
                return;
            }
        }

        if (!consumeStructureEnergy(level, plan.energyCost())) {
            updateState(level, pos, state, MachineState.NO_ENERGY);
            tickClientSync(level);
            return;
        }

        progress++;
        updateState(level, pos, state, MachineState.WORKING);
        updateRedstonePorts(level);

        if (progress >= maxProgress) {
            int executed = 0;
            for (ExternalPlanEntry<E> planEntry : plan.entries()) {
                E recipe = planEntry.entry();
                List<ExternalRecipeBridge.IngredientReq> reqs = requirementsOf(recipe);
                ItemStack result = resultOf(recipe);
                for (int i = 0; i < planEntry.count(); i++) {
                    IItemHandler liveCombined = buildCombinedInputHandler(level);
                    if (!ExternalRecipeBridge.matchesAll(reqs, liveCombined, liveCombined.getSlots())) {
                        break;
                    }
                    if (!canAcceptOutputStack(inventory, outputSlotStart, outputSlotStart + outputSlotCount, result)) {
                        syncPortsAndPushOutputs(level, pos);
                        if (!canAcceptOutputStack(inventory, outputSlotStart, outputSlotStart + outputSlotCount, result)) {
                            break;
                        }
                    }
                    ExternalRecipeBridge.consumeRequirements(reqs, liveCombined, liveCombined.getSlots());
                    insertIntoOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, result.copy());
                    executed++;
                }
            }
            progress = 0;
            activeBatch = 1;
            activePlan = null;
            recipeDirty = true;
            syncPortsAndPushOutputs(level, pos);
            if (executed > 0) {
                triggerCompletionBurst(level);
            }
        }

        tickClientSync(level);
        setChanged();
    }

    @Override
    protected void resetProgress() {
        activePlan = null;
        super.resetProgress();
    }

    protected MultiblockInputPool.ItemPool buildItemPool(Level level) {
        return MultiblockInputPool.ItemPool.collect(
                level,
                inventory, 0, inputSlotCount,
                automationInputBuffer,
                portPositions
        );
    }

    protected IItemHandler buildCombinedInputHandler(Level level) {
        return buildItemPool(level).asCombinedInputHandler();
    }

    private ExternalPlanEntry<E> createExternalPlanEntry(E entry, int count) {
        return new ExternalPlanEntry<>(
                entry,
                idOf(entry),
                count,
                upgrades.effectiveDuration(durationTicksOf(entry)),
                energyPerTickOf(entry)
        );
    }

    @Nullable
    private ExternalParallelPlan<E> buildExternalPlanFromEntries(List<ExternalPlanEntry<E>> entries) {
        if (entries.isEmpty()) {
            return null;
        }
        int totalBatch = 0;
        int maxDuration = 1;
        long totalBaseEnergy = 0L;
        for (ExternalPlanEntry<E> e : entries) {
            totalBatch += e.count();
            maxDuration = Math.max(maxDuration, e.effectiveDuration());
            totalBaseEnergy += (long) e.baseEnergyPerTick() * e.count();
        }
        long scaled = Math.round((double) totalBaseEnergy * upgrades.energyMultiplier());
        int energyCost = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, scaled));
        return new ExternalParallelPlan<>(List.copyOf(entries), totalBatch, maxDuration, energyCost);
    }

    @Nullable
    private ExternalParallelPlan<E> buildExternalPlan(
            Level level,
            MultiblockInputPool.ItemPool itemPool,
            ItemStack filter,
            int maxSlots,
            @Nullable ExternalParallelPlan<E> seedPlan
    ) {
        if (maxSlots <= 0 || itemPool.isEmpty()) {
            return null;
        }
        MultiblockInputPool.ItemPool.VirtualReservation itemRes = itemPool.createVirtualReservation();
        List<ExternalPlanEntry<E>> entries = new ArrayList<>();
        Set<ResourceLocation> included = new HashSet<>();
        int remainingSlots = maxSlots;

        if (seedPlan != null) {
            for (ExternalPlanEntry<E> seed : seedPlan.entries()) {
                if (remainingSlots <= 0) break;
                if (!filter.isEmpty() && !ItemStack.isSameItem(resultOf(seed.entry()), filter)) continue;
                int taken = itemRes.reserveExternalMax(requirementsOf(seed.entry()), remainingSlots);
                if (taken > 0) {
                    entries.add(createExternalPlanEntry(seed.entry(), taken));
                    included.add(seed.id());
                    remainingSlots -= taken;
                }
            }
        }

        if (remainingSlots > 0) {
            for (E candidate : getAllRecipes(level)) {
                if (remainingSlots <= 0) break;
                ResourceLocation id = idOf(candidate);
                if (included.contains(id)) continue;
                if (!filter.isEmpty() && !ItemStack.isSameItem(resultOf(candidate), filter)) continue;
                int taken = itemRes.reserveExternalMax(requirementsOf(candidate), remainingSlots);
                if (taken > 0) {
                    entries.add(createExternalPlanEntry(candidate, taken));
                    included.add(id);
                    remainingSlots -= taken;
                }
            }
        }
        return buildExternalPlanFromEntries(entries);
    }

    @Nullable
    private ExternalParallelPlan<E> revalidateExternalPlan(
            ExternalParallelPlan<E> current,
            MultiblockInputPool.ItemPool itemPool,
            ItemStack filter,
            int maxSlots
    ) {
        MultiblockInputPool.ItemPool.VirtualReservation itemRes = itemPool.createVirtualReservation();
        List<ExternalPlanEntry<E>> kept = new ArrayList<>(current.entries().size());
        int remainingSlots = maxSlots;
        for (ExternalPlanEntry<E> entry : current.entries()) {
            if (remainingSlots <= 0) break;
            if (!filter.isEmpty() && !ItemStack.isSameItem(resultOf(entry.entry()), filter)) continue;
            int taken = itemRes.reserveExternalMax(requirementsOf(entry.entry()), Math.min(entry.count(), remainingSlots));
            if (taken > 0) {
                kept.add(createExternalPlanEntry(entry.entry(), taken));
                remainingSlots -= taken;
            }
        }
        return buildExternalPlanFromEntries(kept);
    }

    @Nullable
    private ExternalParallelPlan<E> trimExternalPlanToEnergy(ExternalParallelPlan<E> plan, long availableEnergy) {
        if (plan.energyCost() <= availableEnergy) {
            return plan;
        }
        List<ExternalPlanEntry<E>> mutable = new ArrayList<>(plan.entries());
        while (!mutable.isEmpty()) {
            int lastIdx = mutable.size() - 1;
            ExternalPlanEntry<E> last = mutable.get(lastIdx);
            if (last.count() > 1) {
                mutable.set(lastIdx, new ExternalPlanEntry<>(
                        last.entry(), last.id(), last.count() - 1, last.effectiveDuration(), last.baseEnergyPerTick()));
            } else {
                mutable.remove(lastIdx);
            }
            ExternalParallelPlan<E> candidate = buildExternalPlanFromEntries(mutable);
            if (candidate != null && candidate.energyCost() <= availableEnergy) {
                return candidate;
            }
        }
        return null;
    }

    protected void syncPortsAndPushOutputs(Level level, BlockPos pos) {
        pushItemsToPorts(level, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
        pushItemsToAdjacentInventories(level, pos, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
    }

    @Nullable
    protected E resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        ItemStack filter = filterInventory.getStackInSlot(0);
        IItemHandler combinedInputs = buildCombinedInputHandler(level);
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            if ((filter.isEmpty() || ItemStack.isSameItem(resultOf(cachedRecipe), filter))
                    && ExternalRecipeBridge.matchesAll(requirementsOf(cachedRecipe), combinedInputs, combinedInputs.getSlots())) {
                return cachedRecipe;
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        cachedRecipe = findMatchingRecipe(level, combinedInputs, filter);
        return cachedRecipe;
    }

    @Override
    public void dropContents(Level level, BlockPos pos) {
        dropInventoriesAndUpgrades(level, pos, inventory, automationInputBuffer, filterInventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("AutoInputBuffer", automationInputBuffer.serializeNBT(registries));
        tag.put("Filter", filterInventory.serializeNBT(registries));
        saveBaseMultiblockData(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            int expected = inventory.getSlots();
            ItemStackHandler tmp = new ItemStackHandler(expected);
            tmp.deserializeNBT(registries, tag.getCompound("Inventory"));
            for (int i = 0; i < expected; i++) {
                inventory.setStackInSlot(i, i < tmp.getSlots() ? tmp.getStackInSlot(i) : ItemStack.EMPTY);
            }
        }
        if (tag.contains("AutoInputBuffer")) {
            ItemStackHandler tmp = new ItemStackHandler(AUTO_INPUT_BUFFER_SLOTS);
            tmp.deserializeNBT(registries, tag.getCompound("AutoInputBuffer"));
            for (int i = 0; i < AUTO_INPUT_BUFFER_SLOTS; i++) {
                automationInputBuffer.setStackInSlot(i, i < tmp.getSlots() ? tmp.getStackInSlot(i) : ItemStack.EMPTY);
            }
        } else {
            for (int i = 0; i < AUTO_INPUT_BUFFER_SLOTS; i++) {
                automationInputBuffer.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
        if (tag.contains("Filter")) filterInventory.deserializeNBT(registries, tag.getCompound("Filter"));
        loadBaseMultiblockData(tag);
    }
}
