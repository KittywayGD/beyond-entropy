package com.beyondentropy.entropicresearch.gametest;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.CraftingDagSolver;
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

    @GameTest(template = TEMPLATE)
    public static void dagSolverHandlesDiamondCatalystAndEmitterExactly(GameTestHelper helper) {
        // Pure DAG (sans réutilisation de sous-produits entre branches) :
        // 0: Root (pat 0: 2*A + 3*B -> 1*Root)
        // 1: A    (pat 1: 1*Shared + 1*Press[reusable] -> 1*A)
        // 2: B    (pat 2: 2*Shared + 1*LeafB -> 1*B)
        // 3: Shared (pat 3: 4*Raw + 1000*Fluid -> 2*Shared), stock=5
        // 4: Press  (leaf), stock=1
        // 5: LeafB  (leaf), stock=300
        // 6: Raw    (leaf), stock=100000
        // 7: Fluid  (canEmit=true, amountPerByte=1000), stock=0
        long[] stock = {0, 0, 0, 5, 1, 300, 100_000, 0};
        boolean[] canEmit = {false, false, false, false, false, false, false, true};
        int[] apb = {1, 1, 1, 1, 1, 1, 1, 1000};
        int[] prodPat = {0, 1, 2, 3, -1, -1, -1, -1};
        long[] prodOut = {1, 1, 1, 2, 0, 0, 0, 0};

        int[] inStart = {0, 2, 4, 6, 8};
        int[] inNode = {1, 2, 3, 4, 3, 5, 6, 7};
        long[] inUnitAmt = {1, 1, 1, 1, 1, 1, 1, 1000};
        long[] inMult = {2, 3, 1, 1, 2, 1, 4, 1};
        boolean[] inReusable = {false, false, false, true, false, false, false, false};
        int[] inRemNode = {-1, -1, -1, -1, -1, -1, -1, -1};

        int[] bypStart = {0, 0, 0, 0, 0};
        int[] bypNode = {};
        long[] bypAmt = {};

        CraftingDagSolver.DagGraph graph = new CraftingDagSolver.DagGraph(
                8, 4, stock, canEmit, apb, prodPat, prodOut,
                inStart, inNode, inUnitAmt, inMult, inReusable, inRemNode,
                bypStart, bypNode, bypAmt, false
        );

        CraftingDagSolver.SolveResult res = CraftingDagSolver.solve(graph, 100L, false);
        helper.assertTrue(res != null && !res.simulation && res.finalAmount == 100L,
                "Expected exact non-simulation solve for 100x Root");
        helper.assertTrue(res.patternCrafts[0] == 100L && res.patternCrafts[1] == 200L
                        && res.patternCrafts[2] == 300L && res.patternCrafts[3] == 398L,
                "Unexpected pattern craft counts: " + java.util.Arrays.toString(res.patternCrafts));
        helper.assertTrue(res.used[3] == 5L && res.used[4] == 1L && res.used[5] == 300L && res.used[6] == 1592L,
                "Unexpected usedItems (Press must be 1, LeafB 300, Raw 1592): " + java.util.Arrays.toString(res.used));
        helper.assertTrue(res.emitted[7] == 398_000L,
                "Expected 398000 mB emitted fluid, got " + res.emitted[7]);
        helper.assertTrue(res.bytes > 0L, "Bytes must be strictly positive");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void dagSolverDelegatesCrossBranchReturnsAndNonMonotonicByproducts(GameTestHelper helper) {
        // Audit #1 : R -> A + B ; A: X -> Y ; B: Y -> X (deadlock mutuel entre branches sœurs).
        // Doit déléguer à AE2 (null) aussi bien avec stock vide qu'avec 1x X initial.
        CraftingDagSolver.DagGraph mutualEmpty = new CraftingDagSolver.DagGraph(
                5, 3, new long[]{0, 0, 0, 0, 0}, new boolean[5], new int[]{1, 1, 1, 1, 1},
                new int[]{0, 1, 2, -1, -1}, new long[]{1, 1, 1, 0, 0},
                new int[]{0, 2, 3, 4}, new int[]{1, 2, 3, 4},
                new long[]{1, 1, 1, 1}, new long[]{1, 1, 1, 1},
                new boolean[4], new int[]{-1, -1, 4, 3},
                new int[]{0, 0, 0, 0}, new int[0], new long[0], false
        );
        helper.assertTrue(CraftingDagSolver.solve(mutualEmpty, 1L, false) == null,
                "Mutual cross-branch return deadlock (empty stock) must fall back to AE2");

        CraftingDagSolver.DagGraph mutualSeeded = new CraftingDagSolver.DagGraph(
                5, 3, new long[]{0, 0, 0, 1, 0}, new boolean[5], new int[]{1, 1, 1, 1, 1},
                new int[]{0, 1, 2, -1, -1}, new long[]{1, 1, 1, 0, 0},
                new int[]{0, 2, 3, 4}, new int[]{1, 2, 3, 4},
                new long[]{1, 1, 1, 1}, new long[]{1, 1, 1, 1},
                new boolean[4], new int[]{-1, -1, 4, 3},
                new int[]{0, 0, 0, 0}, new int[0], new long[0], false
        );
        helper.assertTrue(CraftingDagSolver.solve(mutualSeeded, 1L, false) == null,
                "Cross-branch return graph (seeded stock) must fall back to AE2");

        // Audit #4 : R -> A + B ; 3 X -> 4 A en rendant 3 B ; stock(X)=6 (non monotone en CRAFT_LESS).
        CraftingDagSolver.DagGraph nonMonoReturn = new CraftingDagSolver.DagGraph(
                4, 2, new long[]{0, 0, 0, 6}, new boolean[4], new int[]{1, 1, 1, 1},
                new int[]{0, 1, -1, -1}, new long[]{1, 4, 0, 0},
                new int[]{0, 2, 3}, new int[]{1, 2, 3},
                new long[]{1, 1, 1}, new long[]{1, 1, 3},
                new boolean[3], new int[]{-1, -1, 2},
                new int[]{0, 0, 0}, new int[0], new long[0], false
        );
        for (int req = 1; req <= 8; req++) {
            helper.assertTrue(CraftingDagSolver.solve(nonMonoReturn, req, true) == null,
                    "Non-monotonic return graph must delegate to AE2 for req=" + req);
        }

        // Même chose pour une sortie secondaire (bypNode) réutilisée entre branches
        CraftingDagSolver.DagGraph reusedByproduct = new CraftingDagSolver.DagGraph(
                4, 2, new long[]{0, 0, 0, 6}, new boolean[4], new int[]{1, 1, 1, 1},
                new int[]{0, 1, -1, -1}, new long[]{1, 4, 0, 0},
                new int[]{0, 2, 3}, new int[]{1, 2, 3},
                new long[]{1, 1, 1}, new long[]{1, 1, 3},
                new boolean[3], new int[]{-1, -1, -1},
                new int[]{0, 0, 1}, new int[]{2}, new long[]{3}, false
        );
        helper.assertTrue(CraftingDagSolver.solve(reusedByproduct, 6L, true) == null,
                "Graph reusing secondary byproduct across branches must delegate to AE2");

        // Vérification exhaustive de monotonie CRAFT_LESS sur un DAG pur à arrondis par lots + catalyseur
        // Root: 2*Mid + 1*Press -> 1*Root ; Mid: 5*Raw -> 3*Mid ; stock(Mid)=1, stock(Press)=1, stock(Raw)=47
        CraftingDagSolver.DagGraph pureDag = new CraftingDagSolver.DagGraph(
                4, 2, new long[]{0, 1, 1, 47}, new boolean[4], new int[]{1, 1, 1, 1},
                new int[]{0, 1, -1, -1}, new long[]{1, 3, 0, 0},
                new int[]{0, 2, 3}, new int[]{1, 2, 3},
                new long[]{1, 1, 1}, new long[]{2, 1, 5},
                new boolean[]{false, true, false}, new int[]{-1, -1, -1},
                new int[]{0, 0, 0}, new int[0], new long[0], false
        );
        long exhaustiveMax = 0L;
        for (long k = 1L; k <= 40L; k++) {
            CraftingDagSolver.SolveResult r = CraftingDagSolver.solve(pureDag, k, false);
            if (r != null && !r.simulation) {
                exhaustiveMax = k;
            }
        }
        CraftingDagSolver.SolveResult craftLess = CraftingDagSolver.solve(pureDag, 40L, true);
        helper.assertTrue(craftLess != null && !craftLess.simulation && craftLess.finalAmount == exhaustiveMax,
                "Pure DAG CRAFT_LESS (" + (craftLess != null ? craftLess.finalAmount : "null")
                        + ") must match exhaustive max (" + exhaustiveMax + ")");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void dagSolverSupportsCraftLessBinarySearchAndMultiPathFallback(GameTestHelper helper) {
        // 0: Root (pat 0: 3*Raw -> 1*Root), stock(Raw)=112 -> max craftable = 37
        long[] stock = {0, 112};
        boolean[] canEmit = {false, false};
        int[] apb = {1, 1};
        int[] prodPat = {0, -1};
        long[] prodOut = {1, 0};
        int[] inStart = {0, 1};
        int[] inNode = {1};
        long[] inUnitAmt = {1};
        long[] inMult = {3};
        boolean[] inReusable = {false};
        int[] inRemNode = {-1};
        int[] bypStart = {0, 0};
        int[] bypNode = {};
        long[] bypAmt = {};

        CraftingDagSolver.DagGraph uniqueGraph = new CraftingDagSolver.DagGraph(
                2, 1, stock, canEmit, apb, prodPat, prodOut,
                inStart, inNode, inUnitAmt, inMult, inReusable, inRemNode,
                bypStart, bypNode, bypAmt, false
        );

        // CRAFT_LESS -> doit trouver exactement 37 crafts (111 Raw utilisés)
        CraftingDagSolver.SolveResult less = CraftingDagSolver.solve(uniqueGraph, 1_000L, true);
        helper.assertTrue(less != null && !less.simulation && less.finalAmount == 37L && less.used[1] == 111L,
                "CRAFT_LESS expected 37 crafts using 111 Raw");

        // REPORT_MISSING_ITEMS -> simulation=true, 3000 - 112 = 2888 Raw manquants
        CraftingDagSolver.SolveResult sim = CraftingDagSolver.solve(uniqueGraph, 1_000L, false);
        helper.assertTrue(sim != null && sim.simulation && sim.finalAmount == 1_000L && sim.missing[1] == 2888L,
                "REPORT_MISSING_ITEMS expected 2888 missing Raw");

        // Si hasMultiplePaths=true et stock insuffisant -> doit retourner null (fallback AE2 pour chemins alternatifs)
        CraftingDagSolver.DagGraph multiGraph = new CraftingDagSolver.DagGraph(
                2, 1, stock, canEmit, apb, prodPat, prodOut,
                inStart, inNode, inUnitAmt, inMult, inReusable, inRemNode,
                bypStart, bypNode, bypAmt, true
        );
        helper.assertTrue(CraftingDagSolver.solve(multiGraph, 1_000L, false) == null,
                "Multi-path graph with missing primary ingredients must fall back to vanilla AE2");
        // Mais si le stock est suffisant, le fast-path résout immédiatement même avec hasMultiplePaths=true !
        CraftingDagSolver.SolveResult multiOk = CraftingDagSolver.solve(multiGraph, 30L, false);
        helper.assertTrue(multiOk != null && !multiOk.simulation && multiOk.finalAmount == 30L && multiOk.used[1] == 90L,
                "Multi-path graph with sufficient stock must solve via fast-path");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void dagSolverRejectsDemandCyclesAndByproductDeadlocks(GameTestHelper helper) {
        // 1) Cycle de demande pur : 0 -> 1 -> 0
        CraftingDagSolver.DagGraph demandCycle = new CraftingDagSolver.DagGraph(
                2, 2,
                new long[]{0, 0}, new boolean[]{false, false}, new int[]{1, 1},
                new int[]{0, 1}, new long[]{1, 1},
                new int[]{0, 1, 2}, new int[]{1, 0}, new long[]{1, 1}, new long[]{1, 1},
                new boolean[]{false, false}, new int[]{-1, -1},
                new int[]{0, 0, 0}, new int[]{}, new long[]{}, false
        );
        helper.assertTrue(CraftingDagSolver.solve(demandCycle, 10L, false) == null,
                "Demand cycle must return null for safe AE2 fallback");

        // 2) Deadlock de sous-produit : 0 dépend de 1, 1 dépend de 2, et 0 émet 2 en sous-produit !
        CraftingDagSolver.DagGraph bypDeadlock = new CraftingDagSolver.DagGraph(
                3, 2,
                new long[]{0, 0, 0}, new boolean[]{false, false, false}, new int[]{1, 1, 1},
                new int[]{0, 1, -1}, new long[]{1, 1, 0},
                new int[]{0, 1, 2}, new int[]{1, 2}, new long[]{1, 1}, new long[]{1, 1},
                new boolean[]{false, false}, new int[]{-1, -1},
                new int[]{0, 1, 1}, new int[]{2}, new long[]{1}, false
        );
        helper.assertTrue(CraftingDagSolver.solve(bypDeadlock, 10L, false) == null,
                "Byproduct dependency deadlock must return null for safe AE2 fallback");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void dagSolverSolvesDeepExponentialDiamondInSubMillisecond(GameTestHelper helper) {
        // 22 couches en diamant : couche i utilise 1x(i+1) + 1x(i+1) via deux nœuds intermédiaires -> 2^22 = 4 194 304 chemins d'arbre !
        // Sur 1000x Root, la feuille finale vaut exactement 1000 * 2^22 = 4 194 304 000 items.
        int depth = 22;
        int n = depth + 1;
        long[] stock = new long[n];
        stock[depth] = 10_000_000_000L;
        boolean[] canEmit = new boolean[n];
        int[] apb = new int[n];
        java.util.Arrays.fill(apb, 1);
        int[] prodPat = new int[n];
        long[] prodOut = new long[n];
        int[] inStart = new int[depth + 1];
        int[] inNode = new int[depth * 2];
        long[] inUnit = new long[depth * 2];
        long[] inMult = new long[depth * 2];
        boolean[] inReus = new boolean[depth * 2];
        int[] inRem = new int[depth * 2];
        int[] bypStart = new int[depth + 1];

        for (int i = 0; i < depth; i++) {
            prodPat[i] = i;
            prodOut[i] = 1L;
            inStart[i] = i * 2;
            inNode[i * 2] = i + 1;
            inNode[i * 2 + 1] = i + 1;
            inUnit[i * 2] = 1L;
            inUnit[i * 2 + 1] = 1L;
            inMult[i * 2] = 1L;
            inMult[i * 2 + 1] = 1L;
            inRem[i * 2] = -1;
            inRem[i * 2 + 1] = -1;
        }
        prodPat[depth] = -1;
        inStart[depth] = depth * 2;

        CraftingDagSolver.DagGraph diamond = new CraftingDagSolver.DagGraph(
                n, depth, stock, canEmit, apb, prodPat, prodOut,
                inStart, inNode, inUnit, inMult, inReus, inRem,
                bypStart, new int[]{}, new long[]{}, false
        );

        long t0 = System.nanoTime();
        CraftingDagSolver.SolveResult res = CraftingDagSolver.solve(diamond, 1_000L, false);
        long elapsedMs = (System.nanoTime() - t0) / 1_000_000L;

        long expectedLeaf = 1_000L * (1L << depth);
        helper.assertTrue(res != null && !res.simulation && res.used[depth] == expectedLeaf,
                "Expected exact leaf usage " + expectedLeaf + ", got " + (res != null ? res.used[depth] : "null"));
        helper.assertTrue(elapsedMs < 50L,
                "22-layer diamond DAG solve must be instantaneous (<50ms), took " + elapsedMs + " ms");
        helper.succeed();
    }
}
