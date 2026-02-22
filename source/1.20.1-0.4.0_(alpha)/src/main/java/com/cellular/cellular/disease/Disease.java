package com.cellular.cellular.disease;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.MapTag;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.IForgeRegistry;

//change disease to be a instanced container for symptoms
public class Disease {
    private final DiseaseType type;
    private final DiseaseBehaviour behaviour;

    private long specialTicksPassed = 0;
    private long age = 0;
    private int ticksUntilSpecialBehaviour = 240; //if not set other wise, will default to ~10 min
    private int ticksSinceLastSpecialBehaviour = 0;

    public Disease(DiseaseType type, DiseaseBehaviour behaviour){
        //this.creationTime = level.getGameTime();
        this.type = type;
        this.behaviour = behaviour;
        //this.currentId = Disease.id;
        //Disease.id++;
        ticksUntilSpecialBehaviour = getSpecialTickInterval(type,ticksUntilSpecialBehaviour);
    }

    public Disease(DiseaseType type, DiseaseBehaviour behaviour, long age, long specialTicksPassed, int ticksSinceLastSpecialBehaviour){
        this.type = type;
        this.behaviour = behaviour.copy();
        this.age = age;
        this.specialTicksPassed = specialTicksPassed;
        this.ticksSinceLastSpecialBehaviour = ticksSinceLastSpecialBehaviour;
        ticksUntilSpecialBehaviour = getSpecialTickInterval(type,ticksUntilSpecialBehaviour);
    }

    public static int getSpecialTickInterval(DiseaseType type, @Nullable Integer fallBack){
        switch (type) {
            case FUNGI ->{
                return Config.FUNGI_SPECIAL_TICK_INTERVAL.get();
            }

            case BACTERIA -> {
                return Config.BACTERIA_SPECIAL_TICK_INTERVAL.get();
            }
        
            case VIRUS ->{
                return Config.VIRUS_SPECIAL_TICK_INTERVAL.get();
            }
        }

        return fallBack == null ? 0 : fallBack;
    }

    public static long getItemSurvivalTime(DiseaseType type, @Nullable Long fallBack){
        switch (type) {
            case FUNGI->{
                return Config.FUNGI_ITEM_SURVIVAL_TIME.get();
            }

            case BACTERIA->{
                return Config.BACTERIA_ITEM_SURVIVAL_TIME.get();
            }
            
            case VIRUS->{
                return Config.VIRUS_ITEM_SURVIVAL_TIME.get();
            }
        }

        return fallBack == null ? 0 : fallBack;
    }

    public boolean tick(Level level, @Nullable LivingEntity entity){
        age++;

        DiseaseContext ctx = new DiseaseContext(type, age, specialTicksPassed, entity);
        behaviour.tick(level, ctx, level.getRandom());
        if(ticksSinceLastSpecialBehaviour >= ticksUntilSpecialBehaviour) {
            behaviour.passiveEffectTick(level, ctx, level.getRandom());
            behaviour.spreadTick(level, ctx, level.getRandom(), this);
            //make 'em even less common to make sure that effects and mutation don't always apply at the same time
            if(level.getRandom().nextFloat() < 0.1f) {
                behaviour.mutationTick(level, level.getRandom(), specialTicksPassed, this);
            }
            specialTicksPassed++;
            ticksSinceLastSpecialBehaviour = 0;
            return true; //could have changed something (needs to set the tracker as 'Dirty')
        }else if(level.getRandom().nextFloat() < 0.025f) ticksSinceLastSpecialBehaviour++;
        return false; //nothing changed (continue as usual)
    }

    public DiseaseType getType(){
        return type;
    }

    public DiseaseBehaviour getBehaviour(){
        return behaviour;
    }

    public long getSpecialTicksPassed(){
        return specialTicksPassed;
    }

    public int getTicksSinceLastSpecialBehaviour(){
        return ticksSinceLastSpecialBehaviour;
    }

    public long getAge(){
        return age;
    }

    public boolean isRedundant(){
        return behaviour.isEmpty();
    }

    //this copies just Behaviour and type
    public Disease softCopy(){
        return new Disease(type, behaviour.copy());
    }

    //this copies everything (age included)
    public Disease copy(){
        return new Disease(type, behaviour, age, specialTicksPassed, ticksSinceLastSpecialBehaviour);
    }

