package com.cellular.cellular.events.disease;

import com.cellular.cellular.Cellular;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

@Mod.EventBusSubscriber(modid = Cellular.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
class DiseaseEventControllerFMLListener {
    private DiseaseEventControllerFMLListener(){}
    
    @SubscribeEvent
    public static void FMLLoadCompleteEvent(FMLLoadCompleteEvent event){
        DiseaseEventController.markReady();
    }
}