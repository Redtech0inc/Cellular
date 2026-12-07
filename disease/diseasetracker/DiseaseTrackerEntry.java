package com.cellular.cellular.disease.diseasetracker;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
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
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * WARNING THIS CLASS IS MOSTLY CONSIDERED {@code INTERNAL},
 * THIS MEANS IT CAN (EXCEPT FOR A FEW THINGS) CHANGE A LOT. FULL INTEGRATION IN CODE IS NOT ADVISED
*/
public class DiseaseTrackerEntry {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final List<Disease> diseases;
    private final UUID owner;

    private final long maxSurvivalDuration = Config.DISEASE_IDLE_SURVIVAL_TIME.get();
    private final long persistenceMultiplier = Config.DISEASE_ENTRY_PERSISTENCE_MULTIPLIER.get();

    private transient boolean isDirty = false;
    
    private boolean useExpiryTime = Config.DISEASE_IDLE_SURVIVAL_TIME.get() != Long.MAX_VALUE;
    private long expiresIn = 0;
    private long expires = 0;
    private boolean isPersistenceRequired = false;


    public DiseaseTrackerEntry(UUID owner){
        this.diseases = new ArrayList<>();
        this.owner = owner;
        this.expiresIn = maxSurvivalDuration;
        this.expires = System.currentTimeMillis()+maxSurvivalDuration;
    }

    protected DiseaseTrackerEntry(UUID owner, List<Disease> diseases, long expires, boolean useExpiryTime, boolean isPersistenceRequired){
        this.diseases = diseases;
        this.owner = owner;
        this.expires = expires;
        this.useExpiryTime = useExpiryTime;
        this.isPersistenceRequired = isPersistenceRequired;
    }

    //CLEANING (make sure it returns true if it changed something (needs to set the tracker data dirty))
    //internal cleaning system (can also be used externally)
    public void clean(){

        Iterator<Disease> iter = diseases.iterator();

        while (iter.hasNext()) {
            Disease disease = iter.next();
            if(disease.isRedundant()){
                LOGGER.info("Removed a disease from {} (obsolete or expired)",owner);
                iter.remove();
                isDirty = true;
            }
        }

        removeDoubles();
    }

    //removes diseases which are the same
    public void removeDoubles(){

        Iterator<Disease> iter = diseases.iterator();
        Set<Disease> seen = new HashSet<>();

        while (iter.hasNext()) {
            Disease disease = iter.next();

            if(!seen.add(disease)){ //always remove the later one as in a list the later object is the younger one
                iter.remove();
                isDirty = true;
                LOGGER.info("Removed a disease from {} (copy of another disease)",owner);
                continue;
            }
        }
    }

    //check for tracker to clean this entry up if needed
    public boolean isRedundant(){
        boolean isExpired = useExpiryTime && expires <= System.currentTimeMillis();
        boolean isEmpty = diseases.isEmpty();
        //LOGGER.info("isRedundant? {}, {}", isEmpty, isEmpty);
        return isExpired || isEmpty;
    }

    public long getExpiryTimeFromNow(LivingEntity entity){
        if(!isPersistenceRequired)
            isPersistenceRequired = (entity instanceof Player) ||
            entity.hasCustomName() ||
            (entity instanceof Villager) ||
            ((entity instanceof Mob mob) ? mob.isPersistenceRequired() : false)
        ;

        if (useExpiryTime){
            expiresIn = maxSurvivalDuration;
            if (persistenceMultiplier == 0 && isPersistenceRequired) useExpiryTime = false;
            else if (isPersistenceRequired) expiresIn *= persistenceMultiplier;
            expires = System.currentTimeMillis()+expiresIn;
        }
        return expires;
    }

    public void tick(Level level, LivingEntity entity){
        expires = getExpiryTimeFromNow(entity);

        for(Disease disease : diseases){
            if(disease.tick(level, entity)) isDirty = true;
        }
    }

    public UUID getOwner(){
        return owner;
    }

    public Optional<Entity> getOwnerEntity(MinecraftServer server){
        Entity entity = Helpers.getEntityByUUID(server, owner);
        if(entity == null) return Optional.empty();
        return Optional.of(entity);
    }

    public long getExpiryTime(){
        return expires;
    }

    public long getExpiryTimeFrame(){
        return expiresIn;
    }

    public boolean canExpire(){
        return useExpiryTime && !isPersistenceRequired;
    }

    public String getExpiryTimeString(){
        return !useExpiryTime ? "infinity" : ""+expires;
    }

    public String getExpiryTimeFrameString(){
        //LOGGER.info("values: {}, {}",useExpiryTime, isPersistenceRequired);
        return !useExpiryTime ? "never" : ""+expiresIn;
    }

    public boolean contains(Disease disease){
        clean();
        return diseases.contains(disease);
    }

    @Nullable
    public Disease computeIfPresent(Disease disease, BiFunction<Disease,Disease,Disease> function){
        if(!contains(disease)) return null;
        int index = diseases.indexOf(disease);
        diseases.set(index, function.apply(diseases.get(index), disease)); //do something with a and b (example merge attributes)
        isDirty = true;
        return diseases.get(index);
    }

    @Nullable
    public Disease computeIfAbsent(Disease disease, Supplier<Disease> supplier){
        if(!contains(disease)) {
            Disease disease2 = supplier.get();
            if(disease2 == null) return null;
            diseases.add(disease2);
            return disease2;
        }
        return disease;
    }

    public Disease get(int index){
        clean();
        return diseases.get(index);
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

    public boolean isDirty(){
        return isDirty;
    }

    public void setDirty(){
        isDirty = true;
    }

    public boolean isPersistenceRequired(){
        return isPersistenceRequired;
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

    public DiseaseTrackerEntry copy(){
        DiseaseTrackerEntry entry = new DiseaseTrackerEntry(owner, new ArrayList<>(diseases), expires, useExpiryTime, isPersistenceRequired);
        entry.expiresIn = expiresIn;
        return entry;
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

    void setClean(){//! only use in this package
        isDirty = false;
    }
}