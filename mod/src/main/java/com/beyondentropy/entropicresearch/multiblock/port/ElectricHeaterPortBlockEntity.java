package com.beyondentropy.entropicresearch.multiblock.port;

import com.beyondentropy.entropicresearch.machine.MachineEnergyStorage;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * BlockEntity du Port de chauffage électrique : stocke les FE reçus et fournit la chauffe électrique
 * régulée à la demande aux multiblocks thermiques (uniquement lorsqu'une recette est active).
 */
public final class ElectricHeaterPortBlockEntity extends BlockEntity {
    public static final int CAPACITY = 1_000_000;
    public static final int MAX_RECEIVE = 64_000;

    private final MachineEnergyStorage energyStorage = new MachineEnergyStorage(
            CAPACITY,
            MAX_RECEIVE,
            0,
            this::setChanged
    );

    private boolean heatingActive = false;
    private int targetTemperature = 0;
    private int lastFePerTick = 0;

    public ElectricHeaterPortBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.ELECTRIC_HEATER_PORT.get(), pos, state);
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return energyStorage;
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    public int consumeEnergy(int amount) {
        int take = Math.min(amount, energyStorage.getEnergyStored());
        if (take > 0) {
            energyStorage.consumeInternal(take);
            setChanged();
        }
        return take;
    }

    public boolean isHeatingActive() {
        return heatingActive;
    }

    public int getTargetTemperature() {
        return targetTemperature;
    }

    public int getLastFePerTick() {
        return lastFePerTick;
    }

    public void setHeatingStatus(@Nullable Level level, boolean active, int targetTemp, int fePerTick) {
        boolean changed = this.heatingActive != active
                || this.targetTemperature != targetTemp
                || this.lastFePerTick != fePerTick;
        this.heatingActive = active;
        this.targetTemperature = active ? targetTemp : 0;
        this.lastFePerTick = active ? fePerTick : 0;

        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            if (state.hasProperty(ElectricHeaterPortBlock.LIT)
                    && state.getValue(ElectricHeaterPortBlock.LIT) != active) {
                level.setBlock(worldPosition, state.setValue(ElectricHeaterPortBlock.LIT, active), Block.UPDATE_CLIENTS);
            }
        }
        if (changed) {
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energyStorage.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.setEnergy(tag.getInt("Energy"));
    }
}
