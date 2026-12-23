package com.beyondentropy.entropicresearch.multiblock.blastfurnace;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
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
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Contrôleur du Haut-Fourneau multiblock 3x3x3 (MACH-05..MACH-10, MACH-13, EARLY-08).
 * - Valide la structure sans scan à chaque tick (validation sur clic ou toutes les 40 ticks)
 * - Gère la chauffe (20 °C à 1600 °C) via combustible solide
 * - Tire automatiquement depuis les ItemInputPorts et pousse dans les ItemOutputPorts de la structure
 */
public final class BlastFurnaceControllerBlockEntity extends BlockEntity implements MenuProvider, IUpgradeableMachine {
    public static final String MULTIBLOCK_ID = "blast_furnace";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int FUEL_SLOT = 2;
    public static final int OUTPUT_SLOT = 3;
    public static final int SLOT_COUNT = 4;

    public static final int AMBIENT_TEMP = 20;
    public static final int MAX_TEMP = 1600;
    private static final int STRUCTURE_CHECK_INTERVAL = 40;

    public static final int DATA_PROGRESS = 0;
    public static final int DATA_MAX_PROGRESS = 1;
    public static final int DATA_TEMP = 2;
    public static final int DATA_BURN_TIME = 3;
    public static final int DATA_MAX_BURN_TIME = 4;
    public static final int DATA_FORMED = 5;
    public static final int DATA_STATE = 6;
    public static final int DATA_COUNT = 7;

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
            .where('F', BlastFurnaceControllerBlockEntity::isValidWallBlock, "Firebrick Casing / Port")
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

    private boolean formed = false;
    private int checkCooldown = 0;
    private List<BlockPos> structurePositions = List.of();

    private int temperature = AMBIENT_TEMP;
    private int burnTime = 0;
    private int maxBurnTime = 0;
    private boolean preheatRequested = false;
    private int progress = 0;
    private int maxProgress = 0;
    private int activeBatch = 1;
    private MachineState machineState = MachineState.IDLE;
    private final MachineUpgradeContainer upgrades = new MachineUpgradeContainer();

    private boolean recipeDirty = true;
    private long cachedEpoch = -1L;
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

    private static boolean isValidWallBlock(BlockState state) {
        return state.is(ERBlocks.FIREBRICK_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get());
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean isFormed() {
        return formed;
    }

    public int getTemperature() {
        return temperature;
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
            coolDown();
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE, false);
            return;
        }

        // 1. Synchroniser avec les ports d'entrée/sortie de la structure (toutes les 10 ticks pour limiter le coût)
        if ((level.getGameTime() % 10L) == 0L) {
            pullFromInputPorts(level);
            pushToOutputPorts(level);
        }

