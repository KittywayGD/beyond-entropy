package com.beyondentropy.entropicresearch.research;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Stockage persistant des recherches complétées par joueur dans l'Overworld (RES-07).
 * Empêche tout softlock si un banc de recherche est détruit ou déplacé.
 */
public final class ResearchSavedData extends SavedData {
    private static final String FILE_NAME = "entropic_research_progress";

    public static final SavedData.Factory<ResearchSavedData> FACTORY = new SavedData.Factory<>(
            ResearchSavedData::new,
            ResearchSavedData::load
    );

    private final Map<UUID, Set<String>> completedByPlayer = new HashMap<>();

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
        return tag;
    }

    public boolean isCompleted(UUID playerId, String researchId) {
        return completedByPlayer.getOrDefault(playerId, Collections.emptySet()).contains(researchId);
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
