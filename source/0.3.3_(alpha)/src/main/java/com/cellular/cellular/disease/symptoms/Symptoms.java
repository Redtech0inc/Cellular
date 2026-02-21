package com.cellular.cellular.disease.symptoms;

import java.util.function.Supplier;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.CellularRegistries;
import com.cellular.cellular.disease.Symptom;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

public class Symptoms {
    
    public static final DeferredRegister<Symptom> SYMPTOMS = DeferredRegister.create(CellularRegistries.DISEASE_SYMPTOM, Cellular.MODID);

    public static final RegistryObject<Symptom> COUGHING = SYMPTOMS.register("coughing", Coughing::new);

    public static void register(IEventBus bus){
        SYMPTOMS.register(bus);
    }

    public static final Supplier<IForgeRegistry<Symptom>> DISEASE_SYMPTOMS_REGISTRY = SYMPTOMS.makeRegistry(()-> new RegistryBuilder<>());
}
