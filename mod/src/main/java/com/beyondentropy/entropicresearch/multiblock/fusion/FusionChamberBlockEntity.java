package com.beyondentropy.entropicresearch.multiblock.fusion;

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

    /** Ancien pattern 9x9x9 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("??SSSSS??", "?ASSSSSA?", "SSSSSSSSS", "SSSSSSSSS", "SSSSSSSSS", "SSSSSSSSS", "SSSSSSSSS", "?ASSSSSA?", "??SSSSS??")
            .layer("??SSCSS??", "?A     A?", "S       S", "S       S", "S       S", "S       S", "S       S", "?A     A?", "??SSSSS??")
            .layer("??SGGGS??", "?A     A?", "S A   A S", "G       G", "G       G", "G       G", "S A   A S", "?A     A?", "??SGGGS??")
            .layer("??SGGGS??", "?A     A?", "G       G", "G  A A  G", "G       G", "G  A A  G", "G       G", "?A     A?", "??SGGGS??")
            .layer("??SGGGS??", "?A     A?", "G       G", "G       G", "G   F   G", "G       G", "G       G", "?A     A?", "??SGGGS??")
            .layer("??SGGGS??", "?A     A?", "G       G", "G  A A  G", "G       G", "G  A A  G", "G       G", "?A     A?", "??SGGGS??")
            .layer("??SGGGS??", "?A     A?", "S A   A S", "G       G", "G       G", "G       G", "S A   A S", "?A     A?", "??SGGGS??")
            .layer("??SSSSS??", "?A     A?", "S       S", "S       S", "S       S", "S       S", "S       S", "?A     A?", "??SSSSS??")
            .layer("??SSSSS??", "?ASGGGSA?", "SSGGGGGSS", "SGGGGGGGS", "SGGGGGGGS", "SGGGGGGGS", "SSGGGGGSS", "?ASGGGSA?", "??SSSSS??")
            .where('S', FusionChamberBlockEntity::isValidSolidWall, "Radiation-Shielded / Draconic Casing or Port")
            .where('A', FusionChamberBlockEntity::isValidArcanePillar, "Arcane / Draconic Casing (Injector Arch) or Port")
            .where('G', FusionChamberBlockEntity::isValidWindowOrWall, "Shielded Borosilicate / Entropic Glass or Casing")
            .whereTiered('F', state -> state.is(ERBlocks.FUSION_MATRIX_CORE.get()), "Draconic Fusion Matrix Core")
            .where(' ', BlockState::isAir, "Air (Fusion Cavity)")
            .build();

    /**
     * Cathédrale technomagique de Fusion Draconique 21x27x33 (T9 — Overhaul P1, 100 % ancrée, zéro bloc flottant) :
     * - Parvis d'automatisation frontal (z=0..4) avec contrôleur (10, 1, 0), ports énergie et flèches jumelles (y=0..26)
     * - Nef gothique allongée (z=4..28) à 5 arcs-doubleaux brisés culminant à y=24, épaulés par arcs-boutants externes ancrés au sol
     * - 8 injecteurs de fusion (6 sur piliers de nef + 2 lustres suspendus aux clés de voûte par tiges verticales)
     * - Noyau de Fusion Draconique (10, 12, 16) porté par un autel central et une colonne vitrée continue sol→voûte
     * - Abside/chœur arrière surélevé (z=28..32) distinct de la façade d'entrée
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Parvis d'automatisation frontal (x=3..17, z=0..4) + dallage complet de la nef (x=4..16, z=5..28)
        b.fill(3, 0, 0, 17, 0, 4, 'S');
        b.fill(7, 1, 0, 13, 1, 0, 'S');
        b.fill(4, 0, 5, 16, 0, 28, 'D');
        b.fill(4, 0, 5, 4, 0, 28, 'S');
        b.fill(16, 0, 5, 16, 0, 28, 'S');
        b.fill(9, 0, 5, 11, 0, 28, 'S'); // Tapis axial en blindage

        // 2. Façade Narthex avant : deux flèches jumelles (x=4 & x=16, z=2, y=0..26) + contreforts frontaux ancrés
        for (int tx : new int[]{4, 16}) {
            b.fill(tx - 1, 0, 0, tx + 1, 1, 3, 'S');
            b.pillar(tx, 2, 22, 2, 'A');
            b.pillar(tx, 23, 25, 2, 'S');
            b.set(tx, 26, 2, 'L');
            b.pillar(tx, 2, 16, 0, 'S');
            b.anchor("front_spire_base", tx, 2.0, 2.0);
            b.anchor("front_spire_tip", tx, 26.5, 2.0);
        }
        // Grand arc de façade + linteau + rosace vitrée entièrement connectée (z=2) + liaison vers la nef
        b.fill(5, 13, 2, 15, 13, 2, 'S');
        b.steppedLine(4, 14, 2, 10, 20, 2, 'A');
        b.steppedLine(16, 14, 2, 10, 20, 2, 'A');
        b.fill(8, 14, 2, 12, 17, 2, 'G');
        b.pillar(10, 14, 19, 2, 'G');
        b.set(10, 15, 2, 'L');
        b.fill(10, 20, 2, 10, 20, 6, 'S');
        b.pillar(10, 20, 24, 6, 'S');

        // 3. Cinq travées gothiques (z = 6, 11, 16, 21, 26) : piliers, arcs-doubleaux brisés, arcs-boutants ancrés au sol
        int[] bays = {6, 11, 16, 21, 26};
        for (int bz : bays) {
            // Semelles au sol reliant les contreforts extérieurs (x=0 et x=20) à la nef
            b.fill(0, 0, bz, 4, 0, bz, 'D');
            b.fill(16, 0, bz, 20, 0, bz, 'D');

            // Piliers de nef (x=4 et x=16, y=0..15)
            b.pillar(4, 0, 15, bz, 'S');
            b.pillar(16, 0, 15, bz, 'S');
            b.set(4, 11, bz, 'A');
            b.set(16, 11, bz, 'A');

            // Voûte en ogive brisée 6-connectée (y=15 -> y=24)
            b.steppedLine(4, 15, bz, 10, 24, bz, 'A');
            b.steppedLine(16, 15, bz, 10, 24, bz, 'A');
            b.set(10, 24, bz, 'S');

            // Arcs-boutants externes (contreforts extérieurs en x=0 et x=20)
            b.pillar(0, 0, 10, bz, 'D');
            b.pillar(20, 0, 10, bz, 'D');
            b.set(0, 11, bz, 'S');
            b.set(20, 11, bz, 'S');
            b.steppedLine(0, 10, bz, 4, 15, bz, 'S');
            b.steppedLine(20, 10, bz, 16, 15, bz, 'S');
            b.steppedLine(0, 5, bz, 4, 9, bz, 'D');
            b.steppedLine(20, 5, bz, 16, 9, bz, 'D');
            b.anchor("vault_key", 10.0, 24.0, bz);
            b.anchor("buttress_left", 0.0, 11.5, bz);
            b.anchor("buttress_right", 20.0, 11.5, bz);
        }

        // Clé de voûte longitudinale + murets bas (y=1..3) + lancettes vitrées continues (y=4..13) + corniche (y=14)
        b.fill(10, 24, 6, 10, 24, 26, 'S');
        for (int z = 7; z <= 25; z++) {
            if (z == 11 || z == 16 || z == 21) continue;
            b.pillar(4, 1, 3, z, 'S'); b.pillar(16, 1, 3, z, 'S');
            b.set(4, 14, z, 'S'); b.set(16, 14, z, 'S');
            if (z % 2 == 0) {
                b.pillar(4, 4, 13, z, 'G');
                b.pillar(16, 4, 13, z, 'G');
            }
        }

        // 4. 8 Injecteurs de fusion ancrés (6 sur piliers de nef + 2 lustres suspendus aux clés de voûte)
        int[][] wallInjectors = {{5, 11, 11}, {15, 11, 11}, {5, 11, 16}, {15, 11, 16}, {5, 11, 21}, {15, 11, 21}};
        for (int[] inj : wallInjectors) {
            b.set(inj[0], inj[1], inj[2], 'L');
            b.anchor("injector", inj[0], inj[1], inj[2]);
        }
        b.pillar(10, 20, 23, 6, 'A');
        b.set(10, 19, 6, 'L');  b.anchor("injector", 10.0, 19.0, 6.0);
        b.pillar(10, 20, 23, 26, 'A');
        b.set(10, 19, 26, 'L'); b.anchor("injector", 10.0, 19.0, 26.0);

        // 5. Abside / Chœur arrière surélevé (z=28..32) + flèche du chœur connectée à la nef
        b.octagonFillXZ(10, 0, 29, 3, 1, 'S');
        b.pillar(10, 1, 20, 32, 'A');
        b.pillar(7, 1, 16, 30, 'S');
        b.pillar(13, 1, 16, 30, 'S');
        b.steppedLine(7, 16, 30, 10, 24, 26, 'A');
        b.steppedLine(13, 16, 30, 10, 24, 26, 'A');
        b.steppedLine(10, 20, 32, 10, 26, 28, 'A');
        b.steppedLine(10, 24, 26, 10, 26, 28, 'A');
        b.set(10, 26, 28, 'L');
        b.anchor("choir_spire", 10.0, 26.5, 28.0);
        b.anchor("aisle_start", 10.0, 1.2, 3.0);
        b.anchor("aisle_end", 10.0, 1.2, 16.0);

        // 6. Autel central & colonne vitrée continue sol->voûte portant le Noyau de Fusion Draconique (10, 12, 16)
        b.octagonFillXZ(10, 1, 16, 2, 1, 'S');
        b.set(10, 2, 16, 'A');
        b.set(10, 3, 16, 'L');
        b.pillar(10, 4, 23, 16, 'G');
        b.set(10, 12, 16, 'F');
        b.anchor("center", 10.0, 12.0, 16.0);

        // Réaffirme le contrôleur frontal (10, 1, 0)
        b.controller(10, 1, 0);

        return b
                .where('S', FusionChamberBlockEntity::isValidSolidWall, "Radiation-Shielded / Draconic Casing or Port")
                .where('A', FusionChamberBlockEntity::isValidArcanePillar, "Arcane / Draconic Casing (Cathedral Rib) or Port")
                .where('G', FusionChamberBlockEntity::isValidWindowOrWall, "Shielded Borosilicate / Entropic Glass or Casing")
                .where('D', FusionChamberBlockEntity::isValidButtressBlock, "Polished Deepslate / Obsidian / Shielded Casing")
                .where('L', FusionChamberBlockEntity::isValidInjectorAccent, "Gold Block / Amethyst Block / Draconic Casing")
                .whereTiered('F', state -> state.is(ERBlocks.FUSION_MATRIX_CORE.get()), "Draconic Fusion Matrix Core")
                .build();
    }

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

    public static boolean isValidButtressBlock(BlockState state) {
        return state.is(Blocks.POLISHED_DEEPSLATE)
                || state.is(Blocks.OBSIDIAN)
                || isValidSolidWall(state);
    }

    public static boolean isValidInjectorAccent(BlockState state) {
        return state.is(Blocks.GOLD_BLOCK)
                || state.is(Blocks.AMETHYST_BLOCK)
                || isValidArcanePillar(state);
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
    protected List<ExternalRecipeBridge.FusionEntry> getAllRecipes(Level level) {
        return ExternalRecipeBridge.getFusionRecipes(level);
    }

    @Override
    protected ResourceLocation idOf(ExternalRecipeBridge.FusionEntry entry) {
        return entry.id();
    }

    @Nullable
    @Override
    protected ExternalRecipeBridge.FusionEntry findMatchingRecipe(Level level, IItemHandler combinedInputs, ItemStack filter) {
        return ExternalRecipeBridge.findMatchingFusion(level, combinedInputs, combinedInputs.getSlots(), filter);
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
