package com.beyondentropy.entropicresearch.multiblock.port;

import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Port générique d'entrée ou de sortie de fluides pour tous les multiblocks (MACH-10).
 * En mode FLUID_OUTPUT, pousse automatiquement le fluide vers les tuyaux/cuves adjacents.
 */
public final class FluidPortBlockEntity extends BlockEntity {
    public enum FluidPortMode {
        FLUID_INPUT,
        FLUID_OUTPUT
    }

    public static final int CAPACITY = 32_000;
    private static final int PUSH_RATE = 2_000;

    private final FluidPortMode mode;
    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final IFluidHandler externalHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return mode == FluidPortMode.FLUID_INPUT;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (mode != FluidPortMode.FLUID_INPUT) {
                return 0;
            }
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (mode != FluidPortMode.FLUID_OUTPUT) {
                return FluidStack.EMPTY;
            }
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (mode != FluidPortMode.FLUID_OUTPUT) {
                return FluidStack.EMPTY;
            }
            return tank.drain(maxDrain, action);
        }
    };

    public FluidPortBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.FLUID_PORT.get(), pos, state);
        this.mode = state.getBlock() instanceof FluidPortBlock portBlock
                ? portBlock.getMode()
                : FluidPortMode.FLUID_INPUT;
    }

    public FluidPortMode getMode() {
        return mode;
    }

    public FluidTank getInternalTank() {
        return tank;
    }

    public IFluidHandler getExternalFluidHandler(@Nullable Direction side) {
        return externalHandler;
    }

    public void serverTick(Level level, BlockPos pos) {
        if (level.isClientSide || mode != FluidPortMode.FLUID_OUTPUT || tank.isEmpty()) {
            return;
        }
        if ((level.getGameTime() % 4L) != 0L) {
            return;
        }
        for (Direction dir : Direction.values()) {
            if (tank.isEmpty()) {
                return;
            }
            BlockPos targetPos = pos.relative(dir);
            if (level.getBlockEntity(targetPos) instanceof FluidPortBlockEntity) {
                continue;
            }
            IFluidHandler neighbor = level.getCapability(Capabilities.FluidHandler.BLOCK, targetPos, dir.getOpposite());
            if (neighbor == null) {
                continue;
            }
            FluidStack sim = tank.drain(PUSH_RATE, IFluidHandler.FluidAction.SIMULATE);
            if (!sim.isEmpty()) {
                int accepted = neighbor.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                if (accepted > 0) {
                    tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Tank")) {
            tank.readFromNBT(registries, tag.getCompound("Tank"));
        }
    }
}
