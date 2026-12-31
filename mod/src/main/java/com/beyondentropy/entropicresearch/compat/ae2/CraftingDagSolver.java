package com.beyondentropy.entropicresearch.compat.ae2;

import java.util.Arrays;
import org.jetbrains.annotations.Nullable;

/**
 * Solveur mathématique exact en $O(|V| + |E|)$ pour la planification d'autocrafting AE2 sur DAG.
 *
 * <p>Contrairement à la simulation récursive par arbre d'AE2 ({@code CraftingTreeNode}/{@code CraftingTreeProcess})
 * qui explose sur les graphes en diamant ($O(b^d)$) ou boucle 1 par 1 sur les patterns multi-chemins et les
 * catalyseurs réutilisables ($O(N)$), ce solveur travaille exclusivement sur des tableaux primitifs plats :
 * <ol>
 *   <li>Vérifie l'acyclicité stricte du graphe de demande (algorithme de Kahn).</li>
 *   <li>Vérifie l'absence d'interblocage d'exécution pour tous les sous-produits / conteneurs retournés
 *       (aucun producteur de sous-produit {@code v} ne doit dépendre en demande du sous-produit {@code b}).</li>
 *   <li>Calcule un ordre topologique combiné garantissant que tous les consommateurs ET tous les producteurs
 *       de sous-produits d'un item {@code k} sont résolus avant {@code k}.</li>
 *   <li>Propage la demande agrégée en une seule passe linéaire, indépendante de la quantité demandée {@code N}
 *       et du nombre de bytes.</li>
 * </ol>
 */
public final class CraftingDagSolver {
    private CraftingDagSolver() {}

    /**
     * Représentation compacte CSR (Compressed Sparse Row) du DAG de recettes atteignable depuis le nœud 0 (racine).
     */
    public static final class DagGraph {
        public final int nodeCount;
        public final int patternCount;

        // Par nœud [0..nodeCount-1] (nœud 0 = item racine demandé ; initialStock[0] doit être 0)
        public final long[] initialStock;
        public final boolean[] canEmit;
        public final int[] amountPerByte;
        public final int[] producerPattern; // -1 si feuille ou canEmit
        public final long[] producerOutAmt; // > 0 si producerPattern[v] >= 0

        // Entrées par pattern [0..patternCount-1] en CSR
        public final int[] inStart; // longueur patternCount + 1
        public final int[] inNode;
        public final long[] inUnitAmt;
        public final long[] inMult;
        public final boolean[] inReusableSameKey; // true ssi remainingKey.equals(inputKey)
        public final int[] inRemNode;             // -1 si aucun ou sameKey, sinon nœud de remainingKey

        // Sous-produits (sorties secondaires) présents dans le DAG, par pattern en CSR
        public final int[] bypStart; // longueur patternCount + 1
        public final int[] bypNode;
        public final long[] bypAmt;

        public final boolean hasMultiplePaths;

        public DagGraph(
                int nodeCount,
                int patternCount,
                long[] initialStock,
                boolean[] canEmit,
                int[] amountPerByte,
                int[] producerPattern,
                long[] producerOutAmt,
                int[] inStart,
                int[] inNode,
                long[] inUnitAmt,
                long[] inMult,
                boolean[] inReusableSameKey,
                int[] inRemNode,
                int[] bypStart,
                int[] bypNode,
                long[] bypAmt,
                boolean hasMultiplePaths
        ) {
            this.nodeCount = nodeCount;
            this.patternCount = patternCount;
            this.initialStock = initialStock;
            this.canEmit = canEmit;
            this.amountPerByte = amountPerByte;
            this.producerPattern = producerPattern;
            this.producerOutAmt = producerOutAmt;
            this.inStart = inStart;
            this.inNode = inNode;
            this.inUnitAmt = inUnitAmt;
            this.inMult = inMult;
            this.inReusableSameKey = inReusableSameKey;
            this.inRemNode = inRemNode;
            this.bypStart = bypStart;
            this.bypNode = bypNode;
            this.bypAmt = bypAmt;
            this.hasMultiplePaths = hasMultiplePaths;
        }
    }

