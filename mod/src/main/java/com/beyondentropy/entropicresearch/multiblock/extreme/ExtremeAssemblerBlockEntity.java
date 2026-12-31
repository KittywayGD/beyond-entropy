package com.beyondentropy.entropicresearch.multiblock.extreme;

import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import com.beyondentropy.entropicresearch.multiblock.AbstractExternalMultiblockBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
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

    /** Ancien pattern 5x5x5 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("WSSSW", "SSSSS", "SSSSS", "SSSSS", "WSSSW")
            .layer("WSCSW", "G   G", "G   G", "G   G", "WSSSW")
            .layer("WGGGW", "G   G", "G X G", "G   G", "WGGGW")
            .layer("WGGGW", "G   G", "G   G", "G   G", "WGGGW")
            .layer("WSSSW", "SGGGS", "SGGGS", "SGGGS", "WSSSW")
            .where('S', ExtremeAssemblerBlockEntity::isValidSolidWall, "Radiation-Shielded Casing / Port")
            .where('W', ExtremeAssemblerBlockEntity::isValidPrecisionPillar, "Cleanroom Casing / Port")
            .where('G', ExtremeAssemblerBlockEntity::isValidWindowOrWall, "Arcane Glass / Casing / Port")
            .whereTiered('X', state -> state.is(ERBlocks.EXTREME_ASSEMBLY_CORE.get()), "Transfinite Assembly Core")
            .where(' ', BlockState::isAir, "Air (Transfinite Matrix Cavity)")
            .build();

    /**
     * Plateforme d'assemblage extradimensionnelle 31x19x31 (T10 — Overhaul P0) :
     * - Hub AE2 frontal accessible (z=0..4) relié par passerelle au socle central flottant
     * - 4 plateformes d'injection angulaires séparées par le vide + pylônes verticaux 17 blocs
     * - 4 injecteurs cardinaux flottants pointés vers le cœur transfini suspendu au centre (15, 9, 15)
     * - Cadres brisés encadrant l'hypercube central sans boîte fermée
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Fondation cruciforme & octogonale 100 % au sol (zéro bloc flottant !)
        // Hub AE2 frontal (x=11..19, z=0..5) + avenues cardinales (x=13..17 et z=13..17)
        b.fill(11, 0, 0, 19, 0, 5, 'S');
        b.fill(13, 0, 0, 17, 0, 30, 'D');
        b.fill(0, 0, 13, 30, 0, 17, 'D');
        b.fill(12, 1, 0, 18, 1, 0, 'S');
        b.set(12, 1, 0, 'W');
        b.set(18, 1, 0, 'W');
        b.controller(15, 1, 0);

        // Socle central octogonal étagé (r=6, y=0..1)
        b.octagonFillXZ(15, 0, 15, 6, 3, 'S');
        b.octagonOutlineXZ(15, 1, 15, 6, 3, 'W');
        b.octagonFillXZ(15, 1, 15, 3, 1, 'D');
        b.set(15, 1, 15, 'A');

        // 2. Colonne vitrée axiale ancrée du sol au toit portant solidement le Cœur Transfini (15, 9, 15)
        b.pillar(15, 2, 8, 15, 'G');
        b.set(15, 9, 15, 'X');
        b.pillar(15, 10, 17, 15, 'G');
        b.set(15, 18, 15, 'A');
        b.anchor("floor_center", 15.0, 1.6, 15.0);
        b.anchor("zenith", 15.0, 18.5, 15.0);
        b.anchor("center", 15.0, 9.0, 15.0);

        // 3. Quatre tours portiques d'angle (y=0..18) reliées au sol par des chaussées diagonales + ponts supérieurs
        int[] cornerCoords = {2, 28};
        for (int cx : cornerCoords) {
            for (int cz : cornerCoords) {
                int ix = (cx < 15) ? 1 : -1;
                int iz = (cz < 15) ? 1 : -1;
                // Chaussée diagonale ancrée au sol vers le socle central
                b.steppedLine(cx, 0, cz, 15, 0, 15, 'D');
                b.octagonFillXZ(cx, 0, cz, 2, 1, 'S');
                b.octagonOutlineXZ(cx, 1, cz, 2, 1, 'W');
                // Tour portique épaisse (y=1..18)
                b.pillar(cx, 1, 17, cz, 'W');
                b.pillar(cx - ix, 1, 16, cz, 'S');
                b.pillar(cx, 1, 16, cz - iz, 'S');
                b.set(cx, 18, cz, 'A');
                // Flancs vitrés sur la tour
                b.pillar(cx + ix, 4, 14, cz, 'G');
                b.pillar(cx, 4, 14, cz + iz, 'G');
                // Bras d'injection orthogonaux (haut y=15, bas y=4) + pont supérieur vers la couronne (y=18)
                b.steppedLine(cx, 15, cz, cx + ix * 6, 15, cz + iz * 6, 'W');
                b.set(cx + ix * 6, 15, cz + iz * 6, 'A');
                b.steppedLine(cx, 4, cz, cx + ix * 6, 4, cz + iz * 6, 'S');
                b.set(cx + ix * 6, 4, cz + iz * 6, 'G');
                b.steppedLine(cx, 18, cz, 15, 18, 15, 'W');
                b.anchor("corner_base", cx, 1.2, cz);
                b.anchor("corner_top", cx, 18.5, cz);
                b.anchor("injector", cx + ix * 6.0, 15.0, cz + iz * 6.0);
                b.anchor("injector", cx + ix * 6.0, 4.0, cz + iz * 6.0);
            }
        }

        // Ponts portiques périphériques au sommet (y=18) reliant les 4 tours d'angle
        b.fill(2, 18, 2, 28, 18, 2, 'S');
        b.fill(2, 18, 28, 28, 18, 28, 'S');
        b.fill(2, 18, 2, 2, 18, 28, 'S');
        b.fill(28, 18, 2, 28, 18, 28, 'S');

        // 4. Quatre pylônes injecteurs cardinaux ancrés au sol (y=0..18) avec bras horizontaux en y=9
        int[][] cardinals = {{15, 2}, {15, 28}, {2, 15}, {28, 15}};
        for (int[] c : cardinals) {
            int cx = c[0], cz = c[1];
            int dx = Integer.compare(15, cx);
            int dz = Integer.compare(15, cz);
            int outerX = cx - dx * 2;
            int outerZ = cz - dz * 2;
            // Contrefort extérieur ancré au sol (0 ou 30) montant jusqu'au pont supérieur
            b.pillar(outerX, 0, 12, outerZ, 'S');
            b.steppedLine(outerX, 12, outerZ, cx, 12, cz, 'W');
            b.pillar(cx, (cz == 2) ? 2 : 1, 18, cz, 'W');
            // Injecteur horizontal pointé vers le tesseract en y=9
            b.set(cx, 9, cz, 'A');
            b.set(cx + dx, 9, cz + dz, 'G');
            b.set(cx + dx * 2, 9, cz + dz * 2, 'G');
            b.anchor("cardinal_base", cx, 1.5, cz);
            b.anchor("cardinal_top", cx, 18.5, cz);
            b.anchor("injector", cx + dx * 2.0, 9.0, cz + dz * 2.0);
        }

        // 5. Couronne zénithale ouverte (y=18) solidement soutenue par les 4 ponts diagonaux
        b.octagonOutlineXZ(15, 18, 15, 5, 2, 'W');
        b.set(15, 18, 10, 'A'); b.set(15, 18, 20, 'A');
        b.set(10, 18, 15, 'A'); b.set(20, 18, 15, 'A');
        b.controller(15, 1, 0);

        return b
                .where('S', ExtremeAssemblerBlockEntity::isValidSolidWall, "Radiation-Shielded Casing / Port")
                .where('W', ExtremeAssemblerBlockEntity::isValidPrecisionPillar, "Cleanroom Casing / Port")
                .where('G', ExtremeAssemblerBlockEntity::isValidWindowOrWall, "Arcane Glass / Casing / Port")
                .where('D', ExtremeAssemblerBlockEntity::isValidDeckBlock, "Polished Deepslate / Obsidian / Shielded Casing")
                .where('A', ExtremeAssemblerBlockEntity::isValidAccentBlock, "Gold Block / Entropic Casing")
                .whereTiered('X', state -> state.is(ERBlocks.EXTREME_ASSEMBLY_CORE.get()), "Transfinite Assembly Core")
                .build();
    }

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

    public static boolean isValidDeckBlock(BlockState state) {
        return state.is(Blocks.POLISHED_DEEPSLATE)
                || state.is(Blocks.OBSIDIAN)
                || isValidSolidWall(state);
    }

    public static boolean isValidAccentBlock(BlockState state) {
        return state.is(Blocks.GOLD_BLOCK)
                || state.is(ERBlocks.ENTROPIC_CASING.get())
                || isValidPrecisionPillar(state);
    }

    @Override
    public String getMultiblockId() {
        return MULTIBLOCK_ID;
    }

    @Override
    public MultiblockPattern getPattern() {
        return PATTERN;
    }

    @Override
    protected MultiblockPattern getLegacyPattern() {
        return LEGACY_PATTERN;
    }

    @Override
    protected List<ExternalRecipeBridge.ExtremeTableEntry> getAllRecipes(Level level) {
        return ExternalRecipeBridge.getExtremeTableRecipes(level);
    }

    @Override
    protected ResourceLocation idOf(ExternalRecipeBridge.ExtremeTableEntry entry) {
        return entry.id();
    }

    @Nullable
    @Override
    protected ExternalRecipeBridge.ExtremeTableEntry findMatchingRecipe(Level level, IItemHandler combinedInputs, ItemStack filter) {
        return ExternalRecipeBridge.findMatchingExtreme(level, combinedInputs, combinedInputs.getSlots(), filter);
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
