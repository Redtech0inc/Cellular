package com.cellular.cellular.disease;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public interface DiseaseBehaviourComponent {

    public void onUpdate(DiseaseBehaviour behaviour, int severity, BehaviourUpdateReason reason);

    public void onAttributeChange(DiseaseBehaviour behaviour, int severity, String attributeName, BehaviourAttribute<?> attribute);

    public int minRand();

    public int maxRand();

    /**
     * This method tells if a Symptom or Effect can be generated form an incubator
     * @return {@code true} if it generates in a incubator
     */
    public boolean canNaturallyGenerate();

    /**
     * This method returns a probability betweene {@link DiseaseBehaviourComponent#minRand()} and {@link DiseaseBehaviourComponent#maxRand()}
     * @return a double representing a percentage (when minRand=0 and maxRand=100 {@code 25 => 25%, 50 => 50%, ect...})
     */
    public int getGenerationWeight(DiseaseType type);

    @Deprecated(
        forRemoval = true,
        since = "0.6.0"
    )
    /**
     * This method is used for saving and serialization it returns the ResourceLocation of this implementor. WARNING: THIS METHOD MAY DISAPPEAR SOON USE A REGISTRY INSTEAD
     */
    public ResourceLocation getId();

    public Component getName();
}