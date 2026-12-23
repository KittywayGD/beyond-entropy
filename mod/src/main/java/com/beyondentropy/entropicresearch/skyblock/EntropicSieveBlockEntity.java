package com.beyondentropy.entropicresearch.skyblock;

import com.beyondentropy.entropicresearch.machine.MachineEnergyStorage;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.beyondentropy.entropicresearch.recipe.SieveRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Tamis entropique T0 -> T3 :
 * - Mode manuel : clic droit avec Terre / Gravier / Sable / Poussière minérale / Soul Sand -> tamisage instantané.
 * - Mode automatisé : alimenté en FE (20 FE/t) + entonnoir/tuyau en entrée + coffre/tuyau en dessous/côté.
 */
public final class EntropicSieveBlockEntity extends BlockEntity implements IUpgradeableMachine {
    public static final int ENERGY_CAPACITY = 64_000;
    public static final int ENERGY_MAX_RECEIVE = 4_096;

    private final ItemStackHandler input = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            recipeDirty = true;
            setChanged();
        }
    };

    private final MachineEnergyStorage energy = new MachineEnergyStorage(
            ENERGY_CAPACITY,
            ENERGY_MAX_RECEIVE,
            0,
            this::setChanged
    );
    private final List<ItemStack> pendingOutputs = new ArrayList<>();

    private int progress = 0;
    private int maxProgress = 0;
    private int activeBatch = 1;
    private MachineState machineState = MachineState.IDLE;
    private final MachineUpgradeContainer upgrades = new MachineUpgradeContainer();
    private long lastManualSiftTick = -10L;

    private boolean recipeDirty = true;
    private long cachedEpoch = -1L;
    @Nullable
    private RecipeHolder<SieveRecipe> cachedRecipe;

    public EntropicSieveBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.ENTROPIC_SIEVE.get(), pos, state);
    }

    public IItemHandler getItemHandler(@Nullable Direction side) {
        return input;
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return energy;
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

    public int getEnergyStored() {
        return energy.getEnergyStored();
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

    /**
     * Tamisage manuel au clic droit (T0) : consomme 1 bloc tenu en main et éjecte les drops juste au-dessus du tamis.
     */
    public boolean tryManualSift(ServerLevel level, ItemStack heldStack, boolean creative) {
        if (heldStack.isEmpty()) {
            return false;
        }
        long now = level.getGameTime();
        if (now - lastManualSiftTick < 3L) {
            return true;
        }

        MachineRecipeInput single = new MachineRecipeInput(List.of(heldStack));
        Optional<RecipeHolder<SieveRecipe>> recipeOpt = level.getRecipeManager()
                .getRecipeFor(ERRecipes.SIEVE_TYPE.get(), single, level);
        if (recipeOpt.isEmpty()) {
            return false;
        }

        lastManualSiftTick = now;
        SieveRecipe recipe = recipeOpt.get().value();
        BlockState particleState = (heldStack.getItem() instanceof BlockItem bi)
                ? bi.getBlock().defaultBlockState()
                : Blocks.GRAVEL.defaultBlockState();

        if (!creative) {
            heldStack.shrink(1);
        }

        List<ItemStack> drops = rollOutputs(level, recipe);
        for (ItemStack drop : drops) {
            ItemEntity entity = new ItemEntity(
                    level,
                    worldPosition.getX() + 0.5,
                    worldPosition.getY() + 1.02,
                    worldPosition.getZ() + 0.5,
                    drop
            );
            entity.setDeltaMovement(
                    (level.random.nextDouble() - 0.5) * 0.12,
                    0.18,
                    (level.random.nextDouble() - 0.5) * 0.12
            );
            level.addFreshEntity(entity);
        }

        level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, particleState),
                worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.85,
                worldPosition.getZ() + 0.5,
                10,
                0.28,
                0.1,
                0.28,
                0.04
        );
        level.playSound(null, worldPosition, SoundEvents.SAND_STEP, SoundSource.BLOCKS, 0.7F, 1.15F);
        return true;
    }

    /**
     * Tamisage automatisé (T0/T1+) : consomme les blocs insérés dans le slot d'entrée + 20 FE/t et pousse les drops
     * dans un inventaire adjacent (en priorité dessous, puis les 4 côtés).
     */
    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        List<IItemHandler> targets = findOutputTargets(level, pos);
        if (!pendingOutputs.isEmpty()) {
            if (!targets.isEmpty()) {
                flushPendingOutputs(targets);
            }
            if (!pendingOutputs.isEmpty()) {
                machineState = MachineState.BLOCKED_OUTPUT;
                return;
            }
        }

        ItemStack stack = input.getStackInSlot(0);
        if (stack.isEmpty()) {
            resetProgress();
            machineState = MachineState.IDLE;
            return;
        }

        SieveRecipe recipe = resolveRecipe(level, stack);
        if (recipe == null) {
            resetProgress();
            machineState = MachineState.IDLE;
            return;
        }

        if (targets.isEmpty()) {
            machineState = MachineState.BLOCKED_OUTPUT;
            return;
        }

        maxProgress = upgrades.effectiveDuration(Math.max(1, recipe.durationTicks()));
        int availableBatch = Math.max(1, Math.min(upgrades.maxParallel(), stack.getCount()));
        int batch = (progress == 0) ? availableBatch : Math.min(activeBatch, availableBatch);
        int feCost = upgrades.effectiveEnergy(recipe.energyPerTick(), batch);
        if (!energy.hasEnergy(feCost)) {
            if (progress == 0 && batch > 1) {
                int affordable = findAffordableBatch(recipe.energyPerTick(), batch);
                if (affordable > 0) {
                    batch = affordable;
                    feCost = upgrades.effectiveEnergy(recipe.energyPerTick(), batch);
                } else {
                    machineState = MachineState.NO_ENERGY;
                    return;
                }
            } else {
                machineState = MachineState.NO_ENERGY;
                return;
            }
        }

        activeBatch = batch;
        energy.consumeInternal(feCost);
        progress++;
        machineState = MachineState.WORKING;

        if (progress >= maxProgress) {
            progress = 0;
            int maxExec = Math.max(1, activeBatch);
            activeBatch = 1;
            for (int i = 0; i < maxExec; i++) {
                if (!pendingOutputs.isEmpty()) {
                    machineState = MachineState.BLOCKED_OUTPUT;
                    break;
                }
                ItemStack cur = input.getStackInSlot(0);
                if (cur.isEmpty() || !recipe.matches(new MachineRecipeInput(List.of(cur)), level)) {
                    break;
                }
                input.extractItem(0, 1, false);
                List<ItemStack> drops = rollOutputs(serverLevel, recipe);
                for (ItemStack drop : drops) {
                    ItemStack remaining = drop;
                    for (IItemHandler handler : targets) {
                        remaining = ItemHandlerHelper.insertItemStacked(handler, remaining, false);
                        if (remaining.isEmpty()) break;
                    }
                    if (!remaining.isEmpty()) {
                        pendingOutputs.add(remaining.copy());
                    }
                }
                if (!pendingOutputs.isEmpty()) {
                    machineState = MachineState.BLOCKED_OUTPUT;
                    break;
                }
            }
            setChanged();
        }
    }

    private int findAffordableBatch(int baseEnergyPerTick, int maxBatch) {
        for (int b = maxBatch; b >= 1; b--) {
            if (energy.hasEnergy(upgrades.effectiveEnergy(baseEnergyPerTick, b))) {
                return b;
            }
        }
        return 0;
    }

    private void flushPendingOutputs(List<IItemHandler> targets) {
        boolean changed = false;
        var it = pendingOutputs.iterator();
        while (it.hasNext()) {
            ItemStack pending = it.next();
            if (pending.isEmpty()) {
                it.remove();
                changed = true;
                continue;
            }
            int before = pending.getCount();
            ItemStack remaining = pending;
            for (IItemHandler handler : targets) {
                remaining = ItemHandlerHelper.insertItemStacked(handler, remaining, false);
                if (remaining.isEmpty()) break;
            }
            if (remaining.isEmpty()) {
                it.remove();
                changed = true;
            } else if (remaining.getCount() != before) {
                pending.setCount(remaining.getCount());
                changed = true;
            }
        }
        if (changed) {
            setChanged();
        }
    }

    private List<IItemHandler> findOutputTargets(Level level, BlockPos pos) {
        List<IItemHandler> targets = new ArrayList<>(5);
        Direction[] order = {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        for (Direction dir : order) {
            BlockPos adj = pos.relative(dir);
            if (level.getBlockEntity(adj) instanceof EntropicSieveBlockEntity) {
                continue;
            }
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, dir.getOpposite());
            if (handler != null) {
                targets.add(handler);
            }
        }
        return targets;
    }

    private List<ItemStack> rollOutputs(ServerLevel level, SieveRecipe recipe) {
        List<ItemStack> rolled = new ArrayList<>();
        for (ChanceOutput out : recipe.outputs()) {
            ItemStack res = out.roll(level.random);
            if (!res.isEmpty()) {
                rolled.add(res);
            }
        }
        return rolled;
    }

    @Nullable
    private SieveRecipe resolveRecipe(Level level, ItemStack stack) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        MachineRecipeInput mri = new MachineRecipeInput(List.of(stack));
        if (!recipeDirty && cachedEpoch == epoch && cachedRecipe != null && cachedRecipe.value().matches(mri, level)) {
            return cachedRecipe.value();
        }
        recipeDirty = false;
        cachedEpoch = epoch;
        cachedRecipe = level.getRecipeManager().getRecipeFor(ERRecipes.SIEVE_TYPE.get(), mri, level).orElse(null);
        return cachedRecipe != null ? cachedRecipe.value() : null;
    }

    private void resetProgress() {
        progress = 0;
        maxProgress = 0;
        activeBatch = 1;
    }

    public void dropContents(Level level, BlockPos pos) {
        List<ItemStack> upgDrops = upgrades.toItemStacks();
        SimpleContainer c = new SimpleContainer(1 + upgDrops.size() + pendingOutputs.size());
        c.setItem(0, input.getStackInSlot(0));
        for (int i = 0; i < upgDrops.size(); i++) {
            c.setItem(1 + i, upgDrops.get(i));
        }
        int base = 1 + upgDrops.size();
        for (int i = 0; i < pendingOutputs.size(); i++) {
            c.setItem(base + i, pendingOutputs.get(i));
        }
        pendingOutputs.clear();
        upgrades.clear();
        Containers.dropContents(level, pos, c);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Input", input.serializeNBT(registries));
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("ActiveBatch", activeBatch);
        upgrades.save(tag);
        if (!pendingOutputs.isEmpty()) {
            ListTag pendingTag = new ListTag();
            for (ItemStack stack : pendingOutputs) {
                if (!stack.isEmpty()) {
                    pendingTag.add(stack.save(registries));
                }
            }
            tag.put("PendingOutputs", pendingTag);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Input")) input.deserializeNBT(registries, tag.getCompound("Input"));
        if (tag.contains("Energy")) {
            energy.setEnergy(tag.getInt("Energy"));
        }
        progress = tag.getInt("Progress");
        maxProgress = tag.getInt("MaxProgress");
        activeBatch = Math.max(1, tag.getInt("ActiveBatch"));
        upgrades.load(tag);
        pendingOutputs.clear();
        if (tag.contains("PendingOutputs", Tag.TAG_LIST)) {
            ListTag pendingTag = tag.getList("PendingOutputs", Tag.TAG_COMPOUND);
            for (int i = 0; i < pendingTag.size(); i++) {
                ItemStack stack = ItemStack.parseOptional(registries, pendingTag.getCompound(i));
                if (!stack.isEmpty()) {
                    pendingOutputs.add(stack);
                }
            }
        }
        recipeDirty = true;
    }
}
