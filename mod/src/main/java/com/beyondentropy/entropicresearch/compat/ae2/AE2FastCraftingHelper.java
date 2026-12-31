package com.beyondentropy.entropicresearch.compat.ae2;

import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.EntropicResearch;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Pont haute performance (MethodHandles) entre {@code appeng.crafting.CraftingCalculation}
 * et {@link CraftingDagSolver}.
 *
 * <p>Extrait le DAG de patterns atteignable depuis l'item racine, résout le plan exact en $O(|V| + |E|)$,
 * puis construit directement l'{@code appeng.crafting.CraftingPlan} AE2.
 * Pour tout cas non éligible au fast-path (cycle de craft / recette cyclique productive, substitution floue
 * avec stock alternatif présent, conteneur endommageable multi-étapes, ou ingrédients manquants avec
 * chemins alternatifs), retourne {@code null} afin de laisser le solveur AE2 vanilla (+ {@link AE2CyclicCraftingHelper})
 * s'exécuter sans aucune altération.
 */
public final class AE2FastCraftingHelper {
    private static final int MAX_DAG_NODES = 16_384;

    private static volatile boolean initialized;
    private static volatile boolean failed;

    // CraftingCalculation fields
    private static Field fCalcNetworkInv;
    private static Field fCalcLevel;
    private static Field fCalcMissing;
    private static Field fCalcOutput;
    private static Field fCalcRequestedAmount;
    private static Field fCalcStrategy;
    private static Field fCalcSimulate;
    private static Field fCalcSimRequester;

    // NetworkCraftingSimulationState
    private static Field fNetList;

    // MethodHandles (JIT-inlined)
    private static MethodHandle mhSimReqGetGridNode;
    private static MethodHandle mhGridNodeGetGrid;
    private static MethodHandle mhGridGetCrafting;
    private static MethodHandle mhCraftingGetCraftingFor;
    private static MethodHandle mhCraftingCanEmitFor;
    private static MethodHandle mhPatternGetInputs;
    private static MethodHandle mhPatternGetOutputs;
    private static MethodHandle mhInputGetPossibleInputs;
    private static MethodHandle mhInputGetMultiplier;
    private static MethodHandle mhInputIsValid;
    private static MethodHandle mhInputGetRemainingKey;
    private static MethodHandle mhGenericStackWhat;
    private static MethodHandle mhGenericStackAmount;
    private static MethodHandle mhAeKeyAmountPerByte;
    private static MethodHandle mhAeKeyMatches;
    private static MethodHandle mhAeKeyGetPrimaryKey;
    private static MethodHandle mhKeyCounterCtor;
    private static MethodHandle mhKeyCounterGet;
    private static MethodHandle mhKeyCounterAdd;
    private static MethodHandle mhKeyCounterFindFuzzy;
    private static MethodHandle mhGenericStackCtor;
    private static MethodHandle mhCraftingPlanCtor;
    private static MethodHandle mhEntryGetKey;

    private static Object enumCraftLess;
    private static Object enumFuzzyIgnoreAll;

    private AE2FastCraftingHelper() {}

