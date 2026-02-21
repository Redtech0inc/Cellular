package com.cellular.cellular.disease.diseasetracker;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.helpers.MapTag;
import com.mojang.logging.LogUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;

import org.slf4j.Logger;
/*Tag Structure
    CompoundTag => general save
        ListTag => List<UUIDs(String)>
        ListTag => List<DiseaseTrackerEntry(CompoundTag)>
            CompoundTag => Diseases DiseaseTrackerEntry
                ListTag => diseases List<Disease>
                    CompoundTag => Disease(Custom save method)
                        type => DiseaseType(String)
                        age => long
                        specialTicksPassed => long
                        ticksSinceLastSpecialBehaviour => Integer
                        ListTag=> DiseaseBehaviour(SymptomsMap & EffectsMap)
                            ListTag => Symptom(String registry reference) index: 0
                            ListTag => Severity_Symptoms(Integer) index: 1
                            ListTag => Effect(String registry reference) index: 2
                            ListTag => Severity_Effects(Integer) index: 3*/

public class DiseaseTracker extends SavedData {
    //public static final DiseaseTracker INSTANCE = new DiseaseTracker();

    private final Map<UUID, DiseaseTrackerEntry> infectedEntities = new HashMap<>(); //you can use a set here as we don#t  care about the order just what Diseases are there
    private static final Logger LOGGER = LogUtils.getLogger();

    public DiseaseTracker(){}

    public DiseaseTracker(CompoundTag tag){
        //LOGGER.info("tag parsed for loading {}",tag);
        MapTag infectedEntitiesTag = MapTag.load("InfectedEntities", tag, Tag.TAG_STRING, Tag.TAG_COMPOUND);
        ListTag UUIDs = infectedEntitiesTag.keySet(); //list of UUIDs as strings
        ListTag diseaseTrackerEntryList = infectedEntitiesTag.valueSet(); //list of the disease sets
        for(int i=0; i<diseaseTrackerEntryList.size(); i++){
            CompoundTag diseaseSetTag = diseaseTrackerEntryList.getCompound(i);

            DiseaseTrackerEntry entry = DiseaseTrackerEntry.fromTag(diseaseSetTag);

            if(entry == null) {
                LOGGER.info("error whilst attempting to load entry for {}", diseaseTrackerEntryList.getCompound(i));
                continue;
            }
            
            infectedEntities.put(UUID.fromString(UUIDs.getString(i)), entry); //add it together to Map<UUID, Set<ReferenceDisease>>
        }
        LOGGER.info("Done initializing!");
    }
    
    public static DiseaseTracker get(MinecraftServer server){
        return server.overworld()
            .getDataStorage()
            .computeIfAbsent(
                DiseaseTracker::load,
                DiseaseTracker::new,
                "cellular_disease_tracker"
            );
    }

    /*Tag Structure
        CompoundTag => general save
            ListTag => List<UUIDs(String)>
            ListTag => List<DiseaseTrackerEntry(Tag)>
                CompoundTag => Diseases DiseaseTrackerEntry
                    ListTag => diseases List<Disease>
                        CompoundTag => Disease(Custom save method)
                            type => DiseaseType(String)
                            age => long
                            specialTicksPassed => long
                            ticksSinceLastSpecialBehaviour => Integer
                            ListTag=> DiseaseBehaviour(SymptomsMap & EffectsMap)
                                ListTag => Symptom(String registry reference) index: 0
                                ListTag => Severity_Symptoms(Integer) index: 1
                                ListTag => Effect(String registry reference) index: 2
                                ListTag => Severity_Effects(Integer) index: 3*/
    
    //! ATTENTION F**KO: this is gonna be a lot of nested loops so have fun playing gandalf the great cursor edition
    @Override
    public CompoundTag save(CompoundTag tag) {
        clean();
        MapTag infectedEntitiesMapTag = new MapTag("InfectedEntities");
        for(UUID uuid : infectedEntities.keySet()){
            CompoundTag entryTag = infectedEntities.get(uuid).save(new CompoundTag());

            infectedEntitiesMapTag.put(StringTag.valueOf(uuid.toString()), entryTag);
        }
        tag = infectedEntitiesMapTag.save(tag); //put list of UUIDs and Diseases List on the CompoundTag

        return tag;
    }

    public static DiseaseTracker load(CompoundTag tag){
        LOGGER.info("Disease tracker initializing");
        return new DiseaseTracker(tag); //yeeeeeeaaaaaah I just kinda off loaded the problem into the 2nd constructor
    }

    //CLEANING (execute after dereferencing)
    //cleans the entries for one entity on the tracker
    public void clean(UUID uuid){
        if(infectedEntities.get(uuid) == null) return;

        if(infectedEntities.get(uuid).clean()) setDirty();
        if(infectedEntities.get(uuid).isRedundant()) {
            infectedEntities.remove(uuid);
            setDirty();
        }
    }

    //cleans all entries for all entities on the tracker
    public void clean(){
        for(UUID uuid : infectedEntities.keySet()){
            clean(uuid);
        }
    }

    /*public void removeDoubles(UUID uuid){
        List<Disease> diseases = infectedEntities.get(uuid);
        List<Disease> seen = new LinkedList<>();

        Iterator<Disease> iter = diseases.iterator();
        while(iter.hasNext()){
            Disease disease = iter.next();
            if(seen.contains(disease)) {
                iter.remove(); //TODO: make it remove the younger disease if a double is detected
            }
            seen.add(disease);
        }
    }*/

