package com.beyondentropy.entropicresearch.machine.pump;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Pompe à eau autonome T1 : génère 100 mB/t d'eau (500 mB toutes les 5 ticks) sans FE
 * lorsqu'elle est posée au-dessus d'une source infinie (ex. bassin 2x2) ou entre 2 sources d'eau.
 * Expose IFluidHandler sur toutes les faces (extraction Pipez/Mekanism/LaserIO/AE2) et pousse
 * automatiquement vers les blocs consommateurs adjacents.
 */
public final class WaterPumpBlockEntity extends BlockEntity {
    public static final int WATER_CAPACITY = 16_000;
    public static final int WATER_PER_CYCLE = 500;
    public static final int CYCLE_TICKS = 5;
    public static final int WATER_PER_TICK = WATER_PER_CYCLE / CYCLE_TICKS;

    private final FluidTank waterTank = new FluidTank(WATER_CAPACITY, fs -> fs.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final IFluidHandler drainOnlyHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return waterTank.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return waterTank.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return waterTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return waterTank.drain(maxDrain, action);
        }
    };

    private boolean active = false;

    public WaterPumpBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.WATER_PUMP.get(), pos, state);
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return drainOnlyHandler;
    }

    public int getWaterAmount() {
        return waterTank.getFluidAmount();
    }

    public boolean isActive() {
        return active;
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || (level.getGameTime() % CYCLE_TICKS) != 0L) {
            return;
        }

        boolean nextActive = !level.hasNeighborSignal(pos) && hasInfiniteWaterSource(level, pos);
        if (nextActive != this.active) {
            this.active = nextActive;
            setChanged();
        }

        if (this.active && waterTank.getSpace() > 0) {
            waterTank.fill(new FluidStack(Fluids.WATER, Math.min(WATER_PER_CYCLE, waterTank.getSpace())), IFluidHandler.FluidAction.EXECUTE);
        }

        if (waterTank.getFluidAmount() > 0) {
            pushWaterToNeighbors(level, pos);
        }

        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != this.active) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, this.active), Block.UPDATE_CLIENTS);
        }
    }

    private static boolean hasInfiniteWaterSource(Level level, BlockPos pos) {
        // Mode 1 : entourée d'au moins 2 sources d'eau horizontales (Aqueous Accumulator classique)
        int horizontalSources = 0;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (isWaterSource(level, pos.relative(dir))) {
                horizontalSources++;
                if (horizontalSources >= 2) {
                    return true;
                }
            }
        }

        // Mode 2 : posée au-dessus d'une source d'eau appartenant à un bassin (ex. 2x2 de l'île Skyblock)
        BlockPos below = pos.below();
        if (isWaterSource(level, below)) {
            if (horizontalSources >= 1) {
                return true;
            }
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                if (isWaterSource(level, below.relative(dir))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isWaterSource(Level level, BlockPos pos) {
        FluidState fs = level.getFluidState(pos);
        return fs.is(Fluids.WATER) && fs.isSource();
    }

    private void pushWaterToNeighbors(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            int available = waterTank.getFluidAmount();
            if (available <= 0) {
                return;
            }
            BlockPos neighborPos = pos.relative(dir);
            if (level.getBlockEntity(neighborPos) instanceof WaterPumpBlockEntity) {
                continue;
            }
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, neighborPos, dir.getOpposite());
            if (target == null) {
                continue;
            }
            FluidStack offer = new FluidStack(Fluids.WATER, Math.min(available, WATER_PER_CYCLE));
            int accepted = target.fill(offer, IFluidHandler.FluidAction.EXECUTE);
            if (accepted > 0) {
                waterTank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("WaterTank", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("Active", active);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("WaterTank")) {
            waterTank.readFromNBT(registries, tag.getCompound("WaterTank"));
        }
        this.active = tag.getBoolean("Active");
    }
}
