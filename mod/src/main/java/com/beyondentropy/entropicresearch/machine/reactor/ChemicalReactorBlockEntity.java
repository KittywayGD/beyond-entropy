package com.beyondentropy.entropicresearch.machine.reactor;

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
import com.beyondentropy.entropicresearch.recipe.ChemicalReactorRecipe;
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
 * Réacteur chimique T3 (CHEM-06) :
 * 2 entrées items + 1 cuve fluide entrée (8000 mB) -> 1 sortie item + 1 cuve fluide sortie (8000 mB).
 */
public final class ChemicalReactorBlockEntity extends BlockEntity implements MenuProvider, IUpgradeableMachine, IFluidPurgeable, IAutoOutputMachine {
    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int FLUID_CAPACITY = 8_000;
    public static final int ENERGY_CAPACITY = 256_000;
    public static final int MAX_ENERGY_RECEIVE = 16_384;
    private static final int FLUID_PUSH_RATE = 200;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_ENERGY_LO = 2;
    public static final int DATA_ENERGY_HI = 3;
    public static final int DATA_IN_FLUID = 4;
    public static final int DATA_OUT_FLUID = 5;
    public static final int DATA_STATE = 6;
    public static final int DATA_AUTO_OUTPUT = 7;
    public static final int DATA_COUNT = 8;

