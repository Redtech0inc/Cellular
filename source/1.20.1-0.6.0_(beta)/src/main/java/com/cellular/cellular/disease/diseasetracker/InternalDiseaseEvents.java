package com.cellular.cellular.disease.diseasetracker;

import java.util.ArrayList;
import java.util.List;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.SymptomSpreadType;
import com.cellular.cellular.disease.spreadTypes.SymptomSpreadTypes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Cellular.MODID)
public class InternalDiseaseEvents {
    private static SymptomSpreadType touchBorne;
    private static DiseaseTracker tracker;
    
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event){
        LivingEntity entity = event.getEntity();

        if(entity.level().isClientSide) return;

        MinecraftServer server = entity.getServer();
        if(server == null) return;

        if(tracker == null) tracker = DiseaseTracker.get(server);

        entity.getHandSlots().forEach(h->{
                CompoundTag tag = h.getTag();
                if(tag == null) return;
                if(!tag.contains("Infected",Tag.TAG_LIST)) return;

                ListTag diseasesTag = tag.getList("Infected",Tag.TAG_COMPOUND);

                List<Tag> toBeDeleted = new ArrayList<>();
                for(int i=0;i<diseasesTag.size();i++){
                    if(!DiseaseTracker.isEntityInfectable(entity)) break; //check here for faster looping
                    CompoundTag diseaseTag = diseasesTag.getCompound(i);
                    if(!diseaseTag.contains("ExpiryMillis",Tag.TAG_LONG)) { //malformed tag should be removed to avoid repeating without an end
                        toBeDeleted.add(diseaseTag);
                        continue;
                    }
                    long dieOnMillis = diseaseTag.getLong("ExpiryMillis");

                    if(System.currentTimeMillis() >= dieOnMillis){
                        toBeDeleted.add(diseaseTag); //add here and don't delete immediately as to not shift the index
                        continue;
                    }

                    Disease disease = Disease.fromTag(diseaseTag);
                    tracker.infectUnchecked(entity, disease); //checked infectabillity above
                }

                for(Tag obj : toBeDeleted){
                    if(Config.LOG_SPREADING.get()) Cellular.LOGGER.info("Removed {} (expired)",obj);
                    diseasesTag.remove(obj);
                }
                if(diseasesTag.isEmpty()) {
                    if(Config.LOG_SPREADING.get()) Cellular.LOGGER.info("Removed Infected tag (no more entries left)");
                    tag.remove("Infected");
                }
                if(toBeDeleted.size() != 0) h.setTag(tag);
            }
        );

        tracker.tick(entity);
    }

    @SubscribeEvent
    public static void onEntityDeath(LivingDeathEvent event){
        LivingEntity entity = event.getEntity();

        if(entity.level().isClientSide) return;

        if(tracker == null) tracker = DiseaseTracker.get(entity.getServer());
        tracker.cure(entity);
    }

    @SubscribeEvent
    public static void onEntityHurtEvent(LivingDamageEvent event){
        Entity entity = event.getSource().getEntity();
        if(entity == null) return;
        if(!(entity instanceof LivingEntity cause)) return;
        
        LivingEntity damaged = event.getEntity();
        if(!DiseaseTracker.isEntityInfectable(damaged)) return; //check here for faster calling

        if(tracker == null) tracker = DiseaseTracker.get(damaged.getServer());
        if(!tracker.hasAnyDisease(cause)) return;

        if(touchBorne == null){
            touchBorne = SymptomSpreadTypes.TOUCH_BORN.get();
        }

        RandomSource random = event.getEntity().getRandom();

        for(Disease disease : tracker.getDiseasesOrThrow(cause)){
            long specialTicksPassed = disease.getSpecialTicksPassed();
            long age = disease.getAge();
            disease.getBehaviour().computeForSpreadersOf(touchBorne, symptoms->{
                for(Symptom symptom : symptoms.keySet()){
                    int severity = symptoms.get(symptom);

                    if(!symptom.canSpreadTo(damaged, severity, specialTicksPassed, age)) continue;

                    int min = symptom.minRand();
                    int max = symptom.maxRand();
                    int rand = min >= max ? min : random.nextInt(min, max);

                    if(rand >= symptom.spreadChance(severity, specialTicksPassed, age)) continue;

                    tracker.infectUnchecked(damaged, disease); //checked infectabillity above
                    return;
                }
            });
        }
    }
}