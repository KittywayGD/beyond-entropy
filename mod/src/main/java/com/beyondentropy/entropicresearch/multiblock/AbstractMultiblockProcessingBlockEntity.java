package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.CatalystRequirement;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IMultiblockRecipe;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Contrôleur générique pour les multiblocks de transformation électrique (Phase A.5).
 * Prend en charge nativement :
 * - 0..N slots d'entrée items, 0..M slots de sortie items, 0..1 slot catalyseur dédié (non consommé ou à durabilité)
 * - 0..N cuves fluides d'entrée et 0..M cuves fluides de sortie avec routage multi-ports sans collision
 * - Contrôle strict du grade structurel ({@link StructuralTier}) + bonus passif de surclassement
 * - Upgrades universels (Vitesse, Efficacité, Parallèle x2..x16) avec facturation FE proportionnelle
 * - Automatisation AE2 directe sur le Contrôleur (Pattern Provider collé + auto-retour) ET via Ports
 */
public abstract class AbstractMultiblockProcessingBlockEntity<R extends IMultiblockRecipe>
        extends AbstractMultiblockControllerBlockEntity
        implements IFluidPurgeable {

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_IN_FLUID = 2;
    public static final int DATA_ENERGY_PCT = 3;
    public static final int DATA_FORMED = 4;
    public static final int DATA_STATE = 5;
    public static final int DATA_COUNT = 6;

    public static final int DEFAULT_CATALYST_SLOTS = 4;
    protected static final int AUTO_INPUT_BUFFER_SLOTS = 27;
    protected static final int AUTO_INPUT_TANK_COUNT = 4;

    protected final int inputSlotCount;
    protected final int outputSlotCount;
    protected final int outputSlotStart;
    protected final int catalystSlotStart;
    protected final int catalystSlotCount;
    protected final int fluidTransferRate;

    protected final ItemStackHandler inventory;
    protected final ItemStackHandler automationInputBuffer;
    protected final IItemHandler automationHandler;
    protected final List<FluidTank> inputTanks;
    protected final List<FluidTank> automationInputTanks;
    protected final List<FluidTank> outputTanks;
    protected final IFluidHandler automationFluidHandler;

    protected record PlanEntry<R extends IMultiblockRecipe>(
            RecipeHolder<R> holder,
            int count,
            int effectiveDuration,
            int baseEnergyPerTick
    ) {
        public R recipe() {
            return holder.value();
        }
    }

    protected record ParallelPlan<R extends IMultiblockRecipe>(
            List<PlanEntry<R>> entries,
            int totalBatch,
            int maxDuration,
            int energyCost
    ) {
        public PlanEntry<R> primary() {
            return entries.getFirst();
        }

        public boolean containsRecipeId(ResourceLocation id) {
            for (PlanEntry<R> e : entries) {
                if (e.holder().id().equals(id)) {
                    return true;
                }
            }
            return false;
        }
    }

    @Nullable
    protected RecipeHolder<R> cachedRecipe;
    @Nullable
    protected ParallelPlan<R> activePlan;
    private long sortedRecipesEpoch = -1L;
    private List<RecipeHolder<R>> sortedRecipesCache = List.of();
    private int portSyncCooldown = 0;

    protected final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_IN_FLUID -> inputTanks.isEmpty() ? 0 : inputTanks.getFirst().getFluidAmount();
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

    protected AbstractMultiblockProcessingBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int inputSlotCount,
            int outputSlotCount,
            boolean hasCatalystSlot,
            int inputTankCount,
            int outputTankCount,
            int fluidCapacity,
            int fluidTransferRate
    ) {
        super(type, pos, state);
        this.inputSlotCount = inputSlotCount;
        this.outputSlotCount = outputSlotCount;
        this.outputSlotStart = inputSlotCount;
        this.catalystSlotCount = hasCatalystSlot ? DEFAULT_CATALYST_SLOTS : 0;
        this.catalystSlotStart = hasCatalystSlot ? (inputSlotCount + outputSlotCount) : -1;
        this.fluidTransferRate = fluidTransferRate;

        int totalSlots = inputSlotCount + outputSlotCount + catalystSlotCount;
        this.inventory = new ItemStackHandler(totalSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                if (slot < inputSlotCount || isCatalystSlot(slot)) {
                    recipeDirty = true;
                }
                setChanged();
            }

            @Override
            public int getSlotLimit(int slot) {
                return isCatalystSlot(slot) ? 1 : super.getSlotLimit(slot);
            }
        };
        this.automationInputBuffer = new ItemStackHandler(inputSlotCount > 0 ? AUTO_INPUT_BUFFER_SLOTS : 0) {
            @Override
            protected void onContentsChanged(int slot) {
                recipeDirty = true;
                setChanged();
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

        List<FluidTank> inTanks = new ArrayList<>(inputTankCount);
        for (int i = 0; i < inputTankCount; i++) {
            inTanks.add(new FluidTank(fluidCapacity) {
                @Override
                protected void onContentsChanged() {
                    recipeDirty = true;
                    setChanged();
                }
            });
        }
        this.inputTanks = List.copyOf(inTanks);

        int autoTankTotal = inputTankCount > 0 ? AUTO_INPUT_TANK_COUNT : 0;
        List<FluidTank> autoInTanks = new ArrayList<>(autoTankTotal);
        for (int i = 0; i < autoTankTotal; i++) {
            autoInTanks.add(new FluidTank(fluidCapacity) {
                @Override
                protected void onContentsChanged() {
                    recipeDirty = true;
                    setChanged();
                }
            });
        }
        this.automationInputTanks = List.copyOf(autoInTanks);

        List<FluidTank> allInputTanks = new ArrayList<>(this.inputTanks.size() + this.automationInputTanks.size());
        allInputTanks.addAll(this.inputTanks);
        allInputTanks.addAll(this.automationInputTanks);
        List<FluidTank> combinedAutoInputTanks = List.copyOf(allInputTanks);

        List<FluidTank> outTanks = new ArrayList<>(outputTankCount);
        for (int i = 0; i < outputTankCount; i++) {
            outTanks.add(new FluidTank(fluidCapacity) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                }
            });
        }
        this.outputTanks = List.copyOf(outTanks);

        this.automationFluidHandler = new IFluidHandler() {
            @Override
            public int getTanks() {
                return combinedAutoInputTanks.size() + outputTanks.size();
            }

            @Override
            public FluidStack getFluidInTank(int tank) {
                if (tank < 0) return FluidStack.EMPTY;
                if (tank < combinedAutoInputTanks.size()) return combinedAutoInputTanks.get(tank).getFluid();
                int outIdx = tank - combinedAutoInputTanks.size();
                return outIdx < outputTanks.size() ? outputTanks.get(outIdx).getFluid() : FluidStack.EMPTY;
            }

            @Override
            public int getTankCapacity(int tank) {
                if (tank < 0) return 0;
                if (tank < combinedAutoInputTanks.size()) return combinedAutoInputTanks.get(tank).getCapacity();
                int outIdx = tank - combinedAutoInputTanks.size();
                return outIdx < outputTanks.size() ? outputTanks.get(outIdx).getCapacity() : 0;
            }

            @Override
            public boolean isFluidValid(int tank, FluidStack stack) {
                return tank >= 0 && tank < combinedAutoInputTanks.size();
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                if (resource.isEmpty() || combinedAutoInputTanks.isEmpty()) return 0;
                FluidTank target = findMatchingInputTank(combinedAutoInputTanks, resource);
                return target != null ? target.fill(resource, action) : 0;
            }

            @Override
            public FluidStack drain(FluidStack resource, FluidAction action) {
                if (resource.isEmpty() || outputTanks.isEmpty()) return FluidStack.EMPTY;
                for (FluidTank tank : outputTanks) {
                    if (!tank.isEmpty() && FluidStack.isSameFluidSameComponents(tank.getFluid(), resource)) {
                        return tank.drain(resource, action);
                    }
                }
                return FluidStack.EMPTY;
            }

            @Override
            public FluidStack drain(int maxDrain, FluidAction action) {
                if (maxDrain <= 0 || outputTanks.isEmpty()) return FluidStack.EMPTY;
                for (FluidTank tank : outputTanks) {
                    if (!tank.isEmpty()) {
                        return tank.drain(maxDrain, action);
                    }
                }
                return FluidStack.EMPTY;
            }
        };
    }

    protected boolean isCatalystSlot(int slot) {
        return catalystSlotStart >= 0 && slot >= catalystSlotStart && slot < catalystSlotStart + catalystSlotCount;
    }

    public int getCatalystSlotStart() {
        return catalystSlotStart;
    }

    public int getCatalystSlotCount() {
        return catalystSlotCount;
    }

    protected abstract RecipeType<R> getRecipeType();

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStackHandler getAutomationInputBuffer() {
        return automationInputBuffer;
    }

    public List<FluidTank> getInputTanks() {
        return inputTanks;
    }

    public List<FluidTank> getAutomationInputTanks() {
        return automationInputTanks;
    }

    public List<FluidTank> getOutputTanks() {
        return outputTanks;
    }

    @Nullable
    public IItemHandler getAutomationItemHandler(@Nullable Direction side) {
        return formed ? automationHandler : null;
    }

    @Nullable
    public IFluidHandler getAutomationFluidHandler(@Nullable Direction side) {
        return (formed && (!inputTanks.isEmpty() || !outputTanks.isEmpty())) ? automationFluidHandler : null;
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
            diagnosis = null;
            updateState(level, pos, state, MachineState.IDLE);
            tickClientSync(level);
            return;
        }

        if (tickBootSequence(level, pos, state)) {
            return;
        }

        if (isRedstonePaused(level)) {
            diagnosis = null;
            updateState(level, pos, state, MachineState.PAUSED);
            updateRedstonePorts(level);
            tickClientSync(level);
            return;
        }

        if (portSyncCooldown <= 0) {
            portSyncCooldown = 4;
            syncAllPorts(level, pos);
            updateEnergyPercent(level);
        } else {
            portSyncCooldown--;
        }

        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        MultiblockInputPool.FluidPool fluidPool = buildFluidPool(level);
        long epoch = RecipeCacheInvalidator.currentEpoch();
        boolean diagnosisStale = recipeDirty || cachedEpoch != epoch || (level.getGameTime() % 20L) == 0L;
        int maxPar = upgrades.maxParallel();
        long availableEnergy = getTotalStructureEnergy(level);

        ParallelPlan<R> plan;
        if (progress == 0 || activePlan == null) {
            int cap = (progress > 0 && progress > Math.max(5, maxProgress / 2))
                    ? Math.min(maxPar, Math.max(1, activeBatch))
                    : maxPar;
            plan = buildParallelPlan(level, itemPool, fluidPool, cap, null);
            recipeDirty = false;
            cachedEpoch = epoch;
            if (plan == null) {
                cachedRecipe = null;
                activePlan = null;
                resetProgress();
                if (diagnosisStale) {
                    diagnosis = (itemPool.isEmpty() && fluidPool.isEmpty())
                            ? null
                            : RecipeDiagnostics.diagnose(
                                    getSortedRecipes(level).stream().map(RecipeHolder::value).toList(),
                                    itemPool, fluidPool, getCatalystStacks(), structuralTier, level);
                }
                updateState(level, pos, state, MachineState.IDLE);
                updateRedstonePorts(level);
                tickClientSync(level);
                return;
            }
            diagnosis = null;
            cachedRecipe = plan.primary().holder();
            ParallelPlan<R> affordable = trimPlanToEnergy(plan, availableEnergy);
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
            // Vérifie que les entrées du plan actif sont toujours disponibles (et respecte maxParallel courant)
            ParallelPlan<R> validated = revalidateActivePlan(activePlan, itemPool, fluidPool, maxPar);
            if (validated == null) {
                // Les entrées de la recette en cours ont été retirées : tente de repartir sur une autre recette prête
                activePlan = null;
                progress = 0;
                activeBatch = 1;
                recipeDirty = true;
                plan = buildParallelPlan(level, itemPool, fluidPool, maxPar, null);
                if (plan == null) {
                    cachedRecipe = null;
                    resetProgress();
                    updateState(level, pos, state, MachineState.IDLE);
                    updateRedstonePorts(level);
                    tickClientSync(level);
                    return;
                }
                ParallelPlan<R> affordable = trimPlanToEnergy(plan, availableEnergy);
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
                cachedRecipe = plan.primary().holder();
                recipeDirty = false;
                cachedEpoch = epoch;
                diagnosis = null;
            } else {
                plan = validated;
                // Si de nouveaux items/fluides arrivent en début de cycle (ex. AE2 Pattern Provider sur 2..5 ticks),
                // étend dynamiquement le lot parallèle jusqu'à maxParallel en ajustant progress sans exploit.
                boolean canExpand = (recipeDirty || cachedEpoch != epoch || (level.getGameTime() % 5L) == 0L)
                        && plan.totalBatch() < maxPar
                        && progress <= Math.max(5, maxProgress / 2);
                if (canExpand) {
                    ParallelPlan<R> expanded = buildParallelPlan(level, itemPool, fluidPool, maxPar, plan);
                    recipeDirty = false;
                    cachedEpoch = epoch;
                    if (expanded != null && expanded.totalBatch() > plan.totalBatch()) {
                        ParallelPlan<R> affordable = trimPlanToEnergy(expanded, availableEnergy);
                        if (affordable != null && affordable.totalBatch() > plan.totalBatch()) {
                            int slowestNewDur = 0;
                            for (PlanEntry<R> e : affordable.entries()) {
                                if (!plan.containsRecipeId(e.holder().id())) {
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
                cachedRecipe = plan.primary().holder();
                diagnosis = null;
            }
        }

        R primaryRecipe = plan.primary().recipe();
        if (!canAcceptAllOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, primaryRecipe.outputs())
                || !canAcceptFluidOutputs(outputTanks, primaryRecipe.fluidOutputs())) {
            flushOutputs(level, pos);
            if (!canAcceptAllOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, primaryRecipe.outputs())
                    || !canAcceptFluidOutputs(outputTanks, primaryRecipe.fluidOutputs())) {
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
            for (PlanEntry<R> entry : plan.entries()) {
                R recipe = entry.recipe();
                for (int i = 0; i < entry.count(); i++) {
                    MultiblockInputPool.ItemPool liveItems = buildItemPool(level);
                    MultiblockInputPool.FluidPool liveFluids = buildFluidPool(level);
                    if (!matchesRecipe(recipe, liveItems, liveFluids)) {
                        break;
                    }
                    if (!canAcceptAllOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, recipe.outputs())
                            || !canAcceptFluidOutputs(outputTanks, recipe.fluidOutputs())) {
                        flushOutputs(level, pos);
                        if (!canAcceptAllOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, recipe.outputs())
                                || !canAcceptFluidOutputs(outputTanks, recipe.fluidOutputs())) {
                            break;
                        }
                    }
                    completeRecipe(level, recipe);
                    executed++;
                }
            }
            progress = 0;
            activeBatch = 1;
            activePlan = null;
            recipeDirty = true;
            flushOutputs(level, pos);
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

    protected void syncAllPorts(Level level, BlockPos pos) {
        if (!outputTanks.isEmpty()) {
            pushFluidsToPorts(level, outputTanks, fluidTransferRate);
            pushFluidsToAdjacentHandlers(level, pos, outputTanks, fluidTransferRate);
        }
        if (outputSlotCount > 0) {
            pushItemsToPorts(level, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
            pushItemsToAdjacentInventories(level, pos, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
        }
    }

    protected void flushOutputs(Level level, BlockPos pos) {
        if (!outputTanks.isEmpty()) {
            pushFluidsToPorts(level, outputTanks, Integer.MAX_VALUE);
            pushFluidsToAdjacentHandlers(level, pos, outputTanks, Integer.MAX_VALUE);
        }
        if (outputSlotCount > 0) {
            pushItemsToPorts(level, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
            pushItemsToAdjacentInventories(level, pos, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
        }
    }

    protected MultiblockInputPool.ItemPool buildItemPool(Level level) {
        return MultiblockInputPool.ItemPool.collect(
                level,
                inventory, 0, inputSlotCount,
                automationInputBuffer.getSlots() > 0 ? automationInputBuffer : null,
                portPositions
        );
    }

    protected MultiblockInputPool.FluidPool buildFluidPool(Level level) {
        return MultiblockInputPool.FluidPool.collect(
                level,
                inputTanks,
                automationInputTanks,
                portPositions
        );
    }

    protected List<ItemStack> getCatalystStacks() {
        if (catalystSlotStart < 0 || catalystSlotCount <= 0) {
            return List.of();
        }
        List<ItemStack> list = new ArrayList<>(catalystSlotCount);
        for (int i = 0; i < catalystSlotCount; i++) {
            list.add(inventory.getStackInSlot(catalystSlotStart + i));
        }
        return list;
    }

    protected int findMatchingCatalystSlot(R recipe) {
        if (catalystSlotStart < 0 || recipe.catalyst().isEmpty()) {
            return -1;
        }
        CatalystRequirement req = recipe.catalyst().get();
        for (int i = 0; i < catalystSlotCount; i++) {
            int slot = catalystSlotStart + i;
            if (req.matches(inventory.getStackInSlot(slot))) {
                return slot;
            }
        }
        return -1;
    }

    protected boolean matchesRecipe(
            R recipe,
            MultiblockInputPool.ItemPool itemPool,
            MultiblockInputPool.FluidPool fluidPool
    ) {
        return recipe.matchesTier(structuralTier)
                && recipe.matchesCatalyst(getCatalystStacks())
                && itemPool.matchesInputs(recipe.inputs())
                && fluidPool.matchesFluids(recipe.fluidInputs());
    }

    protected List<RecipeHolder<R>> getSortedRecipes(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        if (sortedRecipesEpoch != epoch) {
            sortedRecipesEpoch = epoch;
            sortedRecipesCache = level.getRecipeManager()
                    .getAllRecipesFor(getRecipeType())
                    .stream()
                    .sorted(AbstractMultiblockProcessingBlockEntity::compareRecipePriority)
                    .toList();
        }
        return sortedRecipesCache;
    }

    private int[] snapshotCatalystDurabilities() {
        if (catalystSlotStart < 0 || catalystSlotCount <= 0) {
            return new int[0];
        }
        int[] rem = new int[catalystSlotCount];
        for (int i = 0; i < catalystSlotCount; i++) {
            ItemStack st = inventory.getStackInSlot(catalystSlotStart + i);
            if (st.isEmpty()) {
                rem[i] = 0;
            } else if (st.isDamageableItem()) {
                rem[i] = Math.max(0, st.getMaxDamage() - st.getDamageValue());
            } else {
                rem[i] = Integer.MAX_VALUE;
            }
        }
        return rem;
    }

    private int reserveRecipeCopies(
            R recipe,
            int maxCopies,
            MultiblockInputPool.ItemPool.VirtualReservation itemRes,
            MultiblockInputPool.FluidPool.VirtualReservation fluidRes,
            int[] catalystDurability
    ) {
        if (maxCopies <= 0 || !recipe.matchesTier(structuralTier)) {
            return 0;
        }
        int cap = maxCopies;
        int catIdx = -1;
        int durCost = 0;
        if (recipe.catalyst().isPresent()) {
            CatalystRequirement req = recipe.catalyst().get();
            for (int i = 0; i < catalystSlotCount; i++) {
                ItemStack st = inventory.getStackInSlot(catalystSlotStart + i);
                if (req.matches(st)) {
                    if (req.consumeDurability() && req.durabilityCost() > 0 && st.isDamageableItem()) {
                        int maxByDur = catalystDurability[i] / req.durabilityCost();
                        if (maxByDur <= 0) {
                            continue;
                        }
                        catIdx = i;
                        durCost = req.durabilityCost();
                        cap = Math.min(cap, maxByDur);
                    } else {
                        catIdx = i;
                    }
                    break;
                }
            }
            if (catIdx < 0) {
                return 0;
            }
        }
        cap = fluidRes.maxSupported(recipe.fluidInputs(), cap);
        if (cap <= 0) {
            return 0;
        }
        int taken = itemRes.reserveMax(recipe.inputs(), cap);
        if (taken <= 0) {
            return 0;
        }
        fluidRes.commit(recipe.fluidInputs(), taken);
        if (catIdx >= 0 && durCost > 0 && catalystDurability[catIdx] < Integer.MAX_VALUE) {
            catalystDurability[catIdx] = Math.max(0, catalystDurability[catIdx] - taken * durCost);
        }
        return taken;
    }

    private PlanEntry<R> createPlanEntry(RecipeHolder<R> holder, int count) {
        R recipe = holder.value();
        int baseDuration = Math.max(1, Math.round(
                recipe.durationTicks() * structuralTier.durationMultiplierFor(recipe.minTier())
        ));
        int baseEnergy = Math.max(1, Math.round(
                recipe.energyPerTick() * structuralTier.energyMultiplierFor(recipe.minTier())
        ));
        return new PlanEntry<>(holder, count, upgrades.effectiveDuration(baseDuration), baseEnergy);
    }

    @Nullable
    private ParallelPlan<R> buildPlanFromEntries(List<PlanEntry<R>> entries) {
        if (entries.isEmpty()) {
            return null;
        }
        int totalBatch = 0;
        int maxDuration = 1;
        long totalBaseEnergy = 0L;
        for (PlanEntry<R> e : entries) {
            totalBatch += e.count();
            maxDuration = Math.max(maxDuration, e.effectiveDuration());
            totalBaseEnergy += (long) e.baseEnergyPerTick() * e.count();
        }
        long scaled = Math.round((double) totalBaseEnergy * upgrades.energyMultiplier());
        int energyCost = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, scaled));
        return new ParallelPlan<>(List.copyOf(entries), totalBatch, maxDuration, energyCost);
    }

    /**
     * Construit un plan parallèle (jusqu'à {@code maxSlots} crafts cumulés) couvrant à la fois
     * plusieurs exécutions d'une même recette ET d'autres recettes distinctes prêtes dans le pool.
     * Si {@code seedPlan} est fourni, préserve d'abord ses recettes actives avant d'étendre les slots restants.
     */
    @Nullable
    protected ParallelPlan<R> buildParallelPlan(
            Level level,
            MultiblockInputPool.ItemPool itemPool,
            MultiblockInputPool.FluidPool fluidPool,
            int maxSlots,
            @Nullable ParallelPlan<R> seedPlan
    ) {
        if (maxSlots <= 0 || (itemPool.isEmpty() && fluidPool.isEmpty())) {
            return null;
        }
        MultiblockInputPool.ItemPool.VirtualReservation itemRes = itemPool.createVirtualReservation();
        MultiblockInputPool.FluidPool.VirtualReservation fluidRes = fluidPool.createVirtualReservation();
        int[] catalystDur = snapshotCatalystDurabilities();

        List<PlanEntry<R>> entries = new ArrayList<>();
        Set<ResourceLocation> included = new HashSet<>();
        int remainingSlots = maxSlots;

        if (seedPlan != null) {
            for (PlanEntry<R> seed : seedPlan.entries()) {
                if (remainingSlots <= 0) break;
                int taken = reserveRecipeCopies(seed.recipe(), remainingSlots, itemRes, fluidRes, catalystDur);
                if (taken > 0) {
                    entries.add(createPlanEntry(seed.holder(), taken));
                    included.add(seed.holder().id());
                    remainingSlots -= taken;
                }
            }
        }

        if (remainingSlots > 0) {
            for (RecipeHolder<R> holder : getSortedRecipes(level)) {
                if (remainingSlots <= 0) break;
                if (included.contains(holder.id())) continue;
                int taken = reserveRecipeCopies(holder.value(), remainingSlots, itemRes, fluidRes, catalystDur);
                if (taken > 0) {
                    entries.add(createPlanEntry(holder, taken));
                    included.add(holder.id());
                    remainingSlots -= taken;
                }
            }
        }

        return buildPlanFromEntries(entries);
    }

    @Nullable
    private ParallelPlan<R> revalidateActivePlan(
            ParallelPlan<R> current,
            MultiblockInputPool.ItemPool itemPool,
            MultiblockInputPool.FluidPool fluidPool,
            int maxSlots
    ) {
        MultiblockInputPool.ItemPool.VirtualReservation itemRes = itemPool.createVirtualReservation();
        MultiblockInputPool.FluidPool.VirtualReservation fluidRes = fluidPool.createVirtualReservation();
        int[] catalystDur = snapshotCatalystDurabilities();

        List<PlanEntry<R>> kept = new ArrayList<>(current.entries().size());
        int remainingSlots = maxSlots;
        for (PlanEntry<R> entry : current.entries()) {
            if (remainingSlots <= 0) break;
            int cap = Math.min(entry.count(), remainingSlots);
            int taken = reserveRecipeCopies(entry.recipe(), cap, itemRes, fluidRes, catalystDur);
            if (taken > 0) {
                kept.add(createPlanEntry(entry.holder(), taken));
                remainingSlots -= taken;
            }
        }
        return buildPlanFromEntries(kept);
    }

    @Nullable
    private ParallelPlan<R> trimPlanToEnergy(ParallelPlan<R> plan, long availableEnergy) {
        if (plan.energyCost() <= availableEnergy) {
            return plan;
        }
        List<PlanEntry<R>> mutable = new ArrayList<>(plan.entries());
        while (!mutable.isEmpty()) {
            int lastIdx = mutable.size() - 1;
            PlanEntry<R> last = mutable.get(lastIdx);
            if (last.count() > 1) {
                mutable.set(lastIdx, new PlanEntry<>(
                        last.holder(), last.count() - 1, last.effectiveDuration(), last.baseEnergyPerTick()));
            } else {
                mutable.remove(lastIdx);
            }
            ParallelPlan<R> candidate = buildPlanFromEntries(mutable);
            if (candidate != null && candidate.energyCost() <= availableEnergy) {
                return candidate;
            }
        }
        return null;
    }

    @Nullable
    protected R resolveActiveRecipe(Level level) {
        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        MultiblockInputPool.FluidPool fluidPool = buildFluidPool(level);
        ParallelPlan<R> plan = buildParallelPlan(level, itemPool, fluidPool, 1, null);
        return plan != null ? plan.primary().recipe() : null;
    }

    /**
     * Priorise toujours la recette de plus haut grade structurel ({@link StructuralTier}),
     * puis la plus spécifique (catalyseur, nombre d'entrées items/fluides, quantités totales),
     * avec un départage déterministe par identifiant.
     */
    private static <R extends IMultiblockRecipe> int compareRecipePriority(RecipeHolder<R> a, RecipeHolder<R> b) {
        R ra = a.value();
        R rb = b.value();
        int cmp = Integer.compare(rb.minTier().level(), ra.minTier().level());
        if (cmp != 0) return cmp;
        cmp = Boolean.compare(rb.catalyst().isPresent(), ra.catalyst().isPresent());
        if (cmp != 0) return cmp;
        cmp = Integer.compare(rb.inputs().size() + rb.fluidInputs().size(), ra.inputs().size() + ra.fluidInputs().size());
        if (cmp != 0) return cmp;
        int itemsA = ra.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        int itemsB = rb.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        cmp = Integer.compare(itemsB, itemsA);
        if (cmp != 0) return cmp;
        int fluidsA = ra.fluidInputs().stream().mapToInt(FluidStack::getAmount).sum();
        int fluidsB = rb.fluidInputs().stream().mapToInt(FluidStack::getAmount).sum();
        cmp = Integer.compare(fluidsB, fluidsA);
        if (cmp != 0) return cmp;
        return a.id().compareTo(b.id());
    }

    protected int computeParallelBatch(Level level, R recipe) {
        int available = upgrades.maxParallel();
        if (available <= 1) return 1;
        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        available = itemPool.computeMaxItemBatch(recipe.inputs(), available);
        if (available <= 1) return Math.max(1, available);
        MultiblockInputPool.FluidPool fluidPool = buildFluidPool(level);
        available = fluidPool.computeMaxFluidBatch(recipe.fluidInputs(), available);
        if (available <= 1) return Math.max(1, available);
        int catSlot = findMatchingCatalystSlot(recipe);
        if (catSlot >= 0 && recipe.catalyst().isPresent()) {
            CatalystRequirement cat = recipe.catalyst().get();
            if (cat.consumeDurability() && cat.durabilityCost() > 0) {
                ItemStack st = inventory.getStackInSlot(catSlot);
                if (st.isDamageableItem()) {
                    int remainingDurability = st.getMaxDamage() - st.getDamageValue();
                    available = Math.min(available, Math.max(1, remainingDurability / cat.durabilityCost()));
                }
            }
        }
        return Math.max(1, available);
    }

    protected void completeRecipe(Level level, R recipe) {
        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        MultiblockInputPool.FluidPool fluidPool = buildFluidPool(level);
        if (!itemPool.consumeInputs(recipe.inputs())) {
            return;
        }
        fluidPool.drainFluids(recipe.fluidInputs());
        int catSlot = findMatchingCatalystSlot(recipe);
        if (catSlot >= 0 && recipe.catalyst().isPresent()) {
            ItemStack current = inventory.getStackInSlot(catSlot);
            ItemStack after = recipe.catalyst().get().applyAfterCraft(current);
            if (after != current) {
                inventory.setStackInSlot(catSlot, after);
            }
        }
        fillFluidOutputs(outputTanks, recipe.fluidOutputs());
        for (ChanceOutput out : recipe.outputs()) {
            ItemStack rolled = out.roll(level.random);
            if (!rolled.isEmpty()) {
                insertIntoOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, rolled);
            }
        }
    }

    @Override
    public void purgeAllFluids() {
        for (FluidTank tank : inputTanks) {
            tank.setFluid(FluidStack.EMPTY);
        }
        for (FluidTank tank : automationInputTanks) {
            tank.setFluid(FluidStack.EMPTY);
        }
        for (FluidTank tank : outputTanks) {
            tank.setFluid(FluidStack.EMPTY);
        }
        if (level != null) {
            for (BlockPos p : structurePositions) {
                if (level.getBlockEntity(p) instanceof FluidPortBlockEntity fp) {
                    for (FluidTank portTank : fp.getInternalTanks()) {
                        portTank.setFluid(FluidStack.EMPTY);
                    }
                }
            }
        }
        this.recipeDirty = true;
        this.diagnosis = null;
        setChanged();
    }

    @Override
    public void dropContents(Level level, BlockPos pos) {
        dropInventoriesAndUpgrades(level, pos, inventory, automationInputBuffer);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        if (automationInputBuffer.getSlots() > 0) {
            tag.put("AutoInputBuffer", automationInputBuffer.serializeNBT(registries));
        }
        if (inputTanks.size() == 1) {
            tag.put("InputTank", inputTanks.getFirst().writeToNBT(registries, new CompoundTag()));
        } else {
            for (int i = 0; i < inputTanks.size(); i++) {
                tag.put("InputTank" + i, inputTanks.get(i).writeToNBT(registries, new CompoundTag()));
            }
        }
        if (!automationInputTanks.isEmpty()) {
            ListTag autoTankList = new ListTag();
            for (FluidTank tank : automationInputTanks) {
                autoTankList.add(tank.writeToNBT(registries, new CompoundTag()));
            }
            tag.put("AutoInputTanks", autoTankList);
        }
        for (int i = 0; i < outputTanks.size(); i++) {
            tag.put("OutTank" + i, outputTanks.get(i).writeToNBT(registries, new CompoundTag()));
        }
        saveBaseMultiblockData(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            // Rétrocompatibilité mondes existants : préserve la taille courante (ex. 5 -> 8 slots catalyseurs)
            int expectedSlots = inventory.getSlots();
            ItemStackHandler tmp = new ItemStackHandler(expectedSlots);
            tmp.deserializeNBT(registries, tag.getCompound("Inventory"));
            for (int i = 0; i < expectedSlots; i++) {
                inventory.setStackInSlot(i, i < tmp.getSlots() ? tmp.getStackInSlot(i) : ItemStack.EMPTY);
            }
        }
        if (automationInputBuffer.getSlots() > 0) {
            if (tag.contains("AutoInputBuffer")) {
                int expected = automationInputBuffer.getSlots();
                ItemStackHandler tmp = new ItemStackHandler(expected);
                tmp.deserializeNBT(registries, tag.getCompound("AutoInputBuffer"));
                for (int i = 0; i < expected; i++) {
                    automationInputBuffer.setStackInSlot(i, i < tmp.getSlots() ? tmp.getStackInSlot(i) : ItemStack.EMPTY);
                }
            } else {
                for (int i = 0; i < automationInputBuffer.getSlots(); i++) {
                    automationInputBuffer.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        }
        if (inputTanks.size() == 1 && tag.contains("InputTank")) {
            inputTanks.getFirst().readFromNBT(registries, tag.getCompound("InputTank"));
        } else {
            for (int i = 0; i < inputTanks.size(); i++) {
                String key = "InputTank" + i;
                if (tag.contains(key)) {
                    inputTanks.get(i).readFromNBT(registries, tag.getCompound(key));
                }
            }
        }
        if (!automationInputTanks.isEmpty()) {
            if (tag.contains("AutoInputTanks", Tag.TAG_LIST)) {
                ListTag autoTankList = tag.getList("AutoInputTanks", Tag.TAG_COMPOUND);
                for (int i = 0; i < automationInputTanks.size(); i++) {
                    if (i < autoTankList.size()) {
                        automationInputTanks.get(i).readFromNBT(registries, autoTankList.getCompound(i));
                    } else {
                        automationInputTanks.get(i).setFluid(FluidStack.EMPTY);
                    }
                }
            } else {
                for (FluidTank tank : automationInputTanks) {
                    tank.setFluid(FluidStack.EMPTY);
                }
            }
        }
        for (int i = 0; i < outputTanks.size(); i++) {
            String key = "OutTank" + i;
            if (tag.contains(key)) {
                outputTanks.get(i).readFromNBT(registries, tag.getCompound(key));
            }
        }
        loadBaseMultiblockData(tag);
    }
}
