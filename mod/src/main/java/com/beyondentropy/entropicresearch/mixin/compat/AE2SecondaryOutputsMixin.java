package com.beyondentropy.entropicresearch.mixin.compat;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Compatibilité AE2 : enregistre également les sorties secondaires (slots 2+) des patterns
 * de traitement multi-sorties comme craftables dans le réseau ME.
 *
 * Par défaut, {@code NetworkCraftingProviders$ProviderState#mount/unmount} n'indexe que
 * {@code IPatternDetails#getPrimaryOutput()}, alors que le moteur de calcul et d'exécution
 * AE2 ({@code CraftingTreeNode}, {@code CraftingTreeProcess}, {@code ExecutingCraftingJob})
 * gère déjà nativement l'ensemble de {@code IPatternDetails#getOutputs()}.
 */
@Mixin(targets = "appeng.me.service.helpers.NetworkCraftingProviders$ProviderState")
public abstract class AE2SecondaryOutputsMixin {
    @Shadow
    private List<Object> patterns;

    @Unique
    private static volatile boolean er$initialized;
    @Unique
    private static volatile boolean er$failed;

    @Unique
    private static Field er$craftableItemsField;
    @Unique
    private static Field er$craftableItemsListField;
    @Unique
    private static Constructor<?> er$patternsForKeyCtor;
    @Unique
    private static Field er$pfkPatternsField;
    @Unique
    private static Field er$pfkNeedsSortingField;
    @Unique
    private static Constructor<?> er$patternInfoCtor;
    @Unique
    private static Method er$getPrimaryOutput;
    @Unique
    private static Method er$getOutputs;
    @Unique
    private static Method er$genericStackWhat;
    @Unique
    private static Method er$keyCounterAdd;
    @Unique
    private static Method er$keyCounterRemove;

    @Inject(
            method = "mount(Lappeng/me/service/helpers/NetworkCraftingProviders;)V",
            at = @At("TAIL")
    )
    private void entropic_research$mountSecondaryOutputs(@Coerce Object providers, CallbackInfo ci) {
        if (this.patterns == null || this.patterns.isEmpty() || !er$ensureReflection(providers, this.getClass())) {
            return;
        }
        try {
            @SuppressWarnings("unchecked")
            Map<Object, Object> craftableItems = (Map<Object, Object>) er$craftableItemsField.get(providers);
            Object craftableItemsList = er$craftableItemsListField.get(providers);

            for (Object pattern : this.patterns) {
                @SuppressWarnings("unchecked")
                List<Object> outputs = (List<Object>) er$getOutputs.invoke(pattern);
                if (outputs == null || outputs.size() <= 1) {
                    continue;
                }
                Object primary = er$getPrimaryOutput.invoke(pattern);
                Object primaryKey = primary != null ? er$genericStackWhat.invoke(primary) : null;
                Set<Object> seen = new HashSet<>(outputs.size());
                if (primaryKey != null) {
                    seen.add(primaryKey);
                }

                for (Object out : outputs) {
                    if (out == null) {
                        continue;
                    }
                    Object key = er$genericStackWhat.invoke(out);
                    if (key == null || !seen.add(key)) {
                        continue;
                    }
                    er$keyCounterAdd.invoke(craftableItemsList, key, 1L);
                    Object pfk = craftableItems.get(key);
                    if (pfk == null) {
                        pfk = er$patternsForKeyCtor.newInstance();
                        craftableItems.put(key, pfk);
                    }
                    @SuppressWarnings("unchecked")
                    Set<Object> pfkPatterns = (Set<Object>) er$pfkPatternsField.get(pfk);
                    Object patternInfo = er$patternInfoCtor.newInstance(pattern, this);
                    pfkPatterns.add(patternInfo);
                    er$pfkNeedsSortingField.setBoolean(pfk, true);
                }
            }
        } catch (Throwable t) {
            er$failed = true;
            EntropicResearch.LOGGER.error("[AE2SecondaryOutputsMixin] Failed to mount secondary pattern outputs", t);
        }
    }

    @Inject(
            method = "unmount(Lappeng/me/service/helpers/NetworkCraftingProviders;)V",
            at = @At("TAIL")
    )
    private void entropic_research$unmountSecondaryOutputs(@Coerce Object providers, CallbackInfo ci) {
        if (this.patterns == null || this.patterns.isEmpty() || !er$ensureReflection(providers, this.getClass())) {
            return;
        }
        try {
            @SuppressWarnings("unchecked")
            Map<Object, Object> craftableItems = (Map<Object, Object>) er$craftableItemsField.get(providers);
            Object craftableItemsList = er$craftableItemsListField.get(providers);

            for (Object pattern : this.patterns) {
                @SuppressWarnings("unchecked")
                List<Object> outputs = (List<Object>) er$getOutputs.invoke(pattern);
                if (outputs == null || outputs.size() <= 1) {
                    continue;
                }
                Object primary = er$getPrimaryOutput.invoke(pattern);
                Object primaryKey = primary != null ? er$genericStackWhat.invoke(primary) : null;
                Set<Object> seen = new HashSet<>(outputs.size());
                if (primaryKey != null) {
                    seen.add(primaryKey);
                }

                for (Object out : outputs) {
                    if (out == null) {
                        continue;
                    }
                    Object key = er$genericStackWhat.invoke(out);
                    if (key == null || !seen.add(key)) {
                        continue;
                    }
                    er$keyCounterRemove.invoke(craftableItemsList, key, 1L);
                    Object pfk = craftableItems.get(key);
                    if (pfk != null) {
                        @SuppressWarnings("unchecked")
                        Set<Object> pfkPatterns = (Set<Object>) er$pfkPatternsField.get(pfk);
                        Object patternInfo = er$patternInfoCtor.newInstance(pattern, this);
                        pfkPatterns.remove(patternInfo);
                        er$pfkNeedsSortingField.setBoolean(pfk, true);
                        if (pfkPatterns.isEmpty()) {
                            craftableItems.remove(key);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            er$failed = true;
            EntropicResearch.LOGGER.error("[AE2SecondaryOutputsMixin] Failed to unmount secondary pattern outputs", t);
        }
    }

    @Unique
    private static boolean er$ensureReflection(Object providers, Class<?> providerStateClass) {
        if (er$failed) {
            return false;
        }
        if (er$initialized) {
            return true;
        }
        synchronized (AE2SecondaryOutputsMixin.class) {
            if (er$failed) {
                return false;
            }
            if (er$initialized) {
                return true;
            }
            try {
                ClassLoader cl = providers.getClass().getClassLoader();
                Class<?> providersClass = providers.getClass();

                Field ciField = providersClass.getDeclaredField("craftableItems");
                ciField.setAccessible(true);
                Field cilField = providersClass.getDeclaredField("craftableItemsList");
                cilField.setAccessible(true);

                Class<?> pfkClass = Class.forName(
                        "appeng.me.service.helpers.NetworkCraftingProviders$PatternsForKey", false, cl);
                Constructor<?> pfkCtor = pfkClass.getDeclaredConstructor();
                pfkCtor.setAccessible(true);
                Field pfkPatterns = pfkClass.getDeclaredField("patterns");
                pfkPatterns.setAccessible(true);
                Field pfkNeedsSorting = pfkClass.getDeclaredField("needsSorting");
                pfkNeedsSorting.setAccessible(true);

                Class<?> iPatternDetailsClass = Class.forName("appeng.api.crafting.IPatternDetails", false, cl);
                Class<?> patternInfoClass = Class.forName(
                        "appeng.me.service.helpers.NetworkCraftingProviders$PatternInfo", false, cl);
                Constructor<?> piCtor = patternInfoClass.getDeclaredConstructor(iPatternDetailsClass, providerStateClass);
                piCtor.setAccessible(true);

                Method mPrimary = iPatternDetailsClass.getMethod("getPrimaryOutput");
                Method mOutputs = iPatternDetailsClass.getMethod("getOutputs");

                Class<?> gsClass = Class.forName("appeng.api.stacks.GenericStack", false, cl);
                Method mWhat = gsClass.getMethod("what");

                Class<?> aeKeyClass = Class.forName("appeng.api.stacks.AEKey", false, cl);
                Class<?> kcClass = Class.forName("appeng.api.stacks.KeyCounter", false, cl);
                Method mAdd = kcClass.getMethod("add", aeKeyClass, long.class);
                Method mRemove = kcClass.getMethod("remove", aeKeyClass, long.class);

                er$craftableItemsField = ciField;
                er$craftableItemsListField = cilField;
                er$patternsForKeyCtor = pfkCtor;
                er$pfkPatternsField = pfkPatterns;
                er$pfkNeedsSortingField = pfkNeedsSorting;
                er$patternInfoCtor = piCtor;
                er$getPrimaryOutput = mPrimary;
                er$getOutputs = mOutputs;
                er$genericStackWhat = mWhat;
                er$keyCounterAdd = mAdd;
                er$keyCounterRemove = mRemove;
                er$initialized = true;
                return true;
            } catch (Throwable t) {
                er$failed = true;
                EntropicResearch.LOGGER.error("[AE2SecondaryOutputsMixin] Unable to initialize AE2 reflection handles", t);
                return false;
            }
        }
    }
}
