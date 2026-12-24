package com.beyondentropy.entropicresearch.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Catalyseur ou photomasque dédié pour les machines & multiblocks (Phase A.5).
 * Par défaut non consommé (durabilité intacte, compatible parallélisme x16 et AE2) ;
 * peut aussi consommer de la durabilité par cycle si {@code consumeDurability} est actif.
 */
public record CatalystRequirement(
        Ingredient ingredient,
        boolean consumeDurability,
        int durabilityCost
) {
    public static final Codec<CatalystRequirement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CatalystRequirement::ingredient),
            Codec.BOOL.optionalFieldOf("consume_durability", false).forGetter(CatalystRequirement::consumeDurability),
            Codec.INT.optionalFieldOf("durability_cost", 1).forGetter(CatalystRequirement::durabilityCost)
    ).apply(instance, CatalystRequirement::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CatalystRequirement> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, CatalystRequirement::ingredient,
            ByteBufCodecs.BOOL, CatalystRequirement::consumeDurability,
            ByteBufCodecs.VAR_INT, CatalystRequirement::durabilityCost,
            CatalystRequirement::new
    );

    public CatalystRequirement {
        if (durabilityCost < 0) {
            throw new IllegalArgumentException("durabilityCost must be >= 0, got " + durabilityCost);
        }
    }

    public static CatalystRequirement nonConsumed(Ingredient ingredient) {
        return new CatalystRequirement(ingredient, false, 0);
    }

    public static CatalystRequirement durable(Ingredient ingredient, int durabilityCost) {
        return new CatalystRequirement(ingredient, true, Math.max(1, durabilityCost));
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty() || !ingredient.test(stack)) {
            return false;
        }
        if (consumeDurability && stack.isDamageableItem()) {
            return stack.getDamageValue() + durabilityCost <= stack.getMaxDamage();
        }
        return true;
    }

    /**
     * Applique l'usure éventuelle du catalyseur après un cycle (retourne EMPTY s'il est détruit).
     */
    public ItemStack applyAfterCraft(ItemStack current) {
        if (!consumeDurability || durabilityCost <= 0 || current.isEmpty()) {
            return current;
        }
        if (!current.isDamageableItem()) {
            return current;
        }
        ItemStack copy = current.copy();
        int nextDamage = copy.getDamageValue() + durabilityCost;
        if (nextDamage >= copy.getMaxDamage()) {
            return ItemStack.EMPTY;
        }
        copy.setDamageValue(nextDamage);
        return copy;
    }
}
