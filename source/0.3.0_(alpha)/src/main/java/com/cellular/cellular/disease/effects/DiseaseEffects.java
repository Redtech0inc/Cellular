package com.cellular.cellular.disease.effects;

import java.util.function.Supplier;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.CellularRegistries;
import com.cellular.cellular.disease.DiseaseEffect;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

public class DiseaseEffects {

    public static final DeferredRegister<DiseaseEffect> DISEASE_EFFECTS = DeferredRegister.create(CellularRegistries.DISEASE_EFFECT, Cellular.MODID);

    public static final RegistryObject<DiseaseEffect> FLASH_HUNGER = DISEASE_EFFECTS.register("flash_hunger", FlashHunger::new);
    public static final RegistryObject<DiseaseEffect> PERMANENT_BLINDNESS = DISEASE_EFFECTS.register("permanent_blindness", PermanentBlindness::new);
    public static final RegistryObject<DiseaseEffect> LIGHT_MINDED = DISEASE_EFFECTS.register("light_minded", Forgor::new);

    public static void register(IEventBus bus){
        DISEASE_EFFECTS.register(bus);
    }

    public static final Supplier<IForgeRegistry<DiseaseEffect>> DISEASE_EFFECTS_REGISTRY = DISEASE_EFFECTS.makeRegistry(()->new RegistryBuilder<>());
}