    /**
     * Tente de calculer le {@code ICraftingPlan} via le solveur DAG $O(|V| + |E|)$.
     *
     * @return un {@code appeng.crafting.CraftingPlan} valide, ou {@code null} pour basculer sur AE2 vanilla.
     */
    @Nullable
    public static Object tryComputeFastPlan(Object calc) {
        if (calc == null || !ERConfig.enableFastAe2Crafting() || !ensureInitialized(calc.getClass())) {
            return null;
        }
        long startNs = System.nanoTime();
        try {
            Object rootKey = fCalcOutput.get(calc);
            long requestedAmount = fCalcRequestedAmount.getLong(calc);
            if (rootKey == null || requestedAmount <= 0L) {
                return null;
            }
            Level level = (Level) fCalcLevel.get(calc);
            Object simReq = fCalcSimRequester.get(calc);
            if (level == null || simReq == null) {
                return null;
            }
            Object gridNode = mhSimReqGetGridNode.invoke(simReq);
            if (gridNode == null) {
                return null;
            }
            Object grid = mhGridNodeGetGrid.invoke(gridNode);
            if (grid == null) {
                return null;
            }
            Object craftingSvc = mhGridGetCrafting.invoke(grid);
            if (craftingSvc == null) {
                return null;
            }
            Object networkInv = fCalcNetworkInv.get(calc);
            if (networkInv == null) {
                return null;
            }
            Object stockCounter = fNetList.get(networkInv);
            if (stockCounter == null) {
                return null;
            }

            // Extraction du DAG atteignable depuis rootKey
            ExtractedDag extracted = extractDag(rootKey, level, craftingSvc, stockCounter);
            if (extracted == null) {
                return null;
            }

            Object strategy = fCalcStrategy.get(calc);
            boolean craftLess = strategy == enumCraftLess;

            CraftingDagSolver.SolveResult result = CraftingDagSolver.solve(extracted.graph, requestedAmount, craftLess);
            if (result == null) {
                return null;
            }

            // Synchronise les champs d'état de CraftingCalculation (simulate & missing)
            fCalcSimulate.setBoolean(calc, result.simulation);
            Object calcMissing = fCalcMissing.get(calc);
            Object usedCounter = mhKeyCounterCtor.invoke();
            Object emittedCounter = mhKeyCounterCtor.invoke();

            for (int v = 0; v < extracted.nodeKeys.size(); v++) {
                Object key = extracted.nodeKeys.get(v);
                if (result.used[v] > 0L) {
                    mhKeyCounterAdd.invoke(usedCounter, key, result.used[v]);
                }
                if (result.emitted[v] > 0L) {
                    mhKeyCounterAdd.invoke(emittedCounter, key, result.emitted[v]);
                }
                if (result.simulation && result.missing[v] > 0L) {
                    mhKeyCounterAdd.invoke(calcMissing, key, result.missing[v]);
                }
            }

            Map<Object, Long> patternTimes = new HashMap<>(extracted.patternObjects.size() * 2);
            for (int p = 0; p < extracted.patternObjects.size(); p++) {
                long times = result.patternCrafts[p];
                if (times > 0L) {
                    patternTimes.merge(extracted.patternObjects.get(p), times, Long::sum);
                }
            }

            Object finalStack = mhGenericStackCtor.invoke(rootKey, result.finalAmount);
            Object plan = mhCraftingPlanCtor.invoke(
                    finalStack,
                    result.bytes,
                    result.simulation,
                    extracted.graph.hasMultiplePaths,
                    usedCounter,
                    emittedCounter,
                    calcMissing,
                    patternTimes
            );

            if (ERConfig.logFastAe2Crafting()) {
                long elapsedUs = (System.nanoTime() - startNs) / 1_000L;
                if (result.bytes >= 10_000L || elapsedUs >= 1_000L) {
                    EntropicResearch.LOGGER.info(
                            "[AE2FastCrafting] Solved {}x {} ({} bytes, {} nodes, {} patterns, sim={}) in {} ms",
                            result.finalAmount,
                            rootKey,
                            result.bytes,
                            extracted.nodeKeys.size(),
                            patternTimes.size(),
                            result.simulation,
                            String.format(java.util.Locale.ROOT, "%.2f", elapsedUs / 1000.0)
                    );
                }
            }
            return plan;
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[AE2FastCrafting] Falling back to vanilla AE2 calculation", t);
            return null;
        }
    }

    private record ExtractedDag(
            CraftingDagSolver.DagGraph graph,
            List<Object> nodeKeys,
            List<Object> patternObjects
    ) {}

    private record RawInputEdge(
            int targetNode,
            long unitAmt,
            long mult,
            boolean reusableSameKey,
            int remNode
    ) {}

    private record RawBypEdge(int targetNode, long amount) {}

