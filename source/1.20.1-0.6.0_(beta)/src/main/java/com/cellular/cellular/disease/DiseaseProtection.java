package com.cellular.cellular.disease;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface DiseaseProtection {
    public double protectionFactor(ItemStack stack, Level level, Symptom symptom, int severity, DiseaseContext ctx);

    public default void onProtectionSuccess(ItemStack stack, Level level, Symptom symptom, int severity, DiseaseContext ctx){ return; }
}