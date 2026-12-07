package com.cellular.cellular.disease;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;

import net.minecraft.world.level.Level;

public abstract class DiseaseEffect implements DiseaseBehaviourComponent{
    private final EffectBehaviour tickingBehaviour;

    public DiseaseEffect(EffectBehaviour tickingBehaviour){
        this.tickingBehaviour = tickingBehaviour;
    }

    /** @hidden */
    @Override
    public void onUpdate(DiseaseBehaviour behaviour, int severity, BehaviourUpdateReason reason) {}

    /** @hidden */
    @Override
    public void onAttributeChange(DiseaseBehaviour behaviour, int severity, String attributeName, BehaviourAttribute<?> attribute) {}

    //used for PASSIVE ticking type Only
    public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum){
        return randNum < 50; //50 percent chance
    }

    public abstract void apply(Level level, DiseaseContext ctx, int severity);

    /** @hidden */
    @Override
    public int minRand(){
        return 0;
    };

    /** @hidden */
    @Override
    public int maxRand(){
        return 100;
    }

    public EffectBehaviour getTickingBehaviour(){
        return tickingBehaviour;
    }

    public double mutationChance(int severity, long specialTicksPassed, long age){
        return 10*severity+(int)(0.5*(specialTicksPassed/24));
    }

    public void mutate(Level level, Disease disease, int severity, long specialTicksPassed, long age){
        DiseaseUtils.mutate(level, disease, this);
    }
    
    /** @hidden */
    @Override
    public boolean canNaturallyGenerate() {
        return true;
    }

    /** @hidden */
    @Override
    public int getGenerationWeight(DiseaseType type) {
        return 10;
    }

    @Override
    public String toString() {
        return getName().getString();
    }
}