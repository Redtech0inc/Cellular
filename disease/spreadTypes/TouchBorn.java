package com.cellular.cellular.disease.spreadTypes;

import java.util.ArrayList;
import java.util.List;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.SymptomSpreadType;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.events.disease.DiseaseEventController;
import com.cellular.cellular.events.disease.SpreadEvent;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TouchBorn implements SymptomSpreadType {

    @Override
    public void spread(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx, Disease disease, List<LivingEntity> targets) { //targets are arbitrary since this applies to items

        boolean spread = false;

        List<ItemStack> hands = Helpers.getHandSlots(ctx.entity());
        List<ItemStack> affected = new ArrayList<>();
        for(ItemStack handSlot : hands){
            if(!(randomNum < symptom.spreadChance(severity, ctx.specialTicksPassed(), ctx.age()))) continue;
            CompoundTag tag = handSlot.getOrCreateTag();
            if(!tag.contains("Infected")) tag.put("Infected",new ListTag());
            ListTag diseasesList = tag.getList("Infected", Tag.TAG_COMPOUND);

            boolean alreadyInList = false;
            for(Tag diseaseTagInList : diseasesList){
                if(!(diseaseTagInList instanceof CompoundTag compoundTag)) continue;
                if (Disease.fromTag(compoundTag).equals(disease)) {
                    alreadyInList =true;
                    break;
                }
            }
            if(alreadyInList) continue;

            CompoundTag diseaseTag = new CompoundTag();
            diseaseTag = disease.save(diseaseTag);

            long expiryTime = System.currentTimeMillis()+disease.getType().getItemSurvivalTime();//use real life time here since it's unified and counts offline time too
            diseaseTag.putLong("ExpiryMillis", expiryTime);

            diseasesList.add(diseaseTag);
            handSlot.setTag(tag);
            affected.add(handSlot);

            spread = true;
        }
        if(spread && Config.LOG_SPREADING.get()) Cellular.LOGGER.info("{} attempted to spread on to {} hands due to {} with context {}",disease,Helpers.getGrammaticallyCorrectPropertyFormat(ctx.entity().getName().getString()),symptom.getId().toString(),ctx);
        DiseaseEventController.fire(new SpreadEvent(level.getGameTime(), disease, level, symptom, severity, ctx.entity(), null, affected));
    }

    @Override
    public boolean canApply(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx) {
        if(ctx.entity() == null) return false;
        if(!DiseaseTracker.isEntityInfectable(ctx.entity())) return false;
        List<ItemStack> hands = Helpers.getHandSlots(ctx.entity());
        if(hands.isEmpty()) return false;
        return true;
    }

    @Override
    public List<LivingEntity> getPossibleTargets(Level level, Symptom symptom, int severity, DiseaseContext ctx) {
        if(ctx.entity() == null) return List.of();
        List<ItemStack> hands = Helpers.getHandSlots(ctx.entity());
        for(ItemStack hand : hands){
            CompoundTag tag = hand.getTag();
            if(tag == null) continue;
            if(tag.contains("Infected")) return List.of(ctx.entity());
        }
        return List.of();
    }
}