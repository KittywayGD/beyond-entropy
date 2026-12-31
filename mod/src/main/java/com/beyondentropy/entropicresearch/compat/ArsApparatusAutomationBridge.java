package com.beyondentropy.entropicresearch.compat;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Pont d'automatisation 100 % « 1 Pattern Provider AE2, zéro filtre » pour l'Enchanting Apparatus d'Ars Nouveau.
 *
 * Enregistré sur {@link Capabilities.ItemHandler#BLOCK} à priorité {@code HIGHEST} pour
 * {@code ars_nouveau:enchanting_apparatus} :
 * - Expose virtuellement les N {@code ArcanePedestalTile} autour (slots 0..N-1) + le centre de l'Apparatus (slot N),
 *   chacun avec une limite de 1 item (compatible Blocking Mode AE2, LaserIO, Pipez, Hoppers).
 * - Accepte les ingrédients d'une recette dans N'IMPORTE QUEL ORDRE.
 * - Dès que l'ensemble des items présents correspond à une {@code IEnchantingRecipe} (toutes recettes Apparatus :
 *   craft, enchantements, armures, KubeJS), réarrange automatiquement le vrai {@code reagent} au centre et les
 *   autres items sur les piédestaux, puis déclenche le rituel natif {@code attemptCraft(...)}.
 * - À la fin du rituel (via {@code ArsApparatusAutomationMixin}), pousse automatiquement le résultat dans
 *   l'inventaire externe adjacent (ex. ME Pattern Provider), sans jamais pousser vers un bloc Ars Nouveau.
 */
public final class ArsApparatusAutomationBridge {
    public interface AutomationState {
        boolean er$isAutomatedPending();
        void er$setAutomatedPending(boolean pending);
    }

    private static final ResourceLocation ENCHANTING_APPARATUS_ID =
            ResourceLocation.parse("ars_nouveau:enchanting_apparatus");

    private static volatile boolean initialized;
    private static volatile boolean available;

    @Nullable private static Class<?> apparatusTileClass;
    @Nullable private static Class<?> pedestalTileClass;
    @Nullable private static Field isCraftingField;
    @Nullable private static Method getStackMethod;
    @Nullable private static Method setStackMethod;
    @Nullable private static Method updateBlockMethod;
    @Nullable private static Method pedestalListMethod;
    @Nullable private static Method attemptCraftMethod;
    @Nullable private static Constructor<?> recipeInputCtor;
    @Nullable private static Method getRecipeStaticMethod;