    public static final class SolveResult {
        public final long finalAmount;
        public final long bytes;
        public final boolean simulation;
        public final long[] used;          // par nœud
        public final long[] emitted;       // par nœud
        public final long[] missing;       // par nœud (tous à 0 si !simulation)
        public final long[] patternCrafts; // par pattern

        SolveResult(
                long finalAmount,
                long bytes,
                boolean simulation,
                long[] used,
                long[] emitted,
                long[] missing,
                long[] patternCrafts
        ) {
            this.finalAmount = finalAmount;
            this.bytes = bytes;
            this.simulation = simulation;
            this.used = used;
            this.emitted = emitted;
            this.missing = missing;
            this.patternCrafts = patternCrafts;
        }
    }

    /**
     * Tente de résoudre le DAG pour {@code requestedAmount} selon la stratégie AE2 ({@code craftLess}).
     *
     * @return un {@link SolveResult} exact, ou {@code null} si le graphe contient un cycle, un interblocage
     *         de sous-produit, un dépassement arithmétique, ou des ingrédients manquants avec chemins alternatifs
     *         (auquel cas l'appelant doit basculer sans risque sur le solveur AE2 vanilla).
     */
    @Nullable
    public static SolveResult solve(DagGraph graph, long requestedAmount, boolean craftLess) {
        if (graph.nodeCount <= 0 || requestedAmount <= 0L) {
            return null;
        }
        int[] topoOrder = computeSafeTopologicalOrder(graph);
        if (topoOrder == null) {
            return null;
        }

        ScratchBuffers scratch = new ScratchBuffers(graph.nodeCount, graph.patternCount);

        // 1. Tentative exacte pour requestedAmount (sans simulation)
        SolveOutcome full = evaluate(graph, topoOrder, scratch, requestedAmount, false);
        if (full == SolveOutcome.OVERFLOW) {
            return null;
        }
        if (full == SolveOutcome.SUCCESS) {
            return scratch.snapshot(requestedAmount, false);
        }

        // Il manque des ingrédients sur les patterns prioritaires :
        // s'il existe des patterns alternatifs (hasMultiplePaths), laisser AE2 vanilla explorer les replis !
        if (graph.hasMultiplePaths) {
            return null;
        }

        // 2. Stratégie CRAFT_LESS : recherche binaire exacte en O(log(N) * (|V| + |E|)) sur tableaux primitifs
        if (craftLess && requestedAmount > 1L) {
            long bestAmount = 0L;
            long step = Long.highestOneBit(requestedAmount);
            while (step > 0L) {
                long candidate = bestAmount + step;
                if (candidate < requestedAmount) {
                    SolveOutcome out = evaluate(graph, topoOrder, scratch, candidate, false);
                    if (out == SolveOutcome.OVERFLOW) {
                        return null;
                    }
                    if (out == SolveOutcome.SUCCESS) {
                        bestAmount = candidate;
                    }
                }
                step >>>= 1;
            }
            if (bestAmount > 0L) {
                SolveOutcome exact = evaluate(graph, topoOrder, scratch, bestAmount, false);
                if (exact == SolveOutcome.SUCCESS) {
                    return scratch.snapshot(bestAmount, false);
                }
                return null;
            }
        }

        // 3. Rapport exact des items manquants (mode simulation = true, identique à AE2 REPORT_MISSING_ITEMS)
        SolveOutcome sim = evaluate(graph, topoOrder, scratch, requestedAmount, true);
        if (sim != SolveOutcome.SUCCESS) {
            return null;
        }
        return scratch.snapshot(requestedAmount, true);
    }

    private enum SolveOutcome {
        SUCCESS,
        MISSING_ITEMS,
        OVERFLOW
    }

