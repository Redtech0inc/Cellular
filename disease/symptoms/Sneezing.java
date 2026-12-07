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

public class Sneezing extends Symptom {

    public Sneezing(){
        super(SymptomSpreadTypes.AIR_BORN);
    }
    
    @Override
    public void onSpread(Level level, DiseaseContext ctx, int severity) {
        if(Config.LOG_SYMPTOMS.get()) Cellular.LOGGER.info("Applied Sneezing of severity {} with {}",severity,ctx);
    }

    @Override
    public double spreadRadius(int severity, long specialTicksPassed, long age) {
        return severity+Math.min(specialTicksPassed*0.1,5);
    }

    @Override
    public double spreadChance(int severity, long specialTicksPassed, long age){
        return severity*10+Math.min(specialTicksPassed/12, 30); //reach 80% at least
    }

    @Override
    public ResourceLocation getId() {
        return Symptoms.SNEEZING.getId();
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.symptom.cellular.sneezing").withStyle(ChatFormatting.GREEN);
    }
}
