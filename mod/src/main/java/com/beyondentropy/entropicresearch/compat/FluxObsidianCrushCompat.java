package com.beyondentropy.entropicresearch.compat;

import com.beyondentropy.entropicresearch.EntropicResearch;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Skyblock compatibility for Flux Networks when Bedrock / Nether access is unavailable:
 * allows crushing dropped Redstone Dust into {@code fluxnetworks:flux_dust} by left-clicking
 * an Obsidian block positioned 1 air block above another Obsidian block (mirroring Flux
 * Networks' standard Obsidian-above-Bedrock/Flux Block crush mechanic).
 */
@EventBusSubscriber(modid = EntropicResearch.MOD_ID)
public final class FluxObsidianCrushCompat {
    private static final ResourceLocation FLUX_DUST_ID =
            ResourceLocation.fromNamespaceAndPath("fluxnetworks", "flux_dust");
    private static final int MAX_CRUSH_COUNT = 512;

    private FluxObsidianCrushCompat() {}

    @SubscribeEvent
    public static void onLeftClickObsidian(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide() || !ModList.get().isLoaded("fluxnetworks")) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        BlockPos pos = event.getPos();
        BlockState topState = level.getBlockState(pos);
        if (!topState.is(Blocks.OBSIDIAN)) {
            return;
        }
        BlockPos middlePos = pos.below();
        if (!level.getBlockState(middlePos).canBeReplaced()) {
            return;
        }
        if (!level.getBlockState(pos.below(2)).is(Blocks.OBSIDIAN)) {
            return;
        }

        Item fluxDust = BuiltInRegistries.ITEM.get(FLUX_DUST_ID);
        if (fluxDust == Items.AIR) {
            return;
        }

        List<ItemEntity> entities = level.getEntitiesOfClass(ItemEntity.class, new AABB(middlePos));
        if (entities.isEmpty()) {
            return;
        }

        int itemCount = 0;
        for (ItemEntity entity : entities) {
            ItemStack stack = entity.getItem();
            if (stack.is(Items.REDSTONE)) {
                itemCount += stack.getCount();
                entity.discard();
                if (itemCount >= MAX_CRUSH_COUNT) {
                    break;
                }
            }
        }
        if (itemCount == 0) {
            return;
        }

        level.removeBlock(pos, false);

        int remaining = itemCount;
        int maxStack = Math.max(1, fluxDust.getDefaultMaxStackSize());
        while (remaining > 0) {
            int spawnCount = Math.min(remaining, maxStack);
            remaining -= spawnCount;
            ItemEntity drop = new ItemEntity(
                    level,
                    pos.getX() + 0.5,
                    pos.getY(),
                    pos.getZ() + 0.5,
                    new ItemStack(fluxDust, spawnCount)
            );
            drop.setNoPickUpDelay();
            drop.setDeltaMovement(0.0, 0.2, 0.0);
            level.addFreshEntity(drop);
        }

        if (level.getRandom().nextDouble() > Math.pow(0.9, itemCount >> 3)) {
            level.setBlock(middlePos, Blocks.COBBLESTONE.defaultBlockState(), 3);
            level.playSound(null, pos, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            level.setBlock(middlePos, topState, 3);
            level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        int particleCount = Mth.clamp(itemCount >> 2, 4, 64);
        level.sendParticles(
                ParticleTypes.LAVA,
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                particleCount,
                0.0,
                0.0,
                0.0,
                0.0
        );
        event.setCanceled(true);
    }
}
