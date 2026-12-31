package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.machine.SidedItemHandler;
import com.beyondentropy.entropicresearch.recipe.AbstractProcessingRecipe;
import com.beyondentropy.entropicresearch.recipe.CatalystRequirement;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.IMultiblockRecipe;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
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

    protected final int inputSlotCount;
    protected final int outputSlotCount;
    protected final int outputSlotStart;
    protected final int catalystSlotStart;
    protected final int catalystSlotCount;
    protected final int fluidTransferRate;

    protected final ItemStackHandler inventory;
    protected final IItemHandler automationHandler;
    protected final List<FluidTank> inputTanks;
    protected final List<FluidTank> outputTanks;
    protected final IFluidHandler automationFluidHandler;

    @Nullable
    protected RecipeHolder<R> cachedRecipe;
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
        this.automationHandler = new SidedItemHandler(inventory, inputSlotCount, outputSlotStart + outputSlotCount);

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
                return inputTanks.size() + outputTanks.size();
            }

            @Override
            public FluidStack getFluidInTank(int tank) {
                if (tank < 0) return FluidStack.EMPTY;
                if (tank < inputTanks.size()) return inputTanks.get(tank).getFluid();
                int outIdx = tank - inputTanks.size();
                return outIdx < outputTanks.size() ? outputTanks.get(outIdx).getFluid() : FluidStack.EMPTY;
            }

            @Override
            public int getTankCapacity(int tank) {
                if (tank < 0) return 0;
                if (tank < inputTanks.size()) return inputTanks.get(tank).getCapacity();
                int outIdx = tank - inputTanks.size();
                return outIdx < outputTanks.size() ? outputTanks.get(outIdx).getCapacity() : 0;
            }

            @Override
            public boolean isFluidValid(int tank, FluidStack stack) {
                return tank >= 0 && tank < inputTanks.size();
            }

            @Override
            public int fill(FluidStack resource, FluidAction action) {
                if (resource.isEmpty() || inputTanks.isEmpty()) return 0;
                FluidTank target = findMatchingInputTank(inputTanks, resource);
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

    public List<FluidTank> getInputTanks() {
        return inputTanks;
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

        R recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            updateRedstonePorts(level);
            tickClientSync(level);
            return;
        }

        int baseDuration = Math.max(1, Math.round(
                recipe.durationTicks() * structuralTier.durationMultiplierFor(recipe.minTier())
        ));
        int baseEnergy = Math.max(1, Math.round(
                recipe.energyPerTick() * structuralTier.energyMultiplierFor(recipe.minTier())
        ));
        this.maxProgress = upgrades.effectiveDuration(baseDuration);

        if (!canAcceptAllOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, recipe.outputs())
                || !canAcceptFluidOutputs(outputTanks, recipe.fluidOutputs())) {
            updateState(level, pos, state, MachineState.BLOCKED_OUTPUT);
            tickClientSync(level);
            return;
        }

        int availableBatch = computeParallelBatch(recipe);
        int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
        int energyCost = upgrades.effectiveEnergy(baseEnergy, batch);
        if (!consumeStructureEnergy(level, energyCost)) {
            if (progress == 0 && batch > 1) {
                int affordable = findAffordableBatch(level, baseEnergy, batch);
                if (affordable > 0 && consumeStructureEnergy(level, upgrades.effectiveEnergy(baseEnergy, affordable))) {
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
                MachineRecipeInput in = buildRecipeInput();
                if (!matchesRecipe(recipe, in, level)
                        || !canAcceptAllOutputs(inventory, outputSlotStart, outputSlotStart + outputSlotCount, recipe.outputs())
                        || !canAcceptFluidOutputs(outputTanks, recipe.fluidOutputs())) {
                    break;
                }
                completeRecipe(level, recipe);
                executed++;
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            syncAllPorts(level, pos);
            if (executed > 0) {
                triggerCompletionBurst(level);
            }
        }

        tickClientSync(level);
        setChanged();
    }

    protected void syncAllPorts(Level level, BlockPos pos) {
        if (inputSlotCount > 0) {
            pullItemsFromPorts(level, inventory, 0, inputSlotCount);
        }
        if (!inputTanks.isEmpty()) {
            pullFluidsFromPorts(level, inputTanks, fluidTransferRate);
        }
        if (!outputTanks.isEmpty()) {
            pushFluidsToPorts(level, outputTanks, fluidTransferRate);
            pushFluidsToAdjacentHandlers(level, pos, outputTanks, fluidTransferRate);
        }
        if (outputSlotCount > 0) {
            pushItemsToPorts(level, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
            pushItemsToAdjacentInventories(level, pos, inventory, outputSlotStart, outputSlotStart + outputSlotCount);
        }
    }

    protected MachineRecipeInput buildRecipeInput() {
        List<ItemStack> stacks = new ArrayList<>(inputSlotCount);
        for (int slot = 0; slot < inputSlotCount; slot++) {
            stacks.add(inventory.getStackInSlot(slot));
        }
        return new MachineRecipeInput(stacks);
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

    protected boolean matchesRecipe(R recipe, MachineRecipeInput input, Level level) {
        return recipe.matchesTier(structuralTier)
                && recipe.matches(input, level)
                && recipe.matchesFluids(inputTanks)
                && recipe.matchesCatalyst(getCatalystStacks());
    }

    @Nullable
    protected R resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput input = buildRecipeInput();
        // Le rafraîchissement périodique rattrape les piles modifiées sans notification.
        boolean diagnosisStale = recipeDirty || cachedEpoch != epoch || level.getGameTime() % 20L == 0L;
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            R candidate = cachedRecipe.value();
            if (matchesRecipe(candidate, input, level)) {
                diagnosis = null;
                return candidate;
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        RecipeHolder<R> previous = cachedRecipe;
        Optional<RecipeHolder<R>> found = level.getRecipeManager()
                .getRecipesFor(getRecipeType(), input, level)
                .stream()
                .filter(h -> matchesRecipe(h.value(), input, level))
                .min(AbstractMultiblockProcessingBlockEntity::compareRecipePriority);
        cachedRecipe = found.orElse(null);
        if (previous != null && (cachedRecipe == null || !previous.id().equals(cachedRecipe.id()))) {
            progress = 0;
            activeBatch = 1;
        }
        if (cachedRecipe != null) {
            diagnosis = null;
        } else if (diagnosisStale) {
            diagnosis = RecipeDiagnostics.diagnose(
                    level.getRecipeManager().getAllRecipesFor(getRecipeType()).stream()
                            .map(RecipeHolder::value)
                            .toList(),
                    input, inputTanks, getCatalystStacks(), structuralTier, level);
        }
        return cachedRecipe != null ? cachedRecipe.value() : null;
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

    protected int computeParallelBatch(R recipe) {
        int available = upgrades.maxParallel();
        if (available <= 1) return 1;
        int[] itemMatch = (recipe instanceof AbstractProcessingRecipe apr)
                ? apr.matchSlots(buildRecipeInput())
                : null;
        if (itemMatch != null) {
            List<IngredientWithCount> inputs = recipe.inputs();
            for (int i = 0; i < inputs.size(); i++) {
                ItemStack st = inventory.getStackInSlot(itemMatch[i]);
                available = Math.min(available, st.getCount() / Math.max(1, inputs.get(i).count()));
            }
        } else {
            for (IngredientWithCount req : recipe.inputs()) {
                int total = 0;
                for (int slot = 0; slot < inputSlotCount; slot++) {
                    ItemStack st = inventory.getStackInSlot(slot);
                    if (!st.isEmpty() && req.ingredient().test(st)) {
                        total += st.getCount();
                    }
                }
                available = Math.min(available, total / Math.max(1, req.count()));
            }
        }
        int[] tankMatch = recipe.matchFluidTanks(inputTanks);
        if (tankMatch != null) {
            List<FluidStack> reqFluids = recipe.fluidInputs();
            for (int i = 0; i < reqFluids.size(); i++) {
                FluidStack reqFluid = reqFluids.get(i);
                if (reqFluid.isEmpty()) continue;
                int present = inputTanks.get(tankMatch[i]).getFluidAmount();
                available = Math.min(available, present / Math.max(1, reqFluid.getAmount()));
            }
        } else {
            for (FluidStack reqFluid : recipe.fluidInputs()) {
                if (reqFluid.isEmpty()) continue;
                int totalFluid = 0;
                for (FluidTank tank : inputTanks) {
                    FluidStack present = tank.getFluid();
                    if (!present.isEmpty() && FluidStack.isSameFluidSameComponents(present, reqFluid)) {
                        totalFluid += present.getAmount();
                    }
                }
                available = Math.min(available, totalFluid / Math.max(1, reqFluid.getAmount()));
            }
        }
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
        int[] itemMatch = (recipe instanceof AbstractProcessingRecipe apr)
                ? apr.matchSlots(buildRecipeInput())
                : null;
        if (itemMatch != null) {
            List<IngredientWithCount> inputs = recipe.inputs();
            for (int i = 0; i < inputs.size(); i++) {
                inventory.extractItem(itemMatch[i], inputs.get(i).count(), false);
            }
        } else {
            for (IngredientWithCount req : recipe.inputs()) {
                int remaining = req.count();
                for (int slot = 0; slot < inputSlotCount && remaining > 0; slot++) {
                    ItemStack stack = inventory.getStackInSlot(slot);
                    if (!stack.isEmpty() && req.ingredient().test(stack)) {
                        int take = Math.min(remaining, stack.getCount());
                        inventory.extractItem(slot, take, false);
                        remaining -= take;
                    }
                }
            }
        }
        int[] tankMatch = recipe.matchFluidTanks(inputTanks);
        if (tankMatch != null) {
            List<FluidStack> reqFluids = recipe.fluidInputs();
            for (int i = 0; i < reqFluids.size(); i++) {
                FluidStack reqFluid = reqFluids.get(i);
                if (!reqFluid.isEmpty() && tankMatch[i] >= 0) {
                    inputTanks.get(tankMatch[i]).drain(reqFluid.getAmount(), IFluidHandler.FluidAction.EXECUTE);
                }
            }
        } else {
            for (FluidStack reqFluid : recipe.fluidInputs()) {
                if (reqFluid.isEmpty()) continue;
                int remaining = reqFluid.getAmount();
                for (FluidTank tank : inputTanks) {
                    if (remaining <= 0) break;
                    FluidStack present = tank.getFluid();
                    if (!present.isEmpty() && FluidStack.isSameFluidSameComponents(present, reqFluid)) {
                        FluidStack drained = tank.drain(remaining, IFluidHandler.FluidAction.EXECUTE);
                        remaining -= drained.getAmount();
                    }
                }
            }
        }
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
        dropInventoriesAndUpgrades(level, pos, inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        if (inputTanks.size() == 1) {
            tag.put("InputTank", inputTanks.getFirst().writeToNBT(registries, new CompoundTag()));
        } else {
            for (int i = 0; i < inputTanks.size(); i++) {
                tag.put("InputTank" + i, inputTanks.get(i).writeToNBT(registries, new CompoundTag()));
            }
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
        for (int i = 0; i < outputTanks.size(); i++) {
            String key = "OutTank" + i;
            if (tag.contains(key)) {
                outputTanks.get(i).readFromNBT(registries, tag.getCompound(key));
            }
        }
        loadBaseMultiblockData(tag);
    }
}
