package com.precision.nuclear;

import gregtech.api.GregTechAPI;
import gregtech.api.metatileentity.registry.MTEManager;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = NuclearModule.MODID)
public final class VoidStudioRegistry {
    @SubscribeEvent
    public static void register(MTEManager.MTERegistryEvent event) {
        GregTechAPI.mteManager.createRegistry(NuclearModule.MODID);
    }
}
