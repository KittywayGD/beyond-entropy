package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Contrat commun à tous les contrôleurs de multiblocks d'Entropic Research (Phase A.5).
 * Unifie le Constructeur de multiblocks, le HUD Jade, les blocs contrôleurs et les upgrades.
 */
public interface IMultiblockController extends MenuProvider, IUpgradeableMachine {
    String getMultiblockId();

    MultiblockPattern getPattern();

    boolean isFormed();

    default boolean isBooting() {
        return false;
    }

    default int getBootPercent() {
        return 100;
    }

    StructuralTier getStructuralTier();

    MachineState getMachineState();

    int getProgress();

    int getMaxProgress();

    MultiblockPattern.ValidationResult validateStructure(Level level, BlockState state);

    void serverTick(Level level, BlockPos pos, BlockState state);

    default void clientTick(Level level, BlockPos pos, BlockState state) {}

    void dropContents(Level level, BlockPos pos);

    default void appendJadeData(CompoundTag tag) {
        tag.putBoolean("er_formed", isFormed());
        tag.putInt("er_state", getMachineState().ordinal());
        tag.putInt("er_progress", getProgress());
        tag.putInt("er_max_progress", getMaxProgress());
        if (isBooting()) {
            tag.putInt("er_boot_pct", getBootPercent());
        }
        if (isFormed() && getStructuralTier() != StructuralTier.NONE) {
            tag.putInt("er_tier", getStructuralTier().level());
        }
    }
}