    /**
     * Valide l'acyclicité du graphe de demande, vérifie l'absence de deadlock sur tous les sous-produits /
     * conteneurs retournés, puis retourne un ordre topologique combiné (consommateurs et producteurs de
     * sous-produits toujours évalués avant le nœud cible).
     */
    @Nullable
    static int[] computeSafeTopologicalOrder(DagGraph g) {
        int n = g.nodeCount;

        // Passe 1 : vérifier l'acyclicité du graphe de demande pur (Kahn)
        int[] demandInDeg = new int[n];
        for (int v = 0; v < n; v++) {
            int p = g.producerPattern[v];
            if (p < 0) continue;
            int start = g.inStart[p];
            int end = g.inStart[p + 1];
            for (int e = start; e < end; e++) {
                demandInDeg[g.inNode[e]]++;
            }
        }

        int[] queue = new int[n];
        int qHead = 0;
        int qTail = 0;
        for (int v = 0; v < n; v++) {
            if (demandInDeg[v] == 0) {
                queue[qTail++] = v;
            }
        }

        int[] demandOrder = new int[n];
        int visited = 0;
        while (qHead < qTail) {
            int v = queue[qHead++];
            demandOrder[visited++] = v;
            int p = g.producerPattern[v];
            if (p < 0) continue;
            for (int e = g.inStart[p]; e < g.inStart[p + 1]; e++) {
                int u = g.inNode[e];
                if (--demandInDeg[u] == 0) {
                    queue[qTail++] = u;
                }
            }
        }
        if (visited != n) {
            return null; // Cycle détecté dans le graphe de demande -> fallback AE2
        }

        // Vérifier s'il existe des sous-produits ou conteneurs retournés non identiques dans le DAG
        boolean hasByproductEdges = false;
        for (int v = 0; v < n && !hasByproductEdges; v++) {
            int p = g.producerPattern[v];
            if (p < 0) continue;
            if (g.bypStart[p] < g.bypStart[p + 1]) {
                hasByproductEdges = true;
                break;
            }
            for (int e = g.inStart[p]; e < g.inStart[p + 1]; e++) {
                if (g.inRemNode[e] >= 0) {
                    hasByproductEdges = true;
                    break;
                }
            }
        }
        if (!hasByproductEdges) {
            return demandOrder; // Voie rapide : aucun sous-produit interne -> ordre topologique déjà prêt !
        }

        // Passe 2 : s'assurer qu'aucun producteur `v` ne dépend (directement ou transitivement) d'un
        // sous-produit/conteneur `b` qu'il émet, sinon l'ordre d'exécution dans le CPU AE2 bloquerait.
        int[] visitStamp = new int[n];
        int[] dfsStack = new int[n];
        int stamp = 1;
        for (int v = 0; v < n; v++) {
            int p = g.producerPattern[v];
            if (p < 0) continue;
            boolean hasAnyOut = g.bypStart[p] < g.bypStart[p + 1];
            if (!hasAnyOut) {
                for (int e = g.inStart[p]; e < g.inStart[p + 1]; e++) {
                    if (g.inRemNode[e] >= 0) {
                        hasAnyOut = true;
                        break;
                    }
                }
            }
            if (!hasAnyOut) continue;

            // Marque tous les descendants atteignables depuis `v` dans le graphe de demande pur
            int curStamp = stamp++;
            int sp = 0;
            dfsStack[sp++] = v;
            visitStamp[v] = curStamp;
            while (sp > 0) {
                int cur = dfsStack[--sp];
                int cp = g.producerPattern[cur];
                if (cp < 0) continue;
                for (int e = g.inStart[cp]; e < g.inStart[cp + 1]; e++) {
                    int u = g.inNode[e];
                    if (visitStamp[u] != curStamp) {
                        visitStamp[u] = curStamp;
                        dfsStack[sp++] = u;
                    }
                }
            }

            for (int b = g.bypStart[p]; b < g.bypStart[p + 1]; b++) {
                if (visitStamp[g.bypNode[b]] == curStamp) {
                    return null; // Cycle de sous-produit (ex. A dépend de B et produit B) -> fallback AE2
                }
            }
            for (int e = g.inStart[p]; e < g.inStart[p + 1]; e++) {
                int rem = g.inRemNode[e];
                if (rem >= 0 && visitStamp[rem] == curStamp) {
                    return null; // Cycle de conteneur (ex. Seau d'eau <-> Seau vide) -> fallback AE2
                }
            }
        }

        // Passe 3 : tri topologique combiné (arêtes de demande + arêtes d'ordonnancement de sous-produits)
        int[] combInDeg = new int[n];
        for (int v = 0; v < n; v++) {
            int p = g.producerPattern[v];
            if (p < 0) continue;
            for (int e = g.inStart[p]; e < g.inStart[p + 1]; e++) {
                combInDeg[g.inNode[e]]++;
                if (g.inRemNode[e] >= 0) {
                    combInDeg[g.inRemNode[e]]++;
                }
            }
            for (int b = g.bypStart[p]; b < g.bypStart[p + 1]; b++) {
                combInDeg[g.bypNode[b]]++;
            }
        }

        qHead = 0;
        qTail = 0;
        for (int v = 0; v < n; v++) {
            if (combInDeg[v] == 0) {
                queue[qTail++] = v;
            }
        }

        int[] combinedOrder = new int[n];
        visited = 0;
        while (qHead < qTail) {
            int v = queue[qHead++];
            combinedOrder[visited++] = v;
            int p = g.producerPattern[v];
            if (p < 0) continue;
            for (int e = g.inStart[p]; e < g.inStart[p + 1]; e++) {
                int u = g.inNode[e];
                if (--combInDeg[u] == 0) {
                    queue[qTail++] = u;
                }
                int rem = g.inRemNode[e];
                if (rem >= 0 && --combInDeg[rem] == 0) {
                    queue[qTail++] = rem;
                }
            }
            for (int b = g.bypStart[p]; b < g.bypStart[p + 1]; b++) {
                int bn = g.bypNode[b];
                if (--combInDeg[bn] == 0) {
                    queue[qTail++] = bn;
                }
            }
        }

        return visited == n ? combinedOrder : null;
    }

