package com.beyondentropy.entropicresearch.mixin.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Compatibilité Powah × Pipez : autorise la pose des blocs Powah dépendants d'une face énergétique
 * (notamment les Energizing Rods) directement sur les câbles d'énergie et câbles universels Pipez.
 */
@Mixin(targets = "owmii.powah.lib.block.AbstractEnergyBlock")
public abstract class PowahPipezCompatMixin {
    @Unique
    private static final ResourceLocation ENTROPIC_PIPEZ_ENERGY =
            ResourceLocation.fromNamespaceAndPath("pipez", "energy_pipe");

    @Unique
    private static final ResourceLocation ENTROPIC_PIPEZ_UNIVERSAL =
            ResourceLocation.fromNamespaceAndPath("pipez", "universal_pipe");

    @Inject(
            method = "canSurvive(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("RETURN"),
            cancellable = true
    )
    private void entropic_research$allowPipezEnergySupport(
            BlockState state,
            LevelReader level,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (cir.getReturnValueZ() || !state.hasProperty(BlockStateProperties.FACING)) {
            return;
        }
        Direction facing = state.getValue(BlockStateProperties.FACING);
        BlockState support = level.getBlockState(pos.relative(facing));
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(support.getBlock());
        if (ENTROPIC_PIPEZ_ENERGY.equals(id) || ENTROPIC_PIPEZ_UNIVERSAL.equals(id)) {
            cir.setReturnValue(true);
        }
    }
}
