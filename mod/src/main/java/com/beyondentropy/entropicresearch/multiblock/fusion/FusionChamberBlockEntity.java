package com.beyondentropy.entropicresearch.multiblock.fusion;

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
 * Chambre de Fusion Draconique 5x5x5 (T9) — automatise nativement les recettes Draconic Evolution
 * ({@code draconicevolution:fusion_crafting}) avec AE2 (Pattern Provider sur le Contrôleur ou via Ports).
 */
public final class FusionChamberBlockEntity
        extends AbstractExternalMultiblockBlockEntity<ExternalRecipeBridge.FusionEntry> {
    public static final String MULTIBLOCK_ID = "fusion_chamber";

    public static final int INPUT_SLOT_COUNT = 18;
    public static final int OUTPUT_SLOT_0 = 18;
    public static final int OUTPUT_SLOT_1 = 19;
    public static final int SLOT_COUNT = 20;

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "??SSSSS??",
                    "?ASSSSSA?",
                    "SSSSSSSSS",
                    "SSSSSSSSS",
                    "SSSSSSSSS",
                    "SSSSSSSSS",
                    "SSSSSSSSS",
                    "?ASSSSSA?",
                    "??SSSSS??"
            )
            .layer(
                    "??SSCSS??",
                    "?A     A?",
                    "S       S",
                    "S       S",
                    "S       S",
                    "S       S",
                    "S       S",
                    "?A     A?",
                    "??SSSSS??"
            )
            .layer(
                    "??SGGGS??",
                    "?A     A?",
                    "S A   A S",
                    "G       G",
                    "G       G",
                    "G       G",
                    "S A   A S",
                    "?A     A?",
                    "??SGGGS??"
            )
            .layer(
                    "??SGGGS??",
                    "?A     A?",
                    "G       G",
                    "G  A A  G",
                    "G       G",
                    "G  A A  G",
                    "G       G",
                    "?A     A?",
                    "??SGGGS??"
            )
            .layer(
                    "??SGGGS??",
                    "?A     A?",
                    "G       G",
                    "G       G",
                    "G   F   G",
                    "G       G",
                    "G       G",
                    "?A     A?",
                    "??SGGGS??"
            )
            .layer(
                    "??SGGGS??",
                    "?A     A?",
                    "G       G",
                    "G  A A  G",
                    "G       G",
                    "G  A A  G",
                    "G       G",
                    "?A     A?",
                    "??SGGGS??"
            )
            .layer(
                    "??SGGGS??",
                    "?A     A?",
                    "S A   A S",
                    "G       G",
                    "G       G",
                    "G       G",
                    "S A   A S",
                    "?A     A?",
                    "??SGGGS??"
            )
            .layer(
                    "??SSSSS??",
                    "?A     A?",
                    "S       S",
                    "S       S",
                    "S       S",
                    "S       S",
                    "S       S",
                    "?A     A?",
                    "??SSSSS??"
            )
            .layer(
                    "??SSSSS??",
                    "?ASGGGSA?",
                    "SSGGGGGSS",
                    "SGGGGGGGS",
                    "SGGGGGGGS",
                    "SGGGGGGGS",
                    "SSGGGGGSS",
                    "?ASGGGSA?",
                    "??SSSSS??"
            )
            .where('S', FusionChamberBlockEntity::isValidSolidWall, "Radiation-Shielded / Draconic Casing or Port")
            .where('A', FusionChamberBlockEntity::isValidArcanePillar, "Arcane / Draconic Casing (Injector Arch) or Port")
            .where('G', FusionChamberBlockEntity::isValidWindowOrWall, "Shielded Borosilicate / Entropic Glass or Casing")
            .whereTiered('F', state -> state.is(ERBlocks.FUSION_MATRIX_CORE.get()), "Draconic Fusion Matrix Core")
            .where(' ', BlockState::isAir, "Air (Fusion Cavity)")
            .build();

    public FusionChamberBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.FUSION_CHAMBER.get(), pos, state, INPUT_SLOT_COUNT, 2);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.SHIELDED_CASING.get())
                || state.is(ERBlocks.DRACONIC_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidArcanePillar(BlockState state) {
        return state.is(ERBlocks.ARCANE_CASING.get())
                || state.is(ERBlocks.DRACONIC_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.SHIELDED_GLASS.get())
                || state.is(ERBlocks.ENTROPIC_GLASS.get())
                || isValidSolidWall(state);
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
    protected ExternalRecipeBridge.FusionEntry findMatchingRecipe(Level level, ItemStack filter) {
        return ExternalRecipeBridge.findMatchingFusion(level, inventory, INPUT_SLOT_COUNT, filter);
    }

    @Override
    protected List<ExternalRecipeBridge.IngredientReq> requirementsOf(ExternalRecipeBridge.FusionEntry entry) {
        return entry.requirements();
    }

    @Override
    protected ItemStack resultOf(ExternalRecipeBridge.FusionEntry entry) {
        return entry.result();
    }

    @Override
    protected int durationTicksOf(ExternalRecipeBridge.FusionEntry entry) {
        return entry.durationTicks();
    }

    @Override
    protected int energyPerTickOf(ExternalRecipeBridge.FusionEntry entry) {
        return entry.energyPerTick();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.fusion_chamber_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FusionChamberMenu(containerId, playerInventory, this, containerData);
    }
}