    private static SolveOutcome evaluate(
            DagGraph g,
            int[] topoOrder,
            ScratchBuffers s,
            long requestedAmount,
            boolean simulate
    ) {
        s.reset();
        s.consumedDemand[0] = requestedAmount;
        double bytes = stackBytes(g.amountPerByte[0], 1L, requestedAmount);

        try {
            for (int idx = 0; idx < g.nodeCount; idx++) {
                int v = topoOrder[idx];
                long cDem = s.consumedDemand[v];
                long catDem = s.catalystDemand[v];
                if (cDem == 0L && catDem == 0L) {
                    continue;
                }
                long totalNeeded = Math.addExact(cDem, catDem);

                // 1. Consomme d'abord les sous-produits / conteneurs déjà générés en amont
                long fromByp = Math.min(totalNeeded, s.byproductPool[v]);
                s.byproductPool[v] -= fromByp;
                long rem = totalNeeded - fromByp;

                // 2. Consomme ensuite le stock ME initial (toujours 0 pour le nœud racine 0)
                if (rem > 0L) {
                    long avail = g.initialStock[v];
                    if (avail > 0L) {
                        long fromStock = Math.min(rem, avail);
                        s.used[v] = fromStock;
                        rem -= fromStock;
                    }
                }

                if (rem == 0L) {
                    continue;
                }

                // 3. Émission à la demande (ME Level Emitter)
                if (g.canEmit[v]) {
                    s.emitted[v] = rem;
                    continue;
                }

                // 4. Feuille sans pattern -> manquant
                int p = g.producerPattern[v];
                if (p < 0) {
                    if (!simulate) {
                        return SolveOutcome.MISSING_ITEMS;
                    }
                    s.missing[v] = rem;
                    continue;
                }

                // 5. Craft via le pattern principal `p` en O(1)
                long outPerCraft = g.producerOutAmt[v];
                long crafts = ceilDivPositive(rem, outPerCraft);
                s.patternCrafts[p] = Math.addExact(s.patternCrafts[p], crafts);
                bytes += (double) crafts;

                // Propager les entrées du pattern `p`
                int inStart = g.inStart[p];
                int inEnd = g.inStart[p + 1];
                for (int e = inStart; e < inEnd; e++) {
                    int u = g.inNode[e];
                    long unitAmt = g.inUnitAmt[e];
                    long mult = g.inMult[e];
                    long perCraft = Math.multiplyExact(unitAmt, mult);
                    long totalMult = Math.multiplyExact(mult, crafts);
                    bytes += stackBytes(g.amountPerByte[u], unitAmt, totalMult);

                    if (g.inReusableSameKey[e]) {
                        // Catalyseur / presse sans perte : 1 exemplaire suffit pour tous les crafts !
                        if (perCraft > s.catalystDemand[u]) {
                            s.catalystDemand[u] = perCraft;
                        }
                        bytes += stackBytes(g.amountPerByte[u], totalMult, 1L);
                    } else {
                        long totalIn = Math.multiplyExact(perCraft, crafts);
                        s.consumedDemand[u] = Math.addExact(s.consumedDemand[u], totalIn);
                        int remNode = g.inRemNode[e];
                        if (remNode >= 0) {
                            s.byproductPool[remNode] = Math.addExact(s.byproductPool[remNode], totalMult);
                            bytes += stackBytes(g.amountPerByte[remNode], totalMult, 1L);
                        }
                    }
                }

                // Propager les sous-produits (sorties secondaires) du pattern `p`
                int bypStart = g.bypStart[p];
                int bypEnd = g.bypStart[p + 1];
                for (int b = bypStart; b < bypEnd; b++) {
                    int bn = g.bypNode[b];
                    long produced = Math.multiplyExact(g.bypAmt[b], crafts);
                    s.byproductPool[bn] = Math.addExact(s.byproductPool[bn], produced);
                }
            }
        } catch (ArithmeticException overflow) {
            return SolveOutcome.OVERFLOW;
        }

        // Surcoût de structure AE2 (8 bytes par nœud)
        bytes += (double) g.nodeCount * 8.0;
        if (!Double.isFinite(bytes) || bytes > (double) Long.MAX_VALUE) {
            return SolveOutcome.OVERFLOW;
        }
        s.totalBytes = Math.max(1L, (long) Math.ceil(bytes));
        return SolveOutcome.SUCCESS;
    }

