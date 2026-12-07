package com.cellular.cellular.events.disease;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * This event is called after a {@link com.cellular.cellular.disease.DiseaseEffect DiseaseEffect} of ticking behaviour {@link com.cellular.cellular.disease.EffectBehaviour#PASSIVE PASSIVE} has been applied
 */
public class PassiveEffectTickEvent extends DiseaseEvent {

    private final Level level;
    private final DiseaseEffect effect;
    private final int severity;
    private final DiseaseContext ctx;
    
    /** @hidden */
    public PassiveEffectTickEvent(
        long gameTick,
        Disease disease,
        Level level,
        DiseaseEffect effect,
        int severity,
        DiseaseContext ctx
    ){
        super(gameTick, disease);
        this.level = level;
        this.effect = effect;
        this.severity = severity;
        this.ctx = ctx.copy();
    }

    /**
     * This method retrieves the level of the affected entity
     * @return the level the entities which the effect was applied to is on
     */
    public Level getLevel(){
        return level;
    }

    /**
     * This method returns the DiseaseEffect which was applied 
     * @return the effect which was applied on this tick
     */
    public DiseaseEffect getEffect(){
        return effect;
    }

    /**
     * This method returns the severity of the applied effect
     * @return the severity of the effect from the {@link com.cellular.cellular.disease.Disease Disease} that called the event
     */
    public int getSeverity(){
        return severity;
    }

    /**
     * This method retrieves the entity that the effect applied on
     * @return the {@link net.minecraft.world.entity.LivingEntity LivingEntity} which the effect was applied to
     */
    public LivingEntity getInfected(){
        return ctx.entity();
    }

    /**
     * This method provides the context in which the effects apply method was called
     * @return a copy of the application context
     */
    public DiseaseContext getContext(){
        return ctx.copy();
    }

    /** @hidden */
    @Override
    public String toString() {
        return "PassiveEffectTickEvent";
    }
}