    @Nullable
    private static ExtractedDag extractDag(
            Object rootKey,
            Level level,
            Object craftingSvc,
            Object stockCounter
    ) throws Throwable {
        Map<Object, Integer> keyToId = new HashMap<>(64);
        List<Object> nodeKeys = new ArrayList<>(64);
        List<Boolean> nodeCanEmit = new ArrayList<>(64);
        List<Long> nodeStock = new ArrayList<>(64);
        List<Integer> nodeAmtPerByte = new ArrayList<>(64);
        List<Integer> nodeProducerPat = new ArrayList<>(64);
        List<Long> nodeProducerOutAmt = new ArrayList<>(64);

        List<Object> patternObjects = new ArrayList<>(32);
        List<List<RawInputEdge>> patternInputs = new ArrayList<>(32);
        List<Object> patternRawOutputs = new ArrayList<>(32); // List<GenericStack>
        List<Integer> patternOwnerNode = new ArrayList<>(32);

        ArrayDeque<Integer> bfs = new ArrayDeque<>();
        boolean hasMultiplePaths = false;

        // Nœud 0 = racine demandée (stock racine ignoré conformément à inv.ignore(output))
        int rootId = getOrCreateNode(
                rootKey, true, craftingSvc, stockCounter,
                keyToId, nodeKeys, nodeCanEmit, nodeStock, nodeAmtPerByte, nodeProducerPat, nodeProducerOutAmt, bfs
        );
        if (rootId != 0) {
            return null;
        }

        while (!bfs.isEmpty()) {
            int v = bfs.poll();
            if (nodeCanEmit.get(v)) {
                continue;
            }
            Object key = nodeKeys.get(v);
            @SuppressWarnings("unchecked")
            Collection<Object> rawPatterns = (Collection<Object>) mhCraftingGetCraftingFor.invoke(craftingSvc, key);
            if (rawPatterns == null || rawPatterns.isEmpty()) {
                continue;
            }

            List<Object> validPatterns = new ArrayList<>(rawPatterns.size());
            for (Object pat : rawPatterns) {
                long inAmt = getPatternInputAmountForKey(pat, key);
                long outAmt = getPatternOutputAmountForKey(pat, key);
                if (outAmt <= 0L) {
                    continue;
                }
                if (inAmt > 0L) {
                    if (outAmt > inAmt) {
                        // Pattern cyclique productif : déléguer à AE2CyclicCraftingHelper !
                        return null;
                    }
                    // Boucle stérile (gain <= 0) : ignorée exactement comme AE2CyclicCraftingHelper
                    continue;
                }
                validPatterns.add(pat);
            }

            if (validPatterns.isEmpty()) {
                continue;
            }
            // Détecte aussi un cycle productif en 2 étapes (ex. A -> B -> 2*A) sur les enfants directs de la racine
            // afin de toujours laisser AE2CyclicCraftingHelper gérer la préservation de graine.
            if (v != 0 && nodeProducerPat.get(0) >= 0) {
                long rootOutAmt = nodeProducerOutAmt.get(0);
                long rootInForV = getPatternInputAmountForKey(patternObjects.get(nodeProducerPat.get(0)), key);
                if (rootOutAmt > 0L && rootInForV > 0L) {
                    for (Object pat : validPatterns) {
                        long childOutAmt = getPatternOutputAmountForKey(pat, key);
                        long childInRoot = getPatternInputAmountForKey(pat, rootKey);
                        if (childOutAmt > 0L && childInRoot > 0L && rootOutAmt * childOutAmt > rootInForV * childInRoot) {
                            return null;
                        }
                    }
                }
            }
            if (validPatterns.size() > 1) {
                hasMultiplePaths = true;
            }

            Object primaryPat = validPatterns.getFirst();
            long primaryOutAmt = getPatternOutputAmountForKey(primaryPat, key);
            if (primaryOutAmt <= 0L) {
                return null;
            }

            Object[] inputs = (Object[]) mhPatternGetInputs.invoke(primaryPat);
            if (inputs == null) {
                return null;
            }

            List<RawInputEdge> rawInEdges = new ArrayList<>(inputs.length);
            for (Object inp : inputs) {
                Object[] possible = (Object[]) mhInputGetPossibleInputs.invoke(inp);
                if (possible == null || possible.length == 0) {
                    return null;
                }
                Object firstStack = possible[0];
                Object primaryInKey = mhGenericStackWhat.invoke(firstStack);
                long unitAmt = (long) mhGenericStackAmount.invoke(firstStack);
                long mult = (long) mhInputGetMultiplier.invoke(inp);
                if (primaryInKey == null || unitAmt <= 0L || mult <= 0L) {
                    return null;
                }

                // Vérifie qu'aucune substitution / variante floue alternative n'est active dans le ME
                if (!isUnambiguousInput(inp, possible, primaryInKey, level, craftingSvc, stockCounter)) {
                    return null;
                }

                Object remKey = mhInputGetRemainingKey.invoke(inp, primaryInKey);
                boolean reusableSameKey = false;
                int remNodeId = -1;
                if (remKey != null) {
                    if (remKey.equals(primaryInKey)) {
                        reusableSameKey = true;
                    } else {
                        // Si c'est un outil endommagé (même primaryKey mais composants différents, ex. marteau),
                        // basculer vers vanilla pour préserver la chaîne exacte de durabilité !
                        Object inPrimary = mhAeKeyGetPrimaryKey.invoke(primaryInKey);
                        Object remPrimary = mhAeKeyGetPrimaryKey.invoke(remKey);
                        if (inPrimary != null && inPrimary.equals(remPrimary)) {
                            return null;
                        }
                        remNodeId = getOrCreateNode(
                                remKey, false, craftingSvc, stockCounter,
                                keyToId, nodeKeys, nodeCanEmit, nodeStock, nodeAmtPerByte,
                                nodeProducerPat, nodeProducerOutAmt, bfs
                        );
                        if (remNodeId < 0) {
                            return null;
                        }
                    }
                }

                int u = getOrCreateNode(
                        primaryInKey, false, craftingSvc, stockCounter,
                        keyToId, nodeKeys, nodeCanEmit, nodeStock, nodeAmtPerByte,
                        nodeProducerPat, nodeProducerOutAmt, bfs
                );
                if (u < 0) {
                    return null;
                }
                rawInEdges.add(new RawInputEdge(u, unitAmt, mult, reusableSameKey, remNodeId));
            }

            int patIdx = patternObjects.size();
            patternObjects.add(primaryPat);
            patternInputs.add(rawInEdges);
            patternRawOutputs.add(mhPatternGetOutputs.invoke(primaryPat));
            patternOwnerNode.add(v);
            nodeProducerPat.set(v, patIdx);
            nodeProducerOutAmt.set(v, primaryOutAmt);
        }

        int n = nodeKeys.size();
        int pCount = patternObjects.size();

        // Construction des tableaux CSR pour les entrées
        int totalInEdges = 0;
        for (List<RawInputEdge> list : patternInputs) {
            totalInEdges += list.size();
        }
        int[] inStart = new int[pCount + 1];
        int[] inNode = new int[totalInEdges];
        long[] inUnitAmt = new long[totalInEdges];
        long[] inMult = new long[totalInEdges];
        boolean[] inReusableSameKey = new boolean[totalInEdges];
        int[] inRemNode = new int[totalInEdges];
        int cursor = 0;
        for (int p = 0; p < pCount; p++) {
            inStart[p] = cursor;
            for (RawInputEdge e : patternInputs.get(p)) {
                inNode[cursor] = e.targetNode;
                inUnitAmt[cursor] = e.unitAmt;
                inMult[cursor] = e.mult;
                inReusableSameKey[cursor] = e.reusableSameKey;
                inRemNode[cursor] = e.remNode;
                cursor++;
            }
        }
        inStart[pCount] = cursor;

        // Construction des tableaux CSR pour les sous-produits (uniquement ceux présents dans le DAG)
        List<List<RawBypEdge>> patByproducts = new ArrayList<>(pCount);
        int totalBypEdges = 0;
        for (int p = 0; p < pCount; p++) {
            int owner = patternOwnerNode.get(p);
            Object ownerKey = nodeKeys.get(owner);
            @SuppressWarnings("unchecked")
            List<Object> outputs = (List<Object>) patternRawOutputs.get(p);
            List<RawBypEdge> byps = new ArrayList<>(0);
            if (outputs != null && outputs.size() > 1) {
                for (Object outStack : outputs) {
                    Object outKey = mhGenericStackWhat.invoke(outStack);
                    long outAmt = (long) mhGenericStackAmount.invoke(outStack);
                    if (outKey == null || outAmt <= 0L || outKey.equals(ownerKey)) {
                        continue;
                    }
                    Integer targetId = keyToId.get(outKey);
                    if (targetId != null) {
                        byps.add(new RawBypEdge(targetId, outAmt));
                    }
                }
            }
            patByproducts.add(byps);
            totalBypEdges += byps.size();
        }
        int[] bypStart = new int[pCount + 1];
        int[] bypNode = new int[totalBypEdges];
        long[] bypAmt = new long[totalBypEdges];
        cursor = 0;
        for (int p = 0; p < pCount; p++) {
            bypStart[p] = cursor;
            for (RawBypEdge b : patByproducts.get(p)) {
                bypNode[cursor] = b.targetNode;
                bypAmt[cursor] = b.amount;
                cursor++;
            }
        }
        bypStart[pCount] = cursor;

        long[] stockArr = new long[n];
        boolean[] emitArr = new boolean[n];
        int[] apbArr = new int[n];
        int[] prodPatArr = new int[n];
        long[] prodOutArr = new long[n];
        for (int i = 0; i < n; i++) {
            stockArr[i] = nodeStock.get(i);
            emitArr[i] = nodeCanEmit.get(i);
            apbArr[i] = nodeAmtPerByte.get(i);
            prodPatArr[i] = nodeProducerPat.get(i);
            prodOutArr[i] = nodeProducerOutAmt.get(i);
        }

        CraftingDagSolver.DagGraph graph = new CraftingDagSolver.DagGraph(
                n, pCount, stockArr, emitArr, apbArr, prodPatArr, prodOutArr,
                inStart, inNode, inUnitAmt, inMult, inReusableSameKey, inRemNode,
                bypStart, bypNode, bypAmt, hasMultiplePaths
        );
        return new ExtractedDag(graph, nodeKeys, patternObjects);
    }

