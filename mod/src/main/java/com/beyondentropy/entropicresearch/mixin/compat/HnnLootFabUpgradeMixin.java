package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rend le Loot Fabricator de Hostile Neural Networks modulaire via les upgrades d'Entropic Research :
 * - Speed Upgrade (x1..x4) : jusqu'à x8 de vitesse (60 ticks -> ~8 ticks par cycle)
 * - Efficiency Upgrade (x1..x4) : jusqu'à -50 % de consommation FE/t
 * - Parallel Upgrade Mk.I..Mk.IV : jusqu'à x16 prédictions matérialisées par cycle
 * Persiste en NBT et s'affiche nativement dans Jade via {@link IUpgradeableMachine}.
 */
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.tile.LootFabTileEntity")
public abstract class HnnLootFabUpgradeMixin implements IUpgradeableMachine {
    @Shadow
    protected int runtime;

    @Shadow
    protected int currentSel;

    @Shadow
    protected abstract boolean insertInOutput(ItemStack stack, boolean sim);

    @Shadow
    public abstract IEnergyStorage getEnergy();

    @Unique
    private final MachineUpgradeContainer er$upgrades = new MachineUpgradeContainer();

    @Unique
    private float er$runtimeFrac = 0.0f;

    @Unique
    private int er$cycleMaxBatch = 0;

    @Unique
    private static volatile boolean er$initialized;
    @Unique
    private static volatile boolean er$failed;

    @Unique
    private static Method er$getInventory;
    @Unique
    private static Field er$redstoneStateField;
    @Unique
    private static Method er$redstoneMatches;
    @Unique
    private static Method er$getStoredModel;
    @Unique
    private static Method er$holderIsBound;
    @Unique
    private static Method er$holderGet;
    @Unique
    private static Method er$getSelectedDrop;
    @Unique
    private static Method er$fabDrops;
    @Unique
    private static Method er$advanceQueue;
    @Unique
    private static Method er$setEnergy;
    @Unique
    private static Field er$fabPowerCostField;

    @Override
    public MachineUpgradeContainer getUpgrades() {
        return er$upgrades;
    }

    @Override
    public void onUpgradesChanged() {
        ((BlockEntity) (Object) this).setChanged();
    }

