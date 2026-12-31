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

    // --- Phase B : Pétrochimie avancée & Microélectronique (T3-T5) ---
    public static final DeferredHolder<FluidType, FluidType> CRACKED_HYDROCARBON_TYPE = FLUID_TYPES.register(
            "cracked_hydrocarbon",
            () -> new FluidType(FluidType.Properties.create()
                    .density(780)
                    .viscosity(700)
                    .temperature(360)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> CRACKED_HYDROCARBON_SOURCE = FLUIDS.register(
            "cracked_hydrocarbon",
            () -> new BaseFlowingFluid.Source(crackedHydrocarbonProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> CRACKED_HYDROCARBON_FLOWING = FLUIDS.register(
            "flowing_cracked_hydrocarbon",
            () -> new BaseFlowingFluid.Flowing(crackedHydrocarbonProperties())
    );

    public static final DeferredItem<BucketItem> CRACKED_HYDROCARBON_BUCKET = ERItems.ITEMS.register(
            "cracked_hydrocarbon_bucket",
            () -> new BucketItem(
                    CRACKED_HYDROCARBON_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties crackedHydrocarbonProperties() {
        return new BaseFlowingFluid.Properties(
                CRACKED_HYDROCARBON_TYPE, CRACKED_HYDROCARBON_SOURCE, CRACKED_HYDROCARBON_FLOWING
        ).bucket(CRACKED_HYDROCARBON_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> ETCHING_ACID_TYPE = FLUID_TYPES.register(
            "etching_acid",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1180)
                    .viscosity(950)
                    .temperature(310)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> ETCHING_ACID_SOURCE = FLUIDS.register(
            "etching_acid",
            () -> new BaseFlowingFluid.Source(etchingAcidProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> ETCHING_ACID_FLOWING = FLUIDS.register(
            "flowing_etching_acid",
            () -> new BaseFlowingFluid.Flowing(etchingAcidProperties())
    );

    public static final DeferredItem<BucketItem> ETCHING_ACID_BUCKET = ERItems.ITEMS.register(
            "etching_acid_bucket",
            () -> new BucketItem(
                    ETCHING_ACID_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties etchingAcidProperties() {
        return new BaseFlowingFluid.Properties(
                ETCHING_ACID_TYPE, ETCHING_ACID_SOURCE, ETCHING_ACID_FLOWING
        ).bucket(ETCHING_ACID_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> PURIFIED_COOLANT_TYPE = FLUID_TYPES.register(
            "purified_coolant",
            () -> new FluidType(FluidType.Properties.create()
                    .density(980)
                    .viscosity(600)
                    .temperature(260)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> PURIFIED_COOLANT_SOURCE = FLUIDS.register(
            "purified_coolant",
            () -> new BaseFlowingFluid.Source(purifiedCoolantProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> PURIFIED_COOLANT_FLOWING = FLUIDS.register(
            "flowing_purified_coolant",
            () -> new BaseFlowingFluid.Flowing(purifiedCoolantProperties())
    );

    public static final DeferredItem<BucketItem> PURIFIED_COOLANT_BUCKET = ERItems.ITEMS.register(
            "purified_coolant_bucket",
            () -> new BucketItem(
                    PURIFIED_COOLANT_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties purifiedCoolantProperties() {
        return new BaseFlowingFluid.Properties(
                PURIFIED_COOLANT_TYPE, PURIFIED_COOLANT_SOURCE, PURIFIED_COOLANT_FLOWING
        ).bucket(PURIFIED_COOLANT_BUCKET);
    }

    // --- Phase C : Cryogénie (boucle fermée N2 / He) & Bioréacteur technomagique (T5-T8) ---
    public static final DeferredHolder<FluidType, FluidType> LIQUID_NITROGEN_TYPE = FLUID_TYPES.register(
            "liquid_nitrogen",
            () -> new FluidType(FluidType.Properties.create()
                    .density(810)
                    .viscosity(450)
                    .temperature(77)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_NITROGEN_SOURCE = FLUIDS.register(
            "liquid_nitrogen",
            () -> new BaseFlowingFluid.Source(liquidNitrogenProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_NITROGEN_FLOWING = FLUIDS.register(
            "flowing_liquid_nitrogen",
            () -> new BaseFlowingFluid.Flowing(liquidNitrogenProperties())
    );

    public static final DeferredItem<BucketItem> LIQUID_NITROGEN_BUCKET = ERItems.ITEMS.register(
            "liquid_nitrogen_bucket",
            () -> new BucketItem(
                    LIQUID_NITROGEN_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties liquidNitrogenProperties() {
        return new BaseFlowingFluid.Properties(
                LIQUID_NITROGEN_TYPE, LIQUID_NITROGEN_SOURCE, LIQUID_NITROGEN_FLOWING
        ).bucket(LIQUID_NITROGEN_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> NITROGEN_GAS_TYPE = FLUID_TYPES.register(
            "nitrogen_gas",
            () -> new FluidType(FluidType.Properties.create()
                    .density(-120)
                    .viscosity(200)
                    .temperature(290)
                    .canDrown(false)
                    .canSwim(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.FIRE_EXTINGUISH))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> NITROGEN_GAS_SOURCE = FLUIDS.register(
            "nitrogen_gas",
            () -> new BaseFlowingFluid.Source(nitrogenGasProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> NITROGEN_GAS_FLOWING = FLUIDS.register(
            "flowing_nitrogen_gas",
            () -> new BaseFlowingFluid.Flowing(nitrogenGasProperties())
    );

    public static final DeferredItem<BucketItem> NITROGEN_GAS_BUCKET = ERItems.ITEMS.register(
            "nitrogen_gas_bucket",
            () -> new BucketItem(
                    NITROGEN_GAS_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties nitrogenGasProperties() {
        return new BaseFlowingFluid.Properties(
                NITROGEN_GAS_TYPE, NITROGEN_GAS_SOURCE, NITROGEN_GAS_FLOWING
        ).bucket(NITROGEN_GAS_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> LIQUID_HELIUM_TYPE = FLUID_TYPES.register(
            "liquid_helium",
            () -> new FluidType(FluidType.Properties.create()
                    .density(125)
                    .viscosity(300)
                    .temperature(4)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_HELIUM_SOURCE = FLUIDS.register(
            "liquid_helium",
            () -> new BaseFlowingFluid.Source(liquidHeliumProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_HELIUM_FLOWING = FLUIDS.register(
            "flowing_liquid_helium",
            () -> new BaseFlowingFluid.Flowing(liquidHeliumProperties())
    );

    public static final DeferredItem<BucketItem> LIQUID_HELIUM_BUCKET = ERItems.ITEMS.register(
            "liquid_helium_bucket",
            () -> new BucketItem(
                    LIQUID_HELIUM_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties liquidHeliumProperties() {
        return new BaseFlowingFluid.Properties(
                LIQUID_HELIUM_TYPE, LIQUID_HELIUM_SOURCE, LIQUID_HELIUM_FLOWING
        ).bucket(LIQUID_HELIUM_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> ARCANE_BIOMASS_TYPE = FLUID_TYPES.register(
            "arcane_biomass",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1080)
                    .viscosity(1500)
                    .temperature(305)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> ARCANE_BIOMASS_SOURCE = FLUIDS.register(
            "arcane_biomass",
            () -> new BaseFlowingFluid.Source(arcaneBiomassProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> ARCANE_BIOMASS_FLOWING = FLUIDS.register(
            "flowing_arcane_biomass",
            () -> new BaseFlowingFluid.Flowing(arcaneBiomassProperties())
    );

    public static final DeferredItem<BucketItem> ARCANE_BIOMASS_BUCKET = ERItems.ITEMS.register(
            "arcane_biomass_bucket",
            () -> new BucketItem(
                    ARCANE_BIOMASS_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties arcaneBiomassProperties() {
        return new BaseFlowingFluid.Properties(
                ARCANE_BIOMASS_TYPE, ARCANE_BIOMASS_SOURCE, ARCANE_BIOMASS_FLOWING
        ).bucket(ARCANE_BIOMASS_BUCKET);
    }

    // --- Phase D : Matière exotique & Stabilisation quantique (T8-T12) ---
    public static final DeferredHolder<FluidType, FluidType> QUARK_PLASMA_TYPE = FLUID_TYPES.register(
            "quark_plasma",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1400)
                    .viscosity(650)
                    .temperature(12000)
                    .lightLevel(15)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> QUARK_PLASMA_SOURCE = FLUIDS.register(
            "quark_plasma",
            () -> new BaseFlowingFluid.Source(quarkPlasmaProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> QUARK_PLASMA_FLOWING = FLUIDS.register(
            "flowing_quark_plasma",
            () -> new BaseFlowingFluid.Flowing(quarkPlasmaProperties())
    );

    public static final DeferredItem<BucketItem> QUARK_PLASMA_BUCKET = ERItems.ITEMS.register(
            "quark_plasma_bucket",
            () -> new BucketItem(
                    QUARK_PLASMA_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties quarkPlasmaProperties() {
        return new BaseFlowingFluid.Properties(
                QUARK_PLASMA_TYPE, QUARK_PLASMA_SOURCE, QUARK_PLASMA_FLOWING
        ).bucket(QUARK_PLASMA_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> TEMPORAL_FLUID_TYPE = FLUID_TYPES.register(
            "temporal_fluid",
            () -> new FluidType(FluidType.Properties.create()
                    .density(1020)
                    .viscosity(500)
                    .temperature(100)
                    .lightLevel(12)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> TEMPORAL_FLUID_SOURCE = FLUIDS.register(
            "temporal_fluid",
            () -> new BaseFlowingFluid.Source(temporalFluidProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> TEMPORAL_FLUID_FLOWING = FLUIDS.register(
            "flowing_temporal_fluid",
            () -> new BaseFlowingFluid.Flowing(temporalFluidProperties())
    );

    public static final DeferredItem<BucketItem> TEMPORAL_FLUID_BUCKET = ERItems.ITEMS.register(
            "temporal_fluid_bucket",
            () -> new BucketItem(
                    TEMPORAL_FLUID_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties temporalFluidProperties() {
        return new BaseFlowingFluid.Properties(
                TEMPORAL_FLUID_TYPE, TEMPORAL_FLUID_SOURCE, TEMPORAL_FLUID_FLOWING
        ).bucket(TEMPORAL_FLUID_BUCKET);
    }

    // --- Compatibilité transport par tuyaux (Pipez / Mekanism / AE2) : Mana (Botania) & Source (Ars Nouveau) ---
    public static final DeferredHolder<FluidType, FluidType> LIQUID_MANA_TYPE = FLUID_TYPES.register(
            "liquid_mana",
            () -> new FluidType(FluidType.Properties.create()
                    .density(900)
                    .viscosity(400)
                    .temperature(300)
                    .lightLevel(10)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_MANA_SOURCE = FLUIDS.register(
            "liquid_mana",
            () -> new BaseFlowingFluid.Source(liquidManaProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_MANA_FLOWING = FLUIDS.register(
            "flowing_liquid_mana",
            () -> new BaseFlowingFluid.Flowing(liquidManaProperties())
    );

    public static final DeferredItem<BucketItem> LIQUID_MANA_BUCKET = ERItems.ITEMS.register(
            "liquid_mana_bucket",
            () -> new BucketItem(
                    LIQUID_MANA_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties liquidManaProperties() {
        return new BaseFlowingFluid.Properties(
                LIQUID_MANA_TYPE, LIQUID_MANA_SOURCE, LIQUID_MANA_FLOWING
        ).bucket(LIQUID_MANA_BUCKET);
    }

    public static final DeferredHolder<FluidType, FluidType> LIQUID_SOURCE_TYPE = FLUID_TYPES.register(
            "liquid_source",
            () -> new FluidType(FluidType.Properties.create()
                    .density(950)
                    .viscosity(450)
                    .temperature(300)
                    .lightLevel(12)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_SOURCE_SOURCE = FLUIDS.register(
            "liquid_source",
            () -> new BaseFlowingFluid.Source(liquidSourceProperties())
    );

    public static final DeferredHolder<Fluid, FlowingFluid> LIQUID_SOURCE_FLOWING = FLUIDS.register(
            "flowing_liquid_source",
            () -> new BaseFlowingFluid.Flowing(liquidSourceProperties())
    );

    public static final DeferredItem<BucketItem> LIQUID_SOURCE_BUCKET = ERItems.ITEMS.register(
            "liquid_source_bucket",
            () -> new BucketItem(
                    LIQUID_SOURCE_SOURCE.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
            )
    );

    private static BaseFlowingFluid.Properties liquidSourceProperties() {
        return new BaseFlowingFluid.Properties(
                LIQUID_SOURCE_TYPE, LIQUID_SOURCE_SOURCE, LIQUID_SOURCE_FLOWING
        ).bucket(LIQUID_SOURCE_BUCKET);
    }

    private ERFluids() {}

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }
}
