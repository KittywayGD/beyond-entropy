package com.beyondentropy.entropicresearch.compat.ae2;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.Future;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Pont optionnel sans dépendance de compilation vers Applied Energistics 2 (19.2.x)
 * pour le Constructeur de multiblocks :
 * - Liaison à n'importe quel hôte de nœud AE2 (Controller, Câble, Wireless Access Point, Drive, Interface…)
 * - Extraction / réinsertion directe dans le stockage ME ({@code MEStorage})
 * - Calcul et soumission asynchrone séquentielle des autocrafts ({@code ICraftingService})
 *   avec détection des crafts déjà en cours pour éviter tout doublon.
 */
@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class AE2BuilderBridge {
    private static final int CALC_TIMEOUT_TICKS = 100;

    private static volatile boolean initialized;
    private static volatile boolean failed;

    private static Method mGetNodeHost;
    private static Method mHostGetGridNode;
    private static Method mNodeIsActive;
    private static Method mNodeGetGrid;
    private static Method mGridGetStorage;
    private static Method mGridGetCrafting;
    private static Method mStorageGetInventory;
    private static Method mMeExtract;
    private static Method mMeInsert;
    private static Method mActionSourceOfPlayer;
    private static Method mAeItemKeyOf;
    private static Method mCraftingIsCraftable;
    private static Method mCraftingGetRequestedAmount;
    private static Method mCraftingBeginCalc;
    private static Method mCraftingSubmitJob;
    private static Method mPlanSimulation;
    private static Method mPlanFinalOutput;
    private static Method mGenericStackAmount;
    private static Method mSubmitSuccessful;
    private static Method mSubmitErrorCode;

    private static Class<?> cSimRequester;
    private static Object eActionModulate;
    private static Object eStrategyCraftLess;

    private static final List<PendingCraftBatch> PENDING_BATCHES = new ArrayList<>();

    private AE2BuilderBridge() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded("ae2");
    }

    public static boolean isAE2GridHost(Level level, BlockPos pos) {
        if (!isLoaded() || !ensureReflection()) {
            return false;
        }
        try {
            Object host = mGetNodeHost.invoke(null, level, pos);
            if (host == null) {
                return false;
            }
            return findAnyNode(host) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    public record GridHandle(
            ServerLevel gridLevel,
            BlockPos nodePos,
            Object node,
            Object grid,
            Object meStorage,
            Object craftingService,
            Object actionSource
    ) {
        public boolean isStillActive() {
            try {
                return gridLevel.isLoaded(nodePos) && Boolean.TRUE.equals(mNodeIsActive.invoke(node));
            } catch (Throwable t) {
                return false;
            }
        }
    }

    public static @Nullable GridHandle resolveGrid(
            MinecraftServer server,
            ResourceKey<Level> dimension,
            BlockPos pos,
            Player player
    ) {
        if (!isLoaded() || !ensureReflection()) {
            return null;
        }
        ServerLevel targetLevel = server.getLevel(dimension);
        if (targetLevel == null || !targetLevel.isLoaded(pos)) {
            return null;
        }
        try {
            Object host = mGetNodeHost.invoke(null, targetLevel, pos);
            if (host == null) {
                return null;
            }
            Object node = findAnyNode(host);
            if (node == null || !Boolean.TRUE.equals(mNodeIsActive.invoke(node))) {
                return null;
            }
            Object grid = mNodeGetGrid.invoke(node);
            if (grid == null) {
                return null;
            }
            Object storageService = mGridGetStorage.invoke(grid);
            Object craftingService = mGridGetCrafting.invoke(grid);
            if (storageService == null || craftingService == null) {
                return null;
            }
            Object meStorage = mStorageGetInventory.invoke(storageService);
            Object actionSource = mActionSourceOfPlayer.invoke(null, player);
            if (meStorage == null || actionSource == null) {
                return null;
            }
            return new GridHandle(targetLevel, pos, node, grid, meStorage, craftingService, actionSource);
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[AE2BuilderBridge] Failed to resolve grid at {} {}", dimension.location(), pos, t);
            return null;
        }
    }

    public static long extractItem(GridHandle handle, Item item, long amount) {
        if (handle == null || amount <= 0 || !ensureReflection()) {
            return 0L;
        }
        try {
            Object key = mAeItemKeyOf.invoke(null, (ItemLike) item);
            if (key == null) {
                return 0L;
            }
            Object extracted = mMeExtract.invoke(handle.meStorage(), key, amount, eActionModulate, handle.actionSource());
            return extracted instanceof Long l ? l : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    public static long insertItem(GridHandle handle, Item item, long amount) {
        if (handle == null || amount <= 0 || !ensureReflection()) {
            return 0L;
        }
        try {
            Object key = mAeItemKeyOf.invoke(null, (ItemLike) item);
            if (key == null) {
                return 0L;
            }
            Object inserted = mMeInsert.invoke(handle.meStorage(), key, amount, eActionModulate, handle.actionSource());
            return inserted instanceof Long l ? l : 0L;
        } catch (Throwable t) {
            return 0L;
        }
    }

    /**
     * Lance de manière asynchrone et séquentielle le calcul + soumission des autocrafts AE2
     * pour tous les blocs manquants disposant d'un pattern dans le réseau lié.
     */
    public static void queueAutocrafts(
            ServerPlayer player,
            GridHandle handle,
            Map<Block, Integer> missingBlocks
    ) {
        if (handle == null || missingBlocks.isEmpty() || !ensureReflection()) {
            return;
        }

        Queue<CraftEntry> toCalculate = new ArrayDeque<>();
        Map<Block, Long> alreadyInProgress = new LinkedHashMap<>();
        Map<Block, Integer> noPattern = new LinkedHashMap<>();

        for (Map.Entry<Block, Integer> entry : missingBlocks.entrySet()) {
            Block block = entry.getKey();
            int needed = entry.getValue();
            if (needed <= 0) {
                continue;
            }
            try {
                Object key = mAeItemKeyOf.invoke(null, (ItemLike) block.asItem());
                if (key == null) {
                    continue;
                }
                boolean craftable = Boolean.TRUE.equals(mCraftingIsCraftable.invoke(handle.craftingService(), key));
                if (!craftable) {
                    noPattern.put(block, needed);
                    continue;
                }
                long alreadyReq = (Long) mCraftingGetRequestedAmount.invoke(handle.craftingService(), key);
                long delta = needed - alreadyReq;
                if (delta <= 0) {
                    alreadyInProgress.put(block, alreadyReq);
                } else {
                    toCalculate.add(new CraftEntry(block, key, delta));
                }
            } catch (Throwable t) {
                EntropicResearch.LOGGER.debug("[AE2BuilderBridge] Pattern check failed for {}", block, t);
            }
        }

        if (toCalculate.isEmpty()) {
            if (!alreadyInProgress.isEmpty()) {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_ae2_already_crafting",
                                formatLongMap(alreadyInProgress)).withStyle(ChatFormatting.AQUA),
                        false
                );
            }
            if (!noPattern.isEmpty()) {
                player.displayClientMessage(
                        Component.translatable("message.entropic_research.builder_ae2_no_pattern",
                                formatIntMap(noPattern)).withStyle(ChatFormatting.GRAY),
                        false
                );
            }
            return;
        }

        // Remplace un éventuel batch précédent encore en attente pour le même joueur
        PENDING_BATCHES.removeIf(b -> b.playerId.equals(player.getUUID()));
        PendingCraftBatch batch = new PendingCraftBatch(
                player.getUUID(),
                handle,
                toCalculate,
                alreadyInProgress,
                noPattern
        );
        batch.startNext();
        PENDING_BATCHES.add(batch);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING_BATCHES.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        Iterator<PendingCraftBatch> it = PENDING_BATCHES.iterator();
        while (it.hasNext()) {
            PendingCraftBatch batch = it.next();
            if (batch.tick(server)) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        for (PendingCraftBatch batch : PENDING_BATCHES) {
            if (batch.activeFuture != null) {
                batch.activeFuture.cancel(true);
            }
        }
        PENDING_BATCHES.clear();
    }

    private static @Nullable Object findAnyNode(Object host) throws Throwable {
        Object node = mHostGetGridNode.invoke(host, new Object[]{null});
        if (node != null) {
            return node;
        }
        for (Direction dir : Direction.values()) {
            node = mHostGetGridNode.invoke(host, dir);
            if (node != null) {
                return node;
            }
        }
        return null;
    }

    private static Object createSimRequester(GridHandle handle) {
        return Proxy.newProxyInstance(
                cSimRequester.getClassLoader(),
                new Class<?>[]{cSimRequester},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("getActionSource".equals(name)) {
                        return handle.actionSource();
                    }
                    if ("getGridNode".equals(name)) {
                        return handle.node();
                    }
                    return null;
                }
        );
    }

    private static boolean ensureReflection() {
        if (failed) {
            return false;
        }
        if (initialized) {
            return true;
        }
        synchronized (AE2BuilderBridge.class) {
            if (failed) {
                return false;
            }
            if (initialized) {
                return true;
            }
            try {
                Class<?> cGridHelper = Class.forName("appeng.api.networking.GridHelper");
                Class<?> cHost = Class.forName("appeng.api.networking.IInWorldGridNodeHost");
                Class<?> cNode = Class.forName("appeng.api.networking.IGridNode");
                Class<?> cGrid = Class.forName("appeng.api.networking.IGrid");
                Class<?> cStorageSvc = Class.forName("appeng.api.networking.storage.IStorageService");
                Class<?> cMeStorage = Class.forName("appeng.api.storage.MEStorage");
                Class<?> cActionSource = Class.forName("appeng.api.networking.security.IActionSource");
                Class<?> cActionable = Class.forName("appeng.api.config.Actionable");
                Class<?> cAeKey = Class.forName("appeng.api.stacks.AEKey");
                Class<?> cAeItemKey = Class.forName("appeng.api.stacks.AEItemKey");
                Class<?> cCraftingSvc = Class.forName("appeng.api.networking.crafting.ICraftingService");
                Class<?> cSimReq = Class.forName("appeng.api.networking.crafting.ICraftingSimulationRequester");
                Class<?> cCalcStrat = Class.forName("appeng.api.networking.crafting.CalculationStrategy");
                Class<?> cPlan = Class.forName("appeng.api.networking.crafting.ICraftingPlan");
                Class<?> cRequester = Class.forName("appeng.api.networking.crafting.ICraftingRequester");
                Class<?> cCpu = Class.forName("appeng.api.networking.crafting.ICraftingCPU");
                Class<?> cSubmitRes = Class.forName("appeng.api.networking.crafting.ICraftingSubmitResult");
                Class<?> cGenericStack = Class.forName("appeng.api.stacks.GenericStack");

                mGetNodeHost = cGridHelper.getMethod("getNodeHost", Level.class, BlockPos.class);
                mHostGetGridNode = cHost.getMethod("getGridNode", Direction.class);
                mNodeIsActive = cNode.getMethod("isActive");
                mNodeGetGrid = cNode.getMethod("getGrid");
                mGridGetStorage = cGrid.getMethod("getStorageService");
                mGridGetCrafting = cGrid.getMethod("getCraftingService");
                mStorageGetInventory = cStorageSvc.getMethod("getInventory");
                mMeExtract = cMeStorage.getMethod("extract", cAeKey, long.class, cActionable, cActionSource);
                mMeInsert = cMeStorage.getMethod("insert", cAeKey, long.class, cActionable, cActionSource);
                mActionSourceOfPlayer = cActionSource.getMethod("ofPlayer", Player.class);
                mAeItemKeyOf = cAeItemKey.getMethod("of", ItemLike.class);
                mCraftingIsCraftable = cCraftingSvc.getMethod("isCraftable", cAeKey);
                mCraftingGetRequestedAmount = cCraftingSvc.getMethod("getRequestedAmount", cAeKey);
                mCraftingBeginCalc = cCraftingSvc.getMethod(
                        "beginCraftingCalculation", Level.class, cSimReq, cAeKey, long.class, cCalcStrat);
                mCraftingSubmitJob = cCraftingSvc.getMethod(
                        "submitJob", cPlan, cRequester, cCpu, boolean.class, cActionSource);
                mPlanSimulation = cPlan.getMethod("simulation");
                mPlanFinalOutput = cPlan.getMethod("finalOutput");
                mGenericStackAmount = cGenericStack.getMethod("amount");
                mSubmitSuccessful = cSubmitRes.getMethod("successful");
                mSubmitErrorCode = cSubmitRes.getMethod("errorCode");

                cSimRequester = cSimReq;
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object modEnum = Enum.valueOf((Class<? extends Enum>) cActionable, "MODULATE");
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object stratEnum = Enum.valueOf((Class<? extends Enum>) cCalcStrat, "CRAFT_LESS");
                eActionModulate = modEnum;
                eStrategyCraftLess = stratEnum;

                initialized = true;
                return true;
            } catch (Throwable t) {
                failed = true;
                EntropicResearch.LOGGER.error("[AE2BuilderBridge] Unable to initialize AE2 reflection handles", t);
                return false;
            }
        }
    }

    private record CraftEntry(Block block, Object aeKey, long amount) {}

    private static final class PendingCraftBatch {
        final UUID playerId;
        final GridHandle handle;
        final Queue<CraftEntry> remaining;
        final Map<Block, Long> alreadyInProgress;
        final Map<Block, Integer> noPattern;
        final Map<Block, Long> started = new LinkedHashMap<>();
        final Map<Block, String> failedItems = new LinkedHashMap<>();

        @Nullable CraftEntry activeEntry;
        @Nullable Future<?> activeFuture;
        int waitTicks;

        PendingCraftBatch(
                UUID playerId,
                GridHandle handle,
                Queue<CraftEntry> remaining,
                Map<Block, Long> alreadyInProgress,
                Map<Block, Integer> noPattern
        ) {
            this.playerId = playerId;
            this.handle = handle;
            this.remaining = remaining;
            this.alreadyInProgress = alreadyInProgress;
            this.noPattern = noPattern;
        }

        void startNext() {
            activeEntry = null;
            activeFuture = null;
            waitTicks = 0;

            while (!remaining.isEmpty()) {
                CraftEntry next = remaining.poll();
                if (!handle.isStillActive()) {
                    failedItems.put(next.block(), "OFFLINE");
                    continue;
                }
                try {
                    Object simReq = createSimRequester(handle);
                    Future<?> future = (Future<?>) mCraftingBeginCalc.invoke(
                            handle.craftingService(),
                            handle.gridLevel(),
                            simReq,
                            next.aeKey(),
                            next.amount(),
                            eStrategyCraftLess
                    );
                    if (future != null) {
                        activeEntry = next;
                        activeFuture = future;
                        return;
                    }
                    failedItems.put(next.block(), "CALC_FAILED");
                } catch (Throwable t) {
                    failedItems.put(next.block(), "ERROR");
                    EntropicResearch.LOGGER.debug("[AE2BuilderBridge] beginCraftingCalculation error", t);
                }
            }
        }

        /** @return {@code true} lorsque tout le lot est terminé et notifié au joueur. */
        boolean tick(MinecraftServer server) {
            if (activeFuture != null && activeEntry != null) {
                waitTicks++;
                if (!activeFuture.isDone()) {
                    if (waitTicks < CALC_TIMEOUT_TICKS) {
                        return false;
                    }
                    activeFuture.cancel(true);
                    failedItems.put(activeEntry.block(), "TIMEOUT");
                    startNext();
                    return activeFuture == null && finishAndReport(server);
                }

                // Plan prêt -> soumission sur le thread serveur
                try {
                    Object plan = activeFuture.get();
                    if (plan == null || Boolean.TRUE.equals(mPlanSimulation.invoke(plan))) {
                        failedItems.put(activeEntry.block(), "MISSING_INGREDIENT");
                    } else {
                        Object outStack = mPlanFinalOutput.invoke(plan);
                        long outAmt = outStack != null ? (Long) mGenericStackAmount.invoke(outStack) : 0L;
                        if (outAmt <= 0L) {
                            failedItems.put(activeEntry.block(), "MISSING_INGREDIENT");
                        } else if (!handle.isStillActive()) {
                            failedItems.put(activeEntry.block(), "OFFLINE");
                        } else {
                            Object res = mCraftingSubmitJob.invoke(
                                    handle.craftingService(),
                                    plan,
                                    null,
                                    null,
                                    Boolean.TRUE,
                                    handle.actionSource()
                            );
                            if (res != null && Boolean.TRUE.equals(mSubmitSuccessful.invoke(res))) {
                                started.merge(activeEntry.block(), outAmt, Long::sum);
                            } else {
                                Object code = res != null ? mSubmitErrorCode.invoke(res) : null;
                                failedItems.put(activeEntry.block(), code != null ? code.toString() : "NO_CPU");
                            }
                        }
                    }
                } catch (Throwable t) {
                    failedItems.put(activeEntry.block(), "ERROR");
                    EntropicResearch.LOGGER.debug("[AE2BuilderBridge] submitJob failed", t);
                }

                startNext();
                if (activeFuture != null) {
                    return false;
                }
            }

            return finishAndReport(server);
        }

        private boolean finishAndReport(MinecraftServer server) {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player != null) {
                if (!started.isEmpty()) {
                    player.level().playSound(null, player.blockPosition(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 1.25F);
                    player.displayClientMessage(
                            Component.translatable("message.entropic_research.builder_ae2_craft_started",
                                    formatLongMap(started)).withStyle(ChatFormatting.GREEN),
                            false
                    );
                }
                if (!alreadyInProgress.isEmpty()) {
                    player.displayClientMessage(
                            Component.translatable("message.entropic_research.builder_ae2_already_crafting",
                                    formatLongMap(alreadyInProgress)).withStyle(ChatFormatting.AQUA),
                            false
                    );
                }
                if (!failedItems.isEmpty()) {
                    player.displayClientMessage(
                            Component.translatable("message.entropic_research.builder_ae2_craft_failed",
                                    formatFailedMap(failedItems)).withStyle(ChatFormatting.GOLD),
                            false
                    );
                }
                if (!noPattern.isEmpty()) {
                    player.displayClientMessage(
                            Component.translatable("message.entropic_research.builder_ae2_no_pattern",
                                    formatIntMap(noPattern)).withStyle(ChatFormatting.GRAY),
                            false
                    );
                }
            }
            return true;
        }
    }

    private static Component formatLongMap(Map<Block, Long> map) {
        MutableComponent out = Component.empty();
        int shown = 0;
        for (Map.Entry<Block, Long> e : map.entrySet()) {
            if (shown > 0) out.append(Component.literal(", "));
            out.append(Component.literal(e.getValue() + "x "))
                    .append(Component.translatable(e.getKey().getDescriptionId()));
            if (++shown >= 5) {
                int rest = map.size() - shown;
                if (rest > 0) out.append(Component.literal(" (+" + rest + ")"));
                break;
            }
        }
        return out;
    }

    private static Component formatIntMap(Map<Block, Integer> map) {
        MutableComponent out = Component.empty();
        int shown = 0;
        for (Map.Entry<Block, Integer> e : map.entrySet()) {
            if (shown > 0) out.append(Component.literal(", "));
            out.append(Component.literal(e.getValue() + "x "))
                    .append(Component.translatable(e.getKey().getDescriptionId()));
            if (++shown >= 5) {
                int rest = map.size() - shown;
                if (rest > 0) out.append(Component.literal(" (+" + rest + ")"));
                break;
            }
        }
        return out;
    }

    private static Component formatFailedMap(Map<Block, String> map) {
        MutableComponent out = Component.empty();
        int shown = 0;
        for (Map.Entry<Block, String> e : map.entrySet()) {
            if (shown > 0) out.append(Component.literal(", "));
            String reasonKey = switch (e.getValue()) {
                case "NO_CPU_FOUND", "NO_SUITABLE_CPU_FOUND", "CPU_BUSY", "CPU_TOO_SMALL", "CPU_OFFLINE", "NO_CPU" ->
                        "message.entropic_research.builder_ae2_reason_cpu";
                case "MISSING_INGREDIENT", "INCOMPLETE_PLAN" ->
                        "message.entropic_research.builder_ae2_reason_ingredients";
                default -> "message.entropic_research.builder_ae2_reason_offline";
            };
            out.append(Component.translatable(e.getKey().getDescriptionId()))
                    .append(Component.literal(" ("))
                    .append(Component.translatable(reasonKey))
                    .append(Component.literal(")"));
            if (++shown >= 4) {
                int rest = map.size() - shown;
                if (rest > 0) out.append(Component.literal(" (+" + rest + ")"));
                break;
            }
        }
        return out;
    }
}
