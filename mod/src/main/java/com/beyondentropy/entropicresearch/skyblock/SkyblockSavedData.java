package com.beyondentropy.entropicresearch.skyblock;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * État persistant par monde Skyblock : évite de regénérer l'île de départ, suit les joueurs déjà téléportés
 * et mémorise le point de retour personnalisé (`/be_island setspawn`).
 */
public final class SkyblockSavedData extends SavedData {
    private static final String DATA_NAME = "entropic_research_skyblock";

    private boolean islandGenerated = false;
    private boolean defaultGamerulesApplied = false;
    private final Set<UUID> initializedPlayers = new HashSet<>();
    @Nullable
    private BlockPos customSpawnPos = null;
    private float customSpawnYaw = 180.0F;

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
        data.defaultGamerulesApplied = tag.getBoolean("DefaultGamerulesApplied");
        ListTag list = tag.getList("Players", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            try {
                data.initializedPlayers.add(UUID.fromString(list.getString(i)));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUIDs
            }
        }
        if (tag.getBoolean("HasCustomSpawn")) {
            data.customSpawnPos = new BlockPos(
                    tag.getInt("CustomSpawnX"),
                    tag.getInt("CustomSpawnY"),
                    tag.getInt("CustomSpawnZ")
            );
            data.customSpawnYaw = tag.getFloat("CustomSpawnYaw");
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("IslandGenerated", islandGenerated);
        tag.putBoolean("DefaultGamerulesApplied", defaultGamerulesApplied);
        ListTag list = new ListTag();
        for (UUID uuid : initializedPlayers) {
            list.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("Players", list);
        if (customSpawnPos != null) {
            tag.putBoolean("HasCustomSpawn", true);
            tag.putInt("CustomSpawnX", customSpawnPos.getX());
            tag.putInt("CustomSpawnY", customSpawnPos.getY());
            tag.putInt("CustomSpawnZ", customSpawnPos.getZ());
            tag.putFloat("CustomSpawnYaw", customSpawnYaw);
        }
        return tag;
    }

    public boolean isIslandGenerated() {
        return islandGenerated;
    }

    public void setIslandGenerated(boolean generated) {
        this.islandGenerated = generated;
        setDirty();
    }

    public boolean areDefaultGamerulesApplied() {
        return defaultGamerulesApplied;
    }

    public void setDefaultGamerulesApplied(boolean applied) {
        this.defaultGamerulesApplied = applied;
        setDirty();
    }

    public boolean markPlayerInitialized(UUID uuid) {
        boolean added = initializedPlayers.add(uuid);
        if (added) {
            setDirty();
        }
        return added;
    }

    public BlockPos getSpawnPos() {
        return customSpawnPos != null ? customSpawnPos : SkyblockIslandBuilder.SPAWN_POS;
    }

    public float getSpawnYaw() {
        return customSpawnPos != null ? customSpawnYaw : 180.0F;
    }

    public void setCustomSpawn(@Nullable BlockPos pos, float yaw) {
        this.customSpawnPos = pos == null ? null : pos.immutable();
        this.customSpawnYaw = yaw;
        setDirty();
    }
}
