package com.cellular.cellular;

import com.cellular.cellular.brewing.DrunkEffect;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllMobEffects {
    
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Cellular.MODID);

    public static final RegistryObject<MobEffect> DRUNK = EFFECTS.register("drunk", DrunkEffect::new);

    public static void register(IEventBus moBus){
        EFFECTS.register(moBus);
    }
}
