package com.cellular.cellular.disease.symptoms;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.spreadTypes.SymptomSpreadTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class Coughing extends Symptom {
    
    public Coughing(){
        super(SymptomSpreadTypes.AIR_BORN);
    }

    @Override
    public void onSpread(Level level, DiseaseContext ctx, int severity) {
        if(Config.LOG_SYMPTOMS.get()) Cellular.LOGGER.info("Applied Coughing of severity {} with {}",severity,ctx);
    }

    @Override
    public double spreadRadius(int severity, long specialTicksPassed, long age) {
        return severity*0.3;
    }

    @Override
    public double spreadChance(int severity, long specialTicksPassed, long age){
        return 5 * severity + Math.min((int)(specialTicksPassed/24), 10);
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
        return Component.translatable("disease.symptom.cellular.coughing").withStyle(ChatFormatting.YELLOW);
    }
}