    //does the same thing as clean() but sends active chat messages to the given Entity
    /*public void cleanAndMessage(Entity entity){
        for(UUID uuid : new HashSet<>(infectedEntities.keySet())){
            entity.sendSystemMessage(Component.literal("checking: " + uuid));
            List<Disease> diseases = infectedEntities.get(uuid);
            if(diseases == null) continue;

            Iterator<Disease> iter = diseases.iterator();
            while(iter.hasNext()){
                Disease disease = iter.next();
                entity.sendSystemMessage(Component.literal("is Redundant?: " + disease.isRedundant()));
                if(disease.isRedundant()){
                    entity.sendSystemMessage(Component.literal("Removed: " + disease.toJsonStyleString()));
                    iter.remove();
                    setDirty();
                }
            }

            if(diseases.isEmpty()){
                entity.sendSystemMessage(Component.literal("Removed UUID "+uuid+" from disease tracker (no entries left)"));
                infectedEntities.remove(uuid);
            }
        }
    }*/

    /*======================= INFECTING =======================*/
    public void infect(LivingEntity entity, Disease source){
        clean(entity.getUUID());
        DiseaseTrackerEntry infectionEntry = infectedEntities.computeIfAbsent(
            entity.getUUID(), id-> new DiseaseTrackerEntry(entity.getUUID())
        );

        Cellular.LOGGER.info("contains it already {}",infectionEntry.contains(source));
        if(infectionEntry.contains(source)) return;

        Cellular.LOGGER.info("Infected {}({}) named: {}, with {}",entity.getType().toShortString(),entity.getUUID(),entity.getName().getString(),source.toString());
        infectionEntry.add(source.softCopy());

        setDirty();
    }

    public void cure(LivingEntity entity){

        if(!infectedEntities.containsKey(entity.getUUID())) return;
        infectedEntities.remove(entity.getUUID());
        LOGGER.info("Cured {}",entity.getUUID());
        setDirty();
    }

    public void cure(LivingEntity entity, Disease source){
        clean(entity.getUUID());

        if(!infectedEntities.containsKey(entity.getUUID())) return;
        infectedEntities.get(entity.getUUID()).remove(source);
        LOGGER.info("Cured {} from {}",entity.getUUID(),source.toString());
        setDirty();
    }

    public void cureAll(){
        infectedEntities.clear();
        LOGGER.info("Cured all entities");
        setDirty();
    }

    public void AddBehaviourOrInfect(LivingEntity entity, Disease disease){
        UUID uuid = entity.getUUID();
        if(!infectedEntities.containsKey(uuid)){
            infect(entity, disease);
        }else if(infectedEntities.get(uuid).iterator().hasNext()){
            clean(entity.getUUID());
            DiseaseBehaviour inputBehaviour = disease.getBehaviour();

            DiseaseBehaviour toBeModified = infectedEntities.get(uuid).iterator().next().getBehaviour(); //gets the first diseaseBehaviour

            Map<Symptom,Integer> symptoms = inputBehaviour.getSymptoms();
            Map<DiseaseEffect,Integer> effects = inputBehaviour.getEffects();

            for(Symptom symptom : symptoms.keySet()){
                toBeModified.addSymptom(symptom, symptoms.get(symptom));
            }

            for(DiseaseEffect effect : effects.keySet()){
                toBeModified.addEffect(effect, effects.get(effect));
            }
            LOGGER.info("Modified Effects and or Symptoms of {}",entity.getUUID());
            setDirty();
        }else{
            infect(entity, disease);
        }
    }

    //removes the behaviour across all Diseases applied
    public void removeBehaviour(LivingEntity entity, DiseaseBehaviour inputBehaviour){
        UUID uuid = entity.getUUID();
        if(!infectedEntities.containsKey(uuid)) return;
        infectedEntities.get(uuid).removeBehaviour(inputBehaviour);
    }

    public boolean hasDisease(LivingEntity entity, Disease disease){
        clean(entity.getUUID());
        return infectedEntities.getOrDefault(entity.getUUID(), new DiseaseTrackerEntry(entity.getUUID()))
        .stream()
        .allMatch(d->d.equals(disease));
    }

    public boolean hasAnyDisease(LivingEntity entity){
        clean(entity.getUUID());
        return infectedEntities.containsKey(entity.getUUID());
    }

    public Optional<List<Disease>> getDiseases(LivingEntity entity){
        if(!hasAnyDisease(entity)) return Optional.empty();

        return Optional.of(infectedEntities.get(entity.getUUID()).getList());
    }

    public List<Disease> getDiseasesOrThrow(LivingEntity entity){
        if(!hasAnyDisease(entity)) throw new IndexOutOfBoundsException("couldn't find entity "+entity.getUUID()+" on infected list");
        return infectedEntities.get(entity.getUUID()).getList();
    }

    public Map<UUID , Set<Disease>> getData(){
        clean();
        Map<UUID, Set<Disease>> output = new HashMap<>();
        infectedEntities.forEach((uuid, entry)->{
            Set<Disease> diseases = new HashSet<>();
            infectedEntities.get(uuid).forEach(disease->{
                diseases.add(disease.copy());
            });
            output.put(uuid, diseases);
        });
        return output;
    }
    public Set<UUID> getUUIDs(){
        clean();
        return new HashSet<>(infectedEntities.keySet());
    }

    public void tick(LivingEntity entity){
        if(!hasAnyDisease(entity)) return;
        DiseaseTrackerEntry entryToTick = infectedEntities.get(entity.getUUID());

        if(entryToTick.tick(entity.level(), entity)){
            setDirty();
        }
    }
}