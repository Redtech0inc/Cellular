package com.cellular.cellular.disease.diseasetracker;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;

import com.cellular.cellular.Config;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.MapTag;
import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.saveddata.SavedData;

import org.slf4j.Logger;

public class DiseaseTracker extends SavedData {
    //public static final DiseaseTracker INSTANCE = new DiseaseTracker();
    private static final Logger LOGGER = LogUtils.getLogger();

    private static Optional<ImmutableList<EntityType<?>>> unInfectableEntities = Optional.empty(); /*ImmutableList.of(
        EntityType.ARMOR_STAND,EntityType.GHAST,EntityType.IRON_GOLEM,EntityType.SKELETON,
        EntityType.SKELETON_HORSE,EntityType.SLIME,EntityType.SNOW_GOLEM,EntityType.STRAY,EntityType.WITHER_SKELETON,
        EntityType.WITHER
    );*/

    private static final BiFunction<Disease, Disease, Disease> DISEASE_MERGING_TASK = (original, added)->{
        original.getBehaviour().merge(added.getBehaviour(), true , true);
        return original;
    };

    /**
     * This method lets you get if a entity type is infectable. it might not flag some entities that shouldn't be infectable so I advise using {@link DiseaseTracker#isEntityInfectable(LivingEntity)} or {@link DiseaseTracker#isEntityInfectable(Entity)} whenever it is possible
     * @param type the entity you want to check for's type
     * @return true if the entity can be infected
     */
    public static boolean isEntityTypeInfectable(EntityType<?> type){
        MobCategory typeCategory = type.getCategory();
        if(typeCategory.equals(MobCategory.AMBIENT) || typeCategory.equals(MobCategory.WATER_AMBIENT) || typeCategory.equals(MobCategory.MISC)) return false;
        if(!unInfectableEntities.isPresent()){
            unInfectableEntities = Optional.of(Config.toEntityTypes(Config.NOT_INFECTABLE_ENTITIES.get()));
        }
        return !unInfectableEntities.get().contains(type);
    }

    public static boolean isEntityInfectable(LivingEntity entity){
        if(!entity.isAlive()) return false;
        if(!unInfectableEntities.isPresent()){
            unInfectableEntities = Optional.of(Config.toEntityTypes(Config.NOT_INFECTABLE_ENTITIES.get()));
        }
        return !unInfectableEntities.get().contains(entity.getType());
    }

    public static boolean isEntityInfectable(Entity entity){
        if(!(entity instanceof LivingEntity livingEntity)) return false;
        return isEntityInfectable(livingEntity);
    }

    private final Map<UUID, DiseaseTrackerEntry> infectedEntities = new HashMap<>(); //you can use a set here as we don't care about the order just what Diseases are there. list's are memory cheaper as HashSets just use hashMaps in the background + lists are more useful

    /** @hidden */
    public DiseaseTracker(){}

    /** @hidden */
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
        DiseaseTrackerEntry entry = infectedEntities.get(uuid);
        if(entry == null) return;

