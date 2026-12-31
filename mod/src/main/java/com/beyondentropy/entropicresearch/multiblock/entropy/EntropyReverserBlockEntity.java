package com.beyondentropy.entropicresearch.multiblock.entropy;

import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockProcessingBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.recipe.EntropyReversalRecipe;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Contrôleur du Monument Inverseur d'Entropie 9x9x9 (T12 — Beyond Entropy).
 * Hérite de la synchronisation client, de la rotation fluide 60 FPS et des items en orbite
 * d'AbstractMultiblockControllerBlockEntity, tout en ajoutant sa tempête de particules et ses sons T12.
 */
public final class EntropyReverserBlockEntity extends AbstractMultiblockProcessingBlockEntity<EntropyReversalRecipe> {
    public static final String MULTIBLOCK_ID = "entropy_reverser";

    public static final int INPUT_SLOT_0 = 0;
    public static final int INPUT_SLOT_1 = 1;
    public static final int INPUT_SLOT_2 = 2;
    public static final int INPUT_SLOT_3 = 3;
    public static final int OUTPUT_SLOT_0 = 4;
    public static final int OUTPUT_SLOT_1 = 5;
    public static final int SLOT_COUNT = 6;
    public static final int FLUID_CAPACITY = 64_000;
    public static final int BURST_DURATION_TICKS = 40;

    /** Ancien pattern 13x13x13 conservé pour compatibilité des mondes existants. */
    public static final MultiblockPattern LEGACY_PATTERN = MultiblockPattern.builder()
            .layer("???EEEEEEE???", "??EEEEEEEEE??", "?EEEEEEEEEEE?", "EEEEEEEEEEEEE", "EEEEEEEEEEEEE", "EEEEEEEEEEEEE", "EEEEEEEEEEEEE", "EEEEEEEEEEEEE", "EEEEEEEEEEEEE", "EEEEEEEEEEEEE", "?EEEEEEEEEEE?", "??EEEEEEEEE??", "???EEEEEEE???")
            .layer("???EEEC EEE???".replace(" ", ""), "??E       E??", "?E         E?", "E  P     P  E", "E           E", "E           E", "E     K     E", "E           E", "E           E", "E  P     P  E", "?E         E?", "??E       E??", "???EEEEEEE???")
            .layer("???EGGGGGE???", "??E       E??", "?E         E?", "E  P     P  E", "G           G", "G           G", "G           G", "G           G", "G           G", "E  P     P  E", "?E         E?", "??E       E??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??E       E??", "?G         G?", "E  P     P  E", "G           G", "G           G", "G           G", "G           G", "G           G", "E  P     P  E", "?G         G?", "??E       E??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??G       G??", "?G         G?", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "?G         G?", "??G       G??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??G       G??", "?G         G?", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "?G         G?", "??G       G??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??E       E??", "?E         E?", "E           E", "G           G", "G           G", "G           G", "G           G", "G           G", "E           E", "?E         E?", "??E       E??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??G       G??", "?G         G?", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "?G         G?", "??G       G??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??G       G??", "?G         G?", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "G           G", "?G         G?", "??G       G??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??E       E??", "?G         G?", "E  P     P  E", "G           G", "G           G", "G           G", "G           G", "G           G", "E  P     P  E", "?G         G?", "??E       E??", "???EGGGGGE???")
            .layer("???EGGGGGE???", "??E       E??", "?E         E?", "E  P     P  E", "G           G", "G           G", "G           G", "G           G", "G           G", "E  P     P  E", "?E         E?", "??E       E??", "???EGGGGGE???")
            .layer("???EEEEEEE???", "??E       E??", "?E         E?", "E  P     P  E", "E           E", "E           E", "E           E", "E           E", "E           E", "E  P     P  E", "?E         E?", "??E       E??", "???EEEEEEE???")
            .layer("???EEEEEEE???", "??EEGGGGGEE??", "?EEGGGGGGGEE?", "EEGGGGGGGGGEE", "EGGGGGGGGGGGE", "EGGGGGGGGGGGE", "EGGGGGGGGGGGE", "EGGGGGGGGGGGE", "EGGGGGGGGGGGE", "EEGGGGGGGGGEE", "?EEGGGGGGGEE?", "??EEGGGGGEE??", "???EEEEEEE???")
            .whereTiered('E', EntropyReverserBlockEntity::isValidSolidWall, "Reversed-Entropy Casing / Port")
            .where('P', EntropyReverserBlockEntity::isValidPylonBlock, "Draconic or Reversed-Entropy Casing (Internal Pylon)")
            .where('G', EntropyReverserBlockEntity::isValidWindowOrWall, "Entropic Horizon Glass / Casing / Port")
            .where('K', state -> state.is(ERBlocks.SINGULARITY_STABILIZER_CORE.get()), "Singularity Stabilizer Core")
            .where(' ', BlockState::isAir, "Air (Singularity Cavity)")
            .build();

