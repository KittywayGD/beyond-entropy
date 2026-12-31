package com.beyondentropy.entropicresearch.compat.ae2;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Reconstructs a bounded, cycle-safe hierarchical {@link CraftingTreeNodeData} tree from an AE2
 * {@code ICraftingPlan} strictly via reflection (zero compile-time dependency on AE2).
 */
public final class AE2CraftingTreeBuilder {
    public static final int MAX_DEPTH = 14;
    public static final int MAX_NODES = 240;

    private static volatile boolean initialized;
    private static volatile boolean failed;

    private static Class<?> cAeFluidKey;

    private static Method mPlanFinalOutput;
    private static Method mPlanUsedItems;
    private static Method mPlanEmittedItems;
    private static Method mPlanMissingItems;
    private static Method mPlanPatternTimes;

    private static Method mGenericStackWhat;
    private static Method mGenericStackAmount;

    private static Method mAeKeyGetId;
    private static Method mAeKeyGetDisplayName;

    private static Method mPatternGetPrimaryOutput;
    private static Method mPatternGetOutputs;
    private static Method mPatternGetInputs;

    private static Method mInputGetPossibleInputs;
    private static Method mInputGetMultiplier;

    private static Method mFastUtilEntryGetKey;
    private static Method mFastUtilEntryGetLongValue;

    private AE2CraftingTreeBuilder() {}

