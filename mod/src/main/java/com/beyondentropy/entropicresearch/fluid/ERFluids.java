package com.beyondentropy.entropicresearch.fluid;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.registry.ERItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Fluides d'Entropic Research (T1 Vapeur, puis T3 Pétrochimie & Chimie).
 */
public final class ERFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, EntropicResearch.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(BuiltInRegistries.FLUID, EntropicResearch.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> STEAM_TYPE = FLUID_TYPES.register(
            "steam",
            () -> new FluidType(FluidType.Properties.create()
                    .density(-100)
                    .viscosity(200)
                    .temperature(400)
                    .canDrown(false)
                    .canSwim(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.FIRE_EXTINGUISH))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> STEAM_SOURCE = FLUIDS.register(
            "steam",
            () -> new BaseFlowingFluid.Source(steamProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> STEAM_FLOWING = FLUIDS.register(
            "flowing_steam",
            () -> new BaseFlowingFluid.Flowing(steamProperties())
    );

    public static final DeferredItem<BucketItem> STEAM_BUCKET = ERItems.ITEMS.register(
            "steam_bucket",
            () -> new BucketItem(
                    STEAM_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties steamProperties() {
        return new BaseFlowingFluid.Properties(STEAM_TYPE, STEAM_SOURCE, STEAM_FLOWING)
                .bucket(STEAM_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> CHEMICAL_SOLVENT_TYPE = FLUID_TYPES.register(
            "chemical_solvent",
            () -> new FluidType(FluidType.Properties.create()
                    .density(900)
                    .viscosity(800)
                    .temperature(300)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> CHEMICAL_SOLVENT_SOURCE = FLUIDS.register(
            "chemical_solvent",
            () -> new BaseFlowingFluid.Source(solventProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> CHEMICAL_SOLVENT_FLOWING = FLUIDS.register(
            "flowing_chemical_solvent",
            () -> new BaseFlowingFluid.Flowing(solventProperties())
    );

    public static final DeferredItem<BucketItem> SOLVENT_BUCKET = ERItems.ITEMS.register(
            "solvent_bucket",
            () -> new BucketItem(
                    CHEMICAL_SOLVENT_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties solventProperties() {
        return new BaseFlowingFluid.Properties(CHEMICAL_SOLVENT_TYPE, CHEMICAL_SOLVENT_SOURCE, CHEMICAL_SOLVENT_FLOWING)
                .bucket(SOLVENT_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> PHOTORESIST_TYPE = FLUID_TYPES.register(
            "photoresist_resin",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1050)
                    .viscosity(1400)
                    .temperature(300)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> PHOTORESIST_SOURCE = FLUIDS.register(
            "photoresist_resin",
            () -> new BaseFlowingFluid.Source(photoresistProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> PHOTORESIST_FLOWING = FLUIDS.register(
            "flowing_photoresist_resin",
            () -> new BaseFlowingFluid.Flowing(photoresistProperties())
    );

    public static final DeferredItem<BucketItem> PHOTORESIST_BUCKET = ERItems.ITEMS.register(
            "photoresist_bucket",
            () -> new BucketItem(
                    PHOTORESIST_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties photoresistProperties() {
        return new BaseFlowingFluid.Properties(PHOTORESIST_TYPE, PHOTORESIST_SOURCE, PHOTORESIST_FLOWING)
                .bucket(PHOTORESIST_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> LUBRICANT_TYPE = FLUID_TYPES.register(
            "lubricant_oil",
            () -> new FluidType(FluidType.Properties.create()
                    .density(880)
                    .viscosity(1200)
                    .temperature(300)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LUBRICANT_SOURCE = FLUIDS.register(
            "lubricant_oil",
            () -> new BaseFlowingFluid.Source(lubricantProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LUBRICANT_FLOWING = FLUIDS.register(
            "flowing_lubricant_oil",
            () -> new BaseFlowingFluid.Flowing(lubricantProperties())
    );

    public static final DeferredItem<BucketItem> LUBRICANT_BUCKET = ERItems.ITEMS.register(
            "lubricant_bucket",
            () -> new BucketItem(
                    LUBRICANT_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties lubricantProperties() {
        return new BaseFlowingFluid.Properties(LUBRICANT_TYPE, LUBRICANT_SOURCE, LUBRICANT_FLOWING)
                .bucket(LUBRICANT_BUCKET);
    }

    private ERFluids() {}

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }
}
