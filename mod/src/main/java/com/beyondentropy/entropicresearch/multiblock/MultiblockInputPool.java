package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.compat.ExternalRecipeBridge;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.IngredientWithCount;
import com.beyondentropy.entropicresearch.recipe.MachineRecipeInput;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Pool d'entrée unifié (items et fluides) pour tous les contrôleurs multiblocks.
 * Agrège en temps réel les slots GUI, le tampon d'automatisation interne et tous les ports
 * d'entrée connectés en ordre de priorité, permettant de matcher et consommer exactement
 * n'importe quelle recette complète sans jamais bloquer ni altérer les ingrédients d'autres recettes.
 */
public final class MultiblockInputPool {
    private MultiblockInputPool() {}

    /**
     * Tranche de slots vivants sur un {@link IItemHandler}.
     */
    public record SlotRange(IItemHandler handler, int startSlot, int endSlotExclusive) {
        public SlotRange {
            startSlot = Math.max(0, startSlot);
            endSlotExclusive = Math.min(handler.getSlots(), Math.max(startSlot, endSlotExclusive));
        }

        public int slotCount() {
            return endSlotExclusive - startSlot;
        }
    }

    /**
     * Vue d'automatisation unifiée pour un contrôleur multiblock :
     * - Slots [0 .. guiInputCount) : slots GUI d'entrée (insertion uniquement)
     * - Slots [guiInputCount .. guiInputCount + autoBufferSlots) : tampon interne 27 slots (insertion uniquement)
     * - Slots [guiInputCount + autoBufferSlots .. total) : slots GUI de sortie (extraction uniquement)
     * Les slots catalyseurs/combustibles éventuels restent totalement inaccessibles.
     */
    public static final class BufferedAutomationItemHandler implements IItemHandler {
        private final ItemStackHandler guiInventory;
        private final int guiInputStart;
        private final int guiInputCount;
        @Nullable
        private final ItemStackHandler autoBuffer;
        private final int autoSlots;
        private final int guiOutputStart;
        private final int guiOutputCount;

        public BufferedAutomationItemHandler(
                ItemStackHandler guiInventory,
                int guiInputStart,
                int guiInputCount,
                @Nullable ItemStackHandler autoBuffer,
                int guiOutputStart,
                int guiOutputCount
        ) {
            this.guiInventory = guiInventory;
            this.guiInputStart = guiInputStart;
            this.guiInputCount = Math.max(0, guiInputCount);
            this.autoBuffer = autoBuffer;
            this.autoSlots = autoBuffer != null ? autoBuffer.getSlots() : 0;
            this.guiOutputStart = guiOutputStart;
            this.guiOutputCount = Math.max(0, guiOutputCount);
        }

