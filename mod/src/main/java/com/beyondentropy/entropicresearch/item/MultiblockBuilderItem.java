package com.beyondentropy.entropicresearch.item;

import com.beyondentropy.entropicresearch.advancement.ERTriggers;
import com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprint;
import com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprints;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerBlockEntity;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Constructeur de multiblocks (T1 → Endgame) :
 * - Clic droit sur un Contrôleur / Ancre : assemble automatiquement le multiblock depuis l'inventaire (ou gratuit en Créatif).
 * - Maj + Clic droit : scanne et projette des particules de guidage + liste exacte des blocs manquants sans rien poser.
 */
public final class MultiblockBuilderItem extends Item {
    public MultiblockBuilderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos anchorPos = context.getClickedPos();
        BlockState anchorState = level.getBlockState(anchorPos);
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        // Message dédié si le joueur clique un contrôleur OmniSequence (qui a déjà son Auto-Build intégré)
        ResourceLocation blockKey = BuiltInRegistries.BLOCK.getKey(anchorState.getBlock());
        if ("molecularmanipulator".equals(blockKey.getNamespace())
                && (blockKey.getPath().contains("controller")
                || blockKey.getPath().contains("singularity_hub")
                || blockKey.getPath().contains("star_computation_engine_core"))) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_omnisequence_builtin")
                                .withStyle(ChatFormatting.AQUA),
                        false
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        Optional<MultiblockBlueprint> bpOpt = MultiblockBlueprints.findByAnchor(anchorState.getBlock());
        if (bpOpt.isEmpty()) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        MultiblockBlueprint blueprint = bpOpt.get();
        Direction facing = resolveFacing(anchorState, player);
        ServerLevel serverLevel = (ServerLevel) level;

        if (player.isShiftKeyDown()) {
            runPreviewScan(serverLevel, player, anchorPos, facing, blueprint);
        } else {
            runAutoBuild(serverLevel, player, anchorPos, anchorState, facing, blueprint);
        }

