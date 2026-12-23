package com.beyondentropy.entropicresearch.multiblock.distillation;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.port.EnergyPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.DistillationRecipe;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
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
 * Contrôleur de la Tour de distillation multiblock 3x5x3 (CHEM-03).
 * - Structure 3x5x3 en Revêtements d'acier industriel + Ports (Fluide E/S, Énergie, Item Sortie).
 * - Fractionne un fluide d'entrée en 2 fluides de sortie distincts + résidu solide optionnel.
 */
public final class DistillationTowerBlockEntity extends BlockEntity implements MenuProvider, IUpgradeableMachine {
    public static final String MULTIBLOCK_ID = "distillation_tower";

    public static final int OUTPUT_SLOT = 0;
    public static final int FLUID_CAPACITY = 16_000;
    private static final int STRUCTURE_CHECK_INTERVAL = 40;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_IN_FLUID = 2;
    public static final int DATA_OUT0_FLUID = 3;
    public static final int DATA_OUT1_FLUID = 4;
    public static final int DATA_FORMED = 5;
    public static final int DATA_STATE = 6;
    public static final int DATA_ENERGY_PCT = 7;
    public static final int DATA_COUNT = 8;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "SSS",
                    "SSS",
                    "SSS"
            )
            .layer(
                    "SCS",
                    "S S",
                    "SSS"
            )
            .layer(
                    "SSS",
                    "S S",
                    "SSS"
            )
            .layer(
                    "SSS",
                    "S S",
                    "SSS"
            )
            .layer(
                    "SSS",
                    "SSS",
                    "SSS"
            )
            .where('S', DistillationTowerBlockEntity::isValidWallBlock, "Industrial Steel Casing / Port")
            .where(' ', BlockState::isAir, "Air")
            .build();

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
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

    private final FluidTank outTank0 = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final FluidTank outTank1 = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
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
    private RecipeHolder<DistillationRecipe> cachedRecipe;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_IN_FLUID -> inputTank.getFluidAmount();
                case DATA_OUT0_FLUID -> outTank0.getFluidAmount();
                case DATA_OUT1_FLUID -> outTank1.getFluidAmount();
                case DATA_FORMED -> formed ? 1 : 0;
                case DATA_STATE -> machineState.ordinal();
                case DATA_ENERGY_PCT -> cachedEnergyPct;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_FORMED -> formed = value != 0;
                case DATA_STATE -> machineState = MachineState.byOrdinal(value);
                case DATA_ENERGY_PCT -> cachedEnergyPct = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public DistillationTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.DISTILLATION_TOWER.get(), pos, state);
    }

    private static boolean isValidWallBlock(BlockState state) {
        return state.is(ERBlocks.INDUSTRIAL_STEEL_CASING.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.FLUID_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get());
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

        DistillationRecipe recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(recipe.durationTicks());

        if (!canAcceptOutputs(recipe)) {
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
                if (!recipe.matchesFluid(inputTank.getFluid()) || !canAcceptOutputs(recipe)) {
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

    private int computeParallelBatch(DistillationRecipe recipe) {
        int available = upgrades.maxParallel();
        if (available <= 1) return 1;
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
        // 1. Tirer le fluide depuis les FLUID_INPUT ports
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof FluidPortBlockEntity fp
                    && fp.getMode() == FluidPortBlockEntity.FluidPortMode.FLUID_INPUT) {
                FluidStack sim = fp.getInternalTank().drain(1000, IFluidHandler.FluidAction.SIMULATE);
                if (!sim.isEmpty()) {
                    int accepted = inputTank.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                    if (accepted > 0) {
                        fp.getInternalTank().drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }

        // 2. Pousser les 2 fractions fluides vers les FLUID_OUTPUT ports (en séparant proprement par fluide)
        pushFluidToPorts(level, outTank0);
        pushFluidToPorts(level, outTank1);

        // 3. Pousser les résidus solides vers les ITEM_OUTPUT ports
        ItemStack outItem = inventory.getStackInSlot(OUTPUT_SLOT);
        if (!outItem.isEmpty()) {
            for (BlockPos p : structurePositions) {
                if (level.getBlockEntity(p) instanceof MultiblockPortBlockEntity ip
                        && ip.getMode() == MultiblockPortBlockEntity.PortMode.ITEM_OUTPUT) {
                    ItemStack rem = ItemHandlerHelper.insertItemStacked(ip.getInternalInventory(), outItem.copy(), false);
                    inventory.setStackInSlot(OUTPUT_SLOT, rem);
                    if (rem.isEmpty()) {
                        break;
                    }
                    outItem = rem;
                }
            }
        }
    }

    private void pushFluidToPorts(Level level, FluidTank sourceTank) {
        if (sourceTank.isEmpty()) {
            return;
        }
        // Passe 1 : privilégier un port qui contient déjà le même fluide
        for (BlockPos p : structurePositions) {
            if (sourceTank.isEmpty()) return;
            if (level.getBlockEntity(p) instanceof FluidPortBlockEntity fp
                    && fp.getMode() == FluidPortBlockEntity.FluidPortMode.FLUID_OUTPUT) {
                FluidStack existing = fp.getInternalTank().getFluid();
                if (!existing.isEmpty() && FluidStack.isSameFluidSameComponents(existing, sourceTank.getFluid())) {
                    FluidStack sim = sourceTank.drain(1000, IFluidHandler.FluidAction.SIMULATE);
                    int moved = fp.getInternalTank().fill(sim, IFluidHandler.FluidAction.EXECUTE);
                    if (moved > 0) sourceTank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
                }
            }
        }
        // Passe 2 : sinon remplir un port fluide de sortie vide
        for (BlockPos p : structurePositions) {
            if (sourceTank.isEmpty()) return;
            if (level.getBlockEntity(p) instanceof FluidPortBlockEntity fp
                    && fp.getMode() == FluidPortBlockEntity.FluidPortMode.FLUID_OUTPUT
                    && fp.getInternalTank().isEmpty()) {
                FluidStack sim = sourceTank.drain(1000, IFluidHandler.FluidAction.SIMULATE);
                int moved = fp.getInternalTank().fill(sim, IFluidHandler.FluidAction.EXECUTE);
                if (moved > 0) sourceTank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
            }
        }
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
        if (total < required) {
            return false;
        }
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
    private DistillationRecipe resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            if (cachedRecipe.value().matchesFluid(inputTank.getFluid())) {
                return cachedRecipe.value();
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        MachineRecipeInput emptyInput = new MachineRecipeInput(List.of());
        Optional<RecipeHolder<DistillationRecipe>> found = level.getRecipeManager()
                .getRecipesFor(ERRecipes.DISTILLATION_TYPE.get(), emptyInput, level)
                .stream()
                .filter(h -> h.value().matchesFluid(inputTank.getFluid()))
                .findFirst();
        cachedRecipe = found.orElse(null);
        return cachedRecipe != null ? cachedRecipe.value() : null;
    }

    private boolean canAcceptOutputs(DistillationRecipe recipe) {
        List<FluidStack> fluids = recipe.fluidOutputs();
        if (!fluids.isEmpty()) {
            if (outTank0.fill(fluids.get(0), IFluidHandler.FluidAction.SIMULATE) < fluids.get(0).getAmount()) {
                return false;
            }
        }
        if (fluids.size() > 1) {
            if (outTank1.fill(fluids.get(1), IFluidHandler.FluidAction.SIMULATE) < fluids.get(1).getAmount()) {
                return false;
            }
        }
        ItemStack current = inventory.getStackInSlot(OUTPUT_SLOT).copy();
        for (ChanceOutput out : recipe.itemOutputs()) {
            ItemStack toInsert = out.stack();
            if (toInsert.isEmpty()) continue;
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

    private void completeRecipe(Level level, DistillationRecipe recipe) {
        inputTank.drain(recipe.fluidInput().getAmount(), IFluidHandler.FluidAction.EXECUTE);
        List<FluidStack> fluids = recipe.fluidOutputs();
        if (!fluids.isEmpty()) {
            outTank0.fill(fluids.get(0), IFluidHandler.FluidAction.EXECUTE);
        }
        if (fluids.size() > 1) {
            outTank1.fill(fluids.get(1), IFluidHandler.FluidAction.EXECUTE);
        }
        for (ChanceOutput out : recipe.itemOutputs()) {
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
        tag.put("OutTank0", outTank0.writeToNBT(registries, new CompoundTag()));
        tag.put("OutTank1", outTank1.writeToNBT(registries, new CompoundTag()));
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
        if (tag.contains("OutTank0")) outTank0.readFromNBT(registries, tag.getCompound("OutTank0"));
        if (tag.contains("OutTank1")) outTank1.readFromNBT(registries, tag.getCompound("OutTank1"));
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
        return Component.translatable("block.entropic_research.distillation_tower_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DistillationTowerMenu(containerId, playerInventory, this, containerData);
    }
}
