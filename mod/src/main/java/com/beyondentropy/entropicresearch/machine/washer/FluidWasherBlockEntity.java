package com.beyondentropy.entropicresearch.machine.washer;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMachine;
import com.beyondentropy.entropicresearch.machine.MachineEnergyStorage;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.SidedItemHandler;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.FluidWashingRecipe;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Laveur à fluides T1 (MACH-02) : 1 entrée item + 1 réservoir fluide (8000 mB) -> 2 sorties items + FE.
 */
public final class FluidWasherBlockEntity extends BlockEntity implements MenuProvider, IUpgradeableMachine, IFluidPurgeable, IAutoOutputMachine {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT_0 = 1;
    public static final int OUTPUT_SLOT_1 = 2;
    public static final int FLUID_CAPACITY = 8_000;
    public static final int ENERGY_CAPACITY = 64_000;
    public static final int MAX_ENERGY_RECEIVE = 4_096;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_ENERGY_LO = 2;
    public static final int DATA_ENERGY_HI = 3;
    public static final int DATA_FLUID = 4;
    public static final int DATA_STATE = 5;
    public static final int DATA_AUTO_OUTPUT = 6;
    public static final int DATA_COUNT = 7;

    private final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT_SLOT) {
                recipeDirty = true;
            } else {
                outputPushCooldown = 0;
            }
            idleSleepTicks = 0;
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT;
        }
    };

    private final IItemHandler automationItemHandler = new SidedItemHandler(inventory, 1);

    private final FluidTank fluidTank = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            recipeDirty = true;
            idleSleepTicks = 0;
            setChanged();
        }
    };

    private final MachineEnergyStorage energyStorage = new MachineEnergyStorage(
            ENERGY_CAPACITY,
            MAX_ENERGY_RECEIVE,
            0,
            () -> {
                idleSleepTicks = 0;
                setChanged();
            }
    );
    private final MachineUpgradeContainer upgrades = new MachineUpgradeContainer();
    private final AutoOutputConfig autoOutput = AutoOutputConfig.readyNoSides();

    private int progress = 0;
    private int maxProgress = 0;
    private int activeBatch = 1;
    private MachineState machineState = MachineState.IDLE;

    private boolean recipeDirty = true;
    private long cachedEpoch = -1L;
    @Nullable
    private RecipeHolder<FluidWashingRecipe> cachedRecipe;
    private int idleSleepTicks = 0;
    private int outputPushCooldown = 0;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_ENERGY_LO -> energyStorage.getEnergyStored() & 0xFFFF;
                case DATA_ENERGY_HI -> (energyStorage.getEnergyStored() >>> 16) & 0xFFFF;
                case DATA_FLUID -> fluidTank.getFluidAmount();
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
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public FluidWasherBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.FLUID_WASHER.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    @Override
    public void purgeAllFluids() {
        fluidTank.setFluid(FluidStack.EMPTY);
        this.recipeDirty = true;
        setChanged();
    }

    public FluidTank getFluidTank() {
        return fluidTank;
    }

    public IItemHandler getAutomationItemHandler(@Nullable Direction side) {
        return automationItemHandler;
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return fluidTank;
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return energyStorage;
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
                    level, pos, IAutoOutputMachine.facingOf(state), inventory, OUTPUT_SLOT_0, 2);
            outputPushCooldown = pushed ? 0 : 4;
        }

        if (level.hasNeighborSignal(pos)) {
            idleSleepTicks = 0;
            updateState(level, pos, state, MachineState.PAUSED);
            return;
        }

        if (idleSleepTicks > 0 && !recipeDirty) {
            idleSleepTicks--;
            return;
        }

        FluidWashingRecipe recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            idleSleepTicks = 10;
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(recipe.durationTicks());

        if (!canAcceptAllOutputs(recipe.outputs())) {
            updateState(level, pos, state, MachineState.BLOCKED_OUTPUT);
            idleSleepTicks = 10;
            return;
        }

        int availableBatch = computeParallelBatch(recipe);
        int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
        int energyCost = upgrades.effectiveEnergy(recipe.energyPerTick(), batch);
        if (!energyStorage.hasEnergy(energyCost)) {
            if (progress == 0 && batch > 1) {
                int affordable = findAffordableBatch(recipe.energyPerTick(), batch);
                if (affordable > 0) {
                    batch = affordable;
                    energyCost = upgrades.effectiveEnergy(recipe.energyPerTick(), batch);
                } else {
                    updateState(level, pos, state, MachineState.NO_ENERGY);
                    return;
                }
            } else {
                updateState(level, pos, state, MachineState.NO_ENERGY);
                return;
            }
        }

        activeBatch = batch;
        energyStorage.consumeInternal(energyCost);
        progress++;
        updateState(level, pos, state, MachineState.WORKING);

        if (progress >= maxProgress) {
            int maxExec = Math.max(1, activeBatch);
            for (int i = 0; i < maxExec; i++) {
                MachineRecipeInput in = new MachineRecipeInput(List.of(inventory.getStackInSlot(INPUT_SLOT)));
                if (!recipe.matches(in, level) || !recipe.matchesFluid(fluidTank.getFluid()) || !canAcceptAllOutputs(recipe.outputs())) {
                    break;
                }
                completeRecipe(level, recipe);
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            if (autoOutput.hasActiveOutputs()) {
                boolean pushed = autoOutput.pushItems(
                        level, pos, IAutoOutputMachine.facingOf(state), inventory, OUTPUT_SLOT_0, 2);
                outputPushCooldown = pushed ? 0 : 4;
            }
        }

        setChanged();
    }

    private int computeParallelBatch(FluidWashingRecipe recipe) {
        int available = upgrades.maxParallel();
        ItemStack st = inventory.getStackInSlot(INPUT_SLOT);
        for (IngredientWithCount req : recipe.inputs()) {
            available = Math.min(available, st.getCount() / Math.max(1, req.count()));
        }
        if (!recipe.fluidInput().isEmpty()) {
            available = Math.min(available, fluidTank.getFluidAmount() / Math.max(1, recipe.fluidInput().getAmount()));
        }
        if (available <= 0) {
            return 0;
        }
        return computeMaxOutputBatch(recipe.outputs(), available);
    }

    private int computeMaxOutputBatch(List<ChanceOutput> outputs, int maxBatch) {
        List<ItemStack> sim = new ArrayList<>(2);
        sim.add(inventory.getStackInSlot(OUTPUT_SLOT_0).copy());
        sim.add(inventory.getStackInSlot(OUTPUT_SLOT_1).copy());
        int batches = 0;
        for (int b = 0; b < maxBatch; b++) {
            boolean fits = true;
            for (ChanceOutput out : outputs) {
                ItemStack toInsert = out.stack().copy();
                if (toInsert.isEmpty()) continue;
                if (!simulateInsert(sim, toInsert)) {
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

    private int findAffordableBatch(int baseEnergyPerTick, int maxBatch) {
        for (int b = maxBatch; b >= 1; b--) {
            if (energyStorage.hasEnergy(upgrades.effectiveEnergy(baseEnergyPerTick, b))) {
                return b;
            }
        }
        return 0;
    }

    @Nullable
    private FluidWashingRecipe resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput input = new MachineRecipeInput(List.of(inventory.getStackInSlot(INPUT_SLOT)));

        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            FluidWashingRecipe candidate = cachedRecipe.value();
            if (candidate.matches(input, level) && candidate.matchesFluid(fluidTank.getFluid())) {
                return candidate;
            }
        }

        recipeDirty = false;
        cachedEpoch = epoch;
        RecipeHolder<FluidWashingRecipe> previous = cachedRecipe;
        Optional<RecipeHolder<FluidWashingRecipe>> found = level.getRecipeManager()
                .getRecipesFor(ERRecipes.FLUID_WASHING_TYPE.get(), input, level)
                .stream()
                .filter(holder -> holder.value().matchesFluid(fluidTank.getFluid()))
                .min(FluidWasherBlockEntity::compareRecipeSpecificity);
        cachedRecipe = found.orElse(null);
        if (previous != null && (cachedRecipe == null || !previous.id().equals(cachedRecipe.id()))) {
            progress = 0;
            activeBatch = 1;
        }
        return cachedRecipe != null ? cachedRecipe.value() : null;
    }

    /**
     * Priorise la recette la plus spécifique (slots requis items + fluide, entrées items,
     * quantités totales items, volume de fluide, puis ID déterministe).
     */
    public static int compareRecipeSpecificity(
            RecipeHolder<FluidWashingRecipe> a,
            RecipeHolder<FluidWashingRecipe> b
    ) {
        FluidWashingRecipe ra = a.value();
        FluidWashingRecipe rb = b.value();
        int slotsA = ra.inputs().size() + (ra.fluidInput().isEmpty() ? 0 : 1);
        int slotsB = rb.inputs().size() + (rb.fluidInput().isEmpty() ? 0 : 1);
        int cmp = Integer.compare(slotsB, slotsA);
        if (cmp != 0) return cmp;
        cmp = Integer.compare(rb.inputs().size(), ra.inputs().size());
        if (cmp != 0) return cmp;
        int itemsA = ra.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        int itemsB = rb.inputs().stream().mapToInt(IngredientWithCount::count).sum();
        cmp = Integer.compare(itemsB, itemsA);
        if (cmp != 0) return cmp;
        int fluidA = ra.fluidInput().isEmpty() ? 0 : ra.fluidInput().getAmount();
        int fluidB = rb.fluidInput().isEmpty() ? 0 : rb.fluidInput().getAmount();
        cmp = Integer.compare(fluidB, fluidA);
        if (cmp != 0) return cmp;
        return a.id().compareTo(b.id());
    }

    private boolean canAcceptAllOutputs(List<ChanceOutput> outputs) {
        List<ItemStack> simulated = new ArrayList<>(2);
        simulated.add(inventory.getStackInSlot(OUTPUT_SLOT_0).copy());
        simulated.add(inventory.getStackInSlot(OUTPUT_SLOT_1).copy());

        for (ChanceOutput out : outputs) {
            ItemStack toInsert = out.stack().copy();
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
        int maxStack = stack.getMaxStackSize();
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            ItemStack existing = slots.get(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
                int space = maxStack - existing.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining);
                    existing.grow(moved);
                    remaining -= moved;
                }
            }
        }
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            if (slots.get(i).isEmpty()) {
                int moved = Math.min(maxStack, remaining);
                ItemStack placed = stack.copy();
                placed.setCount(moved);
                slots.set(i, placed);
                remaining -= moved;
            }
        }
        return remaining == 0;
    }

    private void completeRecipe(Level level, FluidWashingRecipe recipe) {
        for (IngredientWithCount req : recipe.inputs()) {
            inventory.extractItem(INPUT_SLOT, req.count(), false);
        }
        if (!recipe.fluidInput().isEmpty()) {
            fluidTank.drain(recipe.fluidInput().getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }
        for (ChanceOutput out : recipe.outputs()) {
            ItemStack rolled = out.roll(level.random);
            if (!rolled.isEmpty()) {
                insertIntoOutputs(rolled);
            }
        }
    }

    private void insertIntoOutputs(ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int slot = OUTPUT_SLOT_0; slot <= OUTPUT_SLOT_1 && !remaining.isEmpty(); slot++) {
            ItemStack existing = inventory.getStackInSlot(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)) {
                int space = remaining.getMaxStackSize() - existing.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining.getCount());
                    existing.grow(moved);
                    inventory.setStackInSlot(slot, existing);
                    remaining.shrink(moved);
                }
            }
        }
        for (int slot = OUTPUT_SLOT_0; slot <= OUTPUT_SLOT_1 && !remaining.isEmpty(); slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                inventory.setStackInSlot(slot, remaining.copy());
                remaining = ItemStack.EMPTY;
            }
        }
    }

    private void resetProgress() {
        if (progress != 0 || maxProgress != 0 || activeBatch != 1) {
            progress = 0;
            maxProgress = 0;
            activeBatch = 1;
            setChanged();
        }
    }

    private void updateState(Level level, BlockPos pos, BlockState state, MachineState next) {
        boolean working = next == MachineState.WORKING;
        if (this.machineState != next) {
            this.machineState = next;
            setChanged();
        }
        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != working) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, working), Block.UPDATE_CLIENTS);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        List<ItemStack> upgDrops = upgrades.toItemStacks();
        SimpleContainer container = new SimpleContainer(inventory.getSlots() + upgDrops.size());
        for (int i = 0; i < inventory.getSlots(); i++) {
            container.setItem(i, inventory.getStackInSlot(i));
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
        tag.put("FluidTank", fluidTank.writeToNBT(registries, new CompoundTag()));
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
        if (tag.contains("FluidTank")) {
            fluidTank.readFromNBT(registries, tag.getCompound("FluidTank"));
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

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.fluid_washer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FluidWasherMenu(containerId, playerInventory, this, containerData);
    }
}
