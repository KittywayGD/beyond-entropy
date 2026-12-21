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
    }
}
