package com.beyondentropy.entropicresearch.multiblock;

import com.beyondentropy.entropicresearch.recipe.CatalystRequirement;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * Ce qui empêche un multiblock formé de démarrer la recette la plus proche de son contenu.
 * Les textes sont des {@link Component} traduisibles : la langue est choisie par le client.
 */
public record MachineDiagnosis(List<Problem> problems) {
    /** Ordre de déclaration = ordre d'affichage. */
    public enum Cause {
        TIER, CATALYST, FLUID, CHUNKS_UNLOADED;

        private String key(String suffix) {
            return "diagnosis.entropic_research." + name().toLowerCase(java.util.Locale.ROOT) + "." + suffix;
        }
    }

    public record Problem(Cause cause, Component detail) {}

    private static final String UNKNOWN_CATALYST_KEY = "diagnosis.entropic_research.catalyst.unknown";

    public MachineDiagnosis {
        if (problems.isEmpty()) {
            throw new IllegalArgumentException("A diagnosis needs at least one problem");
        }
        problems = List.copyOf(problems);
    }

    public static Problem tier(StructuralTier required) {
        return new Problem(Cause.TIER, Component.translatable(
                Cause.TIER.key("detail"), Component.translatable(required.translationKey())));
    }

    public static Problem catalyst(CatalystRequirement required) {
        ItemStack[] accepted = required.ingredient().getItems();
        Component name = accepted.length > 0
                ? accepted[0].getHoverName()
                : Component.translatable(UNKNOWN_CATALYST_KEY);
        return new Problem(Cause.CATALYST, Component.translatable(Cause.CATALYST.key("detail"), name));
    }

    public static Problem fluid(FluidStack required) {
        return new Problem(Cause.FLUID, Component.translatable(
                Cause.FLUID.key("detail"), required.getAmount(), required.getHoverName()));
    }

    public static Problem chunksUnloaded(int unloadedCount) {
        return new Problem(Cause.CHUNKS_UNLOADED, Component.translatable(
                Cause.CHUNKS_UNLOADED.key("detail"), unloadedCount));
    }

    /** Libellé court, à la place du statut dans les interfaces. */
    public Component label() {
        return Component.translatable(problems.getFirst().cause().key("short"));
    }

    public ListTag save(HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Problem problem : problems) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("Cause", problem.cause().ordinal());
            tag.putString("Detail", Component.Serializer.toJson(problem.detail(), registries));
            list.add(tag);
        }
        return list;
    }

    @Nullable
    public static MachineDiagnosis load(CompoundTag parent, String key, HolderLookup.Provider registries) {
        ListTag list = parent.getList(key, Tag.TAG_COMPOUND);
        List<Problem> problems = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            int cause = tag.getInt("Cause");
            Component detail = Component.Serializer.fromJson(tag.getString("Detail"), registries);
            if (cause >= 0 && cause < Cause.values().length && detail != null) {
                problems.add(new Problem(Cause.values()[cause], detail));
            }
        }
        return problems.isEmpty() ? null : new MachineDiagnosis(problems);
    }
}
