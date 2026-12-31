package com.beyondentropy.entropicresearch.compat.ae2;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Moteur de résolution prioritaire des crafts cycliques pour AE2 (19.2.x) sans dépendance de compilation :
 * 1. Filtre les boucles stériles à gain net nul/négatif (ex. recette catalysée consommant 1x X et rendant 1x X
 *    lorsqu'on cherche à crafter X lui-même).
 * 2. Autorise les cycles productifs en 2 étapes (ex. 1x A + Fuel -> 2x B puis 1x B -> 1x A, gain net > 0)
 *    tout en continuant d'ignorer strictement les cycles de compression à gain nul (Bloc <-> Lingot).
 * 3. Trie les patterns selon la priorité demandée :
 *    - Priorité 0 : crafts cycliques productifs (multiplicateurs)
 *    - Priorité 1 : crafts catalytiques / recyclants (sans cycle direct sur la sortie)
 *    - Priorité 2 : crafts standards (de secours / from-scratch)
 * 4. Exécute les crafts cycliques en préservant la graine (stock ME emprunté puis restitué, ou amorçage
 *    automatique de la graine via un craft de secours si le stock est à 0). En cas d'échec ou d'épuisement
 *    des ingrédients du craft cyclique, bascule automatiquement sur les autres crafts disponibles, puis
 *    rapporte proprement les ingrédients manquants si rien n'est craftable.
 */
public final class AE2CyclicCraftingHelper {
    private static final int MAX_CYCLIC_ITERS = 100_000;

    private static volatile boolean initialized;
    private static volatile boolean failed;

    // CraftingTreeNode fields/methods
    private static Field fNodeJob;
    private static Field fNodeParent;
    private static Field fNodeWhat;
    private static Field fNodeAmount;
    private static Field fNodeNodes;
    private static Field fNodeCanEmit;
    private static Method mNodeBuildChildPatterns;
    private static Method mNodeGetValidItemTemplates;
    private static Method mNodeAddContainerItems;

    // CraftingTreeProcess fields/methods
    private static Constructor<?> cProcessCtor;
    private static Field fProcParent;
    private static Field fProcDetails;
    private static Field fProcNodes;
    private static Field fProcPossible;
    private static Method mProcLimitsQuantity;
    private static Method mProcRequest;
    private static Method mProcGetOutputCount;

    // CraftingCalculation fields/methods
    private static Field fCalcTree;
    private static Field fCalcSimRequester;
    private static Method mCalcHandlePausing;
    private static Method mCalcIsSimulation;
    private static Method mCalcAddMissing;

    // CraftingSimulationState / ChildCraftingSimulationState
    private static Constructor<?> cChildStateCtor;
    private static Method mStateExtract;
    private static Method mStateInsert;
    private static Method mStateIgnore;
    private static Method mStateApplyDiff;
    private static Method mStateAddStackBytes;
    private static Method mStateEmitItems;

    // CraftingCpuHelper & InputTemplate
    private static Method mCpuExtractTemplates;
    private static Method mTemplateKey;

    // AE2 API
    private static Method mSimReqGetGridNode;
    private static Method mGridNodeGetGrid;
    private static Method mGridGetCrafting;
    private static Method mCraftingGetCraftingFor;
    private static Method mPatternGetInputs;
    private static Method mPatternGetOutputs;
    private static Method mInputGetPossibleInputs;
    private static Method mInputGetMultiplier;
    private static Method mGenericStackWhat;
    private static Method mGenericStackAmount;
    private static Method mAeKeyMatches;

    // CraftBranchFailure & Actionable
    private static Class<?> cCraftBranchFailure;
    private static Constructor<?> cCraftBranchFailureCtor;
    private static Object eActionModulate;
    private static Object eActionSimulate;

    public interface CyclicNodeAccess {
        boolean er$isSkipInitialStock();
        void er$setSkipInitialStock(boolean skip);
    }

    private record CyclicInfo(
            int priorityTier,   // 0 = productive cyclic, 1 = catalytic, 2 = standard fallback
            long seedNeeded,    // seed amount of `what` needed for 1 cycle
            long netGainPerStep,// net gain of `what` per batch step
            int batchRepeats    // 1 for direct self-cyclic, >=1 for 2-step cycle
    ) {
        boolean isProductiveCyclic() {
            return priorityTier == 0 && seedNeeded > 0L && netGainPerStep > 0L;
        }
    }

    private AE2CyclicCraftingHelper() {}

    /**
     * Appelé depuis {@code CraftingCalculation#runCraftAttempt} à la place de {@code inv.ignore(output)} :
     * si le nœud racine possède un pattern cyclique productif, on préserve le stock ME de {@code output}
     * dans {@code inv} afin que le craft cyclique puisse emprunter la graine puis la restituer, tout en
     * empêchant le nœud racine de satisfaire la demande directement depuis le stock.
     */
    public static void invokeIgnore(Object state, Object key) {
        if (state == null || key == null || !ensureReflection(state.getClass())) {
            return;
        }
        try {
            mStateIgnore.invoke(state, key);
        } catch (Throwable t) {
            EntropicResearch.LOGGER.error("[AE2CyclicCrafting] Failed to invoke ignore()", t);
        }
    }

    public static boolean shouldPreserveRootStockFromCalc(Object calc) {
        if (calc == null || !ensureReflection(calc.getClass())) {
            return false;
        }
        try {
            return shouldPreserveRootStock(fCalcTree.get(calc));
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[AE2CyclicCrafting] shouldPreserveRootStockFromCalc failed", t);
            return false;
        }
    }

    public static boolean shouldPreserveRootStock(Object rootNode) {
        if (rootNode == null || !(rootNode instanceof CyclicNodeAccess access) || !ensureReflection(rootNode.getClass())) {
            return false;
        }
        try {
            if (fNodeCanEmit.getBoolean(rootNode)) {
                return false;
            }
            mNodeBuildChildPatterns.invoke(rootNode);
            @SuppressWarnings("unchecked")
            List<Object> processes = (List<Object>) fNodeNodes.get(rootNode);
            if (processes == null || processes.isEmpty()) {
                return false;
            }
            Object what = fNodeWhat.get(rootNode);
            for (Object proc : processes) {
                CyclicInfo info = analyzeProcess(rootNode, what, proc);
                if (info.isProductiveCyclic()) {
                    access.er$setSkipInitialStock(true);
                    return true;
                }
            }
            access.er$setSkipInitialStock(false);
            return false;
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[AE2CyclicCrafting] shouldPreserveRootStock failed", t);
            return false;
        }
    }

    /**
     * Appelé en @TAIL de {@code CraftingTreeNode#buildChildPatterns()} :
     * - Supprime les boucles stériles à gain net <= 0 sur {@code what}
     * - Ajoute les patterns de cycles productifs en 2 étapes (ex. A + Fuel -> 2x B et B -> A)
     * - Trie {@code this.nodes} par priorité : cycliques productifs -> catalytiques -> standards.
     */
    public static void postBuildChildPatterns(Object node) {
        if (node == null || !ensureReflection(node.getClass())) {
            return;
        }
        try {
            @SuppressWarnings("unchecked")
            ArrayList<Object> processes = (ArrayList<Object>) fNodeNodes.get(node);
            if (processes == null) {
                return;
            }
            Object what = fNodeWhat.get(node);
            Object parentProc = fNodeParent.get(node);

            // 1. Autorise les patterns de cycles productifs en 2 étapes qui ont été bloqués par notRecursive()
            if (parentProc != null) {
                tryAddTwoStepProductivePatterns(node, what, parentProc, processes);
            }

            if (processes.isEmpty()) {
                return;
            }

            // 2. Filtre les boucles stériles à gain net <= 0 sur `what` (ex. recette catalysée 1x X -> 1x X)
            List<Object> filtered = new ArrayList<>(processes.size());
            Map<Object, CyclicInfo> infos = new IdentityHashMap<>();
            for (Object proc : processes) {
                Object details = fProcDetails.get(proc);
                long inAmt = getInputAmount(details, what);
                long outAmt = getOutputAmount(details, what);
                if (inAmt > 0L && outAmt <= inAmt) {
                    continue; // Boucle stérile sans gain net -> à ne jamais utiliser pour crafter `what`
                }
                CyclicInfo info = analyzeProcess(node, what, proc);
                infos.put(proc, info);
                filtered.add(proc);
            }

            // 3. Tri stable par ordre de priorité : cyclique productif (0) -> catalytique (1) -> standard (2)
            filtered.sort(Comparator
                    .comparingInt((Object p) -> infos.get(p).priorityTier())
                    .thenComparing((Object p) -> -infos.get(p).netGainPerStep())
                    .thenComparingLong((Object p) -> infos.get(p).seedNeeded()));

            processes.clear();
            processes.addAll(filtered);
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[AE2CyclicCrafting] postBuildChildPatterns failed", t);
        }
    }

    /**
     * Appelé en @HEAD de {@code CraftingTreeNode#request(inv, requestedAmount, containerItems)}.
     * Ne prend la main que si ce nœud possède au moins un pattern cyclique productif ou est un nœud racine
     * à stock préservé ; sinon laisse AE2 s'exécuter sans modification.
     *
     * @return {@code true} si la requête a été entièrement traitée (le Mixin doit annuler la méthode vanilla).
     */
    public static boolean handleRequest(
            Object node,
            Object inv,
            long requestedAmount,
            @Nullable Object containerItems
    ) {
        if (node == null || !ensureReflection(node.getClass())) {
            return false;
        }
        try {
            boolean skipInitialStock = (node instanceof CyclicNodeAccess acc) && acc.er$isSkipInitialStock();
            if (fNodeCanEmit.getBoolean(node)) {
                return false;
            }
            // Construit les patterns candidats afin de savoir si un cycle productif est présent ici
            mNodeBuildChildPatterns.invoke(node);
            @SuppressWarnings("unchecked")
            List<Object> processes = (List<Object>) fNodeNodes.get(node);
            if (processes == null || processes.isEmpty()) {
                return false;
            }

            Object what = fNodeWhat.get(node);
            List<Object> cyclicProcs = new ArrayList<>();
            Map<Object, CyclicInfo> cyclicInfos = new IdentityHashMap<>();
            List<Object> fallbackProcs = new ArrayList<>();

            for (Object proc : processes) {
                CyclicInfo info = analyzeProcess(node, what, proc);
                if (info.isProductiveCyclic()) {
                    cyclicProcs.add(proc);
                    cyclicInfos.put(proc, info);
                } else {
                    fallbackProcs.add(proc);
                }
            }

            if (cyclicProcs.isEmpty() && !skipInitialStock) {
                return false; // Aucun craft cyclique sur ce nœud -> AE2 vanilla inchangé
            }

            Object job = fNodeJob.get(node);
            long nodeAmount = fNodeAmount.getLong(node);
            mCalcHandlePausing.invoke(job);
            mStateAddStackBytes.invoke(inv, what, nodeAmount, requestedAmount);

            long remainingTemplates = requestedAmount;

            // 1. Prélèvement du stock existant (sauté au nœud racine, et garde la graine en réserve pour un nœud enfant)
            long reservedSeedStock = 0L;
            long minSeedNeeded = Long.MAX_VALUE;
            for (CyclicInfo ci : cyclicInfos.values()) {
                minSeedNeeded = Math.min(minSeedNeeded, ci.seedNeeded());
            }
            if (minSeedNeeded == Long.MAX_VALUE) {
                minSeedNeeded = 0L;
            }

            if (!skipInitialStock) {
                long availExact = getAvailable(inv, what);
                long totalItemsNeeded = remainingTemplates * nodeAmount;
                if (availExact >= totalItemsNeeded || cyclicProcs.isEmpty() || minSeedNeeded <= 0L) {
                    // Stock suffisant ou pas de cycle : prélèvement standard AE2
                    remainingTemplates = pullFromStock(node, inv, remainingTemplates, containerItems);
                    if (remainingTemplates <= 0L) {
                        return true;
                    }
                } else if (availExact > 0L) {
                    // Garde jusqu'à minSeedNeeded dans inv pour amorcer le cycle sans épuiser la graine !
                    long keepItems = Math.min(availExact, minSeedNeeded);
                    long directItems = availExact - keepItems;
                    long directTemplates = directItems / Math.max(1L, nodeAmount);
                    if (directTemplates > 0L) {
                        long pulled = directTemplates - pullFromStock(node, inv, directTemplates, containerItems);
                        remainingTemplates -= pulled;
                    }
                    reservedSeedStock = Math.min(getAvailable(inv, what), keepItems);
                }
            }

            if (remainingTemplates > 0L) {
                mNodeAddContainerItems.invoke(node, what, remainingTemplates, containerItems);
            }

            long remainingItems = remainingTemplates * nodeAmount;
            boolean simulation = Boolean.TRUE.equals(mCalcIsSimulation.invoke(job));

            // 2. Mode simulation (rapport des items manquants) : choisit proprement le chemin le plus pertinent
            if (simulation) {
                runSimulationReport(node, job, inv, what, remainingItems, skipInitialStock,
                        reservedSeedStock, cyclicProcs, cyclicInfos, fallbackProcs);
                return true;
            }

            // 3. PRIORITÉ 1 : tenter les crafts cycliques (avec graine en stock ou amorçage via un craft de secours)
            for (Object proc : cyclicProcs) {
                if (remainingItems <= 0L) {
                    return true;
                }
                if (!fProcPossible.getBoolean(proc)) {
                    continue;
                }
                CyclicInfo info = cyclicInfos.get(proc);
                long afterCyclic = tryRunCyclicProcess(
                        job, inv, what, proc, info, remainingItems,
                        skipInitialStock, reservedSeedStock, fallbackProcs
                );
                if (afterCyclic < remainingItems) {
                    remainingItems = afterCyclic;
                    reservedSeedStock = skipInitialStock ? 0L : Math.min(reservedSeedStock, getAvailable(inv, what));
                }
            }

            // Si les cycles n'ont pas tout satisfait et qu'il restait de la graine réservée sur un nœud enfant, on la consomme maintenant
            if (!skipInitialStock && remainingItems > 0L && reservedSeedStock > 0L) {
                long take = Math.min(remainingItems, reservedSeedStock);
                long ext = extractModulate(inv, what, take);
                remainingItems -= ext;
                reservedSeedStock -= ext;
            }

            if (remainingItems <= 0L) {
                return true;
            }

            // 4. PRIORITÉ 2 : si le craft cyclique n'a pas pu tout faire, bascule sur les autres crafts disponibles !
            for (Object proc : fallbackProcs) {
                if (remainingItems <= 0L) {
                    return true;
                }
                if (!fProcPossible.getBoolean(proc)) {
                    continue;
                }
                remainingItems = tryRunFallbackProcess(inv, what, proc, remainingItems);
            }

            if (remainingItems <= 0L) {
                return true;
            }

            // 5. PRIORITÉ 3 : toujours pas craftable -> remonte CraftBranchFailure pour déclencher la simulation / rapport
            throwBranchFailure(what, remainingItems);
            return true;
        } catch (Throwable t) {
            if (isBranchFailureOrInterrupt(t)) {
                sneakyThrow(t);
            }
            EntropicResearch.LOGGER.error("[AE2CyclicCrafting] Error during cyclic crafting request, falling back to vanilla", t);
            return false;
        }
    }

    /**
     * Tente d'exécuter un pattern cyclique productif {@code proc} pour produire jusqu'à {@code remainingItems}.
     * Préserve la graine à chaque itération, et amorce la graine via un pattern de secours si le stock est à 0.
     *
     * @return la quantité restante encore à produire (0 si entièrement satisfait).
     */
    private static long tryRunCyclicProcess(
            Object job,
            Object inv,
            Object what,
            Object proc,
            CyclicInfo info,
            long remainingItems,
            boolean skipInitialStock,
            long reservedSeedStock,
            List<Object> fallbackProcs
    ) throws Throwable {
        Object workState = cChildStateCtor.newInstance(inv);
        long seedNeed = info.seedNeeded();
        long currentAvail = getAvailable(workState, what);
        long consumableSeed = skipInitialStock ? 0L : Math.min(reservedSeedStock, currentAvail);
        boolean bootstrapped = false;

        // Si on n'a pas assez de graine en stock, tenter d'amorcer exactement la graine nécessaire via un craft de secours !
        if (currentAvail < seedNeed && !fallbackProcs.isEmpty()) {
            long deficit = seedNeed - currentAvail;
            // Inutile d'amorcer puis multiplier si le craft de secours à lui seul couvre déjà toute la demande
            if (remainingItems > deficit) {
                long gotSeed = bootstrapSeed(workState, what, deficit, fallbackProcs);
                if (gotSeed >= deficit) {
                    currentAvail = getAvailable(workState, what);
                    consumableSeed += gotSeed;
                    bootstrapped = true;
                }
            }
        }

        if (currentAvail < seedNeed) {
            return remainingItems;
        }

        boolean madeCyclicProgress = false;
        int iters = 0;

        while (remainingItems > consumableSeed && iters < MAX_CYCLIC_ITERS) {
            iters++;
            mCalcHandlePausing.invoke(job);

            long before = getAvailable(workState, what);
            Object iterState = cChildStateCtor.newInstance(workState);
            try {
                for (int step = 0; step < info.batchRepeats(); step++) {
                    invokeProcessRequest(proc, iterState, 1L);
                }
            } catch (Throwable t) {
                if (t instanceof InterruptedException) {
                    throw t;
                }
                if (isBranchFailure(t)) {
                    break; // Plus d'ingrédients pour ce craft cyclique : on conserve les itérations déjà réussies !
                }
                throw t;
            }

            long after = getAvailable(iterState, what);
            long netProduced = after - before;
            if (netProduced <= 0L) {
                break;
            }

            long want = remainingItems - consumableSeed;
            long take = Math.min(want, netProduced);
            long extracted = extractModulate(iterState, what, take);
            if (extracted <= 0L) {
                break;
            }
            mStateApplyDiff.invoke(iterState, workState);
            remainingItems -= extracted;
            madeCyclicProgress = true;
        }

        if (!madeCyclicProgress) {
            // Aucune itération cyclique n'a réussi (ex. pas de carburant) -> annule même l'amorçage pour laisser le fallback propre !
            return remainingItems;
        }

        // Consomme la graine autorisée (stock d'un nœud enfant ou graine fraîchement amorcée)
        if (consumableSeed > 0L && remainingItems > 0L) {
            long takeSeed = Math.min(remainingItems, consumableSeed);
            long extracted = extractModulate(workState, what, takeSeed);
            remainingItems -= extracted;
        }

        mStateApplyDiff.invoke(workState, inv);
        return remainingItems;
    }

    private static long bootstrapSeed(
            Object state,
            Object what,
            long neededSeed,
            List<Object> fallbackProcs
    ) throws Throwable {
        long produced = 0L;
        for (Object fb : fallbackProcs) {
            if (!fProcPossible.getBoolean(fb)) {
                continue;
            }
            while (produced < neededSeed) {
                Object child = cChildStateCtor.newInstance(state);
                try {
                    long before = getAvailable(child, what);
                    invokeProcessRequest(fb, child, 1L);
                    long after = getAvailable(child, what);
                    long gain = after - before;
                    if (gain <= 0L) {
                        break;
                    }
                    mStateApplyDiff.invoke(child, state);
                    produced += gain;
                } catch (Throwable t) {
                    if (t instanceof InterruptedException) {
                        throw t;
                    }
                    if (isBranchFailure(t)) {
                        break;
                    }
                    throw t;
                }
            }
            if (produced >= neededSeed) {
                return produced;
            }
        }
        return produced;
    }

    private static long tryRunFallbackProcess(
            Object inv,
            Object what,
            Object proc,
            long remainingItems
    ) throws Throwable {
        long outPerCraft = Math.max(1L, (Long) mProcGetOutputCount.invoke(proc, what));
        boolean limit = Boolean.TRUE.equals(mProcLimitsQuantity.invoke(proc));

        // Si le pattern n'a pas de limite unitaire, tente d'abord le lot complet d'un coup (rapide), sinon pas à pas
        if (!limit && remainingItems > outPerCraft) {
            long times = (remainingItems + outPerCraft - 1L) / outPerCraft;
            Object batchChild = cChildStateCtor.newInstance(inv);
            try {
                invokeProcessRequest(proc, batchChild, times);
                long extracted = extractModulate(batchChild, what, remainingItems);
                if (extracted > 0L) {
                    mStateApplyDiff.invoke(batchChild, inv);
                    remainingItems -= extracted;
                    if (remainingItems <= 0L) {
                        return 0L;
                    }
                }
            } catch (Throwable t) {
                if (t instanceof InterruptedException) {
                    throw t;
                }
                if (!isBranchFailure(t)) {
                    throw t;
                }
                // Repli en pas à pas ci-dessous pour prendre le maximum partiel disponible
            }
        }

        int safety = 0;
        while (remainingItems > 0L && safety++ < MAX_CYCLIC_ITERS) {
            Object child = cChildStateCtor.newInstance(inv);
            try {
                invokeProcessRequest(proc, child, 1L);
                long extracted = extractModulate(child, what, remainingItems);
                if (extracted > 0L) {
                    mStateApplyDiff.invoke(child, inv);
                    remainingItems -= extracted;
                } else {
                    break;
                }
            } catch (Throwable t) {
                if (t instanceof InterruptedException) {
                    throw t;
                }
                if (isBranchFailure(t)) {
                    break;
                }
                throw t;
            }
        }
        return remainingItems;
    }

    /**
     * En mode simulation (uniquement atteint quand aucun chemin complet n'a réussi), rapporte proprement
     * les ingrédients manquants sans double-compter ni planter :
     * - Si la graine est présente en stock (ou s'il n'existe aucun craft de secours), simule le craft cyclique.
     * - Si la graine manque et qu'un craft de secours existe, simule le craft de secours.
     */
    private static void runSimulationReport(
            Object node,
            Object job,
            Object inv,
            Object what,
            long remainingItems,
            boolean skipInitialStock,
            long reservedSeedStock,
            List<Object> cyclicProcs,
            Map<Object, CyclicInfo> cyclicInfos,
            List<Object> fallbackProcs
    ) throws Throwable {
        if (remainingItems <= 0L) {
            return;
        }
        long avail = getAvailable(inv, what);

        // Si on a au moins une graine en stock, simuler le premier craft cyclique pour afficher le vrai ingrédient manquant (ex. carburant)
        if (!cyclicProcs.isEmpty()) {
            Object firstCyclic = cyclicProcs.get(0);
            CyclicInfo info = cyclicInfos.get(firstCyclic);
            if (avail >= info.seedNeeded() || fallbackProcs.isEmpty()) {
                long times = Math.max(1L, (remainingItems + info.netGainPerStep() - 1L) / info.netGainPerStep());
                // En simulation, on exécute 1 cycle si la graine manque pour rapporter 1x graine + les ingrédients,
                // ou N cycles (en préservant la graine simulée) si la graine est là.
                if (avail < info.seedNeeded()) {
                    invokeProcessRequest(firstCyclic, inv, info.batchRepeats());
                    // Si la graine manquait, ajoute les ingrédients restants pour (times - 1) sans réclamer times fois la graine !
                    if (times > 1L) {
                        // Réinjecte la graine virtuellement dans inv pour simuler les cycles suivants sans dupliquer le manque de graine
                        mStateInsert.invoke(inv, what, info.seedNeeded(), eActionModulate);
                        for (long k = 1L; k < Math.min(times, 256L); k++) {
                            long before = getAvailable(inv, what);
                            for (int step = 0; step < info.batchRepeats(); step++) {
                                invokeProcessRequest(firstCyclic, inv, 1L);
                            }
                            long gain = getAvailable(inv, what) - before;
                            if (gain > 0L) {
                                extractModulate(inv, what, Math.min(remainingItems, gain));
                            }
                        }
                    }
                } else {
                    long rem = remainingItems;
                    long consumable = skipInitialStock ? 0L : Math.min(reservedSeedStock, avail);
                    int cap = 0;
                    while (rem > consumable && cap++ < 1024) {
                        long before = getAvailable(inv, what);
                        for (int step = 0; step < info.batchRepeats(); step++) {
                            invokeProcessRequest(firstCyclic, inv, 1L);
                        }
                        long gain = getAvailable(inv, what) - before;
                        if (gain <= 0L) {
                            break;
                        }
                        long take = Math.min(rem - consumable, gain);
                        extractModulate(inv, what, take);
                        rem -= take;
                    }
                    if (rem > 0L && consumable > 0L) {
                        long take = Math.min(rem, consumable);
                        extractModulate(inv, what, take);
                        rem -= take;
                    }
                    if (rem > 0L) {
                        mCalcAddMissing.invoke(job, what, rem);
                    }
                }
                return;
            }
        }

        // Sinon simule le premier craft de secours disponible
        if (!fallbackProcs.isEmpty()) {
            if (!skipInitialStock && reservedSeedStock > 0L) {
                long ext = extractModulate(inv, what, Math.min(remainingItems, reservedSeedStock));
                remainingItems -= ext;
            }
            Object fb = fallbackProcs.get(0);
            long outAmt = Math.max(1L, (Long) mProcGetOutputCount.invoke(fb, what));
            long times = Math.max(1L, (remainingItems + outAmt - 1L) / outAmt);
            invokeProcessRequest(fb, inv, times);
            extractModulate(inv, what, remainingItems);
            return;
        }

        mCalcAddMissing.invoke(job, what, remainingItems);
    }

    /**
     * Recherche et ajoute les patterns de cycle productif en 2 étapes :
     * GrandParent(A) -> ParentProc(B -> out1*A) -> CurrentNode(B) -> Candidate(in2*A + ... -> out2*B)
     * uniquement si {@code out1 * out2 > in1 * in2} (gain net strictement positif, rejette les compressions 1:9 <-> 9:1).
     */
    private static void tryAddTwoStepProductivePatterns(
            Object node,
            Object whatB,
            Object parentProc,
            ArrayList<Object> existingProcesses
    ) throws Throwable {
        Object grandParentNode = fProcParent.get(parentProc);
        if (grandParentNode == null) {
            return;
        }
        // Ne descend pas plus profond qu'un cycle à 2 étapes (empêche toute récursion infinie)
        Object gpParentProc = fNodeParent.get(grandParentNode);
        if (gpParentProc != null) {
            return;
        }

        Object whatA = fNodeWhat.get(grandParentNode);
        if (whatA == null || whatA.equals(whatB)) {
            return;
        }

        Object parentDetails = fProcDetails.get(parentProc);
        long out1A = getOutputAmount(parentDetails, whatA);
        long in1B = getInputAmount(parentDetails, whatB);
        if (out1A <= 0L || in1B <= 0L) {
            return;
        }

        Object job = fNodeJob.get(node);
        Object simReq = fCalcSimRequester.get(job);
        Object gridNode = mSimReqGetGridNode.invoke(simReq);
        if (gridNode == null) {
            return;
        }
        Object grid = mGridNodeGetGrid.invoke(gridNode);
        if (grid == null) {
            return;
        }
        Object craftingSvc = mGridGetCrafting.invoke(grid);
        if (craftingSvc == null) {
            return;
        }

        @SuppressWarnings("unchecked")
        Collection<Object> candidates = (Collection<Object>) mCraftingGetCraftingFor.invoke(craftingSvc, whatB);
        if (candidates == null || candidates.isEmpty()) {
            return;
        }

        for (Object pattern : candidates) {
            if (pattern.equals(parentDetails)) {
                continue;
            }
            boolean alreadyAdded = false;
            for (Object ep : existingProcesses) {
                if (pattern.equals(fProcDetails.get(ep))) {
                    alreadyAdded = true;
                    break;
                }
            }
            if (alreadyAdded) {
                continue;
            }

            long out2B = getOutputAmount(pattern, whatB);
            long in2A = getInputAmount(pattern, whatA);
            // Condition mathématique stricte : out1 * out2 > in1 * in2 (exclut toute compression 1<->9)
            if (out2B > 0L && in2A > 0L && out1A * out2B > in1B * in2A) {
                Object proc = cProcessCtor.newInstance(craftingSvc, job, pattern, node);
                existingProcesses.add(proc);
            }
        }
    }

    private static CyclicInfo analyzeProcess(Object node, Object what, Object proc) throws Throwable {
        Object details = fProcDetails.get(proc);
        long inAmt = getInputAmount(details, what);
        long outAmt = getOutputAmount(details, what);

        // 1. Cycle direct productif : consomme inAmt de `what` et produit outAmt > inAmt de `what`
        if (inAmt > 0L && outAmt > inAmt) {
            return new CyclicInfo(0, inAmt, outAmt - inAmt, 1);
        }

        // 2. Cycle productif en 2 étapes : un enfant B du process possède un pattern consommant `what` avec gain net > 0
        if (inAmt == 0L && outAmt > 0L && fNodeParent.get(node) == null) {
            @SuppressWarnings("unchecked")
            Map<Object, Long> childNodes = (Map<Object, Long>) fProcNodes.get(proc);
            if (childNodes != null) {
                for (Map.Entry<Object, Long> e : childNodes.entrySet()) {
                    Object childNode = e.getKey();
                    if (fNodeCanEmit.getBoolean(childNode)) {
                        continue;
                    }
                    Object whatB = fNodeWhat.get(childNode);
                    if (whatB == null || whatB.equals(what)) {
                        continue;
                    }
                    long in1B = getInputAmount(details, whatB);
                    if (in1B <= 0L) {
                        continue;
                    }
                    mNodeBuildChildPatterns.invoke(childNode);
                    @SuppressWarnings("unchecked")
                    List<Object> childProcs = (List<Object>) fNodeNodes.get(childNode);
                    if (childProcs == null) {
                        continue;
                    }
                    for (Object cp : childProcs) {
                        Object cDetails = fProcDetails.get(cp);
                        long out2B = getOutputAmount(cDetails, whatB);
                        long in2A = getInputAmount(cDetails, what);
                        if (out2B > 0L && in2A > 0L && outAmt * out2B > in1B * in2A) {
                            int batchRepeats = (int) Math.max(1L, Math.min(64L, (out2B + in1B - 1L) / in1B));
                            long netGain = (outAmt * batchRepeats) - in2A;
                            if (netGain > 0L) {
                                return new CyclicInfo(0, in2A, netGain, batchRepeats);
                            }
                        }
                    }
                }
            }
        }

        // 3. Pattern catalytique / recyclant (sans cycle direct sur `what`) vs standard
        boolean catalytic = Boolean.TRUE.equals(mProcLimitsQuantity.invoke(proc));
        return new CyclicInfo(catalytic ? 1 : 2, 0L, Math.max(1L, outAmt), 1);
    }

    private static long pullFromStock(Object node, Object inv, long templates, @Nullable Object containerItems) throws Throwable {
        long rem = templates;
        @SuppressWarnings("unchecked")
        Iterable<Object> validTemplates = (Iterable<Object>) mNodeGetValidItemTemplates.invoke(node, inv);
        for (Object tmpl : validTemplates) {
            long extracted = (Long) mCpuExtractTemplates.invoke(null, inv, tmpl, rem);
            if (extracted > 0L) {
                rem -= extracted;
                Object key = mTemplateKey.invoke(tmpl);
                mNodeAddContainerItems.invoke(node, key, extracted, containerItems);
                if (rem <= 0L) {
                    return 0L;
                }
            }
        }
        return rem;
    }

    private static long getAvailable(Object state, Object aeKey) throws Throwable {
        return (Long) mStateExtract.invoke(state, aeKey, Long.MAX_VALUE, eActionSimulate);
    }

    private static long extractModulate(Object state, Object aeKey, long amount) throws Throwable {
        if (amount <= 0L) {
            return 0L;
        }
        return (Long) mStateExtract.invoke(state, aeKey, amount, eActionModulate);
    }

    private static void invokeProcessRequest(Object proc, Object state, long times) throws Throwable {
        try {
            mProcRequest.invoke(proc, state, times);
        } catch (InvocationTargetException ite) {
            throw ite.getCause() != null ? ite.getCause() : ite;
        }
    }

    private static long getInputAmount(Object patternDetails, Object aeKey) throws Throwable {
        Object[] inputs = (Object[]) mPatternGetInputs.invoke(patternDetails);
        if (inputs == null) {
            return 0L;
        }
        long total = 0L;
        for (Object input : inputs) {
            Object[] possible = (Object[]) mInputGetPossibleInputs.invoke(input);
            if (possible == null || possible.length == 0) {
                continue;
            }
            Object primary = possible[0];
            if (Boolean.TRUE.equals(mAeKeyMatches.invoke(aeKey, primary))) {
                long amt = (Long) mGenericStackAmount.invoke(primary);
                long mult = (Long) mInputGetMultiplier.invoke(input);
                total += amt * mult;
            }
        }
        return total;
    }

    private static long getOutputAmount(Object patternDetails, Object aeKey) throws Throwable {
        @SuppressWarnings("unchecked")
        List<Object> outputs = (List<Object>) mPatternGetOutputs.invoke(patternDetails);
        if (outputs == null) {
            return 0L;
        }
        long total = 0L;
        for (Object out : outputs) {
            if (Boolean.TRUE.equals(mAeKeyMatches.invoke(aeKey, out))) {
                total += (Long) mGenericStackAmount.invoke(out);
            }
        }
        return total;
    }

    private static void throwBranchFailure(Object what, long amount) throws Throwable {
        Throwable ex = (Throwable) cCraftBranchFailureCtor.newInstance(what, amount);
        sneakyThrow(ex);
    }

    private static boolean isBranchFailure(Throwable t) {
        return cCraftBranchFailure != null && cCraftBranchFailure.isInstance(t);
    }

    private static boolean isBranchFailureOrInterrupt(Throwable t) {
        return t instanceof InterruptedException || isBranchFailure(t);
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> void sneakyThrow(Throwable t) throws E {
        throw (E) t;
    }

    private static boolean ensureReflection(Class<?> nodeClass) {
        if (failed) {
            return false;
        }
        if (initialized) {
            return true;
        }
        synchronized (AE2CyclicCraftingHelper.class) {
            if (failed) {
                return false;
            }
            if (initialized) {
                return true;
            }
            try {
                ClassLoader cl = nodeClass.getClassLoader();
                Class<?> cNode = Class.forName("appeng.crafting.CraftingTreeNode", false, cl);
                Class<?> cProc = Class.forName("appeng.crafting.CraftingTreeProcess", false, cl);
                Class<?> cCalc = Class.forName("appeng.crafting.CraftingCalculation", false, cl);
                Class<?> cSimState = Class.forName("appeng.crafting.inv.CraftingSimulationState", false, cl);
                Class<?> cChildState = Class.forName("appeng.crafting.inv.ChildCraftingSimulationState", false, cl);
                Class<?> cCraftingInv = Class.forName("appeng.crafting.inv.ICraftingInventory", false, cl);
                Class<?> cCpuHelper = Class.forName("appeng.crafting.execution.CraftingCpuHelper", false, cl);
                Class<?> cInputTmpl = Class.forName("appeng.crafting.execution.InputTemplate", false, cl);
                Class<?> cBranchFail = Class.forName("appeng.crafting.CraftBranchFailure", false, cl);

                Class<?> cCraftingSvc = Class.forName("appeng.api.networking.crafting.ICraftingService", false, cl);
                Class<?> cSimReq = Class.forName("appeng.api.networking.crafting.ICraftingSimulationRequester", false, cl);
                Class<?> cGridNode = Class.forName("appeng.api.networking.IGridNode", false, cl);
                Class<?> cGrid = Class.forName("appeng.api.networking.IGrid", false, cl);
                Class<?> cPattern = Class.forName("appeng.api.crafting.IPatternDetails", false, cl);
                Class<?> cInput = Class.forName("appeng.api.crafting.IPatternDetails$IInput", false, cl);
                Class<?> cAeKey = Class.forName("appeng.api.stacks.AEKey", false, cl);
                Class<?> cGenericStack = Class.forName("appeng.api.stacks.GenericStack", false, cl);
                Class<?> cKeyCounter = Class.forName("appeng.api.stacks.KeyCounter", false, cl);
                Class<?> cActionable = Class.forName("appeng.api.config.Actionable", false, cl);

                fNodeJob = declaredField(cNode, "job");
                fNodeParent = declaredField(cNode, "parent");
                fNodeWhat = declaredField(cNode, "what");
                fNodeAmount = declaredField(cNode, "amount");
                fNodeNodes = declaredField(cNode, "nodes");
                fNodeCanEmit = declaredField(cNode, "canEmit");
                mNodeBuildChildPatterns = declaredMethod(cNode, "buildChildPatterns");
                mNodeGetValidItemTemplates = declaredMethod(cNode, "getValidItemTemplates", cCraftingInv);
                mNodeAddContainerItems = declaredMethod(cNode, "addContainerItems", cAeKey, long.class, cKeyCounter);

                cProcessCtor = cProc.getDeclaredConstructor(cCraftingSvc, cCalc, cPattern, cNode);
                cProcessCtor.setAccessible(true);
                fProcParent = declaredField(cProc, "parent");
                fProcDetails = declaredField(cProc, "details");
                fProcNodes = declaredField(cProc, "nodes");
                fProcPossible = declaredField(cProc, "possible");
                mProcLimitsQuantity = declaredMethod(cProc, "limitsQuantity");
                mProcRequest = declaredMethod(cProc, "request", cSimState, long.class);
                mProcGetOutputCount = declaredMethod(cProc, "getOutputCount", cAeKey);

                fCalcTree = declaredField(cCalc, "tree");
                fCalcSimRequester = declaredField(cCalc, "simRequester");
                mCalcHandlePausing = declaredMethod(cCalc, "handlePausing");
                mCalcIsSimulation = cCalc.getMethod("isSimulation");
                mCalcAddMissing = declaredMethod(cCalc, "addMissing", cAeKey, long.class);

                cChildStateCtor = cChildState.getConstructor(cCraftingInv);
                mStateExtract = cSimState.getMethod("extract", cAeKey, long.class, cActionable);
                mStateInsert = cSimState.getMethod("insert", cAeKey, long.class, cActionable);
                mStateIgnore = cSimState.getMethod("ignore", cAeKey);
                mStateApplyDiff = cSimState.getMethod("applyDiff", cSimState);
                mStateAddStackBytes = cSimState.getMethod("addStackBytes", cAeKey, long.class, long.class);
                mStateEmitItems = cSimState.getMethod("emitItems", cAeKey, long.class);

                mCpuExtractTemplates = cCpuHelper.getMethod("extractTemplates", cCraftingInv, cInputTmpl, long.class);
                mTemplateKey = cInputTmpl.getMethod("key");

                mSimReqGetGridNode = cSimReq.getMethod("getGridNode");
                mGridNodeGetGrid = cGridNode.getMethod("getGrid");
                mGridGetCrafting = cGrid.getMethod("getCraftingService");
                mCraftingGetCraftingFor = cCraftingSvc.getMethod("getCraftingFor", cAeKey);
                mPatternGetInputs = cPattern.getMethod("getInputs");
                mPatternGetOutputs = cPattern.getMethod("getOutputs");
                mInputGetPossibleInputs = cInput.getMethod("getPossibleInputs");
                mInputGetMultiplier = cInput.getMethod("getMultiplier");
                mGenericStackWhat = cGenericStack.getMethod("what");
                mGenericStackAmount = cGenericStack.getMethod("amount");
                mAeKeyMatches = cAeKey.getMethod("matches", cGenericStack);

                cCraftBranchFailure = cBranchFail;
                cCraftBranchFailureCtor = cBranchFail.getConstructor(cAeKey, long.class);

                @SuppressWarnings({"unchecked", "rawtypes"})
                Object mod = Enum.valueOf((Class<? extends Enum>) cActionable, "MODULATE");
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object sim = Enum.valueOf((Class<? extends Enum>) cActionable, "SIMULATE");
                eActionModulate = mod;
                eActionSimulate = sim;

                initialized = true;
                return true;
            } catch (Throwable t) {
                failed = true;
                EntropicResearch.LOGGER.error("[AE2CyclicCrafting] Unable to initialize AE2 reflection handles", t);
                return false;
            }
        }
    }

    private static Field declaredField(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static Method declaredMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        Method m = cls.getDeclaredMethod(name, params);
        m.setAccessible(true);
        return m;
    }
}
