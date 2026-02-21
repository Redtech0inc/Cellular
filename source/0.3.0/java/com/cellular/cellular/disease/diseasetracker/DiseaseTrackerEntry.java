package com.cellular.cellular.disease.diseasetracker;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import org.slf4j.Logger;

import com.cellular.cellular.Config;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.helpers.Helpers;

import com.mojang.logging.LogUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class DiseaseTrackerEntry {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final List<Disease> diseases;
    private final UUID owner;

    private final long maxSurvivalDuration = Config.DISEASE_IDLE_SURVIVAL_TIME.get();
    private final long persistenceMultiplier = Config.DISEASE_IDLE_SURVIVAL_TIME_PERSISTENCE_MULTIPLIER.get();

    private boolean useExpiryTime = Config.DISEASE_IDLE_SURVIVAL_TIME.get() != Long.MAX_VALUE;
    private long expires = 0;
    private boolean isPersistenceRequired = false;


    public DiseaseTrackerEntry(UUID owner){
        this.diseases = new ArrayList<>();
        this.owner = owner;
        this.expires = System.currentTimeMillis()+maxSurvivalDuration;
    }

    protected DiseaseTrackerEntry(UUID owner, List<Disease> diseases, long expires, boolean useExpiryTime, boolean isPersistenceRequired){
        this.diseases = diseases;
        this.owner = owner;
        this.expires = expires;
        this.useExpiryTime = useExpiryTime;
        this.isPersistenceRequired = isPersistenceRequired;
    }

    //CLEANING (make sure they return true if they changed something (needs to set the tracker data dirty))
    //internal cleaning system (can also be used externally)
    public boolean clean(){
        boolean output  = false;

        Iterator<Disease> iter = diseases.iterator();

        while (iter.hasNext()) {
            Disease disease = iter.next();
            if(disease.isRedundant()){
                LOGGER.info("Removed a disease from {} (obsolete or expired)",owner);
                iter.remove();
                output = true;
            }
        }

        removeDoubles();

        return output;
    }

    //removes diseases which are the same
    public boolean removeDoubles(){
        boolean output = false;

        Iterator<Disease> iter = diseases.iterator();
        List<Disease> seen = new ArrayList<>();

        while (iter.hasNext()) {
            Disease disease = iter.next();

            if(seen.contains(disease)){ //always remove the later one as in a list the later object is the younger one
                iter.remove();
                LOGGER.info("Removed a disease from {} (copy of another disease)",owner);
                continue;
            }

            seen.add(disease);
        }

        return output;
    }

    //check for tracker to clean this entry up if needed
    public boolean isRedundant(){
        boolean isExpired = useExpiryTime && expires <= System.currentTimeMillis();
        boolean isEmpty = diseases.isEmpty();
        //LOGGER.info("isRedundant? {}, {}", isEmpty, isEmpty);
        return isExpired || isEmpty;
    }

    public boolean tick(Level level, LivingEntity entity){
        if(!isPersistenceRequired) isPersistenceRequired = (entity instanceof Player) || ((entity instanceof Mob) ? ((Mob)entity).isPersistenceRequired() : false);
        if (useExpiryTime) expires = System.currentTimeMillis()+maxSurvivalDuration;
        if (persistenceMultiplier == 0 && useExpiryTime && isPersistenceRequired) useExpiryTime = false;
        else if (useExpiryTime && isPersistenceRequired) expires = expires*persistenceMultiplier;

        boolean returnValue = false;
        for(Disease disease : diseases){
            if(disease.tick(level, entity)) returnValue = true;
        }

        return returnValue;
    }

    public UUID getOwner(){
        return owner;
    }

    public Optional<Entity> getOwnerEntity(MinecraftServer server){
        Entity entity = Helpers.getEntityByUUID(server, owner);
        if(entity == null) return Optional.empty();
        return Optional.of(entity);
    }

    public boolean contains(Disease disease){
        clean();
        return diseases.contains(disease);
    }

    public Disease get(int i){
        clean();
        return diseases.get(i);
    }

    public boolean add(Disease disease){
        clean();
        return diseases.add(disease);
    }

    public boolean remove(Disease disease){
        boolean output = diseases.remove(disease);
        clean();
        return output;
    }

    public Disease remove(int i){
        Disease output = diseases.remove(i);
        clean();
        return output;
    }

    public Iterator<Disease> iterator(){
        return diseases.iterator();
    }

    public int size(){
        return diseases.size();
    }

    public List<Disease> getList(){
        return new ArrayList<>(diseases);
    }

    public Stream<Disease> stream(){
        return diseases.stream();
    }

    public void removeBehaviour(DiseaseBehaviour inputBehaviour){
        Map<Symptom,Integer> symptoms = inputBehaviour.getSymptoms();
        Map<DiseaseEffect,Integer> effects = inputBehaviour.getEffects();

        for(Disease disease : diseases){
            DiseaseBehaviour behaviour = disease.getBehaviour();
            for(Symptom symptom : symptoms.keySet()){
                behaviour.removeSymptom(symptom);
            }

            for(DiseaseEffect effect : effects.keySet()){
                behaviour.removeEffect(effect);
            }
        }
        clean();
    }

    public void forEach(Consumer<Disease> action){
        Objects.requireNonNull(action);
        for(Disease disease : diseases){
            action.accept(disease);
        }
    }

    //SAVING
    public CompoundTag save(CompoundTag tag){
        tag.putString("Owner", owner.toString());
        tag.putLong("Expires", expires);
        tag.putBoolean("UseExpiryTime", useExpiryTime);
        tag.putBoolean("IsPersistenceRequired", isPersistenceRequired);
    
        ListTag diseasesTag = new ListTag();
        for(Disease disease : diseases){
            CompoundTag compoundTag = new CompoundTag();

            compoundTag = disease.save(compoundTag);

            diseasesTag.add(compoundTag);
        }
        tag.put("Entries", diseasesTag);
        return tag;
    }

    @Nullable
    public static DiseaseTrackerEntry fromTag(CompoundTag tag){
        if(!Helpers.TagContains(tag, new String[]{"Entries","Owner","Expires","UseExpiryTime","IsPersistenceRequired"})) return null;
        UUID owner = UUID.fromString(tag.getString("Owner"));
        long expires = tag.getLong("Expires");
        boolean useExpiryTime = tag.getBoolean("UseExpiryTime");
        boolean isPersistenceRequired = tag.getBoolean("IsPersistenceRequired");

        List<Disease> diseases = new ArrayList<>();
        ListTag diseasesTag  = tag.getList("Entries", Tag.TAG_COMPOUND);
        diseasesTag.forEach(entryTag->{
            if(!(entryTag instanceof CompoundTag compoundTag)) return;
            Disease disease =  Disease.fromTag(compoundTag);
            if(disease == null) return;
            diseases.add(disease);
        });

        return new DiseaseTrackerEntry(owner, diseases, expires, useExpiryTime, isPersistenceRequired);
    }
}
