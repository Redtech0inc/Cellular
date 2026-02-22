package com.cellular.cellular.disease;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public interface DiseaseBehaviourComponent {

    public void onUpdate(DiseaseBehaviour behaviour, int severity, BehaviourUpdateReason reason);

    public int minRand();

    public int maxRand();

    public abstract ResourceLocation getId();

    public Component getName();
}