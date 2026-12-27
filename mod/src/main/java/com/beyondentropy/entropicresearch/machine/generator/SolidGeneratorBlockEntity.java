package com.beyondentropy.entropicresearch.machine.generator;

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
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Générateur à combustible solide T0-T1 : produit 40 FE/t et pousse automatiquement vers les blocs adjacents.
 * Permet une boucle T0-T1 100 % autonome dès M1 sans dépendre d'autres mods.
 */
public final class SolidGeneratorBlockEntity extends BlockEntity implements MenuProvider, IAutoOutputMachine {
    public static final int FUEL_SLOT = 0;
    public static final int ENERGY_CAPACITY = 32_000;
    public static final int GENERATION_PER_TICK = 40;
    public static final int MAX_ENERGY_EXTRACT = 256;

    public static final int DATA_BURN_TIME = 0;
    public static final int DATA_MAX_BURN_TIME = 1;
    public static final int DATA_ENERGY_LO = 2;
    public static final int DATA_ENERGY_HI = 3;
    public static final int DATA_MAX_ENERGY_LO = 4;
    public static final int DATA_MAX_ENERGY_HI = 5;
    public static final int DATA_AUTO_OUTPUT = 6;
    public static final int DATA_COUNT = 7;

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

    private final MachineEnergyStorage energyStorage = new MachineEnergyStorage(
            ENERGY_CAPACITY,
            0,
            MAX_ENERGY_EXTRACT,
            this::setChanged
    );

    private final AutoOutputConfig autoOutput = AutoOutputConfig.allSidesEnabled();

    private int burnTime = 0;
    private int maxBurnTime = 0;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_BURN_TIME -> burnTime;
                case DATA_MAX_BURN_TIME -> maxBurnTime;
                case DATA_ENERGY_LO -> energyStorage.getEnergyStored() & 0xFFFF;
                case DATA_ENERGY_HI -> (energyStorage.getEnergyStored() >>> 16) & 0xFFFF;
                case DATA_MAX_ENERGY_LO -> energyStorage.getMaxEnergyStored() & 0xFFFF;
                case DATA_MAX_ENERGY_HI -> (energyStorage.getMaxEnergyStored() >>> 16) & 0xFFFF;
                case DATA_AUTO_OUTPUT -> autoOutput.pack();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_BURN_TIME -> burnTime = value;
                case DATA_MAX_BURN_TIME -> maxBurnTime = value;
                case DATA_ENERGY_LO -> {
                    int hi = energyStorage.getEnergyStored() & 0xFFFF0000;
                    energyStorage.setEnergy(hi | (value & 0xFFFF));
                }
                case DATA_ENERGY_HI -> {
                    int lo = energyStorage.getEnergyStored() & 0xFFFF;
                    energyStorage.setEnergy(((value & 0xFFFF) << 16) | lo);
                }
                case DATA_AUTO_OUTPUT -> autoOutput.unpack(value);
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public SolidGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.SOLID_GENERATOR.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public IItemHandler getItemHandler(@Nullable Direction side) {
        return inventory;
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return energyStorage;
    }

    public boolean isBurning() {
        return burnTime > 0;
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

        boolean lit = false;

        if (burnTime > 0) {
            burnTime--;
            int space = energyStorage.getMaxEnergyStored() - energyStorage.getEnergyStored();
            if (space > 0) {
                energyStorage.setEnergy(energyStorage.getEnergyStored() + Math.min(space, GENERATION_PER_TICK));
            }
            lit = true;
            setChanged();
        } else if (!level.hasNeighborSignal(pos) && energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored()) {
            ItemStack fuel = inventory.getStackInSlot(FUEL_SLOT);
            int fuelTime = fuel.getBurnTime(RecipeType.SMELTING);
            if (fuelTime > 0) {
                ItemStack remainder = fuel.getCraftingRemainingItem();
                inventory.extractItem(FUEL_SLOT, 1, false);
                if (!remainder.isEmpty() && inventory.getStackInSlot(FUEL_SLOT).isEmpty()) {
                    inventory.setStackInSlot(FUEL_SLOT, remainder);
                }
                this.burnTime = fuelTime;
                this.maxBurnTime = fuelTime;
                lit = true;
                setChanged();
            }
        }

        // Pousser l'énergie FE vers les voisins compatibles sur les faces configurées
        if (energyStorage.getEnergyStored() > 0 && autoOutput.hasActiveOutputs()) {
            autoOutput.pushEnergy(level, pos, IAutoOutputMachine.facingOf(state), energyStorage, MAX_ENERGY_EXTRACT);
        }

        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != lit) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, lit), Block.UPDATE_CLIENTS);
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
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        tag.putInt("Energy", energyStorage.getEnergyStored());
        autoOutput.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        this.burnTime = tag.getInt("BurnTime");
        this.maxBurnTime = tag.getInt("MaxBurnTime");
        this.energyStorage.setEnergy(tag.getInt("Energy"));
        this.autoOutput.load(tag);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.solid_generator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SolidGeneratorMenu(containerId, playerInventory, this, containerData);
    }
}
