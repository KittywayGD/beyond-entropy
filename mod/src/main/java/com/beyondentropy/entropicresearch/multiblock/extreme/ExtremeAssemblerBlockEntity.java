package com.beyondentropy.entropicresearch.multiblock.extreme;

import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.SidedItemHandler;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.port.EnergyPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Assembleur Transfini 5x5x5 (T10) — automatise nativement toutes les tables Re:Avaritia (T1 3x3 -> T4 Extreme 9x9)
 * directement avec des Processing Patterns AE2 (36 slots d'entrée + auto-push de la sortie vers le Pattern Provider).
 */
public final class ExtremeAssemblerBlockEntity extends BlockEntity implements MenuProvider, IUpgradeableMachine {
    public static final String MULTIBLOCK_ID = "extreme_assembler";

    public static final int INPUT_SLOT_COUNT = 36;
    public static final int OUTPUT_SLOT_0 = 36;
    public static final int OUTPUT_SLOT_1 = 37;
    public static final int SLOT_COUNT = 38;
    private static final int STRUCTURE_CHECK_INTERVAL = 40;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_ENERGY_PCT = 2;
    public static final int DATA_FORMED = 3;
    public static final int DATA_STATE = 4;
    public static final int DATA_COUNT = 5;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "WSSSW",
                    "SSSSS",
                    "SSSSS",
                    "SSSSS",
                    "WSSSW"
            )
            .layer(
                    "WSCSW",
                    "G   G",
                    "G   G",
                    "G   G",
                    "WSSSW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G X G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G   G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WSSSW",
                    "SGGGS",
                    "SGGGS",
                    "SGGGS",
                    "WSSSW"
            )
            .where('S', ExtremeAssemblerBlockEntity::isValidSolidWall, "Radiation-Shielded Casing / Port")
            .where('W', ExtremeAssemblerBlockEntity::isValidPrecisionPillar, "Cleanroom Casing / Port")
            .where('G', ExtremeAssemblerBlockEntity::isValidWindowOrWall, "Arcane Glass / Casing / Port")
            .where('X', state -> state.is(ERBlocks.EXTREME_ASSEMBLY_CORE.get()), "Transfinite Assembly Core")
            .where(' ', BlockState::isAir, "Air (Transfinite Matrix Cavity)")
            .build();

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        protected void onContentsChanged(int slot) {
            if (slot < INPUT_SLOT_COUNT) {
                recipeDirty = true;
            }
            setChanged();
        }
    };

    private final ItemStackHandler filterInventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            recipeDirty = true;
            setChanged();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    private final IItemHandler automationHandler = new SidedItemHandler(inventory, INPUT_SLOT_COUNT);

    private boolean formed = false;
    private int checkCooldown = 0;
    private List<BlockPos> structurePositions = List.of();
    private Set<BlockPos> structurePosSet = Set.of();

    private int progress = 0;
    private int maxProgress = 0;
    private int activeBatch = 1;
    private int cachedEnergyPct = 0;
    private MachineState machineState = MachineState.IDLE;
    private final MachineUpgradeContainer upgrades = new MachineUpgradeContainer();

    private boolean recipeDirty = true;
    private long cachedEpoch = -1L;
    @Nullable
    private ExternalRecipeBridge.ExtremeTableEntry cachedRecipe;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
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

    public ExtremeAssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.EXTREME_ASSEMBLER.get(), pos, state);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.SHIELDED_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get());
    }

    public static boolean isValidPrecisionPillar(BlockState state) {
        return state.is(ERBlocks.CLEANROOM_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.ARCANE_GLASS.get()) || isValidSolidWall(state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ItemStackHandler getFilterInventory() {
        return filterInventory;
    }

    @Nullable
    public IItemHandler getAutomationItemHandler(@Nullable Direction side) {
        return formed ? automationHandler : null;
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
        this.structurePosSet = new HashSet<>(result.structurePositions());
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
            syncPortsAndPushOutputs(level, pos);
            updateEnergyPercent(level);
        }

        ExternalRecipeBridge.ExtremeTableEntry recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(recipe.durationTicks());

        if (!canAcceptOutput(recipe.result())) {
            updateState(level, pos, state, MachineState.BLOCKED_OUTPUT);
            return;
        }

        int availableBatch = ExternalRecipeBridge.computeMaxBatch(
                recipe.requirements(), inventory, INPUT_SLOT_COUNT, upgrades.maxParallel());
        if (availableBatch <= 0) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE);
            return;
        }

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
                if (!ExternalRecipeBridge.matchesAll(recipe.requirements(), inventory, INPUT_SLOT_COUNT)
                        || !canAcceptOutput(recipe.result())) {
                    break;
                }
                ExternalRecipeBridge.consumeRequirements(recipe.requirements(), inventory, INPUT_SLOT_COUNT);
                insertIntoOutputs(recipe.result().copy());
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            syncPortsAndPushOutputs(level, pos);
        }

        setChanged();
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

    private void syncPortsAndPushOutputs(Level level, BlockPos pos) {
        // 1. Tirer depuis les Item Input Ports de la structure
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

        // 2. Pousser les sorties vers les Item Output Ports de la structure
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

        // 3. Auto-push direct vers un Pattern Provider AE2 ou inventaire externe collé au Contrôleur
        for (int outSlot = OUTPUT_SLOT_0; outSlot <= OUTPUT_SLOT_1; outSlot++) {
            ItemStack out = inventory.getStackInSlot(outSlot);
            if (out.isEmpty()) continue;
            for (Direction dir : Direction.values()) {
                BlockPos adj = pos.relative(dir);
                if (structurePosSet.contains(adj)) {
                    continue;
                }
                IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, dir.getOpposite());
                if (target != null) {
                    ItemStack rem = ItemHandlerHelper.insertItemStacked(target, out.copy(), false);
                    inventory.setStackInSlot(outSlot, rem);
                    if (rem.isEmpty()) break;
                    out = rem;
                }
            }
        }
    }

    private ItemStack tryInsertIntoInputs(ItemStack stack) {
        for (int slot = 0; slot < INPUT_SLOT_COUNT; slot++) {
            ItemStack existing = inventory.getStackInSlot(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
                stack = inventory.insertItem(slot, stack, false);
                if (stack.isEmpty()) return ItemStack.EMPTY;
            }
        }
        for (int slot = 0; slot < INPUT_SLOT_COUNT; slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                stack = inventory.insertItem(slot, stack, false);
                if (stack.isEmpty()) return ItemStack.EMPTY;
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

    private long getTotalStructureEnergy(Level level) {
        long total = 0;
        for (BlockPos p : structurePositions) {
            if (level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                total += ep.getEnergyStored();
            }
        }
        return total;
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

    private boolean consumeStructureEnergy(Level level, int required) {
        if (getTotalStructureEnergy(level) < required) {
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
    private ExternalRecipeBridge.ExtremeTableEntry resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        ItemStack filter = filterInventory.getStackInSlot(0);
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            if ((filter.isEmpty() || ItemStack.isSameItem(cachedRecipe.result(), filter))
                    && ExternalRecipeBridge.matchesAll(cachedRecipe.requirements(), inventory, INPUT_SLOT_COUNT)) {
                return cachedRecipe;
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        cachedRecipe = ExternalRecipeBridge.findMatchingExtreme(level, inventory, INPUT_SLOT_COUNT, filter);
        return cachedRecipe;
    }

    private boolean canAcceptOutput(ItemStack stack) {
        if (stack.isEmpty()) return true;
        List<ItemStack> sim = new ArrayList<>(2);
        sim.add(inventory.getStackInSlot(OUTPUT_SLOT_0).copy());
        sim.add(inventory.getStackInSlot(OUTPUT_SLOT_1).copy());
        int remaining = stack.getCount();
        int maxStack = stack.getMaxStackSize();
        for (ItemStack ex : sim) {
            if (!ex.isEmpty() && ItemStack.isSameItemSameComponents(ex, stack)) {
                int space = maxStack - ex.getCount();
                if (space > 0) {
                    remaining -= Math.min(space, remaining);
                }
            }
            if (remaining <= 0) return true;
        }
        for (ItemStack ex : sim) {
            if (ex.isEmpty()) {
                remaining -= Math.min(maxStack, remaining);
            }
            if (remaining <= 0) return true;
        }
        return remaining <= 0;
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
        SimpleContainer container = new SimpleContainer(inventory.getSlots() + 1 + upgDrops.size());
        for (int i = 0; i < inventory.getSlots(); i++) {
            container.setItem(i, inventory.getStackInSlot(i));
        }
        container.setItem(inventory.getSlots(), filterInventory.getStackInSlot(0));
        for (int i = 0; i < upgDrops.size(); i++) {
            container.setItem(inventory.getSlots() + 1 + i, upgDrops.get(i));
        }
        upgrades.clear();
        Containers.dropContents(level, pos, container);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Filter", filterInventory.serializeNBT(registries));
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
        if (tag.contains("Filter")) filterInventory.deserializeNBT(registries, tag.getCompound("Filter"));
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
        return Component.translatable("block.entropic_research.extreme_assembler_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ExtremeAssemblerMenu(containerId, playerInventory, this, containerData);
    }
}
