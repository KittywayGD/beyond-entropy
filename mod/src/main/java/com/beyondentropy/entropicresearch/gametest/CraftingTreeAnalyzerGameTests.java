package com.beyondentropy.entropicresearch.gametest;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.CraftingTreeNodeData;
import com.beyondentropy.entropicresearch.compat.ae2.MECraftingTreeAnalyzerBlock;
import com.beyondentropy.entropicresearch.compat.ae2.MECraftingTreeAnalyzerBlockEntity;
import com.beyondentropy.entropicresearch.network.CraftingTreeSyncPayload;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * GameTests for ME Crafting Tree Analyzer block placement and {@link CraftingTreeSyncPayload}
 * serialization round-trip.
 */
@GameTestHolder(EntropicResearch.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CraftingTreeAnalyzerGameTests {
    private static final String TEMPLATE = "empty_9x9x9";

    private CraftingTreeAnalyzerGameTests() {}

    @GameTest(template = TEMPLATE)
    public static void analyzerBlockPlacesAndInitializesUnlit(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 4);
        BlockState state = ERBlocks.ME_CRAFTING_TREE_ANALYZER.get().defaultBlockState()
                .setValue(MECraftingTreeAnalyzerBlock.FACING, Direction.SOUTH);
        helper.setBlock(pos, state);

        BlockState placed = helper.getBlockState(pos);
        helper.assertTrue(placed.is(ERBlocks.ME_CRAFTING_TREE_ANALYZER.get()),
                "Expected ME Crafting Tree Analyzer block at " + pos);
        helper.assertTrue(placed.getValue(MECraftingTreeAnalyzerBlock.FACING) == Direction.SOUTH,
                "Expected FACING=SOUTH");
        helper.assertFalse(placed.getValue(MECraftingTreeAnalyzerBlock.LIT),
                "Analyzer should default to LIT=false when not adjacent to an active ME network");

        MECraftingTreeAnalyzerBlockEntity be = helper.getBlockEntity(pos);
        helper.assertTrue(be != null, "Expected MECraftingTreeAnalyzerBlockEntity");
        helper.assertFalse(be.isConnectedToGrid(), "Analyzer should report disconnected without AE2 grid");
        helper.assertFalse(MECraftingTreeAnalyzerBlockEntity.hasActiveAnalyzerOnGrid(new Object()),
                "Unrelated grid should not match an offline analyzer");

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void craftingTreePayloadRoundTripsCleanly(GameTestHelper helper) {
        CraftingTreeNodeData leafItem = new CraftingTreeNodeData(
                ResourceLocation.withDefaultNamespace("iron_ingot"),
                false,
                "Iron Ingot",
                32L,
                20L,
                0L,
                12L,
                List.of(),
                false
        );
        CraftingTreeNodeData leafFluid = new CraftingTreeNodeData(
                ResourceLocation.withDefaultNamespace("water"),
                true,
                "Water",
                4_000L,
                4_000L,
                0L,
                0L,
                List.of(),
                false
        );
        CraftingTreeNodeData mid = new CraftingTreeNodeData(
                EntropicResearch.id("basic_circuit"),
                false,
                "Basic Logic Circuit",
                4L,
                1L,
                3L,
                0L,
                List.of(leafItem, leafFluid),
                true
        );
        CraftingTreeNodeData root = new CraftingTreeNodeData(
                EntropicResearch.id("me_crafting_tree_analyzer"),
                false,
                "ME Crafting Tree Analyzer",
                1L,
                0L,
                1L,
                0L,
                List.of(mid),
                false
        );

        CraftingTreeSyncPayload original = new CraftingTreeSyncPayload(42, true, root);
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(),
                helper.getLevel().registryAccess()
        );
        try {
            CraftingTreeSyncPayload.STREAM_CODEC.encode(buf, original);
            CraftingTreeSyncPayload decoded = CraftingTreeSyncPayload.STREAM_CODEC.decode(buf);

            helper.assertTrue(decoded.equals(original),
                    "Decoded CraftingTreeSyncPayload mismatch: expected " + original + " but got " + decoded);
            helper.assertTrue(decoded.root() != null && decoded.root().countNodes() == 4,
                    "Expected 4 nodes in decoded crafting tree");
            helper.assertTrue(decoded.root().hasMissingInSubtree(),
                    "Expected missing flag propagation in subtree");

            // Also verify empty/no-analyzer payload round-trip
            buf.clear();
            CraftingTreeSyncPayload empty = new CraftingTreeSyncPayload(7, false, null);
            CraftingTreeSyncPayload.STREAM_CODEC.encode(buf, empty);
            CraftingTreeSyncPayload decodedEmpty = CraftingTreeSyncPayload.STREAM_CODEC.decode(buf);
            helper.assertTrue(decodedEmpty.equals(empty),
                    "Decoded empty CraftingTreeSyncPayload mismatch");
        } finally {
            buf.release();
        }

        helper.succeed();
    }
}
