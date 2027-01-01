package com.beyondentropy.entropicresearch.item;

import com.beyondentropy.entropicresearch.advancement.ERTriggers;
import com.beyondentropy.entropicresearch.compat.ae2.AE2BuilderBridge;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.multiblock.IMultiblockController;
import com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprint;
import com.beyondentropy.entropicresearch.multiblock.MultiblockBlueprints;
import com.beyondentropy.entropicresearch.multiblock.MultiblockPattern;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Constructeur de multiblocks (T1 → Endgame, Phase A + A.5) :
 * - Clic droit sur un Contrôleur / Ancre : assemble automatiquement le multiblock depuis l'inventaire (ou gratuit en Créatif).
 * - Clic droit avec un revêtement de grade structurel supérieur en main secondaire : améliore la structure sur place
 *   sans la démonter et restitue les anciens blocs au joueur.
 * - Maj + Clic droit : scanne et projette des particules de guidage + liste exacte des blocs manquants sans rien poser.
 */
public final class MultiblockBuilderItem extends Item {
    private static final String TAG_DISMANTLE = "er_dismantle_mode";
    private static final String TAG_AE2_DIM = "er_ae2_dim";
    private static final String TAG_AE2_X = "er_ae2_x";
    private static final String TAG_AE2_Y = "er_ae2_y";
    private static final String TAG_AE2_Z = "er_ae2_z";
    private static final int MAX_PLACE_PER_CLICK_SURVIVAL = 2048;
    private static final int MAX_PLACE_PER_CLICK_CREATIVE = 4096;
    private static final int MAX_DISMANTLE_PER_CLICK = 4096;

    private enum ConsumedSource {
        CREATIVE,
        INVENTORY,
        AE2
    }

    private record ConsumedBlock(BlockState state, ConsumedSource source) {}

    public record AE2Link(ResourceKey<Level> dimension, BlockPos pos) {}

    public MultiblockBuilderItem(Properties properties) {
        super(properties);
    }

    public static boolean isDismantleMode(ItemStack stack) {
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        return custom != null && custom.copyTag().getBoolean(TAG_DISMANTLE);
    }

