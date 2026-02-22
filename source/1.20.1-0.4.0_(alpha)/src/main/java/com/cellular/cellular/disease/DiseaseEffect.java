package com.cellular.cellular.disease;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public abstract class DiseaseEffect implements DiseaseBehaviourComponent{
    private final EffectBehaviour tickingBehaviour;

    public DiseaseEffect(EffectBehaviour tickingBehaviour){
        this.tickingBehaviour = tickingBehaviour;
    }

    @Override
    public void onUpdate(DiseaseBehaviour behaviour, int severity, BehaviourUpdateReason reason) {}

    //used for PASSIVE ticking type Only
    public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum){
        return randNum < 50; //50 percent chance
    }

    public abstract void apply(Level level, DiseaseContext ctx, int severity);

    public int minRand(){
        return 0;
    };

    public int maxRand(){
        return 100;
    }

    public EffectBehaviour getTickingBehaviour(){
        return tickingBehaviour;
    }

    public double mutationChance(int severity, long specialTicksPassed, long age){
        return 10*severity+(int)(0.5*(specialTicksPassed/1200));
    }

    public abstract void mutate(Level level, DiseaseBehaviour behaviour, int severity, long specialTicksPassed, long age);

    public abstract ResourceLocation getId();

    @Override
    public String toString() {
        return getId().toString();
    }
}