package com.beyondentropy.entropicresearch.mixin.client;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restreint l'écran de création de monde à `entropic_research:skyblock` (sélectionné par défaut)
 * et `minecraft:flat` (Monde plat / Superflat), y compris si d'autres mods injectent des presets.
 */
@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {

    @Unique
    private static final ResourceKey<WorldPreset> ER_SKYBLOCK_PRESET =
            ResourceKey.create(Registries.WORLD_PRESET, EntropicResearch.id("skyblock"));

    @Shadow
    private WorldCreationUiState.WorldTypeEntry worldType;

    @Shadow
    @Final
    private List<WorldCreationUiState.WorldTypeEntry> normalPresetList;

    @Shadow
    @Final
    private List<WorldCreationUiState.WorldTypeEntry> altPresetList;

    @Shadow
    public abstract void setWorldType(WorldCreationUiState.WorldTypeEntry worldType);

    @Inject(method = "updatePresetLists", at = @At("TAIL"))
    private void entropicResearch$filterAllowedPresets(CallbackInfo ci) {
        entropicResearch$restrictPresetList(this.normalPresetList);
        entropicResearch$restrictPresetList(this.altPresetList);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void entropicResearch$defaultToSkyblockOnInit(
            Path savesFolder,
            WorldCreationContext settings,
            Optional<ResourceKey<WorldPreset>> preset,
            OptionalLong seed,
            CallbackInfo ci) {
        entropicResearch$enforceAllowedPreset();
    }

    @Inject(method = "setSettings", at = @At("TAIL"))
    private void entropicResearch$defaultToSkyblockOnSettingsReload(
            WorldCreationContext settings,
            CallbackInfo ci) {
        entropicResearch$enforceAllowedPreset();
    }

    @Unique
    private static void entropicResearch$restrictPresetList(List<WorldCreationUiState.WorldTypeEntry> list) {
        WorldCreationUiState.WorldTypeEntry skyblock = null;
        WorldCreationUiState.WorldTypeEntry flat = null;
        for (WorldCreationUiState.WorldTypeEntry entry : list) {
            Holder<WorldPreset> holder = entry.preset();
            if (holder == null) {
                continue;
            }
            if (holder.is(ER_SKYBLOCK_PRESET)) {
                skyblock = entry;
            } else if (holder.is(WorldPresets.FLAT)) {
                flat = entry;
            }
        }
        if (skyblock == null && flat == null) {
            return;
        }
        List<WorldCreationUiState.WorldTypeEntry> filtered = new ArrayList<>(2);
        if (skyblock != null) {
            filtered.add(skyblock);
        }
        if (flat != null) {
            filtered.add(flat);
        }
        list.clear();
        list.addAll(filtered);
    }

    @Unique
    private void entropicResearch$enforceAllowedPreset() {
        if (this.normalPresetList.isEmpty()) {
            return;
        }
        Holder<WorldPreset> current = this.worldType != null ? this.worldType.preset() : null;
        if (current != null && (current.is(ER_SKYBLOCK_PRESET) || current.is(WorldPresets.FLAT))) {
            return;
        }
        WorldCreationUiState.WorldTypeEntry fallback = this.normalPresetList.stream()
                .filter(entry -> entry.preset() != null && entry.preset().is(ER_SKYBLOCK_PRESET))
                .findFirst()
                .orElse(this.normalPresetList.get(0));
        this.setWorldType(fallback);
    }
}
