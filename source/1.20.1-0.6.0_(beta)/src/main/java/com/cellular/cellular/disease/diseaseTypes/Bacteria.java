package com.cellular.cellular.disease.diseaseTypes;

import com.cellular.cellular.Config;
import com.cellular.cellular.disease.DiseaseType;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class Bacteria implements DiseaseType {
    
    @Override
    public long getItemSurvivalTime() {
        return Config.BACTERIA_ITEM_SURVIVAL_TIME.get();
    }

    @Override
    public int getSpecialTickInterval() {
        return Config.BACTERIA_SPECIAL_TICK_INTERVAL.get();
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.type.cellular.bacteria").withStyle(ChatFormatting.DARK_GREEN);
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseTypes.BACTERIA.getId();
    }
}