    @Inject(
            method = "serverTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void entropic_research$upgradedServerTick(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!er$upgrades.hasAny()) {
            return;
        }
        if (!er$ensureReflection(this)) {
            return;
        }
        ci.cancel();
        try {
            IItemHandler inv = (IItemHandler) er$getInventory.invoke(this);
            ItemStack inputStack = inv.getStackInSlot(0);
            Object holder = er$getStoredModel.invoke(null, inputStack);
            if (!(Boolean) er$holderIsBound.invoke(holder)) {
                this.runtime = 0;
                this.er$runtimeFrac = 0.0f;
                this.er$cycleMaxBatch = 0;
                return;
            }
            Object dataModel = er$holderGet.invoke(holder);
            int sel = (Integer) er$getSelectedDrop.invoke(this, dataModel);
            if (this.currentSel != sel) {
                this.currentSel = sel;
                this.runtime = 0;
                this.er$runtimeFrac = 0.0f;
                this.er$cycleMaxBatch = 0;
                return;
            }
            if (sel == -1) {
                this.runtime = 0;
                this.er$runtimeFrac = 0.0f;
                this.er$cycleMaxBatch = 0;
                return;
            }

            Object rsState = er$redstoneStateField.get(this);
            boolean hasSignal = level.hasNeighborSignal(pos);
            if (!(Boolean) er$redstoneMatches.invoke(rsState, hasSignal)) {
                return;
            }

            BlockEntity self = (BlockEntity) (Object) this;
            int maxBatch = Math.max(1, Math.min(er$upgrades.maxParallel(), inputStack.getCount()));

            if (this.runtime >= 60) {
                int batch = this.er$cycleMaxBatch > 0 ? Math.min(this.er$cycleMaxBatch, maxBatch) : maxBatch;
                @SuppressWarnings("unchecked")
                List<ItemStack> drops = (List<ItemStack>) er$fabDrops.invoke(dataModel);
                int produced = 0;
                for (int i = 0; i < batch; i++) {
                    ItemStack curInput = inv.getStackInSlot(0);
                    if (curInput.isEmpty()) {
                        break;
                    }
                    int dropIdx = (Integer) er$getSelectedDrop.invoke(this, dataModel);
                    if (dropIdx < 0 || dropIdx >= drops.size()) {
                        break;
                    }
                    ItemStack out = drops.get(dropIdx).copy();
                    if (!this.insertInOutput(out, true)) {
                        break;
                    }
                    this.insertInOutput(out, false);
                    curInput.shrink(1);
                    er$advanceQueue.invoke(this, holder);
                    produced++;
                }
                if (produced > 0) {
                    this.runtime = 0;
                    this.er$runtimeFrac = 0.0f;
                    this.er$cycleMaxBatch = 0;
                    self.setChanged();
                }
                return;
            }

            IEnergyStorage energy = this.getEnergy();
            int baseCost = Math.max(1, er$fabPowerCostField.getInt(null));
            float speedMult = 1.0f + 1.75f * er$upgrades.speedCount();
            float effMult = Math.max(0.50f, 1.0f - 0.125f * er$upgrades.efficiencyCount());
            int singleCost = Math.max(1, Math.round(baseCost * speedMult * effMult));
            int stored = energy.getEnergyStored();
            int affordable = stored / singleCost;
            if (affordable < 1) {
                return;
            }
            if (this.runtime == 0 || this.er$cycleMaxBatch <= 0) {
                this.er$cycleMaxBatch = maxBatch;
            }
            int tickBatch = Math.min(this.er$cycleMaxBatch, Math.min(maxBatch, affordable));
            this.er$cycleMaxBatch = tickBatch;
            int cost = singleCost * tickBatch;
            er$setEnergy.invoke(energy, stored - cost);

            this.er$runtimeFrac += speedMult;
            int step = Math.max(1, (int) this.er$runtimeFrac);
            this.er$runtimeFrac -= step;
            this.runtime = Math.min(60, this.runtime + step);
            self.setChanged();
        } catch (Throwable t) {
            er$failed = true;
            EntropicResearch.LOGGER.error("[HnnLootFabUpgradeMixin] Upgraded tick failed, falling back to vanilla HNN", t);
        }
    }

    @Inject(
            method = "saveAdditional(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V",
            at = @At("TAIL")
    )
    private void entropic_research$saveUpgrades(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        er$upgrades.save(tag);
    }

    @Inject(
            method = "loadAdditional(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;)V",
            at = @At("TAIL")
    )
    private void entropic_research$loadUpgrades(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        er$upgrades.load(tag);
    }

    @Unique
    private static boolean er$ensureReflection(Object instance) {
        if (er$failed) {
            return false;
        }
        if (er$initialized) {
            return true;
        }
        synchronized (HnnLootFabUpgradeMixin.class) {
            if (er$failed) {
                return false;
            }
            if (er$initialized) {
                return true;
            }
            try {
                Class<?> tileClass = instance.getClass();
                ClassLoader cl = tileClass.getClassLoader();

                Method mGetInv = tileClass.getMethod("getInventory");
                Field fRs = tileClass.getDeclaredField("redstoneState");
                fRs.setAccessible(true);

                Class<?> rsClass = Class.forName("dev.shadowsoffire.hostilenetworks.util.RedstoneState", false, cl);
                Method mRsMatches = rsClass.getMethod("matches", boolean.class);

                Class<?> dmItemClass = Class.forName("dev.shadowsoffire.hostilenetworks.item.DataModelItem", false, cl);
                Method mStoredModel = dmItemClass.getMethod("getStoredModel", ItemStack.class);

                Class<?> holderClass = Class.forName("dev.shadowsoffire.placebo.reload.DynamicHolder", false, cl);
                Method mIsBound = holderClass.getMethod("isBound");
                Method mGet = holderClass.getMethod("get");

                Class<?> dmClass = Class.forName("dev.shadowsoffire.hostilenetworks.data.DataModel", false, cl);
                Method mSelectedDrop = tileClass.getMethod("getSelectedDrop", dmClass);
                Method mFabDrops = dmClass.getMethod("fabDrops");

                Method mAdvanceQueue = tileClass.getDeclaredMethod("advanceQueue", holderClass);
                mAdvanceQueue.setAccessible(true);

                Class<?> energyClass = Class.forName("dev.shadowsoffire.placebo.cap.ModifiableEnergyStorage", false, cl);
                Method mSetEnergy = energyClass.getMethod("setEnergy", int.class);

                Class<?> cfgClass = Class.forName("dev.shadowsoffire.hostilenetworks.HostileConfig", false, cl);
                Field fPowerCost = cfgClass.getField("fabPowerCost");

                er$getInventory = mGetInv;
                er$redstoneStateField = fRs;
                er$redstoneMatches = mRsMatches;
                er$getStoredModel = mStoredModel;
                er$holderIsBound = mIsBound;
                er$holderGet = mGet;
                er$getSelectedDrop = mSelectedDrop;
                er$fabDrops = mFabDrops;
                er$advanceQueue = mAdvanceQueue;
                er$setEnergy = mSetEnergy;
                er$fabPowerCostField = fPowerCost;
                er$initialized = true;
                return true;
            } catch (Throwable t) {
                er$failed = true;
                EntropicResearch.LOGGER.error("[HnnLootFabUpgradeMixin] Unable to initialize HNN reflection handles", t);
                return false;
            }
        }
    }
}
