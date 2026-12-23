package com.beyondentropy.entropicresearch.multiblock.entropy;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.port.EnergyPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.EntropyReversalRecipe;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Contrôleur de l'Inverseur d'Entropie 7x7x7 (T12 — Beyond Entropy, mégastructure finale).
 * - Cube chanfreiné monumental 7x7x7 avec Vitres d'horizon entropique et Noyau stabilisateur de singularité
 *   suspendu au centre (3, 3, 3) dans un anneau de 6 noyaux / cavité 5x5x5 !
 * - 4 entrées items + fluide optionnel + très haute énergie FE -> Cœur de Beyond Entropy & objets créatifs.
 */
public final class EntropyReverserBlockEntity extends BlockEntity implements MenuProvider, IUpgradeableMachine {
    public static final String MULTIBLOCK_ID = "entropy_reverser";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int INPUT_SLOT_2 = 2;
    public static final int INPUT_SLOT_3 = 3;
    public static final int OUTPUT_SLOT_0 = 4;
    public static final int OUTPUT_SLOT_1 = 5;
    public static final int SLOT_COUNT = 6;
    public static final int FLUID_CAPACITY = 32_000;
    private static final int STRUCTURE_CHECK_INTERVAL = 40;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_IN_FLUID = 2;
    public static final int DATA_ENERGY_PCT = 3;
    public static final int DATA_FORMED = 4;
    public static final int DATA_STATE = 5;
    public static final int DATA_COUNT = 6;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "  EEE  ",
                    " EEEEE ",
                    "EEEEEEE",
                    "EEEEEEE",
                    "EEEEEEE",
                    " EEEEE ",
                    "  EEE  "
            )
            .layer(
                    " EECEE ",
                    "E     E",
                    "E     E",
                    "E     E",
                    "E     E",
                    "E     E",
                    " EEEEE "
            )
            .layer(
                    "EGGSGGE",
                    "E     E",
                    "G     G",
                    "G     G",
                    "G     G",
                    "E     E",
                    "EGGSGGE"
            )
            .layer(
                    "EGGSGGE",
                    "G     G",
                    "G     G",
                    "G  K  G",
                    "G     G",
                    "G     G",
                    "EGGSGGE"
            )
            .layer(
                    "EGGSGGE",
                    "E     E",
                    "G     G",
                    "G     G",
                    "G     G",
                    "E     E",
                    "EGGSGGE"
            )
            .layer(
                    " EEEEE ",
                    "E     E",
                    "E     E",
                    "E     E",
                    "E     E",
                    "E     E",
                    " EEEEE "
            )
            .layer(
                    "  EEE  ",
                    " EEGEE ",
                    "EGGGGGE",
                    "EGGGGGE",
                    "EGGGGGE",
                    " EEGEE ",
                    "  EEE  "
            )
            .where('E', EntropyReverserBlockEntity::isValidSolidWall, "Reversed-Entropy Casing / Port")
            .where('S', EntropyReverserBlockEntity::isValidSolidWall, "Reversed-Entropy Casing / Port")
            .where('G', EntropyReverserBlockEntity::isValidWindowOrWall, "Entropic Horizon Glass / Casing / Port")
            .where('K', state -> state.is(ERBlocks.SINGULARITY_STABILIZER_CORE.get()), "Singularity Stabilizer Core")
            .where(' ', BlockState::isAir, "Air (Singularity Cavity)")
            .build();

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot <= INPUT_SLOT_3) {
                recipeDirty = true;
            }
            setChanged();
        }
    };

    private final FluidTank inputTank = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            recipeDirty = true;
            setChanged();
        }
    };

    private boolean formed = false;
    private int checkCooldown = 0;
    private List<BlockPos> structurePositions = List.of();

    private int progress = 0;
    private int maxProgress = 0;
    private int activeBatch = 1;
    private int cachedEnergyPct = 0;
    private MachineState machineState = MachineState.IDLE;
    private final MachineUpgradeContainer upgrades = new MachineUpgradeContainer();

    private boolean recipeDirty = true;
    private long cachedEpoch = -1L;
    @Nullable
    private RecipeHolder<EntropyReversalRecipe> cachedRecipe;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_IN_FLUID -> inputTank.getFluidAmount();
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

    public EntropyReverserBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.ENTROPY_REVERSER.get(), pos, state);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.ENTROPIC_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.ENTROPIC_GLASS.get()) || isValidSolidWall(state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean isFormed() {
        return formed;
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

    public MultiblockPattern.ValidationResult validateStructure(Level level, BlockState state) {
        MultiblockPattern.ValidationResult result = PATTERN.validate(
                level,
                worldPosition,
                state.getValue(AbstractMachineBlock.FACING)
        );
        this.formed = result.valid();
        this.structurePositions = result.structurePositions();
        this.checkCooldown = STRUCTURE_CHECK_INTERVAL;
        setChanged();
        return result;
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }

        if (--checkCooldown <= 0) {
            validateStructure(level, state);
        }

        if (!formed) {
            resetProgress();
            cachedEnergyPct = 0;
            updateState(level, pos, state, MachineState.IDLE);
            return;
        }

        if ((level.getGameTime() % 5L) == 0L) {
            syncPorts(level);
            updateEnergyPercent(level);
        }

        EntropyReversalRecipe recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(recipe.durationTicks());

        if (!canAcceptAllOutputs(recipe.outputs())) {
            updateState(level, pos, state, MachineState.BLOCKED_OUTPUT);
            return;
        }

        int availableBatch = computeParallelBatch(recipe);
        int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
        int energyCost = upgrades.effectiveEnergy(recipe.energyPerTick(), batch);
        if (!consumeStructureEnergy(level, energyCost)) {
            if (progress == 0 && batch > 1) {
                int affordable = findAffordableBatch(level, recipe.energyPerTick(), batch);
                if (affordable > 0 && consumeStructureEnergy(level, upgrades.effectiveEnergy(recipe.energyPerTick(), affordable))) {
                    batch = affordable;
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
        progress++;
        updateState(level, pos, state, MachineState.WORKING);

        if (progress >= maxProgress) {
            int maxExec = Math.max(1, activeBatch);
            for (int i = 0; i < maxExec; i++) {
                MachineRecipeInput in = new MachineRecipeInput(List.of(
                        inventory.getStackInSlot(INPUT_SLOT_0),
                        inventory.getStackInSlot(INPUT_SLOT_1),
                        inventory.getStackInSlot(INPUT_SLOT_2),
                        inventory.getStackInSlot(INPUT_SLOT_3)
                ));
                if (!recipe.matches(in, level) || !recipe.matchesFluid(inputTank.getFluid()) || !canAcceptAllOutputs(recipe.outputs())) {
                    break;
                }
                completeRecipe(level, recipe);
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            syncPorts(level);
        }

        setChanged();
    }

    private int computeParallelBatch(EntropyReversalRecipe recipe) {
        int available = upgrades.maxParallel();
        if (available <= 1) return 1;
        for (IngredientWithCount req : recipe.inputs()) {
            int total = 0;
            for (int slot = INPUT_SLOT_0; slot <= INPUT_SLOT_3; slot++) {
                ItemStack st = inventory.getStackInSlot(slot);
                if (!st.isEmpty() && req.ingredient().test(st)) {
                    total += st.getCount();
                }
            }
            available = Math.min(available, total / Math.max(1, req.count()));
        }
        if (!recipe.fluidInput().isEmpty()) {
            available = Math.min(available, inputTank.getFluidAmount() / Math.max(1, recipe.fluidInput().getAmount()));
        }
        return Math.max(1, available);
    }

    private int findAffordableBatch(Level level, int baseEnergyPerTick, int maxBatch) {
        long stored = getTotalStructureEnergy(level);
        for (int b = maxBatch; b >= 1; b--) {
            if (stored >= upgrades.effectiveEnergy(baseEnergyPerTick, b)) {
                return b;
            }
        }
        return 0;
    }

    private long getTotalStructureEnergy(Level level) {
        long total = 0;
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                total += ep.getEnergyStored();
            }
        }
        return total;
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

    private void syncPorts(Level level) {
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof MultiblockPortBlockEntity ip
                    && ip.getMode() == MultiblockPortBlockEntity.PortMode.ITEM_INPUT) {
                ItemStackHandler portInv = ip.getInternalInventory();
                for (int slot = 0; slot < portInv.getSlots(); slot++) {
                    ItemStack stack = portInv.getStackInSlot(slot);
                    if (stack.isEmpty()) continue;
                    ItemStack rem = tryInsertIntoInputs(stack.copy());
                    if (rem.getCount() != stack.getCount()) {
                        portInv.setStackInSlot(slot, rem);
                        recipeDirty = true;
                    }
                }
            }
        }

        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof FluidPortBlockEntity fp
                    && fp.getMode() == FluidPortBlockEntity.FluidPortMode.FLUID_INPUT) {
                FluidStack sim = fp.getInternalTank().drain(2000, IFluidHandler.FluidAction.SIMULATE);
                if (!sim.isEmpty()) {
                    int accepted = inputTank.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                    if (accepted > 0) {
                        fp.getInternalTank().drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }

        for (int outSlot = OUTPUT_SLOT_0; outSlot <= OUTPUT_SLOT_1; outSlot++) {
            ItemStack out = inventory.getStackInSlot(outSlot);
            if (out.isEmpty()) continue;
            for (BlockPos p : structurePositions) {
                if (level.getBlockEntity(p) instanceof MultiblockPortBlockEntity ip
                        && ip.getMode() == MultiblockPortBlockEntity.PortMode.ITEM_OUTPUT) {
                    ItemStack rem = ItemHandlerHelper.insertItemStacked(ip.getInternalInventory(), out.copy(), false);
                    inventory.setStackInSlot(outSlot, rem);
                    if (rem.isEmpty()) break;
                    out = rem;
                }
            }
        }
    }

    private ItemStack tryInsertIntoInputs(ItemStack stack) {
        for (int slot = INPUT_SLOT_0; slot <= INPUT_SLOT_3; slot++) {
            ItemStack existing = inventory.getStackInSlot(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
                return inventory.insertItem(slot, stack, false);
            }
        }
        for (int slot = INPUT_SLOT_0; slot <= INPUT_SLOT_3; slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                return inventory.insertItem(slot, stack, false);
            }
        }
        return stack;
    }

    private void updateEnergyPercent(Level level) {
        long stored = 0;
        long cap = 0;
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                stored += ep.getEnergyStored();
                cap += EnergyPortBlockEntity.CAPACITY;
            }
        }
        cachedEnergyPct = cap > 0 ? (int) Math.min(100, (stored * 100L) / cap) : 0;
    }

    private boolean consumeStructureEnergy(Level level, int required) {
        long total = 0;
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                total += ep.getEnergyStored();
            }
        }
        if (total < required) return false;
        int remaining = required;
        for (BlockPos p : structurePositions) {
            if (remaining <= 0) break;
            if (level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                remaining -= ep.consumeEnergy(remaining);
            }
        }
        return true;
    }

    @Nullable
    private EntropyReversalRecipe resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput input = new MachineRecipeInput(List.of(
                inventory.getStackInSlot(INPUT_SLOT_0),
                inventory.getStackInSlot(INPUT_SLOT_1),
                inventory.getStackInSlot(INPUT_SLOT_2),
                inventory.getStackInSlot(INPUT_SLOT_3)
        ));
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            EntropyReversalRecipe candidate = cachedRecipe.value();
            if (candidate.matches(input, level) && candidate.matchesFluid(inputTank.getFluid())) {
                return candidate;
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        Optional<RecipeHolder<EntropyReversalRecipe>> found = level.getRecipeManager()
                .getRecipesFor(ERRecipes.ENTROPY_REVERSAL_TYPE.get(), input, level)
                .stream()
                .filter(h -> h.value().matchesFluid(inputTank.getFluid()))
                .findFirst();
        cachedRecipe = found.orElse(null);
        return cachedRecipe != null ? cachedRecipe.value() : null;
    }

    private boolean canAcceptAllOutputs(List<ChanceOutput> outputs) {
        List<ItemStack> sim = new ArrayList<>(2);
        sim.add(inventory.getStackInSlot(OUTPUT_SLOT_0).copy());
        sim.add(inventory.getStackInSlot(OUTPUT_SLOT_1).copy());
        for (ChanceOutput out : outputs) {
            ItemStack toInsert = out.stack().copy();
            if (toInsert.isEmpty()) continue;
            if (!simulateInsert(sim, toInsert)) return false;
        }
        return true;
    }

    private boolean simulateInsert(List<ItemStack> slots, ItemStack stack) {
        int remaining = stack.getCount();
        int maxStack = stack.getMaxStackSize();
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            ItemStack ex = slots.get(i);
            if (!ex.isEmpty() && ItemStack.isSameItemSameComponents(ex, stack)) {
                int space = maxStack - ex.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining);
                    ex.grow(moved);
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

    private void completeRecipe(Level level, EntropyReversalRecipe recipe) {
        for (IngredientWithCount req : recipe.inputs()) {
            int remaining = req.count();
            for (int slot = INPUT_SLOT_0; slot <= INPUT_SLOT_3 && remaining > 0; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (!stack.isEmpty() && req.ingredient().test(stack)) {
                    int take = Math.min(remaining, stack.getCount());
                    inventory.extractItem(slot, take, false);
                    remaining -= take;
                }
            }
        }
        if (!recipe.fluidInput().isEmpty()) {
            inputTank.drain(recipe.fluidInput().getAmount(), IFluidHandler.FluidAction.EXECUTE);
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
            ItemStack ex = inventory.getStackInSlot(slot);
            if (!ex.isEmpty() && ItemStack.isSameItemSameComponents(ex, remaining)) {
                int space = remaining.getMaxStackSize() - ex.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining.getCount());
                    ex.grow(moved);
                    inventory.setStackInSlot(slot, ex);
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
        tag.put("InputTank", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("ActiveBatch", activeBatch);
        tag.putBoolean("Formed", formed);
        tag.putInt("MachineState", machineState.ordinal());
        upgrades.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        if (tag.contains("InputTank")) inputTank.readFromNBT(registries, tag.getCompound("InputTank"));
        this.progress = tag.getInt("Progress");
        this.maxProgress = tag.getInt("MaxProgress");
        this.activeBatch = Math.max(1, tag.getInt("ActiveBatch"));
        this.formed = tag.getBoolean("Formed");
        this.machineState = MachineState.byOrdinal(tag.getInt("MachineState"));
        this.upgrades.load(tag);
        this.recipeDirty = true;
        this.checkCooldown = 0;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.entropy_reverser_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new EntropyReverserMenu(containerId, playerInventory, this, containerData);
    }
}
