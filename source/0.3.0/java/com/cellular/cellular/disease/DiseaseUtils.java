package com.cellular.cellular.disease;

import java.util.Collection;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.world.level.Level;

public class DiseaseUtils {
    
    public static Collection<Symptom> getSymptoms(){
        return Symptoms.DISEASE_SYMPTOMS_REGISTRY.get().getValues();
    }

    @Nullable 
    public static Symptom getRandomSymptom(Level level){
        return Helpers.getRandomInCollection(Symptoms.DISEASE_SYMPTOMS_REGISTRY.get().getValues(), level);
    }

    public static Collection<DiseaseEffect> getEffects(){
        return DiseaseEffects.DISEASE_EFFECTS_REGISTRY.get().getValues();
    }

    @Nullable
    public static DiseaseEffect getRandomEffect(Level level){
        return Helpers.getRandomInCollection(DiseaseEffects.DISEASE_EFFECTS_REGISTRY.get().getValues(), level);
    }

    
}