        entry.clean();
        if(entry.isRedundant()) {
            infectedEntities.remove(uuid);
            setDirty();
        }else if(entry.isDirty()) {
            entry.setClean();
            setDirty();
        }
    }

    //cleans all entries for all entities on the tracker
    public void clean(){
        for(UUID uuid : Set.copyOf(infectedEntities.keySet())){
            clean(uuid);
        }
    }

    /*======================= INFECTING =======================*/
    public void infect(LivingEntity entity, Disease disease){
        infect(entity, List.of(disease));
    }

    public void infect(LivingEntity entity, List<Disease> diseases){
        if(!isEntityInfectable(entity)) {
            if(Config.LOG_DISEASE_TRACKER.get()) LOGGER.warn("attempted to infect {}, entity of this type is not infectable",Helpers.formatEntityString(entity));
            return;
        }
        infectUnchecked(entity, diseases);
    }

    public void infect(List<LivingEntity> entities, Disease diseases){
        for(LivingEntity livingEntity : entities){
            if(!isEntityInfectable(livingEntity)) {
                if(Config.LOG_DISEASE_TRACKER.get()) LOGGER.warn("attempted to infect {}, entity of this type is not infectable",Helpers.formatEntityString(livingEntity));
                return;
            }
            infectUnchecked(livingEntity, diseases);
        }
    }

    public void infectUnchecked(LivingEntity entity, Disease disease){
        infectUnchecked(entity, List.of(disease));
    }

    public void infectUnchecked(List<LivingEntity> entities, Disease disease){
        for (LivingEntity livingEntity : entities){
            infectUnchecked(livingEntity, disease);
        }
    }

    public void infectUnchecked(LivingEntity entity, List<Disease> diseases){
        clean(entity.getUUID());
        DiseaseTrackerEntry infectionEntry = infectedEntities.computeIfAbsent(
            entity.getUUID(), uuid->new DiseaseTrackerEntry(uuid)
        );

        for(Disease disease : diseases){
            if(infectionEntry.contains(disease)) {
                infectionEntry.computeIfPresent(disease, DISEASE_MERGING_TASK);
                continue;
            }
            infectionEntry.add(disease.softCopy());
            if(Config.LOG_DISEASE_TRACKER.get()) LOGGER.info("Infected {}, with {}",Helpers.formatEntityLongString(entity),disease.toString());
        }

        setDirty();
    }

    public void cure(LivingEntity entity){

        if(!infectedEntities.containsKey(entity.getUUID())) return;
        infectedEntities.remove(entity.getUUID());
        if(Config.LOG_DISEASE_TRACKER.get()) LOGGER.info("Cured {}",entity.getUUID());
        setDirty();
    }

    public void cure(LivingEntity entity, Disease source){
        clean(entity.getUUID());

        if(!infectedEntities.containsKey(entity.getUUID())) return;
        infectedEntities.get(entity.getUUID()).remove(source);
        if(Config.LOG_DISEASE_TRACKER.get()) LOGGER.info("Cured {} from {}",entity.getUUID(),source.toString());
        setDirty();
    }

    public void cureAll(){
        infectedEntities.clear();
        if(Config.LOG_DISEASE_TRACKER.get()) LOGGER.info("Cured all entities");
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
            if(Config.LOG_DISEASE_TRACKER.get()) LOGGER.info("Modified Effects and or Symptoms of {}",entity.getUUID());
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
        if(!hasAnyDisease(entity)) throw new IllegalStateException("couldn't find entity "+entity.getUUID()+" on infected list");
        return infectedEntities.get(entity.getUUID()).getList();
    }

    public Optional<DiseaseTrackerEntry> getEntry(LivingEntity entity){
        if(!hasAnyDisease(entity)) return Optional.empty();
        return Optional.of(infectedEntities.get(entity.getUUID()));
    }

    public DiseaseTrackerEntry getEntryOrThrow(LivingEntity entity){
        if(!hasAnyDisease(entity)) throw new IllegalStateException("couldn't find entity "+entity.getUUID()+" on infected list");
        return infectedEntities.get(entity.getUUID());
    }

    public Map<UUID , DiseaseTrackerEntry> getData(){
        clean();
        Map<UUID, DiseaseTrackerEntry> output = new HashMap<>();
        infectedEntities.forEach((uuid, entry)->{
            output.put(uuid, entry);
        });
        return output;
    }

    public Set<UUID> getUUIDs(){
        clean();
        return new HashSet<>(infectedEntities.keySet());
    }

    public boolean isEmpty(){
        return infectedEntities.isEmpty();
    }

    public void tick(LivingEntity entity){
        if(!hasAnyDisease(entity)) return;
        DiseaseTrackerEntry entryToTick = infectedEntities.get(entity.getUUID());

        entryToTick.tick(entity.level(), entity);
        if(entryToTick.isDirty()){
            entryToTick.setClean();
            setDirty();
        }
    }
}