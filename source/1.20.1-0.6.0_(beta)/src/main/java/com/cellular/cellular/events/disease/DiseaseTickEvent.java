package com.cellular.cellular.events.disease;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseContext;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * This event is called after very time a disease ticks
 */
public class DiseaseTickEvent extends DiseaseEvent {

    private final LivingEntity infected;
    private final Level level;
    private final DiseaseContext ctx;
    
    /** @hidden */
    public DiseaseTickEvent(long gameTick, Disease disease, Level level, LivingEntity infected, DiseaseContext ctx){
        super(gameTick, disease);
        this.level = level;
        this.infected = infected;
        this.ctx = ctx.copy();
    }

    /**
     * This method is to retrieve the  provided level
     * @return the level the infected is in
     */
    public Level getLevel(){
        return level;
    }

    /**
     * This method retrieves the infected entity
     * @return a {@link net.minecraft.world.entity.LivingEntity LivingEntity} that carries this disease
     */
    public LivingEntity getInfected(){
        return infected;
    }

    /**
     * This method provides the context in which the disease's tick method was called
     * @return a copy of the ticking context
     */
    public DiseaseContext getContext(){
        return ctx.copy();
    }

    /** @hidden */
    @Override
    public String toString() {
        return "DiseaseTickEvent";
    }
}
