package com.beyondentropy.entropicresearch.datagen;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public final class ERFluidTagsProvider extends FluidTagsProvider {
    public static final TagKey<Fluid> C_STEAM = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "steam")
    );
    public static final TagKey<Fluid> C_SOLVENTS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "solvents")
    );
    public static final TagKey<Fluid> C_PHOTORESISTS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "photoresists")
    );
    public static final TagKey<Fluid> C_LUBRICANTS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "lubricants")
    );
    public static final TagKey<Fluid> C_HYDROCARBONS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "hydrocarbons")
    );
    public static final TagKey<Fluid> C_ACIDS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "acids")
    );
    public static final TagKey<Fluid> C_COOLANTS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "coolants")
    );
    public static final TagKey<Fluid> C_CRYOGENIC_COOLANTS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "cryogenic_coolants")
    );
    public static final TagKey<Fluid> C_NITROGEN_GAS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "nitrogen_gas")
    );
    public static final TagKey<Fluid> C_ARCANE_BIOMASS = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "arcane_biomass")
    );
    public static final TagKey<Fluid> C_QUARK_PLASMA = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "quark_plasma")
    );
    public static final TagKey<Fluid> C_TEMPORAL_FLUID = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "temporal_fluid")
    );
    public static final TagKey<Fluid> C_MANA = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "mana")
    );
    public static final TagKey<Fluid> C_SOURCE = TagKey.create(
            Registries.FLUID,
            ResourceLocation.fromNamespaceAndPath("c", "source")
    );

    public ERFluidTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, EntropicResearch.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(C_STEAM)
                .add(ERFluids.STEAM_SOURCE.get())
                .add(ERFluids.STEAM_FLOWING.get());
        tag(C_SOLVENTS)
                .add(ERFluids.CHEMICAL_SOLVENT_SOURCE.get())
                .add(ERFluids.CHEMICAL_SOLVENT_FLOWING.get());
        tag(C_PHOTORESISTS)
                .add(ERFluids.PHOTORESIST_SOURCE.get())
                .add(ERFluids.PHOTORESIST_FLOWING.get());
        tag(C_LUBRICANTS)
                .add(ERFluids.LUBRICANT_SOURCE.get())
                .add(ERFluids.LUBRICANT_FLOWING.get());
        tag(C_HYDROCARBONS)
                .add(ERFluids.CRACKED_HYDROCARBON_SOURCE.get())
                .add(ERFluids.CRACKED_HYDROCARBON_FLOWING.get());
        tag(C_ACIDS)
                .add(ERFluids.ETCHING_ACID_SOURCE.get())
                .add(ERFluids.ETCHING_ACID_FLOWING.get());
        tag(C_COOLANTS)
                .add(ERFluids.PURIFIED_COOLANT_SOURCE.get())
                .add(ERFluids.PURIFIED_COOLANT_FLOWING.get())
                .add(ERFluids.LIQUID_NITROGEN_SOURCE.get())
                .add(ERFluids.LIQUID_NITROGEN_FLOWING.get())
                .add(ERFluids.LIQUID_HELIUM_SOURCE.get())
                .add(ERFluids.LIQUID_HELIUM_FLOWING.get());
        tag(C_CRYOGENIC_COOLANTS)
                .add(ERFluids.LIQUID_NITROGEN_SOURCE.get())
                .add(ERFluids.LIQUID_NITROGEN_FLOWING.get())
                .add(ERFluids.LIQUID_HELIUM_SOURCE.get())
                .add(ERFluids.LIQUID_HELIUM_FLOWING.get());
        tag(C_NITROGEN_GAS)
                .add(ERFluids.NITROGEN_GAS_SOURCE.get())
                .add(ERFluids.NITROGEN_GAS_FLOWING.get());
        tag(C_ARCANE_BIOMASS)
                .add(ERFluids.ARCANE_BIOMASS_SOURCE.get())
                .add(ERFluids.ARCANE_BIOMASS_FLOWING.get());
        tag(C_QUARK_PLASMA)
                .add(ERFluids.QUARK_PLASMA_SOURCE.get())
                .add(ERFluids.QUARK_PLASMA_FLOWING.get());
        tag(C_TEMPORAL_FLUID)
                .add(ERFluids.TEMPORAL_FLUID_SOURCE.get())
                .add(ERFluids.TEMPORAL_FLUID_FLOWING.get());
        tag(C_MANA)
                .add(ERFluids.LIQUID_MANA_SOURCE.get())
                .add(ERFluids.LIQUID_MANA_FLOWING.get());
        tag(C_SOURCE)
                .add(ERFluids.LIQUID_SOURCE_SOURCE.get())
                .add(ERFluids.LIQUID_SOURCE_FLOWING.get());
    }
}
