package com.beyondentropy.entropicresearch.multiblock.port;

import com.beyondentropy.entropicresearch.machine.MachineEnergyStorage;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Port d'entrée FE réutilisable pour tous les multiblocks électriques (T3–T10, MACH-10).
 */
public final class EnergyPortBlockEntity extends BlockEntity {
    public static final int CAPACITY = 100_000_000;
    public static final int MAX_RECEIVE = 8_000_000;

    private final MachineEnergyStorage energyStorage = new MachineEnergyStorage(
            CAPACITY,
            MAX_RECEIVE,
            0,
            this::setChanged
    );

    public EnergyPortBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.ENERGY_PORT.get(), pos, state);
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