    public static @Nullable CraftingTreeNodeData buildFromPlan(@Nullable Object plan) {
        if (plan == null || !ensureReflection()) {
            return null;
        }
        try {
            Object finalOutput = mPlanFinalOutput.invoke(plan);
            if (finalOutput == null) {
                return null;
            }
            Object rootKey = mGenericStackWhat.invoke(finalOutput);
            long rootAmount = toLong(mGenericStackAmount.invoke(finalOutput));
            if (rootKey == null || rootAmount <= 0L) {
                return null;
            }

            Map<Object, Long> remainingUsed = new LinkedHashMap<>();
            readKeyCounter(mPlanUsedItems.invoke(plan), remainingUsed);
            readKeyCounter(mPlanEmittedItems.invoke(plan), remainingUsed);

            Map<Object, Long> remainingMissing = new LinkedHashMap<>();
            readKeyCounter(mPlanMissingItems.invoke(plan), remainingMissing);

            Map<Object, Long> remainingPatterns = new LinkedHashMap<>();
            Map<Object, List<PatternOutputEntry>> patternsByOutputKey = new HashMap<>();

            Object rawPatternTimes = mPlanPatternTimes.invoke(plan);
            if (rawPatternTimes instanceof Map<?, ?> map) {
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    Object pattern = entry.getKey();
                    long times = toLong(entry.getValue());
                    if (pattern == null || times <= 0L) {
                        continue;
                    }
                    remainingPatterns.put(pattern, times);
                    indexPatternOutputs(pattern, patternsByOutputKey);
                }
            }

            BuildContext ctx = new BuildContext(
                    remainingUsed,
                    remainingMissing,
                    remainingPatterns,
                    patternsByOutputKey,
                    new HashSet<>(),
                    new AtomicInteger(0)
            );
            return buildNode(ctx, rootKey, rootAmount, 0);
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("[AE2CraftingTreeBuilder] Failed to build crafting tree from plan", t);
            return null;
        }
    }

    private static CraftingTreeNodeData buildNode(
            BuildContext ctx,
            Object aeKey,
            long requested,
            int depth
    ) throws Throwable {
        ctx.nodeCount.incrementAndGet();

        boolean isFluid = cAeFluidKey != null && cAeFluidKey.isInstance(aeKey);
        ResourceLocation keyId = resolveKeyId(aeKey);
        String label = resolveDisplayLabel(aeKey, keyId);

        long remaining = Math.max(0L, requested);
        long fromStorage = 0L;
        long toCraft = 0L;
        long missing = 0L;
        List<PatternExec> usedExecs = new ArrayList<>();

        if (depth == 0) {
            // Root node: prioritize matching patterns first so cyclic/root crafts always expand their recipe tree.
            toCraft = allocateFromPatterns(ctx, aeKey, remaining, usedExecs);
            remaining = Math.max(0L, remaining - toCraft);

            fromStorage = consumeFromPool(ctx.remainingUsed, aeKey, remaining);
            remaining = Math.max(0L, remaining - fromStorage);

            missing = consumeFromPool(ctx.remainingMissing, aeKey, remaining);
        } else {
            // Ingredient node: consume available storage first, then craftable patterns, then missing items.
            fromStorage = consumeFromPool(ctx.remainingUsed, aeKey, remaining);
            remaining = Math.max(0L, remaining - fromStorage);

            toCraft = allocateFromPatterns(ctx, aeKey, remaining, usedExecs);
            remaining = Math.max(0L, remaining - toCraft);

            missing = consumeFromPool(ctx.remainingMissing, aeKey, remaining);
        }

        List<CraftingTreeNodeData> children = new ArrayList<>();
        boolean truncated = false;

        if (!usedExecs.isEmpty()) {
            if (depth >= MAX_DEPTH || ctx.visiting.contains(aeKey) || ctx.nodeCount.get() >= MAX_NODES) {
                truncated = true;
            } else {
                ctx.visiting.add(aeKey);
                try {
                    Map<Object, Long> aggregatedInputs = collectInputs(ctx, usedExecs);
                    for (Map.Entry<Object, Long> inputEntry : aggregatedInputs.entrySet()) {
                        if (ctx.nodeCount.get() >= MAX_NODES) {
                            truncated = true;
                            break;
                        }
                        children.add(buildNode(ctx, inputEntry.getKey(), inputEntry.getValue(), depth + 1));
                    }
                } finally {
                    ctx.visiting.remove(aeKey);
                }
            }
        }

        return new CraftingTreeNodeData(
                keyId,
                isFluid,
                label,
                requested,
                fromStorage,
                toCraft,
                missing,
                children,
                truncated
        );
    }

    private static long allocateFromPatterns(
            BuildContext ctx,
            Object aeKey,
            long needed,
            List<PatternExec> usedExecs
    ) {
        if (needed <= 0L) {
            return 0L;
        }
        List<PatternOutputEntry> candidates = ctx.patternsByOutputKey.get(aeKey);
        if (candidates == null || candidates.isEmpty()) {
            return 0L;
        }

        long craftedTotal = 0L;
        long stillNeeded = needed;
        for (PatternOutputEntry candidate : candidates) {
            if (stillNeeded <= 0L) {
                break;
            }
            long availableExecs = ctx.remainingPatterns.getOrDefault(candidate.pattern(), 0L);
            if (availableExecs <= 0L) {
                continue;
            }
            long outPerExec = Math.max(1L, candidate.outputAmount());
            long reqExecs = ceilDiv(stillNeeded, outPerExec);
            long takeExecs = Math.min(availableExecs, reqExecs);
            if (takeExecs <= 0L) {
                continue;
            }

            long leftExecs = availableExecs - takeExecs;
            if (leftExecs <= 0L) {
                ctx.remainingPatterns.remove(candidate.pattern());
            } else {
                ctx.remainingPatterns.put(candidate.pattern(), leftExecs);
            }

            usedExecs.add(new PatternExec(candidate.pattern(), takeExecs));
            long produced = safeMultiply(takeExecs, outPerExec);
            long applied = Math.min(stillNeeded, produced);
            craftedTotal = safeAdd(craftedTotal, applied);
            stillNeeded = Math.max(0L, stillNeeded - applied);

            // Credit surplus produced by multi-output crafts back into available pool for sibling branches.
            long surplus = produced - applied;
            if (surplus > 0L) {
                ctx.remainingUsed.merge(aeKey, surplus, AE2CraftingTreeBuilder::safeAdd);
            }
        }
        return craftedTotal;
    }

    private static Map<Object, Long> collectInputs(BuildContext ctx, List<PatternExec> usedExecs) throws Throwable {
        Map<Object, Long> inputs = new LinkedHashMap<>();
        for (PatternExec exec : usedExecs) {
            Object rawInputs = mPatternGetInputs.invoke(exec.pattern());
            if (!(rawInputs instanceof Object[] inputArray)) {
                continue;
            }
            for (Object inputObj : inputArray) {
                if (inputObj == null) {
                    continue;
                }
                Object rawPossible = mInputGetPossibleInputs.invoke(inputObj);
                if (!(rawPossible instanceof Object[] possibleArray) || possibleArray.length == 0) {
                    continue;
                }
                Object chosenStack = pickBestPossibleInput(ctx, possibleArray);
                if (chosenStack == null) {
                    continue;
                }
                Object inputKey = mGenericStackWhat.invoke(chosenStack);
                long stackAmount = toLong(mGenericStackAmount.invoke(chosenStack));
                long multiplier = Math.max(1L, toLong(mInputGetMultiplier.invoke(inputObj)));
                if (inputKey == null || stackAmount <= 0L) {
                    continue;
                }
                long perExec = safeMultiply(stackAmount, multiplier);
                long totalRequired = safeMultiply(perExec, exec.executions());
                if (totalRequired > 0L) {
                    inputs.merge(inputKey, totalRequired, AE2CraftingTreeBuilder::safeAdd);
                }
            }
        }
        return inputs;
    }

    private static @Nullable Object pickBestPossibleInput(BuildContext ctx, Object[] possibleArray) throws Throwable {
        Object fallback = null;
        for (Object stack : possibleArray) {
            if (stack == null) {
                continue;
            }
            if (fallback == null) {
                fallback = stack;
            }
            Object key = mGenericStackWhat.invoke(stack);
            if (key == null) {
                continue;
            }
            if (ctx.remainingUsed.getOrDefault(key, 0L) > 0L
                    || ctx.remainingMissing.getOrDefault(key, 0L) > 0L
                    || hasRemainingPatternFor(ctx, key)) {
                return stack;
            }
        }
        return fallback;
    }

    private static boolean hasRemainingPatternFor(BuildContext ctx, Object key) {
        List<PatternOutputEntry> list = ctx.patternsByOutputKey.get(key);
        if (list == null) {
            return false;
        }
        for (PatternOutputEntry e : list) {
            if (ctx.remainingPatterns.getOrDefault(e.pattern(), 0L) > 0L) {
                return true;
            }
        }
        return false;
    }

    private static void indexPatternOutputs(
            Object pattern,
            Map<Object, List<PatternOutputEntry>> patternsByOutputKey
    ) throws Throwable {
        Set<Object> indexedKeysForPattern = new HashSet<>();
        Object primary = mPatternGetPrimaryOutput.invoke(pattern);
        if (primary != null) {
            Object key = mGenericStackWhat.invoke(primary);
            long amount = toLong(mGenericStackAmount.invoke(primary));
            if (key != null && amount > 0L && indexedKeysForPattern.add(key)) {
                patternsByOutputKey
                        .computeIfAbsent(key, k -> new ArrayList<>())
                        .add(new PatternOutputEntry(pattern, amount));
            }
        }

        Object rawOutputs = mPatternGetOutputs.invoke(pattern);
        if (rawOutputs instanceof Iterable<?> outputs) {
            for (Object outStack : outputs) {
                if (outStack == null) {
                    continue;
                }
                Object key = mGenericStackWhat.invoke(outStack);
                long amount = toLong(mGenericStackAmount.invoke(outStack));
                if (key != null && amount > 0L && indexedKeysForPattern.add(key)) {
                    patternsByOutputKey
                            .computeIfAbsent(key, k -> new ArrayList<>())
                            .add(new PatternOutputEntry(pattern, amount));
                }
            }
        }
    }

    private static void readKeyCounter(@Nullable Object keyCounter, Map<Object, Long> target) throws Throwable {
        if (!(keyCounter instanceof Iterable<?> iterable)) {
            return;
        }
        for (Object entry : iterable) {
            if (entry == null) {
                continue;
            }
            Object key = mFastUtilEntryGetKey.invoke(entry);
            long amount = toLong(mFastUtilEntryGetLongValue.invoke(entry));
            if (key != null && amount > 0L) {
                target.merge(key, amount, AE2CraftingTreeBuilder::safeAdd);
            }
        }
    }

    private static long consumeFromPool(Map<Object, Long> pool, Object key, long needed) {
        if (needed <= 0L) {
            return 0L;
        }
        long avail = pool.getOrDefault(key, 0L);
        if (avail <= 0L) {
            return 0L;
        }
        long take = Math.min(avail, needed);
        long left = avail - take;
        if (left <= 0L) {
            pool.remove(key);
        } else {
            pool.put(key, left);
        }
        return take;
    }

    private static ResourceLocation resolveKeyId(Object aeKey) {
        try {
            Object id = mAeKeyGetId.invoke(aeKey);
            if (id instanceof ResourceLocation rl) {
                return rl;
            }
        } catch (Throwable ignored) {
        }
        return ResourceLocation.withDefaultNamespace("air");
    }

    private static String resolveDisplayLabel(Object aeKey, ResourceLocation fallbackId) {
        try {
            Object display = mAeKeyGetDisplayName.invoke(aeKey);
            if (display instanceof Component comp) {
                String text = comp.getString();
                if (text != null && !text.isBlank()) {
                    return text;
                }
            }
        } catch (Throwable ignored) {
        }
        return fallbackId.toString();
    }

    private static long toLong(@Nullable Object value) {
        return value instanceof Number n ? n.longValue() : 0L;
    }

    private static long ceilDiv(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 0L;
        }
        long q = a / b;
        return (a % b == 0L) ? q : safeAdd(q, 1L);
    }

    private static long safeAdd(long a, long b) {
        long r = a + b;
        if (((a ^ r) & (b ^ r)) < 0L) {
            return Long.MAX_VALUE;
        }
        return r;
    }

    private static long safeMultiply(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 0L;
        }
        if (a > Long.MAX_VALUE / b) {
            return Long.MAX_VALUE;
        }
        return a * b;
    }

    private static boolean ensureReflection() {
        if (failed) {
            return false;
        }
        if (initialized) {
            return true;
        }
        synchronized (AE2CraftingTreeBuilder.class) {
            if (failed) {
                return false;
            }
            if (initialized) {
                return true;
            }
            try {
                Class<?> cPlan = Class.forName("appeng.api.networking.crafting.ICraftingPlan");
                Class<?> cGenericStack = Class.forName("appeng.api.stacks.GenericStack");
                Class<?> cAeKey = Class.forName("appeng.api.stacks.AEKey");
                cAeFluidKey = Class.forName("appeng.api.stacks.AEFluidKey");
                Class<?> cPattern = Class.forName("appeng.api.crafting.IPatternDetails");
                Class<?> cInput = Class.forName("appeng.api.crafting.IPatternDetails$IInput");
                Class<?> cFastUtilEntry = Class.forName("it.unimi.dsi.fastutil.objects.Object2LongMap$Entry");

                mPlanFinalOutput = cPlan.getMethod("finalOutput");
                mPlanUsedItems = cPlan.getMethod("usedItems");
                mPlanEmittedItems = cPlan.getMethod("emittedItems");
                mPlanMissingItems = cPlan.getMethod("missingItems");
                mPlanPatternTimes = cPlan.getMethod("patternTimes");

                mGenericStackWhat = cGenericStack.getMethod("what");
                mGenericStackAmount = cGenericStack.getMethod("amount");

                mAeKeyGetId = cAeKey.getMethod("getId");
                mAeKeyGetDisplayName = cAeKey.getMethod("getDisplayName");

                mPatternGetPrimaryOutput = cPattern.getMethod("getPrimaryOutput");
                mPatternGetOutputs = cPattern.getMethod("getOutputs");
                mPatternGetInputs = cPattern.getMethod("getInputs");

                mInputGetPossibleInputs = cInput.getMethod("getPossibleInputs");
                mInputGetMultiplier = cInput.getMethod("getMultiplier");

                mFastUtilEntryGetKey = cFastUtilEntry.getMethod("getKey");
                mFastUtilEntryGetLongValue = cFastUtilEntry.getMethod("getLongValue");

                initialized = true;
                return true;
            } catch (Throwable t) {
                failed = true;
                EntropicResearch.LOGGER.error("[AE2CraftingTreeBuilder] Failed to initialize AE2 reflection handles", t);
                return false;
            }
        }
    }

    private record PatternOutputEntry(Object pattern, long outputAmount) {}

    private record PatternExec(Object pattern, long executions) {}

    private record BuildContext(
            Map<Object, Long> remainingUsed,
            Map<Object, Long> remainingMissing,
            Map<Object, Long> remainingPatterns,
            Map<Object, List<PatternOutputEntry>> patternsByOutputKey,
            Set<Object> visiting,
            AtomicInteger nodeCount
    ) {}
}
