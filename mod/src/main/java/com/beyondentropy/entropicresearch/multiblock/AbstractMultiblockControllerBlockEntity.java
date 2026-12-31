package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.ERConfig;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.upgrade.MachineUpgradeContainer;
import com.beyondentropy.entropicresearch.multiblock.port.EnergyPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.FluidPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.MultiblockPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.RedstonePortBlockEntity;
import com.beyondentropy.entropicresearch.recipe.ChanceOutput;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Socle commun à tous les contrôleurs multiblocks d'Entropic Research (Phase A.5).
 * Centralise validation périodique, grade structurel, énergie mutualisée, synchronisation ports
 * multi-items / multi-fluides, auto-push AE2, upgrades et persistance NBT 100 % rétrocompatible.
 */
public abstract class AbstractMultiblockControllerBlockEntity extends BlockEntity implements IMultiblockController {
    protected static final int STRUCTURE_CHECK_INTERVAL = 40;

    protected boolean formed = false;
    protected boolean chunksUnloaded = false;
    protected int checkCooldown = 0;
    protected List<BlockPos> structurePositions = List.of();
    protected Set<BlockPos> structurePosSet = Set.of();
    protected List<BlockPos> portPositions = List.of();
    protected StructuralTier structuralTier = StructuralTier.NONE;

    protected int progress = 0;
    protected int maxProgress = 0;
    protected int activeBatch = 1;
    protected int cachedEnergyPct = 0;
    protected MachineState machineState = MachineState.IDLE;
    /** Cause du blocage quand aucune recette ne démarre. Non persisté : recalculé au chargement. */
    @Nullable
    protected MachineDiagnosis diagnosis;
    protected final MachineUpgradeContainer upgrades = new MachineUpgradeContainer();

    protected boolean recipeDirty = true;
    protected long cachedEpoch = -1L;

    // --- Synchronisation client légère & animation fluide 60 FPS partagée pour tous les multiblocks ---
    public static final int MAX_DISPLAY_ITEMS = 6;
    public static final int DEFAULT_BURST_TICKS = 30;

    protected int serverBurstCounter = 0;
    protected boolean bootComplete = false;
    protected int bootTicks = 0;
    private int clientSyncTicker = 0;
    private boolean lastSyncedFormed = false;
    private boolean lastSyncedBootComplete = false;
    private MachineState lastSyncedState = MachineState.IDLE;
    private StructuralTier lastSyncedTier = StructuralTier.NONE;
    private int lastSyncedItemHash = 0;
    @Nullable
    private MachineDiagnosis lastSyncedDiagnosis;

    protected final ItemStack[] clientDisplayItems = new ItemStack[] {
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY
    };
    protected int clientDisplayItemCount = 0;
    protected float clientSpinAngle = 0.0f;
    protected float prevClientSpinAngle = 0.0f;
    protected float clientIntensity = 0.0f;
    protected float prevClientIntensity = 0.0f;
    protected int clientBurstTicks = 0;
    protected int prevClientBurstTicks = 0;
    protected int clientBootTicks = 0;
    protected int prevClientBootTicks = 0;
    protected int lastSeenBurstCounter = 0;
    private boolean clientVisualInitialized = false;
    private boolean clientCacheLocked = false;

    protected AbstractMultiblockControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean isFormed() {
        return formed;
    }

    @Override
    public boolean isBooting() {
        return formed && !bootComplete;
    }

    public boolean isBootComplete() {
        return formed && bootComplete;
    }

    @Override
    public int getBootPercent() {
        if (!formed) return 0;
        if (bootComplete) return 100;
        int dur = Math.max(1, getBootDurationTicks());
        return Mth.clamp((bootTicks * 100) / dur, 0, 99);
    }

    public int getBootDurationTicks() {
        return switch (getMultiblockId()) {
            case "entropy_reverser" -> 100;
            case "quantum_stabilizer" -> 90;
            case "particle_accelerator", "fusion_chamber", "exotic_matter_forge", "extreme_assembler" -> 80;
            default -> 60;
        };
    }

    public float getBootProgress(float partialTick) {
        if (!formed) return 0.0f;
        if (bootComplete) return 1.0f;
        int dur = Math.max(1, getBootDurationTicks());
        return Mth.clamp(Mth.lerp(partialTick, prevClientBootTicks, clientBootTicks) / (float) dur, 0.0f, 1.0f);
    }

    @Override
    public StructuralTier getStructuralTier() {
        return structuralTier;
    }

    @Override
    public int getProgress() {
        return progress;
    }

    @Override
    public int getMaxProgress() {
        return maxProgress;
    }

    @Override
    public MachineState getMachineState() {
        return machineState;
    }

    @Nullable
    public MachineDiagnosis getDiagnosis() {
        return diagnosis;
    }

    @Override
    public void appendJadeData(CompoundTag tag) {
        IMultiblockController.super.appendJadeData(tag);
        if (diagnosis != null && level != null) {
            tag.put("er_diagnosis", diagnosis.save(level.registryAccess()));
        }
    }

    @Override
    public MachineUpgradeContainer getUpgrades() {
        return upgrades;
    }

    @Override
    public void onUpgradesChanged() {
        this.recipeDirty = true;
        setChanged();
    }

    public void markRecipeDirty() {
        this.recipeDirty = true;
    }

    public boolean hasUnloadedChunks() {
        return chunksUnloaded;
    }

    @Nullable
    protected MultiblockPattern getLegacyPattern() {
        return null;
    }

