package com.beyondentropy.entropicresearch.compat;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Pont universel FluidHandler (NeoForge {@link Capabilities.FluidHandler#BLOCK}) pour :
 * - le Mana de Botania / Applied Botanical Machinery -> {@code entropic_research:liquid_mana} (1 mB = 1 Mana)
 * - la Source d'Ars Nouveau / Ars Énergistique -> {@code entropic_research:liquid_source} (1 mB = 1 Source)
 *
 * Permet de transporter librement le Mana et la Source avec Pipez (Fluid Pipe),
 * Mekanism (Mechanical Pipe / Fluid Tank), AE2 (Fluid Cells / Buses) et tout autre mod fluide,
 * sans aucune dépendance dure à la compilation et sans jamais écraser un FluidHandler existant
 * (ex. Petal Apothecary / Mechanical Apothecary / Potion Jar).
 */
public final class MagicFluidBridge {
    private static final String BOTANIA_POOL_SOURCE_CAP = "velrondevs.botania.integration.arsnouveau.PoolSourceCap";
    private static final String BOTANIA_SOURCE_MANA_RECEIVER = "velrondevs.botania.integration.arsnouveau.SourceManaReceiver";

    @Nullable
    private static BlockCapability<Object, Direction> botaniaManaCap;
    @Nullable
    private static BlockCapability<Object, Direction> arsSourceCap;

    // Reflection / MethodHandle cache (Botania)
    @Nullable private static Class<?> manaReceiverClass;
    @Nullable private static Class<?> manaPoolClass;
    @Nullable private static Class<?> manaCollectorClass;
    @Nullable private static Class<?> sparkAttachableClass;
    @Nullable private static Class<?> manaPoolBeClass;
    @Nullable private static Class<?> runicAltarBeClass;
    @Nullable private static Class<?> botanicalTileClass;
    @Nullable private static MethodHandle mhGetCurrentMana;
    @Nullable private static MethodHandle mhIsFull;
    @Nullable private static MethodHandle mhReceiveMana;
    @Nullable private static MethodHandle mhPoolGetMaxMana;
    @Nullable private static MethodHandle mhCollectorGetMaxMana;
    @Nullable private static MethodHandle mhSparkGetAvailableSpace;
    @Nullable private static MethodHandle mhRunicGetTargetMana;
    @Nullable private static MethodHandle mhBotanicalActAsMana;

    // Reflection / MethodHandle cache (Ars Nouveau)
    @Nullable private static Class<?> sourceCapClass;
    @Nullable private static Class<?> abstractSourceMachineClass;
    @Nullable private static MethodHandle mhSourceGet;
    @Nullable private static MethodHandle mhSourceGetCapacity;
    @Nullable private static MethodHandle mhSourceCanReceive;
    @Nullable private static MethodHandle mhSourceCanExtract;
    @Nullable private static MethodHandle mhSourceReceive;
    @Nullable private static MethodHandle mhSourceExtract;
    @Nullable private static MethodHandle mhMachineGetSourceStorage;

    private static boolean initialized = false;

    private MagicFluidBridge() {}

    /**
     * Appelé sur {@link RegisterCapabilitiesEvent} à priorité {@code LOWEST} pour envelopper
     * automatiquement tous les blocs Mana (Botania / ABM) et Source (Ars Nouveau / Ars Énergistique)
     * qui n'exposent pas déjà de {@link IFluidHandler}.
     */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        initReflection();
        boolean hasBotania = botaniaManaCap != null || manaReceiverClass != null;
        boolean hasArs = arsSourceCap != null || sourceCapClass != null || abstractSourceMachineClass != null;
        if (!hasBotania && !hasArs) {
            return;
        }

        int manaBlocks = 0;
        int sourceBlocks = 0;

        for (Block block : BuiltInRegistries.BLOCK) {
            // RegisterCapabilitiesEvent étant un IModBusEvent déclenché mod par mod (et certains mods
            // comme common_storage_lib enregistrent un provider générique retournant null sur tous les blocs),
            // on ne filtre PAS via isBlockRegistered(FluidHandler) : NeoForge chaîne les providers et
            // retourne le premier non-null. On cible les EntityBlock des namespaces Botania / Ars et on
            // résout la capability / interface réelle dynamiquement au runtime (retourne null sinon).
            if (!(block instanceof EntityBlock)) {
                continue;
            }

            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            String ns = id.getNamespace();
            String path = id.getPath();

            // Ne jamais intercepter les blocs qui manipulent déjà de vrais fluides (eau, potions, etc.)
            if (path.contains("apothecary") || path.contains("potion") || path.contains("cauldron")) {
                continue;
            }

            boolean isArsNamespace = ns.startsWith("ars");
            boolean isBotaniaNamespace = ns.equals("botania") || ns.contains("botan");

            boolean registeredSource = arsSourceCap != null && event.isBlockRegistered(arsSourceCap, block);
            boolean registeredMana = botaniaManaCap != null && event.isBlockRegistered(botaniaManaCap, block);

            if (hasArs && (isArsNamespace || (registeredSource && !isBotaniaNamespace && !registeredMana))) {
                event.registerBlock(
                        Capabilities.FluidHandler.BLOCK,
                        (level, pos, state, be, side) -> resolveSourceHandler(level, pos, be, side),
                        block
                );
                sourceBlocks++;
            } else if (hasBotania && (isBotaniaNamespace || registeredMana)) {
                event.registerBlock(
                        Capabilities.FluidHandler.BLOCK,
                        (level, pos, state, be, side) -> resolveManaHandler(level, pos, be, side),
                        block
                );
                manaBlocks++;
            }
        }

        EntropicResearch.LOGGER.info(
                "MagicFluidBridge: registered Liquid Mana fluid handler on {} blocks (hasBotania={}) and Liquid Source fluid handler on {} blocks (hasArs={})",
                manaBlocks, hasBotania, sourceBlocks, hasArs
        );
    }

    @SuppressWarnings("unchecked")
    private static void initReflection() {
        if (initialized) {
            return;
        }
        initialized = true;
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();

        // --- Botania Revived (+ Applied Botanical Machinery) ---
        try {
            Class<?> capsClass = Class.forName("velrondevs.botania.api.BotaniaCapabilities");
            Field f = capsClass.getField("MANA_RECEIVER");
            botaniaManaCap = (BlockCapability<Object, Direction>) f.get(null);

            manaReceiverClass = Class.forName("velrondevs.botania.api.mana.ManaReceiver");
            manaPoolClass = Class.forName("velrondevs.botania.api.mana.ManaPool");
            manaCollectorClass = Class.forName("velrondevs.botania.api.mana.ManaCollector");
            sparkAttachableClass = Class.forName("velrondevs.botania.api.mana.spark.SparkAttachable");
            manaPoolBeClass = tryLoadClass("velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity");
            runicAltarBeClass = tryLoadClass("velrondevs.botania.common.block.block_entity.RunicAltarBlockEntity");
            botanicalTileClass = tryLoadClass("appliedbotanicalmachinery.machinery.blocks.base.BotanicalTile");

            mhGetCurrentMana = lookup.findVirtual(manaReceiverClass, "getCurrentMana", MethodType.methodType(int.class));
            mhIsFull = lookup.findVirtual(manaReceiverClass, "isFull", MethodType.methodType(boolean.class));
            mhReceiveMana = lookup.findVirtual(manaReceiverClass, "receiveMana", MethodType.methodType(void.class, int.class));
            mhPoolGetMaxMana = lookup.findVirtual(manaPoolClass, "getMaxMana", MethodType.methodType(int.class));
            mhCollectorGetMaxMana = lookup.findVirtual(manaCollectorClass, "getMaxMana", MethodType.methodType(int.class));
            mhSparkGetAvailableSpace = lookup.findVirtual(sparkAttachableClass, "getAvailableSpaceForMana", MethodType.methodType(int.class));
            if (runicAltarBeClass != null) {
                mhRunicGetTargetMana = tryFindVirtual(lookup, runicAltarBeClass, "getTargetMana", MethodType.methodType(int.class));
            }
            if (botanicalTileClass != null) {
                mhBotanicalActAsMana = tryFindVirtual(lookup, botanicalTileClass, "actAsMana", MethodType.methodType(boolean.class));
            }
        } catch (ClassNotFoundException ignored) {
            botaniaManaCap = null;
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("MagicFluidBridge: Botania reflection failed: {}", t.toString());
            botaniaManaCap = null;
        }

        // --- Ars Nouveau (+ Ars Énergistique) ---
        try {
            Class<?> capsClass = Class.forName("com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry");
            Field f = capsClass.getField("SOURCE_CAPABILITY");
            arsSourceCap = (BlockCapability<Object, Direction>) f.get(null);

            sourceCapClass = Class.forName("com.hollingsworth.arsnouveau.api.source.ISourceCap");
            abstractSourceMachineClass = tryLoadClass("com.hollingsworth.arsnouveau.api.source.AbstractSourceMachine");

            mhSourceGet = lookup.findVirtual(sourceCapClass, "getSource", MethodType.methodType(int.class));
            mhSourceGetCapacity = lookup.findVirtual(sourceCapClass, "getSourceCapacity", MethodType.methodType(int.class));
            mhSourceCanReceive = lookup.findVirtual(sourceCapClass, "canReceive", MethodType.methodType(boolean.class));
            mhSourceCanExtract = lookup.findVirtual(sourceCapClass, "canExtract", MethodType.methodType(boolean.class));
            mhSourceReceive = lookup.findVirtual(sourceCapClass, "receiveSource", MethodType.methodType(int.class, int.class, boolean.class));
            mhSourceExtract = lookup.findVirtual(sourceCapClass, "extractSource", MethodType.methodType(int.class, int.class, boolean.class));
            if (abstractSourceMachineClass != null) {
                Class<?> sourceStorageClass = tryLoadClass("com.hollingsworth.arsnouveau.common.capability.SourceStorage");
                if (sourceStorageClass != null) {
                    mhMachineGetSourceStorage = tryFindVirtual(
                            lookup, abstractSourceMachineClass, "getSourceStorage", MethodType.methodType(sourceStorageClass));
                }
            }
        } catch (ClassNotFoundException ignored) {
            arsSourceCap = null;
        } catch (Throwable t) {
            EntropicResearch.LOGGER.warn("MagicFluidBridge: Ars Nouveau reflection failed: {}", t.toString());
            arsSourceCap = null;
        }
    }

    @Nullable
    private static Class<?> tryLoadClass(String name) {
        try {
            return Class.forName(name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static MethodHandle tryFindVirtual(MethodHandles.Lookup lookup, Class<?> owner, String name, MethodType type) {
        try {
            return lookup.findVirtual(owner, name, type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static IFluidHandler resolveManaHandler(
            Level level,
            BlockPos pos,
            @Nullable BlockEntity be,
            @Nullable Direction side
    ) {
        Object receiver = null;
        if (botaniaManaCap != null) {
            receiver = level.getCapability(botaniaManaCap, pos, side);
            if (receiver == null && side != null) {
                receiver = level.getCapability(botaniaManaCap, pos, null);
            }
        }
        if (receiver == null && be != null && manaReceiverClass != null && manaReceiverClass.isInstance(be)) {
            receiver = be;
        }
        if (receiver == null) {
            return null;
        }
        String className = receiver.getClass().getName();
        if (BOTANIA_SOURCE_MANA_RECEIVER.equals(className)) {
            return null;
        }
        if (botanicalTileClass != null && mhBotanicalActAsMana != null && botanicalTileClass.isInstance(receiver)) {
            try {
                boolean acts = (boolean) mhBotanicalActAsMana.invoke(receiver);
                if (!acts) {
                    return null;
                }
            } catch (Throwable ignored) {
                return null;
            }
        }
        return new ManaFluidHandlerAdapter(receiver);
    }

    @Nullable
    private static IFluidHandler resolveSourceHandler(
            Level level,
            BlockPos pos,
            @Nullable BlockEntity be,
            @Nullable Direction side
    ) {
        Object cap = null;
        if (arsSourceCap != null) {
            cap = level.getCapability(arsSourceCap, pos, side);
            if (cap == null && side != null) {
                cap = level.getCapability(arsSourceCap, pos, null);
            }
        }
        if (cap == null && be != null && sourceCapClass != null && sourceCapClass.isInstance(be)) {
            cap = be;
        }
        if (cap == null && be != null && abstractSourceMachineClass != null
                && mhMachineGetSourceStorage != null && abstractSourceMachineClass.isInstance(be)) {
            try {
                cap = mhMachineGetSourceStorage.invoke(be);
            } catch (Throwable ignored) {
                cap = null;
            }
        }
        if (cap == null || sourceCapClass == null || !sourceCapClass.isInstance(cap)) {
            return null;
        }
        if (BOTANIA_POOL_SOURCE_CAP.equals(cap.getClass().getName())) {
            return null;
        }
        return new SourceFluidHandlerAdapter(cap);
    }

    /**
     * Crée un adaptateur {@link IFluidHandler} pour n'importe quel objet exposant un stockage de Mana
     * (utilisable directement dans les tests unitaires / GameTests).
     */
    public static IFluidHandler wrapManaStorage(ManaBacking backing) {
        return new BackingManaFluidHandler(backing);
    }

    /**
     * Crée un adaptateur {@link IFluidHandler} pour n'importe quel objet exposant un stockage de Source
     * (utilisable directement dans les tests unitaires / GameTests).
     */
    public static IFluidHandler wrapSourceStorage(SourceBacking backing) {
        return new BackingSourceFluidHandler(backing);
    }

    public interface ManaBacking {
        int getCurrentMana();
        int getCapacity();
        int getAvailableSpace();
        boolean isFull();
        boolean canExtract();
        void receiveMana(int delta);
    }

    public interface SourceBacking {
        int getSource();
        int getCapacity();
        boolean canReceive();
        boolean canExtract();
        int receiveSource(int amount, boolean simulate);
        int extractSource(int amount, boolean simulate);
    }

    private static final class BackingManaFluidHandler implements IFluidHandler {
        private final ManaBacking backing;

        private BackingManaFluidHandler(ManaBacking backing) {
            this.backing = backing;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            if (tank != 0) return FluidStack.EMPTY;
            int amt = Math.max(0, backing.getCurrentMana());
            return amt > 0 ? new FluidStack(ERFluids.LIQUID_MANA_SOURCE.get(), amt) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            if (tank != 0) return 0;
            return Math.max(1_000, backing.getCapacity());
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && stack.is(ERFluids.LIQUID_MANA_SOURCE.get());
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !resource.is(ERFluids.LIQUID_MANA_SOURCE.get()) || backing.isFull()) {
                return 0;
            }
            int space = Math.max(0, backing.getAvailableSpace());
            int accepted = Math.min(resource.getAmount(), space);
            if (accepted <= 0) {
                return 0;
            }
            if (action.execute()) {
                backing.receiveMana(accepted);
            }
            return accepted;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !resource.is(ERFluids.LIQUID_MANA_SOURCE.get())) {
                return FluidStack.EMPTY;
            }
            return drain(resource.getAmount(), action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0 || !backing.canExtract()) {
                return FluidStack.EMPTY;
            }
            int current = Math.max(0, backing.getCurrentMana());
            int extracted = Math.min(maxDrain, current);
            if (extracted <= 0) {
                return FluidStack.EMPTY;
            }
            if (action.execute()) {
                backing.receiveMana(-extracted);
            }
            return new FluidStack(ERFluids.LIQUID_MANA_SOURCE.get(), extracted);
        }
    }

    private static final class BackingSourceFluidHandler implements IFluidHandler {
        private final SourceBacking backing;

        private BackingSourceFluidHandler(SourceBacking backing) {
            this.backing = backing;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            if (tank != 0) return FluidStack.EMPTY;
            int amt = Math.max(0, backing.getSource());
            return amt > 0 ? new FluidStack(ERFluids.LIQUID_SOURCE_SOURCE.get(), amt) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            if (tank != 0) return 0;
            return Math.max(0, backing.getCapacity());
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && stack.is(ERFluids.LIQUID_SOURCE_SOURCE.get());
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !resource.is(ERFluids.LIQUID_SOURCE_SOURCE.get()) || !backing.canReceive()) {
                return 0;
            }
            return Math.max(0, backing.receiveSource(resource.getAmount(), action.simulate()));
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !resource.is(ERFluids.LIQUID_SOURCE_SOURCE.get())) {
                return FluidStack.EMPTY;
            }
            return drain(resource.getAmount(), action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0 || !backing.canExtract()) {
                return FluidStack.EMPTY;
            }
            int extracted = Math.max(0, backing.extractSource(maxDrain, action.simulate()));
            return extracted > 0 ? new FluidStack(ERFluids.LIQUID_SOURCE_SOURCE.get(), extracted) : FluidStack.EMPTY;
        }
    }

    /**
     * Adaptateur dynamique {@link IFluidHandler} autour d'un {@code ManaReceiver} Botania / ABM.
     * - 1 mB de {@code entropic_research:liquid_mana} = 1 Mana.
     * - L'extraction (drain) n'est autorisée que sur les conteneurs/spreaders/batteries (Mana Pool,
     *   Fluix Pool, Mana Spreader, Mana Battery) afin de ne jamais vider un autel ou une machine en plein craft.
     */
    private static final class ManaFluidHandlerAdapter implements IFluidHandler {
        private final IFluidHandler delegate;

        private ManaFluidHandlerAdapter(Object receiver) {
            final boolean isPool = manaPoolClass != null && manaPoolClass.isInstance(receiver);
            final boolean isCollector = manaCollectorClass != null && manaCollectorClass.isInstance(receiver);
            final boolean isSpark = sparkAttachableClass != null && sparkAttachableClass.isInstance(receiver);
            final boolean isPoolBe = manaPoolBeClass != null && manaPoolBeClass.isInstance(receiver);
            final boolean isRunicAltar = runicAltarBeClass != null && mhRunicGetTargetMana != null && runicAltarBeClass.isInstance(receiver);
            final String cls = receiver.getClass().getSimpleName();
            final boolean allowExtract = isPoolBe
                    || isCollector
                    || cls.contains("ManaBattery")
                    || cls.contains("ManaStorage")
                    || cls.contains("ManaTank");

            this.delegate = new BackingManaFluidHandler(new ManaBacking() {
                @Override
                public int getCurrentMana() {
                    try {
                        return (int) mhGetCurrentMana.invoke(receiver);
                    } catch (Throwable t) {
                        return 0;
                    }
                }

                @Override
                public int getCapacity() {
                    try {
                        if (isPool) {
                            return Math.max(0, (int) mhPoolGetMaxMana.invoke(receiver));
                        }
                        if (isCollector) {
                            return Math.max(0, (int) mhCollectorGetMaxMana.invoke(receiver));
                        }
                        int cur = Math.max(0, getCurrentMana());
                        if (isSpark) {
                            int sp = Math.max(0, (int) mhSparkGetAvailableSpace.invoke(receiver));
                            return (int) Math.min(Integer.MAX_VALUE, (long) cur + sp);
                        }
                        if (isRunicAltar) {
                            int target = Math.max(0, (int) mhRunicGetTargetMana.invoke(receiver));
                            return Math.max(cur, target);
                        }
                        return isFull() ? cur : (int) Math.min(Integer.MAX_VALUE, (long) cur + 1_000L);
                    } catch (Throwable t) {
                        return 0;
                    }
                }

                @Override
                public int getAvailableSpace() {
                    try {
                        int cur = Math.max(0, getCurrentMana());
                        if (isPool) {
                            int max = Math.max(0, (int) mhPoolGetMaxMana.invoke(receiver));
                            return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, (long) max - cur));
                        }
                        if (isCollector) {
                            int max = Math.max(0, (int) mhCollectorGetMaxMana.invoke(receiver));
                            return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, (long) max - cur));
                        }
                        if (isSpark) {
                            return Math.max(0, (int) mhSparkGetAvailableSpace.invoke(receiver));
                        }
                        if (isRunicAltar) {
                            int target = Math.max(0, (int) mhRunicGetTargetMana.invoke(receiver));
                            return target > 0 ? Math.max(0, target - cur) : 0;
                        }
                        return isFull() ? 0 : 1_000;
                    } catch (Throwable t) {
                        return 0;
                    }
                }

                @Override
                public boolean isFull() {
                    try {
                        return (boolean) mhIsFull.invoke(receiver);
                    } catch (Throwable t) {
                        return true;
                    }
                }

                @Override
                public boolean canExtract() {
                    return allowExtract;
                }

                @Override
                public void receiveMana(int delta) {
                    try {
                        mhReceiveMana.invoke(receiver, delta);
                    } catch (Throwable ignored) {}
                }
            });
        }

        @Override public int getTanks() { return delegate.getTanks(); }
        @Override public FluidStack getFluidInTank(int tank) { return delegate.getFluidInTank(tank); }
        @Override public int getTankCapacity(int tank) { return delegate.getTankCapacity(tank); }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return delegate.isFluidValid(tank, stack); }
        @Override public int fill(FluidStack resource, FluidAction action) { return delegate.fill(resource, action); }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return delegate.drain(resource, action); }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return delegate.drain(maxDrain, action); }
    }

    /**
     * Adaptateur dynamique {@link IFluidHandler} autour d'un {@code ISourceCap} Ars Nouveau / Ars Énergistique.
     * - 1 mB de {@code entropic_research:liquid_source} = 1 Source.
     */
    private static final class SourceFluidHandlerAdapter implements IFluidHandler {
        private final IFluidHandler delegate;

        private SourceFluidHandlerAdapter(Object sourceCap) {
            this.delegate = new BackingSourceFluidHandler(new SourceBacking() {
                @Override
                public int getSource() {
                    try {
                        return (int) mhSourceGet.invoke(sourceCap);
                    } catch (Throwable t) {
                        return 0;
                    }
                }

                @Override
                public int getCapacity() {
                    try {
                        return (int) mhSourceGetCapacity.invoke(sourceCap);
                    } catch (Throwable t) {
                        return 0;
                    }
                }

                @Override
                public boolean canReceive() {
                    try {
                        return (boolean) mhSourceCanReceive.invoke(sourceCap);
                    } catch (Throwable t) {
                        return false;
                    }
                }

                @Override
                public boolean canExtract() {
                    try {
                        return (boolean) mhSourceCanExtract.invoke(sourceCap);
                    } catch (Throwable t) {
                        return false;
                    }
                }

                @Override
                public int receiveSource(int amount, boolean simulate) {
                    try {
                        return (int) mhSourceReceive.invoke(sourceCap, amount, simulate);
                    } catch (Throwable t) {
                        return 0;
                    }
                }

                @Override
                public int extractSource(int amount, boolean simulate) {
                    try {
                        return (int) mhSourceExtract.invoke(sourceCap, amount, simulate);
                    } catch (Throwable t) {
                        return 0;
                    }
                }
            });
        }

        @Override public int getTanks() { return delegate.getTanks(); }
        @Override public FluidStack getFluidInTank(int tank) { return delegate.getFluidInTank(tank); }
        @Override public int getTankCapacity(int tank) { return delegate.getTankCapacity(tank); }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return delegate.isFluidValid(tank, stack); }
        @Override public int fill(FluidStack resource, FluidAction action) { return delegate.fill(resource, action); }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return delegate.drain(resource, action); }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return delegate.drain(maxDrain, action); }
    }
}
