package com.cellular.cellular.disease;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

/**
 * This class is the class all symptoms must extend to be registerable at the {@link com.cellular.cellular.CellularRegistries#DISEASE_SYMPTOMS Symptoms registry}
 */
public abstract class Symptom implements DiseaseBehaviourComponent{
    private RegistryObject<SymptomSpreadType> spreadType; //has to be a registry object because at this stage it is still too early in the registry lifecycle to get the object directly

    /**
     * basic constructor must always be called with {@code super(RegistryObject<SymptomSpreadType> spreadType)}
     * @param spreadType This is the spread type as a registry object (it has to be one as this value get's parsed in before the NewRegistry event finishes)
     *
     * @see com.cellular.cellular.disease.spreadTypes.SymptomSpreadTypes SpreadTypes (all cellular native spread types)
    */
    public Symptom(RegistryObject<SymptomSpreadType> spreadType){
        this.spreadType = spreadType;
    }
    
    /** @hidden */
    @Override
    public void onUpdate(DiseaseBehaviour behaviour, int severity, BehaviourUpdateReason reason){}

    /** @hidden */
    @Override
    public void onAttributeChange(DiseaseBehaviour behaviour, int severity, String attributeName, BehaviourAttribute<?> attribute) {}

    /**
     * This method returns the minimum value the random number compared against {@link Symptom#spreadChance(int, long, long)} can have
     */
    @Override
    public int minRand(){
        return 0;
    };

    /**
     * This method returns the maximum value the random number compared against {@link Symptom#spreadChance(int, long, long)} can have
     */
    @Override
    public int maxRand(){
        return 100;
    }

    /**
     * This method allows you to get SymptomSpreadType object
     * @return this Symptoms SpreadType as a SymptomSpreadType
     * 
     * @see com.cellular.cellular.disease.SymptomSpreadType SymptomSpreadType
     * @see com.cellular.cellular.disease.spreadTypes.SymptomSpreadTypes SymptomSpreadTypes (all cellular native spread types)
     */
    public SymptomSpreadType getSpreadType(){
        return spreadType.get();
    }

    /**
     * This method returns the spreadChance of a symptom as a double
     * @param severity the severity at which the symptom is applied
     * @param specialTicksPassed the amount of ticks where the disease containing it attempted to spread
     * @param age the age of the disease it is on
     * @return the chance as a double where percentages are expressed as 100% is 100 and 50% is 50, ect...
     */
    public abstract double spreadChance(int severity, long specialTicksPassed, long age);

    /*public double spreadChance(int severity, long specialTicksPassed, long age){
        return 10*severity+(int)(0.5*(specialTicksPassed/1200)); //Example scenario: per severity add 10 and per minute of age add 5
    }*/

    /**
     * This method returns the spread radius as a double
     * @param severity the severity at which the symptom is applied
     * @param specialTicksPassed the amount of ticks where the disease containing it attempted to spread
     * @param age the age of the disease it is on
     * @return the radius around the entity that is infected that the disease can spread in (isn't used for touchBorne)
     */
    public abstract double spreadRadius(int severity, long specialTicksPassed, long age);

    /**
     * This method is used to determine if a symptom can infect an entity
     * @param entity the entity you want to check for
     * @param severity the severity of the symptom
     * @param specialTicksPassed the amount of ticks where the disease containing it attempted to spread
     * @param age the age of the disease it is on
     * @return true if the entity is infectable
     */
    public boolean canSpreadTo(LivingEntity entity, int severity, long specialTicksPassed, long age){
        return true;
    }

    /**
     * This method returns the strength, a protective item must be match or overcome to block spreading
     * @param infection the disease containing this symptom
     * @param entity the entity that the symptom wants to infect
     * @param severity the severity this symptom has on the infected's disease
     * @return a double that the spread type can use to calculate the strength, if negative this symptom can not be blocked
     */
    public double getStrengthFactor(Disease infection, LivingEntity entity, int severity){
        return severity;
    }

    /** @hidden */
    @Override
    public boolean canNaturallyGenerate(){
        return true;
    }
    
    /** @hidden */
    @Override
    public int getGenerationWeight(DiseaseType type) {
        return 10;
    }

    /**
     * This method is called every time the symptom successfully spreads
     * @param level level the symptom spread in
     * @param ctx the disease context given to the SymptomSpreadType
     * @param severity the severity wat which the symptom is applied at
     */
    public abstract void onSpread(Level level, DiseaseContext ctx, int severity);

    /**
     * This method gives you the id of this symptom's spread type
     * @return a {@link net.minecraft.resources.ResourceLocation ResourceLocation} linking to this symptom's {@link com.cellular.cellular.disease.SymptomSpreadType SymptomSpreadType}
     */
    public ResourceLocation getSpreadTypeID(){
        return spreadType.getId();
    }

    /** @hidden */
    @Override
    public String toString(){
        return getName().getString();
    }
}