    @Override
    public MultiblockPattern.ValidationResult validateStructure(Level level, BlockState state) {
        boolean wasFormed = this.formed;
        Direction facing = state.getValue(AbstractMachineBlock.FACING);
        MultiblockPattern.ValidationResult result = getPattern().validate(level, worldPosition, facing);

        // Si un chunk requis n'est pas chargé : suspendre proprement sans déformer ni rien détruire
        if (result.chunksUnloaded()) {
            this.chunksUnloaded = true;
            this.diagnosis = new MachineDiagnosis(List.of(MachineDiagnosis.chunksUnloaded(result.unloadedChunkCount())));
            this.checkCooldown = STRUCTURE_CHECK_INTERVAL;
            if (this.formed && !level.isClientSide) {
                updateState(level, worldPosition, state, MachineState.PAUSED, false);
                syncVisualStateToClient();
            }
            return result;
        }

        // Compatibilité mondes existants : si le nouveau pattern échoue mais un ancien pattern est reconnu
        if (!result.valid()) {
            MultiblockPattern legacy = getLegacyPattern();
            if (legacy != null) {
                MultiblockPattern.ValidationResult legacyResult = legacy.validate(level, worldPosition, facing);
                if (legacyResult.valid()) {
                    result = legacyResult;
                }
            }
        }

        this.chunksUnloaded = false;
        if (this.diagnosis != null
                && this.diagnosis.problems().size() == 1
                && this.diagnosis.problems().getFirst().cause() == MachineDiagnosis.Cause.CHUNKS_UNLOADED) {
            this.diagnosis = null;
        }

        StructuralTier previousTier = this.structuralTier;
        List<BlockPos> previousPorts = this.portPositions;
        this.formed = result.valid();
        this.structurePositions = result.structurePositions();
        this.structurePosSet = new HashSet<>(result.structurePositions());
        this.structuralTier = result.structuralTier();

        unlinkRegisteredPorts(level);

        // Mise en cache des ports réels pour éviter de parcourir 900+ blocs de structure à chaque tick
        if (this.formed) {
            List<BlockPos> ports = new ArrayList<>();
            for (BlockPos p : this.structurePositions) {
                BlockEntity be = level.getBlockEntity(p);
                if (be instanceof MultiblockPortBlockEntity mp) {
                    mp.setLinkedController(this.worldPosition);
                    ports.add(p);
                } else if (be instanceof FluidPortBlockEntity fp) {
                    fp.setLinkedController(this.worldPosition);
                    ports.add(p);
                } else if (be instanceof EnergyPortBlockEntity
                        || be instanceof RedstonePortBlockEntity
                        || be instanceof com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlockEntity) {
                    ports.add(p);
                }
            }
            this.portPositions = List.copyOf(ports);
        } else {
            this.portPositions = List.of();
        }

        if (!this.formed) {
            this.bootComplete = false;
            this.bootTicks = 0;
        } else if (!wasFormed) {
            // Nouvelle formation réelle : lance la séquence de démarrage (boot) avant l'activation
            this.bootComplete = false;
            this.bootTicks = 0;
            this.machineState = MachineState.BOOTING;
            if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
                BlockPos center = computeStructureCenterPos();
                serverLevel.playSound(null, center, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.75f, 0.65f);
                serverLevel.playSound(null, center, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.55f, 0.75f);
            }
        }
        if (previousTier != this.structuralTier || (!wasFormed && this.formed) || !this.portPositions.equals(previousPorts)) {
            this.recipeDirty = true;
        }
        this.checkCooldown = STRUCTURE_CHECK_INTERVAL;
        setChanged();
        if (!level.isClientSide) {
            syncVisualStateToClient();
        }
        return result;
    }

    private void unlinkRegisteredPorts(@Nullable Level lvl) {
        if (lvl == null || portPositions.isEmpty()) {
            return;
        }
        for (BlockPos p : portPositions) {
            if (!lvl.isLoaded(p)) continue;
            BlockEntity be = lvl.getBlockEntity(p);
            if (be instanceof MultiblockPortBlockEntity mp) {
                mp.clearLinkedControllerIfMatches(this.worldPosition);
            } else if (be instanceof FluidPortBlockEntity fp) {
                fp.clearLinkedControllerIfMatches(this.worldPosition);
            }
        }
    }

    /**
     * Fait avancer la séquence de démarrage lorsqu'un multiblock vient de se former.
     * Retourne true tant que la machine est en cours d'initialisation (bloque l'exécution des recettes).
     * Au clac final (bootTicks >= dur), déclenche le verrouillage sonore, l'onde de choc et la fusion CTM des casings.
     */
    protected boolean tickBootSequence(Level level, BlockPos pos, BlockState state) {
        if (!formed || bootComplete) {
            return false;
        }
        int dur = Math.max(20, getBootDurationTicks());
        bootTicks++;
        float ratio = Mth.clamp((float) bootTicks / (float) dur, 0.0f, 1.0f);

        if (level instanceof ServerLevel serverLevel) {
            spawnServerBootEffects(serverLevel, ratio, bootTicks, dur);
        }

        if (bootTicks >= dur) {
            bootComplete = true;
            bootTicks = dur;
            setChanged();
            updateState(level, pos, state, MachineState.IDLE, false);
            if (level instanceof ServerLevel serverLevel) {
                playBootLockInEffects(serverLevel);
            }
            triggerCompletionBurst(level);
            return false;
        }

        updateState(level, pos, state, MachineState.BOOTING, true);
        tickClientSync(level);
        return true;
    }

    private BlockPos computeStructureCenterPos() {
        if (structurePositions.isEmpty()) {
            return worldPosition;
        }
        long sx = 0, sy = 0, sz = 0;
        for (BlockPos p : structurePositions) {
            sx += p.getX();
            sy += p.getY();
            sz += p.getZ();
        }
        int n = structurePositions.size();
        return new BlockPos((int) (sx / n), (int) (sy / n), (int) (sz / n));
    }

    private void spawnServerBootEffects(ServerLevel serverLevel, float ratio, int tick, int dur) {
        if (structurePositions.isEmpty()) {
            return;
        }
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : structurePositions) {
            if (p.getX() < minX) minX = p.getX();
            if (p.getY() < minY) minY = p.getY();
            if (p.getZ() < minZ) minZ = p.getZ();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getY() > maxY) maxY = p.getY();
            if (p.getZ() > maxZ) maxZ = p.getZ();
        }
        double cx = (minX + maxX + 1) * 0.5;
        double cy = (minY + maxY + 1) * 0.5;
        double cz = (minZ + maxZ + 1) * 0.5;
        double rx = Math.max(1.0, (maxX - minX + 1) * 0.5);
        double rz = Math.max(1.0, (maxZ - minZ + 1) * 0.5);
        double scanY = Mth.lerp(ratio, minY + 0.2, maxY + 0.9);

        // Onde de particules qui balaie le périmètre de bas en haut
        if ((tick % 2) == 0) {
            ParticleOptions pType = switch (getMultiblockId()) {
                case "blast_furnace", "petrochemical_complex", "exotic_matter_forge" -> ParticleTypes.FLAME;
                case "cryogenic_plant" -> ParticleTypes.SNOWFLAKE;
                case "technomagic_bioreactor" -> ParticleTypes.HAPPY_VILLAGER;
                case "convergence_chamber" -> ParticleTypes.ENCHANT;
                case "entropy_reverser", "quantum_stabilizer" -> ParticleTypes.END_ROD;
                default -> ParticleTypes.ELECTRIC_SPARK;
            };
            int pts = Math.min(20, Math.max(8, (int) ((rx + rz) * 2.2)));
            double phase = tick * 0.18;
            for (int i = 0; i < pts; i++) {
                double a = phase + (Math.PI * 2.0 * i) / pts;
                double px = cx + Math.cos(a) * rx;
                double pz = cz + Math.sin(a) * rz;
                serverLevel.sendParticles(pType, px, scanY, pz, 1, 0.04, 0.04, 0.04, 0.01);
            }
        }

        // Impulsions sonores ascendantes pendant la mise en tension
        if (tick == dur / 4 || tick == dur / 2 || tick == (dur * 3) / 4) {
            BlockPos centerPos = BlockPos.containing(cx, cy, cz);
            float pitch = 0.70f + ratio * 0.85f;
            serverLevel.playSound(null, centerPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.65f, pitch);
            serverLevel.playSound(null, centerPos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.40f, 0.75f + ratio * 0.4f);
        }
    }

    private void playBootLockInEffects(ServerLevel serverLevel) {
        BlockPos centerPos = computeStructureCenterPos();
        double cx = centerPos.getX() + 0.5;
        double cy = centerPos.getY() + 0.5;
        double cz = centerPos.getZ() + 0.5;
        boolean mega = getBootDurationTicks() >= 80;

        // Clac mécanique + verrouillage énergétique final (synchronisé avec la fusion CTM des casings !)
        serverLevel.playSound(null, centerPos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, mega ? 1.0f : 0.8f, mega ? 0.95f : 1.15f);
        serverLevel.playSound(null, centerPos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.85f, 0.65f);
        if (mega) {
            serverLevel.playSound(null, centerPos, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 0.85f, 0.85f);
        }
        serverLevel.sendParticles(ParticleTypes.FLASH, cx, cy, cz, 1, 0.0, 0.0, 0.0, 0.0);

        int ringPts = mega ? 40 : 24;
        double speed = mega ? 0.36 : 0.22;
        for (int i = 0; i < ringPts; i++) {
            double a = (Math.PI * 2.0 * i) / ringPts;
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    cx + Math.cos(a) * 0.4,
                    cy,
                    cz + Math.sin(a) * 0.4,
                    0,
                    Math.cos(a) * speed,
                    0.02,
                    Math.sin(a) * speed,
                    1.0
            );
        }
    }

    // -------------------------------------------------------------------------
    // Synchronisation client & animation fluide 3D (partagée par les 15 multiblocks)
    // -------------------------------------------------------------------------

    protected int getBurstDurationTicks() {
        return DEFAULT_BURST_TICKS;
    }

    /**
     * Remplit jusqu'à MAX_DISPLAY_ITEMS objets actifs (entrées en cours) à afficher en orbite / sur scène 3D.
     */
    protected void collectDisplayItems(List<ItemStack> out) {}

    protected void tickClientSync(Level level) {
        if (level.isClientSide) {
            return;
        }
        int itemHash = computeDisplayItemsHash();
        boolean changed = (formed != lastSyncedFormed)
                || (bootComplete != lastSyncedBootComplete)
                || (machineState != lastSyncedState)
                || (structuralTier != lastSyncedTier)
                || (itemHash != lastSyncedItemHash)
                || !Objects.equals(diagnosis, lastSyncedDiagnosis);
        clientSyncTicker++;
        int periodicInterval = (formed && !bootComplete) ? 5 : 10;
        if (changed || ((machineState == MachineState.WORKING || (formed && !bootComplete)) && clientSyncTicker >= periodicInterval)) {
            syncVisualStateToClient();
            clientSyncTicker = 0;
        }
    }

    protected void triggerCompletionBurst(Level level) {
        if (level.isClientSide) {
            return;
        }
        serverBurstCounter++;
        syncVisualStateToClient();
    }

    protected void syncVisualStateToClient() {
        if (level == null || level.isClientSide) {
            return;
        }
        lastSyncedFormed = formed;
        lastSyncedBootComplete = bootComplete;
        lastSyncedState = machineState;
        lastSyncedTier = structuralTier;
        lastSyncedItemHash = computeDisplayItemsHash();
        lastSyncedDiagnosis = diagnosis;
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    private int computeDisplayItemsHash() {
        List<ItemStack> items = new ArrayList<>(MAX_DISPLAY_ITEMS);
        collectDisplayItems(items);
        int h = 1;
        int limit = Math.min(items.size(), MAX_DISPLAY_ITEMS);
        for (int i = 0; i < limit; i++) {
            ItemStack st = items.get(i);
            h = 31 * h + (st.isEmpty() ? 0 : (st.getItem().hashCode() * 17 + Math.min(st.getCount(), 64)));
        }
        return h;
    }

    @Override
    public void clientTick(Level level, BlockPos pos, BlockState state) {
        prevClientSpinAngle = clientSpinAngle;
        prevClientIntensity = clientIntensity;
        prevClientBurstTicks = clientBurstTicks;
        prevClientBootTicks = clientBootTicks;

        // Les casings fusionnent UNIQUEMENT au clac final (formed && bootComplete)
        boolean shouldLockCasings = this.formed && this.bootComplete;
        if (shouldLockCasings != this.clientCacheLocked && state.hasProperty(AbstractMachineBlock.FACING)) {
            this.clientCacheLocked = shouldLockCasings;
            Set<BlockPos> positions = shouldLockCasings
                    ? getPattern().computeSolidPositions(pos, state.getValue(AbstractMachineBlock.FACING))
                    : Set.of();
            MultiblockClientSync.notifyFormedState(level, pos, shouldLockCasings, positions);
        }

        if (!formed) {
            clientIntensity = Mth.lerp(0.14f, clientIntensity, 0.0f);
            clientBurstTicks = 0;
            clientBootTicks = 0;
            prevClientBootTicks = 0;
            return;
        }

        if (!bootComplete) {
            int dur = Math.max(1, getBootDurationTicks());
            clientBootTicks = Math.min(dur, clientBootTicks + 1);
            float bootRatio = (float) clientBootTicks / (float) dur;
            clientIntensity = Mth.lerp(0.12f, clientIntensity, bootRatio * 0.55f);
            float bootSpinSpeed = 0.25f + 4.5f * bootRatio * bootRatio;
            clientSpinAngle = (clientSpinAngle + bootSpinSpeed) % 360000.0f;
            return;
        }

        float ratio = getProgressRatio();
        boolean working = machineState == MachineState.WORKING;
        float targetIntensity = working ? (0.40f + 0.60f * ratio) : 0.0f;
        clientIntensity = Mth.lerp(0.10f, clientIntensity, targetIntensity);

        float burstBoost = clientBurstTicks > 0
                ? 4.0f * (clientBurstTicks / (float) Math.max(1, getBurstDurationTicks()))
                : 0.0f;
        float angularSpeed = 1.25f + 6.25f * clientIntensity + burstBoost;
        clientSpinAngle = (clientSpinAngle + angularSpeed) % 360000.0f;

        if (clientBurstTicks > 0) {
            clientBurstTicks--;
        }

        spawnClientAmbientParticles(level, pos, state);
    }

    protected void spawnClientAmbientParticles(Level level, BlockPos pos, BlockState state) {
        if (!ERConfig.enableAmbientParticles() || !formed || !state.hasProperty(AbstractMachineBlock.FACING)) {
            return;
        }
        if (ERConfig.lightweightRenderMode() && level.random.nextInt(3) != 0) {
            return;
        }
        boolean working = machineState == MachineState.WORKING;
        Direction facing = state.getValue(AbstractMachineBlock.FACING);
        net.minecraft.world.phys.Vec3 centerOff = getPattern().resolvePrimaryCenterOffset(facing);
        double cx = pos.getX() + centerOff.x;
        double cy = pos.getY() + centerOff.y;
        double cz = pos.getZ() + centerOff.z;
        String id = getMultiblockId();

        switch (id) {
            case "blast_furnace" -> {
                if (working && level.random.nextInt(3) == 0) {
                    level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            cx + (level.random.nextDouble() - 0.5) * 0.35,
                            pos.getY() + 2.15,
                            cz + (level.random.nextDouble() - 0.5) * 0.35,
                            0.0, 0.055, 0.0);
                    level.addParticle(ParticleTypes.FLAME,
                            cx + (level.random.nextDouble() - 0.5) * 0.4,
                            pos.getY() + 0.55,
                            cz + (level.random.nextDouble() - 0.5) * 0.4,
                            0.0, 0.03, 0.0);
                }
            }
            case "distillation_tower" -> {
                if (working && level.random.nextInt(4) == 0) {
                    level.addParticle(ParticleTypes.CLOUD,
                            cx + (level.random.nextDouble() - 0.5) * 0.6,
                            pos.getY() + 8.1,
                            cz + (level.random.nextDouble() - 0.5) * 0.6,
                            0.0, 0.055, 0.0);
                }
            }
            case "petrochemical_complex" -> {
                if (working && level.random.nextInt(4) == 0) {
                    level.addParticle(ParticleTypes.FLAME,
                            cx + (level.random.nextDouble() - 0.5) * 1.4,
                            cy + (level.random.nextDouble() - 0.3) * 1.8,
                            cz + (level.random.nextDouble() - 0.5) * 1.4,
                            0.0, 0.04, 0.0);
                }
            }
            case "convergence_chamber" -> {
                if (level.random.nextInt(working ? 2 : 8) == 0) {
                    level.addParticle(ParticleTypes.ENCHANT,
                            cx + (level.random.nextDouble() - 0.5) * 4.2,
                            cy + (level.random.nextDouble() - 0.5) * 2.8,
                            cz + (level.random.nextDouble() - 0.5) * 4.2,
                            0.0, 0.05, 0.0);
                }
            }
            case "cryogenic_plant" -> {
                if (level.random.nextInt(working ? 2 : 8) == 0) {
                    level.addParticle(ParticleTypes.SNOWFLAKE,
                            cx + (level.random.nextDouble() - 0.5) * 4.5,
                            cy + 1.5,
                            cz + (level.random.nextDouble() - 0.5) * 3.0,
                            0.0, -0.03, 0.0);
                }
            }
            case "technomagic_bioreactor" -> {
                if (level.random.nextInt(working ? 3 : 10) == 0) {
                    level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                            cx + (level.random.nextDouble() - 0.5) * 4.2,
                            cy + (level.random.nextDouble() - 0.5) * 2.6,
                            cz + (level.random.nextDouble() - 0.5) * 4.2,
                            0.0, 0.03, 0.0);
                }
            }
            case "plasma_synthesizer", "particle_accelerator" -> {
                if (working && level.random.nextInt(3) == 0) {
                    boolean accel = "particle_accelerator".equals(id);
                    double r = accel ? 11.5 : 2.2;
                    double a = level.random.nextDouble() * Math.PI * 2.0;
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                            cx + Math.cos(a) * r,
                            cy + (level.random.nextDouble() - 0.5) * (accel ? 1.0 : 4.0),
                            cz + Math.sin(a) * r,
                            0.0, 0.02, 0.0);
                }
            }
            case "exotic_matter_forge" -> {
                if (working) {
                    double a = level.random.nextDouble() * Math.PI * 2.0;
                    double r = 2.6 + level.random.nextDouble() * 2.4;
                    double px = cx + Math.cos(a) * r;
                    double py = cy + (level.random.nextDouble() - 0.5) * 6.0;
                    double pz = cz + Math.sin(a) * r;
                    level.addParticle(ParticleTypes.FLAME,
                            px, py, pz,
                            (cx - px) * 0.06, 0.04, (cz - pz) * 0.06);
                    if (level.random.nextInt(2) == 0) {
                        level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                                cx + (level.random.nextDouble() - 0.5) * 3.0,
                                cy + (level.random.nextDouble() - 0.5) * 4.5,
                                cz + (level.random.nextDouble() - 0.5) * 3.0,
                                0.0, 0.06, 0.0);
                    }
                }
            }
            case "fusion_chamber" -> {
                if (working) {
                    double a = level.random.nextDouble() * Math.PI * 2.0;
                    double r = 4.2 + level.random.nextDouble() * 3.2;
                    double px = cx + Math.cos(a) * r;
                    double py = cy + (level.random.nextDouble() - 0.5) * 5.0;
                    double pz = cz + Math.sin(a) * r;
                    level.addParticle(ParticleTypes.DRAGON_BREATH,
                            px, py, pz,
                            (cx - px) * 0.05, (cy - py) * 0.05, (cz - pz) * 0.05);
                    if (level.random.nextInt(2) == 0) {
                        level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                                cx + (level.random.nextDouble() - 0.5) * 4.0,
                                cy + (level.random.nextDouble() - 0.5) * 4.0,
                                cz + (level.random.nextDouble() - 0.5) * 4.0,
                                0.0, 0.03, 0.0);
                    }
                }
            }
            case "quantum_stabilizer" -> {
                if (working) {
                    double a = level.random.nextDouble() * Math.PI * 2.0;
                    double r = 2.0 + level.random.nextDouble() * 5.0;
                    level.addParticle(ParticleTypes.END_ROD,
                            cx + Math.cos(a) * r,
                            cy + (level.random.nextDouble() - 0.5) * 14.0,
                            cz + Math.sin(a) * r,
                            -Math.sin(a) * 0.06, 0.09, Math.cos(a) * 0.06);
                    if (level.random.nextInt(2) == 0) {
                        level.addParticle(ParticleTypes.REVERSE_PORTAL,
                                cx + (level.random.nextDouble() - 0.5) * 7.5,
                                cy + (level.random.nextDouble() - 0.5) * 9.0,
                                cz + (level.random.nextDouble() - 0.5) * 7.5,
                                0.0, 0.08, 0.0);
                    }
                }
            }
            case "extreme_assembler" -> {
                if (working) {
                    double a = level.random.nextDouble() * Math.PI * 2.0;
                    double r = 3.5 + level.random.nextDouble() * 3.5;
                    level.addParticle(ParticleTypes.END_ROD,
                            cx + Math.cos(a) * r,
                            cy + (level.random.nextDouble() - 0.5) * 4.0,
                            cz + Math.sin(a) * r,
                            -Math.sin(a) * 0.05, 0.02, Math.cos(a) * 0.05);
                    if (level.random.nextInt(2) == 0) {
                        level.addParticle(ParticleTypes.ENCHANT,
                                cx + (level.random.nextDouble() - 0.5) * 6.0,
                                cy + (level.random.nextDouble() - 0.5) * 3.5,
                                cz + (level.random.nextDouble() - 0.5) * 6.0,
                                0.0, 0.05, 0.0);
                    }
                }
            }
            case "entropy_reverser" -> {
                if (working || clientIntensity > 0.2f) {
                    int bursts = working ? 3 : 1;
                    for (int k = 0; k < bursts; k++) {
                        double a = level.random.nextDouble() * Math.PI * 2.0;
                        double r = 7.5 + level.random.nextDouble() * 8.0;
                        double px = cx + Math.cos(a) * r;
                        double py = cy + (level.random.nextDouble() - 0.5) * 12.0;
                        double pz = cz + Math.sin(a) * r;
                        // Aspiration spiralée vers la singularité + éclats antigravité
                        level.addParticle(k == 0 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.END_ROD,
                                px, py, pz,
                                (cx - px) * 0.055 - Math.sin(a) * 0.08,
                                (cy - py) * 0.045 + 0.03,
                                (cz - pz) * 0.055 + Math.cos(a) * 0.08);
                    }
                }
            }
            case "photolithography_unit", "cleanroom" -> {
                if (working && level.random.nextInt(4) == 0) {
                    level.addParticle(ParticleTypes.END_ROD,
                            cx + (level.random.nextDouble() - 0.5) * 3.0,
                            cy + (level.random.nextDouble() - 0.5) * 1.4,
                            cz + (level.random.nextDouble() - 0.5) * 3.0,
                            0.0, 0.015, 0.0);
                }
            }
            default -> {}
        }
    }

    public float getInterpolatedSpin(float partialTick) {
        float diff = clientSpinAngle - prevClientSpinAngle;
        if (diff < -180000.0f) diff += 360000.0f;
        return prevClientSpinAngle + diff * partialTick;
    }

    public float getInterpolatedIntensity(float partialTick) {
        return Mth.lerp(partialTick, prevClientIntensity, clientIntensity);
    }

    public float getInterpolatedBurstProgress(float partialTick) {
        if (clientBurstTicks <= 0 && prevClientBurstTicks <= 0) {
            return 0.0f;
        }
        float remaining = Mth.lerp(partialTick, prevClientBurstTicks, clientBurstTicks);
        return Mth.clamp(1.0f - (remaining / (float) Math.max(1, getBurstDurationTicks())), 0.0f, 1.0f);
    }

    public boolean isBurstActive() {
        return clientBurstTicks > 0 || prevClientBurstTicks > 0;
    }

    public float getProgressRatio() {
        return (machineState == MachineState.WORKING && maxProgress > 0)
                ? Mth.clamp((float) progress / (float) maxProgress, 0.0f, 1.0f)
                : 0.0f;
    }

    public int getClientDisplayItemCount() {
        return clientDisplayItemCount;
    }

    public ItemStack getClientDisplayItem(int index) {
        if (index < 0 || index >= clientDisplayItemCount || index >= clientDisplayItems.length) {
            return ItemStack.EMPTY;
        }
        return clientDisplayItems[index];
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Formed", formed);
        tag.putBoolean("BootComplete", bootComplete);
        tag.putInt("BootTicks", bootTicks);
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("MachineState", machineState.ordinal());
        tag.putInt("StructuralTier", structuralTier.level());
        tag.putInt("BurstCounter", serverBurstCounter);
        List<ItemStack> items = new ArrayList<>(MAX_DISPLAY_ITEMS);
        collectDisplayItems(items);
        ListTag list = new ListTag();
        int limit = Math.min(items.size(), MAX_DISPLAY_ITEMS);
        for (int i = 0; i < limit; i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                CompoundTag slotTag = new CompoundTag();
                slotTag.put("Stack", stack.save(registries));
                list.add(slotTag);
            }
        }
        tag.put("DisplayItems", list);
        if (diagnosis != null) {
            tag.put("Diagnosis", diagnosis.save(registries));
        }
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        applyClientVisualTag(tag, registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            applyClientVisualTag(tag, registries);
        }
    }

    protected void applyClientVisualTag(CompoundTag tag, HolderLookup.Provider registries) {
        this.formed = tag.getBoolean("Formed");
        this.bootComplete = tag.contains("BootComplete") ? tag.getBoolean("BootComplete") : this.formed;
        int syncedBootTicks = tag.getInt("BootTicks");
        if (!this.formed) {
            this.bootTicks = 0;
            this.clientBootTicks = 0;
            this.prevClientBootTicks = 0;
        } else if (this.bootComplete) {
            int dur = getBootDurationTicks();
            this.bootTicks = dur;
            this.clientBootTicks = dur;
            this.prevClientBootTicks = dur;
        } else {
            this.bootTicks = syncedBootTicks;
            if (!this.clientVisualInitialized || Math.abs(syncedBootTicks - this.clientBootTicks) > 6) {
                this.clientBootTicks = syncedBootTicks;
                this.prevClientBootTicks = syncedBootTicks;
            }
        }
        this.progress = tag.getInt("Progress");
        this.maxProgress = tag.getInt("MaxProgress");
        this.machineState = MachineState.byOrdinal(tag.getInt("MachineState"));
        this.structuralTier = StructuralTier.byLevel(tag.getInt("StructuralTier"));
        this.diagnosis = MachineDiagnosis.load(tag, "Diagnosis", registries);
        int burstCounter = tag.getInt("BurstCounter");
        if (this.clientVisualInitialized && burstCounter > this.lastSeenBurstCounter) {
            int dur = getBurstDurationTicks();
            this.clientBurstTicks = dur;
            this.prevClientBurstTicks = dur;
        }
        this.lastSeenBurstCounter = burstCounter;
        this.clientVisualInitialized = true;
        for (int i = 0; i < clientDisplayItems.length; i++) {
            clientDisplayItems[i] = ItemStack.EMPTY;
        }
        int count = 0;
        if (tag.contains("DisplayItems", Tag.TAG_LIST)) {
            ListTag list = tag.getList("DisplayItems", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size() && count < MAX_DISPLAY_ITEMS; i++) {
                CompoundTag slotTag = list.getCompound(i);
                if (slotTag.contains("Stack")) {
                    ItemStack parsed = ItemStack.parseOptional(registries, slotTag.getCompound("Stack"));
                    if (!parsed.isEmpty()) {
                        clientDisplayItems[count++] = parsed;
                    }
                }
            }
        }
        this.clientDisplayItemCount = count;

        if (level != null && level.isClientSide && getBlockState().hasProperty(AbstractMachineBlock.FACING)) {
            boolean shouldLockCasings = this.formed && this.bootComplete;
            this.clientCacheLocked = shouldLockCasings;
            Set<BlockPos> positions = shouldLockCasings
                    ? getPattern().computeSolidPositions(worldPosition, getBlockState().getValue(AbstractMachineBlock.FACING))
                    : Set.of();
            MultiblockClientSync.notifyFormedState(level, worldPosition, shouldLockCasings, positions);
        }
    }

    @Override
    public void setRemoved() {
        unlinkRegisteredPorts(level);
        super.setRemoved();
        this.clientCacheLocked = false;
        if (level != null && level.isClientSide) {
            MultiblockClientSync.notifyFormedState(level, worldPosition, false, Set.of());
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        this.clientCacheLocked = false;
        if (level != null && level.isClientSide) {
            MultiblockClientSync.notifyFormedState(level, worldPosition, false, Set.of());
        }
    }

    protected void tickStructureCheck(Level level, BlockState state) {
        if (--checkCooldown <= 0) {
            validateStructure(level, state);
        }
    }

    // -------------------------------------------------------------------------
    // Contrôle Redstone via RedstonePortBlockEntity (communs aux 15 multiblocks)
    // -------------------------------------------------------------------------

    protected boolean isRedstonePaused(Level level) {
        if (chunksUnloaded) {
            return true;
        }
        for (BlockPos p : portPositions) {
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof RedstonePortBlockEntity rp && rp.shouldPause(level)) {
                return true;
            }
        }
        return false;
    }

    protected void updateRedstonePorts(Level level) {
        int signal = 0;
        if (formed && !chunksUnloaded && machineState == MachineState.WORKING) {
            signal = maxProgress > 0
                    ? Math.max(1, Mth.clamp((progress * 15) / maxProgress, 1, 15))
                    : 15;
        }
        for (BlockPos p : portPositions) {
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof RedstonePortBlockEntity rp) {
                rp.updateComparatorSignal(level, signal);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Énergie mutualisée entre tous les EnergyInputPorts de la structure
    // -------------------------------------------------------------------------

    protected long getTotalStructureEnergy(Level level) {
        long total = 0;
        for (BlockPos p : portPositions) {
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                total += ep.getEnergyStored();
            }
        }
        return total;
    }

    protected void updateEnergyPercent(Level level) {
        long stored = 0;
        long cap = 0;
        for (BlockPos p : portPositions) {
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                stored += ep.getEnergyStored();
                cap += EnergyPortBlockEntity.CAPACITY;
            }
        }
        cachedEnergyPct = cap > 0 ? (int) Math.min(100, (stored * 100L) / cap) : 0;
    }

    protected boolean consumeStructureEnergy(Level level, int required) {
        if (required <= 0) {
            return true;
        }
        if (getTotalStructureEnergy(level) < required) {
            return false;
        }
        int remaining = required;
        for (BlockPos p : portPositions) {
            if (remaining <= 0) break;
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof EnergyPortBlockEntity ep) {
                remaining -= ep.consumeEnergy(remaining);
            }
        }
        return true;
    }

    protected int findAffordableBatch(Level level, int baseEnergyPerTick, int maxBatch) {
        long stored = getTotalStructureEnergy(level);
        for (int b = maxBatch; b >= 1; b--) {
            if (stored >= upgrades.effectiveEnergy(baseEnergyPerTick, b)) {
                return b;
            }
        }
        return 0;
    }

    // -------------------------------------------------------------------------
    // Synchronisation Ports Items & Auto-Push AE2 (Contrôleur + Ports)
    // -------------------------------------------------------------------------

    protected void pullItemsFromPorts(Level level, ItemStackHandler inventory, int inputStart, int inputEndExclusive) {
        for (BlockPos p : portPositions) {
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof MultiblockPortBlockEntity ip
                    && ip.getMode() == MultiblockPortBlockEntity.PortMode.ITEM_INPUT) {
                ItemStackHandler portInv = ip.getInternalInventory();
                for (int slot = 0; slot < portInv.getSlots(); slot++) {
                    ItemStack stack = portInv.getStackInSlot(slot);
                    if (stack.isEmpty()) continue;
                    ItemStack rem = tryInsertIntoRange(inventory, inputStart, inputEndExclusive, stack.copy());
                    if (rem.getCount() != stack.getCount()) {
                        portInv.setStackInSlot(slot, rem);
                        recipeDirty = true;
                    }
                }
            }
        }
    }

    protected ItemStack tryInsertIntoRange(
            ItemStackHandler inventory,
            int startSlot,
            int endSlotExclusive,
            ItemStack stack
    ) {
        ItemStack remaining = stack;
        for (int slot = startSlot; slot < endSlotExclusive && !remaining.isEmpty(); slot++) {
            ItemStack existing = inventory.getStackInSlot(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)) {
                remaining = inventory.insertItem(slot, remaining, false);
            }
        }
        for (int slot = startSlot; slot < endSlotExclusive && !remaining.isEmpty(); slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                remaining = inventory.insertItem(slot, remaining, false);
            }
        }
        return remaining;
    }

    protected void pushItemsToPorts(Level level, ItemStackHandler inventory, int outStart, int outEndExclusive) {
        for (int outSlot = outStart; outSlot < outEndExclusive; outSlot++) {
            ItemStack out = inventory.getStackInSlot(outSlot);
            if (out.isEmpty()) continue;
            for (BlockPos p : portPositions) {
                if (level.isLoaded(p) && level.getBlockEntity(p) instanceof MultiblockPortBlockEntity ip
                        && ip.getMode() == MultiblockPortBlockEntity.PortMode.ITEM_OUTPUT) {
                    ItemStack rem = ItemHandlerHelper.insertItemStacked(ip.getInternalInventory(), out.copy(), false);
                    inventory.setStackInSlot(outSlot, rem);
                    if (rem.isEmpty()) break;
                    out = rem;
                }
            }
        }
    }

    protected void pushItemsToAdjacentInventories(
            Level level,
            BlockPos pos,
            ItemStackHandler inventory,
            int outStart,
            int outEndExclusive
    ) {
        for (int outSlot = outStart; outSlot < outEndExclusive; outSlot++) {
            ItemStack out = inventory.getStackInSlot(outSlot);
            if (out.isEmpty()) continue;
            for (Direction dir : Direction.values()) {
                BlockPos adj = pos.relative(dir);
                if (structurePosSet.contains(adj)) {
                    continue;
                }
                IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, dir.getOpposite());
                if (target != null) {
                    ItemStack rem = ItemHandlerHelper.insertItemStacked(target, out.copy(), false);
                    inventory.setStackInSlot(outSlot, rem);
                    if (rem.isEmpty()) break;
                    out = rem;
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Synchronisation Multi-Fluides (N cuves d'entrée / M cuves de sortie)
    // -------------------------------------------------------------------------

    protected void pullFluidsFromPorts(Level level, List<FluidTank> inputTanks, int maxPerPort) {
        if (inputTanks.isEmpty()) {
            return;
        }
        for (BlockPos p : portPositions) {
            if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof FluidPortBlockEntity fp)
                    || fp.getMode() != FluidPortBlockEntity.FluidPortMode.FLUID_INPUT) {
                continue;
            }
            for (FluidTank portTank : fp.getInternalTanks()) {
                FluidStack sim = portTank.drain(maxPerPort, IFluidHandler.FluidAction.SIMULATE);
                if (sim.isEmpty()) {
                    continue;
                }
                FluidTank target = findMatchingInputTank(inputTanks, sim);
                if (target != null) {
                    int accepted = target.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                    if (accepted > 0) {
                        portTank.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
        }
    }

    protected static FluidTank findMatchingInputTank(List<FluidTank> inputTanks, FluidStack incoming) {
        // Passe 1 : privilégier une cuve contenant déjà le même fluide ET disposant encore d'espace
        for (FluidTank tank : inputTanks) {
            FluidStack existing = tank.getFluid();
            if (!existing.isEmpty()
                    && FluidStack.isSameFluidSameComponents(existing, incoming)
                    && tank.getSpace() > 0) {
                return tank;
            }
        }
        // Passe 2 : sinon remplir la première cuve vide (permet le débordement pour gros lots parallèles)
        for (FluidTank tank : inputTanks) {
            if (tank.isEmpty()) {
                return tank;
            }
        }
        return null;
    }

    /**
     * Ajuste {@code progress} lorsqu'un plan parallèle s'agrandit en début de cycle (ex. AE2 Pattern Provider
     * ou tuyaux poussant plusieurs crafts sur quelques ticks consécutifs).
     * Garantit qu'aucune recette ne termine plus vite que sa durée nominale et qu'aucun FE n'est économisé.
     */
    protected static int scaleProgressForExpandedBatch(
            int currentProgress,
            int oldBatch,
            int newBatch,
            int newMaxProgress,
            int slowestNewlyAddedDuration
    ) {
        int scaled = (int) (((long) currentProgress * Math.max(1, oldBatch)) / Math.max(1, newBatch));
        if (slowestNewlyAddedDuration > 0) {
            scaled = Math.min(scaled, Math.max(0, newMaxProgress - slowestNewlyAddedDuration));
        }
        return Math.max(0, Math.min(scaled, Math.max(0, newMaxProgress - 1)));
    }

    protected void pushFluidsToPorts(Level level, List<FluidTank> outputTanks, int maxPerTank) {
        for (FluidTank sourceTank : outputTanks) {
            pushSingleFluidToPorts(level, sourceTank, maxPerTank);
        }
    }

    protected void pushSingleFluidToPorts(Level level, FluidTank sourceTank, int maxTransfer) {
        if (sourceTank.isEmpty()) {
            return;
        }
        // Passe 1 : cuve d'un port fluide sortie contenant déjà le même fluide
        for (BlockPos p : portPositions) {
            if (sourceTank.isEmpty()) return;
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof FluidPortBlockEntity fp
                    && fp.getMode() == FluidPortBlockEntity.FluidPortMode.FLUID_OUTPUT) {
                for (FluidTank portTank : fp.getInternalTanks()) {
                    if (sourceTank.isEmpty()) return;
                    FluidStack existing = portTank.getFluid();
                    if (!existing.isEmpty() && FluidStack.isSameFluidSameComponents(existing, sourceTank.getFluid())) {
                        FluidStack sim = sourceTank.drain(maxTransfer, IFluidHandler.FluidAction.SIMULATE);
                        int moved = portTank.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                        if (moved > 0) {
                            sourceTank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
                }
            }
        }
        // Passe 2 : cuve vide d'un port fluide sortie
        for (BlockPos p : portPositions) {
            if (sourceTank.isEmpty()) return;
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof FluidPortBlockEntity fp
                    && fp.getMode() == FluidPortBlockEntity.FluidPortMode.FLUID_OUTPUT) {
                for (FluidTank portTank : fp.getInternalTanks()) {
                    if (sourceTank.isEmpty()) return;
                    if (portTank.isEmpty()) {
                        FluidStack sim = sourceTank.drain(maxTransfer, IFluidHandler.FluidAction.SIMULATE);
                        int moved = portTank.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                        if (moved > 0) {
                            sourceTank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
                }
            }
        }
    }

    protected void pushFluidsToAdjacentHandlers(
            Level level,
            BlockPos pos,
            List<FluidTank> outputTanks,
            int maxPerTank
    ) {
        for (FluidTank sourceTank : outputTanks) {
            if (sourceTank.isEmpty()) continue;
            for (Direction dir : Direction.values()) {
                if (sourceTank.isEmpty()) break;
                BlockPos adj = pos.relative(dir);
                if (structurePosSet.contains(adj)) {
                    continue;
                }
                IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, adj, dir.getOpposite());
                if (target != null) {
                    FluidStack sim = sourceTank.drain(maxPerTank, IFluidHandler.FluidAction.SIMULATE);
                    if (!sim.isEmpty()) {
                        int moved = target.fill(sim, IFluidHandler.FluidAction.EXECUTE);
                        if (moved > 0) {
                            sourceTank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Helpers de simulation & insertion des sorties items / fluides
    // -------------------------------------------------------------------------

    protected boolean canAcceptAllOutputs(
            ItemStackHandler inventory,
            int outStart,
            int outEndExclusive,
            List<ChanceOutput> outputs
    ) {
        int count = outEndExclusive - outStart;
        List<ItemStack> sim = new ArrayList<>(count);
        for (int slot = outStart; slot < outEndExclusive; slot++) {
            sim.add(inventory.getStackInSlot(slot).copy());
        }
        for (ChanceOutput out : outputs) {
            ItemStack toInsert = out.stack().copy();
            if (toInsert.isEmpty()) continue;
            if (!simulateInsert(sim, toInsert)) return false;
        }
        return true;
    }

    protected boolean canAcceptOutputStack(
            ItemStackHandler inventory,
            int outStart,
            int outEndExclusive,
            ItemStack stack
    ) {
        if (stack.isEmpty()) return true;
        int count = outEndExclusive - outStart;
        List<ItemStack> sim = new ArrayList<>(count);
        for (int slot = outStart; slot < outEndExclusive; slot++) {
            sim.add(inventory.getStackInSlot(slot).copy());
        }
        return simulateInsert(sim, stack.copy());
    }

    protected static boolean simulateInsert(List<ItemStack> slots, ItemStack stack) {
        int remaining = stack.getCount();
        int maxStack = stack.getMaxStackSize();
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            ItemStack ex = slots.get(i);
            if (!ex.isEmpty() && ItemStack.isSameItemSameComponents(ex, stack)) {
                int space = maxStack - ex.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining);
                    ex.grow(moved);
                    remaining -= moved;
                }
            }
        }
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            if (slots.get(i).isEmpty()) {
                int moved = Math.min(maxStack, remaining);
                ItemStack placed = stack.copy();
                placed.setCount(moved);
                slots.set(i, placed);
                remaining -= moved;
            }
        }
        return remaining == 0;
    }

    protected void insertIntoOutputs(
            ItemStackHandler inventory,
            int outStart,
            int outEndExclusive,
            ItemStack stack
    ) {
        ItemStack remaining = stack.copy();
        for (int slot = outStart; slot < outEndExclusive && !remaining.isEmpty(); slot++) {
            ItemStack ex = inventory.getStackInSlot(slot);
            if (!ex.isEmpty() && ItemStack.isSameItemSameComponents(ex, remaining)) {
                int space = remaining.getMaxStackSize() - ex.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining.getCount());
                    ex.grow(moved);
                    inventory.setStackInSlot(slot, ex);
                    remaining.shrink(moved);
                }
            }
        }
        for (int slot = outStart; slot < outEndExclusive && !remaining.isEmpty(); slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                inventory.setStackInSlot(slot, remaining.copy());
                remaining = ItemStack.EMPTY;
            }
        }
    }

    protected static boolean canAcceptFluidOutputs(List<FluidTank> outputTanks, List<FluidStack> fluidOutputs) {
        if (fluidOutputs.isEmpty()) {
            return true;
        }
        if (outputTanks.size() < fluidOutputs.size()) {
            return false;
        }
        // Simuler l'affectation de chaque fluide de sortie sur une cuve dédiée
        FluidStack[] sim = new FluidStack[outputTanks.size()];
        int[] caps = new int[outputTanks.size()];
        for (int i = 0; i < outputTanks.size(); i++) {
            sim[i] = outputTanks.get(i).getFluid().copy();
            caps[i] = outputTanks.get(i).getCapacity();
        }
        for (FluidStack out : fluidOutputs) {
            if (out.isEmpty()) continue;
            int chosen = -1;
            for (int i = 0; i < sim.length; i++) {
                if (!sim[i].isEmpty() && FluidStack.isSameFluidSameComponents(sim[i], out)) {
                    chosen = i;
                    break;
                }
            }
            if (chosen < 0) {
                for (int i = 0; i < sim.length; i++) {
                    if (sim[i].isEmpty()) {
                        chosen = i;
                        break;
                    }
                }
            }
            if (chosen < 0) {
                return false;
            }
            int current = sim[chosen].isEmpty() ? 0 : sim[chosen].getAmount();
            if (current + out.getAmount() > caps[chosen]) {
                return false;
            }
            if (sim[chosen].isEmpty()) {
                sim[chosen] = out.copy();
            } else {
                sim[chosen].grow(out.getAmount());
            }
        }
        return true;
    }

    protected static void fillFluidOutputs(List<FluidTank> outputTanks, List<FluidStack> fluidOutputs) {
        for (FluidStack out : fluidOutputs) {
            if (out.isEmpty()) continue;
            FluidTank target = null;
            for (FluidTank tank : outputTanks) {
                if (!tank.isEmpty() && FluidStack.isSameFluidSameComponents(tank.getFluid(), out)) {
                    target = tank;
                    break;
                }
            }
            if (target == null) {
                for (FluidTank tank : outputTanks) {
                    if (tank.isEmpty()) {
                        target = tank;
                        break;
                    }
                }
            }
            if (target != null) {
                target.fill(out.copy(), IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Cycle, états, drops & NBT rétrocompatible
    // -------------------------------------------------------------------------

    protected void resetProgress() {
        if (progress != 0 || maxProgress != 0 || activeBatch != 1) {
            progress = 0;
            maxProgress = 0;
            activeBatch = 1;
            setChanged();
        }
    }

    protected void updateState(Level level, BlockPos pos, BlockState state, MachineState next) {
        updateState(level, pos, state, next, next == MachineState.WORKING);
    }

    protected void updateState(Level level, BlockPos pos, BlockState state, MachineState next, boolean lit) {
        if (this.machineState != next) {
            this.machineState = next;
            setChanged();
        }
        if (state.hasProperty(AbstractMachineBlock.WORKING) && state.getValue(AbstractMachineBlock.WORKING) != lit) {
            level.setBlock(pos, state.setValue(AbstractMachineBlock.WORKING, lit), Block.UPDATE_CLIENTS);
        }
    }

    protected void dropInventoriesAndUpgrades(Level level, BlockPos pos, ItemStackHandler... handlers) {
        List<ItemStack> upgDrops = upgrades.toItemStacks();
        int totalSlots = upgDrops.size();
        for (ItemStackHandler h : handlers) {
            totalSlots += h.getSlots();
        }
        SimpleContainer container = new SimpleContainer(totalSlots);
        int idx = 0;
        for (ItemStackHandler h : handlers) {
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack stack = h.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    container.setItem(idx++, stack.copy());
                    h.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        }
        for (ItemStack upg : upgDrops) {
            container.setItem(idx++, upg);
        }
        upgrades.clear();
        Containers.dropContents(level, pos, container);
    }

    protected void saveBaseMultiblockData(CompoundTag tag) {
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("ActiveBatch", activeBatch);
        tag.putBoolean("Formed", formed);
        tag.putBoolean("BootComplete", bootComplete);
        tag.putInt("BootTicks", bootTicks);
        tag.putInt("MachineState", machineState.ordinal());
        if (structuralTier != StructuralTier.NONE) {
            tag.putInt("StructuralTier", structuralTier.level());
        }
        upgrades.save(tag);
    }

    protected void loadBaseMultiblockData(CompoundTag tag) {
        this.progress = tag.getInt("Progress");
        this.maxProgress = tag.getInt("MaxProgress");
        this.activeBatch = Math.max(1, tag.getInt("ActiveBatch"));
        this.formed = tag.getBoolean("Formed");
        this.bootComplete = tag.contains("BootComplete") ? tag.getBoolean("BootComplete") : this.formed;
        this.bootTicks = this.bootComplete ? getBootDurationTicks() : tag.getInt("BootTicks");
        this.machineState = MachineState.byOrdinal(tag.getInt("MachineState"));
        this.structuralTier = tag.contains("StructuralTier")
                ? StructuralTier.byLevel(tag.getInt("StructuralTier"))
                : StructuralTier.NONE;
        this.upgrades.load(tag);
        this.recipeDirty = true;
        this.checkCooldown = 0;
    }
}
