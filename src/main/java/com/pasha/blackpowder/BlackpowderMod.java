package com.pasha.blackpowder;

import com.pasha.blackpowder.config.BlackpowderConfig;
import com.pasha.blackpowder.network.ModNetwork;
import com.pasha.blackpowder.registry.ModCreativeTabs;
import com.pasha.blackpowder.registry.ModEntities;
import com.pasha.blackpowder.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BlackpowderMod.MOD_ID)
public class BlackpowderMod {
    public static final String MOD_ID = "blackpowder";

    public BlackpowderMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BlackpowderConfig.SPEC);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
