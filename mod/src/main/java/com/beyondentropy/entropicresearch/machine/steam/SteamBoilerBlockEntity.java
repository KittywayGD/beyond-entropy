package com.beyondentropy.entropicresearch.machine.steam;

import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.fluid.IFluidPurgeable;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Chaudière à vapeur T1 (EARLY-06) :
 * Chauffe l'eau au combustible solide (20..300 °C). À partir de 100 °C, convertit 10 mB/t d'eau
 * en 40 mB/t de vapeur et la pousse automatiquement vers les machines/tuyaux adjacents.
 */
public final class SteamBoilerBlockEntity extends BlockEntity implements MenuProvider, IFluidPurgeable {
    public static final int FUEL_SLOT = 0;
    public static final int WATER_CAPACITY = 8_000;
    public static final int STEAM_CAPACITY = 8_000;
    public static final int AMBIENT_TEMP = 20;
    public static final int BOIL_TEMP = 100;
    public static final int MAX_TEMP = 300;
    public static final int WATER_PER_TICK = 10;
    public static final int STEAM_PER_TICK = 40;

    public static final int DATA_TEMP = 0;
    public static final int DATA_BURN_TIME = 1;
    public static final int DATA_MAX_BURN_TIME = 2;
    public static final int DATA_WATER = 3;
    public static final int DATA_STEAM = 4;
    public static final int DATA_COUNT = 5;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getBurnTime(RecipeType.SMELTING) > 0;
        }
    };

    private final FluidTank waterTank = new FluidTank(WATER_CAPACITY, fs -> fs.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final FluidTank steamTank = new FluidTank(STEAM_CAPACITY, fs -> fs.is(ERFluids.STEAM_SOURCE.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final IFluidHandler combinedFluidHandler = new CombinedBoilerFluidHandler();

    private int temperature = AMBIENT_TEMP;
    private int burnTime = 0;
    private int maxBurnTime = 0;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_TEMP -> temperature;
                case DATA_BURN_TIME -> burnTime;
                case DATA_MAX_BURN_TIME -> maxBurnTime;
                case DATA_WATER -> waterTank.getFluidAmount();
                case DATA_STEAM -> steamTank.getFluidAmount();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_TEMP -> temperature = value;
                case DATA_BURN_TIME -> burnTime = value;
                case DATA_MAX_BURN_TIME -> maxBurnTime = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public SteamBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.STEAM_BOILER.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    @Override
    public void purgeAllFluids() {
        waterTank.setFluid(FluidStack.EMPTY);
        steamTank.setFluid(FluidStack.EMPTY);
        setChanged();
    }

    public FluidTank getWaterTank() {
        return waterTank;
    }

    public FluidTank getSteamTank() {
        return steamTank;
    }

    public int getTemperature() {
        return temperature;
    }

    public boolean isBurning() {
        return burnTime > 0;
    }

    public IItemHandler getItemHandler(@Nullable Direction side) {
        return inventory;
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return combinedFluidHandler;
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }

        boolean lit = false;

        if (burnTime > 0) {
            burnTime--;
            if (temperature < MAX_TEMP && (level.getGameTime() % 4L) == 0L) {
                temperature = Math.min(MAX_TEMP, temperature + 2);
            }
            lit = true;
            setChanged();
        } else if (!level.hasNeighborSignal(pos)
                && waterTank.getFluidAmount() >= WATER_PER_TICK
                && steamTank.getFluidAmount() < STEAM_CAPACITY) {
            ItemStack fuel = inventory.getStackInSlot(FUEL_SLOT);
            int fuelBurn = fuel.getBurnTime(RecipeType.SMELTING);
            if (fuelBurn > 0) {
                ItemStack remainder = fuel.getCraftingRemainingItem();
                inventory.extractItem(FUEL_SLOT, 1, false);
                if (!remainder.isEmpty() && inventory.getStackInSlot(FUEL_SLOT).isEmpty()) {
                    inventory.setStackInSlot(FUEL_SLOT, remainder);
                }
                this.burnTime = fuelBurn;
                this.maxBurnTime = fuelBurn;
                lit = true;
                setChanged();
            } else if (temperature > AMBIENT_TEMP && (level.getGameTime() % 10L) == 0L) {
                temperature = Math.max(AMBIENT_TEMP, temperature - 1);
                setChanged();
            }
        } else if (temperature > AMBIENT_TEMP && (level.getGameTime() % 10L) == 0L) {
            temperature = Math.max(AMBIENT_TEMP, temperature - 1);
            setChanged();
        }

        // Vaporisation de l'eau en vapeur dès 100 °C
        if (temperature >= BOIL_TEMP
                && waterTank.getFluidAmount() >= WATER_PER_TICK
                && steamTank.getSpace() >= STEAM_PER_TICK) {
            waterTank.drain(WATER_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
            steamTank.fill(new FluidStack(ERFluids.STEAM_SOURCE.get(), STEAM_PER_TICK), IFluidHandler.FluidAction.EXECUTE);
            // Sans combustible actif, la vaporisation absorbe rapidement la chaleur résiduelle (évite l'exploit d'énergie gratuite)
            if (burnTime <= 0) {
                temperature = Math.max(AMBIENT_TEMP, temperature - 4);
                setChanged();
            }
            lit = true;
        }

        // Pousser la vapeur vers les voisins (Turbine à vapeur ou tuyaux Pipez/Mekanism)
        if (!steamTank.isEmpty()) {
            pushSteamToNeighbors(level, pos);
        }

        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != lit) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, lit), Block.UPDATE_CLIENTS);
        }
    }

    private void pushSteamToNeighbors(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            int available = Math.min(steamTank.getFluidAmount(), 200);
            if (available <= 0) {
                return;
            }
            IFluidHandler target = level.getCapability(
                    Capabilities.FluidHandler.BLOCK,
                    pos.relative(dir),
                    dir.getOpposite()
            );
            if (target != null) {
                FluidStack toPush = new FluidStack(ERFluids.STEAM_SOURCE.get(), available);
                int accepted = target.fill(toPush, IFluidHandler.FluidAction.EXECUTE);
                if (accepted > 0) {
                    steamTank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                }
            }
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        SimpleContainer container = new SimpleContainer(inventory.getSlots());
        for (int i = 0; i < inventory.getSlots(); i++) {
            container.setItem(i, inventory.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, container);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("WaterTank", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.put("SteamTank", steamTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Temperature", temperature);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("WaterTank")) {
            waterTank.readFromNBT(registries, tag.getCompound("WaterTank"));
        }
        if (tag.contains("SteamTank")) {
            steamTank.readFromNBT(registries, tag.getCompound("SteamTank"));
        }
        this.temperature = Math.max(AMBIENT_TEMP, tag.getInt("Temperature"));
        this.burnTime = tag.getInt("BurnTime");
        this.maxBurnTime = tag.getInt("MaxBurnTime");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.steam_boiler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SteamBoilerMenu(containerId, playerInventory, this, containerData);
    }

    private final class CombinedBoilerFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? waterTank.getFluid() : steamTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? WATER_CAPACITY : STEAM_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? waterTank.isFluidValid(stack) : steamTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return waterTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return steamTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return steamTank.drain(maxDrain, action);
        }
    }
}
