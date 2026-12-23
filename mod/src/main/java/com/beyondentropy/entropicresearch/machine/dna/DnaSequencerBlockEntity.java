package com.beyondentropy.entropicresearch.machine.dna;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.recipe.DnaSequencingRecipe;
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
 * Séquenceur ADN T3-T8 (RES-03 / BIO-03) : 2 entrées -> 2 sorties, 64 000 FE buffer.
 * Hérite automatiquement des Upgrades (Vitesse / Efficacité / Parallélisme) et de Jade.
 */
public final class DnaSequencerBlockEntity extends AbstractMachineBlockEntity<DnaSequencingRecipe> {
    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int OUTPUT_SLOT_0 = 2;
    public static final int OUTPUT_SLOT_1 = 3;
    public static final int ENERGY_CAPACITY = 512_000;
    public static final int MAX_ENERGY_RECEIVE = 65_536;

    public DnaSequencerBlockEntity(BlockPos pos, BlockState state) {
        super(
                ERBlockEntities.DNA_SEQUENCER.get(),
                pos,
                state,
                2,
                2,
                ENERGY_CAPACITY,
                MAX_ENERGY_RECEIVE
        );
    }

    @Override
    protected RecipeType<DnaSequencingRecipe> getRecipeType() {
        return ERRecipes.DNA_SEQUENCING_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.dna_sequencer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new DnaSequencerMenu(containerId, playerInventory, this, this.containerData);
    }
}
