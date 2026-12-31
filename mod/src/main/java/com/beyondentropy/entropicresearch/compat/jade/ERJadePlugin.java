package com.beyondentropy.entropicresearch.compat.jade;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.compat.ae2.MECraftingTreeAnalyzerBlock;
import com.beyondentropy.entropicresearch.compat.ae2.MECraftingTreeAnalyzerBlockEntity;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.machine.AutoOutputConfig;
import com.beyondentropy.entropicresearch.machine.IAutoOutputMachine;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.RelativeSide;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorBlockEntity;
import com.beyondentropy.entropicresearch.machine.pump.WaterPumpBlockEntity;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineBlockEntity;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.washer.FluidWasherBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.AbstractMultiblockControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.IMultiblockController;
import com.beyondentropy.entropicresearch.multiblock.MachineDiagnosis;
import com.beyondentropy.entropicresearch.multiblock.StructuralTier;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlock;
import com.beyondentropy.entropicresearch.multiblock.port.ElectricHeaterPortBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.port.RedstonePortBlock;
import com.beyondentropy.entropicresearch.multiblock.port.RedstonePortBlockEntity;
import com.beyondentropy.entropicresearch.research.ERResearches;
import com.beyondentropy.entropicresearch.research.ResearchBenchBlock;
import com.beyondentropy.entropicresearch.research.ResearchBenchBlockEntity;
import com.beyondentropy.entropicresearch.research.ResearchDefinition;
import com.beyondentropy.entropicresearch.skyblock.EntropicSieveBlock;
import com.beyondentropy.entropicresearch.skyblock.EntropicSieveBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Plugin Jade d'Entropic Research (ART-11 / Phase A.5) :
 * Affiche en direct l'état diagnostique, la progression, la température, la formation multiblock,
 * le grade structurel ({@link StructuralTier}) et la production FE/vapeur.
 */
