package com.beyondentropy.entropicresearch.multiblock.blastfurnace;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MachineDiagnosis;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.BlastFurnaceRecipe;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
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

    private int temperature = AMBIENT_TEMP;
    private int burnTime = 0;
    private int maxBurnTime = 0;
    private boolean preheatRequested = false;
    private boolean hasElectricHeater = false;

    @Nullable
    private RecipeHolder<BlastFurnaceRecipe> cachedRecipe;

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
            pushItemsToPorts(level, inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1);
        }

        BlastFurnaceRecipe pending = resolveActiveRecipe(level);
        boolean hasWork = pending != null && canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, pending.outputs());
        int maxTemp = getEffectiveMaxTemperature();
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
            // Chauffage électrique à la demande : chauffe exactement à la température requise par la recette active
            int targetTemp = Math.min(pending.minTemperature(), maxTemp);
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
                int availableBatch = computeParallelBatch(pending);
                int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
                int baseHoldFe = Math.max(40, targetTemp / 10) * batch;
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
        BlastFurnaceRecipe recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE, lit);
            tickClientSync(level);
            return;
        }

        int baseDuration = Math.max(1, Math.round(
                recipe.durationTicks() * structuralTier.durationMultiplierFor(recipe.minTier())
        ));
        this.maxProgress = upgrades.effectiveDuration(baseDuration);

        if (!canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, recipe.outputs())) {
            updateState(level, pos, state, MachineState.BLOCKED_OUTPUT, lit);
            tickClientSync(level);
            return;
        }

        if (temperature < recipe.minTemperature()) {
            updateState(level, pos, state, heatedElectrically ? MachineState.WORKING : MachineState.NO_ENERGY, lit);
            tickClientSync(level);
            return;
        }

        int availableBatch = computeParallelBatch(recipe);
        int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
        activeBatch = batch;
        if (burnTime > 0 && batch > 1) {
            burnTime = Math.max(0, burnTime - (batch - 1));
        }

        progress++;
        updateState(level, pos, state, MachineState.WORKING, true);
        updateRedstonePorts(level);

        if (progress >= maxProgress) {
            int maxExec = Math.max(1, activeBatch);
            int executed = 0;
            for (int i = 0; i < maxExec; i++) {
                MachineRecipeInput in = new MachineRecipeInput(List.of(
                        inventory.getStackInSlot(INPUT_SLOT_0),
                        inventory.getStackInSlot(INPUT_SLOT_1)
                ));
                if (!recipe.matches(in, level)
                        || !canAcceptAllOutputs(inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1, recipe.outputs())) {
                    break;
                }
                completeRecipe(level, recipe);
                executed++;
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            pushItemsToPorts(level, inventory, OUTPUT_SLOT, OUTPUT_SLOT + 1);
            if (executed > 0) {
                triggerCompletionBurst(level);
            }
        }

        tickClientSync(level);
        setChanged();
    }

    private int computeParallelBatch(BlastFurnaceRecipe recipe) {
        int available = upgrades.maxParallel();
        if (available <= 1) return 1;
        for (IngredientWithCount req : recipe.inputs()) {
            int total = 0;
            for (int slot = INPUT_SLOT_0; slot <= INPUT_SLOT_1; slot++) {
                ItemStack st = inventory.getStackInSlot(slot);
                if (!st.isEmpty() && req.ingredient().test(st)) {
                    total += st.getCount();
                }
            }
            available = Math.min(available, total / Math.max(1, req.count()));
        }
        return Math.max(1, available);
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
        for (BlockPos structurePos : structurePositions) {
            if (!(level.getBlockEntity(structurePos) instanceof MultiblockPortBlockEntity port)
                    || port.getMode() != MultiblockPortBlockEntity.PortMode.ITEM_INPUT) {
                continue;
            }
            ItemStackHandler portInv = port.getInternalInventory();
            for (int slot = 0; slot < portInv.getSlots(); slot++) {
                ItemStack stack = portInv.getStackInSlot(slot);
                if (stack.isEmpty()) continue;

                int burn = hasElectricHeater ? 0 : stack.getBurnTime(RecipeType.SMELTING);
                ItemStack currentFuel = inventory.getStackInSlot(FUEL_SLOT);
                if (burn > 0 && (currentFuel.isEmpty()
                        || (ItemStack.isSameItemSameComponents(currentFuel, stack) && currentFuel.getCount() < 16))) {
                    int space = Math.min(stack.getCount(), 16 - currentFuel.getCount());
                    ItemStack toFuel = stack.copyWithCount(space);
                    ItemStack remFuel = inventory.insertItem(FUEL_SLOT, toFuel, false);
                    int inserted = space - remFuel.getCount();
                    if (inserted > 0) {
                        ItemStack left = stack.copy();
                        left.shrink(inserted);
                        portInv.setStackInSlot(slot, left);
                        continue;
                    }
                }
                ItemStack rem = tryInsertIntoRange(inventory, INPUT_SLOT_0, INPUT_SLOT_1 + 1, stack.copy());
                if (rem.getCount() != stack.getCount()) {
                    portInv.setStackInSlot(slot, rem);
                    recipeDirty = true;
                }
            }
        }
    }

    @Nullable
    private BlastFurnaceRecipe resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput input = new MachineRecipeInput(List.of(
                inventory.getStackInSlot(INPUT_SLOT_0),
                inventory.getStackInSlot(INPUT_SLOT_1)
        ));
        boolean diagnosisStale = recipeDirty || cachedEpoch != epoch || level.getGameTime() % 20L == 0L;
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            BlastFurnaceRecipe candidate = cachedRecipe.value();
            if (structuralTier.meets(candidate.minTier()) && candidate.matches(input, level)) {
                diagnosis = null;
                return candidate;
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        RecipeHolder<BlastFurnaceRecipe> previous = cachedRecipe;
        Optional<RecipeHolder<BlastFurnaceRecipe>> found = level.getRecipeManager()
                .getRecipesFor(ERRecipes.BLAST_FURNACE_TYPE.get(), input, level)
                .stream()
                .filter(h -> structuralTier.meets(h.value().minTier()))
                .min(BlastFurnaceControllerBlockEntity::compareBlastRecipePriority);
        cachedRecipe = found.orElse(null);
        if (previous != null && (cachedRecipe == null || !previous.id().equals(cachedRecipe.id()))) {
            progress = 0;
            activeBatch = 1;
        }
        if (cachedRecipe != null) {
            diagnosis = null;
        } else if (diagnosisStale) {
            diagnosis = level.getRecipeManager()
                    .getRecipesFor(ERRecipes.BLAST_FURNACE_TYPE.get(), input, level)
                    .stream()
                    .map(h -> h.value().minTier())
                    .filter(required -> !structuralTier.meets(required))
                    .min(Comparator.comparingInt(StructuralTier::level))
                    .map(required -> new MachineDiagnosis(List.of(MachineDiagnosis.tier(required))))
                    .orElse(null);
        }
        return cachedRecipe != null ? cachedRecipe.value() : null;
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
        MachineRecipeInput input = new MachineRecipeInput(List.of(
                inventory.getStackInSlot(INPUT_SLOT_0),
                inventory.getStackInSlot(INPUT_SLOT_1)
        ));
        int[] matchedSlots = recipe.matchSlots(input);
        if (matchedSlots != null) {
            List<IngredientWithCount> inputs = recipe.inputs();
            for (int i = 0; i < inputs.size(); i++) {
                inventory.extractItem(matchedSlots[i], inputs.get(i).count(), false);
            }
        } else {
            boolean[] used = new boolean[2];
            for (IngredientWithCount req : recipe.inputs()) {
                for (int slot = 0; slot < 2; slot++) {
                    if (!used[slot] && req.test(inventory.getStackInSlot(slot))) {
                        inventory.extractItem(slot, req.count(), false);
                        used[slot] = true;
                        break;
                    }
                }
            }
        }
        for (ChanceOutput out : recipe.outputs()) {
            ItemStack rolled = out.roll(level.random);
            if (!rolled.isEmpty()) {
                inventory.insertItem(OUTPUT_SLOT, rolled, false);
            }
        }
    }

    @Override
    public void dropContents(Level level, BlockPos pos) {
        dropInventoriesAndUpgrades(level, pos, inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("Temperature", temperature);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        saveBaseMultiblockData(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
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
