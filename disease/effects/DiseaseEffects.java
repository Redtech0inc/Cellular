package com.cellular.cellular.disease.effects;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.CellularRegistries;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.helpers.RegistryContainer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class DiseaseEffects {
    private DiseaseEffects(){}

    /** @hidden */
    private static final DeferredRegister<DiseaseEffect> DISEASE_EFFECTS = DeferredRegister.create(CellularRegistries.DISEASE_EFFECTS, Cellular.MODID);

    public static final RegistryObject<DiseaseEffect> FLASH_HUNGER = DISEASE_EFFECTS.register("flash_hunger", FlashHunger::new);
    public static final RegistryObject<DiseaseEffect> PERMANENT_BLINDNESS = DISEASE_EFFECTS.register("permanent_blindness", PermanentBlindness::new);
    public static final RegistryObject<DiseaseEffect> LIGHT_MINDED = DISEASE_EFFECTS.register("light_minded", Forgor::new);
    public static final RegistryObject<DiseaseEffect> BIO_MARKER = DISEASE_EFFECTS.register("bio_marker", BioMarker::new);
    public static final RegistryObject<DiseaseEffect> BLOATEDNESS = DISEASE_EFFECTS.register("bloatedness", Bloatedness::new);
    public static final RegistryObject<DiseaseEffect> PSYCHOSIS = DISEASE_EFFECTS.register("psychosis", Psychosis::new);
    public static final RegistryObject<DiseaseEffect> CARDIAC_ARREST = DISEASE_EFFECTS.register("cardiac_arrest", CardiacArrest::new);
    public static final RegistryObject<DiseaseEffect> SPEED_REGENERATION = DISEASE_EFFECTS.register("speed_regeneration", SpeedRegeneration::new);
    public static final RegistryObject<DiseaseEffect> TOUGH_SKIN = DISEASE_EFFECTS.register("tought_skin", ToughSkin::new);
    public static final RegistryObject<DiseaseEffect> BREWER_SYNDROME = DISEASE_EFFECTS.register("brewer_syndrome", BrewersSyndrome::new);

    /** @hidden */
    public static void register(IEventBus bus){
        DISEASE_EFFECTS.register(bus);
    }

    public static final RegistryContainer<DiseaseEffect> DISEASE_EFFECTS_REGISTRY = new RegistryContainer<>();
}