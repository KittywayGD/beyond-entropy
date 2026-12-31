package com.beyondentropy.entropicresearch.multiblock.port;

import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import java.util.ArrayList;
import java.util.List;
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
 * Dispose de 6 cuves indépendantes (32 000 mB chacune) afin de recevoir ou sortir plusieurs fluides
 * différents sur un même port sans blocage ni contrainte d'ordre (idéal avec AE2 Pattern Providers / tuyaux).
 */
public final class FluidPortBlockEntity extends BlockEntity {
    public enum FluidPortMode {
        FLUID_INPUT,
        FLUID_OUTPUT
    }

    public static final int TANK_COUNT = 6;
    public static final int CAPACITY = 32_000;
    private static final int PUSH_RATE = 2_000;

    private final FluidPortMode mode;
    private final List<FluidTank> tanks;
    @Nullable
    private BlockPos linkedControllerPos;

    private final IFluidHandler externalHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return tanks.size();
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return (t >= 0 && t < tanks.size()) ? tanks.get(t).getFluid() : FluidStack.EMPTY;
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
            if (mode != FluidPortMode.FLUID_INPUT || resource.isEmpty()) {
                return 0;
            }
            return fillIntoTanks(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (mode != FluidPortMode.FLUID_OUTPUT || resource.isEmpty()) {
                return FluidStack.EMPTY;
            }
            for (FluidTank t : tanks) {
                if (!t.isEmpty() && FluidStack.isSameFluidSameComponents(t.getFluid(), resource)) {
                    return t.drain(resource, action);
                }
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (mode != FluidPortMode.FLUID_OUTPUT || maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            for (FluidTank t : tanks) {
                if (!t.isEmpty()) {
                    return t.drain(maxDrain, action);
                }
            }
            return FluidStack.EMPTY;
        }
    };

    private final IFluidHandler bucketInteractionHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return tanks.size();
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return (t >= 0 && t < tanks.size()) ? tanks.get(t).getFluid() : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int t) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }
            return fillIntoTanks(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return FluidStack.EMPTY;
            }
            for (FluidTank t : tanks) {
                if (!t.isEmpty() && FluidStack.isSameFluidSameComponents(t.getFluid(), resource)) {
                    return t.drain(resource, action);
                }
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank t : tanks) {
                if (!t.isEmpty()) {
                    return t.drain(maxDrain, action);
                }
            }
            return FluidStack.EMPTY;
        }
    };

    private int fillIntoTanks(FluidStack resource, IFluidHandler.FluidAction action) {
        if (resource.isEmpty()) {
            return 0;
        }
        int remaining = resource.getAmount();
        int totalAccepted = 0;
        // Passe 1 : remplir d'abord les cuves contenant déjà le même fluide et ayant de la place
        for (FluidTank t : tanks) {
            if (remaining <= 0) break;
            FluidStack existing = t.getFluid();
            if (!existing.isEmpty()
                    && FluidStack.isSameFluidSameComponents(existing, resource)
                    && t.getSpace() > 0) {
                FluidStack chunk = resource.copyWithAmount(remaining);
                int accepted = t.fill(chunk, action);
                totalAccepted += accepted;
                remaining -= accepted;
            }
        }
        // Passe 2 : déborder dans les cuves vides si nécessaire (ex. gros lots parallèles > 32 000 mB)
        for (FluidTank t : tanks) {
            if (remaining <= 0) break;
            if (t.isEmpty()) {
                FluidStack chunk = resource.copyWithAmount(remaining);
                int accepted = t.fill(chunk, action);
                totalAccepted += accepted;
                remaining -= accepted;
            }
        }
        return totalAccepted;
    }

    public FluidPortBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.FLUID_PORT.get(), pos, state);
        this.mode = state.getBlock() instanceof FluidPortBlock portBlock
                ? portBlock.getMode()
                : FluidPortMode.FLUID_INPUT;
        List<FluidTank> created = new ArrayList<>(TANK_COUNT);
        for (int i = 0; i < TANK_COUNT; i++) {
            created.add(createTank());
        }
        this.tanks = List.copyOf(created);
    }

    private FluidTank createTank() {
        return new FluidTank(CAPACITY) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                if (mode == FluidPortMode.FLUID_INPUT) {
                    notifyLinkedController();
                }
            }
        };
    }

    public void setLinkedController(@Nullable BlockPos controllerPos) {
        this.linkedControllerPos = controllerPos;
    }

    public void clearLinkedControllerIfMatches(BlockPos controllerPos) {
        if (controllerPos.equals(this.linkedControllerPos)) {
            this.linkedControllerPos = null;
        }
    }

    private void notifyLinkedController() {
        if (level != null && !level.isClientSide && linkedControllerPos != null && level.isLoaded(linkedControllerPos)) {
            if (level.getBlockEntity(linkedControllerPos) instanceof AbstractMultiblockControllerBlockEntity controller) {
                controller.markRecipeDirty();
            }
        }
    }

    public FluidPortMode getMode() {
        return mode;
    }

    /** Accesseur rétrocompatible vers la première cuve interne. */
    public FluidTank getInternalTank() {
        return tanks.getFirst();
    }

    public List<FluidTank> getInternalTanks() {
        return tanks;
    }

    public IFluidHandler getExternalFluidHandler(@Nullable Direction side) {
        return externalHandler;
    }

    public IFluidHandler getBucketInteractionHandler() {
        return bucketInteractionHandler;
    }

    public void serverTick(Level level, BlockPos pos) {
        if (level.isClientSide || mode != FluidPortMode.FLUID_OUTPUT) {
            return;
        }
        if ((level.getGameTime() % 4L) != 0L) {
            return;
        }
        boolean hasAny = false;
        for (FluidTank t : tanks) {
            if (!t.isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (!hasAny) {
            return;
        }
        for (Direction dir : Direction.values()) {
            BlockPos targetPos = pos.relative(dir);
            if (level.getBlockEntity(targetPos) instanceof FluidPortBlockEntity) {
                continue;
            }
            IFluidHandler neighbor = level.getCapability(Capabilities.FluidHandler.BLOCK, targetPos, dir.getOpposite());
            if (neighbor == null) {
                continue;
            }
            for (FluidTank tank : tanks) {
                if (tank.isEmpty()) continue;
                FluidStack sim = tank.drain(PUSH_RATE, IFluidHandler.FluidAction.SIMULATE);
                if (!sim.isEmpty()) {
                    int accepted = neighbor.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                    if (accepted > 0) {
                        tank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }
    }

    private static String tankTagKey(int index) {
        return index == 0 ? "Tank" : "Tank" + index;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        for (int i = 0; i < tanks.size(); i++) {
            tag.put(tankTagKey(i), tanks.get(i).writeToNBT(registries, new CompoundTag()));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < tanks.size(); i++) {
            String key = tankTagKey(i);
            if (tag.contains(key)) {
                tanks.get(i).readFromNBT(registries, tag.getCompound(key));
            } else {
                tanks.get(i).setFluid(FluidStack.EMPTY);
            }
        }
    }
}