    private static int getOrCreateNode(
            Object key,
            boolean isRoot,
            Object craftingSvc,
            Object stockCounter,
            Map<Object, Integer> keyToId,
            List<Object> nodeKeys,
            List<Boolean> nodeCanEmit,
            List<Long> nodeStock,
            List<Integer> nodeAmtPerByte,
            List<Integer> nodeProducerPat,
            List<Long> nodeProducerOutAmt,
            ArrayDeque<Integer> bfs
    ) throws Throwable {
        Integer existing = keyToId.get(key);
        if (existing != null) {
            return existing;
        }
        if (nodeKeys.size() >= MAX_DAG_NODES) {
            return -1;
        }
        int id = nodeKeys.size();
        keyToId.put(key, id);
        nodeKeys.add(key);
        boolean canEmit = (boolean) mhCraftingCanEmitFor.invoke(craftingSvc, key);
        nodeCanEmit.add(canEmit);
        long stock = isRoot ? 0L : Math.max(0L, (long) mhKeyCounterGet.invoke(stockCounter, key));
        nodeStock.add(stock);
        int apb = Math.max(1, (int) mhAeKeyAmountPerByte.invoke(key));
        nodeAmtPerByte.add(apb);
        nodeProducerPat.add(-1);
        nodeProducerOutAmt.add(0L);
        bfs.add(id);
        return id;
    }