        // 2. Gestion du combustible et de la température
        BlastFurnaceRecipe pending = resolveActiveRecipe(level);
        boolean hasWork = pending != null && canAcceptOutputs(pending.outputs());
        if (burnTime > 0) {
            burnTime--;
            if (temperature < MAX_TEMP && (level.getGameTime() % 2L) == 0L) {
                temperature = Math.min(MAX_TEMP, temperature + 4);
            }
            if (temperature >= 1200) {
                preheatRequested = false;
            }
            setChanged();
        } else {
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

        // 3. Exécution de la recette
        BlastFurnaceRecipe recipe = resolveActiveRecipe(level);
        if (recipe == null) {
            resetProgress();
            updateState(level, pos, state, MachineState.IDLE, burnTime > 0);
            return;
        }

        this.maxProgress = upgrades.effectiveDuration(recipe.durationTicks());

        if (!canAcceptOutputs(recipe.outputs())) {
            updateState(level, pos, state, MachineState.BLOCKED_OUTPUT, burnTime > 0);
            return;
        }

        if (temperature < recipe.minTemperature()) {
            // Pas encore assez chaud : on conserve l'état NO_ENERGY (chauffe insuffisante) sans perdre le progrès
            updateState(level, pos, state, MachineState.NO_ENERGY, burnTime > 0);
            return;
        }

        int availableBatch = computeParallelBatch(recipe);
        int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
        activeBatch = batch;
        // Le parallélisme consomme un surcroît proportionnel de combustible lorsqu'il est actif
        if (burnTime > 0 && batch > 1) {
            burnTime = Math.max(0, burnTime - (batch - 1));
        }

        progress++;
        updateState(level, pos, state, MachineState.WORKING, true);

        if (progress >= maxProgress) {
            int maxExec = Math.max(1, activeBatch);
            for (int i = 0; i < maxExec; i++) {
                MachineRecipeInput in = new MachineRecipeInput(List.of(
                        inventory.getStackInSlot(INPUT_SLOT_0),
                        inventory.getStackInSlot(INPUT_SLOT_1)
                ));
                if (!recipe.matches(in, level) || !canAcceptOutputs(recipe.outputs())) {
                    break;
                }
                completeRecipe(level, recipe);
            }
            progress = 0;
            activeBatch = 1;
            recipeDirty = true;
            pushToOutputPorts(level);
        }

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

    @Override
    public MachineUpgradeContainer getUpgrades() {
        return upgrades;
    }

    @Override
    public void onUpgradesChanged() {
        this.recipeDirty = true;
        setChanged();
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

    private void pullFromInputPorts(Level level) {
        for (BlockPos structurePos : structurePositions) {
            if (!(level.getBlockEntity(structurePos) instanceof MultiblockPortBlockEntity port)) {
                continue;
            }
            if (port.getMode() != MultiblockPortBlockEntity.PortMode.ITEM_INPUT) {
                continue;
            }
            ItemStackHandler portInv = port.getInternalInventory();
            for (int slot = 0; slot < portInv.getSlots(); slot++) {
                ItemStack stack = portInv.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                int burn = stack.getBurnTime(RecipeType.SMELTING);
                ItemStack currentFuel = inventory.getStackInSlot(FUEL_SLOT);
                if (burn > 0 && (currentFuel.isEmpty() || (ItemStack.isSameItemSameComponents(currentFuel, stack) && currentFuel.getCount() < 16))) {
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
                ItemStack rem0 = inventory.insertItem(INPUT_SLOT_0, stack.copy(), false);
                if (rem0.getCount() != stack.getCount()) {
                    portInv.setStackInSlot(slot, rem0);
                    recipeDirty = true;
                } else {
                    ItemStack rem1 = inventory.insertItem(INPUT_SLOT_1, stack.copy(), false);
                    if (rem1.getCount() != stack.getCount()) {
                        portInv.setStackInSlot(slot, rem1);
                        recipeDirty = true;
                    }
                }
            }
        }
    }

    private void pushToOutputPorts(Level level) {
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            return;
        }
        for (BlockPos structurePos : structurePositions) {
            if (!(level.getBlockEntity(structurePos) instanceof MultiblockPortBlockEntity port)) {
                continue;
            }
            if (port.getMode() != MultiblockPortBlockEntity.PortMode.ITEM_OUTPUT) {
                continue;
            }
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(port.getInternalInventory(), output.copy(), false);
            inventory.setStackInSlot(OUTPUT_SLOT, remainder);
            if (remainder.isEmpty()) {
                return;
            }
            output = remainder;
        }
    }

    @Nullable
    private BlastFurnaceRecipe resolveActiveRecipe(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput input = new MachineRecipeInput(List.of(
                inventory.getStackInSlot(INPUT_SLOT_0),
                inventory.getStackInSlot(INPUT_SLOT_1)
        ));
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null) {
            if (cachedRecipe.value().matches(input, level)) {
                return cachedRecipe.value();
            }
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        Optional<RecipeHolder<BlastFurnaceRecipe>> found =
                level.getRecipeManager().getRecipeFor(ERRecipes.BLAST_FURNACE_TYPE.get(), input, level);
        cachedRecipe = found.orElse(null);
        return cachedRecipe != null ? cachedRecipe.value() : null;
    }

    private boolean canAcceptOutputs(List<ChanceOutput> outputs) {
        ItemStack simulated = inventory.getStackInSlot(OUTPUT_SLOT).copy();
        for (ChanceOutput out : outputs) {
            ItemStack toInsert = out.stack().copy();
            if (toInsert.isEmpty()) {
                continue;
            }
            if (simulated.isEmpty()) {
                simulated = toInsert;
            } else if (ItemStack.isSameItemSameComponents(simulated, toInsert)
                    && simulated.getCount() + toInsert.getCount() <= simulated.getMaxStackSize()) {
                simulated.grow(toInsert.getCount());
            } else {
                return false;
            }
        }
        return true;
    }

    private void completeRecipe(Level level, BlastFurnaceRecipe recipe) {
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
        for (ChanceOutput out : recipe.outputs()) {
            ItemStack rolled = out.roll(level.random);
            if (!rolled.isEmpty()) {
                inventory.insertItem(OUTPUT_SLOT, rolled, false);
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

    private void updateState(Level level, BlockPos pos, BlockState state, MachineState nextState, boolean lit) {
        if (this.machineState != nextState) {
            this.machineState = nextState;
            setChanged();
        }
        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != lit) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, lit), Block.UPDATE_CLIENTS);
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
        tag.putInt("Temperature", temperature);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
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
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.temperature = Math.max(AMBIENT_TEMP, tag.getInt("Temperature"));
        this.burnTime = tag.getInt("BurnTime");
        this.maxBurnTime = tag.getInt("MaxBurnTime");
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
        return Component.translatable("block.entropic_research.blast_furnace_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BlastFurnaceMenu(containerId, playerInventory, this, containerData);
    }
}