    public static void setDismantleMode(ItemStack stack, boolean dismantle) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(TAG_DISMANTLE, dismantle));
    }

    public static @Nullable AE2Link getAE2Link(ItemStack stack) {
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return null;
        }
        CompoundTag tag = custom.copyTag();
        if (!tag.contains(TAG_AE2_DIM)) {
            return null;
        }
        ResourceLocation dimLoc = ResourceLocation.tryParse(tag.getString(TAG_AE2_DIM));
        if (dimLoc == null) {
            return null;
        }
        ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimLoc);
        BlockPos pos = new BlockPos(tag.getInt(TAG_AE2_X), tag.getInt(TAG_AE2_Y), tag.getInt(TAG_AE2_Z));
        return new AE2Link(dimKey, pos);
    }

    public static void setAE2Link(ItemStack stack, ResourceKey<Level> dimension, BlockPos pos) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putString(TAG_AE2_DIM, dimension.location().toString());
            tag.putInt(TAG_AE2_X, pos.getX());
            tag.putInt(TAG_AE2_Y, pos.getY());
            tag.putInt(TAG_AE2_Z, pos.getZ());
        });
    }

    public static void clearAE2Link(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.remove(TAG_AE2_DIM);
            tag.remove(TAG_AE2_X);
            tag.remove(TAG_AE2_Y);
            tag.remove(TAG_AE2_Z);
        });
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                boolean next = !isDismantleMode(stack);
                setDismantleMode(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS,
                        0.6F, next ? 0.75F : 1.15F);
                player.displayClientMessage(
                        Component.translatable(next
                                        ? "message.entropic_research.builder_mode_dismantle"
                                        : "message.entropic_research.builder_mode_build")
                                .withStyle(next ? ChatFormatting.GOLD : ChatFormatting.GREEN),
                        true
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, usedHand);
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
            // Maj + Clic droit sur n'importe quel bloc du réseau AE2 : lie (ou délie) le constructeur au réseau ME !
            if (player.isShiftKeyDown() && AE2BuilderBridge.isAE2GridHost(level, anchorPos)) {
                if (!level.isClientSide) {
                    AE2Link current = getAE2Link(stack);
                    if (current != null
                            && current.dimension().equals(level.dimension())
                            && current.pos().equals(anchorPos)) {
                        clearAE2Link(stack);
                        level.playSound(null, anchorPos, SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.65F, 0.75F);
                        player.displayClientMessage(
                                Component.translatable("message.entropic_research.builder_ae2_unlinked")
                                        .withStyle(ChatFormatting.YELLOW),
                                false
                        );
                    } else {
                        setAE2Link(stack, level.dimension(), anchorPos);
                        level.playSound(null, anchorPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
                        player.displayClientMessage(
                                Component.translatable(
                                        "message.entropic_research.builder_ae2_linked",
                                        anchorPos.getX(),
                                        anchorPos.getY(),
                                        anchorPos.getZ(),
                                        level.dimension().location().getPath()
                                ).withStyle(ChatFormatting.AQUA),
                                false
                        );
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            // Rotation en 1 clic des machines mono-blocs orientables sans les casser
            if (anchorState.getBlock() instanceof AbstractMachineBlock
                    && anchorState.hasProperty(AbstractMachineBlock.FACING)) {
                if (!level.isClientSide && level instanceof ServerLevel serverLevel
                        && canModifyPos(serverLevel, player, anchorPos)) {
                    Direction nextFacing = anchorState.getValue(AbstractMachineBlock.FACING).getClockWise();
                    BlockState rotated = anchorState.setValue(AbstractMachineBlock.FACING, nextFacing);
                    if (tryPlaceBlock(serverLevel, player, anchorPos, anchorState, rotated)) {
                        level.playSound(null, anchorPos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.65F, 1.35F);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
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
        } else if (isDismantleMode(stack)) {
            runDismantle(serverLevel, player, stack, anchorPos, anchorState, facing, blueprint);
        } else {
            runAutoBuild(serverLevel, player, stack, anchorPos, anchorState, facing, blueprint);
        }

        return InteractionResult.CONSUME;
    }

    private void runDismantle(
            ServerLevel level,
            Player player,
            ItemStack builderStack,
            BlockPos anchorPos,
            BlockState anchorState,
            Direction facing,
            MultiblockBlueprint blueprint
    ) {
        boolean creative = player.getAbilities().instabuild;
        AE2Link ae2Link = creative ? null : getAE2Link(builderStack);
        AE2BuilderBridge.GridHandle ae2 = ae2Link != null
                ? AE2BuilderBridge.resolveGrid(level.getServer(), ae2Link.dimension(), ae2Link.pos(), player)
                : null;
        Map<Block, Integer> collected = new LinkedHashMap<>();
        int removed = 0;

        for (MultiblockBlueprint.Slot slot : blueprint.slots()) {
            if (slot.requireAir()) {
                continue;
            }
            BlockPos wp = blueprint.toWorldPos(anchorPos, facing, slot.x(), slot.y(), slot.z());
            if (wp.equals(anchorPos) || !level.isInWorldBounds(wp) || !level.isLoaded(wp)) {
                continue;
            }
            BlockState existing = level.getBlockState(wp);
            if (existing.isAir() || !slot.isSatisfiedBy(existing)) {
                continue;
            }
            if (!canBreakBlock(level, player, wp, existing)) {
                continue;
            }
            // Les contenus des ports (MultiblockPortBlock#onRemove) ne sont droppés qu'une fois setBlock confirmé.
            if (!level.setBlock(wp, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)
                    || !level.getBlockState(wp).isAir()) {
                continue;
            }
            collected.merge(existing.getBlock(), 1, Integer::sum);
            removed++;
            if (removed >= MAX_DISMANTLE_PER_CLICK) {
                break;
            }
        }

        if (removed > 0) {
            long storedInAe2 = 0L;
            if (!creative) {
                for (Map.Entry<Block, Integer> entry : collected.entrySet()) {
                    int remaining = entry.getValue();
                    if (ae2 != null) {
                        long inserted = AE2BuilderBridge.insertItem(ae2, entry.getKey().asItem(), remaining);
                        storedInAe2 += inserted;
                        remaining -= (int) inserted;
                    }
                    if (remaining > 0) {
                        giveBlocksToPlayer(player, entry.getKey(), remaining);
                    }
                }
            }
            triggerEntropicValidation(level, player, anchorPos, anchorState);
            level.playSound(null, anchorPos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.9F, 0.9F);
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_dismantled", removed)
                            .withStyle(ChatFormatting.GOLD),
                    false
            );
            if (storedInAe2 > 0L) {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_ae2_stored", storedInAe2)
                                .withStyle(ChatFormatting.AQUA),
                        false
                );
            }
            return;
        }

        // 2e clic sur un contrôleur déjà nu : vérifie les droits et la réussite avant restitution
        // (AbstractMultiblockControllerBlock#onRemove gère dropContents uniquement si setBlock réussit)
        if (!canBreakBlock(level, player, anchorPos, anchorState)) {
            return;
        }
        if (!level.setBlock(anchorPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)
                || !level.getBlockState(anchorPos).isAir()) {
            return;
        }
        if (!creative) {
            long ins = ae2 != null ? AE2BuilderBridge.insertItem(ae2, anchorState.getBlock().asItem(), 1L) : 0L;
            if (ins == 0L) {
                giveBlocksToPlayer(player, anchorState.getBlock(), 1);
            }
        }
        level.playSound(null, anchorPos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.85F, 1.1F);
        player.displayClientMessage(
                Component.translatable("message.entropic_research.builder_dismantled_controller")
                        .withStyle(ChatFormatting.GOLD),
                true
        );
    }

    private static void giveBlocksToPlayer(Player player, Block block, int count) {
        int remaining = count;
        int maxStack = Math.max(1, block.asItem().getDefaultMaxStackSize());
        while (remaining > 0) {
            int give = Math.min(remaining, maxStack);
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(block, give));
            remaining -= give;
        }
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

        int unloaded = 0;
        for (MultiblockBlueprint.Slot slot : blueprint.slots()) {
            BlockPos wp = blueprint.toWorldPos(anchorPos, facing, slot.x(), slot.y(), slot.z());
            if (!level.isLoaded(wp)) {
                unloaded++;
                continue;
            }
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

        player.displayClientMessage(
                Component.translatable(
                                "message.entropic_research.builder_footprint",
                                blueprint.width(),
                                blueprint.height(),
                                blueprint.depth(),
                                blueprint.solidSlotCount() + 1
                        )
                        .withStyle(ChatFormatting.AQUA),
                false
        );
        if (unloaded > 0) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_unloaded_chunks", unloaded)
                            .withStyle(ChatFormatting.RED),
                    false
            );
        }
        if (missing.isEmpty() && obstructions == 0 && unloaded == 0) {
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
            ItemStack builderStack,
            BlockPos anchorPos,
            BlockState anchorState,
            Direction facing,
            MultiblockBlueprint blueprint
    ) {
        boolean creative = player.getAbilities().instabuild;
        AE2Link ae2Link = creative ? null : getAE2Link(builderStack);
        AE2BuilderBridge.GridHandle ae2 = ae2Link != null
                ? AE2BuilderBridge.resolveGrid(level.getServer(), ae2Link.dimension(), ae2Link.pos(), player)
                : null;
        if (ae2Link != null && ae2 == null) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_ae2_offline")
                            .withStyle(ChatFormatting.GOLD),
                    false
            );
        }

        int placeBudget = creative ? MAX_PLACE_PER_CLICK_CREATIVE : MAX_PLACE_PER_CLICK_SURVIVAL;
        int placed = 0;
        int[] fromAe2 = {0};
        int obstructions = 0;
        int unloaded = 0;
        boolean budgetReached = false;
        BlockPos firstObstruction = null;
        Map<Block, Integer> missing = new LinkedHashMap<>();

        for (MultiblockBlueprint.Slot slot : blueprint.slots()) {
            BlockPos wp = blueprint.toWorldPos(anchorPos, facing, slot.x(), slot.y(), slot.z());
            if (!level.isInWorldBounds(wp)) {
                obstructions++;
                continue;
            }
            if (!level.isLoaded(wp)) {
                unloaded++;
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

            if (placed >= placeBudget) {
                budgetReached = true;
                continue;
            }

            if (!canModifyPos(level, player, wp)) {
                obstructions++;
                if (firstObstruction == null) firstObstruction = wp;
                spawnParticle(level, wp, true);
                continue;
            }

            ConsumedBlock consumed = selectAndConsume(player, creative, ae2, fromAe2, slot);
            if (consumed == null) {
                if (slot.primaryState() != null) {
                    missing.merge(slot.primaryState().getBlock(), 1, Integer::sum);
                }
                continue;
            }

            BlockState oriented = MultiblockBlueprint.rotateFromSouth(consumed.state(), facing);
            if (!tryPlaceBlock(level, player, wp, existing, oriented)) {
                refundConsumed(player, ae2, fromAe2, consumed);
                obstructions++;
                if (firstObstruction == null) firstObstruction = wp;
                spawnParticle(level, wp, true);
                continue;
            }
            if (placed < 48) {
                spawnParticle(level, wp, false);
            }
            placed++;
        }

        if (placed > 0) {
            boolean complete = missing.isEmpty() && obstructions == 0 && unloaded == 0 && !budgetReached;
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

        if (unloaded > 0) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_unloaded_chunks", unloaded)
                            .withStyle(ChatFormatting.RED),
                    false
            );
        }

        if (missing.isEmpty() && obstructions == 0 && unloaded == 0 && !budgetReached) {
            if (placed > 0) {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_complete", placed)
                                .withStyle(ChatFormatting.GREEN),
                        false
                );
                if (fromAe2[0] > 0) {
                    player.displayClientMessage(
                            Component.translatable("message.entropic_research.builder_ae2_pulled", fromAe2[0])
                                    .withStyle(ChatFormatting.AQUA),
                            false
                    );
                }
                return;
            }
            // Structure déjà complète : tenter une amélioration structurelle sur place si le joueur tient un bloc de grade supérieur en main secondaire
            if (tryInPlaceTierUpgrade(level, player, ae2, anchorPos, anchorState, facing, blueprint, creative)) {
                return;
            }
            triggerEntropicValidation(level, player, anchorPos, anchorState);
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_already_complete")
                            .withStyle(ChatFormatting.GREEN),
                    false
            );
            return;
        }

        if (placed > 0) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_partial", placed)
                            .withStyle(ChatFormatting.AQUA),
                    false
            );
            if (fromAe2[0] > 0) {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_ae2_pulled", fromAe2[0])
                                .withStyle(ChatFormatting.AQUA),
                        false
                );
            }
        }
        if (!missing.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.builder_missing", formatBlockList(missing))
                            .withStyle(ChatFormatting.YELLOW),
                    false
            );
            // Déclenche automatiquement l'autocraft AE2 pour tous les blocs manquants disposant d'un pattern !
            if (!creative && ae2 != null && player instanceof ServerPlayer serverPlayer) {
                AE2BuilderBridge.queueAutocrafts(serverPlayer, ae2, missing);
            }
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

    /**
     * Remplace sur place les revêtements de grade inférieur par le bloc de grade supérieur tenu en main secondaire,
     * sans démonter la structure et en restituant les anciens blocs au joueur ou dans AE2 (Section 6).
     */
    private boolean tryInPlaceTierUpgrade(
            ServerLevel level,
            Player player,
            @Nullable AE2BuilderBridge.GridHandle ae2,
            BlockPos anchorPos,
            BlockState anchorState,
            Direction facing,
            MultiblockBlueprint blueprint,
            boolean creative
    ) {
        ItemStack offhand = player.getOffhandItem();
        if (!(offhand.getItem() instanceof BlockItem blockItem)) {
            return false;
        }
        Block targetBlock = blockItem.getBlock();
        BlockState targetState = targetBlock.defaultBlockState();
        StructuralTier targetTier = StructuralTier.ofBlock(targetState);
        if (targetTier == StructuralTier.NONE) {
            return false;
        }

        int upgraded = 0;
        int remainingNeeded = 0;
        for (MultiblockBlueprint.Slot slot : blueprint.slots()) {
            if (slot.requireAir() || slot.validExisting() == null || !slot.validExisting().test(targetState)) {
                continue;
            }
            BlockPos wp = blueprint.toWorldPos(anchorPos, facing, slot.x(), slot.y(), slot.z());
            if (!level.isInWorldBounds(wp) || !level.isLoaded(wp)) {
                continue;
            }
            BlockState existing = level.getBlockState(wp);
            if (existing.is(targetBlock)) {
                continue;
            }
            StructuralTier currentTier = StructuralTier.ofBlock(existing);
            // Ne jamais remplacer des ports (NONE) ni rétrograder un bloc de grade supérieur/égal
            if (currentTier == StructuralTier.NONE || currentTier.level() >= targetTier.level()) {
                continue;
            }
            if (!canBreakBlock(level, player, wp, existing)) {
                continue;
            }
            ConsumedSource source = ConsumedSource.CREATIVE;
            if (!creative) {
                if (consumeBlockItem(player.getInventory(), targetBlock)) {
                    source = ConsumedSource.INVENTORY;
                } else if (ae2 != null && AE2BuilderBridge.extractItem(ae2, targetBlock.asItem(), 1L) == 1L) {
                    source = ConsumedSource.AE2;
                } else {
                    remainingNeeded++;
                    continue;
                }
            }
            BlockState oriented = MultiblockBlueprint.rotateFromSouth(targetState, facing);
            if (!tryPlaceBlock(level, player, wp, existing, oriented)) {
                refundConsumed(player, ae2, null, new ConsumedBlock(targetState, source));
                continue;
            }
            if (!creative) {
                long ins = ae2 != null ? AE2BuilderBridge.insertItem(ae2, existing.getBlock().asItem(), 1L) : 0L;
                if (ins == 0L) {
                    ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(existing.getBlock()));
                }
            }
            if (upgraded < 48) {
                spawnParticle(level, wp, false);
            }
            upgraded++;
        }

        if (upgraded == 0 && remainingNeeded == 0) {
            return false;
        }

        if (upgraded > 0) {
            level.playSound(null, anchorPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.25F);
            triggerEntropicValidation(level, player, anchorPos, anchorState);
        }

        if (remainingNeeded == 0) {
            player.displayClientMessage(
                    Component.translatable(
                            "message.entropic_research.builder_upgraded",
                            upgraded,
                            Component.translatable(targetTier.translationKey())
                    ).withStyle(ChatFormatting.AQUA),
                    false
            );
        } else {
            player.displayClientMessage(
                    Component.translatable(
                            "message.entropic_research.builder_upgraded_partial",
                            upgraded,
                            remainingNeeded,
                            Component.translatable(targetBlock.getDescriptionId())
                    ).withStyle(ChatFormatting.YELLOW),
                    false
            );
            if (!creative && ae2 != null && player instanceof ServerPlayer serverPlayer) {
                AE2BuilderBridge.queueAutocrafts(serverPlayer, ae2, Map.of(targetBlock, remainingNeeded));
            }
        }
        return true;
    }

    private static boolean canModifyPos(ServerLevel level, Player player, BlockPos pos) {
        return level.isInWorldBounds(pos)
                && level.isLoaded(pos)
                && player.mayBuild()
                && level.mayInteract(player, pos);
    }

    private static boolean canBreakBlock(ServerLevel level, Player player, BlockPos pos, BlockState state) {
        if (!canModifyPos(level, player, pos)) {
            return false;
        }
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(level, pos, state, player);
        return !NeoForge.EVENT_BUS.post(event).isCanceled();
    }

    private static boolean tryPlaceBlock(
            ServerLevel level,
            Player player,
            BlockPos pos,
            BlockState previousState,
            BlockState newState
    ) {
        if (!canModifyPos(level, player, pos)) {
            return false;
        }
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, newState, Block.UPDATE_ALL)) {
            return false;
        }
        BlockEvent.EntityPlaceEvent event = new BlockEvent.EntityPlaceEvent(
                snapshot, level.getBlockState(pos.below()), player);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            if (!snapshot.restore(Block.UPDATE_ALL)) {
                level.setBlock(pos, previousState, Block.UPDATE_ALL);
            }
            return false;
        }
        return level.getBlockState(pos).is(newState.getBlock());
    }

    private static void refundConsumed(
            Player player,
            @Nullable AE2BuilderBridge.GridHandle ae2,
            @Nullable int[] fromAe2Counter,
            ConsumedBlock consumed
    ) {
        if (consumed.source() == ConsumedSource.CREATIVE) {
            return;
        }
        Block block = consumed.state().getBlock();
        if (consumed.source() == ConsumedSource.AE2) {
            if (fromAe2Counter != null && fromAe2Counter[0] > 0) {
                fromAe2Counter[0]--;
            }
            if (ae2 != null && AE2BuilderBridge.insertItem(ae2, block.asItem(), 1L) == 1L) {
                return;
            }
        }
        giveBlocksToPlayer(player, block, 1);
    }

    @Nullable
    private static ConsumedBlock selectAndConsume(
            Player player,
            boolean creative,
            @Nullable AE2BuilderBridge.GridHandle ae2,
            int[] fromAe2Counter,
            MultiblockBlueprint.Slot slot
    ) {
        BlockState primary = slot.primaryState();
        BlockState fallback = slot.fallbackState();
        if (primary == null) {
            return null;
        }
        if (creative) {
            return new ConsumedBlock(primary, ConsumedSource.CREATIVE);
        }
        if (consumeBlockItem(player.getInventory(), primary.getBlock())) {
            return new ConsumedBlock(primary, ConsumedSource.INVENTORY);
        }
        if (ae2 != null && AE2BuilderBridge.extractItem(ae2, primary.getBlock().asItem(), 1L) == 1L) {
            fromAe2Counter[0]++;
            return new ConsumedBlock(primary, ConsumedSource.AE2);
        }
        // Accepte aussi toutes les variantes de cuivre (cirées / oxydées / taillées) sur les slots de cuivre
        if (primary.is(Blocks.COPPER_BLOCK)) {
            for (Block copper : MultiblockPattern.COPPER_BLOCK_VARIANTS) {
                if (copper == Blocks.COPPER_BLOCK) {
                    continue;
                }
                if (consumeBlockItem(player.getInventory(), copper)) {
                    return new ConsumedBlock(copper.defaultBlockState(), ConsumedSource.INVENTORY);
                }
                if (ae2 != null && AE2BuilderBridge.extractItem(ae2, copper.asItem(), 1L) == 1L) {
                    fromAe2Counter[0]++;
                    return new ConsumedBlock(copper.defaultBlockState(), ConsumedSource.AE2);
                }
            }
        }
        if (fallback != null && consumeBlockItem(player.getInventory(), fallback.getBlock())) {
            return new ConsumedBlock(fallback, ConsumedSource.INVENTORY);
        }
        if (fallback != null && ae2 != null
                && AE2BuilderBridge.extractItem(ae2, fallback.getBlock().asItem(), 1L) == 1L) {
            fromAe2Counter[0]++;
            return new ConsumedBlock(fallback, ConsumedSource.AE2);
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
        if (be instanceof IMultiblockController controller) {
            MultiblockPattern.ValidationResult res = controller.validateStructure(level, state);
            if (res.valid()) {
                ERTriggers.MULTIBLOCK_FORMED.get().trigger(serverPlayer, controller.getMultiblockId());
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
        boolean dismantle = isDismantleMode(stack);
        tooltip.add(Component.translatable(dismantle
                        ? "tooltip.entropic_research.builder.mode_dismantle"
                        : "tooltip.entropic_research.builder.mode_build")
                .withStyle(dismantle ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        AE2Link ae2Link = getAE2Link(stack);
        if (ae2Link != null) {
            tooltip.add(Component.translatable(
                    "tooltip.entropic_research.builder.ae2_linked",
                    ae2Link.pos().getX(),
                    ae2Link.pos().getY(),
                    ae2Link.pos().getZ(),
                    ae2Link.dimension().location().getPath()
            ).withStyle(ChatFormatting.AQUA));
        } else if (AE2BuilderBridge.isLoaded()) {
            tooltip.add(Component.translatable("tooltip.entropic_research.builder.ae2_hint")
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.use").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.upgrade").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.dismantle").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.rotate").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.shift").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.entropic_research.builder.compat").withStyle(ChatFormatting.DARK_GRAY));
    }
}
