package com.cellular.cellular.disease.diseaseTypes;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.CellularRegistries;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.helpers.RegistryContainer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class DiseaseTypes {
    private DiseaseTypes(){}
    
    /** @hidden */
    private static final DeferredRegister<DiseaseType> DISEASE_TYPE = DeferredRegister.create(CellularRegistries.DISEASE_TYPES, Cellular.MODID);
    
    public static final RegistryObject<DiseaseType> BACTERIA = DISEASE_TYPE.register("bacteria", Bacteria::new);
    public static final RegistryObject<DiseaseType> VIRUS = DISEASE_TYPE.register("virus", Virus::new);

    /** @hidden */
    public static void register(IEventBus bus){
        DISEASE_TYPE.register(bus);
    }

    public static final RegistryContainer<DiseaseType> DISEASE_TYPES_REGISTRY = new RegistryContainer<>();
}