    public CompoundTag save(CompoundTag tag){
        tag.putString("Type", type.name());
        //tag.put("CreationTime", creationTime);
        tag.putLong("Age", age);
        tag.putLong("SpecialTicksPassed", specialTicksPassed);
        tag.putInt("TicksSinceLastSpecialBehaviour", ticksSinceLastSpecialBehaviour);
        tag = behaviour.save(tag);
        return tag;
    }

    @Nullable
    public static Disease fromTag(CompoundTag tag){
        if(!Helpers.TagContains(tag,
            new String[]{"Type","Age","SpecialTicksPassed","TicksSinceLastSpecialBehaviour"}
        )) return null;

        DiseaseType type = DiseaseType.valueOf(tag.getString("Type"));

        Disease disease = new Disease(type, DiseaseBehaviour.fromTag(tag));
        disease.age = tag.getLong("Age");
        disease.specialTicksPassed = tag.getLong("SpecialTicksPassed");
        disease.ticksSinceLastSpecialBehaviour = tag.getInt("TicksSinceLastSpecialBehaviour");
        return disease;
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof Disease disease)) return false;
        return type == disease.getType() && disease.getBehaviour().equals(behaviour);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type,behaviour);
    }

    @Override
    public String toString() {
        return "Disease of type "+type.name()+" with Symptoms "+behaviour.getSymptoms()+" and Effects "+behaviour.getEffects();
    }

    public String toJsonStyleString(){
        return "disease:{type:"+type.name()+", symptoms:"+behaviour.getSymptoms()+", effects: "+behaviour.getEffects()+", age:"+age+", STP:"+specialTicksPassed+"}";
    }

    public static class DiseaseBehaviour{
        private final Map<Symptom,Integer> symptoms = new HashMap<>(); //map of symptom and it's severity
        private final Map<DiseaseEffect,Integer> effects = new HashMap<>(); //map of effect and it's severity
        private boolean created = false;

        protected DiseaseBehaviour(Map<Symptom,Integer> symptoms, Map<DiseaseEffect,Integer> effects) {
            /*
            do these two for each loops to make sure that if a ReferenceDisease gets loaded,
            after the Max values were changed in the config, the old values adjust to that.
            Also check for severity = 0 if the symptom or effect map has severity 0 
            at some point for a symptom or effect since that means it isn't a part of the disease
            so it gets removed.
            */
            symptoms.forEach((symptom, severity)->{
                if(warnNullSymptom(symptom)) return;
                severity = clampSeveritySymptom(severity);
                if(severity > 0) this.symptoms.put(symptom, severity);
            });

            effects.forEach((effect, severity)->{
                if(warnNullEffect(effect)) return;
                severity = clampSeverityEffect(severity);
                if(severity > 0) this.effects.put(effect, severity);
            });

            creationCheck();
        }


        protected static boolean warnNullSymptom(Symptom symptom){
            if (symptom == null){
                Cellular.LOGGER.warn("Attempted to add Null Symptom");
                return true;
            }
            return false;
        }

        protected static boolean warnNullEffect(DiseaseEffect effect){
            if (effect == null){
                Cellular.LOGGER.warn("Attempted to add Null Effect");
                return true;
            }
            return false;
        }

        public static int clampSeveritySymptom(int severity){
            return Math.min(severity, Config.MAX_SEVERITY_SYMPTOMS.get());
        }

        public static int clampSeverityEffect(int severity){
            return Math.min(severity, Config.MAX_SEVERITY_EFFECTS.get());
        }

        
        /*move these checks here, so that all behaviour components get added before the update calls happen,
        because some might rely on each other.*/
        private void creationCheck(){
            if(created) return;

            symptoms.forEach((symptom, severity)->{
                symptom.onUpdate(this, severity, BehaviourUpdateReason.CREATE);
            });

            effects.forEach((effect, severity)->{
                effect.onUpdate(this, severity, BehaviourUpdateReason.CREATE);
            });

            created = true;
        }

        //BUILDING AND CHANGING METHODS
        public static DiseaseBehaviour of(){
            return new DiseaseBehaviour(new HashMap<Symptom,Integer>(), new HashMap<DiseaseEffect,Integer>());
        }

        public static DiseaseBehaviour of(Map<Symptom,Integer> symptoms, Map<DiseaseEffect,Integer> effects){
            return new DiseaseBehaviour(new HashMap<>(symptoms), new HashMap<>(effects));
        }

        public DiseaseBehaviour copy(){
            return new DiseaseBehaviour(new HashMap<>(symptoms), new HashMap<>(effects));
        }

        public DiseaseBehaviour addSymptom(Symptom symptom, int severity){
            if(warnNullSymptom(symptom)) return this;
            severity = clampSeveritySymptom(severity);
            if(symptoms.containsKey(symptom)){
                setSymptom(symptom, severity); //already there trigger the correct onUpdate hook
            }else if(severity > 0) {
                symptoms.put(symptom, severity);
                symptom.onUpdate(this, severity, BehaviourUpdateReason.ADD);
            }
            return this;
        }

        public DiseaseBehaviour increaseSymptomSeverity(Symptom symptom, int severityIncrease){
            if(!symptoms.containsKey(symptom)) return this;

            int newSeverity = clampSeveritySymptom(symptoms.get(symptom)+severityIncrease);
            symptoms.put(symptom, newSeverity);
            symptom.onUpdate(this, newSeverity, BehaviourUpdateReason.INCREASE);
            return this;
        }

        public DiseaseBehaviour decreaseSymptomSeverity(Symptom symptom, int severityDecrease){
            if(!symptoms.containsKey(symptom)) return this;

            int newSeverity = symptoms.get(symptom)-severityDecrease;
            if(newSeverity > 0) symptoms.put(symptom,newSeverity);
            else symptoms.remove(symptom);
            symptom.onUpdate(this, newSeverity, BehaviourUpdateReason.DECREASE);
            return this;
        }

        public DiseaseBehaviour removeSymptom(Symptom symptom){
            if(symptoms.containsKey(symptom)) {
                symptom.onUpdate(this, symptoms.get(symptom), BehaviourUpdateReason.REMOVE);
                symptoms.remove(symptom);
            }
            return this;
        }

        public DiseaseBehaviour setSymptom(Symptom symptom, int severity){
            if(warnNullSymptom(symptom)) return this;

            severity = clampSeveritySymptom(severity);

            if(symptoms.containsKey(symptom) && severity > 0){
                symptoms.put(symptom, severity);
                symptom.onUpdate(this, severity, BehaviourUpdateReason.SET);
            }else if(symptoms.containsKey(symptom)){
                removeSymptom(symptom);
            }else if(severity > 0){
                addSymptom(symptom, severity);
            }
            return this;
        }

        public boolean containsSymptom(Symptom symptom){
            return symptoms.containsKey(symptom);
        }

        public int getSymptomSeverity(Symptom symptom){
            return symptoms.containsKey(symptom) ? symptoms.get(symptom) : 0; //if it contains the symptom return the severity otherwise return 0
        }

        public DiseaseBehaviour addEffect(DiseaseEffect effect, int severity){
            if(warnNullEffect(effect)) return this;
            severity = clampSeverityEffect(severity);
            if(effects.containsKey(effect)) {
                setEffect(effect, severity); //already there trigger the correct onUpdate hook
            }else if(severity > 0){
                effects.put(effect, severity);
                effect.onUpdate(this, severity, BehaviourUpdateReason.ADD);
            }
            return this;
        }

        public DiseaseBehaviour increaseEffectSeverity(DiseaseEffect effect, int severityIncrease){
            if(!effects.containsKey(effect)) return this;

            int newSeverity = clampSeverityEffect(effects.get(effect)+severityIncrease);
            effects.put(effect, newSeverity);
            effect.onUpdate(this, newSeverity, BehaviourUpdateReason.INCREASE);
            return this;
        }

        public DiseaseBehaviour decreaseEffectSeverity(DiseaseEffect effect, int severityDecrease){
            if(!effects.containsKey(effect)) return this;

            int newSeverity = effects.get(effect)-severityDecrease;
            if(newSeverity > 0) effects.put(effect, newSeverity);
            else effects.remove(effect);
            effect.onUpdate(this, newSeverity, BehaviourUpdateReason.DECREASE);
            return this;
        }

        public DiseaseBehaviour removeEffect(DiseaseEffect effect){
            if(effects.containsKey(effect)) {
                effect.onUpdate(this, effects.get(effect), BehaviourUpdateReason.REMOVE);
                effects.remove(effect);
            }
            return this;
        }

        public DiseaseBehaviour setEffect(DiseaseEffect effect, int severity){
            if(warnNullEffect(effect)) return this;

            severity = clampSeverityEffect(severity);

            if(effects.containsKey(effect) && severity > 0){
                effects.put(effect, severity);
                effect.onUpdate(this, severity, BehaviourUpdateReason.SET);
            }else if(effects.containsKey(effect)){
                removeEffect(effect);
            }else if(severity > 0){
                addEffect(effect, severity);
            }

            return this;
        }

        public boolean containsEffect(DiseaseEffect effect){
            return effects.containsKey(effect);
        }

        public int getEffectSeverity(DiseaseEffect effect){
            return effects.containsKey(effect) ? effects.get(effect) : 0; //if it contains the effect return the severity otherwise return 0
        }

        public Map<Symptom,Integer> getSymptoms(){
            return Map.copyOf(symptoms);
        }

        public Map<DiseaseEffect,Integer> getEffects(){
            return Map.copyOf(effects);
        }

        public boolean isEmpty(){
            return symptoms.isEmpty() && effects.isEmpty();
        }

        //SAVING STUFF
        public CompoundTag save(CompoundTag tag){
            MapTag symptomsTag = new MapTag("Symptoms");
            MapTag effectsTag = new MapTag("Effects");

            for(Symptom symptom : symptoms.keySet()){
                symptomsTag.put(StringTag.valueOf(symptom.getId().toString()), IntTag.valueOf(symptoms.get(symptom)));
            }
            
            for(DiseaseEffect effect : effects.keySet()){
                effectsTag.put(StringTag.valueOf(effect.getId().toString()), IntTag.valueOf(effects.get(effect)));
            }

            tag = symptomsTag.save(tag);
            tag = effectsTag.save(tag);

            return tag;
        }

        public static DiseaseBehaviour fromTag(CompoundTag tag){
            if(!MapTag.isTagValid(tag, "Symptoms") || !MapTag.isTagValid(tag, "Effects")) return DiseaseBehaviour.of();
            Map<Symptom,Integer> symptoms = new HashMap<>();
            Map<DiseaseEffect,Integer> effects = new HashMap<>();

            IForgeRegistry<Symptom> symptomRegistry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.get();
            IForgeRegistry<DiseaseEffect> diseaseEffectRegistry = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.get();

            Cellular.LOGGER.info("symptomRegistry {}",(symptomRegistry == null ? "null" : symptomRegistry));

            MapTag symptomsTag = MapTag.load("Symptoms", tag, Tag.TAG_STRING, Tag.TAG_INT);
            MapTag effectsTag = MapTag.load("Effects", tag, Tag.TAG_STRING, Tag.TAG_INT);
            
            symptomsTag.keySet().forEach(t->{
                ResourceLocation symptomID = ResourceLocation.tryParse(t.getAsString());
                if(symptomID == null) return;
                Symptom symptom = symptomRegistry.getValue(symptomID);
                if(symptom == null) return;

                Tag severityTag = symptomsTag.getValue(t);
                if(!(severityTag instanceof IntTag intTag)) return;
                int severity = intTag.getAsInt();

                symptoms.put(symptom, severity);
            });

            effectsTag.keySet().forEach(t->{
                ResourceLocation effectID = ResourceLocation.tryParse(t.getAsString());
                if(effectID == null) return;
                DiseaseEffect effect = diseaseEffectRegistry.getValue(effectID);
                if(effect == null) return;

                Tag severityTag = effectsTag.getValue(t);
                if(!(severityTag instanceof IntTag intTag)) return;
                int severity = intTag.getAsInt();

                effects.put(effect, severity);
            });

            return new DiseaseBehaviour(symptoms, effects);
        }

        public MapTag getSymptomsMapAsMapTag(){
            MapTag symptomsMapTag = new MapTag("Symptoms");

            for(Symptom symptom : symptoms.keySet()){
                symptomsMapTag.put(StringTag.valueOf(symptom.getId().toString()), IntTag.valueOf(symptoms.get(symptom)));
            }

            return symptomsMapTag;
        }

        public MapTag getEffectsMapAsMapTag(){
            MapTag effectsMapTag = new MapTag("Effects");

            for(DiseaseEffect effect : effects.keySet()){
                effectsMapTag.put(StringTag.valueOf(effect.getId().toString()), IntTag.valueOf(effects.get(effect)));
            }

            return effectsMapTag;
        }

        //OVERRIDDEN DEFAULT OBJECT METHODS
        @Override
        public boolean equals(Object obj) {
            if(this == obj) return true;
            if(!(obj instanceof DiseaseBehaviour behaviour)) return false;
            return symptoms.equals(behaviour.getSymptoms()) && effects.equals(behaviour.getEffects());
        }

        @Override
        public int hashCode() {
            return Objects.hash(symptoms, effects);
        }

        //TICKING
        public void tick(Level level, DiseaseContext ctx, RandomSource random){
            for(DiseaseEffect effect : effects.keySet()){
                if(effect.getTickingBehaviour().equals(EffectBehaviour.PASSIVE)) continue;
                int severity = effects.get(effect);
                effect.apply(level, ctx, severity);
            }
        }

        public void passiveEffectTick(Level level, DiseaseContext ctx, RandomSource random){
            for(DiseaseEffect effect : effects.keySet()){
                if(effect.getTickingBehaviour().equals(EffectBehaviour.ACTIVE)) continue;
                int severity = effects.get(effect);
                int min = effect.minRand();
                int max = effect.maxRand();
                int rand = min >= max ? min : random.nextInt(min, max);
                if(effect.canApply(level, ctx, severity, rand)){
                    effect.apply(level, ctx, severity);
                }
            }
        }

        public void spreadTick(Level level, DiseaseContext ctx, RandomSource random, Disease disease){
            Disease diseaseCopy = disease.softCopy();
            for(Symptom symptom : symptoms.keySet()){
                int min = symptom.minRand();
                int max = symptom.maxRand();
                int severity = symptoms.get(symptom);
                switch (symptom.getSpreadType()) {
                    case AIR_BORNE ->{
                        DiseaseTracker tracker = DiseaseTracker.get(ctx.entity().getServer());
                        
                        double spreadRadius = symptom.SpreadRadius(severity, ctx.specialTicksPassed(), ctx.age());
                        List<Entity> entities = Helpers.getEntitiesInRadius(level, ctx.entity().blockPosition(), spreadRadius, null);
                        
                        for(Entity entity : entities){

                            int rand = min >= max ? min : random.nextInt(min, max);
                            if(!(rand < symptom.SpreadChance(severity, ctx.specialTicksPassed(), ctx.age()))) continue;

                            if(entity instanceof LivingEntity livingEntity){
                                if(symptom.canSpreadTo(livingEntity, severity, ctx.specialTicksPassed(), ctx.age())){
                                    symptom.onSpread(level, ctx, severity);
                                    tracker.infect(livingEntity, disease);
                                }
                            }
                        }
                    }

                    case TOUCH_BORNE ->{
                        List<ItemStack> hands = Helpers.getHandSlots(ctx.entity());
                        if(hands.isEmpty()) break;
                        for(ItemStack handSlot : hands){
                            int rand = min >= max ? min : random.nextInt(min, max);
                            if(!(rand < symptom.SpreadChance(severity, ctx.specialTicksPassed(), ctx.age()))) continue;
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
                            diseaseTag = diseaseCopy.save(diseaseTag);

                            long expiryTime = System.currentTimeMillis()+getItemSurvivalTime(disease.getType(), null);//use real life time here since it's unified and counts offline time too
                            diseaseTag.putLong("ExpiryMillis", expiryTime);

                            diseasesList.add(diseaseTag);
                            handSlot.setTag(tag);
                        }
                    }

                    case WATER_BORNE->{
                        //TODO: integrate this once you know what it should do
                    }
                }
            }
        }

        public void mutationTick(Level level, RandomSource random, long specialTicksPassed, Disease disease){
            for(DiseaseEffect effect : new HashSet<>(effects.keySet())){
                int min = effect.minRand();
                int max = effect.maxRand();
                int rand = min >= max ? min : random.nextInt(min, max);
                int severity = effects.get(effect);
                long age = disease.getAge();
                if(!(rand <= effect.mutationChance(severity, specialTicksPassed, age))) continue;
                effect.mutate(level, this, severity, specialTicksPassed, age);
            }
        }
    }
}