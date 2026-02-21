package com.cellular.cellular.disease;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public abstract class Symptom implements DiseaseBehaviourComponent{
    private SymptomSpreadType spreadType;

    public Symptom(SymptomSpreadType spreadType){
        this.spreadType = spreadType;
    }
    
    @Override
    public void onUpdate(DiseaseBehaviour behaviour, int severity, BehaviourUpdateReason reason) {}

    /*public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum){
        return randNum <= 5;
    };*/

    public int minRand(){
        return 0;
    };

    public int maxRand(){
        return 100;
    }

    public SymptomSpreadType getSpreadType(){
        return spreadType;
    }

    public double SpreadChance(int severity, long specialTicksPassed, long age){
        return 10*severity+(int)(0.5*(specialTicksPassed/1200)); //Example scenario: per severity add 10 and per minute of age add 5
    }

    public double SpreadRadius(int severity, long specialTicksPassed, long age){
        return severity+Math.min(specialTicksPassed*0.25,10); //Example scenario: per severity add 1 block and per SpecialTickPassed it i'll add 0.25 blocks until it's at 10 blocks
    }

    public boolean canSpreadTo(LivingEntity entity, int severity, long specialTicksPassed, long age){
        return true;
    }

    public abstract void onSpread(Level level, DiseaseContext ctx, int severity);

    public abstract ResourceLocation getId();

    /*public boolean canSpreadTo(ItemStack stack, int severity, long tickAge){
        return true;
    }*/

    @Override
    public String toString() {
        return getId().toString();
    }
}
