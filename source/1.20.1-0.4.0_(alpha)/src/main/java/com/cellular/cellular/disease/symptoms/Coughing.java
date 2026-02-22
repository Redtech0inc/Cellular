package com.cellular.cellular.disease.symptoms;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.SymptomSpreadType;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class Coughing extends Symptom {
    
    public Coughing(){
        super(SymptomSpreadType.AIR_BORNE);
    }

    @Override
    public void onSpread(Level level, DiseaseContext ctx, int severity) {
        Cellular.LOGGER.info("Applied Coughing of severity: {} with context: {}",severity,ctx);
    }

    /*@Override
    public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum) {
        return randNum < 0.5*severity;
    }*/

    @Override
    public ResourceLocation getId() {
        return Symptoms.COUGHING.getId();
    }

    @Override
    public Component getName() {
        return Component.literal("Coughing");
    }
}
