package com.beyondentropy.entropicresearch.research;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * Stockage persistant des recherches complétées et en cours par joueur dans l'Overworld (RES-07).
 * Empêche tout softlock si un banc de recherche est détruit ou déplacé, et garantit qu'un même couple
 * (joueur, recherche) ne peut pas être consommé simultanément par deux bancs différents.
 */
public final class ResearchSavedData extends SavedData {
    private static final String FILE_NAME = "entropic_research_progress";

    public static final SavedData.Factory<ResearchSavedData> FACTORY = new SavedData.Factory<>(
            ResearchSavedData::new,
            ResearchSavedData::load
    );

    private final Map<UUID, Set<String>> completedByPlayer = new HashMap<>();
    private final Map<UUID, Map<String, GlobalPos>> inProgressByPlayer = new HashMap<>();

    public ResearchSavedData() {}

    public static ResearchSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE_NAME);
    }

    public static ResearchSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        ResearchSavedData data = new ResearchSavedData();
        CompoundTag playersTag = tag.getCompound("Players");
        for (String uuidKey : playersTag.getAllKeys()) {
            try {
                UUID uuid = UUID.fromString(uuidKey);
                ListTag list = playersTag.getList(uuidKey, Tag.TAG_STRING);
                Set<String> ids = new HashSet<>();
                for (int i = 0; i < list.size(); i++) {
                    ids.add(list.getString(i));
                }
                data.completedByPlayer.put(uuid, ids);
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUID entries
            }
        }
        if (tag.contains("InProgress", Tag.TAG_COMPOUND)) {
            CompoundTag inProgTag = tag.getCompound("InProgress");
            for (String uuidKey : inProgTag.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(uuidKey);
                    CompoundTag resMapTag = inProgTag.getCompound(uuidKey);
                    Map<String, GlobalPos> resMap = new HashMap<>();
                    for (String resId : resMapTag.getAllKeys()) {
                        CompoundTag posTag = resMapTag.getCompound(resId);
                        ResourceLocation dimLoc = ResourceLocation.tryParse(posTag.getString("Dim"));
                        if (dimLoc != null) {
                            ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimLoc);
                            BlockPos pos = new BlockPos(posTag.getInt("X"), posTag.getInt("Y"), posTag.getInt("Z"));
                            resMap.put(resId, GlobalPos.of(dimKey, pos));
                        }
                    }
                    if (!resMap.isEmpty()) {
                        data.inProgressByPlayer.put(uuid, resMap);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed UUID entries
                }
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag playersTag = new CompoundTag();
        for (Map.Entry<UUID, Set<String>> entry : completedByPlayer.entrySet()) {
            ListTag list = new ListTag();
            for (String researchId : entry.getValue()) {
                list.add(StringTag.valueOf(researchId));
            }
            playersTag.put(entry.getKey().toString(), list);
        }
        tag.put("Players", playersTag);

        if (!inProgressByPlayer.isEmpty()) {
            CompoundTag inProgTag = new CompoundTag();
            for (Map.Entry<UUID, Map<String, GlobalPos>> entry : inProgressByPlayer.entrySet()) {
                if (entry.getValue().isEmpty()) {
                    continue;
                }
                CompoundTag resMapTag = new CompoundTag();
                for (Map.Entry<String, GlobalPos> resEntry : entry.getValue().entrySet()) {
                    GlobalPos gp = resEntry.getValue();
                    CompoundTag posTag = new CompoundTag();
                    posTag.putString("Dim", gp.dimension().location().toString());
                    posTag.putInt("X", gp.pos().getX());
                    posTag.putInt("Y", gp.pos().getY());
                    posTag.putInt("Z", gp.pos().getZ());
                    resMapTag.put(resEntry.getKey(), posTag);
                }
                inProgTag.put(entry.getKey().toString(), resMapTag);
            }
            if (!inProgTag.isEmpty()) {
                tag.put("InProgress", inProgTag);
            }
        }
        return tag;
    }

    public boolean isCompleted(UUID playerId, String researchId) {
        return completedByPlayer.getOrDefault(playerId, Collections.emptySet()).contains(researchId);
    }

    public boolean isInProgress(UUID playerId, String researchId) {
        return inProgressByPlayer.getOrDefault(playerId, Collections.emptyMap()).containsKey(researchId);
    }

    /**
     * Réserve atomiquement le couple (joueur, recherche) pour le banc situé en {@code benchPos}.
     * Si une réservation orpheline existe sur un chunk chargé dont le banc n'est plus actif,
     * elle est nettoyée automatiquement afin d'éviter tout softlock.
     */
    public boolean tryReserve(ServerLevel level, UUID playerId, String researchId, BlockPos benchPos) {
        if (isCompleted(playerId, researchId)) {
            return false;
        }
        GlobalPos target = GlobalPos.of(level.dimension(), benchPos.immutable());
        Map<String, GlobalPos> active = inProgressByPlayer.computeIfAbsent(playerId, ignored -> new HashMap<>());
        GlobalPos existing = active.get(researchId);
        if (existing != null && !existing.equals(target)) {
            ServerLevel ownerLevel = level.getServer().getLevel(existing.dimension());
            if (ownerLevel != null && ownerLevel.isLoaded(existing.pos())) {
                if (ownerLevel.getBlockEntity(existing.pos()) instanceof ResearchBenchBlockEntity otherBench
                        && otherBench.isResearchingFor(playerId, researchId)) {
                    return false;
                }
                // Verrou orphelin (banc détruit hors cycle normal) -> auto-nettoyage
                active.remove(researchId);
            } else {
                // Chunk distant non chargé : on respecte le verrou tant que le banc distant n'est pas libéré
                return false;
            }
        }
        active.put(researchId, target);
        setDirty();
        return true;
    }

    public void releaseReservation(UUID playerId, String researchId, @Nullable GlobalPos benchPos) {
        Map<String, GlobalPos> active = inProgressByPlayer.get(playerId);
        if (active == null) {
            return;
        }
        GlobalPos existing = active.get(researchId);
        if (existing == null) {
            return;
        }
        if (benchPos == null || existing.equals(benchPos)) {
            active.remove(researchId);
            if (active.isEmpty()) {
                inProgressByPlayer.remove(playerId);
            }
            setDirty();
        }
    }

    public boolean completeAndRelease(UUID playerId, String researchId, @Nullable GlobalPos benchPos) {
        releaseReservation(playerId, researchId, benchPos);
        return markCompleted(playerId, researchId);
    }

    public boolean hasPrerequisites(UUID playerId, ResearchDefinition definition) {
        for (String prereq : definition.prerequisites()) {
            if (!isCompleted(playerId, prereq)) {
                return false;
            }
        }
        return true;
    }

    public boolean markCompleted(UUID playerId, String researchId) {
        Set<String> set = completedByPlayer.computeIfAbsent(playerId, ignored -> new HashSet<>());
        boolean added = set.add(researchId);
        if (added) {
            setDirty();
        }
        return added;
    }

    public Set<String> getCompleted(UUID playerId) {
        return Collections.unmodifiableSet(completedByPlayer.getOrDefault(playerId, Collections.emptySet()));
    }
}