    private static double stackBytes(int amountPerByte, long unitAmount, long count) {
        int denom = Math.max(1, amountPerByte);
        return ((double) unitAmount * (double) count / (double) denom) * 8.0;
    }

    private static long ceilDivPositive(long num, long den) {
        long q = num / den;
        long r = num % den;
        return r == 0L ? q : Math.addExact(q, 1L);
    }

    private static final class ScratchBuffers {
        final long[] consumedDemand;
        final long[] catalystDemand;
        final long[] byproductPool;
        final long[] used;
        final long[] emitted;
        final long[] missing;
        final long[] patternCrafts;
        long totalBytes;

        ScratchBuffers(int nodeCount, int patternCount) {
            this.consumedDemand = new long[nodeCount];
            this.catalystDemand = new long[nodeCount];
            this.byproductPool = new long[nodeCount];
            this.used = new long[nodeCount];
            this.emitted = new long[nodeCount];
            this.missing = new long[nodeCount];
            this.patternCrafts = new long[patternCount];
        }

        void reset() {
            Arrays.fill(consumedDemand, 0L);
            Arrays.fill(catalystDemand, 0L);
            Arrays.fill(byproductPool, 0L);
            Arrays.fill(used, 0L);
            Arrays.fill(emitted, 0L);
            Arrays.fill(missing, 0L);
            Arrays.fill(patternCrafts, 0L);
            totalBytes = 0L;
        }

        SolveResult snapshot(long finalAmount, boolean simulation) {
            return new SolveResult(
                    finalAmount,
                    totalBytes,
                    simulation,
                    used.clone(),
                    emitted.clone(),
                    missing.clone(),
                    patternCrafts.clone()
            );
        }
    }
}
