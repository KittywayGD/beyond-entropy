package com.beyondentropy.entropicresearch.machine;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Configuration de sortie automatique par face relative (style Mekanism) pour les machines mono-bloc.
 * Encodée sur 7 bits dans un seul entier de {@code ContainerData} :
 * - bits 0..5 : faces relatives activées ({@link RelativeSide#bit()})
 * - bit 6 ({@code 0x40}) : interrupteur maître Auto-Output ON/OFF
 */
public final class AutoOutputConfig {
    public enum OutputKind {
        ITEMS("tooltip.entropic_research.auto_output.kind.items"),
        ITEMS_AND_FLUID("tooltip.entropic_research.auto_output.kind.items_and_fluid"),
        FLUID("tooltip.entropic_research.auto_output.kind.fluid"),
        ENERGY("tooltip.entropic_research.auto_output.kind.energy");

        private final String translationKey;

        OutputKind(String translationKey) {
            this.translationKey = translationKey;
        }

        public String translationKey() {
            return translationKey;
        }
    }

    public static final int ALL_SIDES_MASK = 0x3F;
    public static final int AUTO_ENABLED_BIT = 0x40;

    public static final int BUTTON_TOGGLE_AUTO = 10;
    public static final int BUTTON_TOGGLE_SIDE_BASE = 11; // 11..16
    public static final int BUTTON_CLEAR_SIDES = 17;
    public static final int BUTTON_ALL_SIDES = 18;

    private static final String TAG_ROOT = "AutoOutput";
    private static final String TAG_ENABLED = "Enabled";
    private static final String TAG_SIDES = "Sides";

    private int outputSideMask;
    private boolean autoOutputEnabled;

    private AutoOutputConfig(boolean autoOutputEnabled, int outputSideMask) {
        this.autoOutputEnabled = autoOutputEnabled;
        this.outputSideMask = outputSideMask & ALL_SIDES_MASK;
    }

    /**
     * Par défaut pour les machines de traitement d'objets : Auto-Output prêt (ON), aucune face activée.
     * Dès que le joueur active une face dans le panneau, la sortie démarre immédiatement.
     */
    public static AutoOutputConfig readyNoSides() {
        return new AutoOutputConfig(true, 0);
    }

    /**
     * Par défaut pour les générateurs / chaudières / turbines : Auto-Output ON sur toutes les faces
     * (compatibilité totale avec le comportement historique, tout en permettant de restreindre par face).
     */
    public static AutoOutputConfig allSidesEnabled() {
        return new AutoOutputConfig(true, ALL_SIDES_MASK);
    }

    public boolean isAutoOutputEnabled() {
        return autoOutputEnabled;
    }

    public void setAutoOutputEnabled(boolean enabled) {
        this.autoOutputEnabled = enabled;
    }

    public int getOutputSideMask() {
        return outputSideMask;
    }

    public boolean isSideEnabled(RelativeSide side) {
        return (outputSideMask & side.bit()) != 0;
    }

    public void setSideEnabled(RelativeSide side, boolean enabled) {
        if (enabled) {
            outputSideMask |= side.bit();
        } else {
            outputSideMask &= ~side.bit();
        }
    }

    public void toggleSide(RelativeSide side) {
        outputSideMask ^= side.bit();
    }

    public void clearSides() {
        outputSideMask = 0;
    }

    public void enableAllSides() {
        outputSideMask = ALL_SIDES_MASK;
    }

    public boolean hasActiveOutputs() {
        return autoOutputEnabled && outputSideMask != 0;
    }

    public List<RelativeSide> getEnabledSides() {
        List<RelativeSide> result = new ArrayList<>(6);
        for (RelativeSide side : RelativeSide.VALUES) {
            if (isSideEnabled(side)) {
                result.add(side);
            }
        }
        return result;
    }

    public int pack() {
        return (outputSideMask & ALL_SIDES_MASK) | (autoOutputEnabled ? AUTO_ENABLED_BIT : 0);
    }

    public void unpack(int packed) {
        this.outputSideMask = packed & ALL_SIDES_MASK;
        this.autoOutputEnabled = (packed & AUTO_ENABLED_BIT) != 0;
    }

    public static boolean isPackedAutoEnabled(int packed) {
        return (packed & AUTO_ENABLED_BIT) != 0;
    }

    public static boolean isPackedSideEnabled(int packed, RelativeSide side) {
        return (packed & side.bit()) != 0;
    }

    public static int sideButtonId(RelativeSide side) {
        return BUTTON_TOGGLE_SIDE_BASE + side.ordinal();
    }

    public static boolean isSideConfigButton(int buttonId) {
        return buttonId >= BUTTON_TOGGLE_AUTO && buttonId <= BUTTON_ALL_SIDES;
    }

    public boolean handleButton(int buttonId) {
        if (buttonId == BUTTON_TOGGLE_AUTO) {
            autoOutputEnabled = !autoOutputEnabled;
            return true;
        }
        if (buttonId >= BUTTON_TOGGLE_SIDE_BASE && buttonId < BUTTON_TOGGLE_SIDE_BASE + RelativeSide.VALUES.length) {
            toggleSide(RelativeSide.VALUES[buttonId - BUTTON_TOGGLE_SIDE_BASE]);
            return true;
        }
        if (buttonId == BUTTON_CLEAR_SIDES) {
            if (outputSideMask == 0) {
                return false;
            }
            clearSides();
            return true;
        }
        if (buttonId == BUTTON_ALL_SIDES) {
            if (outputSideMask == ALL_SIDES_MASK) {
                return false;
            }
            enableAllSides();
            return true;
        }
        return false;
    }

    public void save(CompoundTag parentTag) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(TAG_ENABLED, autoOutputEnabled);
        tag.putInt(TAG_SIDES, outputSideMask);
        parentTag.put(TAG_ROOT, tag);
    }

    public void load(CompoundTag parentTag) {
        if (parentTag.contains(TAG_ROOT)) {
            CompoundTag tag = parentTag.getCompound(TAG_ROOT);
            this.autoOutputEnabled = tag.getBoolean(TAG_ENABLED);
            this.outputSideMask = tag.getInt(TAG_SIDES) & ALL_SIDES_MASK;
        }
    }

    public boolean pushItems(
            Level level,
            BlockPos pos,
            Direction facing,
            ItemStackHandler inventory,
            int firstOutputSlot,
            int outputSlotCount
    ) {
        if (!hasActiveOutputs() || outputSlotCount <= 0) {
            return false;
        }
        boolean hasAnyItem = false;
        int endSlot = firstOutputSlot + outputSlotCount;
        for (int slot = firstOutputSlot; slot < endSlot; slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                hasAnyItem = true;
                break;
            }
        }
        if (!hasAnyItem) {
            return false;
        }

        boolean movedAny = false;
        for (RelativeSide side : RelativeSide.VALUES) {
            if (!isSideEnabled(side)) {
                continue;
            }
            Direction worldDir = side.toWorldDirection(facing);
            IItemHandler target = level.getCapability(
                    Capabilities.ItemHandler.BLOCK,
                    pos.relative(worldDir),
                    worldDir.getOpposite()
            );
            if (target == null) {
                continue;
            }
            boolean stillHasItems = false;
            for (int slot = firstOutputSlot; slot < endSlot; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(target, stack.copy(), false);
                if (remainder.getCount() != stack.getCount()) {
                    inventory.setStackInSlot(slot, remainder);
                    movedAny = true;
                }
                if (!remainder.isEmpty()) {
                    stillHasItems = true;
                }
            }
            if (!stillHasItems) {
                break;
            }
        }
        return movedAny;
    }

    public boolean pushFluid(
            Level level,
            BlockPos pos,
            Direction facing,
            FluidTank outputTank,
            int maxPerSide
    ) {
        if (!hasActiveOutputs() || outputTank.isEmpty() || maxPerSide <= 0) {
            return false;
        }
        boolean movedAny = false;
        for (RelativeSide side : RelativeSide.VALUES) {
            if (!isSideEnabled(side)) {
                continue;
            }
            if (outputTank.isEmpty()) {
                break;
            }
            Direction worldDir = side.toWorldDirection(facing);
            IFluidHandler target = level.getCapability(
                    Capabilities.FluidHandler.BLOCK,
                    pos.relative(worldDir),
                    worldDir.getOpposite()
            );
            if (target == null) {
                continue;
            }
            FluidStack simulated = outputTank.drain(maxPerSide, IFluidHandler.FluidAction.SIMULATE);
            if (!simulated.isEmpty()) {
                int accepted = target.fill(simulated, IFluidHandler.FluidAction.EXECUTE);
                if (accepted > 0) {
                    outputTank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                    movedAny = true;
                }
            }
        }
        return movedAny;
    }

    public boolean pushEnergy(
            Level level,
            BlockPos pos,
            Direction facing,
            MachineEnergyStorage energyStorage,
            int maxExtract
    ) {
        if (!hasActiveOutputs() || energyStorage.getEnergyStored() <= 0 || maxExtract <= 0) {
            return false;
        }
        boolean movedAny = false;
        for (RelativeSide side : RelativeSide.VALUES) {
            if (!isSideEnabled(side)) {
                continue;
            }
            int available = Math.min(energyStorage.getEnergyStored(), maxExtract);
            if (available <= 0) {
                break;
            }
            Direction worldDir = side.toWorldDirection(facing);
            IEnergyStorage target = level.getCapability(
                    Capabilities.EnergyStorage.BLOCK,
                    pos.relative(worldDir),
                    worldDir.getOpposite()
            );
            if (target != null && target.canReceive()) {
                int accepted = target.receiveEnergy(available, false);
                if (accepted > 0) {
                    energyStorage.consumeInternal(accepted);
                    movedAny = true;
                }
            }
        }
        return movedAny;
    }
}
