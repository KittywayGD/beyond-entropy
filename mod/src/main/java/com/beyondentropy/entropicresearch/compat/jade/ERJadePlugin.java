package com.beyondentropy.entropicresearch.compat.jade;

import com.beyondentropy.entropicresearch.EntropicResearch;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlock;
import com.beyondentropy.entropicresearch.machine.AbstractMachineBlockEntity;
import com.beyondentropy.entropicresearch.machine.MachineState;
import com.beyondentropy.entropicresearch.machine.upgrade.IUpgradeableMachine;
import com.beyondentropy.entropicresearch.machine.generator.SolidGeneratorBlockEntity;
import com.beyondentropy.entropicresearch.machine.pump.WaterPumpBlockEntity;
import com.beyondentropy.entropicresearch.machine.reactor.ChemicalReactorBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamBoilerBlockEntity;
import com.beyondentropy.entropicresearch.machine.steam.SteamTurbineBlockEntity;
import com.beyondentropy.entropicresearch.machine.washer.FluidWasherBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.blastfurnace.BlastFurnaceControllerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.cleanroom.CleanroomBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.convergence.ConvergenceChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.distillation.DistillationTowerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.entropy.EntropyReverserBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.extreme.ExtremeAssemblerBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.fusion.FusionChamberBlockEntity;
import com.beyondentropy.entropicresearch.multiblock.plasma.PlasmaSynthesizerBlockEntity;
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
import net.minecraft.world.level.block.entity.BlockEntity;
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
 * Plugin Jade d'Entropic Research (ART-11) :
 * Affiche en direct l'état diagnostique, la progression, la température, la formation multiblock
 * et la production FE/vapeur quand on regarde n'importe quelle machine du mod.
 */
@WailaPlugin
public final class ERJadePlugin implements IWailaPlugin {
    public static final ResourceLocation MACHINE_INFO = EntropicResearch.id("machine_info");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, AbstractMachineBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, FluidWasherBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, ChemicalReactorBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, SolidGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, SteamBoilerBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, SteamTurbineBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, WaterPumpBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, BlastFurnaceControllerBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, DistillationTowerBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, CleanroomBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, ConvergenceChamberBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, PlasmaSynthesizerBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, EntropyReverserBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, FusionChamberBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, ExtremeAssemblerBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, ResearchBenchBlockEntity.class);
        registration.registerBlockDataProvider(MachineDataProvider.INSTANCE, EntropicSieveBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, AbstractMachineBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, ResearchBenchBlock.class);
        registration.registerBlockComponent(MachineComponentProvider.INSTANCE, EntropicSieveBlock.class);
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
            if (be instanceof AbstractMachineBlockEntity<?> machine) {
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
            } else if (be instanceof BlastFurnaceControllerBlockEntity bf) {
                tag.putBoolean("er_formed", bf.isFormed());
                tag.putInt("er_temp", bf.getTemperature());
                tag.putInt("er_max_temp", BlastFurnaceControllerBlockEntity.MAX_TEMP);
                tag.putInt("er_state", bf.getMachineState().ordinal());
                tag.putInt("er_progress", bf.getProgress());
                tag.putInt("er_max_progress", bf.getMaxProgress());
            } else if (be instanceof DistillationTowerBlockEntity tower) {
                tag.putBoolean("er_formed", tower.isFormed());
                tag.putInt("er_state", tower.getMachineState().ordinal());
                tag.putInt("er_progress", tower.getProgress());
                tag.putInt("er_max_progress", tower.getMaxProgress());
            } else if (be instanceof CleanroomBlockEntity cleanroom) {
                tag.putBoolean("er_formed", cleanroom.isFormed());
                tag.putInt("er_state", cleanroom.getMachineState().ordinal());
                tag.putInt("er_progress", cleanroom.getProgress());
                tag.putInt("er_max_progress", cleanroom.getMaxProgress());
            } else if (be instanceof ConvergenceChamberBlockEntity chamber) {
                tag.putBoolean("er_formed", chamber.isFormed());
                tag.putInt("er_state", chamber.getMachineState().ordinal());
                tag.putInt("er_progress", chamber.getProgress());
                tag.putInt("er_max_progress", chamber.getMaxProgress());
            } else if (be instanceof PlasmaSynthesizerBlockEntity plasma) {
                tag.putBoolean("er_formed", plasma.isFormed());
                tag.putInt("er_state", plasma.getMachineState().ordinal());
                tag.putInt("er_progress", plasma.getProgress());
                tag.putInt("er_max_progress", plasma.getMaxProgress());
            } else if (be instanceof EntropyReverserBlockEntity reverser) {
                tag.putBoolean("er_formed", reverser.isFormed());
                tag.putInt("er_state", reverser.getMachineState().ordinal());
                tag.putInt("er_progress", reverser.getProgress());
                tag.putInt("er_max_progress", reverser.getMaxProgress());
            } else if (be instanceof FusionChamberBlockEntity fusion) {
                tag.putBoolean("er_formed", fusion.isFormed());
                tag.putInt("er_state", fusion.getMachineState().ordinal());
                tag.putInt("er_progress", fusion.getProgress());
                tag.putInt("er_max_progress", fusion.getMaxProgress());
            } else if (be instanceof ExtremeAssemblerBlockEntity extreme) {
                tag.putBoolean("er_formed", extreme.isFormed());
                tag.putInt("er_state", extreme.getMachineState().ordinal());
                tag.putInt("er_progress", extreme.getProgress());
                tag.putInt("er_max_progress", extreme.getMaxProgress());
            } else if (be instanceof ResearchBenchBlockEntity bench) {
                tag.putInt("er_research_idx", bench.getSelectedIndex());
                tag.putBoolean("er_researching", bench.isResearching());
                tag.putInt("er_progress", bench.getProgress());
                tag.putInt("er_max_progress", bench.getMaxProgress());
            } else if (be instanceof EntropicSieveBlockEntity sieve) {
                tag.putInt("er_state", sieve.getMachineState().ordinal());
                tag.putInt("er_progress", sieve.getProgress());
                tag.putInt("er_max_progress", sieve.getMaxProgress());
            }
            if (be instanceof IUpgradeableMachine upgradeable) {
                upgradeable.getUpgrades().appendJadeData(tag);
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
                    case NO_ENERGY -> ChatFormatting.RED;
                    case IDLE -> ChatFormatting.GRAY;
                };
                tooltip.add(Component.translatable("jade.entropic_research.status",
                        Component.translatable(state.translationKey())).withStyle(color));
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
        }
    }
}
