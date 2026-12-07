package com.cellular.cellular.disease.spreadTypes;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.CellularRegistries;
import com.cellular.cellular.disease.SymptomSpreadType;
import com.cellular.cellular.helpers.RegistryContainer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class SymptomSpreadTypes {
    private SymptomSpreadTypes(){}

    /** @hidden */
    private static final DeferredRegister<SymptomSpreadType> SPREAD_TYPES = DeferredRegister.create(CellularRegistries.SYMPTOM_SPREAD_TYPES, Cellular.MODID);

    public static final RegistryObject<SymptomSpreadType> AIR_BORN = SPREAD_TYPES.register("air_born", AirBorn::new);
    public static final RegistryObject<SymptomSpreadType> TOUCH_BORN = SPREAD_TYPES.register("touch_born", TouchBorn::new);

    /** @hidden */
    public static void register(IEventBus bus){
        SPREAD_TYPES.register(bus);
    }

    public static final RegistryContainer<SymptomSpreadType> SPREAD_TYPES_REGISTRY = new RegistryContainer<>();
}
