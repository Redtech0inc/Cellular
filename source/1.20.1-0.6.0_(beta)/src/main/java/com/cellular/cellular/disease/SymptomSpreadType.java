package com.cellular.cellular.disease;

import java.util.List;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface SymptomSpreadType{

    public void spread(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx, Disease disease, List<LivingEntity> targets);

    public boolean canApply(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx);

    public List<LivingEntity> getPossibleTargets(Level level, Symptom symptom, int severity, DiseaseContext ctx);

    public default boolean isProtected(Level level, LivingEntity target, double symptomStrengthFactor, Symptom symptom, int severity, DiseaseContext ctx){
        if(symptomStrengthFactor == 0) return true;

        Iterable<ItemStack> armorSlots = target.getArmorSlots();
        for(ItemStack armor : armorSlots){
            if(!(armor.getItem() instanceof DiseaseProtection protection)) continue;
            if(protection.protectionFactor(armor, level, symptom, severity, ctx) >= symptomStrengthFactor) {
                protection.onProtectionSuccess(armor, level, symptom, severity, ctx);
                return true;
            }
        }

        return false;
    }
}
