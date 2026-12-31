package com.beyondentropy.entropicresearch.compat.ae2;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.jetbrains.annotations.Nullable;

/**
 * BlockEntity for {@link MECraftingTreeAnalyzerBlock}.
 * Polls adjacent AE2 grid nodes via reflection (zero compile-time AE2 dependency), keeps the block's
 * {@code LIT} state updated, and tracks active analyzers per AE2 {@code IGrid}.
 */
@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class MECraftingTreeAnalyzerBlockEntity extends BlockEntity {
    private static final int POLL_INTERVAL_TICKS = 20;

    private static final Set<MECraftingTreeAnalyzerBlockEntity> LOADED_ANALYZERS = ConcurrentHashMap.newKeySet();

    private static volatile boolean reflectionInitialized;
    private static volatile boolean reflectionFailed;
    private static Method mGetNodeHost;
    private static Method mHostGetGridNode;
    private static Method mNodeIsActive;
    private static Method mNodeGetGrid;

    private int tickCounter;
    private volatile @Nullable Object connectedNode;
    private volatile @Nullable Object connectedGrid;

    public MECraftingTreeAnalyzerBlockEntity(BlockPos pos, BlockState state) {
        super(ERBlockEntities.ME_CRAFTING_TREE_ANALYZER.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            LOADED_ANALYZERS.add(this);
        }
    }

    @Override
    public void setRemoved() {
        LOADED_ANALYZERS.remove(this);
        connectedNode = null;
        connectedGrid = null;
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        LOADED_ANALYZERS.remove(this);
        connectedNode = null;
        connectedGrid = null;
        super.onChunkUnloaded();
    }

    public boolean isConnectedToGrid() {
        return connectedGrid != null;
    }

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        if (tickCounter++ % POLL_INTERVAL_TICKS != 0) {
            return;
        }
        refreshConnection(level, pos, state);
    }

    public boolean refreshConnection(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return state.getValue(MECraftingTreeAnalyzerBlock.LIT);
        }

        Object foundNode = null;
        Object foundGrid = null;

        if (isAe2Loaded() && ensureReflection()) {
            for (Direction dir : Direction.values()) {
                BlockPos neighborPos = pos.relative(dir);
                if (!level.isLoaded(neighborPos)) {
                    continue;
                }
                try {
                    Object host = mGetNodeHost.invoke(null, level, neighborPos);
                    if (host == null) {
                        continue;
                    }
                    Object node = findAnyNode(host);
                    if (node == null || !Boolean.TRUE.equals(mNodeIsActive.invoke(node))) {
                        continue;
                    }
                    Object grid = mNodeGetGrid.invoke(node);
                    if (grid != null) {
                        foundNode = node;
                        foundGrid = grid;
                        break;
                    }
                } catch (Throwable t) {
                    EntropicResearch.LOGGER.debug("[MECraftingTreeAnalyzer] Node check failed at {}", neighborPos, t);
                }
            }
        }

        this.connectedNode = foundNode;
        this.connectedGrid = foundGrid;
        boolean active = foundGrid != null;

        if (state.hasProperty(MECraftingTreeAnalyzerBlock.LIT)
                && state.getValue(MECraftingTreeAnalyzerBlock.LIT) != active) {
            level.setBlock(pos, state.setValue(MECraftingTreeAnalyzerBlock.LIT, active), Block.UPDATE_ALL);
        }
        return active;
    }

    /**
     * Returns {@code true} if any loaded, non-removed analyzer in a loaded chunk is currently
     * adjacent to an active AE2 node belonging to {@code grid}.
     */
    public static boolean hasActiveAnalyzerOnGrid(@Nullable Object grid) {
        if (grid == null || !isAe2Loaded() || !ensureReflection()) {
            return false;
        }
        for (MECraftingTreeAnalyzerBlockEntity analyzer : LOADED_ANALYZERS) {
            if (analyzer.isRemoved()) {
                LOADED_ANALYZERS.remove(analyzer);
                continue;
            }
            Level lvl = analyzer.getLevel();
            BlockPos pos = analyzer.getBlockPos();
            if (lvl == null || lvl.isClientSide || !lvl.isLoaded(pos)) {
                continue;
            }
            analyzer.refreshConnection(lvl, pos, analyzer.getBlockState());
            Object activeGrid = analyzer.connectedGrid;
            if (activeGrid != null && (activeGrid == grid || activeGrid.equals(grid))) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        LOADED_ANALYZERS.clear();
    }

    private static boolean isAe2Loaded() {
        return ModList.get().isLoaded("ae2");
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

    private static boolean ensureReflection() {
        if (reflectionFailed) {
            return false;
        }
        if (reflectionInitialized) {
            return true;
        }
        synchronized (MECraftingTreeAnalyzerBlockEntity.class) {
            if (reflectionFailed) {
                return false;
            }
            if (reflectionInitialized) {
                return true;
            }
            try {
                Class<?> cGridHelper = Class.forName("appeng.api.networking.GridHelper");
                Class<?> cHost = Class.forName("appeng.api.networking.IInWorldGridNodeHost");
                Class<?> cNode = Class.forName("appeng.api.networking.IGridNode");

                mGetNodeHost = cGridHelper.getMethod("getNodeHost", Level.class, BlockPos.class);
                mHostGetGridNode = cHost.getMethod("getGridNode", Direction.class);
                mNodeIsActive = cNode.getMethod("isActive");
                mNodeGetGrid = cNode.getMethod("getGrid");

                reflectionInitialized = true;
                return true;
            } catch (Throwable t) {
                reflectionFailed = true;
                EntropicResearch.LOGGER.error("[MECraftingTreeAnalyzer] Unable to initialize AE2 reflection handles", t);
                return false;
            }
        }
    }
}
