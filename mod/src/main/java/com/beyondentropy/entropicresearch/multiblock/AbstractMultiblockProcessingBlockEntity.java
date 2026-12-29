package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.machine.SidedItemHandler;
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

    protected final int inputSlotCount;
    protected final int outputSlotCount;
    protected final int outputSlotStart;
    protected final int catalystSlot;
    protected final int fluidTransferRate;

    protected final ItemStackHandler inventory;
    protected final IItemHandler automationHandler;
    protected final List<FluidTank> inputTanks;
    protected final List<FluidTank> outputTanks;

    @Nullable
    protected RecipeHolder<R> cachedRecipe;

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
        this.catalystSlot = hasCatalystSlot ? (inputSlotCount + outputSlotCount) : -1;
        this.fluidTransferRate = fluidTransferRate;

        int totalSlots = inputSlotCount + outputSlotCount + (hasCatalystSlot ? 1 : 0);
        this.inventory = new ItemStackHandler(totalSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                if (slot < inputSlotCount || slot == catalystSlot) {
                    recipeDirty = true;
                }
                setChanged();
            }

            @Override
            public int getSlotLimit(int slot) {
                return slot == catalystSlot ? 1 : super.getSlotLimit(slot);
            }
        };
        this.automationHandler = new SidedItemHandler(inventory, inputSlotCount);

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

        if ((level.getGameTime() % 5L) == 0L) {
            syncAllPorts(level, pos);
            updateEnergyPercent(level);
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

    protected ItemStack getCatalystStack() {
        return catalystSlot >= 0 ? inventory.getStackInSlot(catalystSlot) : ItemStack.EMPTY;
    }

    protected boolean matchesRecipe(R recipe, MachineRecipeInput input, Level level) {
        return recipe.matchesTier(structuralTier)
                && recipe.matches(input, level)
                && recipe.matchesFluids(inputTanks)
                && recipe.matchesCatalyst(getCatalystStack());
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
                    input, inputTanks, getCatalystStack(), structuralTier, level);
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
        if (catalystSlot >= 0 && recipe.catalyst().isPresent()) {
            CatalystRequirement cat = recipe.catalyst().get();
            if (cat.consumeDurability() && cat.durabilityCost() > 0) {
                ItemStack st = inventory.getStackInSlot(catalystSlot);
                if (st.isDamageableItem()) {
                    int remainingDurability = st.getMaxDamage() - st.getDamageValue();
                    available = Math.min(available, Math.max(1, remainingDurability / cat.durabilityCost()));
                }
            }
        }
        return Math.max(1, available);
    }

    protected void completeRecipe(Level level, R recipe) {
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
        if (catalystSlot >= 0 && recipe.catalyst().isPresent()) {
            ItemStack current = inventory.getStackInSlot(catalystSlot);
            ItemStack after = recipe.catalyst().get().applyAfterCraft(current);
            if (after != current) {
                inventory.setStackInSlot(catalystSlot, after);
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
                    fp.getInternalTank().setFluid(FluidStack.EMPTY);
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
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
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