@WailaPlugin
public final class ERJadePlugin implements IWailaPlugin {
    public static final ResourceLocation MACHINE_INFO = EntropicResearch.id("machine_info");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, AbstractMachineBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, AbstractMultiblockControllerBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, FluidWasherBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, ChemicalReactorBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, SolidGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, SteamBoilerBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, SteamTurbineBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, WaterPumpBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, ResearchBenchBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, EntropicSieveBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, RedstonePortBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, ElectricHeaterPortBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, MECraftingTreeAnalyzerBlockEntity.class);
        if (ModList.get().isLoaded("hostilenetworks")) {
            try {
                @SuppressWarnings("unchecked")
                Class<? extends BlockEntity> lootFabTile = (Class<? extends BlockEntity>)
                        Class.forName("dev.shadowsoffire.hostilenetworks.tile.LootFabTileEntity");
                registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, lootFabTile);
            } catch (Throwable t) {
                EntropicResearch.LOGGER.warn("[ERJadePlugin] Unable to register HNN LootFabTileEntity data provider", t);
            }
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, AbstractMachineBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, ResearchBenchBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, EntropicSieveBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, RedstonePortBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, ElectricHeaterPortBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, MECraftingTreeAnalyzerBlock.class);
        if (ModList.get().isLoaded("hostilenetworks")) {
            try {
                @SuppressWarnings("unchecked")
                Class<? extends Block> lootFabBlock = (Class<? extends Block>)
                        Class.forName("dev.shadowsoffire.hostilenetworks.block.LootFabBlock");
                registration.registerBlockComponent(MachineComponentProvider.INSTANCE, lootFabBlock);
            } catch (Throwable t) {
                EntropicResearch.LOGGER.warn("[ERJadePlugin] Unable to register HNN LootFabBlock component provider", t);
            }
        }
    }

    private enum MachineDataProvider implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return MACHINE_INFO;
        }

        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            BlockEntity be = accessor.getBlockEntity();
            if (be instanceof IMultiblockController multiblock) {
                multiblock.appendJadeData(tag);
            } else if (be instanceof AbstractMachineBlockEntity<?> machine) {
                tag.putInt("er_state", machine.getMachineState().ordinal());
                tag.putInt("er_progress", machine.getProgress());
                tag.putInt("er_max_progress", machine.getMaxProgress());
            } else if (be instanceof FluidWasherBlockEntity washer) {
                tag.putInt("er_state", washer.getMachineState().ordinal());
                tag.putInt("er_progress", washer.getProgress());
                tag.putInt("er_max_progress", washer.getMaxProgress());
            } else if (be instanceof ChemicalReactorBlockEntity reactor) {
                tag.putInt("er_state", reactor.getMachineState().ordinal());
                tag.putInt("er_progress", reactor.getProgress());
                tag.putInt("er_max_progress", reactor.getMaxProgress());
            } else if (be instanceof SolidGeneratorBlockEntity gen) {
                tag.putInt("er_gen_rate", gen.isBurning() ? SolidGeneratorBlockEntity.GENERATION_PER_TICK : 0);
            } else if (be instanceof SteamBoilerBlockEntity boiler) {
                tag.putInt("er_temp", boiler.getTemperature());
                tag.putInt("er_max_temp", SteamBoilerBlockEntity.MAX_TEMP);
                tag.putInt("er_steam_rate",
                        boiler.getTemperature() >= SteamBoilerBlockEntity.BOIL_TEMP
                                && boiler.getWaterTank().getFluidAmount() >= SteamBoilerBlockEntity.WATER_PER_TICK
                                ? SteamBoilerBlockEntity.STEAM_PER_TICK : 0);
            } else if (be instanceof SteamTurbineBlockEntity turbine) {
                tag.putInt("er_gen_rate", turbine.isActive() ? SteamTurbineBlockEntity.GENERATION_PER_TICK : 0);
            } else if (be instanceof WaterPumpBlockEntity pump) {
                tag.putBoolean("er_pump_active", pump.isActive());
                tag.putInt("er_pump_rate", pump.isActive() ? WaterPumpBlockEntity.WATER_PER_TICK : 0);
                tag.putInt("er_pump_water", pump.getWaterAmount());
            } else if (be instanceof ResearchBenchBlockEntity bench) {
                tag.putInt("er_research_idx", bench.getSelectedIndex());
                tag.putBoolean("er_researching", bench.isResearching());
                tag.putInt("er_progress", bench.getProgress());
                tag.putInt("er_max_progress", bench.getMaxProgress());
            } else if (be instanceof EntropicSieveBlockEntity sieve) {
                tag.putInt("er_state", sieve.getMachineState().ordinal());
                tag.putInt("er_progress", sieve.getProgress());
                tag.putInt("er_max_progress", sieve.getMaxProgress());
            } else if (be instanceof RedstonePortBlockEntity rsPort) {
                tag.putInt("er_rs_mode", rsPort.getMode().ordinal());
                tag.putBoolean("er_rs_powered", accessor.getLevel() != null && rsPort.isPowered(accessor.getLevel()));
                tag.putInt("er_rs_comp", rsPort.getComparatorSignal());
            } else if (be instanceof ElectricHeaterPortBlockEntity heater) {
                tag.putBoolean("er_heater_active", heater.isHeatingActive());
                tag.putInt("er_heater_target", heater.getTargetTemperature());
                tag.putInt("er_heater_fe_t", heater.getLastFePerTick());
                tag.putInt("er_heater_energy", heater.getEnergyStored());
            } else if (be instanceof MECraftingTreeAnalyzerBlockEntity analyzer) {
                tag.putBoolean("er_analyzer_connected", analyzer.isConnectedToGrid());
            }
            if (be instanceof IUpgradeableMachine upgradeable) {
                upgradeable.getUpgrades().appendJadeData(tag);
            }
            if (be instanceof IAutoOutputMachine autoOutputMachine) {
                tag.putInt("er_auto_output", autoOutputMachine.getAutoOutputConfig().pack());
            }
        }
    }

    private enum MachineComponentProvider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return MACHINE_INFO;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();

            if (data.contains("er_formed")) {
                boolean formed = data.getBoolean("er_formed");
                tooltip.add(Component.translatable(
                        formed ? "jade.entropic_research.formed" : "jade.entropic_research.incomplete"
                ).withStyle(formed ? ChatFormatting.GREEN : ChatFormatting.RED));
            }

            if (data.contains("er_tier")) {
                StructuralTier tier = StructuralTier.byLevel(data.getInt("er_tier"));
                if (tier != StructuralTier.NONE) {
                    tooltip.add(Component.translatable(
                            "jade.entropic_research.structural_tier",
                            Component.translatable(tier.translationKey())
                    ).withStyle(ChatFormatting.AQUA));
                }
            }

            if (data.contains("er_temp")) {
                int temp = data.getInt("er_temp");
                int maxTemp = data.getInt("er_max_temp");
                ChatFormatting color = temp >= 1200 ? ChatFormatting.RED
                        : temp >= 100 ? ChatFormatting.GOLD : ChatFormatting.GRAY;
                tooltip.add(Component.translatable("tooltip.entropic_research.temperature", temp, maxTemp)
                        .withStyle(color));
            }

            if (data.contains("er_steam_rate")) {
                int rate = data.getInt("er_steam_rate");
                tooltip.add(Component.translatable("jade.entropic_research.steam_output", rate)
                        .withStyle(rate > 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY));
            }

            if (data.contains("er_pump_active")) {
                boolean active = data.getBoolean("er_pump_active");
                if (active) {
                    tooltip.add(Component.translatable(
                            "jade.entropic_research.water_pump_active",
                            data.getInt("er_pump_rate"),
                            data.getInt("er_pump_water"),
                            WaterPumpBlockEntity.WATER_CAPACITY
                    ).withStyle(ChatFormatting.AQUA));
                } else {
                    tooltip.add(Component.translatable("message.entropic_research.water_pump.no_source")
                            .withStyle(ChatFormatting.GOLD));
                }
            }

            if (data.contains("er_gen_rate")) {
                int rate = data.getInt("er_gen_rate");
                tooltip.add(Component.translatable("jade.entropic_research.generation", rate)
                        .withStyle(rate > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            }

            if (data.contains("er_research_idx")) {
                ResearchDefinition def = ERResearches.byIndex(data.getInt("er_research_idx"));
                tooltip.add(Component.translatable(
                        "jade.entropic_research.research_selected",
                        Component.translatable(def.titleKey())
                ).withStyle(ChatFormatting.AQUA));
            }

            if (data.contains("er_state")) {
                MachineState state = MachineState.byOrdinal(data.getInt("er_state"));
                ChatFormatting color = switch (state) {
                    case WORKING -> ChatFormatting.GREEN;
                    case BLOCKED_OUTPUT -> ChatFormatting.GOLD;
                    case NO_ENERGY, PAUSED -> ChatFormatting.RED;
                    case BOOTING -> ChatFormatting.AQUA;
                    case IDLE -> ChatFormatting.GRAY;
                };
                tooltip.add(Component.translatable("jade.entropic_research.status",
                        Component.translatable(state.translationKey())).withStyle(color));
            }

            if (data.contains("er_rs_mode")) {
                RedstonePortBlockEntity.RedstoneMode mode = RedstonePortBlockEntity.RedstoneMode.byOrdinal(data.getInt("er_rs_mode"));
                boolean powered = data.getBoolean("er_rs_powered");
                tooltip.add(Component.translatable(mode.jadeKey())
                        .withStyle(mode == RedstonePortBlockEntity.RedstoneMode.ACTIVE_ON_HIGH ? ChatFormatting.GREEN : ChatFormatting.RED));
                tooltip.add(Component.translatable(
                        powered ? "jade.entropic_research.redstone_signal_on" : "jade.entropic_research.redstone_signal_off",
                        data.getInt("er_rs_comp")
                ).withStyle(powered ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
            }

            if (data.contains("er_heater_active")) {
                boolean active = data.getBoolean("er_heater_active");
                if (active) {
                    tooltip.add(Component.translatable(
                            "jade.entropic_research.electric_heater.active",
                            data.getInt("er_heater_target"),
                            data.getInt("er_heater_fe_t")
                    ).withStyle(ChatFormatting.GOLD));
                } else {
                    tooltip.add(Component.translatable("jade.entropic_research.electric_heater.idle")
                            .withStyle(ChatFormatting.GRAY));
                }
                tooltip.add(Component.translatable(
                        "jade.entropic_research.electric_heater.energy",
                        data.getInt("er_heater_energy"),
                        ElectricHeaterPortBlockEntity.CAPACITY
                ).withStyle(ChatFormatting.RED));
            }

            if (data.contains("er_analyzer_connected")) {
                boolean connected = data.getBoolean("er_analyzer_connected");
                tooltip.add(Component.translatable(
                        connected
                                ? "jade.entropic_research.me_crafting_tree_analyzer.connected"
                                : "jade.entropic_research.me_crafting_tree_analyzer.disconnected"
                ).withStyle(connected ? ChatFormatting.AQUA : ChatFormatting.GRAY));
            }

            if (data.contains("er_diagnosis")) {
                MachineDiagnosis diagnosis = MachineDiagnosis.load(
                        data, "er_diagnosis", accessor.getLevel().registryAccess());
                if (diagnosis != null) {
                    diagnosis.problems().forEach(problem ->
                            tooltip.add(problem.detail().copy().withStyle(ChatFormatting.GOLD)));
                }
            }

            if (data.contains("er_boot_pct")) {
                tooltip.add(Component.translatable("jade.entropic_research.booting", data.getInt("er_boot_pct"))
                        .withStyle(ChatFormatting.AQUA));
            }

            if (data.contains("er_max_progress")) {
                int max = data.getInt("er_max_progress");
                int prog = data.getInt("er_progress");
                if (max > 0 && prog > 0) {
                    int pct = Math.min(100, (prog * 100) / max);
                    tooltip.add(Component.translatable("jade.entropic_research.progress", pct)
                            .withStyle(ChatFormatting.YELLOW));
                }
            }

            if (data.contains("er_upg_speed") || data.contains("er_upg_eff") || data.contains("er_upg_par")) {
                tooltip.add(Component.translatable(
                        "jade.entropic_research.upgrades",
                        data.getInt("er_upg_speed"),
                        data.getInt("er_upg_eff"),
                        Math.max(1, data.getInt("er_upg_par"))
                ).withStyle(ChatFormatting.AQUA));
            }

            if (data.contains("er_auto_output")) {
                int packed = data.getInt("er_auto_output");
                int mask = packed & AutoOutputConfig.ALL_SIDES_MASK;
                boolean autoOn = AutoOutputConfig.isPackedAutoEnabled(packed);
                if (mask != 0) {
                    Component sidesLabel;
                    if (mask == AutoOutputConfig.ALL_SIDES_MASK) {
                        sidesLabel = Component.translatable("side.entropic_research.all");
                    } else {
                        net.minecraft.network.chat.MutableComponent list = Component.empty();
                        boolean first = true;
                        for (RelativeSide side : RelativeSide.VALUES) {
                            if (AutoOutputConfig.isPackedSideEnabled(packed, side)) {
                                if (!first) {
                                    list.append(Component.literal(", "));
                                }
                                list.append(Component.translatable(side.translationKey()));
                                first = false;
                            }
                        }
                        sidesLabel = list;
                    }
                    tooltip.add(Component.translatable(
                            autoOn
                                    ? "jade.entropic_research.auto_output_on"
                                    : "jade.entropic_research.auto_output_off",
                            sidesLabel
                    ).withStyle(autoOn ? ChatFormatting.AQUA : ChatFormatting.GRAY));
                }
            }
        }
    }
}
