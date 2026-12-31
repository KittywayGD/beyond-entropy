package com.beyondentropy.entropicresearch;

import com.beyondentropy.entropicresearch.advancement.ERTriggers;
import com.beyondentropy.entropicresearch.fluid.ERFluids;
import com.beyondentropy.entropicresearch.material.ERMaterials;
import com.beyondentropy.entropicresearch.network.ERNetwork;
import com.beyondentropy.entropicresearch.registry.ERBlockEntities;
import com.beyondentropy.entropicresearch.registry.ERBlocks;
import com.beyondentropy.entropicresearch.registry.ERCreativeTabs;
import com.beyondentropy.entropicresearch.registry.ERDataComponents;
import com.beyondentropy.entropicresearch.registry.ERItems;
import com.beyondentropy.entropicresearch.registry.ERMenus;
import com.beyondentropy.entropicresearch.registry.ERRecipes;
import com.beyondentropy.entropicresearch.registry.ERWorldGen;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(EntropicResearch.MOD_ID)
public final class EntropicResearch {
    public static final String MOD_ID = "entropic_research";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EntropicResearch(IEventBus modEventBus, ModContainer modContainer) {
        ERMaterials.bootstrap();

        ERBlocks.register(modEventBus);
        ERItems.register(modEventBus);
        ERFluids.register(modEventBus);
        ERBlockEntities.register(modEventBus);
        ERMenus.register(modEventBus);
        ERRecipes.register(modEventBus);
        ERDataComponents.register(modEventBus);
        ERTriggers.register(modEventBus);
        ERWorldGen.register(modEventBus);
        ERCreativeTabs.register(modEventBus);
        modEventBus.addListener(ERNetwork::registerPayloads);

        modContainer.registerConfig(ModConfig.Type.SERVER, ERConfig.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ERConfig.CLIENT_SPEC);

        LOGGER.info("Entropic Research initialized (modId={})", MOD_ID);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
