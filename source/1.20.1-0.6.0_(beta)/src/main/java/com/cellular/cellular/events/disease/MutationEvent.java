package com.cellular.cellular.events.disease;

import java.util.Optional;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseBehaviourComponent;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;

/**
 * This event is called after every time a {@link com.cellular.cellular.disease.DiseaseEffect DiseaseEffect} mutates a {@link com.cellular.cellular.disease.Disease.DiseaseBehaviour DiseaseBehaviour}
 */
public class MutationEvent extends DiseaseEvent{

    public static final String SYMPTOM_MUTATION = "Symptom";
    public static final String EFFECT_MUTATION = "Effect";
    public static final String ATTRIBUTE_MUTATION = "Attribute";

    private final DiseaseEffect mutator;
    private final int severity;
    private final String type;
    private final int multiplier;
    private final DiseaseBehaviourComponent mutatedComponent;
    private final BehaviourAttribute<?> mutatedAttribute;

    /** @hidden */
    public MutationEvent(
        long gameTick,
        Disease disease,
        DiseaseEffect mutator,
        int severity,
        String type,
        int multiplier,
        @Nullable DiseaseBehaviourComponent mutatedComponent,
        @Nullable BehaviourAttribute<?> mutatedAttribute
    ){
        super(gameTick, disease);
        this.mutator = mutator;
        this.severity = severity;
        this.type = type;
        this.multiplier = multiplier;
        this.mutatedComponent = mutatedComponent;
        this.mutatedAttribute = mutatedAttribute;
    }

    /**
     * This method gives you the effect that triggered the mutation
     * @return the effect that called {@link com.cellular.cellular.disease.DiseaseUtils#mutate(net.minecraft.world.level.Level, Disease, DiseaseEffect) DiseaseUtils.mutate(Level, Disease, DiseaseEffect)}
     */
    public DiseaseEffect getMutator(){
        return mutator;
    }

    /**
     * This method retrieves the severity of the effect
     * @return the severity of the the effect on the DiseaseBehaviour
     */
    public int getSeverity(){
        return severity;
    }

    /**
     * This method returns a string telling you the possible action done during mutation
     * @return a string which you can use to track for a certain mutation action (cellular uses {@link MutationEvent#SYMPTOM_MUTATION SYMPTOM_MUTATION}, {@link MutationEvent#EFFECT_MUTATION EFFECT_MUTATION} or {@link MutationEvent#ATTRIBUTE_MUTATION ATTRIBUTE_MUTATION} for its actions)
     */
    public String getEventType(){
        return type;
    }

    /**
     * This method retrieves the multiplier of the mutation
     * @return a multiplier which was parsed into the mutation action
     */
    public int getMutationMultiplier(){
        return multiplier;
    }

    /**
     * This method CAN return a {@link com.cellular.cellular.disease.DiseaseBehaviourComponent DiseaseBehaviourComponent} which is the component it mutated
     * @return an optional that wraps the mutated component or is empty if no DiseaseBehaviourComponent was mutated
     */
    public Optional<DiseaseBehaviourComponent> getMutatedComponent(){
        return mutatedComponent == null ? Optional.empty() : Optional.of(mutatedComponent);
    }

    /**
     * This method is used to get the mutated component but unlike {@link MutationEvent#getMutatedComponent() getMutatedComponent()} this method can return null
     * @return the mutated component or {@code null} if no {@link com.cellular.cellular.disease.DiseaseBehaviourComponent DiseaseBehaviourComponent} was mutated
     */
    @Nullable
    public DiseaseBehaviourComponent getMutatedComponentOrNull(){
        return mutatedComponent;
    }

    /**
     * This method CAN return a {@link com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute&lt;?&gt;} which is the attribute it mutated
     * @return an optional that wraps the mutated attribute or is empty if no BehaviourAttribute&lt;?&gt; was mutated
     */
    public Optional<BehaviourAttribute<?>> getMutatedAttribute(){
        return mutatedAttribute == null ? Optional.empty() : Optional.of(mutatedAttribute);
    }

    /**
     * This method is used to get the mutated attribute but unlike {@link MutationEvent#getMutatedAttribute() getMutatedAttribute()} this method can return null
     * @return the mutated attribute or {@code null} if no {@link com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute&lt;?&gt;} was mutated
     */
    @Nullable
    public BehaviourAttribute<?> getMutatedAttributeOrNull(){
        return mutatedAttribute;
    }

    /** @hidden */
    @Override
    public String toString() {
        return "MutationEvent";
    }
}