        return InteractionResult.CONSUME;
    }

    private void runPreviewScan(
            ServerLevel level,
            Player player,
            BlockPos anchorPos,
            Direction facing,
            MultiblockBlueprint blueprint
    ) {
        Map<Block, Integer> missing = new LinkedHashMap<>();
        int obstructions = 0;
        int particleBudget = 40;

        for (MultiblockBlueprint.Slot slot : blueprint.slots()) {
            BlockPos wp = blueprint.toWorldPos(anchorPos, facing, slot.x(), slot.y(), slot.z());
            BlockState existing = level.getBlockState(wp);
            if (slot.isSatisfiedBy(existing)) {
                continue;
            }
            if (slot.requireAir()) {
                obstructions++;
                if (particleBudget-- > 0) {
                    spawnParticle(level, wp, true);
                }
            } else if (!existing.isAir() && !existing.canBeReplaced()) {
                obstructions++;
                if (particleBudget-- > 0) {
                    spawnParticle(level, wp, true);
                }
            } else if (slot.primaryState() != null) {
                missing.merge(slot.primaryState().getBlock(), 1, Integer::sum);
                if (particleBudget-- > 0) {
                    spawnParticle(level, wp, false);
                }
            }
        }

        if (missing.isEmpty() && obstructions == 0) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_already_complete")
                            .withStyle(ChatFormatting.GREEN),
                    false
            );
            return;
        }

        if (!missing.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_missing", formatBlockList(missing))
                            .withStyle(ChatFormatting.YELLOW),
                    false
            );
        }
        if (obstructions > 0) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_obstructed", obstructions)
                            .withStyle(ChatFormatting.RED),
                    false
            );
        }
    }

    private void runAutoBuild(
            ServerLevel level,
            Player player,
            BlockPos anchorPos,
            BlockState anchorState,
            Direction facing,
            MultiblockBlueprint blueprint
    ) {
        boolean creative = player.getAbilities().instabuild;
        int placed = 0;
        int obstructions = 0;
        BlockPos firstObstruction = null;
        Map<Block, Integer> missing = new LinkedHashMap<>();

        for (MultiblockBlueprint.Slot slot : blueprint.slots()) {
            BlockPos wp = blueprint.toWorldPos(anchorPos, facing, slot.x(), slot.y(), slot.z());
            if (!level.isInWorldBounds(wp)) {
                obstructions++;
                continue;
            }
            BlockState existing = level.getBlockState(wp);
            if (slot.isSatisfiedBy(existing)) {
                continue;
            }

            if (slot.requireAir()) {
                obstructions++;
                if (firstObstruction == null) firstObstruction = wp;
                spawnParticle(level, wp, true);
                continue;
            }

            if (!existing.isAir() && !existing.canBeReplaced()) {
                obstructions++;
                if (firstObstruction == null) firstObstruction = wp;
                spawnParticle(level, wp, true);
                continue;
            }

            BlockState chosen = selectAndConsume(player, creative, slot);
            if (chosen == null) {
                if (slot.primaryState() != null) {
                    missing.merge(slot.primaryState().getBlock(), 1, Integer::sum);
                }
                continue;
            }

            BlockState oriented = MultiblockBlueprint.rotateFromSouth(chosen, facing);
            level.setBlock(wp, oriented, Block.UPDATE_ALL);
            if (placed < 48) {
                spawnParticle(level, wp, false);
            }
            placed++;
        }

        if (placed > 0) {
            boolean complete = missing.isEmpty() && obstructions == 0;
            level.playSound(
                    null,
                    anchorPos,
                    complete ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.STONE_PLACE,
                    SoundSource.BLOCKS,
                    0.9F,
                    complete ? 1.15F : 1.0F
            );
            triggerEntropicValidation(level, player, anchorPos, anchorState);
        }

        if (missing.isEmpty() && obstructions == 0) {
            if (placed > 0) {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_complete", placed)
                                .withStyle(ChatFormatting.GREEN),
                        false
                );
            } else {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_already_complete")
                                .withStyle(ChatFormatting.GREEN),
                        false
                );
            }
            return;
        }

        if (placed > 0) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_partial", placed)
                            .withStyle(ChatFormatting.AQUA),
                    false
            );
        }
        if (!missing.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_missing", formatBlockList(missing))
                            .withStyle(ChatFormatting.YELLOW),
                    false
            );
        }
        if (obstructions > 0 && firstObstruction != null) {
            player.displayClientMessage(
                    Component.translatable(
                                    "message.entropic_research.builder_obstructed_at",
                                    obstructions,
                                    firstObstruction.getX(),
                                    firstObstruction.getY(),
                                    firstObstruction.getZ()
                            )
                            .withStyle(ChatFormatting.RED),
                    false
            );
        }
    }

    private static BlockState selectAndConsume(Player player, boolean creative, MultiblockBlueprint.Slot slot) {
        BlockState primary = slot.primaryState();
        BlockState fallback = slot.fallbackState();
        if (primary == null) {
            return null;
        }
        if (creative) {
            return primary;
        }
        if (consumeBlockItem(player.getInventory(), primary.getBlock())) {
            return primary;
        }
        if (fallback != null && consumeBlockItem(player.getInventory(), fallback.getBlock())) {
            return fallback;
        }
        return null;
    }

    private static boolean consumeBlockItem(Inventory inv, Block block) {
        Item target = block.asItem();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && s.is(target)) {
                s.shrink(1);
                inv.setChanged();
                return true;
            }
        }
        return false;
    }

    private static void triggerEntropicValidation(Level level, Player player, BlockPos pos, BlockState state) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (be instanceof BlastFurnaceControllerBlockEntity bf) {
            MultiblockPattern.ValidationResult res = bf.validateStructure(level, state);
            if (res.valid()) {
                ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, BlastFurnaceControllerBlockEntity.MULTIBLOCK_ID);
            }
        } else if (be instanceof DistillationTowerBlockEntity dt) {
            MultiblockPattern.ValidationResult res = dt.validateStructure(level, state);
            if (res.valid()) {
                ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, DistillationTowerBlockEntity.MULTIBLOCK_ID);
            }
        } else if (be instanceof CleanroomBlockEntity cr) {
            MultiblockPattern.ValidationResult res = cr.validateStructure(level, state);
            if (res.valid()) {
                ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, CleanroomBlockEntity.MULTIBLOCK_ID);
            }
        } else if (be instanceof ConvergenceChamberBlockEntity cc) {
            MultiblockPattern.ValidationResult res = cc.validateStructure(level, state);
            if (res.valid()) {
                ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, ConvergenceChamberBlockEntity.MULTIBLOCK_ID);
            }
        } else if (be instanceof PlasmaSynthesizerBlockEntity ps) {
            MultiblockPattern.ValidationResult res = ps.validateStructure(level, state);
            if (res.valid()) {
                ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, PlasmaSynthesizerBlockEntity.MULTIBLOCK_ID);
            }
        } else if (be instanceof EntropyReverserBlockEntity er) {
            MultiblockPattern.ValidationResult res = er.validateStructure(level, state);
            if (res.valid()) {
                ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, EntropyReverserBlockEntity.MULTIBLOCK_ID);
            }
        }
    }

    private static Direction resolveFacing(BlockState state, Player player) {
        for (Property<?> prop : state.getProperties()) {
            if (prop instanceof DirectionProperty dp && "facing".equals(dp.getName())) {
                Direction d = state.getValue(dp);
                if (d.getAxis().isHorizontal()) {
                    return d;
                }
            }
        }
        return player.getDirection().getOpposite();
    }

    private static void spawnParticle(ServerLevel level, BlockPos pos, boolean obstruction) {
        level.sendParticles(
                obstruction ? ParticleTypes.FLAME : ParticleTypes.END_ROD,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                obstruction ? 5 : 2,
                0.18,
                0.18,
                0.18,
                0.01
        );
    }

    private static Component formatBlockList(Map<Block, Integer> missing) {
        MutableComponent result = Component.empty();
        int shown = 0;
        for (Map.Entry<Block, Integer> entry : missing.entrySet()) {
            if (shown > 0) {
                result.append(Component.literal(", "));
            }
            result.append(Component.literal(entry.getValue() + "x "))
                    .append(Component.translatable(entry.getKey().getDescriptionId()));
            if (++shown >= 5) {
                int rest = missing.size() - shown;
                if (rest > 0) {
                    result.append(Component.literal(" (+" + rest + ")"));
                }
                break;
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.use").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.shift").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.compat").withStyle(ChatFormatting.DARK_GRAY));
    }
}
