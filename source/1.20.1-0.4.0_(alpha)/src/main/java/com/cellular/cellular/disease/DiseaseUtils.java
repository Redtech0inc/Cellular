package com.cellular.cellular.disease;

import java.util.Collection;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.util.RandomSource;

public class DiseaseUtils {
    
    public static Collection<Symptom> getSymptoms(){
        return Symptoms.DISEASE_SYMPTOMS_REGISTRY.get().getValues();
    }

    public static Symptom getRandomSymptom(RandomSource random){
        return Helpers.getRandomInCollection(getSymptoms(), random); //technically can return null practically not as there will always be the Cellular native symptoms
    }

    @Nullable
    public static Symptom getRandomSymptomInBehaviour(DiseaseBehaviour behaviour, RandomSource random){
        return Helpers.getRandomInCollection(behaviour.getSymptoms().keySet(), random);
    }

    public static Collection<DiseaseEffect> getEffects(){
        return DiseaseEffects.DISEASE_EFFECTS_REGISTRY.get().getValues();
    }

    public static DiseaseEffect getRandomEffect(RandomSource random){
        return Helpers.getRandomInCollection(getEffects(), random); //technically can return null practically not as there will always be the Cellular native effects
    }

    @Nullable
    public static DiseaseEffect getRandomEffectInBehaviour(DiseaseBehaviour behaviour, RandomSource random){
        return Helpers.getRandomInCollection(behaviour.getEffects().keySet(), random);
    }
}
