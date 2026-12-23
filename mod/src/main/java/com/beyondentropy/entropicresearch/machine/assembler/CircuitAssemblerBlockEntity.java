package com.beyondentropy.entropicresearch.machine.assembler;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.recipe.CircuitAssemblerRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Assembleur de circuits T2-T4 (ELEC-06) : 2 entrées -> 1 sortie, 32 000 FE buffer.
 * Pris en charge automatiquement par Jade (hérite d'AbstractMachineBlockEntity).
 */
public final class CircuitAssemblerBlockEntity extends AbstractMachineBlockEntity<CircuitAssemblerRecipe> {
    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int ENERGY_CAPACITY = 128_000;
    public static final int MAX_ENERGY_RECEIVE = 8_192;

    public CircuitAssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(
                ERBlockEntities.CIRCUIT_ASSEMBLER.get(),
                pos,
                state,
                2,
                1,
                ENERGY_CAPACITY,
                MAX_ENERGY_RECEIVE
        );
    }

    @Override
    protected RecipeType<CircuitAssemblerRecipe> getRecipeType() {
        return ERRecipes.CIRCUIT_ASSEMBLER_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.circuit_assembler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CircuitAssemblerMenu(containerId, playerInventory, this, this.containerData);
    }
}
