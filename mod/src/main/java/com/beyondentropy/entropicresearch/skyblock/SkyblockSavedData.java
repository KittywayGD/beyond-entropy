package com.beyondentropy.entropicresearch.skyblock;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * État persistant par monde Skyblock : évite de regénérer l'île de départ et suit les joueurs déjà téléportés.
 */
public final class SkyblockSavedData extends SavedData {
    private static final String DATA_NAME = "entropic_research_skyblock";

    private boolean islandGenerated = false;
    private final Set<UUID> initializedPlayers = new HashSet<>();

    public SkyblockSavedData() {}

    public static SkyblockSavedData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(SkyblockSavedData::new, SkyblockSavedData::load, null),
                DATA_NAME
        );
    }

    public static SkyblockSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        SkyblockSavedData data = new SkyblockSavedData();
        data.islandGenerated = tag.getBoolean("IslandGenerated");
        ListTag list = tag.getList("Players", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            try {
                data.initializedPlayers.add(UUID.fromString(list.getString(i)));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUIDs
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("IslandGenerated", islandGenerated);
        ListTag list = new ListTag();
        for (UUID uuid : initializedPlayers) {
            list.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("Players", list);
        return tag;
    }

    public boolean isIslandGenerated() {
        return islandGenerated;
    }

    public void setIslandGenerated(boolean generated) {
        this.islandGenerated = generated;
        setDirty();
    }

    public boolean markPlayerInitialized(UUID uuid) {
        boolean added = initializedPlayers.add(uuid);
        if (added) {
            setDirty();
        }
        return added;
    }
}