    private final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot == INPUT_SLOT_0 || slot == INPUT_SLOT_1) {
                recipeDirty = true;
            } else {
                outputPushCooldown = 0;
            }
            idleSleepTicks = 0;
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT_SLOT_0 || slot == INPUT_SLOT_1;
        }
    };

    private final IItemHandler automationItemHandler = new SidedItemHandler(inventory, 2);

    private final FluidTank inputTank = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            recipeDirty = true;
            idleSleepTicks = 0;
            setChanged();
        }
    };

    private final FluidTank outputTank = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            idleSleepTicks = 0;
            setChanged();
        }
    };

    private final IFluidHandler combinedFluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? inputTank.getFluid() : outputTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return FLUID_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return inputTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return outputTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return outputTank.drain(maxDrain, action);
        }
    };

    private final MachineEnergyStorage energyStorage = new MachineEnergyStorage(
            ENERGY_CAPACITY,
            MAX_ENERGY_RECEIVE,
            0,
            this::setChanged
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
    private RecipeHolder<ChemicalReactorRecipe> cachedRecipe;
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
                case DATA_IN_FLUID -> inputTank.getFluidAmount();
                case DATA_OUT_FLUID -> outputTank.getFluidAmount();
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

    public ChemicalReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.CHEMICAL_REACTOR.get(), pos, state);
    }

    @Override
    public void purgeAllFluids() {
        inputTank.setFluid(FluidStack.EMPTY);
        outputTank.setFluid(FluidStack.EMPTY);
        this.recipeDirty = true;
        setChanged();
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public FluidTank getInputTank() {
        return inputTank;
    }

    public FluidTank getOutputTank() {
        return outputTank;
    }

    public IItemHandler getAutomationItemHandler(@Nullable Direction side) {
        return automationItemHandler;
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return combinedFluidHandler;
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
        return AutoOutputConfig.OutputKind.ITEMS_AND_FLUID;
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

        Direction facing = IAutoOutputMachine.facingOf(state);
        if (autoOutput.hasActiveOutputs()) {
            autoOutput.pushFluid(level, pos, facing, outputTank, FLUID_PUSH_RATE);
            if (outputPushCooldown > 0) {
                outputPushCooldown--;
            } else {
                boolean pushed = autoOutput.pushItems(level, pos, facing, inventory, OUTPUT_SLOT, 1);
                outputPushCooldown = pushed ? 0 : 4;
            }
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

        ChemicalReactorRecipe recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            idleSleepTicks = 10;
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(recipe.durationTicks());

        if (!canAcceptOutputs(recipe)) {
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
                MachineRecipeInput in = new MachineRecipeInput(List.of(
                        inventory.getStackInSlot(INPUT_SLOT_0),
                        inventory.getStackInSlot(INPUT_SLOT_1)
                ));
                if (!recipe.matches(in, level) || !recipe.matchesFluid(inputTank.getFluid()) || !canAcceptOutputs(recipe)) {
                    break;
                }
                completeRecipe(level, recipe);
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            if (autoOutput.hasActiveOutputs()) {
                boolean pushed = autoOutput.pushItems(level, pos, facing, inventory, OUTPUT_SLOT, 1);
                outputPushCooldown = pushed ? 0 : 4;
                autoOutput.pushFluid(level, pos, facing, outputTank, FLUID_PUSH_RATE);
            }
        }

        setChanged();
    }

    private int computeParallelBatch(ChemicalReactorRecipe recipe) {
        int maxPar = upgrades.maxParallel();
        int available = computeMaxInputBatch(recipe, maxPar);
        if (!recipe.fluidInput().isEmpty()) {
            available = Math.min(available, inputTank.getFluidAmount() / Math.max(1, recipe.fluidInput().getAmount()));
        }
        if (!recipe.fluidOutput().isEmpty()) {
            FluidStack existing = outputTank.getFluid();
            if (!existing.isEmpty() && !FluidStack.isSameFluidSameComponents(existing, recipe.fluidOutput())) {
                return 0;
            }
            available = Math.min(available, outputTank.getSpace() / Math.max(1, recipe.fluidOutput().getAmount()));
        }
        if (available <= 0) {
            return 0;
        }
        return computeMaxItemOutputBatch(recipe.outputs(), available);
    }

    private int computeMaxItemOutputBatch(List<ChanceOutput> outputs, int maxBatch) {
        if (outputs.isEmpty()) {
            return maxBatch;
        }
        ItemStack sim = inventory.getStackInSlot(OUTPUT_SLOT).copy();
        int slotLimit = inventory.getSlotLimit(OUTPUT_SLOT);
        int batches = 0;
        for (int b = 0; b < maxBatch; b++) {
            boolean fits = true;
            for (ChanceOutput out : outputs) {
                ItemStack stack = out.stack();
                if (stack.isEmpty()) continue;
                int maxStack = Math.min(slotLimit, stack.getMaxStackSize());
                if (sim.isEmpty()) {
                    if (stack.getCount() > maxStack) {
                        fits = false;
                        break;
                    }
                    sim = stack.copy();
                } else if (ItemStack.isSameItemSameComponents(sim, stack)
                        && sim.getCount() + stack.getCount() <= maxStack) {
                    sim.grow(stack.getCount());
                } else {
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

    private int computeMaxInputBatch(ChemicalReactorRecipe recipe, int maxBatch) {
        if (maxBatch <= 0) {
            return 0;
        }
        List<ItemStack> sim = new ArrayList<>(2);
        sim.add(inventory.getStackInSlot(INPUT_SLOT_0).copy());
        sim.add(inventory.getStackInSlot(INPUT_SLOT_1).copy());
        int batches = 0;
        List<IngredientWithCount> reqs = recipe.inputs();
        for (int b = 0; b < maxBatch; b++) {
            int[] matched = recipe.matchSlots(new MachineRecipeInput(sim));
            if (matched == null) {
                break;
            }
            for (int i = 0; i < reqs.size(); i++) {
                int slot = matched[i];
                ItemStack st = sim.get(slot);
                st.shrink(reqs.get(i).count());
                if (st.isEmpty()) {
                    sim.set(slot, ItemStack.EMPTY);
                }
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
    private ChemicalReactorRecipe resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput input = new MachineRecipeInput(List.of(
                inventory.getStackInSlot(INPUT_SLOT_0),
                inventory.getStackInSlot(INPUT_SLOT_1)
        ));

        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            ChemicalReactorRecipe candidate = cachedRecipe.value();
            if (candidate.matches(input, level) && candidate.matchesFluid(inputTank.getFluid())) {
                return candidate;
            }
        }

        recipeDirty = false;
        cachedEpoch = epoch;
        RecipeHolder<ChemicalReactorRecipe> previous = cachedRecipe;
        Optional<RecipeHolder<ChemicalReactorRecipe>> found = level.getRecipeManager()
                .getRecipesFor(ERRecipes.CHEMICAL_REACTOR_TYPE.get(), input, level)
                .stream()
                .filter(holder -> holder.value().matchesFluid(inputTank.getFluid()))
                .min(ChemicalReactorBlockEntity::compareRecipeSpecificity);
        cachedRecipe = found.orElse(null);
        if (previous != null && (cachedRecipe == null || !previous.id().equals(cachedRecipe.id()))) {
            progress = 0;
            activeBatch = 1;
        }
        return cachedRecipe != null ? cachedRecipe.value() : null;
    }

    /**
     * Priorise la recette la plus spécifique (plus grand nombre de slots requis items + fluide,
     * puis nombre d'entrées items, quantités totales items, volume de fluide), afin qu'une
     * recette sous-ensemble ne puisse jamais masquer une recette sur-ensemble.
     */
    public static int compareRecipeSpecificity(
            RecipeHolder<ChemicalReactorRecipe> a,
            RecipeHolder<ChemicalReactorRecipe> b
    ) {
        ChemicalReactorRecipe ra = a.value();
        ChemicalReactorRecipe rb = b.value();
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

    private boolean canAcceptOutputs(ChemicalReactorRecipe recipe) {
        FluidStack outFluid = recipe.fluidOutput();
        if (!outFluid.isEmpty()) {
            int filled = outputTank.fill(outFluid, IFluidHandler.FluidAction.SIMULATE);
            if (filled < outFluid.getAmount()) {
                return false;
            }
        }

        ItemStack current = inventory.getStackInSlot(OUTPUT_SLOT).copy();
        for (ChanceOutput out : recipe.outputs()) {
            ItemStack toInsert = out.stack();
            if (toInsert.isEmpty()) {
                continue;
            }
            if (current.isEmpty()) {
                current = toInsert.copy();
            } else if (ItemStack.isSameItemSameComponents(current, toInsert)
                    && current.getCount() + toInsert.getCount() <= current.getMaxStackSize()) {
                current.grow(toInsert.getCount());
            } else {
                return false;
            }
        }
        return true;
    }

    private void completeRecipe(Level level, ChemicalReactorRecipe recipe) {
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
            for (IngredientWithCount req : recipe.inputs()) {
                int remaining = req.count();
                for (int slot = INPUT_SLOT_0; slot <= INPUT_SLOT_1 && remaining > 0; slot++) {
                    ItemStack stack = inventory.getStackInSlot(slot);
                    if (!stack.isEmpty() && req.ingredient().test(stack)) {
                        int take = Math.min(remaining, stack.getCount());
                        inventory.extractItem(slot, take, false);
                        remaining -= take;
                    }
                }
            }
        }

        if (!recipe.fluidInput().isEmpty()) {
            inputTank.drain(recipe.fluidInput().getAmount(), IFluidHandler.FluidAction.EXECUTE);
        }

        if (!recipe.fluidOutput().isEmpty()) {
            outputTank.fill(recipe.fluidOutput(), IFluidHandler.FluidAction.EXECUTE);
        }

        for (ChanceOutput out : recipe.outputs()) {
            ItemStack rolled = out.roll(level.random);
            if (!rolled.isEmpty()) {
                ItemStack existing = inventory.getStackInSlot(OUTPUT_SLOT);
                if (existing.isEmpty()) {
                    inventory.setStackInSlot(OUTPUT_SLOT, rolled);
                } else if (ItemStack.isSameItemSameComponents(existing, rolled)) {
                    existing.grow(rolled.getCount());
                    inventory.setStackInSlot(OUTPUT_SLOT, existing);
                }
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
        tag.put("InputTank", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.put("OutputTank", outputTank.writeToNBT(registries, new CompoundTag()));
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
        if (tag.contains("InputTank")) {
            inputTank.readFromNBT(registries, tag.getCompound("InputTank"));
        }
        if (tag.contains("OutputTank")) {
            outputTank.readFromNBT(registries, tag.getCompound("OutputTank"));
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
        return Component.translatable("block.entropic_research.chemical_reactor");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ChemicalReactorMenu(containerId, playerInventory, this, containerData);
    }
}