    /**
     * Vérifie que l'entrée {@code inp} sera satisfaite exclusivement par {@code primaryInKey}
     * (aucun autre substitut en stock ME ni variante floue concurrente).
     */
    private static boolean isUnambiguousInput(
            Object inp,
            Object[] possible,
            Object primaryInKey,
            Level level,
            Object craftingSvc,
            Object stockCounter
    ) throws Throwable {
        // 1. Si le pattern déclare plusieurs substituts (ex. tag #planks), vérifie qu'aucun substitut
        // secondaire n'existe dans le stockage ME ou n'est craftable alors que le primaire ne l'est pas.
        if (possible.length > 1) {
            long primaryStock = (long) mhKeyCounterGet.invoke(stockCounter, primaryInKey);
            @SuppressWarnings("unchecked")
            Collection<Object> primaryPats = (Collection<Object>) mhCraftingGetCraftingFor.invoke(craftingSvc, primaryInKey);
            boolean primaryCraftable = primaryPats != null && !primaryPats.isEmpty();
            if (!primaryCraftable && primaryStock <= 0L) {
                return false; // findCraftedStack() d'AE2 pourrait basculer sur un substitut craftable
            }
            for (int i = 1; i < possible.length; i++) {
                Object altKey = mhGenericStackWhat.invoke(possible[i]);
                if (altKey == null || altKey.equals(primaryInKey)) {
                    continue;
                }
                if ((long) mhKeyCounterGet.invoke(stockCounter, altKey) > 0L) {
                    return false; // Un substitut alternatif existe dans le ME -> laisser AE2 l'utiliser
                }
            }
        }

        // 2. Vérifie qu'aucune autre variante fuzzy (ex. item avec NBT/durabilité différent) présente dans le ME
        // n'est acceptée par input.isValid(otherKey, level)
        @SuppressWarnings("unchecked")
        Collection<Object> fuzzyMatches = (Collection<Object>) mhKeyCounterFindFuzzy.invoke(
                stockCounter, primaryInKey, enumFuzzyIgnoreAll);
        if (fuzzyMatches != null && !fuzzyMatches.isEmpty()) {
            for (Object entry : fuzzyMatches) {
                Object foundKey = mhEntryGetKey.invoke(entry);
                if (foundKey != null && !foundKey.equals(primaryInKey)) {
                    if ((boolean) mhInputIsValid.invoke(inp, foundKey, level)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static long getPatternOutputAmountForKey(Object pattern, Object targetKey) throws Throwable {
        @SuppressWarnings("unchecked")
        List<Object> outputs = (List<Object>) mhPatternGetOutputs.invoke(pattern);
        if (outputs == null) {
            return 0L;
        }
        long sum = 0L;
        for (Object out : outputs) {
            if ((boolean) mhAeKeyMatches.invoke(targetKey, out)) {
                sum += (long) mhGenericStackAmount.invoke(out);
            }
        }
        return sum;
    }

    private static long getPatternInputAmountForKey(Object pattern, Object targetKey) throws Throwable {
        Object[] inputs = (Object[]) mhPatternGetInputs.invoke(pattern);
        if (inputs == null) {
            return 0L;
        }
        long sum = 0L;
        for (Object inp : inputs) {
            Object[] possible = (Object[]) mhInputGetPossibleInputs.invoke(inp);
            if (possible != null && possible.length > 0 && (boolean) mhAeKeyMatches.invoke(targetKey, possible[0])) {
                long unit = (long) mhGenericStackAmount.invoke(possible[0]);
                long mult = (long) mhInputGetMultiplier.invoke(inp);
                sum += unit * mult;
            }
        }
        return sum;
    }

    private static boolean ensureInitialized(Class<?> calcClass) {
        if (failed) {
            return false;
        }
        if (initialized) {
            return true;
        }
        synchronized (AE2FastCraftingHelper.class) {
            if (failed) {
                return false;
            }
            if (initialized) {
                return true;
            }
            try {
                ClassLoader cl = calcClass.getClassLoader();
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();

                fCalcNetworkInv = declaredField(calcClass, "networkInv");
                fCalcLevel = declaredField(calcClass, "level");
                fCalcMissing = declaredField(calcClass, "missing");
                fCalcOutput = declaredField(calcClass, "output");
                fCalcRequestedAmount = declaredField(calcClass, "requestedAmount");
                fCalcStrategy = declaredField(calcClass, "strategy");
                fCalcSimulate = declaredField(calcClass, "simulate");
                fCalcSimRequester = declaredField(calcClass, "simRequester");

                Class<?> netStateClass = Class.forName("appeng.crafting.inv.NetworkCraftingSimulationState", false, cl);
                fNetList = declaredField(netStateClass, "list");

                Class<?> simReqClass = Class.forName("appeng.api.networking.crafting.ICraftingSimulationRequester", false, cl);
                Class<?> gridNodeClass = Class.forName("appeng.api.networking.IGridNode", false, cl);
                Class<?> gridClass = Class.forName("appeng.api.networking.IGrid", false, cl);
                Class<?> craftingSvcClass = Class.forName("appeng.api.networking.crafting.ICraftingService", false, cl);
                Class<?> patternClass = Class.forName("appeng.api.crafting.IPatternDetails", false, cl);
                Class<?> inputClass = Class.forName("appeng.api.crafting.IPatternDetails$IInput", false, cl);
                Class<?> genericStackClass = Class.forName("appeng.api.stacks.GenericStack", false, cl);
                Class<?> aeKeyClass = Class.forName("appeng.api.stacks.AEKey", false, cl);
                Class<?> keyCounterClass = Class.forName("appeng.api.stacks.KeyCounter", false, cl);
                Class<?> craftingPlanClass = Class.forName("appeng.crafting.CraftingPlan", false, cl);
                Class<?> strategyClass = Class.forName("appeng.api.networking.crafting.CalculationStrategy", false, cl);
                Class<?> fuzzyModeClass = Class.forName("appeng.api.config.FuzzyMode", false, cl);

                mhSimReqGetGridNode = unreflect(lookup, simReqClass.getMethod("getGridNode"));
                mhGridNodeGetGrid = unreflect(lookup, gridNodeClass.getMethod("getGrid"));
                mhGridGetCrafting = unreflect(lookup, gridClass.getMethod("getCraftingService"));
                mhCraftingGetCraftingFor = unreflect(lookup, craftingSvcClass.getMethod("getCraftingFor", aeKeyClass));
                mhCraftingCanEmitFor = unreflect(lookup, craftingSvcClass.getMethod("canEmitFor", aeKeyClass));
                mhPatternGetInputs = unreflect(lookup, patternClass.getMethod("getInputs"));
                mhPatternGetOutputs = unreflect(lookup, patternClass.getMethod("getOutputs"));
                mhInputGetPossibleInputs = unreflect(lookup, inputClass.getMethod("getPossibleInputs"));
                mhInputGetMultiplier = unreflect(lookup, inputClass.getMethod("getMultiplier"));
                mhInputIsValid = unreflect(lookup, inputClass.getMethod("isValid", aeKeyClass, Level.class));
                mhInputGetRemainingKey = unreflect(lookup, inputClass.getMethod("getRemainingKey", aeKeyClass));
                mhGenericStackWhat = unreflect(lookup, genericStackClass.getMethod("what"));
                mhGenericStackAmount = unreflect(lookup, genericStackClass.getMethod("amount"));
                mhAeKeyAmountPerByte = unreflect(lookup, aeKeyClass.getMethod("getAmountPerByte"));
                mhAeKeyMatches = unreflect(lookup, aeKeyClass.getMethod("matches", genericStackClass));
                mhAeKeyGetPrimaryKey = unreflect(lookup, aeKeyClass.getMethod("getPrimaryKey"));
                mhKeyCounterGet = unreflect(lookup, keyCounterClass.getMethod("get", aeKeyClass));
                mhKeyCounterAdd = unreflect(lookup, keyCounterClass.getMethod("add", aeKeyClass, long.class));
                mhKeyCounterFindFuzzy = unreflect(lookup, keyCounterClass.getMethod("findFuzzy", aeKeyClass, fuzzyModeClass));
                mhEntryGetKey = unreflect(lookup, Map.Entry.class.getMethod("getKey"));

                Constructor<?> kcCtor = keyCounterClass.getConstructor();
                mhKeyCounterCtor = lookup.unreflectConstructor(kcCtor);

                Constructor<?> gsCtor = genericStackClass.getConstructor(aeKeyClass, long.class);
                mhGenericStackCtor = lookup.unreflectConstructor(gsCtor);

                Constructor<?> planCtor = craftingPlanClass.getConstructor(
                        genericStackClass, long.class, boolean.class, boolean.class,
                        keyCounterClass, keyCounterClass, keyCounterClass, Map.class
                );
                mhCraftingPlanCtor = lookup.unreflectConstructor(planCtor);

                enumCraftLess = strategyClass.getField("CRAFT_LESS").get(null);
                enumFuzzyIgnoreAll = fuzzyModeClass.getField("IGNORE_ALL").get(null);

                initialized = true;
                EntropicResearch.LOGGER.info("[AE2FastCrafting] O(|V|+|E|) DAG fast-path crafting solver initialized.");
                return true;
            } catch (Throwable t) {
                failed = true;
                EntropicResearch.LOGGER.error("[AE2FastCrafting] Failed to initialize AE2 handles, fast-path disabled", t);
                return false;
            }
        }
    }

    private static Field declaredField(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static MethodHandle unreflect(MethodHandles.Lookup lookup, Method m) throws IllegalAccessException {
        return lookup.unreflect(m);
    }
}
