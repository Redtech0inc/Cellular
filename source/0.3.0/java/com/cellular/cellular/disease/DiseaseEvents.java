package com.cellular.cellular.disease;

import java.util.ArrayList;
import java.util.List;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Cellular.MODID)
public class DiseaseEvents {
    
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event){
        LivingEntity entity = event.getEntity();

        if(entity.level().isClientSide) return;

        MinecraftServer server = entity.getServer();
        if(server == null) return;


        DiseaseTracker tracker = DiseaseTracker.get(server);

        entity.getHandSlots().forEach(h->{
                CompoundTag tag = h.getTag();
                if(tag == null) return;
                if(!tag.contains("Infected")) return;

                ListTag diseasesTag = tag.getList("Infected",Tag.TAG_COMPOUND);

                List<Tag> toBeDeleted = new ArrayList<>();
                for(int i=0;i<diseasesTag.size();i++){
                    CompoundTag diseaseTag = diseasesTag.getCompound(i);
                    if(!diseaseTag.contains("ExpiryMillis")) { //malformed tag should be removed to avoid repeating without an end
                        toBeDeleted.add(diseaseTag);
                        continue;
                    }
                    long dieOnMillis = diseaseTag.getLong("ExpiryMillis");

                    if(System.currentTimeMillis() >= dieOnMillis){
                        toBeDeleted.add(diseaseTag); //add here and doN#t delete immediately as to not shift the index
                        continue;
                    }

                    Disease disease = Disease.fromTag(diseaseTag);
                    tracker.infect(entity, disease);
                }

                for(Tag obj : toBeDeleted){
                    Cellular.LOGGER.info("Removed {} (expired)",obj);
                    diseasesTag.remove(obj);
                }
                if(diseasesTag.isEmpty()) {
                    Cellular.LOGGER.info("Removed Infected tag (no more entries left)");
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

        DiseaseTracker tracker = DiseaseTracker.get(entity.getServer());
        tracker.cure(entity);
    }
}