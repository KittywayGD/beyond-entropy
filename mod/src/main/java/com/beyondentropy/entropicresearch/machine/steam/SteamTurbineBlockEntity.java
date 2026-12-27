package com.beyondentropy.entropicresearch.machine.steam;

import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMachine;
import com.beyondentropy.entropicresearch.machine.MachineEnergyStorage;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Turbine à vapeur T1 (EARLY-07) : convertit 40 mB/t de Vapeur en 160 FE/t (4× le générateur T0).
 */
public final class SteamTurbineBlockEntity extends BlockEntity implements MenuProvider, IFluidPurgeable, IAutoOutputMachine {
    public static final int STEAM_CAPACITY = 8_000;
    public static final int ENERGY_CAPACITY = 64_000;
    public static final int STEAM_PER_TICK = 40;
    public static final int GENERATION_PER_TICK = 160;
    public static final int MAX_ENERGY_EXTRACT = 512;

    public static final int DATA_STEAM = 0;
    public static final int DATA_ENERGY_LO = 1;
    public static final int DATA_ENERGY_HI = 2;
    public static final int DATA_ACTIVE = 3;
    public static final int DATA_AUTO_OUTPUT = 4;
    public static final int DATA_COUNT = 5;

    private final FluidTank steamTank = new FluidTank(STEAM_CAPACITY, fs -> fs.is(ERFluids.STEAM_SOURCE.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final MachineEnergyStorage energyStorage = new MachineEnergyStorage(
            ENERGY_CAPACITY,
            0,
            MAX_ENERGY_EXTRACT,
            this::setChanged
    );

    private final AutoOutputConfig autoOutput = AutoOutputConfig.allSidesEnabled();

    private boolean active = false;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_STEAM -> steamTank.getFluidAmount();
                case DATA_ENERGY_LO -> energyStorage.getEnergyStored() & 0xFFFF;
                case DATA_ENERGY_HI -> (energyStorage.getEnergyStored() >>> 16) & 0xFFFF;
                case DATA_ACTIVE -> active ? 1 : 0;
                case DATA_AUTO_OUTPUT -> autoOutput.pack();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_ENERGY_LO -> {
                    int hi = energyStorage.getEnergyStored() & 0xFFFF0000;
                    energyStorage.setEnergy(hi | (value & 0xFFFF));
                }
                case DATA_ENERGY_HI -> {
                    int lo = energyStorage.getEnergyStored() & 0xFFFF;
                    energyStorage.setEnergy(((value & 0xFFFF) << 16) | lo);
                }
                case DATA_ACTIVE -> active = value != 0;
                case DATA_AUTO_OUTPUT -> autoOutput.unpack(value);
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public SteamTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.STEAM_TURBINE.get(), pos, state);
    }

    public FluidTank getSteamTank() {
        return steamTank;
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return energyStorage;
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return steamTank;
    }

    @Override
    public void purgeAllFluids() {
        steamTank.setFluid(FluidStack.EMPTY);
        setChanged();
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public AutoOutputConfig getAutoOutputConfig() {
        return autoOutput;
    }

    @Override
    public AutoOutputConfig.OutputKind getAutoOutputKind() {
        return AutoOutputConfig.OutputKind.ENERGY;
    }

    @Override
    public void onAutoOutputConfigChanged() {
        setChanged();
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }

        boolean paused = level.hasNeighborSignal(pos);
        int space = energyStorage.getMaxEnergyStored() - energyStorage.getEnergyStored();
        if (!paused && steamTank.getFluidAmount() >= STEAM_PER_TICK && space >= GENERATION_PER_TICK) {
            steamTank.drain(STEAM_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
            energyStorage.setEnergy(energyStorage.getEnergyStored() + GENERATION_PER_TICK);
            active = true;
            setChanged();
        } else {
            active = false;
        }

        if (energyStorage.getEnergyStored() > 0 && autoOutput.hasActiveOutputs()) {
            autoOutput.pushEnergy(level, pos, IAutoOutputMachine.facingOf(state), energyStorage, MAX_ENERGY_EXTRACT);
        }

        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != active) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, active), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("SteamTank", steamTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Energy", energyStorage.getEnergyStored());
        autoOutput.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("SteamTank")) {
            steamTank.readFromNBT(registries, tag.getCompound("SteamTank"));
        }
        this.energyStorage.setEnergy(tag.getInt("Energy"));
        this.autoOutput.load(tag);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.steam_turbine");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SteamTurbineMenu(containerId, playerInventory, this, containerData);
    }
}