    /**
     * Monument cosmique Inverseur d'Entropie 65x49x65 (T12 — Overhaul P0) :
     * Architecture 100 % sparse et ouverte (~980 blocs solides sur une enveloppe de 207 025 positions) :
     * - Plateforme de commandement frontale (z=0..6) regroupant contrôleur (32, 1, 0) et tous les ports
     * - Chaussée suspendue menant au sanctuaire octogonal central et au Singularity Stabilizer Core (32, 4, 32)
     * - 4 installations satellites autonomes aux 4 diagonales (8,8), (56,8), (8,56), (56,56) avec tours 38 blocs
     *   et double bras de confinement (inférieur & supérieur) pointés vers la singularité centrale (32, 24, 32)
     * - 4 monolithes d'horizon équatoriaux (0,24,32), (64,24,32), (32,24,0), (32,24,64) + couronne zénithale (y=48)
     */
    public static final MultiblockPattern PATTERN = buildPattern();

    private static MultiblockPattern buildPattern() {
        MultiblockPattern.Builder b = MultiblockPattern.builder();

        // 1. Réseau monumental de chaussées au sol (y=0) reliant 100 % du monument (zéro îlot flottant !)
        b.fill(27, 0, 0, 37, 0, 6, 'E'); // Plateforme de commandement frontale
        b.fill(30, 0, 0, 34, 0, 64, 'O'); // Grande avenue Nord-Sud (z=0..64)
        b.fill(0, 0, 30, 64, 0, 34, 'O'); // Grande avenue Est-Ouest (x=0..64)
        b.fill(28, 1, 0, 36, 1, 0, 'E');
        b.controller(32, 1, 0);

        // Balises lumineuses le long de la chaussée d'accès frontale
        for (int z = 8; z <= 24; z += 4) {
            b.set(30, 1, z, 'E'); b.set(34, 1, z, 'E');
            b.set(30, 2, z, 'G'); b.set(34, 2, z, 'G');
        }

        // 2. Sanctuaire central octogonal (r=7, y=0..4) + Singularity Stabilizer Core
        b.octagonFillXZ(32, 0, 32, 7, 3, 'E');
        b.octagonOutlineXZ(32, 1, 32, 7, 3, 'O');
        b.octagonFillXZ(32, 1, 32, 4, 2, 'E');
        b.octagonOutlineXZ(32, 2, 32, 4, 2, 'P');
        b.fill(31, 2, 31, 33, 3, 33, 'E');
        b.set(32, 4, 32, 'K');
        b.anchor("pedestal", 32.0, 4.5, 32.0);
        b.anchor("front_avenue", 32.0, 1.6, 2.0);
        b.anchor("center", 32.0, 24.5, 32.0);

        // 3. Quatre Citadelles Satellites diagonales ancrées au sol (8,8), (56,8), (8,56), (56,56)
        // + double bras de confinement orthogonaux + 4 grandes arches cathédrales portant la couronne zénithale !
        int[] satCoords = {8, 56};
        for (int sx : satCoords) {
            for (int sz : satCoords) {
                int ix = (sx < 32) ? 1 : -1;
                int iz = (sz < 32) ? 1 : -1;
                // Chaussée diagonale continue ancrée au sol reliant chaque satellite au sanctuaire central
                b.steppedLine(sx, 0, sz, 32, 0, 32, 'O');
                b.steppedLine(sx + ix, 0, sz, 32, 0, 32, 'E');

                // Socle citadelle octogonal (r=5, y=0..2)
                b.octagonFillXZ(sx, 0, sz, 5, 2, 'O');
                b.octagonOutlineXZ(sx, 1, sz, 5, 2, 'E');
                b.octagonFillXZ(sx, 1, sz, 3, 1, 'P');

                // Tour satellite fortifiée 3x3 nervurée (y=2..42) avec colliers pleins raccordés au fût
                for (int y = 6; y <= 38; y += 8) {
                    b.octagonFillXZ(sx, y, sz, 3, 1, 'E');
                }
                b.fill(sx - 1, 2, sz - 1, sx + 1, 38, sz + 1, 'O');
                b.pillar(sx, 2, 42, sz, 'P');
                b.pillar(sx + ix, 2, 36, sz + iz, 'G');
                b.set(sx, 43, sz, 'A');
                b.set(sx, 44, sz, 'G');
                b.anchor("outer_base", sx, 1.8, sz);
                b.anchor("outer_satellite", sx, 44.5, sz);

                // Bras de confinement inférieur 6-connecté (y=16)
                b.steppedLine(sx, 14, sz, sx + ix * 12, 16, sz + iz * 12, 'E');
                b.set(sx + ix * 12, 16, sz + iz * 12, 'A');
                b.anchor("satellite", sx + ix * 12.0, 16.0, sz + iz * 12.0);

                // Bras de confinement supérieur 6-connecté (y=32)
                b.steppedLine(sx, 35, sz, sx + ix * 12, 32, sz + iz * 12, 'P');
                b.set(sx + ix * 12, 32, sz + iz * 12, 'A');
                b.anchor("satellite", sx + ix * 12.0, 32.0, sz + iz * 12.0);

                // Grande arche cathédrale supérieure reliant le sommet du satellite (y=42) à la couronne zénithale (y=46)
                b.steppedLine(sx, 42, sz, 32, 46, 32, 'P');
            }
        }

        // 4. Quatre Tours d'Horizon cardinales ancrées au sol (y=0..28) portant l'anneau équatorial continu (y=24)
        // Est (64,32), Ouest (0,32), Sud (32,64) : tours pleines + ponts radiaux en y=24
        int[][] sideTowers = {{0, 32}, {64, 32}, {32, 64}};
        for (int[] h : sideTowers) {
            int hx = h[0], hz = h[1];
            int dx = Integer.compare(32, hx);
            int dz = Integer.compare(32, hz);
            b.pillar(hx, 0, 28, hz, 'O');
            b.pillar(hx + dx, 0, 26, hz + dz, 'E');
            b.set(hx, 29, hz, 'A');
            // Pont radial massif en y=24 reliant la tour d'horizon à l'anneau équatorial (r=16)
            b.steppedLine(hx + dx, 24, hz + dz, 32 - dx * 16, 24, 32 - dz * 16, 'E');
            b.set(hx + dx * 2, 25, hz + dz * 2, 'G');
            b.anchor("horizon", hx + dx * 2.5, 24.5, hz + dz * 2.5);
        }
        // Façade Nord (z=0) : Arche monumentale encadrant la plateforme de commandement (x=27 & x=37, y=0..28)
        b.pillar(27, 1, 28, 0, 'O'); b.pillar(27, 1, 26, 1, 'E'); b.set(27, 29, 0, 'A');
        b.pillar(37, 1, 28, 0, 'O'); b.pillar(37, 1, 26, 1, 'E'); b.set(37, 29, 0, 'A');
        b.fill(27, 24, 0, 37, 24, 1, 'E');
        b.set(32, 25, 0, 'A');
        b.steppedLine(32, 24, 1, 32, 24, 16, 'E'); // Pont radial avant vers l'anneau équatorial
        b.anchor("horizon", 32.0, 24.5, 2.5);

        // 5. Anneau équatorial continu 6-connecté (rayon 16, y=24) porté par les 4 ponts cardinaux
        b.ringXZ(32, 24, 32, 15.0, 16.8, 'E');
        b.ringXZ(32, 25, 32, 15.5, 16.5, 'G');

        // 6. Couronne zénithale (y=46..48) physiquement soutenue par les 4 arches cathédrales des satellites
        b.octagonFillXZ(32, 46, 32, 5, 2, 'E');
        b.octagonFillXZ(32, 46, 32, 3, 1, 'G');
        b.octagonFillXZ(32, 47, 32, 3, 1, 'P');
        b.set(32, 48, 32, 'A');
        b.controller(32, 1, 0);
        b.anchor("zenith", 32.0, 48.0, 32.0);

        return b
                .whereTiered('E', EntropyReverserBlockEntity::isValidSolidWall, "Reversed-Entropy Casing / Port")
                .where('P', EntropyReverserBlockEntity::isValidPylonBlock, "Draconic or Reversed-Entropy Casing")
                .where('G', EntropyReverserBlockEntity::isValidWindowOrWall, "Entropic Horizon Glass / Casing / Port")
                .where('O', EntropyReverserBlockEntity::isValidMonolithBlock, "Obsidian / Crying Obsidian / Entropic Casing")
                .where('A', EntropyReverserBlockEntity::isValidAccentBlock, "Gold Block / Entropic Casing")
                .where('K', state -> state.is(ERBlocks.SINGULARITY_STABILIZER_CORE.get()), "Singularity Stabilizer Core")
                .build();
    }

