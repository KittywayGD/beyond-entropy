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
import net.minecraft.world.level.block.state.BlockState;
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

    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer(
                    "???EEEEEEE???",
                    "??EEEEEEEEE??",
                    "?EEEEEEEEEEE?",
                    "EEEEEEEEEEEEE",
                    "EEEEEEEEEEEEE",
                    "EEEEEEEEEEEEE",
                    "EEEEEEEEEEEEE",
                    "EEEEEEEEEEEEE",
                    "EEEEEEEEEEEEE",
                    "EEEEEEEEEEEEE",
                    "?EEEEEEEEEEE?",
                    "??EEEEEEEEE??",
                    "???EEEEEEE???"
            )
            .layer(
                    "???EEEC EEE???".replace(" ", ""),
                    "??E       E??",
                    "?E         E?",
                    "E  P     P  E",
                    "E           E",
                    "E           E",
                    "E     K     E",
                    "E           E",
                    "E           E",
                    "E  P     P  E",
                    "?E         E?",
                    "??E       E??",
                    "???EEEEEEE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??E       E??",
                    "?E         E?",
                    "E  P     P  E",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "E  P     P  E",
                    "?E         E?",
                    "??E       E??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??E       E??",
                    "?G         G?",
                    "E  P     P  E",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "E  P     P  E",
                    "?G         G?",
                    "??E       E??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??G       G??",
                    "?G         G?",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "?G         G?",
                    "??G       G??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??G       G??",
                    "?G         G?",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "?G         G?",
                    "??G       G??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??E       E??",
                    "?E         E?",
                    "E           E",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "E           E",
                    "?E         E?",
                    "??E       E??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??G       G??",
                    "?G         G?",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "?G         G?",
                    "??G       G??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??G       G??",
                    "?G         G?",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "?G         G?",
                    "??G       G??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??E       E??",
                    "?G         G?",
                    "E  P     P  E",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "E  P     P  E",
                    "?G         G?",
                    "??E       E??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EGGGGGE???",
                    "??E       E??",
                    "?E         E?",
                    "E  P     P  E",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "G           G",
                    "E  P     P  E",
                    "?E         E?",
                    "??E       E??",
                    "???EGGGGGE???"
            )
            .layer(
                    "???EEEEEEE???",
                    "??E       E??",
                    "?E         E?",
                    "E  P     P  E",
                    "E           E",
                    "E           E",
                    "E           E",
                    "E           E",
                    "E           E",
                    "E  P     P  E",
                    "?E         E?",
                    "??E       E??",
                    "???EEEEEEE???"
            )
            .layer(
                    "???EEEEEEE???",
                    "??EEGGGGGEE??",
                    "?EEGGGGGGGEE?",
                    "EEGGGGGGGGGEE",
                    "EGGGGGGGGGGGE",
                    "EGGGGGGGGGGGE",
                    "EGGGGGGGGGGGE",
                    "EGGGGGGGGGGGE",
                    "EGGGGGGGGGGGE",
                    "EEGGGGGGGGGEE",
                    "?EEGGGGGGGEE?",
                    "??EEGGGGGEE??",
                    "???EEEEEEE???"
            )
            .whereTiered('E', EntropyReverserBlockEntity::isValidSolidWall, "Reversed-Entropy Casing / Port")
            .where('P', EntropyReverserBlockEntity::isValidPylonBlock, "Draconic or Reversed-Entropy Casing (Internal Pylon)")
            .where('G', EntropyReverserBlockEntity::isValidWindowOrWall, "Entropic Horizon Glass / Casing / Port")
            .where('K', state -> state.is(ERBlocks.SINGULARITY_STABILIZER_CORE.get()), "Singularity Stabilizer Core")
            .where(' ', BlockState::isAir, "Air (Singularity Cavity)")
            .build();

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

    @Override
    protected int getBurstDurationTicks() {
        return BURST_DURATION_TICKS;
    }

    public double getSingularityWorldX() {
        Direction back = getBlockState().getValue(AbstractMachineBlock.FACING).getOpposite();
        return worldPosition.getX() + 0.5 + back.getStepX() * 6.0;
    }

    public double getSingularityWorldY() {
        return worldPosition.getY() + 5.5;
    }

    public double getSingularityWorldZ() {
        Direction back = getBlockState().getValue(AbstractMachineBlock.FACING).getOpposite();
        return worldPosition.getZ() + 0.5 + back.getStepZ() * 6.0;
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