    private ArsApparatusAutomationBridge() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        if (!ensureInitialized()) {
            return;
        }
        if (!BuiltInRegistries.BLOCK.containsKey(ENCHANTING_APPARATUS_ID)) {
            return;
        }
        Block block = BuiltInRegistries.BLOCK.get(ENCHANTING_APPARATUS_ID);
        event.registerBlock(
                Capabilities.ItemHandler.BLOCK,
                (level, pos, state, be, side) -> wrap(be),
                block
        );
        EntropicResearch.LOGGER.info(
                "ArsApparatusAutomationBridge: registered smart AE2/automation ItemHandler for ars_nouveau:enchanting_apparatus");
    }

    @Nullable
    public static IItemHandler wrap(@Nullable BlockEntity be) {
        if (be == null || !ensureInitialized() || apparatusTileClass == null || !apparatusTileClass.isInstance(be)) {
            return null;
        }
        return new ApparatusItemHandler(be);
    }

    public static boolean tryAutoArrangeAndCraft(BlockEntity apparatus) {
        if (!ensureInitialized() || apparatusTileClass == null || !apparatusTileClass.isInstance(apparatus)) {
            return false;
        }
        Level level = apparatus.getLevel();
        if (level == null || level.isClientSide()) {
            return false;
        }
        try {
            if (isCrafting(apparatus)) {
                setAutomatedPending(apparatus, false);
                return false;
            }
            List<BlockEntity> pedestals = getPedestals(apparatus);
            ItemStack center = getTileStack(apparatus);

            List<ItemStack> pool = new ArrayList<>();
            if (!center.isEmpty()) {
                pool.add(center.copyWithCount(1));
            }
            for (BlockEntity p : pedestals) {
                ItemStack s = getTileStack(p);
                if (!s.isEmpty()) {
                    pool.add(s.copyWithCount(1));
                }
            }
            if (pool.isEmpty()) {
                setAutomatedPending(apparatus, false);
                return false;
            }

            // 1. Tester d'abord l'arrangement actuel (centre déjà en place)
            if (!center.isEmpty()) {
                List<ItemStack> curPedestals = new ArrayList<>();
                for (BlockEntity p : pedestals) {
                    ItemStack s = getTileStack(p);
                    if (!s.isEmpty()) {
                        curPedestals.add(s.copyWithCount(1));
                    }
                }
                if (matchesAnyRecipe(level, center.copyWithCount(1), curPedestals)) {
                    boolean started = invokeAttemptCraft(apparatus, center);
                    if (started) {
                        setAutomatedPending(apparatus, false);
                    }
                    return started;
                }
            }

            // 2. Chercher quel item du pool est le vrai reagent pour une recette valide
            List<ItemStack> testedReagents = new ArrayList<>();
            for (int i = 0; i < pool.size(); i++) {
                ItemStack candidate = pool.get(i);
                boolean alreadyTested = false;
                for (ItemStack prev : testedReagents) {
                    if (ItemStack.isSameItemSameComponents(prev, candidate)) {
                        alreadyTested = true;
                        break;
                    }
                }
                if (alreadyTested) {
                    continue;
                }
                testedReagents.add(candidate);

                List<ItemStack> rest = new ArrayList<>(pool.size() - 1);
                for (int j = 0; j < pool.size(); j++) {
                    if (j != i) {
                        rest.add(pool.get(j));
                    }
                }
                if (rest.size() > pedestals.size()) {
                    continue;
                }
                if (!matchesAnyRecipe(level, candidate, rest)) {
                    continue;
                }

                // Arrangement trouvé : placer le reagent au centre et le reste sur les piédestaux
                setTileStack(apparatus, candidate.copy());
                for (int pIdx = 0; pIdx < pedestals.size(); pIdx++) {
                    ItemStack target = pIdx < rest.size() ? rest.get(pIdx).copy() : ItemStack.EMPTY;
                    setTileStack(pedestals.get(pIdx), target);
                }

                boolean started = invokeAttemptCraft(apparatus, getTileStack(apparatus));
                if (started) {
                    setAutomatedPending(apparatus, false);
                }
                return started;
            }
            return false;
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[ArsApparatusAutomationBridge] tryAutoArrangeAndCraft failed", t);
            return false;
        }
    }

    /**
     * Pousse automatiquement le résultat terminé vers tout inventaire externe adjacent
     * (ex. ME Pattern Provider, coffre, interface), en ignorant les blocs Ars Nouveau (piédestaux, etc.).
     */
    public static void autoPushResult(BlockEntity apparatus) {
        if (!ensureInitialized() || apparatusTileClass == null || !apparatusTileClass.isInstance(apparatus)) {
            return;
        }
        Level level = apparatus.getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }
        try {
            if (isCrafting(apparatus)) {
                return;
            }
            ItemStack result = getTileStack(apparatus);
            if (result.isEmpty()) {
                return;
            }
            BlockPos pos = apparatus.getBlockPos();
            ItemStack remaining = result.copy();
            for (Direction dir : Direction.values()) {
                if (remaining.isEmpty()) {
                    break;
                }
                BlockPos neighborPos = pos.relative(dir);
                BlockEntity neighborBe = level.getBlockEntity(neighborPos);
                if (neighborBe != null && neighborBe.getClass().getName().startsWith("com.hollingsworth.arsnouveau.")) {
                    continue;
                }
                IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, dir.getOpposite());
                if (handler == null) {
                    continue;
                }
                remaining = ItemHandlerHelper.insertItemStacked(handler, remaining, false);
            }
            if (remaining.getCount() != result.getCount() || remaining.isEmpty() != result.isEmpty()) {
                setTileStack(apparatus, remaining);
            }
        } catch (Throwable t) {
            EntropicResearch.LOGGER.debug("[ArsApparatusAutomationBridge] autoPushResult failed", t);
        }
    }

    private static boolean matchesAnyRecipe(Level level, ItemStack reagent, List<ItemStack> pedestalItems) throws Throwable {
        if (recipeInputCtor == null || getRecipeStaticMethod == null) {
            return false;
        }
        Object input = recipeInputCtor.newInstance(reagent, pedestalItems, null);
        return getRecipeStaticMethod.invoke(null, level, input) != null;
    }

    private static boolean isCrafting(BlockEntity apparatus) throws Throwable {
        return isCraftingField != null && isCraftingField.getBoolean(apparatus);
    }

    private static ItemStack getTileStack(BlockEntity tile) throws Throwable {
        if (getStackMethod == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = (ItemStack) getStackMethod.invoke(tile);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    private static void setTileStack(BlockEntity tile, ItemStack stack) throws Throwable {
        if (setStackMethod != null) {
            setStackMethod.invoke(tile, stack);
        }
        tile.setChanged();
        if (updateBlockMethod != null) {
            updateBlockMethod.invoke(tile);
        }
    }

    private static boolean invokeAttemptCraft(BlockEntity apparatus, ItemStack reagent) throws Throwable {
        return attemptCraftMethod != null && Boolean.TRUE.equals(attemptCraftMethod.invoke(apparatus, reagent, null));
    }

    @SuppressWarnings("unchecked")
    private static List<BlockEntity> getPedestals(BlockEntity apparatus) throws Throwable {
        List<BlockEntity> result = new ArrayList<>();
        Level level = apparatus.getLevel();
        if (level == null || pedestalListMethod == null || pedestalTileClass == null) {
            return result;
        }
        List<BlockPos> positions = (List<BlockPos>) pedestalListMethod.invoke(apparatus);
        if (positions == null || positions.isEmpty()) {
            return result;
        }
        List<BlockPos> sorted = new ArrayList<>(positions);
        sorted.sort(Comparator.comparingInt((BlockPos p) -> p.getY())
                .thenComparingInt(p -> p.getX())
                .thenComparingInt(p -> p.getZ()));
        for (BlockPos p : sorted) {
            BlockEntity be = level.getBlockEntity(p);
            if (be != null && pedestalTileClass.isInstance(be)) {
                result.add(be);
            }
        }
        return result;
    }

    private static boolean isAutomatedPending(BlockEntity apparatus) {
        return apparatus instanceof AutomationState state && state.er$isAutomatedPending();
    }

    private static void setAutomatedPending(BlockEntity apparatus, boolean pending) {
        if (apparatus instanceof AutomationState state) {
            state.er$setAutomatedPending(pending);
        }
    }

    private static boolean ensureInitialized() {
        if (initialized) {
            return available;
        }
        synchronized (ArsApparatusAutomationBridge.class) {
            if (initialized) {
                return available;
            }
            try {
                ClassLoader cl = ArsApparatusAutomationBridge.class.getClassLoader();
                Class<?> appCls = Class.forName(
                        "com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile", false, cl);
                Class<?> pedCls = Class.forName(
                        "com.hollingsworth.arsnouveau.common.block.tile.ArcanePedestalTile", false, cl);
                Class<?> singleCls = Class.forName(
                        "com.hollingsworth.arsnouveau.common.block.tile.SingleItemTile", false, cl);
                Class<?> moddedCls = Class.forName(
                        "com.hollingsworth.arsnouveau.common.block.tile.ModdedTile", false, cl);
                Class<?> inputCls = Class.forName(
                        "com.hollingsworth.arsnouveau.common.crafting.recipes.ApparatusRecipeInput", false, cl);
                Class<?> recipeCls = Class.forName(
                        "com.hollingsworth.arsnouveau.common.crafting.recipes.IEnchantingRecipe", false, cl);

                apparatusTileClass = appCls;
                pedestalTileClass = pedCls;
                isCraftingField = appCls.getField("isCrafting");
                getStackMethod = singleCls.getMethod("getStack");
                setStackMethod = singleCls.getMethod("setStack", ItemStack.class);
                try {
                    updateBlockMethod = moddedCls.getMethod("updateBlock");
                } catch (NoSuchMethodException ignored) {
                    updateBlockMethod = null;
                }
                pedestalListMethod = appCls.getMethod("pedestalList");
                attemptCraftMethod = appCls.getMethod("attemptCraft", ItemStack.class, Player.class);
                recipeInputCtor = inputCls.getConstructor(ItemStack.class, List.class, Player.class);
                getRecipeStaticMethod = recipeCls.getMethod("getRecipe", Level.class, inputCls);
                available = true;
            } catch (Throwable t) {
                available = false;
            }
            initialized = true;
            return available;
        }
    }

    private static final class ApparatusItemHandler implements IItemHandler {
        private final BlockEntity apparatus;

        private ApparatusItemHandler(BlockEntity apparatus) {
            this.apparatus = apparatus;
        }

        private List<BlockEntity> pedestals() {
            try {
                return getPedestals(apparatus);
            } catch (Throwable t) {
                return List.of();
            }
        }

        @Override
        public int getSlots() {
            return pedestals().size() + 1;
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            try {
                List<BlockEntity> peds = pedestals();
                if (slot >= 0 && slot < peds.size()) {
                    return getTileStack(peds.get(slot));
                }
                if (slot == peds.size()) {
                    return getTileStack(apparatus);
                }
            } catch (Throwable ignored) {}
            return ItemStack.EMPTY;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            try {
                if (isCrafting(apparatus)) {
                    return stack;
                }
                List<BlockEntity> peds = pedestals();
                int centerSlot = peds.size();
                if (slot < 0 || slot > centerSlot) {
                    return stack;
                }

                // Ne jamais mélanger de nouveaux ingrédients avec un résultat fini en attente d'extraction
                ItemStack centerStack = getTileStack(apparatus);
                if (!centerStack.isEmpty() && !isAutomatedPending(apparatus) && allPedestalsEmpty(peds)) {
                    return stack;
                }

                BlockEntity target = (slot == centerSlot) ? apparatus : peds.get(slot);
                if (!getTileStack(target).isEmpty()) {
                    return stack;
                }

                ItemStack remainder = stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
                if (!simulate) {
                    setAutomatedPending(apparatus, true);
                    setTileStack(target, stack.copyWithCount(1));
                    tryAutoArrangeAndCraft(apparatus);
                }
                return remainder;
            } catch (Throwable t) {
                return stack;
            }
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }
            try {
                if (isCrafting(apparatus)) {
                    return ItemStack.EMPTY;
                }
                List<BlockEntity> peds = pedestals();
                int centerSlot = peds.size();
                // N'autoriser l'extraction que du résultat final sur le centre quand tous les piédestaux sont vides
                if (slot != centerSlot || isAutomatedPending(apparatus) || !allPedestalsEmpty(peds)) {
                    return ItemStack.EMPTY;
                }
                ItemStack cur = getTileStack(apparatus);
                if (cur.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                int take = Math.min(amount, cur.getCount());
                ItemStack extracted = cur.copyWithCount(take);
                if (!simulate) {
                    ItemStack left = cur.getCount() > take ? cur.copyWithCount(cur.getCount() - take) : ItemStack.EMPTY;
                    setTileStack(apparatus, left);
                }
                return extracted;
            } catch (Throwable t) {
                return ItemStack.EMPTY;
            }
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return !stack.isEmpty();
        }

        private static boolean allPedestalsEmpty(List<BlockEntity> peds) throws Throwable {
            for (BlockEntity p : peds) {
                if (!getTileStack(p).isEmpty()) {
                    return false;
                }
            }
            return true;
        }
    }
}
