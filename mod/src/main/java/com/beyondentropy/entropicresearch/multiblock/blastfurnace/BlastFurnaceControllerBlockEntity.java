package com.beyondentropy.entropicresearch.multiblock.blastfurnace;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MachineDiagnosis;
import com.beyondentropy.entropicresearch.multiblock.MultiblockInputPool;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.BlastFurnaceRecipe;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Contrôleur du Haut-Fourneau multiblock 3x3x3 (MACH-05..MACH-10, MACH-13, EARLY-08).
 * - Gère la chauffe (20 °C à 1600 °C) via combustible solide et le grade structurel (prêt pour évolutions Phase B).
 * - Tire automatiquement depuis les ItemInputPorts (routage combustible/intrants) et pousse dans les ItemOutputPorts.
 */
public final class BlastFurnaceControllerBlockEntity extends AbstractMultiblockControllerBlockEntity {
    public static final String MULTIBLOCK_ID = "blast_furnace";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int FUEL_SLOT = 2;
    public static final int OUTPUT_SLOT = 3;
    public static final int SLOT_COUNT = 4;
    public static final int AUTO_INPUT_BUFFER_SLOTS = 27;

    public static final int AMBIENT_TEMP = 20;
    public static final int MAX_TEMP = 1600;
    public static final int MAX_TEMP_T3 = 2200;
    public static final int MAX_TEMP_T5 = 2800;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_TEMP = 2;
    public static final int DATA_BURN_TIME = 3;
    public static final int DATA_MAX_BURN_TIME = 4;
    public static final int DATA_FORMED = 5;
    public static final int DATA_STATE = 6;
    public static final int DATA_ELECTRIC_HEATER = 7;
    public static final int DATA_MAX_TEMP = 8;
    public static final int DATA_COUNT = 9;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "FFF",
                    "FFF",
                    "FFF"
            )
            .layer(
                    "FCF",
                    "F F",
                    "FFF"
            )
            .layer(
                    "FFF",
                    "F F",
                    "FFF"
            )
            .whereTiered('F', BlastFurnaceControllerBlockEntity::isValidWallBlock, "Firebrick / Reinforced / Ceramic Casing or Port")
            .where(' ', BlockState::isAir, "Air")
            .build();

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT_SLOT_0 || slot == INPUT_SLOT_1) {
                recipeDirty = true;
            } else if (slot == FUEL_SLOT && !getStackInSlot(FUEL_SLOT).isEmpty()) {
                preheatRequested = true;
            }
            setChanged();
        }
    };

    private final ItemStackHandler automationInputBuffer = new ItemStackHandler(AUTO_INPUT_BUFFER_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            recipeDirty = true;
            setChanged();
        }
    };

    private final IItemHandler automationHandler = new MultiblockInputPool.BufferedAutomationItemHandler(
            inventory,
            INPUT_SLOT_0,
            2,
            automationInputBuffer,
            OUTPUT_SLOT,
            1
    );

    private int temperature = AMBIENT_TEMP;
    private int burnTime = 0;
    private int maxBurnTime = 0;
    private boolean preheatRequested = false;
    private boolean hasElectricHeater = false;

    private record BlastPlanEntry(
            RecipeHolder<BlastFurnaceRecipe> holder,
            int count,
            int effectiveDuration
    ) {
        BlastFurnaceRecipe recipe() {
            return holder.value();
        }
    }

    private record BlastParallelPlan(
            List<BlastPlanEntry> entries,
            int totalBatch,
            int maxDuration,
            int maxMinTemp
    ) {
        BlastPlanEntry primary() {
            return entries.getFirst();
        }

        boolean containsRecipeId(ResourceLocation id) {
            for (BlastPlanEntry e : entries) {
                if (e.holder().id().equals(id)) {
                    return true;
                }
            }
            return false;
        }
    }

    @Nullable
    private RecipeHolder<BlastFurnaceRecipe> cachedRecipe;
    @Nullable
    private BlastParallelPlan activePlan;
    private long sortedRecipesEpoch = -1L;
    private List<RecipeHolder<BlastFurnaceRecipe>> sortedRecipesCache = List.of();

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_TEMP -> temperature;
                case DATA_BURN_TIME -> burnTime;
                case DATA_MAX_BURN_TIME -> maxBurnTime;
                case DATA_FORMED -> formed ? 1 : 0;
                case DATA_STATE -> machineState.ordinal();
                case DATA_ELECTRIC_HEATER -> hasElectricHeater ? 1 : 0;
                case DATA_MAX_TEMP -> getEffectiveMaxTemperature();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_TEMP -> temperature = value;
                case DATA_BURN_TIME -> burnTime = value;
                case DATA_MAX_BURN_TIME -> maxBurnTime = value;
                case DATA_FORMED -> formed = value != 0;
                case DATA_STATE -> machineState = MachineState.byOrdinal(value);
                case DATA_ELECTRIC_HEATER -> hasElectricHeater = value != 0;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public BlastFurnaceControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.BLAST_FURNACE_CONTROLLER.get(), pos, state);
    }

    public static boolean isValidWallBlock(BlockState state) {
        return state.is(ERBlocks.FIREBRICK_CASING.get())
                || state.is(ERBlocks.REINFORCED_ALLOY_CASING.get())
                || state.is(ERBlocks.CERAMIC_COMPOSITE_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get())
                || state.is(ERBlocks.ELECTRIC_HEATER_PORT.get());
    }

    public int getEffectiveMaxTemperature() {
        return switch (structuralTier) {
            case T5_CERAMIC, T7_SUPERCONDUCTING, T9_DRACONIC, T11_TRANSFINITE -> MAX_TEMP_T5;
            case T3_REINFORCED -> MAX_TEMP_T3;
            default -> MAX_TEMP;
        };
    }

    @Override
    public String getMultiblockId() {
        return MULTIBLOCK_ID;
    }

    @Override
    public MultiblockPattern getPattern() {
        return PATTERN;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStackHandler getAutomationInputBuffer() {
        return automationInputBuffer;
    }

    @Nullable
    public IItemHandler getAutomationItemHandler(@Nullable Direction side) {
        return formed ? automationHandler : null;
    }

    public int getTemperature() {
        return temperature;
    }

    public boolean hasElectricHeater() {
        return hasElectricHeater;
    }

    @Override
    public MultiblockPattern.ValidationResult validateStructure(Level level, BlockState state) {
        MultiblockPattern.ValidationResult result = super.validateStructure(level, state);
        this.hasElectricHeater = this.formed && !getElectricHeaterPorts(level).isEmpty();
        return result;
    }

    @Override
    public void appendJadeData(CompoundTag tag) {
        super.appendJadeData(tag);
        tag.putInt("er_temp", temperature);
        tag.putInt("er_max_temp", getEffectiveMaxTemperature());
    }

    @Override
    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }

        tickStructureCheck(level, state);

        if (!formed) {
            hasElectricHeater = false;
            setHeaterPortsState(level, false, 0, 0);
            coolDown();
            resetProgress();
            diagnosis = null;
            updateState(level, pos, state, MachineState.IDLE, false);
            tickClientSync(level);
            return;
        }

        List<ElectricHeaterPortBlockEntity> heaters = getElectricHeaterPorts(level);
        hasElectricHeater = !heaters.isEmpty();

        if (tickBootSequence(level, pos, state)) {
            setHeaterPortsState(level, false, 0, 0);
            return;
        }

        if (isRedstonePaused(level)) {
            setHeaterPortsState(level, false, 0, 0);
            diagnosis = null;
            updateState(level, pos, state, MachineState.PAUSED, false);
            updateRedstonePorts(level);
            tickClientSync(level);
            return;
        }

        if ((level.getGameTime() % 10L) == 0L) {
            pullFromInputPorts(level);
            flushOutputs(level, pos);
        }

        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        int maxPar = upgrades.maxParallel();
        int maxTemp = getEffectiveMaxTemperature();
        BlastParallelPlan pendingPlan = buildBlastPlan(level, itemPool, maxPar, null, false, maxTemp);
        BlastFurnaceRecipe pending = pendingPlan != null ? pendingPlan.primary().recipe() : null;
        if (pending != null && !canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, pending.outputs())) {
            flushOutputs(level, pos);
        }
        boolean hasWork = pending != null && canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, pending.outputs());
        boolean heatedElectrically = false;

        if (burnTime > 0) {
            setHeaterPortsState(level, false, 0, 0);
            burnTime--;
            if (temperature < maxTemp && (level.getGameTime() % 2L) == 0L) {
                int heatStep = structuralTier.level() >= 2 ? 6 : 4;
                temperature = Math.min(maxTemp, temperature + heatStep);
            }
            if (temperature >= Math.min(1200, maxTemp)) {
                preheatRequested = false;
            }
            setChanged();
        } else if (hasWork && !heaters.isEmpty()) {
            // Chauffage électrique à la demande : chauffe jusqu'à la température requise par le plan parallèle
            int targetTemp = Math.min(pendingPlan.maxMinTemp(), maxTemp);
            float tierEnergyMult = structuralTier.energyMultiplierFor(pending.minTier());
            if (temperature < targetTemp) {
                int baseRampFe = Math.max(80, targetTemp / 4);
                int feNeeded = Math.max(1, upgrades.effectiveEnergy(Math.round(baseRampFe * tierEnergyMult)));
                if (totalHeaterEnergy(heaters) >= feNeeded) {
                    consumeFromHeaters(heaters, feNeeded);
                    int heatStep = structuralTier.level() >= 2 ? 12 : 10;
                    temperature = Math.min(targetTemp, temperature + heatStep);
                    heatedElectrically = true;
                    setHeaterPortsState(level, true, targetTemp, feNeeded);
                    setChanged();
                } else {
                    setHeaterPortsState(level, false, targetTemp, 0);
                    if (!tryConsumeFuel()) {
                        coolDown();
                    }
                }
            } else {
                int plannedBatch = (progress == 0 || progress <= Math.max(5, maxProgress / 2))
                        ? pendingPlan.totalBatch()
                        : Math.min(activeBatch, pendingPlan.totalBatch());
                int baseHoldFe = Math.max(40, targetTemp / 10) * Math.max(1, plannedBatch);
                int feNeeded = Math.max(1, upgrades.effectiveEnergy(Math.round(baseHoldFe * tierEnergyMult)));
                if (totalHeaterEnergy(heaters) >= feNeeded) {
                    consumeFromHeaters(heaters, feNeeded);
                    heatedElectrically = true;
                    setHeaterPortsState(level, true, targetTemp, feNeeded);
                    if (temperature > targetTemp && (level.getGameTime() % 10L) == 0L) {
                        temperature = Math.max(targetTemp, temperature - 2);
                    }
                    setChanged();
                } else {
                    setHeaterPortsState(level, false, targetTemp, 0);
                    if (!tryConsumeFuel()) {
                        coolDown();
                    }
                }
            }
        } else {
            // Aucune recette active (ou aucun port électrique) : les ports électriques restent éteints (0 FE/t)
            setHeaterPortsState(level, false, 0, 0);
            boolean shouldPreheat = preheatRequested && temperature < 1200;
            if ((hasWork || shouldPreheat) && tryConsumeFuel()) {
                if (shouldPreheat) {
                    preheatRequested = false;
                }
            } else {
                if (shouldPreheat) {
                    preheatRequested = false;
                }
                coolDown();
            }
        }

        boolean lit = burnTime > 0 || heatedElectrically;
        long epoch = RecipeCacheInvalidator.currentEpoch();
        boolean diagnosisStale = recipeDirty || cachedEpoch != epoch || (level.getGameTime() % 20L) == 0L;

        if (pendingPlan == null) {
            cachedRecipe = null;
            activePlan = null;
            recipeDirty = false;
            cachedEpoch = epoch;
            if (diagnosisStale) {
                diagnosis = itemPool.isEmpty() ? null : diagnoseMissingTier(level, itemPool);
            }
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE, lit);
            tickClientSync(level);
            return;
        }
        diagnosis = null;

        // Plan d'exécution dérivé du plan autoritaire prioritaire (ne laisse jamais une recette
        // inférieure voler les ingrédients d'une recette de plus haut grade encore en montée en chauffe).
        BlastParallelPlan readyFromPending = filterPlanByTemperature(pendingPlan, temperature);
        BlastParallelPlan plan;
        if (progress == 0 || activePlan == null) {
            int cap = (progress > 0 && progress > Math.max(5, maxProgress / 2))
                    ? Math.min(maxPar, Math.max(1, activeBatch))
                    : maxPar;
            plan = readyFromPending != null ? capBlastPlan(readyFromPending, cap) : null;
            recipeDirty = false;
            cachedEpoch = epoch;
            if (plan == null) {
                this.maxProgress = pendingPlan.maxDuration();
                cachedRecipe = pendingPlan.primary().holder();
                updateState(level, pos, state, heatedElectrically ? MachineState.WORKING : MachineState.NO_ENERGY, lit);
                tickClientSync(level);
                return;
            }
            if (progress > 0 && plan.totalBatch() > activeBatch) {
                progress = scaleProgressForExpandedBatch(progress, activeBatch, plan.totalBatch(), plan.maxDuration(), 0);
            }
            activePlan = plan;
            activeBatch = plan.totalBatch();
            maxProgress = plan.maxDuration();
            cachedRecipe = plan.primary().holder();
        } else {
            BlastParallelPlan validated = revalidateBlastPlan(activePlan, itemPool, maxPar, temperature);
            if (validated == null) {
                activePlan = null;
                progress = 0;
                activeBatch = 1;
                plan = readyFromPending;
                recipeDirty = false;
                cachedEpoch = epoch;
                if (plan == null) {
                    this.maxProgress = pendingPlan.maxDuration();
                    cachedRecipe = pendingPlan.primary().holder();
                    updateState(level, pos, state, heatedElectrically ? MachineState.WORKING : MachineState.NO_ENERGY, lit);
                    tickClientSync(level);
                    return;
                }
                activePlan = plan;
                activeBatch = plan.totalBatch();
                maxProgress = plan.maxDuration();
                cachedRecipe = plan.primary().holder();
            } else {
                plan = validated;
                boolean moreReadyNow = readyFromPending != null && readyFromPending.totalBatch() > plan.totalBatch();
                boolean canExpand = (moreReadyNow || recipeDirty || cachedEpoch != epoch || (level.getGameTime() % 5L) == 0L)
                        && plan.totalBatch() < maxPar
                        && progress <= Math.max(5, maxProgress / 2);
                if (canExpand) {
                    BlastParallelPlan expandedAuth = buildBlastPlan(level, itemPool, maxPar, plan, false, maxTemp);
                    BlastParallelPlan expanded = expandedAuth != null
                            ? filterPlanByTemperature(expandedAuth, temperature)
                            : null;
                    recipeDirty = false;
                    cachedEpoch = epoch;
                    if (expanded != null && expanded.totalBatch() > plan.totalBatch()) {
                        int slowestNewDur = 0;
                        for (BlastPlanEntry e : expanded.entries()) {
                            if (!plan.containsRecipeId(e.holder().id())) {
                                slowestNewDur = Math.max(slowestNewDur, e.effectiveDuration());
                            }
                        }
                        progress = scaleProgressForExpandedBatch(
                                progress, plan.totalBatch(), expanded.totalBatch(),
                                expanded.maxDuration(), slowestNewDur);
                        plan = expanded;
                    }
                } else {
                    recipeDirty = false;
                    cachedEpoch = epoch;
                }
                activePlan = plan;
                activeBatch = plan.totalBatch();
                maxProgress = plan.maxDuration();
                cachedRecipe = plan.primary().holder();
            }
        }

        BlastFurnaceRecipe primaryRecipe = plan.primary().recipe();
        if (!canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, primaryRecipe.outputs())) {
            flushOutputs(level, pos);
            if (!canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, primaryRecipe.outputs())) {
                updateState(level, pos, state, MachineState.BLOCKED_OUTPUT, lit);
                tickClientSync(level);
                return;
            }
        }

        if (burnTime > 0 && activeBatch > 1) {
            burnTime = Math.max(0, burnTime - (activeBatch - 1));
        }

        progress++;
        updateState(level, pos, state, MachineState.WORKING, true);
        updateRedstonePorts(level);

        if (progress >= maxProgress) {
            int executed = 0;
            for (BlastPlanEntry entry : plan.entries()) {
                BlastFurnaceRecipe r = entry.recipe();
                for (int i = 0; i < entry.count(); i++) {
                    MultiblockInputPool.ItemPool liveItems = buildItemPool(level);
                    if (!liveItems.matchesInputs(r.inputs())) {
                        break;
                    }
                    if (!canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, r.outputs())) {
                        flushOutputs(level, pos);
                        if (!canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, r.outputs())) {
                            break;
                        }
                    }
                    completeRecipe(level, r);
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

    private void flushOutputs(Level level, BlockPos pos) {
        pushItemsToPorts(level, inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1);
        pushItemsToAdjacentInventories(level, pos, inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1);
    }

    private MultiblockInputPool.ItemPool buildItemPool(Level level) {
        return MultiblockInputPool.ItemPool.collect(
                level,
                inventory, INPUT_SLOT_0, INPUT_SLOT_1 + 1,
                automationInputBuffer,
                portPositions
        );
    }

    private List<RecipeHolder<BlastFurnaceRecipe>> getSortedBlastRecipes(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        if (sortedRecipesEpoch != epoch) {
            sortedRecipesEpoch = epoch;
            sortedRecipesCache = level.getRecipeManager()
                    .getAllRecipesFor(ERRecipes.BLAST_FURNACE_TYPE.get())
                    .stream()
                    .sorted(BlastFurnaceControllerBlockEntity::compareBlastRecipePriority)
                    .toList();
        }
        return sortedRecipesCache;
    }

    private BlastPlanEntry createBlastPlanEntry(RecipeHolder<BlastFurnaceRecipe> holder, int count) {
        BlastFurnaceRecipe r = holder.value();
        int baseDuration = Math.max(1, Math.round(
                r.durationTicks() * structuralTier.durationMultiplierFor(r.minTier())
        ));
        return new BlastPlanEntry(holder, count, upgrades.effectiveDuration(baseDuration));
    }

    @Nullable
    private BlastParallelPlan buildBlastPlanFromEntries(List<BlastPlanEntry> entries) {
        if (entries.isEmpty()) {
            return null;
        }
        int totalBatch = 0;
        int maxDuration = 1;
        int maxMinTemp = 0;
        for (BlastPlanEntry e : entries) {
            totalBatch += e.count();
            maxDuration = Math.max(maxDuration, e.effectiveDuration());
            maxMinTemp = Math.max(maxMinTemp, e.recipe().minTemperature());
        }
        return new BlastParallelPlan(List.copyOf(entries), totalBatch, maxDuration, maxMinTemp);
    }

    @Nullable
    private BlastParallelPlan filterPlanByTemperature(BlastParallelPlan authoritative, int currentTemp) {
        if (currentTemp < authoritative.primary().recipe().minTemperature()) {
            return null;
        }
        List<BlastPlanEntry> ready = new ArrayList<>(authoritative.entries().size());
        for (BlastPlanEntry entry : authoritative.entries()) {
            if (currentTemp >= entry.recipe().minTemperature()) {
                ready.add(entry);
            }
        }
        return buildBlastPlanFromEntries(ready);
    }

    @Nullable
    private BlastParallelPlan capBlastPlan(BlastParallelPlan plan, int maxSlots) {
        if (plan.totalBatch() <= maxSlots) {
            return plan;
        }
        List<BlastPlanEntry> capped = new ArrayList<>(plan.entries().size());
        int rem = maxSlots;
        for (BlastPlanEntry entry : plan.entries()) {
            if (rem <= 0) break;
            int take = Math.min(rem, entry.count());
            capped.add(new BlastPlanEntry(entry.holder(), take, entry.effectiveDuration()));
            rem -= take;
        }
        return buildBlastPlanFromEntries(capped);
    }

    @Nullable
    private BlastParallelPlan buildBlastPlan(
            Level level,
            MultiblockInputPool.ItemPool itemPool,
            int maxSlots,
            @Nullable BlastParallelPlan seedPlan,
            boolean requireTemp,
            int tempLimit
    ) {
        if (maxSlots <= 0 || itemPool.isEmpty()) {
            return null;
        }
        MultiblockInputPool.ItemPool.VirtualReservation itemRes = itemPool.createVirtualReservation();
        List<BlastPlanEntry> entries = new ArrayList<>();
        Set<ResourceLocation> included = new HashSet<>();
        int remainingSlots = maxSlots;

        if (seedPlan != null) {
            for (BlastPlanEntry seed : seedPlan.entries()) {
                if (remainingSlots <= 0) break;
                BlastFurnaceRecipe r = seed.recipe();
                if (!structuralTier.meets(r.minTier())) continue;
                if (requireTemp && tempLimit < r.minTemperature()) continue;
                int taken = itemRes.reserveMax(r.inputs(), remainingSlots);
                if (taken > 0) {
                    entries.add(createBlastPlanEntry(seed.holder(), taken));
                    included.add(seed.holder().id());
                    remainingSlots -= taken;
                }
            }
        }

        if (remainingSlots > 0) {
            for (RecipeHolder<BlastFurnaceRecipe> holder : getSortedBlastRecipes(level)) {
                if (remainingSlots <= 0) break;
                if (included.contains(holder.id())) continue;
                BlastFurnaceRecipe r = holder.value();
                if (!structuralTier.meets(r.minTier())) continue;
                if (requireTemp && tempLimit < r.minTemperature()) continue;
                int taken = itemRes.reserveMax(r.inputs(), remainingSlots);
                if (taken > 0) {
                    entries.add(createBlastPlanEntry(holder, taken));
                    included.add(holder.id());
                    remainingSlots -= taken;
                }
            }
        }
        return buildBlastPlanFromEntries(entries);
    }

    @Nullable
    private BlastParallelPlan revalidateBlastPlan(
            BlastParallelPlan current,
            MultiblockInputPool.ItemPool itemPool,
            int maxSlots,
            int currentTemp
    ) {
        MultiblockInputPool.ItemPool.VirtualReservation itemRes = itemPool.createVirtualReservation();
        List<BlastPlanEntry> kept = new ArrayList<>(current.entries().size());
        int remainingSlots = maxSlots;
        for (BlastPlanEntry entry : current.entries()) {
            if (remainingSlots <= 0) break;
            BlastFurnaceRecipe r = entry.recipe();
            if (!structuralTier.meets(r.minTier()) || currentTemp < r.minTemperature()) continue;
            int taken = itemRes.reserveMax(r.inputs(), Math.min(entry.count(), remainingSlots));
            if (taken > 0) {
                kept.add(createBlastPlanEntry(entry.holder(), taken));
                remainingSlots -= taken;
            }
        }
        return buildBlastPlanFromEntries(kept);
    }

    @Nullable
    private MachineDiagnosis diagnoseMissingTier(Level level, MultiblockInputPool.ItemPool itemPool) {
        return getSortedBlastRecipes(level).stream()
                .filter(h -> itemPool.matchesInputs(h.value().inputs()))
                .map(h -> h.value().minTier())
                .filter(required -> !structuralTier.meets(required))
                .min(Comparator.comparingInt(StructuralTier::level))
                .map(required -> new MachineDiagnosis(List.of(MachineDiagnosis.tier(required))))
                .orElse(null);
    }

    private boolean tryConsumeFuel() {
        ItemStack fuel = inventory.getStackInSlot(FUEL_SLOT);
        if (fuel.isEmpty()) {
            return false;
        }
        int fuelBurnTime = fuel.getBurnTime(RecipeType.SMELTING);
        if (fuelBurnTime <= 0) {
            return false;
        }
        ItemStack remainder = fuel.getCraftingRemainingItem();
        inventory.extractItem(FUEL_SLOT, 1, false);
        if (!remainder.isEmpty() && inventory.getStackInSlot(FUEL_SLOT).isEmpty()) {
            inventory.setStackInSlot(FUEL_SLOT, remainder);
        }
        this.burnTime = fuelBurnTime;
        this.maxBurnTime = fuelBurnTime;
        setChanged();
        return true;
    }

    private void coolDown() {
        if (temperature > AMBIENT_TEMP && level != null && (level.getGameTime() % 10L) == 0L) {
            temperature = Math.max(AMBIENT_TEMP, temperature - 2);
            setChanged();
        }
    }

    private List<ElectricHeaterPortBlockEntity> getElectricHeaterPorts(Level level) {
        List<ElectricHeaterPortBlockEntity> heaters = new ArrayList<>();
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof ElectricHeaterPortBlockEntity heater) {
                heaters.add(heater);
            }
        }
        return heaters;
    }

    private static long totalHeaterEnergy(List<ElectricHeaterPortBlockEntity> heaters) {
        long sum = 0L;
        for (ElectricHeaterPortBlockEntity h : heaters) {
            sum += h.getEnergyStored();
        }
        return sum;
    }

    private static void consumeFromHeaters(List<ElectricHeaterPortBlockEntity> heaters, int totalAmount) {
        int remaining = totalAmount;
        for (ElectricHeaterPortBlockEntity h : heaters) {
            if (remaining <= 0) {
                break;
            }
            remaining -= h.consumeEnergy(remaining);
        }
    }

    private void setHeaterPortsState(Level level, boolean active, int targetTemp, int fePerTick) {
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof ElectricHeaterPortBlockEntity heater) {
                heater.setHeatingStatus(level, active, targetTemp, fePerTick);
            }
        }
    }

    private void pullFromInputPorts(Level level) {
        if (hasElectricHeater) {
            return;
        }
        for (BlockPos portPos : portPositions) {
            if (!level.isLoaded(portPos)
                    || !(level.getBlockEntity(portPos) instanceof MultiblockPortBlockEntity port)
                    || port.getMode() != MultiblockPortBlockEntity.PortMode.ITEM_INPUT) {
                continue;
            }
            ItemStackHandler portInv = port.getInternalInventory();
            for (int slot = 0; slot < portInv.getSlots(); slot++) {
                ItemStack stack = portInv.getStackInSlot(slot);
                if (stack.isEmpty()) continue;

                int burn = stack.getBurnTime(RecipeType.SMELTING);
                if (burn <= 0) continue;

                ItemStack currentFuel = inventory.getStackInSlot(FUEL_SLOT);
                if (currentFuel.isEmpty()
                        || (ItemStack.isSameItemSameComponents(currentFuel, stack) && currentFuel.getCount() < 16)) {
                    int space = Math.min(stack.getCount(), 16 - currentFuel.getCount());
                    ItemStack toFuel = stack.copyWithCount(space);
                    ItemStack remFuel = inventory.insertItem(FUEL_SLOT, toFuel, false);
                    int inserted = space - remFuel.getCount();
                    if (inserted > 0) {
                        ItemStack left = stack.copy();
                        left.shrink(inserted);
                        portInv.setStackInSlot(slot, left);
                    }
                }
            }
        }
    }

    @Nullable
    private BlastFurnaceRecipe resolveActiveRecipe(Level level) {
        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        BlastParallelPlan plan = buildBlastPlan(level, itemPool, 1, null, false, getEffectiveMaxTemperature());
        return plan != null ? plan.primary().recipe() : null;
    }

    /**
     * Priorise toujours la recette de Haut-Fourneau de plus haut grade structurel
     * (ex. Acier direct T3 avant Fonte T1 quand les 2 correspondent), puis la plus spécifique
     * (nombre d'entrées, quantités totales, température minimale) et enfin l'ID.
     */
    private static int compareBlastRecipePriority(RecipeHolder<BlastFurnaceRecipe> a, RecipeHolder<BlastFurnaceRecipe> b) {
        BlastFurnaceRecipe ra = a.value();
        BlastFurnaceRecipe rb = b.value();
        int cmp = Integer.compare(rb.minTier().level(), ra.minTier().level());
        if (cmp != 0) return cmp;
        cmp = Integer.compare(rb.inputs().size(), ra.inputs().size());
        if (cmp != 0) return cmp;
        int itemsA = ra.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        int itemsB = rb.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        cmp = Integer.compare(itemsB, itemsA);
        if (cmp != 0) return cmp;
        cmp = Integer.compare(rb.minTemperature(), ra.minTemperature());
        if (cmp != 0) return cmp;
        return a.id().compareTo(b.id());
    }

    private void completeRecipe(Level level, BlastFurnaceRecipe recipe) {
        MultiblockInputPool.ItemPool itemPool = buildItemPool(level);
        if (!itemPool.consumeInputs(recipe.inputs())) {
            return;
        }
        for (ChanceOutput out : recipe.outputs()) {
            ItemStack rolled = out.roll(level.random);
            if (!rolled.isEmpty()) {
                insertIntoOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, rolled);
            }
        }
    }

    @Override
    public void dropContents(Level level, BlockPos pos) {
        dropInventoriesAndUpgrades(level, pos, inventory, automationInputBuffer);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("AutoInputBuffer", automationInputBuffer.serializeNBT(registries));
        tag.putInt("Temperature", temperature);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        saveBaseMultiblockData(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            ItemStackHandler tmp = new ItemStackHandler(SLOT_COUNT);
            tmp.deserializeNBT(registries, tag.getCompound("Inventory"));
            for (int i = 0; i < SLOT_COUNT; i++) {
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
        this.temperature = Math.max(AMBIENT_TEMP, tag.getInt("Temperature"));
        this.burnTime = tag.getInt("BurnTime");
        this.maxBurnTime = tag.getInt("MaxBurnTime");
        loadBaseMultiblockData(tag);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.blast_furnace_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BlastFurnaceMenu(containerId, playerInventory, this, containerData);
    }
}
