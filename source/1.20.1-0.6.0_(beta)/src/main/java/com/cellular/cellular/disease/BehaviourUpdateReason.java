package com.cellular.cellular.disease;

/**
 * This Enum class is here to provide context when a DiseaseBehaviourComponent inside of a DiseaseBehaviour updates
 * it does this by having one value for each possible basic update reason
 * 
 * @see com.cellular.cellular.disease.Disease.DiseaseBehaviour DiseaseBehaviour
 * @see com.cellular.cellular.disease.DiseaseBehaviourComponent DiseaseBehaviourComponent
 * @see com.cellular.cellular.disease.Symptom Symptom (implements DiseaseBehaviourComponent)
 * @see com.cellular.cellular.disease.DiseaseEffect DiseaseEffect (implements DiseaseBehaviourComponent)
 */
public enum BehaviourUpdateReason {
    /**Called when a component is added*/
    ADD,
    /**Called when a component's severity is increased*/
    INCREASE,
    /**Called when a component's severity is decreased*/
    DECREASE,
    /**Called when a component is added*/
    REMOVE,
    /**Called when a component's severity was set to a value*/
    SET,
    /**
     * Called when a DiseaseBehaviour object initializes
     * (only works if the components are already on the list)
     * can also be called when DiseaseBehaviors merge using {@link com.cellular.cellular.disease.Disease.DiseaseBehaviour#merge(com.cellular.cellular.disease.Disease.DiseaseBehaviour, boolean, boolean) DiseaseBehaviour.merge(DiseaseBehaviour, boolean, boolean)}*/
    CREATE;
}