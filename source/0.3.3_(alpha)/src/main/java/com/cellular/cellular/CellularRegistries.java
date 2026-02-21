package com.cellular.cellular;

import com.cellular.cellular.disease.DiseaseEffect;
//import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.Symptom;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class CellularRegistries {
    //public static final ResourceKey<Registry<Disease>> DISEASE = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Cellular.MODID,"disease"));

    public static final ResourceKey<Registry<Symptom>> DISEASE_SYMPTOM = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "disease_symptoms"));

    public static final ResourceKey<Registry<DiseaseEffect>> DISEASE_EFFECT = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "disease_effects"));
}