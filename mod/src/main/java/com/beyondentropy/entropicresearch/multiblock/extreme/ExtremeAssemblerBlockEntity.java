package com.beyondentropy.entropicresearch.multiblock.extreme;

import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import com.beyondentropy.entropicresearch.multiblock.AbstractExternalMultiblockBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Assembleur Transfini 5x5x5 (T10) — automatise nativement toutes les tables Re:Avaritia (T1 3x3 -> T4 Extreme 9x9)
 * directement avec des Processing Patterns AE2 (36 slots d'entrée + auto-push de la sortie).
 */
public final class ExtremeAssemblerBlockEntity
        extends AbstractExternalMultiblockBlockEntity<ExternalRecipeBridge.ExtremeTableEntry> {
    public static final String MULTIBLOCK_ID = "extreme_assembler";

    public static final int INPUT_SLOT_COUNT = 36;
    public static final int OUTPUT_SLOT_0 = 36;
    public static final int OUTPUT_SLOT_1 = 37;
    public static final int SLOT_COUNT = 38;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "WSSSW",
                    "SSSSS",
                    "SSSSS",
                    "SSSSS",
                    "WSSSW"
            )
            .layer(
                    "WSCSW",
                    "G   G",
                    "G   G",
                    "G   G",
                    "WSSSW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G X G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WGGGW",
                    "G   G",
                    "G   G",
                    "G   G",
                    "WGGGW"
            )
            .layer(
                    "WSSSW",
                    "SGGGS",
                    "SGGGS",
                    "SGGGS",
                    "WSSSW"
            )
            .where('S', ExtremeAssemblerBlockEntity::isValidSolidWall, "Radiation-Shielded Casing / Port")
            .where('W', ExtremeAssemblerBlockEntity::isValidPrecisionPillar, "Cleanroom Casing / Port")
            .where('G', ExtremeAssemblerBlockEntity::isValidWindowOrWall, "Arcane Glass / Casing / Port")
            .whereTiered('X', state -> state.is(ERBlocks.EXTREME_ASSEMBLY_CORE.get()), "Transfinite Assembly Core")
            .where(' ', BlockState::isAir, "Air (Transfinite Matrix Cavity)")
            .build();

    public ExtremeAssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.EXTREME_ASSEMBLER.get(), pos, state, INPUT_SLOT_COUNT, 2);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.SHIELDED_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidPrecisionPillar(BlockState state) {
        return state.is(ERBlocks.CLEANROOM_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.ARCANE_GLASS.get()) || isValidSolidWall(state);
    }

    @Override
    public String getMultiblockId() {
        return MULTIBLOCK_ID;
    }

    @Override
    public MultiblockPattern getPattern() {
        return PATTERN;
    }

    @Nullable
    @Override
    protected ExternalRecipeBridge.ExtremeTableEntry findMatchingRecipe(Level level, ItemStack filter) {
        return ExternalRecipeBridge.findMatchingExtreme(level, inventory, INPUT_SLOT_COUNT, filter);
    }

    @Override
    protected List<ExternalRecipeBridge.IngredientReq> requirementsOf(ExternalRecipeBridge.ExtremeTableEntry entry) {
        return entry.requirements();
    }

    @Override
    protected ItemStack resultOf(ExternalRecipeBridge.ExtremeTableEntry entry) {
        return entry.result();
    }

    @Override
    protected int durationTicksOf(ExternalRecipeBridge.ExtremeTableEntry entry) {
        return entry.durationTicks();
    }

    @Override
    protected int energyPerTickOf(ExternalRecipeBridge.ExtremeTableEntry entry) {
        return entry.energyPerTick();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.extreme_assembler_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ExtremeAssemblerMenu(containerId, playerInventory, this, containerData);
    }
}