    public EntropyReverserBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.ENTROPY_REVERSER.get(), pos, state, 4, 2, false, 1, 0, FLUID_CAPACITY, 8_000);
    }

    public static boolean isValidSolidWall(BlockState state) {
        return state.is(ERBlocks.ENTROPIC_CASING.get())
                || state.is(ERBlocks.ITEM_INPUT_PORT.get())
                || state.is(ERBlocks.ITEM_OUTPUT_PORT.get())
                || state.is(ERBlocks.FLUID_INPUT_PORT.get())
                || state.is(ERBlocks.ENERGY_INPUT_PORT.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidPylonBlock(BlockState state) {
        return state.is(ERBlocks.DRACONIC_CASING.get())
                || state.is(ERBlocks.ENTROPIC_CASING.get())
                || state.is(ERBlocks.REDSTONE_PORT.get());
    }

    public static boolean isValidWindowOrWall(BlockState state) {
        return state.is(ERBlocks.ENTROPIC_GLASS.get()) || isValidSolidWall(state);
    }

    public static boolean isValidMonolithBlock(BlockState state) {
        return state.is(Blocks.OBSIDIAN)
                || state.is(Blocks.CRYING_OBSIDIAN)
                || isValidSolidWall(state);
    }

    public static boolean isValidAccentBlock(BlockState state) {
        return state.is(Blocks.GOLD_BLOCK)
                || isValidPylonBlock(state);
    }

    @Override
    protected MultiblockPattern getLegacyPattern() {
        return LEGACY_PATTERN;
    }

    @Override
    protected int getBurstDurationTicks() {
        return BURST_DURATION_TICKS;
    }

    public double getSingularityWorldX() {
        Vec3 off = getPattern().resolvePrimaryCenterOffset(getBlockState().getValue(AbstractMachineBlock.FACING));
        return worldPosition.getX() + off.x;
    }

    public double getSingularityWorldY() {
        Vec3 off = getPattern().resolvePrimaryCenterOffset(getBlockState().getValue(AbstractMachineBlock.FACING));
        return worldPosition.getY() + off.y;
    }

    public double getSingularityWorldZ() {
        Vec3 off = getPattern().resolvePrimaryCenterOffset(getBlockState().getValue(AbstractMachineBlock.FACING));
        return worldPosition.getZ() + off.z;
    }

    public ItemStack getClientOrbitItem(int index) {
        return getClientDisplayItem(index);
    }

    @Override
    public void serverTick(Level level, BlockPos pos, BlockState state) {
        super.serverTick(level, pos, state);
        if (!level.isClientSide && formed && bootComplete && level instanceof ServerLevel serverLevel) {
            tickServerEffects(serverLevel);
        }
    }

    private void tickServerEffects(ServerLevel serverLevel) {
        long gameTime = serverLevel.getGameTime();
        double cx = getSingularityWorldX();
        double cy = getSingularityWorldY();
        double cz = getSingularityWorldZ();

        if (machineState == MachineState.WORKING) {
            float ratio = maxProgress > 0 ? Mth.clamp((float) progress / (float) maxProgress, 0.0f, 1.0f) : 0.0f;
            if ((gameTime % 70L) == 0L) {
                serverLevel.playSound(null, BlockPos.containing(cx, cy, cz),
                        SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.55f, 0.65f + ratio * 0.65f);
            }
            if ((gameTime % 24L) == 0L && ratio > 0.35f) {
                serverLevel.playSound(null, BlockPos.containing(cx, cy, cz),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.45f, 0.8f + ratio * 0.9f);
            }
            if ((gameTime % 2L) == 0L) {
                int count = 2 + (int) (ratio * 5);
                for (int i = 0; i < count; i++) {
                    double angle = serverLevel.random.nextDouble() * Math.PI * 2.0;
                    double dist = 1.6 + serverLevel.random.nextDouble() * 1.6;
                    double dy = (serverLevel.random.nextDouble() - 0.5) * 2.4;
                    double px = cx + Math.cos(angle) * dist;
                    double py = cy + dy;
                    double pz = cz + Math.sin(angle) * dist;
                    serverLevel.sendParticles(
                            ParticleTypes.REVERSE_PORTAL,
                            px, py, pz,
                            0,
                            (cx - px) * 0.14,
                            (cy - py) * 0.14,
                            (cz - pz) * 0.14,
                            1.0
                    );
                }
                if (ratio > 0.65f) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.5, cz, 2, 0.18, 1.4, 0.18, 0.02);
                }
            }
        } else if ((gameTime % 10L) == 0L) {
            double angle = (gameTime * 0.08) % (Math.PI * 2.0);
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    cx + Math.cos(angle) * 1.8,
                    cy + Math.sin(angle * 2.0) * 0.45,
                    cz + Math.sin(angle) * 1.8,
                    1, 0.02, 0.02, 0.02, 0.005
            );
        }
    }

    @Override
    protected void completeRecipe(Level level, EntropyReversalRecipe recipe) {
        super.completeRecipe(level, recipe);
        if (level instanceof ServerLevel serverLevel) {
            double cx = getSingularityWorldX();
            double cy = getSingularityWorldY();
            double cz = getSingularityWorldZ();
            BlockPos centerPos = BlockPos.containing(cx, cy, cz);
            serverLevel.playSound(null, centerPos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.9f, 1.15f);
            serverLevel.playSound(null, centerPos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 0.7f, 0.65f);
            serverLevel.sendParticles(ParticleTypes.FLASH, cx, cy, cz, 1, 0, 0, 0, 0);
            spawnRadialRing(serverLevel, cx, cy, cz, 2.8, 44);
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, cx, cy, cz, 28, 1.2, 1.2, 1.2, 0.06);
        }
    }

    @Override
    protected void spawnClientAmbientParticles(Level level, BlockPos pos, BlockState state) {
        if (!ERConfig.enableAmbientParticles()) {
            return;
        }
        if (ERConfig.lightweightRenderMode() && level.random.nextInt(3) != 0) {
            return;
        }
        if (formed && machineState == MachineState.WORKING && level.random.nextInt(2) == 0) {
            double cx = getSingularityWorldX();
            double cy = getSingularityWorldY();
            double cz = getSingularityWorldZ();
            double angle = level.random.nextDouble() * Math.PI * 2.0;
            double r = 2.0 - clientIntensity * 0.7;
            level.addParticle(
                    ParticleTypes.PORTAL,
                    cx + Math.cos(angle) * r,
                    cy + (level.random.nextDouble() - 0.5) * 1.4,
                    cz + Math.sin(angle) * r,
                    -Math.cos(angle) * 0.15,
                    0.02,
                    -Math.sin(angle) * 0.15
            );
        }
    }

    private static void spawnRadialRing(ServerLevel level, double cx, double cy, double cz, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0 * i) / points;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            level.sendParticles(
                    ParticleTypes.END_ROD,
                    cx + dx * 0.5, cy, cz + dz * 0.5,
                    0,
                    dx * (radius * 0.12),
                    0.02,
                    dz * (radius * 0.12),
                    1.0
            );
        }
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
    protected RecipeType<EntropyReversalRecipe> getRecipeType() {
        return ERRecipes.ENTROPY_REVERSAL_TYPE.get();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.entropic_research.entropy_reverser_controller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new EntropyReverserMenu(containerId, playerInventory, this, containerData);
    }
}
