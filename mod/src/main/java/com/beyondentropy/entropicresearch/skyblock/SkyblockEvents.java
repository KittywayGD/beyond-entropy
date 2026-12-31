package com.beyondentropy.entropicresearch.skyblock;

import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.EntropicResearch;
import com.mojang.brigadier.Command;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Événements Skyblock natifs :
 * - Génération unique de l'île de départ sur les mondes `entropic_research:skyblock`
 * - Téléportation sûre à la 1ʳᵉ connexion
 * - Filet de sécurité anti-chute dans le vide (Y < -58 -> retour sur l'île)
 * - Scellement complet du Nether (portails + voyage dimensionnel) configurable via ERConfig
 * - Commande `/be_island home | regenerate | info`
 */
@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class SkyblockEvents {
    private static final Map<UUID, Long> LAST_NETHER_WARN_TICK = new ConcurrentHashMap<>();

    private SkyblockEvents() {}

    @SubscribeEvent
    public static void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        if (ERConfig.isNetherDisabled()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickObsidian(PlayerInteractEvent.RightClickBlock event) {
        if (!ERConfig.isNetherDisabled() || event.getLevel().isClientSide()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
            return;
        }
        if (event.getLevel().getBlockState(event.getPos()).is(Blocks.OBSIDIAN)) {
            if (event.getEntity() instanceof ServerPlayer player) {
                notifyNetherDisabled(player);
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onDimensionTravel(EntityTravelToDimensionEvent event) {
        if (!ERConfig.isNetherDisabled()) {
            return;
        }
        if (event.getDimension().equals(Level.NETHER)) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer player) {
                notifyNetherDisabled(player);
            }
        }
    }

    private static void notifyNetherDisabled(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        Long last = LAST_NETHER_WARN_TICK.get(player.getUUID());
        if (last != null && now - last < 40L) {
            return;
        }
        LAST_NETHER_WARN_TICK.put(player.getUUID(), now);
        player.displayClientMessage(
                Component.translatable("message.entropic_research.nether_disabled")
                        .withStyle(ChatFormatting.RED),
                false
        );
    }

    public static boolean isSkyblockOverworld(ServerLevel level) {
        return level.dimension() == Level.OVERWORLD
                && level.getChunkSource().getGenerator() instanceof SkyblockChunkGenerator;
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel serverLevel && serverLevel.dimension() == Level.OVERWORLD) {
            applyDefaultGamerulesOnce(serverLevel);
            if (isSkyblockOverworld(serverLevel)) {
                ensureIslandExists(serverLevel);
            }
        }
    }

    private static void applyDefaultGamerulesOnce(ServerLevel overworld) {
        SkyblockSavedData data = SkyblockSavedData.get(overworld);
        if (!data.areDefaultGamerulesApplied()) {
            GameRules rules = overworld.getGameRules();
            rules.getRule(GameRules.RULE_DOINSOMNIA).set(false, overworld.getServer());
            rules.getRule(GameRules.RULE_DOFIRETICK).set(false, overworld.getServer());
            data.setDefaultGamerulesApplied(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel overworld = player.server.overworld();
        if (!isSkyblockOverworld(overworld)) {
            return;
        }

        ensureIslandExists(overworld);
        SkyblockSavedData data = SkyblockSavedData.get(overworld);
        if (data.markPlayerInitialized(player.getUUID())) {
            teleportToIsland(overworld, player);
            player.displayClientMessage(
                    Component.translatable("message.entropic_research.skyblock.welcome")
                            .withStyle(ChatFormatting.AQUA),
                    false
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.getY() >= -58.0 || player.isSpectator()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!isSkyblockOverworld(level)) {
            return;
        }

        teleportToIsland(level, player);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.2F);
        player.displayClientMessage(
                Component.translatable("message.entropic_research.skyblock.void_rescue")
                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                true
        );
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("be_island")
                        .then(Commands.literal("home").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel overworld = player.server.overworld();
                            if (!isSkyblockOverworld(overworld)) {
                                ctx.getSource().sendFailure(Component.translatable("message.entropic_research.skyblock.not_skyblock"));
                                return 0;
                            }
                            ensureIslandExists(overworld);
                            teleportToIsland(overworld, player);
                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("message.entropic_research.skyblock.teleported")
                                            .withStyle(ChatFormatting.GREEN),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("setspawn")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    ServerLevel overworld = player.server.overworld();
                                    if (!isSkyblockOverworld(overworld)) {
                                        ctx.getSource().sendFailure(Component.translatable("message.entropic_research.skyblock.not_skyblock"));
                                        return 0;
                                    }
                                    if (player.serverLevel() != overworld) {
                                        ctx.getSource().sendFailure(Component.translatable("message.entropic_research.skyblock.overworld_only"));
                                        return 0;
                                    }
                                    BlockPos newPos = player.blockPosition();
                                    float yaw = player.getYRot();
                                    SkyblockSavedData.get(overworld).setCustomSpawn(newPos, yaw);
                                    overworld.setDefaultSpawnPos(newPos, yaw);
                                    ctx.getSource().sendSuccess(
                                            () -> Component.translatable(
                                                    "message.entropic_research.skyblock.spawn_set",
                                                    newPos.getX(), newPos.getY(), newPos.getZ()
                                            ).withStyle(ChatFormatting.GREEN),
                                            false
                                    );
                                    return Command.SINGLE_SUCCESS;
                                })
                                .then(Commands.literal("reset").executes(ctx -> {
                                    ServerLevel overworld = ctx.getSource().getServer().overworld();
                                    if (!isSkyblockOverworld(overworld)) {
                                        ctx.getSource().sendFailure(Component.translatable("message.entropic_research.skyblock.not_skyblock"));
                                        return 0;
                                    }
                                    SkyblockSavedData.get(overworld).setCustomSpawn(null, 180.0F);
                                    overworld.setDefaultSpawnPos(SkyblockIslandBuilder.SPAWN_POS, 0.0F);
                                    ctx.getSource().sendSuccess(
                                            () -> Component.translatable("message.entropic_research.skyblock.spawn_reset")
                                                    .withStyle(ChatFormatting.AQUA),
                                            false
                                    );
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(Commands.literal("regenerate")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> {
                                    ServerLevel overworld = ctx.getSource().getServer().overworld();
                                    SkyblockIslandBuilder.buildIsland(overworld);
                                    overworld.setDefaultSpawnPos(SkyblockIslandBuilder.SPAWN_POS, 0.0F);
                                    SkyblockSavedData.get(overworld).setIslandGenerated(true);
                                    ctx.getSource().sendSuccess(
                                            () -> Component.translatable("message.entropic_research.skyblock.regenerated")
                                                    .withStyle(ChatFormatting.GOLD),
                                            true
                                    );
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("info").executes(ctx -> {
                            ctx.getSource().sendSuccess(
                                    () -> Component.translatable("message.entropic_research.skyblock.custom_nbt_info")
                                            .withStyle(ChatFormatting.AQUA),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        }))
        );
    }

    private static void ensureIslandExists(ServerLevel overworld) {
        SkyblockSavedData data = SkyblockSavedData.get(overworld);
        if (!data.isIslandGenerated()) {
            SkyblockIslandBuilder.buildIsland(overworld);
            overworld.setDefaultSpawnPos(SkyblockIslandBuilder.SPAWN_POS, 0.0F);
            data.setIslandGenerated(true);
        }
    }

    private static void teleportToIsland(ServerLevel overworld, ServerPlayer player) {
        SkyblockSavedData data = SkyblockSavedData.get(overworld);
        BlockPos sp = data.getSpawnPos();
        player.setDeltaMovement(0.0, 0.0, 0.0);
        player.fallDistance = 0.0F;
        player.teleportTo(overworld, sp.getX() + 0.5, sp.getY() + 0.15, sp.getZ() + 0.5, data.getSpawnYaw(), 0.0F);
        player.fallDistance = 0.0F;
    }
}
