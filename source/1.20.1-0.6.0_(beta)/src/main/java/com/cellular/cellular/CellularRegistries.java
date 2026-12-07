package com.cellular.cellular;

import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
//import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.SymptomSpreadType;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * This class holds all RegistryKeys linked to Registries associated with Cellular
 */
public class CellularRegistries {
    private CellularRegistries(){}

    /**
     * This Registry holds all DiseaseTypes
     * @see com.cellular.cellular.disease.DiseaseType DiseaseType Interface
     * @see com.cellular.cellular.disease.diseaseTypes.DiseaseTypes DiseaseTypes (all cellular native types)
     */
    public static final ResourceKey<Registry<DiseaseType>> DISEASE_TYPES = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "disease_types"));
    
    /**
     * This Registry holds all SymptomSpreadTypes
     * @see com.cellular.cellular.disease.SymptomSpreadType SymptomSpreadType Interface
     * @see com.cellular.cellular.disease.spreadTypes.SymptomSpreadTypes SymptomSpreadTypes (all cellular native types)
     */
    public static final ResourceKey<Registry<SymptomSpreadType>> SYMPTOM_SPREAD_TYPES = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "symptom_spread_types"));

    /**
     * This Registry holds all Symptoms
     * @see com.cellular.cellular.disease.Symptom Symptom class (abstract)
     * @see com.cellular.cellular.disease.symptoms.Symptoms Symptoms (all cellular native symptoms)
     */
    public static final ResourceKey<Registry<Symptom>> DISEASE_SYMPTOMS = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "disease_symptoms"));

    /**
     * This Registry holds all DiseaseEffects (effects)
     * @see com.cellular.cellular.disease.DiseaseEffect DiseaseEffect class (abstract)
     * @see com.cellular.cellular.disease.effects.DiseaseEffects DiseaseEffects (all cellular native effects)
     */
    public static final ResourceKey<Registry<DiseaseEffect>> DISEASE_EFFECTS = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "disease_effects"));
}