        @Override
        public int getSlots() {
            return guiInputCount + autoSlots + guiOutputCount;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot < 0 || slot >= getSlots()) {
                return ItemStack.EMPTY;
            }
            if (slot < guiInputCount) {
                return guiInventory.getStackInSlot(guiInputStart + slot);
            }
            int autoIdx = slot - guiInputCount;
            if (autoIdx < autoSlots && autoBuffer != null) {
                return autoBuffer.getStackInSlot(autoIdx);
            }
            int outIdx = autoIdx - autoSlots;
            return guiInventory.getStackInSlot(guiOutputStart + outIdx);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || slot < 0 || slot >= guiInputCount + autoSlots) {
                return stack;
            }
            if (slot < guiInputCount) {
                return guiInventory.insertItem(guiInputStart + slot, stack, simulate);
            }
            int autoIdx = slot - guiInputCount;
            return autoBuffer != null ? autoBuffer.insertItem(autoIdx, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            int outBegin = guiInputCount + autoSlots;
            if (amount <= 0 || slot < outBegin || slot >= outBegin + guiOutputCount) {
                return ItemStack.EMPTY;
            }
            return guiInventory.extractItem(guiOutputStart + (slot - outBegin), amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            if (slot < 0 || slot >= getSlots()) {
                return 0;
            }
            if (slot < guiInputCount) {
                return guiInventory.getSlotLimit(guiInputStart + slot);
            }
            int autoIdx = slot - guiInputCount;
            if (autoIdx < autoSlots && autoBuffer != null) {
                return autoBuffer.getSlotLimit(autoIdx);
            }
            int outIdx = autoIdx - autoSlots;
            return guiInventory.getSlotLimit(guiOutputStart + outIdx);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot < 0 || slot >= guiInputCount + autoSlots) {
                return false;
            }
            if (slot < guiInputCount) {
                return guiInventory.isItemValid(guiInputStart + slot, stack);
            }
            int autoIdx = slot - guiInputCount;
            return autoBuffer != null && autoBuffer.isItemValid(autoIdx, stack);
        }
    }

    /**
     * Pool unifié d'items couvrant en priorité :
     * 1. Slots GUI d'entrée du contrôleur
     * 2. Tampon d'automatisation interne (27 slots)
     * 3. Tous les ports {@code ITEM_INPUT} chargés de la structure
     */
    public static final class ItemPool {
        public record Entry(ItemStack template, int totalCount) {}

        private final List<SlotRange> ranges;
        private final List<Entry> entries;

        private ItemPool(List<SlotRange> ranges, List<Entry> entries) {
            this.ranges = ranges;
            this.entries = entries;
        }

        public static ItemPool collect(
                @Nullable Level level,
                @Nullable ItemStackHandler guiInventory,
                int guiStart,
                int guiEndExclusive,
                @Nullable ItemStackHandler autoBuffer,
                List<BlockPos> portPositions
        ) {
            List<SlotRange> ranges = new ArrayList<>();
            if (guiInventory != null && guiEndExclusive > guiStart) {
                ranges.add(new SlotRange(guiInventory, guiStart, guiEndExclusive));
            }
            if (autoBuffer != null && autoBuffer.getSlots() > 0) {
                ranges.add(new SlotRange(autoBuffer, 0, autoBuffer.getSlots()));
            }
            if (level != null) {
                for (BlockPos p : portPositions) {
                    if (level.isLoaded(p) && level.getBlockEntity(p) instanceof MultiblockPortBlockEntity port
                            && port.getMode() == MultiblockPortBlockEntity.PortMode.ITEM_INPUT) {
                        ItemStackHandler portInv = port.getInternalInventory();
                        if (portInv.getSlots() > 0) {
                            ranges.add(new SlotRange(portInv, 0, portInv.getSlots()));
                        }
                    }
                }
            }
            return fromRanges(ranges);
        }

        public static ItemPool fromRanges(List<SlotRange> ranges) {
            List<ItemStack> templates = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            for (SlotRange range : ranges) {
                for (int slot = range.startSlot(); slot < range.endSlotExclusive(); slot++) {
                    ItemStack stack = range.handler().getStackInSlot(slot);
                    if (stack.isEmpty()) {
                        continue;
                    }
                    int existingIdx = -1;
                    for (int i = 0; i < templates.size(); i++) {
                        if (ItemStack.isSameItemSameComponents(templates.get(i), stack)) {
                            existingIdx = i;
                            break;
                        }
                    }
                    if (existingIdx >= 0) {
                        long sum = (long) counts.get(existingIdx) + stack.getCount();
                        counts.set(existingIdx, (int) Math.min(Integer.MAX_VALUE, sum));
                    } else {
                        templates.add(stack.copyWithCount(1));
                        counts.add(stack.getCount());
                    }
                }
            }
            List<Entry> entries = new ArrayList<>(templates.size());
            for (int i = 0; i < templates.size(); i++) {
                entries.add(new Entry(templates.get(i), counts.get(i)));
            }
            return new ItemPool(List.copyOf(ranges), List.copyOf(entries));
        }

        public boolean isEmpty() {
            return entries.isEmpty();
        }

        public List<Entry> entries() {
            return entries;
        }

        public MachineRecipeInput toAggregatedMachineInput() {
            if (entries.isEmpty()) {
                return new MachineRecipeInput(List.of());
            }
            List<ItemStack> stacks = new ArrayList<>(entries.size());
            for (Entry e : entries) {
                stacks.add(e.template().copyWithCount(e.totalCount()));
            }
            return new MachineRecipeInput(stacks);
        }

        /**
         * Appariement biparti exact par backtracking sur les entrées agrégées.
         * Gère les tags qui se chevauchent, les tags répartis sur plusieurs items et plusieurs exigences partageant un même item.
         */
        public boolean matchesInputs(List<IngredientWithCount> reqs) {
            return createVirtualReservation().reserveMax(reqs, 1) >= 1;
        }

        /**
         * Calcule le nombre maximal d'exécutions parallèles (0..maxParallel) supportées par ce pool.
         * Utilise une réservation virtuelle incrémentale afin de gérer proprement les tags répartis
         * sur plusieurs items distincts (ex. charbon + charbon de bois) et les ingrédients qui se chevauchent.
         */
        public int computeMaxItemBatch(List<IngredientWithCount> reqs, int maxParallel) {
            return createVirtualReservation().reserveMax(reqs, maxParallel);
        }

        /**
         * Crée un compteur virtuel mutable sur ce pool permettant de planifier plusieurs recettes
         * différentes en parallèle (jusqu'à {@code maxParallel} crafts cumulés) sans toucher aux slots vivants.
         */
        public VirtualReservation createVirtualReservation() {
            return new VirtualReservation(entries);
        }

        public static final class VirtualReservation {
            private final List<Entry> entries;
            private final int[] remaining;

            private VirtualReservation(List<Entry> entries) {
                this.entries = entries;
                this.remaining = new int[entries.size()];
                for (int i = 0; i < entries.size(); i++) {
                    this.remaining[i] = entries.get(i).totalCount();
                }
            }

            /**
             * Réserve virtuellement jusqu'à {@code maxCount} exécutions de {@code reqs} dans le stock restant.
             * Décrémente le stock virtuel uniquement pour les exécutions complètes réussies.
             */
            public int reserveMax(List<IngredientWithCount> reqs, int maxCount) {
                if (maxCount <= 0) {
                    return 0;
                }
                if (reqs.isEmpty()) {
                    return maxCount;
                }
                if (entries.isEmpty()) {
                    return 0;
                }
                int reserved = 0;
                for (int c = 0; c < maxCount; c++) {
                    if (!reserveSingle(reqs)) {
                        break;
                    }
                    reserved++;
                }
                return reserved;
            }

            private boolean reserveSingle(List<IngredientWithCount> reqs) {
                int[] working = remaining.clone();
                if (!reserveReq(reqs, 0, working)) {
                    return false;
                }
                System.arraycopy(working, 0, remaining, 0, remaining.length);
                return true;
            }

            private boolean reserveReq(List<IngredientWithCount> reqs, int reqIdx, int[] available) {
                if (reqIdx >= reqs.size()) {
                    return true;
                }
                IngredientWithCount req = reqs.get(reqIdx);
                int needed = req.count();
                // Voie rapide : une seule entrée suffit (cas majoritaire + backtrack exact pour chevauchements)
                for (int i = 0; i < entries.size(); i++) {
                    if (available[i] >= needed && req.ingredient().test(entries.get(i).template())) {
                        available[i] -= needed;
                        if (reserveReq(reqs, reqIdx + 1, available)) {
                            return true;
                        }
                        available[i] += needed;
                    }
                }
                // Repli multi-entrées (ex. tag satisfait en combinant 2 items différents du même tag)
                int[] snapshot = available.clone();
                int left = needed;
                for (int i = 0; i < entries.size() && left > 0; i++) {
                    if (available[i] > 0 && req.ingredient().test(entries.get(i).template())) {
                        int take = Math.min(left, available[i]);
                        available[i] -= take;
                        left -= take;
                    }
                }
                if (left == 0 && reserveReq(reqs, reqIdx + 1, available)) {
                    return true;
                }
                System.arraycopy(snapshot, 0, available, 0, available.length);
                return false;
            }

            /**
             * Réserve virtuellement jusqu'à {@code maxCount} exécutions d'une recette externe
             * (Draconic Fusion / Re:Avaritia Extreme Table), en respectant le drapeau {@code consume}.
             */
            public int reserveExternalMax(List<ExternalRecipeBridge.IngredientReq> reqs, int maxCount) {
                if (maxCount <= 0 || reqs.isEmpty() || entries.isEmpty()) {
                    return 0;
                }
                int reserved = 0;
                for (int c = 0; c < maxCount; c++) {
                    int[] working = remaining.clone();
                    boolean ok = true;
                    for (ExternalRecipeBridge.IngredientReq req : reqs) {
                        int needed = req.count();
                        for (int i = 0; i < entries.size() && needed > 0; i++) {
                            if (working[i] <= 0) continue;
                            if (req.ingredient().test(entries.get(i).template())) {
                                int take = Math.min(needed, working[i]);
                                if (req.consume()) {
                                    working[i] -= take;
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
                    System.arraycopy(working, 0, remaining, 0, remaining.length);
                    reserved++;
                }
                return reserved;
            }
        }

        /**
         * Trouve un appariement exact et consomme UNIQUEMENT les quantités correspondantes dans les slots
         * vivants en ordre de priorité (GUI -> tampon interne -> ports ITEM_INPUT).
         * Tous les items d'autres recettes restent 100 % intacts.
         */
        public boolean consumeInputs(List<IngredientWithCount> reqs) {
            if (reqs.isEmpty()) {
                return true;
            }
            VirtualReservation reservation = createVirtualReservation();
            if (reservation.reserveMax(reqs, 1) < 1) {
                return false;
            }
            for (int eIdx = 0; eIdx < entries.size(); eIdx++) {
                int remaining = entries.get(eIdx).totalCount() - reservation.remaining[eIdx];
                if (remaining <= 0) {
                    continue;
                }
                ItemStack targetTemplate = entries.get(eIdx).template();
                for (SlotRange range : ranges) {
                    if (remaining <= 0) {
                        break;
                    }
                    IItemHandler handler = range.handler();
                    for (int slot = range.startSlot(); slot < range.endSlotExclusive() && remaining > 0; slot++) {
                        ItemStack stack = handler.getStackInSlot(slot);
                        if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, targetTemplate)) {
                            int take = Math.min(remaining, stack.getCount());
                            ItemStack extracted = handler.extractItem(slot, take, false);
                            remaining -= extracted.getCount();
                        }
                    }
                }
            }
            return true;
        }

        /**
         * Retourne une vue {@link IItemHandler} séquentielle couvrant tous les slots vivants
         * en ordre de priorité (utilisé par {@code ExternalRecipeBridge}).
         */
        public IItemHandler asCombinedInputHandler() {
            return new CombinedRangeItemHandler(ranges);
        }

        private static final class CombinedRangeItemHandler implements IItemHandler {
            private final List<SlotRange> ranges;
            private final int[] rangeOffsets;
            private final int totalSlots;

            private CombinedRangeItemHandler(List<SlotRange> ranges) {
                this.ranges = ranges;
                this.rangeOffsets = new int[ranges.size()];
                int acc = 0;
                for (int i = 0; i < ranges.size(); i++) {
                    this.rangeOffsets[i] = acc;
                    acc += ranges.get(i).slotCount();
                }
                this.totalSlots = acc;
            }

            private int findRangeIndex(int slot) {
                if (slot < 0 || slot >= totalSlots) {
                    return -1;
                }
                for (int i = 0; i < ranges.size(); i++) {
                    int nextOffset = (i + 1 < ranges.size()) ? rangeOffsets[i + 1] : totalSlots;
                    if (slot < nextOffset) {
                        return i;
                    }
                }
                return -1;
            }

            @Override
            public int getSlots() {
                return totalSlots;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                int idx = findRangeIndex(slot);
                if (idx < 0) return ItemStack.EMPTY;
                SlotRange r = ranges.get(idx);
                return r.handler().getStackInSlot(r.startSlot() + (slot - rangeOffsets[idx]));
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                int idx = findRangeIndex(slot);
                if (idx < 0) return stack;
                SlotRange r = ranges.get(idx);
                return r.handler().insertItem(r.startSlot() + (slot - rangeOffsets[idx]), stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                int idx = findRangeIndex(slot);
                if (idx < 0) return ItemStack.EMPTY;
                SlotRange r = ranges.get(idx);
                return r.handler().extractItem(r.startSlot() + (slot - rangeOffsets[idx]), amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                int idx = findRangeIndex(slot);
                if (idx < 0) return 0;
                SlotRange r = ranges.get(idx);
                return r.handler().getSlotLimit(r.startSlot() + (slot - rangeOffsets[idx]));
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                int idx = findRangeIndex(slot);
                if (idx < 0) return false;
                SlotRange r = ranges.get(idx);
                return r.handler().isItemValid(r.startSlot() + (slot - rangeOffsets[idx]), stack);
            }
        }
    }

    /**
     * Pool unifié de fluides couvrant en priorité :
     * 1. Cuves GUI d'entrée du contrôleur
     * 2. Cuves internes d'automatisation (4 cuves)
     * 3. Toutes les cuves des ports {@code FLUID_INPUT} chargés de la structure
     */
    public static final class FluidPool {
        public record Entry(FluidStack template, int totalAmount) {}

        private final List<FluidTank> backingTanks;
        private final List<Entry> entries;

        private FluidPool(List<FluidTank> backingTanks, List<Entry> entries) {
            this.backingTanks = backingTanks;
            this.entries = entries;
        }

        public static FluidPool collect(
                @Nullable Level level,
                List<FluidTank> guiInputTanks,
                List<FluidTank> autoInputTanks,
                List<BlockPos> portPositions
        ) {
            List<FluidTank> tanks = new ArrayList<>(guiInputTanks.size() + autoInputTanks.size() + 6);
            tanks.addAll(guiInputTanks);
            tanks.addAll(autoInputTanks);
            if (level != null) {
                for (BlockPos p : portPositions) {
                    if (level.isLoaded(p) && level.getBlockEntity(p) instanceof FluidPortBlockEntity fp
                            && fp.getMode() == FluidPortBlockEntity.FluidPortMode.FLUID_INPUT) {
                        tanks.addAll(fp.getInternalTanks());
                    }
                }
            }
            return fromTanks(tanks);
        }

        public static FluidPool fromTanks(List<FluidTank> tanks) {
            List<FluidStack> templates = new ArrayList<>();
            List<Integer> amounts = new ArrayList<>();
            for (FluidTank tank : tanks) {
                FluidStack stack = tank.getFluid();
                if (stack.isEmpty()) {
                    continue;
                }
                int existingIdx = -1;
                for (int i = 0; i < templates.size(); i++) {
                    if (FluidStack.isSameFluidSameComponents(templates.get(i), stack)) {
                        existingIdx = i;
                        break;
                    }
                }
                if (existingIdx >= 0) {
                    long sum = (long) amounts.get(existingIdx) + stack.getAmount();
                    amounts.set(existingIdx, (int) Math.min(Integer.MAX_VALUE, sum));
                } else {
                    templates.add(stack.copyWithAmount(1));
                    amounts.add(stack.getAmount());
                }
            }
            List<Entry> entries = new ArrayList<>(templates.size());
            for (int i = 0; i < templates.size(); i++) {
                entries.add(new Entry(templates.get(i), amounts.get(i)));
            }
            return new FluidPool(List.copyOf(tanks), List.copyOf(entries));
        }

        public boolean isEmpty() {
            return entries.isEmpty();
        }

        public List<Entry> entries() {
            return entries;
        }

        public boolean matchesFluids(List<FluidStack> reqs) {
            if (reqs.isEmpty()) {
                return true;
            }
            if (entries.isEmpty()) {
                for (FluidStack req : reqs) {
                    if (!req.isEmpty()) {
                        return false;
                    }
                }
                return true;
            }
            int[] available = new int[entries.size()];
            for (int i = 0; i < entries.size(); i++) {
                available[i] = entries.get(i).totalAmount();
            }
            for (FluidStack req : reqs) {
                if (req.isEmpty()) {
                    continue;
                }
                int matchIdx = findEntryIndex(req);
                if (matchIdx < 0 || available[matchIdx] < req.getAmount()) {
                    return false;
                }
                available[matchIdx] -= req.getAmount();
            }
            return true;
        }

        public int computeMaxFluidBatch(List<FluidStack> reqs, int maxParallel) {
            return createVirtualReservation().maxSupported(reqs, maxParallel);
        }

        /**
         * Crée un compteur virtuel mutable sur ce pool fluide pour la planification parallèle multi-recettes.
         */
        public VirtualReservation createVirtualReservation() {
            return new VirtualReservation(entries);
        }

        public static final class VirtualReservation {
            private final List<Entry> entries;
            private final int[] remaining;

            private VirtualReservation(List<Entry> entries) {
                this.entries = entries;
                this.remaining = new int[entries.size()];
                for (int i = 0; i < entries.size(); i++) {
                    this.remaining[i] = entries.get(i).totalAmount();
                }
            }

            public int maxSupported(List<FluidStack> reqs, int maxCount) {
                if (maxCount <= 0) {
                    return 0;
                }
                if (reqs.isEmpty()) {
                    return maxCount;
                }
                List<FluidStack> groupedTemplates = new ArrayList<>();
                List<Long> groupedNeeded = new ArrayList<>();
                for (FluidStack req : reqs) {
                    if (req.isEmpty()) {
                        continue;
                    }
                    int idx = -1;
                    for (int i = 0; i < groupedTemplates.size(); i++) {
                        if (FluidStack.isSameFluidSameComponents(groupedTemplates.get(i), req)) {
                            idx = i;
                            break;
                        }
                    }
                    if (idx >= 0) {
                        groupedNeeded.set(idx, groupedNeeded.get(idx) + req.getAmount());
                    } else {
                        groupedTemplates.add(req);
                        groupedNeeded.add((long) req.getAmount());
                    }
                }
                int max = maxCount;
                for (int i = 0; i < groupedTemplates.size(); i++) {
                    int entryIdx = findIndex(groupedTemplates.get(i));
                    if (entryIdx < 0) {
                        return 0;
                    }
                    long needed = Math.max(1L, groupedNeeded.get(i));
                    long supported = remaining[entryIdx] / needed;
                    max = (int) Math.min(max, supported);
                    if (max <= 0) {
                        return 0;
                    }
                }
                return max;
            }

            public void commit(List<FluidStack> reqs, int count) {
                if (count <= 0 || reqs.isEmpty()) {
                    return;
                }
                for (FluidStack req : reqs) {
                    if (req.isEmpty()) {
                        continue;
                    }
                    int entryIdx = findIndex(req);
                    if (entryIdx >= 0) {
                        long drain = (long) req.getAmount() * count;
                        remaining[entryIdx] = (int) Math.max(0L, remaining[entryIdx] - drain);
                    }
                }
            }

            private int findIndex(FluidStack target) {
                for (int i = 0; i < entries.size(); i++) {
                    if (FluidStack.isSameFluidSameComponents(entries.get(i).template(), target)) {
                        return i;
                    }
                }
                return -1;
            }
        }

        /**
         * Draine UNIQUEMENT les quantités de fluides requises dans les cuves vivantes en ordre de
         * priorité (GUI -> cuves internes d'automatisation -> ports FLUID_INPUT).
         * Tous les fluides d'autres recettes restent intacts.
         */
        public void drainFluids(List<FluidStack> reqs) {
            for (FluidStack req : reqs) {
                if (req.isEmpty()) {
                    continue;
                }
                int remaining = req.getAmount();
                for (FluidTank tank : backingTanks) {
                    if (remaining <= 0) {
                        break;
                    }
                    FluidStack present = tank.getFluid();
                    if (!present.isEmpty() && FluidStack.isSameFluidSameComponents(present, req)) {
                        FluidStack drained = tank.drain(remaining, IFluidHandler.FluidAction.EXECUTE);
                        remaining -= drained.getAmount();
                    }
                }
            }
        }

        /**
         * Retourne des cuves virtuelles agrégées (une par fluide distinct présent) pour
         * {@link RecipeDiagnostics} et {@code IMultiblockRecipe#firstMissingFluid}.
         */
        public List<FluidTank> asAggregatedVirtualTanks() {
            if (entries.isEmpty()) {
                return List.of();
            }
            List<FluidTank> virtual = new ArrayList<>(entries.size());
            for (Entry e : entries) {
                FluidTank t = new FluidTank(Math.max(1, e.totalAmount()));
                t.setFluid(e.template().copyWithAmount(e.totalAmount()));
                virtual.add(t);
            }
            return virtual;
        }

        private int findEntryIndex(FluidStack target) {
            for (int i = 0; i < entries.size(); i++) {
                if (FluidStack.isSameFluidSameComponents(entries.get(i).template(), target)) {
                    return i;
                }
            }
            return -1;
        }
    }
}
