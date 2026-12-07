package com.cellular.cellular.disease;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public interface DiseaseType {

    public int getSpecialTickInterval();

    public long getItemSurvivalTime();

    public Component getName();

    public ResourceLocation getId();
}