package com.beyondentropy.entropicresearch.compat;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.recipe.RecipeCacheInvalidator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Pont dynamique sans dépendance de compilation vers les recettes Draconic Evolution
 * (`draconicevolution:fusion_crafting`) et Re:Avaritia (`avaritia:shaped_table` / `shapeless_table`).
 * Sérialise chaque recette live du RecipeManager via {@link Recipe#CODEC} (avec repli sur
 * {@link Recipe#getIngredients()}) et met en cache par époque de rechargement.
 */
public final class ExternalRecipeBridge {
    private static long cachedEpoch = -1L;
    private static List<FusionEntry> fusionCache = List.of();
    private static List<ExtremeTableEntry> extremeCache = List.of();

    private ExternalRecipeBridge() {}

    public record IngredientReq(Ingredient ingredient, int count, boolean consume) {}

    public record FusionEntry(
            ResourceLocation id,
            List<IngredientReq> requirements,
            ItemStack result,
            long totalEnergy,
            int tier,
            int durationTicks,
            int totalIngredientCount
    ) {
        public int energyPerTick() {
            long perTick = Math.max(1L, (totalEnergy + durationTicks - 1L) / Math.max(1, durationTicks));
            return (int) Math.min(Integer.MAX_VALUE, perTick);
        }
    }

    public record ExtremeTableEntry(
            ResourceLocation id,
            List<IngredientReq> requirements,
            ItemStack result,
            int tier,
            int durationTicks,
            int energyPerTick,
            int totalIngredientCount
    ) {}

    public static synchronized List<FusionEntry> getFusionRecipes(Level level) {
        ensureCache(level);
        return fusionCache;
    }

    public static synchronized List<ExtremeTableEntry> getExtremeTableRecipes(Level level) {
        ensureCache(level);
        return extremeCache;
    }

    /**
     * Collecte directement toutes les recettes Draconic Fusion depuis un {@link RecipeManager}
     * (utilisé côté client par le plugin EMI sans dépendre d'un Level serveur).
     */
    public static List<FusionEntry> collectFusionRecipes(
            RecipeManager manager,
            @Nullable HolderLookup.Provider registries
    ) {
        return collectAll(manager, registries).fusions();
    }

    /**
     * Collecte directement toutes les recettes Re:Avaritia Table depuis un {@link RecipeManager}
     * (utilisé côté client par le plugin EMI sans dépendre d'un Level serveur).
     */
    public static List<ExtremeTableEntry> collectExtremeTableRecipes(
            RecipeManager manager,
            @Nullable HolderLookup.Provider registries
    ) {
        return collectAll(manager, registries).extremes();
    }

    private record CollectedRecipes(List<FusionEntry> fusions, List<ExtremeTableEntry> extremes) {}

    @Nullable
    public static FusionEntry findMatchingFusion(Level level, IItemHandler inv, int inputSlotCount, ItemStack filter) {
        for (FusionEntry entry : getFusionRecipes(level)) {
            if (!filter.isEmpty() && !ItemStack.isSameItem(entry.result(), filter)) {
                continue;
            }
            if (matchesAll(entry.requirements(), inv, inputSlotCount)) {
                return entry;
            }
        }
        return null;
    }

    @Nullable
    public static ExtremeTableEntry findMatchingExtreme(Level level, IItemHandler inv, int inputSlotCount, ItemStack filter) {
        for (ExtremeTableEntry entry : getExtremeTableRecipes(level)) {
            if (!filter.isEmpty() && !ItemStack.isSameItem(entry.result(), filter)) {
                continue;
            }
            if (matchesAll(entry.requirements(), inv, inputSlotCount)) {
                return entry;
            }
        }
        return null;
    }

    public static boolean matchesAll(List<IngredientReq> requirements, IItemHandler inv, int inputSlotCount) {
        return computeMaxBatch(requirements, inv, inputSlotCount, 1) >= 1;
    }

    public static int computeMaxBatch(List<IngredientReq> requirements, IItemHandler inv, int inputSlotCount, int maxLimit) {
        if (requirements.isEmpty() || maxLimit <= 0) {
            return 0;
        }
        int[] remaining = new int[inputSlotCount];
        ItemStack[] stacks = new ItemStack[inputSlotCount];
        for (int i = 0; i < inputSlotCount; i++) {
            ItemStack st = inv.getStackInSlot(i);
            stacks[i] = st;
            remaining[i] = st.getCount();
        }

        int batches = 0;
        for (int b = 0; b < maxLimit; b++) {
            int[] working = remaining.clone();
            boolean ok = true;
            for (IngredientReq req : requirements) {
                int needed = req.count();
                for (int slot = 0; slot < inputSlotCount && needed > 0; slot++) {
                    if (working[slot] <= 0 || stacks[slot].isEmpty()) {
                        continue;
                    }
                    if (req.ingredient().test(stacks[slot])) {
                        int take = Math.min(needed, working[slot]);
                        if (req.consume()) {
                            working[slot] -= take;
                        }
                        needed -= take;
                    }
                }
                if (needed > 0) {
                    ok = false;
                    break;
                }
            }
            if (!ok) {
                break;
            }
            remaining = working;
            batches++;
        }
        return batches;
    }

    public static void consumeRequirements(List<IngredientReq> requirements, IItemHandler inv, int inputSlotCount) {
        for (IngredientReq req : requirements) {
            if (!req.consume()) {
                continue;
            }
            int needed = req.count();
            for (int slot = 0; slot < inputSlotCount && needed > 0; slot++) {
                ItemStack st = inv.getStackInSlot(slot);
                if (!st.isEmpty() && req.ingredient().test(st)) {
                    int take = Math.min(needed, st.getCount());
                    inv.extractItem(slot, take, false);
                    needed -= take;
                }
            }
        }
    }

    private static void ensureCache(Level level) {
        long epoch = RecipeCacheInvalidator.currentEpoch();
        if (cachedEpoch == epoch) {
            return;
        }
        cachedEpoch = epoch;
        CollectedRecipes collected = collectAll(level.getRecipeManager(), level.registryAccess());
        fusionCache = collected.fusions();
        extremeCache = collected.extremes();
        EntropicResearch.LOGGER.info(
                "ExternalRecipeBridge indexed {} Draconic Fusion recipes and {} Avaritia Table recipes.",
                fusionCache.size(),
                extremeCache.size()
        );
    }

    private static CollectedRecipes collectAll(
            RecipeManager manager,
            @Nullable HolderLookup.Provider registries
    ) {
        RegistryOps<JsonElement> ops = registries != null
                ? registries.createSerializationContext(JsonOps.INSTANCE)
                : null;

        List<FusionEntry> fusions = new ArrayList<>();
        List<ExtremeTableEntry> extremes = new ArrayList<>();

        for (RecipeHolder<?> holder : manager.getRecipes()) {
            Recipe<?> recipe = holder.value();
            ResourceLocation serId = BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer());
            if (serId == null) {
                continue;
            }
            String ns = serId.getNamespace();
            String path = serId.getPath();

            if ("draconicevolution".equals(ns) && path.contains("fusion")) {
                FusionEntry parsed = parseFusion(holder.id(), recipe, registries, ops);
                if (parsed != null) {
                    fusions.add(parsed);
                }
            } else if ("avaritia".equals(ns) && path.contains("table") && !path.contains("smithing") && !path.contains("compressor")) {
                ExtremeTableEntry parsed = parseExtremeTable(holder.id(), recipe, registries, ops);
                if (parsed != null) {
                    extremes.add(parsed);
                }
            }
        }

        // Priorise toujours le tier le plus élevé en premier, puis la recette la plus spécifique
        fusions.sort(Comparator.comparingInt(FusionEntry::tier).reversed()
                .thenComparing(Comparator.comparingInt((FusionEntry e) -> e.requirements().size()).reversed())
                .thenComparing(Comparator.comparingInt(FusionEntry::totalIngredientCount).reversed())
                .thenComparing(FusionEntry::id));
        extremes.sort(Comparator.comparingInt(ExtremeTableEntry::tier).reversed()
                .thenComparing(Comparator.comparingInt((ExtremeTableEntry e) -> e.requirements().size()).reversed())
                .thenComparing(Comparator.comparingInt(ExtremeTableEntry::totalIngredientCount).reversed())
                .thenComparing(ExtremeTableEntry::id));

        return new CollectedRecipes(List.copyOf(fusions), List.copyOf(extremes));
    }

    @Nullable
    private static FusionEntry parseFusion(
            ResourceLocation id,
            Recipe<?> recipe,
            @Nullable HolderLookup.Provider registries,
            @Nullable RegistryOps<JsonElement> ops
    ) {
        ItemStack result = safeResult(recipe, registries);
        List<IngredientReq> reqs = new ArrayList<>();
        long totalEnergy = 10_000_000L;
        int tier = 1;
        boolean hasEnergy = false;
        boolean hasTier = false;

        JsonObject json = ops != null ? encodeToJson(recipe, ops) : null;
        if (json != null) {
            if (result.isEmpty() && json.has("result")) {
                result = parseItemStack(json.get("result"), ops);
            }
            if (json.has("totalEnergy")) {
                totalEnergy = Math.max(100_000L, json.get("totalEnergy").getAsLong());
                hasEnergy = true;
            } else if (json.has("total_energy")) {
                totalEnergy = Math.max(100_000L, json.get("total_energy").getAsLong());
                hasEnergy = true;
            } else if (json.has("energy")) {
                totalEnergy = Math.max(100_000L, json.get("energy").getAsLong());
                hasEnergy = true;
            }
            if (json.has("techLevel")) {
                tier = parseFusionTier(json.get("techLevel").getAsString());
                hasTier = true;
            } else if (json.has("tier")) {
                tier = parseFusionTier(json.get("tier").getAsString());
                hasTier = true;
            }

            if (json.has("catalyst")) {
                IngredientReq cat = parseDraconicStackOrIngredient(json.get("catalyst"), ops, true);
                if (cat != null) {
                    reqs.add(cat);
                }
            }
            if (json.has("ingredients") && json.get("ingredients").isJsonArray()) {
                for (JsonElement el : json.getAsJsonArray("ingredients")) {
                    if (el.isJsonObject()) {
                        JsonObject obj = el.getAsJsonObject();
                        boolean consume = !obj.has("consume") || obj.get("consume").getAsBoolean();
                        JsonElement inner = obj.has("ingredient") ? obj.get("ingredient") : obj;
                        IngredientReq ir = parseDraconicStackOrIngredient(inner, ops, consume);
                        if (ir != null) {
                            reqs.add(ir);
                        }
                    } else {
                        IngredientReq ir = parseDraconicStackOrIngredient(el, ops, true);
                        if (ir != null) {
                            reqs.add(ir);
                        }
                    }
                }
            }
        }

        // Complément / repli via l'API live IFusionRecipe (getCatalyst, fusionIngredients, getEnergyCost, getRecipeTier)
        if (!hasEnergy) {
            Long reflectedEnergy = reflectLong(recipe, "getEnergyCost", "totalEnergy", "getTotalEnergy");
            if (reflectedEnergy != null && reflectedEnergy > 0L) {
                totalEnergy = reflectedEnergy;
            }
        }
        if (!hasTier) {
            Object reflectedTier = reflectObject(recipe, "getRecipeTier", "getTier");
            if (reflectedTier != null) {
                tier = parseFusionTier(reflectedTier.toString());
            }
        }
        if (reqs.isEmpty()) {
            Object catObj = reflectObject(recipe, "getCatalyst");
            if (catObj instanceof Ingredient catIng && !catIng.isEmpty()) {
                reqs.add(new IngredientReq(catIng, 1, true));
            }
            Object listObj = reflectObject(recipe, "fusionIngredients");
            if (listObj instanceof List<?> list) {
                for (Object fi : list) {
                    Object ingObj = reflectObject(fi, "get");
                    Object consumeObj = reflectObject(fi, "consume");
                    boolean consume = !(consumeObj instanceof Boolean b) || b;
                    if (ingObj instanceof Ingredient ing && !ing.isEmpty()) {
                        reqs.add(new IngredientReq(ing, 1, consume));
                    }
                }
            }
        }
        if (reqs.isEmpty()) {
            for (Ingredient ing : recipe.getIngredients()) {
                if (!ing.isEmpty()) {
                    reqs.add(new IngredientReq(ing, 1, true));
                }
            }
        }

        if (result.isEmpty() || reqs.isEmpty()) {
            return null;
        }

        List<IngredientReq> merged = mergeRequirements(reqs);
        int totalCount = merged.stream().mapToInt(IngredientReq::count).sum();
        int duration = switch (tier) {
            case 4 -> 260;
            case 3 -> 200;
            case 2 -> 140;
            default -> 100;
        };
        return new FusionEntry(id, merged, result, totalEnergy, tier, duration, totalCount);
    }

    @Nullable
    private static ExtremeTableEntry parseExtremeTable(
            ResourceLocation id,
            Recipe<?> recipe,
            @Nullable HolderLookup.Provider registries,
            @Nullable RegistryOps<JsonElement> ops
    ) {
        ItemStack result = safeResult(recipe, registries);
        List<IngredientReq> reqs = new ArrayList<>();
        int tier = 0;

        JsonObject json = ops != null ? encodeToJson(recipe, ops) : null;
        if (json != null) {
            if (result.isEmpty() && json.has("result")) {
                result = parseItemStack(json.get("result"), ops);
            }
            if (json.has("tier") && json.get("tier").isJsonPrimitive()) {
                tier = json.get("tier").getAsInt();
            }

            if (json.has("pattern") && json.get("pattern").isJsonArray()
                    && json.has("key") && json.get("key").isJsonObject()) {
                JsonArray pat = json.getAsJsonArray("pattern");
                JsonObject keyObj = json.getAsJsonObject("key");
                Map<Character, Integer> counts = new LinkedHashMap<>();
                int maxW = 0;
                int h = pat.size();
                for (JsonElement rowEl : pat) {
                    String row = rowEl.getAsString();
                    maxW = Math.max(maxW, row.length());
                    for (int i = 0; i < row.length(); i++) {
                        char c = row.charAt(i);
                        if (c != ' ') {
                            counts.merge(c, 1, Integer::sum);
                        }
                    }
                }
                if (tier <= 0) {
                    int dim = Math.max(maxW, h);
                    tier = dim <= 3 ? 1 : dim <= 5 ? 2 : dim <= 7 ? 3 : 4;
                }
                for (Map.Entry<Character, Integer> e : counts.entrySet()) {
                    String k = String.valueOf(e.getKey());
                    if (keyObj.has(k)) {
                        Ingredient ing = parseIngredient(keyObj.get(k), ops);
                        if (ing != null && !ing.isEmpty()) {
                            reqs.add(new IngredientReq(ing, e.getValue(), true));
                        }
                    }
                }
            } else if (json.has("ingredients") && json.get("ingredients").isJsonArray()) {
                for (JsonElement el : json.getAsJsonArray("ingredients")) {
                    Ingredient ing = parseIngredient(el, ops);
                    if (ing != null && !ing.isEmpty()) {
                        reqs.add(new IngredientReq(ing, 1, true));
                    }
                }
            }
        }

        // Repli sur getIngredients() (utile pour recettes dynamiques / codecs decode-only)
        if (reqs.isEmpty()) {
            for (Ingredient ing : recipe.getIngredients()) {
                if (!ing.isEmpty()) {
                    reqs.add(new IngredientReq(ing, 1, true));
                }
            }
        }

        if (result.isEmpty() || reqs.isEmpty()) {
            return null;
        }

        List<IngredientReq> merged = mergeRequirements(reqs);
        int totalCount = merged.stream().mapToInt(IngredientReq::count).sum();
        if (tier <= 0) {
            tier = totalCount <= 9 ? 1 : totalCount <= 25 ? 2 : totalCount <= 49 ? 3 : 4;
        }
        int duration = switch (tier) {
            case 1 -> 40;
            case 2 -> 60;
            case 3 -> 80;
            default -> 100;
        };
        int fePerTick = switch (tier) {
            case 1 -> 16_384;
            case 2 -> 65_536;
            case 3 -> 196_608;
            default -> 524_288;
        };
        return new ExtremeTableEntry(id, merged, result, tier, duration, fePerTick, totalCount);
    }

    private static List<IngredientReq> mergeRequirements(List<IngredientReq> raw) {
        // Regroupe les exigences identiques (même liste d'items + même flag consume) pour optimiser le matching
        List<IngredientReq> merged = new ArrayList<>();
        for (IngredientReq req : raw) {
            if (req.ingredient().isEmpty() || req.count() <= 0) {
                continue;
            }
            boolean combined = false;
            for (int i = 0; i < merged.size(); i++) {
                IngredientReq existing = merged.get(i);
                if (existing.consume() == req.consume() && sameIngredient(existing.ingredient(), req.ingredient())) {
                    merged.set(i, new IngredientReq(existing.ingredient(), existing.count() + req.count(), existing.consume()));
                    combined = true;
                    break;
                }
            }
            if (!combined) {
                merged.add(req);
            }
        }
        return List.copyOf(merged);
    }

    private static boolean sameIngredient(Ingredient a, Ingredient b) {
        ItemStack[] ia = a.getItems();
        ItemStack[] ib = b.getItems();
        if (ia.length != ib.length || ia.length == 0) {
            return false;
        }
        for (int i = 0; i < ia.length; i++) {
            if (!ItemStack.isSameItemSameComponents(ia[i], ib[i])) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private static IngredientReq parseDraconicStackOrIngredient(
            JsonElement el,
            RegistryOps<JsonElement> ops,
            boolean consume
    ) {
        if (el == null || el.isJsonNull()) {
            return null;
        }
        if (el.isJsonObject()) {
            JsonObject obj = el.getAsJsonObject();
            int count = obj.has("count") && obj.get("count").isJsonPrimitive()
                    ? Math.max(1, obj.get("count").getAsInt())
                    : 1;

            // Format Draconic Evolution : { "type": "draconicevolution:stack", "count": 4, "items": "mod:id" }
            if (obj.has("items")) {
                Ingredient ing = parseItemOrTagRef(obj.get("items"));
                if (ing != null && !ing.isEmpty()) {
                    return new IngredientReq(ing, count, consume);
                }
            }
            if (obj.has("ingredient")) {
                Ingredient ing = parseIngredient(obj.get("ingredient"), ops);
                if (ing != null && !ing.isEmpty()) {
                    return new IngredientReq(ing, count, consume);
                }
            }
            if (obj.has("item") || obj.has("tag")) {
                Ingredient ing = parseIngredient(obj, ops);
                if (ing != null && !ing.isEmpty()) {
                    return new IngredientReq(ing, count, consume);
                }
            }
        }
        Ingredient ing = parseIngredient(el, ops);
        return (ing != null && !ing.isEmpty()) ? new IngredientReq(ing, 1, consume) : null;
    }

    @Nullable
    private static Ingredient parseItemOrTagRef(JsonElement ref) {
        if (ref.isJsonPrimitive()) {
            String s = ref.getAsString();
            if (s.startsWith("#")) {
                TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(s.substring(1)));
                return Ingredient.of(tag);
            }
            return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(s))
                    .map(Ingredient::of)
                    .orElse(null);
        }
        if (ref.isJsonArray()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (JsonElement e : ref.getAsJsonArray()) {
                if (e.isJsonPrimitive()) {
                    BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(e.getAsString()))
                            .ifPresent(item -> stacks.add(new ItemStack(item)));
                }
            }
            return stacks.isEmpty() ? null : Ingredient.of(stacks.stream());
        }
        return null;
    }

    @Nullable
    private static Ingredient parseIngredient(JsonElement el, RegistryOps<JsonElement> ops) {
        if (el == null || el.isJsonNull()) {
            return null;
        }
        DataResult<Ingredient> parsed = Ingredient.CODEC.parse(ops, el);
        if (parsed.result().isPresent()) {
            return parsed.result().get();
        }
        if (el.isJsonObject()) {
            JsonObject obj = el.getAsJsonObject();
            if (obj.has("item") && obj.get("item").isJsonPrimitive()) {
                return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(obj.get("item").getAsString()))
                        .map(Ingredient::of)
                        .orElse(null);
            }
            if (obj.has("tag") && obj.get("tag").isJsonPrimitive()) {
                TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(obj.get("tag").getAsString()));
                return Ingredient.of(tag);
            }
        }
        return null;
    }

    private static ItemStack parseItemStack(JsonElement el, RegistryOps<JsonElement> ops) {
        DataResult<ItemStack> parsed = ItemStack.CODEC.parse(ops, el);
        if (parsed.result().isPresent()) {
            return parsed.result().get();
        }
        if (el.isJsonObject()) {
            JsonObject obj = el.getAsJsonObject();
            String itemId = obj.has("id") ? obj.get("id").getAsString()
                    : (obj.has("item") ? obj.get("item").getAsString() : null);
            int count = obj.has("count") ? Math.max(1, obj.get("count").getAsInt()) : 1;
            if (itemId != null) {
                return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(itemId))
                        .map(i -> new ItemStack(i, count))
                        .orElse(ItemStack.EMPTY);
            }
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    private static JsonObject encodeToJson(Recipe<?> recipe, RegistryOps<JsonElement> ops) {
        try {
            DataResult<JsonElement> res = Recipe.CODEC.encodeStart(ops, recipe);
            if (res.result().isPresent() && res.result().get().isJsonObject()) {
                return res.result().get().getAsJsonObject();
            }
        } catch (Throwable ignored) {
            // Certains serializers tiers sont decode-only : le repli getIngredients() prend le relais.
        }
        return null;
    }

    private static ItemStack safeResult(Recipe<?> recipe, @Nullable HolderLookup.Provider registries) {
        if (registries == null) {
            return ItemStack.EMPTY;
        }
        try {
            ItemStack st = recipe.getResultItem(registries);
            return st == null ? ItemStack.EMPTY : st.copy();
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    private static int parseFusionTier(String raw) {
        String s = raw.toLowerCase(Locale.ROOT);
        if (s.contains("chaotic")) return 4;
        if (s.contains("draconic")) return 3;
        if (s.contains("wyvern")) return 2;
        return 1;
    }

    @Nullable
    private static Object reflectObject(Object target, String... methodNames) {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                return m.invoke(target);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    @Nullable
    private static Long reflectLong(Object target, String... methodNames) {
        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                Object val = m.invoke(target);
                if (val instanceof Number n) {
                    return n.longValue();
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
