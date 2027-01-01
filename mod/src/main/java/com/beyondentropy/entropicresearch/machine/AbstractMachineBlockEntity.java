package com.beyondentropy.entropicresearch.machine;

import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.recipe.AbstractProcessingRecipe;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Socle serveur réutilisable pour les machines mono-bloc d'Entropic Research (CORE-04..CORE-10, MACH-01).
 * - Simulation strictement côté serveur
 * - Cache de recette invalidé sur changement d'entrée
 * - Consommation atomique et blocage propre si sorties pleines ou énergie insuffisante
 */
public abstract class AbstractMachineBlockEntity<R extends AbstractProcessingRecipe>
        extends BlockEntity implements MenuProvider, IUpgradeableMachine, IAutoOutputMachine {

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_ENERGY_LO = 2;
    public static final int DATA_ENERGY_HI = 3;
    public static final int DATA_MAX_ENERGY_LO = 4;
    public static final int DATA_MAX_ENERGY_HI = 5;
    public static final int DATA_STATE = 6;
    public static final int DATA_AUTO_OUTPUT = 7;
    public static final int DATA_COUNT = 8;

    protected final int inputSlotCount;
    protected final int outputSlotCount;
    protected final ItemStackHandler inventory;
    protected final IItemHandler automationItemHandler;
    protected final MachineEnergyStorage energyStorage;
    protected final MachineUpgradeContainer upgrades = new MachineUpgradeContainer();
    protected final AutoOutputConfig autoOutput = AutoOutputConfig.readyNoSides();

    protected int progress = 0;
    protected int maxProgress = 0;
    protected int activeBatch = 1;
    protected MachineState machineState = MachineState.IDLE;

    private boolean recipeDirty = true;
    private long cachedRecipeEpoch = -1L;
    @Nullable
    private RecipeHolder<R> cachedRecipe;
    private int idleSleepTicks = 0;
    private int outputPushCooldown = 0;

    protected final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_ENERGY_LO -> energyStorage.getEnergyStored() & 0xFFFF;
                case DATA_ENERGY_HI -> (energyStorage.getEnergyStored() >>> 16) & 0xFFFF;
                case DATA_MAX_ENERGY_LO -> energyStorage.getMaxEnergyStored() & 0xFFFF;
                case DATA_MAX_ENERGY_HI -> (energyStorage.getMaxEnergyStored() >>> 16) & 0xFFFF;
                case DATA_STATE -> machineState.ordinal();
                case DATA_AUTO_OUTPUT -> autoOutput.pack();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_ENERGY_LO -> {
                    int hi = energyStorage.getEnergyStored() & 0xFFFF0000;
                    energyStorage.setEnergy(hi | (value & 0xFFFF));
                }
                case DATA_ENERGY_HI -> {
                    int lo = energyStorage.getEnergyStored() & 0xFFFF;
                    energyStorage.setEnergy(((value & 0xFFFF) << 16) | lo);
                }
                case DATA_STATE -> machineState = MachineState.byOrdinal(value);
                case DATA_AUTO_OUTPUT -> autoOutput.unpack(value);
                default -> {
                    // Max energy is constant on client sync
                }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    protected AbstractMachineBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int inputSlotCount,
            int outputSlotCount,
            int energyCapacity,
            int maxEnergyReceive
    ) {
        super(type, pos, state);
        this.inputSlotCount = inputSlotCount;
        this.outputSlotCount = outputSlotCount;
        this.inventory = new ItemStackHandler(inputSlotCount + outputSlotCount) {
            @Override
            protected void onContentsChanged(int slot) {
                if (slot < inputSlotCount) {
                    recipeDirty = true;
                } else {
                    outputPushCooldown = 0;
                }
                idleSleepTicks = 0;
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot >= 0 && slot < inputSlotCount;
            }
        };
        this.automationItemHandler = new SidedItemHandler(this.inventory, inputSlotCount);
        this.energyStorage = new MachineEnergyStorage(energyCapacity, maxEnergyReceive, 0, () -> {
            idleSleepTicks = 0;
            setChanged();
        });
    }

    protected abstract RecipeType<R> getRecipeType();

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IItemHandler getAutomationItemHandler(@Nullable Direction side) {
        return automationItemHandler;
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return energyStorage;
    }

    public ContainerData getContainerData() {
        return containerData;
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public MachineState getMachineState() {
        return machineState;
    }

    @Override
    public MachineUpgradeContainer getUpgrades() {
        return upgrades;
    }

    @Override
    public void onUpgradesChanged() {
        this.recipeDirty = true;
        this.idleSleepTicks = 0;
        setChanged();
    }

    @Override
    public AutoOutputConfig getAutoOutputConfig() {
        return autoOutput;
    }

    @Override
    public AutoOutputConfig.OutputKind getAutoOutputKind() {
        return AutoOutputConfig.OutputKind.ITEMS;
    }

    @Override
    public void onAutoOutputConfigChanged() {
        this.outputPushCooldown = 0;
        this.idleSleepTicks = 0;
        setChanged();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }

        if (outputPushCooldown > 0) {
            outputPushCooldown--;
        } else if (autoOutput.hasActiveOutputs()) {
            boolean pushed = autoOutput.pushItems(
                    level, pos, IAutoOutputMachine.facingOf(state), inventory, inputSlotCount, outputSlotCount);
            outputPushCooldown = pushed ? 0 : 4;
        }

        if (level.hasNeighborSignal(pos)) {
            idleSleepTicks = 0;
            updateMachineState(level, pos, state, MachineState.PAUSED);
            return;
        }

        if (idleSleepTicks > 0 && !recipeDirty) {
            idleSleepTicks--;
            return;
        }

        R recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateMachineState(level, pos, state, MachineState.IDLE);
            idleSleepTicks = 10;
            return;
        }

        int availableBatch = computeParallelBatch(recipe);
        if (availableBatch <= 0) {
            updateMachineState(level, pos, state, MachineState.BLOCKED_OUTPUT);
            idleSleepTicks = 10;
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(recipe.durationTicks());
        int batch = (this.progress == 0) ? availableBatch : Math.min(this.activeBatch, availableBatch);
        int energyCost = upgrades.effectiveEnergy(recipe.energyPerTick(), batch);
        if (!energyStorage.hasEnergy(energyCost)) {
            if (this.progress == 0 && batch > 1) {
                int affordable = findAffordableBatch(recipe.energyPerTick(), batch);
                if (affordable > 0) {
                    batch = affordable;
                    energyCost = upgrades.effectiveEnergy(recipe.energyPerTick(), batch);
                } else {
                    updateMachineState(level, pos, state, MachineState.NO_ENERGY);
                    idleSleepTicks = 10;
                    return;
                }
            } else {
                updateMachineState(level, pos, state, MachineState.NO_ENERGY);
                idleSleepTicks = 10;
                return;
            }
        }

        this.activeBatch = batch;
        energyStorage.consumeInternal(energyCost);
        this.progress++;
        updateMachineState(level, pos, state, MachineState.WORKING);

        if (this.progress >= this.maxProgress) {
            int maxExec = Math.max(1, this.activeBatch);
            for (int i = 0; i < maxExec; i++) {
                if (!recipe.matches(buildRecipeInput(), level) || !canInsertAllOutputs(recipe.outputs())) {
                    break;
                }
                completeRecipe(level, recipe);
            }
            this.progress = 0;
            this.activeBatch = 1;
            this.recipeDirty = true;
            if (autoOutput.hasActiveOutputs()) {
                boolean pushed = autoOutput.pushItems(
                        level, pos, IAutoOutputMachine.facingOf(state), inventory, inputSlotCount, outputSlotCount);
                outputPushCooldown = pushed ? 0 : 4;
            }
        }

        setChanged();
    }

    private int findAffordableBatch(int baseEnergyPerTick, int maxBatch) {
        for (int b = maxBatch; b >= 1; b--) {
            if (energyStorage.hasEnergy(upgrades.effectiveEnergy(baseEnergyPerTick, b))) {
                return b;
            }
        }
        return 0;
    }

    private int computeParallelBatch(R recipe) {
        int maxPar = upgrades.maxParallel();
        int maxByInputs = computeMaxInputBatch(recipe, maxPar);
        if (maxByInputs <= 0) {
            return 0;
        }
        return computeMaxOutputBatch(recipe.outputs(), maxByInputs);
    }

    /**
     * Simule la consommation cumulée des entrées sur une copie des slots d'entrée afin d'éviter
     * toute sur-estimation quand deux ingrédients se chevauchent ou partagent un slot.
     */
    private int computeMaxInputBatch(R recipe, int maxBatch) {
        if (maxBatch <= 0) {
            return 0;
        }
        List<ItemStack> simInputs = new ArrayList<>(inputSlotCount);
        for (int i = 0; i < inputSlotCount; i++) {
            simInputs.add(inventory.getStackInSlot(i).copy());
        }
        int batches = 0;
        List<IngredientWithCount> reqs = recipe.inputs();
        for (int b = 0; b < maxBatch; b++) {
            int[] matchedSlots = recipe.matchSlots(new MachineRecipeInput(simInputs));
            if (matchedSlots == null) {
                break;
            }
            for (int i = 0; i < reqs.size(); i++) {
                int slot = matchedSlots[i];
                ItemStack st = simInputs.get(slot);
                st.shrink(reqs.get(i).count());
                if (st.isEmpty()) {
                    simInputs.set(slot, ItemStack.EMPTY);
                }
            }
            batches++;
        }
        return batches;
    }

    /**
     * Simule l'insertion cumulée des sorties (y compris les sorties secondaires aléatoires au pire cas)
     * sur une copie de l'inventaire de sortie afin de ne jamais facturer en FE un lot qui ne tiendra pas.
     */
    private int computeMaxOutputBatch(List<ChanceOutput> outputs, int maxBatch) {
        if (maxBatch <= 0) {
            return 0;
        }
        List<ItemStack> simulated = new ArrayList<>(outputSlotCount);
        for (int i = 0; i < outputSlotCount; i++) {
            simulated.add(inventory.getStackInSlot(inputSlotCount + i).copy());
        }
        int batches = 0;
        for (int b = 0; b < maxBatch; b++) {
            boolean fits = true;
            for (ChanceOutput chanceOutput : outputs) {
                ItemStack toInsert = chanceOutput.stack().copy();
                if (toInsert.isEmpty()) {
                    continue;
                }
                if (!simulateInsert(simulated, toInsert)) {
                    fits = false;
                    break;
                }
            }
            if (!fits) {
                break;
            }
            batches++;
        }
        return batches;
    }

    @Nullable
    private R resolveActiveRecipe(Level level) {
        long currentEpoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput input = buildRecipeInput();
        if (!recipeDirty && cachedRecipeEpoch == currentEpoch && cachedRecipe != null) {
            if (cachedRecipe.value().matches(input, level)) {
                return cachedRecipe.value();
            }
        }
        recipeDirty = false;
        cachedRecipeEpoch = currentEpoch;
        RecipeHolder<R> previous = cachedRecipe;
        Optional<RecipeHolder<R>> found = level.getRecipeManager()
                .getRecipesFor(getRecipeType(), input, level)
                .stream()
                .min(AbstractMachineBlockEntity::compareRecipeSpecificity);
        cachedRecipe = found.orElse(null);
        if (previous != null && (cachedRecipe == null || !previous.id().equals(cachedRecipe.id()))) {
            progress = 0;
            activeBatch = 1;
        }
        return cachedRecipe != null ? cachedRecipe.value() : null;
    }

    /**
     * Priorise la recette la plus spécifique (plus grand nombre de slots d'entrée requis,
     * puis somme totale des quantités d'entrée, puis départage déterministe par ID).
     */
    public static <R extends AbstractProcessingRecipe> int compareRecipeSpecificity(
            RecipeHolder<R> a,
            RecipeHolder<R> b
    ) {
        R ra = a.value();
        R rb = b.value();
        int cmp = Integer.compare(rb.inputs().size(), ra.inputs().size());
        if (cmp != 0) return cmp;
        int itemsA = ra.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        int itemsB = rb.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        cmp = Integer.compare(itemsB, itemsA);
        if (cmp != 0) return cmp;
        return a.id().compareTo(b.id());
    }

    private MachineRecipeInput buildRecipeInput() {
        List<ItemStack> stacks = new ArrayList<>(inputSlotCount);
        for (int i = 0; i < inputSlotCount; i++) {
            stacks.add(inventory.getStackInSlot(i));
        }
        return new MachineRecipeInput(stacks);
    }

    private boolean canInsertAllOutputs(List<ChanceOutput> outputs) {
        // Simulation atomique sur une copie des slots de sortie pour gérer plusieurs sorties sans fuite ni duplication.
        List<ItemStack> simulated = new ArrayList<>(outputSlotCount);
        for (int i = 0; i < outputSlotCount; i++) {
            simulated.add(inventory.getStackInSlot(inputSlotCount + i).copy());
        }

        for (ChanceOutput chanceOutput : outputs) {
            ItemStack toInsert = chanceOutput.stack().copy();
            if (toInsert.isEmpty()) {
                continue;
            }
            if (!simulateInsert(simulated, toInsert)) {
                return false;
            }
        }
        return true;
    }

    private boolean simulateInsert(List<ItemStack> slots, ItemStack stack) {
        int remaining = stack.getCount();
        int maxStackSize = stack.getMaxStackSize();

        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            ItemStack existing = slots.get(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
                int space = Math.min(inventory.getSlotLimit(inputSlotCount + i), maxStackSize) - existing.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining);
                    existing.grow(moved);
                    remaining -= moved;
                }
            }
        }

        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            if (slots.get(i).isEmpty()) {
                int moved = Math.min(Math.min(inventory.getSlotLimit(inputSlotCount + i), maxStackSize), remaining);
                ItemStack placed = stack.copy();
                placed.setCount(moved);
                slots.set(i, placed);
                remaining -= moved;
            }
        }

        return remaining == 0;
    }

    private void completeRecipe(Level level, R recipe) {
        // 1. Consommer exactement les entrées requises (appariement exact indépendant de l'ordre)
        int[] matchedSlots = recipe.matchSlots(buildRecipeInput());
        if (matchedSlots != null) {
            List<IngredientWithCount> inputs = recipe.inputs();
            for (int i = 0; i < inputs.size(); i++) {
                inventory.extractItem(matchedSlots[i], inputs.get(i).count(), false);
            }
        } else {
            boolean[] consumedSlots = new boolean[inputSlotCount];
            for (IngredientWithCount required : recipe.inputs()) {
                for (int slot = 0; slot < inputSlotCount; slot++) {
                    if (!consumedSlots[slot] && required.test(inventory.getStackInSlot(slot))) {
                        inventory.extractItem(slot, required.count(), false);
                        consumedSlots[slot] = true;
                        break;
                    }
                }
            }
        }

        // 2. Insérer les sorties tirées (garanties d'avoir la place grâce à canInsertAllOutputs)
        for (ChanceOutput chanceOutput : recipe.outputs()) {
            ItemStack rolled = chanceOutput.roll(level.random);
            if (rolled.isEmpty()) {
                continue;
            }
            insertIntoOutputSlots(rolled);
        }
    }

    private void insertIntoOutputSlots(ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < outputSlotCount && !remaining.isEmpty(); i++) {
            int slot = inputSlotCount + i;
            ItemStack existing = inventory.getStackInSlot(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)) {
                int space = Math.min(inventory.getSlotLimit(slot), remaining.getMaxStackSize()) - existing.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining.getCount());
                    existing.grow(moved);
                    inventory.setStackInSlot(slot, existing);
                    remaining.shrink(moved);
                }
            }
        }
        for (int i = 0; i < outputSlotCount && !remaining.isEmpty(); i++) {
            int slot = inputSlotCount + i;
            if (inventory.getStackInSlot(slot).isEmpty()) {
                int moved = Math.min(Math.min(inventory.getSlotLimit(slot), remaining.getMaxStackSize()), remaining.getCount());
                ItemStack placed = remaining.copy();
                placed.setCount(moved);
                inventory.setStackInSlot(slot, placed);
                remaining.shrink(moved);
            }
        }
    }

    private void resetProgress() {
        if (this.progress != 0 || this.maxProgress != 0 || this.activeBatch != 1) {
            this.progress = 0;
            this.maxProgress = 0;
            this.activeBatch = 1;
            setChanged();
        }
    }

    private void updateMachineState(Level level, BlockPos pos, BlockState state, MachineState newState) {
        boolean shouldWork = newState == MachineState.WORKING;
        if (this.machineState != newState) {
            this.machineState = newState;
            setChanged();
        }
        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != shouldWork) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, shouldWork), Block.UPDATE_CLIENTS);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        List<ItemStack> upgDrops = upgrades.toItemStacks();
        SimpleContainer container = new SimpleContainer(inventory.getSlots() + upgDrops.size());
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                container.setItem(i, stack.copy());
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
        for (int i = 0; i < upgDrops.size(); i++) {
            container.setItem(inventory.getSlots() + i, upgDrops.get(i));
        }
        upgrades.clear();
        Containers.dropContents(level, pos, container);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("ActiveBatch", activeBatch);
        tag.putInt("Energy", energyStorage.getEnergyStored());
        tag.putInt("MachineState", machineState.ordinal());
        upgrades.save(tag);
        autoOutput.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.progress = tag.getInt("Progress");
        this.maxProgress = tag.getInt("MaxProgress");
        this.activeBatch = Math.max(1, tag.getInt("ActiveBatch"));
        this.energyStorage.setEnergy(tag.getInt("Energy"));
        this.machineState = MachineState.byOrdinal(tag.getInt("MachineState"));
        this.upgrades.load(tag);
        this.autoOutput.load(tag);
        this.recipeDirty = true;
    }
}
