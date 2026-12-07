package com.cellular.cellular.disease.symptoms;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.CellularRegistries;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.helpers.RegistryContainer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class Symptoms {
    private Symptoms(){}

    /** @hidden */
    private static final DeferredRegister<Symptom> SYMPTOMS = DeferredRegister.create(CellularRegistries.DISEASE_SYMPTOMS, Cellular.MODID);

    public static final RegistryObject<Symptom> COUGHING = SYMPTOMS.register("coughing", Coughing::new);
    public static final RegistryObject<Symptom> SNEEZING = SYMPTOMS.register("sneezing", Sneezing::new);

    /** @hidden */
    public static void register(IEventBus bus){
        SYMPTOMS.register(bus);
    }

    public static final RegistryContainer<Symptom> DISEASE_SYMPTOMS_REGISTRY = new RegistryContainer<>();
}