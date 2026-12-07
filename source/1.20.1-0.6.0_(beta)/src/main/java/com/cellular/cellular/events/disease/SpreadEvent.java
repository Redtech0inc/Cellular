package com.cellular.cellular.events.disease;

import java.util.List;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.SymptomSpreadType;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * This event gets called after every time a {@link com.cellular.cellular.disease.Disease Disease} spreads
 */
public class SpreadEvent extends DiseaseEvent {

    private final Level level;
    private final Symptom spreader;
    private final int severity;
    private final LivingEntity cause;
    private final List<LivingEntity> affectedEntities;
    private final List<ItemStack> affectedItems;
    
    /** @hidden */
    public SpreadEvent(
        long gameTick,
        Disease disease,
        Level level,
        Symptom spreader,
        int severity,
        LivingEntity cause,
        @Nullable List<LivingEntity> affectedEntities,
        @Nullable List<ItemStack> affectedItems
    ){
        super(gameTick, disease);
        this.level = level;
        this.spreader = spreader;
        this.severity = severity;
        this.cause = cause;
        this.affectedEntities = affectedEntities == null ? List.of() : List.copyOf(affectedEntities);
        this.affectedItems = affectedItems == null ? List.of() : List.copyOf(affectedItems);
    }
    
    /**
     * This method retrieves the level of the {@link com.cellular.cellular.disease.Disease Disease}
     * @return the level which the Disease spread in
     */
    public Level getLevel(){
        return level;
    }

    /**
     * This method returns the spreader
     * @return the {@link com.cellular.cellular.disease.Symptom Symptom} which caused this event
     */
    public Symptom getSpreadingSymptom(){
        return spreader;
    }

    /**
     * This method retrieves the severity of the spreader
     * @return the severity that the symptom has on the {@link com.cellular.cellular.disease.Disease.DiseaseBehaviour DiseaseBehaviour} it belongs to 
     */
    public int getSeverity(){
        return severity;
    }

    /**
     * This method retrieves the {@link com.cellular.cellular.disease.SymptomSpreadType SymptomSpreadType} of the spreader
     * @return the way the spreader can spread
     */
    public SymptomSpreadType getSpreadType(){
        return spreader.getSpreadType();
    }

    /**
     * This method allows you to get the serialization id of the spreader
     * @return the {@link net.minecraft.resources.ResourceLocation ResourceLocation} of the spreader
     */
    public ResourceLocation getSymptomID(){
        return spreader.getId();
    }

    /**
     * This method retrieves the owner of the {@link com.cellular.cellular.disease.Disease Disease}
     * @return the {@link net.minecraft.world.entity.LivingEntity LivingEntity} who spread the Disease
     */
    public LivingEntity getOwner(){
        return cause;
    }

    /**
     * This retrieves a list of all entities which are affected from the spreading of the {@link com.cellular.cellular.disease.Disease Disease}
     * @return an immutable list of all affected {@link net.minecraft.world.entity.LivingEntity LivingEntities} or {@link java.util.List#of() List.of()} if no entities are affected
     */
    public List<LivingEntity> getAffectedEntities(){
        return affectedEntities;
    }

    /**
     * This retrieves a list of all stacks which are affected from the spreading of the {@link com.cellular.cellular.disease.Disease Disease}
     * @return an immutable list of all affected {@link net.minecraft.world.item.ItemStack ItemStacks} or {@link java.util.List#of() List.of()} if no stacks are affected
     */
    public List<ItemStack> getAffectedItems(){
        return affectedItems;
    }

    /** @hidden */
    @Override
    public String toString() {
        return "SpreadEvent";
    }
}
