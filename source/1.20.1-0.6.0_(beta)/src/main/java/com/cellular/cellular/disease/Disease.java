package com.cellular.cellular.disease;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;

import com.cellular.cellular.disease.attributes.BehaviourAttribute;
import com.cellular.cellular.disease.attributes.FloatAttribute;
import com.cellular.cellular.disease.attributes.IntegerAttribute;
import com.cellular.cellular.disease.attributes.NumericAttribute;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;

import com.cellular.cellular.events.BehaviourAttributeEvent;
import com.cellular.cellular.events.disease.DiseaseEventController;
import com.cellular.cellular.events.disease.DiseaseTickEvent;
import com.cellular.cellular.events.disease.PassiveEffectTickEvent;

import com.cellular.cellular.helpers.Helpers;

import com.google.common.collect.ImmutableMap;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.IForgeRegistry;

//change disease to be a instanced container for symptoms
/**
 * This class is the center of the Disease system it is a container for data a disease needs though its behaviour is described by a DiseaseBehaviour object given to it
 * @see DiseaseBehaviour
 */
public class Disease {

    private static final String[] REQUIRED_DISEASE_TAGS = new String[]{"Type","Age","SpecialTicksPassed","TicksSinceLastSpecialBehaviour"};

    private final DiseaseType type;
    private final DiseaseBehaviour behaviour;

    private long specialTicksPassed = 0;
    private long age = 0;
    private int ticksUntilSpecialBehaviour = 240; //if not set other wise, will default to ~10 min
    private int ticksSinceLastSpecialBehaviour = 0;
    private int ticksToIncubate = -1;

    private transient IntegerAttribute activity;

    /**
     * This is the bare bones constructor of a Disease
     * @param type the Type of the disease
     * @param behaviour the behaviour of the disease
     * 
     * @see DiseaseBehaviour
     * @see com.cellular.cellular.disease.DiseaseType DiseaseType
     * @see com.cellular.cellular.disease.diseaseTypes.DiseaseTypes DiseaseTypes (all cellular native types)
     */
    public Disease(DiseaseType type, DiseaseBehaviour behaviour){
        this.type = type;
        this.behaviour = behaviour;
        ticksUntilSpecialBehaviour = type.getSpecialTickInterval();
    }

    /**
     * This is the same constructor that the {@link Disease#fromTag(CompoundTag)} method uses and allows almost full prior control of the resulting Disease
     * @param type the Type of the disease
     * @param behaviour the behaviour of the disease
     * @param age the age of the disease in ticks
     * @param specialTicksPassed the amount of specialBehaviourTicks passed (ticks with spreading , passive effect applying and or mutation)
     * @param ticksSinceLastSpecialBehaviour the amount of ticks since the last specialBehaviourTick
     * 
     * @see DiseaseBehaviour
     * @see com.cellular.cellular.disease.DiseaseType DiseaseType
     * @see com.cellular.cellular.disease.diseaseTypes.DiseaseTypes DiseaseTypes (all cellular native types)
    */
    public Disease(DiseaseType type, DiseaseBehaviour behaviour, long age, long specialTicksPassed, int ticksSinceLastSpecialBehaviour, int ticksToIncubate){
        this.type = type;
        this.behaviour = behaviour.copy();
        this.age = age;
        this.specialTicksPassed = specialTicksPassed;
        this.ticksSinceLastSpecialBehaviour = ticksSinceLastSpecialBehaviour;
        this.ticksToIncubate = ticksToIncubate;
        ticksUntilSpecialBehaviour = type.getSpecialTickInterval();
    }

    /**
     * NEVER CALL YOURSELF
     * @hidden 
    */
    public boolean tick(Level level, LivingEntity entity){
        age++;

        if(ticksToIncubate < 0) { //any negative number is invalid and gets a random positive incubation period assigned
            ticksToIncubate = (int)(600 * level.getRandom().nextInt(1, Config.MAX_RANDOM_INCUBATION_BASE.get()+1) * ((FloatAttribute)behaviour.getAttribute("incubation_time_multiplier")).get());
        }
        if(age <= ticksToIncubate) {
            return false; //not incubated enough yet -> nothing changed
        }

        if(activity == null) activity = (IntegerAttribute)behaviour.getAttributeOrThrow("activity");

        DiseaseContext ctx = new DiseaseContext(type, age, specialTicksPassed, entity, behaviour.getAttributes());
        behaviour.tick(level, ctx, level.getRandom());

        if(ticksSinceLastSpecialBehaviour >= ticksUntilSpecialBehaviour) {
            behaviour.passiveEffectTick(level, ctx, level.getRandom(), this);
            behaviour.spreadTick(level, ctx, level.getRandom(), this);
            //make 'em even less common to make sure that effects and mutation don't always apply at the same time
            if(level.getRandom().nextFloat() < 0.1f) {
                behaviour.mutationTick(level, level.getRandom(), specialTicksPassed, this);
            }
            specialTicksPassed++;
            ticksSinceLastSpecialBehaviour = 0;

            DiseaseEventController.fire(new DiseaseTickEvent(level.getGameTime(), this, level, entity, ctx));
            return true; //could have changed something (needs to set the tracker as 'Dirty')
        }else if(level.getRandom().nextFloat() < 0.025f*activity.get()) ticksSinceLastSpecialBehaviour++;

        DiseaseEventController.fire(new DiseaseTickEvent(level.getGameTime(), this, level, entity, ctx));
        return false; //nothing changed (continue as usual)
    }

    /**
     * This method returns the type of the disease
     * @return The DiseaseType of this Disease
     * 
     * @see com.cellular.cellular.disease.DiseaseType DiseaseType
     * @see com.cellular.cellular.disease.diseaseTypes.DiseaseTypes DiseaseTypes (all cellular native types)
     */
    public DiseaseType getType(){
        return type;
    }

    /**
     * This method returns the Disease's DiseaseBehaviour
     * @return the exact reference of this Disease's DiseaseBehaviour (still final, meaning no changing references)
     * 
     * @see DiseaseBehaviour
     */
    public DiseaseBehaviour getBehaviour(){
        return behaviour;
    }

    /**
     * This method returns the amount of special ticks that have passed (in the diseaseTracker command: STP)
     * @return the amount of ticks where the disease attempted to spread, applied passive DiseaseEffects and or mutate
     */
    public long getSpecialTicksPassed(){
        return specialTicksPassed;
    }

    /**
     * This method returns the amount of random ticks passed since the last specialBehaviour increases with a 2.5% chance per tick (~2.5 seconds)
     * @return the amount of random ticks since the last Special Behaviour
     */
    public int getTicksSinceLastSpecialBehaviour(){
        return ticksSinceLastSpecialBehaviour;
    }

    /**
     * This is returns the age of a disease
     * @return the age of this disease in ticks
     */
    public long getAge(){
        return age;
    }

    /**
     * This determines if a disease is "redundant" meaning it would have no effect to the game (will be flagged by the DiseaseTracker clean up system)
     * @return {@code true} if the behaviour is empty
     */
    public boolean isRedundant(){
        return behaviour.isEmpty();
    }

    /**
     * This method determines if a disease is long enough on an entity to start working
     * @return {@code true} if age is greater than the ticks it has to incubate for
     */
    public boolean isIncubated(){
        if(ticksToIncubate == -1) return false; //not decided yet => can't be incubated
        return age > ticksToIncubate;
    }

    //this copies just Behaviour and type
    public Disease softCopy(){
        return new Disease(type, behaviour.copy());
    }

    //this copies everything (age & incubation period included)
    public Disease copy(){
        return new Disease(type, behaviour, age, specialTicksPassed, ticksSinceLastSpecialBehaviour, ticksToIncubate);
    }

    /**
     * This method is used to serialize diseases on to a CompoundTag
     * @param tag the tag you want the disease to save onto
     * @return the CompoundTag containing this disease's data
     * 
     * @see net.minecraft.nbt.CompoundTag CompoundTag
     */
    public CompoundTag save(CompoundTag tag){
        tag.putString("Type", type.getId().toString());
        //tag.put("CreationTime", creationTime);
        tag.putLong("Age", age);
        tag.putLong("SpecialTicksPassed", specialTicksPassed);
        tag.putInt("TicksSinceLastSpecialBehaviour", ticksSinceLastSpecialBehaviour);
        tag.putInt("TicksToIncubate", ticksToIncubate);
        tag = behaviour.save(tag);
        return tag;
    }

    /**
     * This method deserializes a Disease from a tag. returns null if a registry bound error occurs during deserialization
     * @param tag the tag with the disease's data on it
     * @return the Disease saved on the tag
     * 
     * @see net.minecraft.nbt.CompoundTag CompoundTag
     */
    @Nullable
    public static Disease fromTag(CompoundTag tag){
        if(!Helpers.TagContains(tag, REQUIRED_DISEASE_TAGS)) return null;

        DiseaseType type = getTypeFromId(tag.getString("Type"));

        if(type == null) {
            Cellular.LOGGER.warn("Attempted to deserialize invalid DiseaseType");
            return null;
        }

        Disease disease = new Disease(type, DiseaseBehaviour.fromTag(tag));
        disease.age = tag.getLong("Age");
        disease.specialTicksPassed = tag.getLong("SpecialTicksPassed");
        disease.ticksSinceLastSpecialBehaviour = tag.getInt("TicksSinceLastSpecialBehaviour");
        disease.ticksToIncubate = tag.getInt("TicksToIncubate");
        return disease;
    }

    /**
     * This method allows you to turn a ResourceLocation like cellular:virus into a DiseaseType
     * @param idString a ResourceLocation string
     * @return the DiseaseType associated with this ResourceLocation or null if it is invalid
     * 
     * @see com.cellular.cellular.disease.diseaseTypes.DiseaseTypes DiseaseTypes (all cellular native DiseaseTypes)
     */
    @Nullable
    public static DiseaseType getTypeFromId(String idString){
        ResourceLocation id = ResourceLocation.tryParse(idString);
        if(id == null) return null;

        IForgeRegistry<DiseaseType> diseaseTypeRegistry = DiseaseTypes.DISEASE_TYPES_REGISTRY.getOrThrow();
        DiseaseType type = diseaseTypeRegistry.getValue(id);
        
        return type;
    }

    /** @hidden */
    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof Disease disease)) return false;
        return type == disease.getType() && disease.getBehaviour().equals(behaviour);
    }

    /** @hidden */
    @Override
    public int hashCode() {
        return Objects.hash(type,behaviour);
    }

    /**
     * This method tells you it's type, symptoms and effects as a coherent sentence.
     * For data analysis {@link Disease#toJsonStyleString()} is preferred
     */
    @Override
    public String toString() {
        return "Disease of type "+type.getName().getString()+" with Symptoms "+behaviour.getSymptoms()+" and Effects "+behaviour.getEffects();
    }

    /**
     * This method is the more compact and advanced version of {@link Disease#toString()}
     * @return a string containing all important data of a Disease in a compact way
     */
    public String toJsonStyleString(){
        return "disease:{type:"+type.getName().getString()+", symptoms:"+behaviour.getSymptoms()+", effects:"+behaviour.getEffects()+", attributes:"+behaviour.getAttributes()+", age:"+age+", STP:"+specialTicksPassed+"}";
    }

    /**
     * This class is used by Diseases to remember core details like effects, symptoms and further attributes of a Disease
     * this also means that the diseaseBehaviour is the actual brain of a disease the disease is just a wrapper to fit into all systems
     */
    public static class DiseaseBehaviour{
        
        /**
         * This enum is used by {@link DiseaseBehaviour#clear(ClearTasks...)} to describe what to clear
         */
        public enum ClearTasks{
            SYMPTOMS,
            EFFECTS,
            ATTRIBUTES
        }

        public static final String SYMPTOMS_TAG_NAME = "Symptoms";
        public static final byte SYMPTOMS_TAG_TYPE = Tag.TAG_COMPOUND;
        public static final String EFFECTS_TAG_NAME = "Effects";
        public static final byte EFFECTS_TAG_TYPE = Tag.TAG_COMPOUND;
        public static final String ATTRIBUTES_TAG_NAME = "Attributes";
        public static final byte ATTRIBUTES_TAG_TYPE = Tag.TAG_COMPOUND;

        private static final String[] REQUIRED_BEHAVIOUR_TAGS = new String[]{SYMPTOMS_TAG_NAME,EFFECTS_TAG_NAME};

        private static final Runnable EMPTY_TASK = ()->{};

        private final Map<Symptom,Integer> symptoms = new HashMap<>(); //map of symptom and it's severity
        private final Map<DiseaseEffect,Integer> effects = new HashMap<>(); //map of effect and it's severity
        private final Map<String, BehaviourAttribute<?>> attributes = BehaviourAttributeEvent.getPreset(); //map of every single attribute of a behaviour stored by name

        private boolean created = false;
        private boolean acceptAttributeChangedEvent = true;

        private final Runnable RESET_ATTRIBUTES_TASK = ()->{
            attributes.forEach((name,attribute)->attribute.reset());
        };

        private final ImmutableMap<ClearTasks,Runnable> clearTasks = ImmutableMap.of(
            ClearTasks.SYMPTOMS, symptoms::clear,
            ClearTasks.EFFECTS, effects::clear,
            ClearTasks.ATTRIBUTES, RESET_ATTRIBUTES_TASK
        );

        /**
         * This is the constructor used internally by the {@code of} methods. it also clamps all given {@code DiseaseBehaviourComponent}'s severity to the set limit in the config
         * and runs the {@code onUpdate} method with the {@code BehaviourUpdateReason} value of {@code CREATE}
         * @param symptoms a Map containing a symptom as key and it's severity as value
         * @param effects a Map containing a DiseaseEffect (named this way to make it easier to pick betweene vanilla minecraft packages) as key and it's severity as value
         * 
         * @see java.util.Map Map
         * @see com.cellular.cellular.disease.DiseaseBehaviourComponent DiseaseBehaviourComponent
         * @see com.cellular.cellular.disease.BehaviourUpdateReason BehaviourUpdateReason
        */
        protected DiseaseBehaviour(Map<Symptom,Integer> symptoms, Map<DiseaseEffect,Integer> effects) {
            /*
            do these two for each loops to make sure that if a ReferenceDisease gets loaded,
            after the Max values were changed in the config, the old values adjust to that.
            Also check for severity = 0 if the symptom or effect map has severity 0 
            at some point for a symptom or effect since that means it isn't a part of the disease
            so it gets removed.
            */
            validateAttributes();

            symptoms.forEach((symptom, severity)->{
                if(warnNullSymptom(symptom)) return;
                severity = clampSeverity(severity);
                if(severity > 0) this.symptoms.put(symptom, severity);
            });

            effects.forEach((effect, severity)->{
                if(warnNullEffect(effect)) return;
                severity = clampSeverity(severity);
                if(severity > 0) this.effects.put(effect, severity);
            });

            if(!effects.isEmpty() || !symptoms.isEmpty()) creationCheck();
        }

        protected DiseaseBehaviour(Map<Symptom,Integer> symptoms, Map<DiseaseEffect,Integer> effects, Map<String,Tag> attributeValues) {
            /*
            do these two for each loops to make sure that if a ReferenceDisease gets loaded,
            after the Max values were changed in the config, the old values adjust to that.
            Also check for severity = 0 if the symptom or effect map has severity 0 
            at some point for a symptom or effect since that means it isn't a part of the disease
            so it gets removed.
            */

            attributeValues.forEach((name,attributeTag)->{
                if(warnNullAttribute(name, attributeTag)) return;
                BehaviourAttribute<?> attribute = this.attributes.get(name);
                try{
                    attribute.setFromTag(attributeTag);
                }catch(Exception e){
                    Cellular.LOGGER.error("unexpected error whilst constructing DiseaseBehaviour", e);
                }
            });

            validateAttributes(); //put here so that we don't trigger any events before creation event

            symptoms.forEach((symptom, severity)->{
                if(warnNullSymptom(symptom)) return;
                severity = clampSeverity(severity);
                if(severity > 0) this.symptoms.put(symptom, severity);
            });

            effects.forEach((effect, severity)->{
                if(warnNullEffect(effect)) return;
                severity = clampSeverity(severity);
                if(severity > 0) this.effects.put(effect, severity);
            });

            if(!effects.isEmpty() || !symptoms.isEmpty()) creationCheck();
        }

        /**
         * This is the method used to warn via log,that a symptom entered being Null (as to not have a NullPointerException immediately)
         * @param symptom the symptom in question
         * @return true if it detected that the symptom was null
         * 
         * @see NullPointerException
         */
        protected static boolean warnNullSymptom(Symptom symptom){
            if (symptom == null){
                Cellular.LOGGER.warn("Attempted to add Null Symptom");
                return true;
            }
            return false;
        }

        /**
         * This is the method used to warn via log,that a effect entered being Null (as to not have a NullPointerException immediately)
         * @param effect the symptom in question
         * @return true if it detected that the effect was null
         */
        protected static boolean warnNullEffect(DiseaseEffect effect){
            if (effect == null){
                Cellular.LOGGER.warn("Attempted to add Null Effect");
                return true;
            }
            return false;
        }

        protected static boolean warnNullAttribute(String name, Tag attributeTag){
            if(name == null){
                Cellular.LOGGER.warn("Can't assign Attribute value for null");
                return true;
            }else if(attributeTag == null){
                Cellular.LOGGER.warn("Can't use given value for {}, attributeTag is Null",name);
                return true;
            }
            return false;
        }

        protected boolean innerAttributesEqual(DiseaseBehaviour other){
            Map<String, BehaviourAttribute<?>> otherAttributes = other.getAttributes();
            
            for(String name : Set.copyOf(otherAttributes.keySet())){
                BehaviourAttribute<?> attribute = attributes.get(name);
                BehaviourAttribute<?> otherAttribute = otherAttributes.get(name);
                if(!attribute.equals(otherAttribute)) return false;
            }
            
            return true;
        }

        /**
         * This method allows clamping a severity of a disease component to the specified value in the config (does not rule out 0)
         * @param severity the severity of the symptom
         * @return the clamped down severity
         * 
         * @see com.cellular.cellular.disease.Symptom Symptom
         */
        public static int clampSeverity(int severity){
            return Math.min(severity, Config.MAX_SEVERITY.get());
        }

        
        /*move these checks here, so that all behaviour components get added before the update calls happen,
        because some might rely on each other.*/
        private void creationCheck(){
            if(created) return;

            symptoms.forEach((symptom, severity)->symptom.onUpdate(this, severity, BehaviourUpdateReason.CREATE));

            effects.forEach((effect, severity)->effect.onUpdate(this, severity, BehaviourUpdateReason.CREATE));

            created = true;
        }

        //this will make sure that attributes can fire the appropriate event when changed
        private void validateAttributes(){
            attributes.forEach((name,attribute)->attribute.setOwner(this));
        }

        //used for copying values over
        private Map<String,Tag> copyAttributeValues(){
            Map<String,Tag> attributeValues = new HashMap<>();

            attributes.forEach((name,attribute)->attributeValues.put(name,attribute.getAsTag()));

            return attributeValues;
        }

        //BUILDING AND CHANGING METHODS
        /**
         * This is the public constructor of an empty DiseaseBehaviour
         * @return an empty DiseaseBehaviour
         */
        public static DiseaseBehaviour of(){
            return new DiseaseBehaviour(new HashMap<Symptom,Integer>(), new HashMap<DiseaseEffect,Integer>());
        }

        /**
         * This is the constructor for making a DiseaseBehaviour with set content
         * @param symptoms the Symptoms that the DiseaseBehaviour should have
         * @param effects the DiseaseEffects the DiseaseBehaviour should have
         * @return a new DiseaseBehaviour object containing the given DiseaseBehaviourComponents
         * 
         * @see com.cellular.cellular.disease.Symptom Symptom
         * @see com.cellular.cellular.disease.DiseaseEffect DiseaseEffect (often referred to as "Effect")
         * @see com.cellular.cellular.disease.DiseaseBehaviourComponent DiseaseBehaviourComponent
         */
        public static DiseaseBehaviour of(Map<Symptom,Integer> symptoms, Map<DiseaseEffect,Integer> effects){
            return new DiseaseBehaviour(new HashMap<>(symptoms), new HashMap<>(effects));
        }

        /**
         * This is the constructor for making a DiseaseBehaviour with set content
         * @param symptoms the Symptoms that the DiseaseBehaviour should have
         * @param effects the DiseaseEffects the DiseaseBehaviour should have
         * @param attributeValues a map of attribute names and their values as Tags that the DiseaseBehaviour should have
         * @return a new DiseaseBehaviour object containing the given DiseaseBehaviourComponents and having the given Attributes set
         */
        public static DiseaseBehaviour of(Map<Symptom,Integer> symptoms, Map<DiseaseEffect,Integer> effects, Map<String,Tag> attributeValues){
            return new DiseaseBehaviour(new HashMap<>(symptoms), new HashMap<>(effects), new HashMap<>(attributeValues));
        }

        /**
         * This method is use to create empty DiseaseBehaviors as a place holder
         * @return a DiseaseBehaviour without any symptoms or effects and preset attributes
         */
        public static DiseaseBehaviour empty(){
            return new DiseaseBehaviour(Map.of(), Map.of());
        }

        /**
         * This method returns an exact copy of the DiseaseBehaviour object calling it
         * @return the full copy of the object with all Effects and Symptoms
         */
        public DiseaseBehaviour copy(){
            return new DiseaseBehaviour(new HashMap<>(symptoms), new HashMap<>(effects), copyAttributeValues());
        }

        /**
         * This method allows you to copy the state of a diseaseBehaviour onto this object
         * @param template the DiseaseBehaviour whose values you want to copy
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour copy(DiseaseBehaviour template){
            if(template.strictAttributeEquals(this) || template.isEmpty()) return this; //skips if this object already is equal to the template or if the template is empty (use clear() instead)

            mergeAttributes(template, false);

            effects.clear();
            symptoms.clear();

            Map<Symptom,Integer> templateSymptoms = template.getSymptoms();
            Map<DiseaseEffect,Integer> templateEffects = template.getEffects();

            if(!templateSymptoms.isEmpty()) templateSymptoms.forEach((symptom, severity)->symptoms.put(symptom, severity));
            if(!templateEffects.isEmpty()) templateEffects.forEach((effect, severity)->effects.put(effect, severity));

            /*make sure that the change gets registered for the possibly new content.
            use creation check here since this basically works like the constructor but allows for quick behaviour swapping*/
            created = false;
            creationCheck();

            return this;
        }

        /**
         * This method allows you to merge the symptoms ,effects and attributes of another disease behaviour on to this one
         * @param template the other DiseaseBehaviour this DiseaseBehaviour should merge with
         * @param preferHighest if {@code true} will prefer the one with the higher severity, if {@code false} sets the value to the one on the template
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour merge(DiseaseBehaviour template, boolean preferHighest, boolean mergeAttributes){
            if(template.isEmpty() || template.strictAttributeEquals(this)) return this;

            if(mergeAttributes) {
                mergeAttributes(template, preferHighest);
            }

            Map<Symptom,Integer> templateSymptoms = template.getSymptoms();
            Map<DiseaseEffect,Integer> templateEffects = template.getEffects();

            if(!templateSymptoms.isEmpty()) templateSymptoms.forEach(
                (symptom,severity)->{
                    if(symptoms.containsKey(symptom)){
                        if(symptoms.get(symptom) >= severity && preferHighest) return;
                    }
                    symptoms.put(symptom, severity);
                }
            );
            if(!templateEffects.isEmpty()) templateEffects.forEach(
                (effect,severity)->{
                    if(effects.containsKey(effect)){
                        if(effects.get(effect) >= severity && preferHighest) return;
                    }
                    effects.put(effect, severity);
                }
            );

            created = false;
            creationCheck(); //use creation update hook as it checks all at once and not one after another

            return this;
        }

        /**
         * This method is just like {@link DiseaseBehaviour#merge(DiseaseBehaviour, boolean, boolean)} except that it only merges attributes
         * @param template the template to take the attribute values from
         * @param preferStrongest if this is set to {@code true} it will use the stronger value for all implementors of {@link com.cellular.cellular.disease.attributes.NumericAttribute NumericAttribute} (stronger in this case is either ascending or descending depending on {@link com.cellular.cellular.disease.attributes.NumericAttribute#isArrangedInAscendingOrder() NumericAttribute.isArrangedInAscendingOrder()})
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour mergeAttributes(DiseaseBehaviour template, boolean preferStrongest){
            acceptAttributeChangedEvent = false;

            Map<String,BehaviourAttribute<?>> templateAttributes = template.getAttributes();

            templateAttributes.forEach(
                (name,templateAttribute)->{
                    mergeAttribute(templateAttribute, preferStrongest);
                }
            );

            acceptAttributeChangedEvent = true;

            return this;
        }

        /**
         * This method does the job of {@link DiseaseBehaviour#mergeAttributes(DiseaseBehaviour, boolean)} except it does it only for one instead of all attributes
         * @param templateAttribute the template attribute to take the value from
         * @param preferStrongest if this is set to {@code true} and the {@code templateAttribute} is is an implementors of {@link com.cellular.cellular.disease.attributes.NumericAttribute NumericAttribute} it will use the stronger value (stronger in this case is either ascending or descending depending on {@link com.cellular.cellular.disease.attributes.NumericAttribute#isArrangedInAscendingOrder() NumericAttribute.isArrangedInAscendingOrder()})
         */
        public void mergeAttribute(BehaviourAttribute<?> templateAttribute, boolean preferStrongest){
            try{
                BehaviourAttribute<?> attribute =attributes.get(templateAttribute.getName());
                if(preferStrongest && templateAttribute instanceof NumericAttribute numAttribute){
                    //we can assume that if one is a numeric attribute and they are registered under the same name they must be of the same type so compareTo is ok
                    int compareResult = numAttribute.compareTo(attribute.get());
                    
                    if((compareResult > 0 && numAttribute.isArrangedInAscendingOrder()) || (compareResult < 0 && !numAttribute.isArrangedInAscendingOrder())) {
                        attribute.setFromTag(templateAttribute.getAsTag());
                    }
                }else attribute.setFromTag(templateAttribute.getAsTag());
            }catch(Exception e){
                Cellular.LOGGER.error("hit an error whilst merging DiseaseBehaviour attributes", e);
            }
        }

        /**
         * This method allows you to add Symptoms into the symptoms map of a DiseaseBehaviour
         * the BehaviourUpdateReason given can vary depending on the previous map content
         * <p>
         * <ul>
         *     <li> if it wasn't in the map before will use {@link BehaviourUpdateReason#ADD} </li>
         *     <li> if it was in the map before will use {@link BehaviourUpdateReason#SET} </li>
         * </ul>
         * @param symptom the Symptom you want to add
         * @param severity the severity that you want to add it at (will just return normally if severity equals 0 or if the symptom is {@code null} and will be clamped down to the config values)
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour addSymptom(Symptom symptom, int severity){
            if(warnNullSymptom(symptom)) return this;
            severity = clampSeverity(severity);
            if(symptoms.containsKey(symptom)){
                setSymptom(symptom, severity); //already there trigger the correct onUpdate hook
            }else if(severity > 0) {
                symptoms.put(symptom, severity);
                symptom.onUpdate(this, severity, BehaviourUpdateReason.ADD);
            }
            return this;
        }
        
        /**
         * This method allows you to increase the severity of a symptom. will call onUpdate with {@code BehaviourUpdateReason.INCREASE}
         * @param symptom the symptom whose severity you want to increase
         * @param severityIncrease the amount you want to increase the severity by by
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour increaseSymptomSeverity(Symptom symptom, int severityIncrease){
            if(!symptoms.containsKey(symptom) || severityIncrease < 1) return this;

            int newSeverity = clampSeverity(symptoms.get(symptom)+severityIncrease);
            symptoms.put(symptom, newSeverity);
            symptom.onUpdate(this, newSeverity, BehaviourUpdateReason.INCREASE);
            return this;
        }

        /**
         * This methods allows you to decrease the severity of a symptom.
         * the BehaviourUpdateReason the onUpdate method get's called with changes depending on the decrease:
         * <p>
         * <ul>
         *      <li> if the decrease was less than the current severity will use {@code BehaviourUpdateReason.DECREASE}</li>
         *      <li> if the decrease was more or equal to the current severity will use {@code BehaviourUpdateReason.REMOVE} and removes it</li>
         * </ul>
         * @param symptom the symptom whose severity you want to decrease
         * @param severityDecrease the amount you want to decrease it by
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour decreaseSymptomSeverity(Symptom symptom, int severityDecrease){
            if(!symptoms.containsKey(symptom) || severityDecrease < 1) return this;

            int newSeverity = symptoms.get(symptom)-severityDecrease;
            if(newSeverity > 0) symptoms.put(symptom,newSeverity);
            else this.removeSymptom(symptom);
            symptom.onUpdate(this, newSeverity, BehaviourUpdateReason.DECREASE);
            return this;
        }

        /**
         * This method allows you to remove a symptom from the symptoms map (if not on the map just returns normally)
         * @param symptom the symptom you want to remove
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining) 
         */
        public DiseaseBehaviour removeSymptom(Symptom symptom){
            if(symptoms.containsKey(symptom)) {
                symptom.onUpdate(this, symptoms.get(symptom), BehaviourUpdateReason.REMOVE);
                symptoms.remove(symptom);
            }
            return this;
        }

        /**
         * This method allows you to set the severity of a given symptom. The BehaviourUpdateReason value given to the onUpdate method changes depending on the map's previous state
         * <p>
         * <ul>
         *     <li> if the symptom is on the map and the int passed in for severity is bigger than 0 will use {@code BehaviourUpdateReason.SET} </li>
         *     <li> if the symptom is on the map but the int passed in for severity is less or equal than 0 will use {@code BehaviourUpdateReason.REMOVE} and removes the symptom </li>
         *     <li> if the symptom wasn't on the map and the severity is bigger than 0 will use {@code BehaviourUpdateReason.ADD} and adds it to the map </li>
         * </ul>
         * @param symptom the symptom whose severity you want to set
         * @param severity the severity you want the symptom to be set to
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining) 
         */
        public DiseaseBehaviour setSymptom(Symptom symptom, int severity){
            if(warnNullSymptom(symptom)) return this;

            severity = clampSeverity(severity);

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

        /**
         * This method lets you quickly check if a symptom is contained within a DiseaseBehaviour
         * @param symptom the symptom you want to check for
         * @return true if the symptom is contained in this DiseaseBehaviour
         */
        public boolean containsSymptom(Symptom symptom){
            return symptoms.containsKey(symptom);
        }

        /**
         * This method lets you quickly get the severity of symptom
         * @param symptom the symptom whose severity you want to get
         * @return the severity of the symptom or 0 if it isn't in the map
         */
        public int getSymptomSeverity(Symptom symptom){
            return symptoms.containsKey(symptom) ? symptoms.get(symptom) : 0; //if it contains the symptom return the severity otherwise return 0
        }

        /**
         * This method tells you if this DiseaseBehaviour can spread via a certain spread type
         * @param spreadType the spread type you want to check for
         * @return {@code true} if this behaviour can spread via the given type
         */
        public boolean canSpreadBy(SymptomSpreadType spreadType){
            for(Symptom symptom : symptoms.keySet()){
                if(symptom.getSpreadType().equals(spreadType)) return true;
            }
            return false;
        }

        /**
         * This method allows you to compute a action for every {@link com.cellular.cellular.disease.Symptom Symptom} on this behaviour that can spread via a certain spread type
         * @param spreadType the spread type you want to check for
         * @param action this is a {@link java.util.function.Consumer Consumer} which is given a {@link java.util.Map Map} consisting of every Symptom on this behaviour that spreads via the given spread type and its severity
         */
        public void computeForSpreadersOf(SymptomSpreadType spreadType, Consumer<Map<Symptom, Integer>> action){
            Map<Symptom, Integer> detectedSymptoms = new HashMap<>();
            for(Symptom symptom : symptoms.keySet()){
                if(symptom.getSpreadType().equals(spreadType)) detectedSymptoms.put(symptom, symptoms.get(symptom));
            }
            if(!detectedSymptoms.isEmpty()) action.accept(detectedSymptoms);
        }

        /**
         * This method allows you to add DiseaseEffects into the effects map of a DiseaseBehaviour
         * the BehaviourUpdateReason given can vary depending on the previous map content
         * <p>
         * <ul>
         *     <li> if it wasn't in the map before will use {@link BehaviourUpdateReason#ADD} </li>
         *     <li> if it was in the map before will use {@link BehaviourUpdateReason#SET} </li>
         * </ul>
         * @param effect the DiseaseEffect you want to add
         * @param severity the severity that you want to add it at (will just return normally if severity equals 0 or if the effect is {@code null} and will be clamped down to the config values)
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour addEffect(DiseaseEffect effect, int severity){
            if(warnNullEffect(effect)) return this;
            severity = clampSeverity(severity);
            if(effects.containsKey(effect)) {
                setEffect(effect, severity); //already there trigger the correct onUpdate hook
            }else if(severity > 0){
                effects.put(effect, severity);
                effect.onUpdate(this, severity, BehaviourUpdateReason.ADD);
            }
            return this;
        }

        /**
         * This method allows you to increase the severity of a effect. will call onUpdate with {@code BehaviourUpdateReason.INCREASE}
         * @param effect the effect whose severity you want to increase
         * @param severityIncrease the amount you want to increase the severity by by
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour increaseEffectSeverity(DiseaseEffect effect, int severityIncrease){
            if(!effects.containsKey(effect)) return this;

            int newSeverity = clampSeverity(effects.get(effect)+severityIncrease);
            effects.put(effect, newSeverity);
            effect.onUpdate(this, newSeverity, BehaviourUpdateReason.INCREASE);
            return this;
        }

        /**
         * This methods allows you to decrease the severity of a effect.
         * the BehaviourUpdateReason the onUpdate method get's called with changes depending on the decrease:
         * <p>
         * <ul>
         *      <li> if the decrease was less than the current severity will use {@code BehaviourUpdateReason.DECREASE}</li>
         *      <li> if the decrease was more or equal to the current severity will use {@code BehaviourUpdateReason.REMOVE} and removes it</li>
         * </ul>
         * @param effect the effect whose severity you want to decrease
         * @param severityDecrease the amount you want to decrease it by
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour decreaseEffectSeverity(DiseaseEffect effect, int severityDecrease){
            if(!effects.containsKey(effect)) return this;

            int newSeverity = effects.get(effect)-severityDecrease;
            if(newSeverity > 0) effects.put(effect, newSeverity);
            else removeEffect(effect);
            effect.onUpdate(this, newSeverity, BehaviourUpdateReason.DECREASE);
            return this;
        }

        /**
         * This method allows you to remove a effect from the effects map (if not on the map just returns normally)
         * @param effect the effect you want to remove
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining) 
         */
        public DiseaseBehaviour removeEffect(DiseaseEffect effect){
            if(effects.containsKey(effect)) {
                effect.onUpdate(this, effects.get(effect), BehaviourUpdateReason.REMOVE);
                effects.remove(effect);
            }
            return this;
        }

        /**
         * This method allows you to set the severity of a given effect. The BehaviourUpdateReason value given to the onUpdate method changes depending on the map's previous state
         * <p>
         * <ul>
         *     <li> if the effect is on the map and the int passed in for severity is bigger than 0 will use {@code BehaviourUpdateReason.SET} </li>
         *     <li> if the effect is on the map but the int passed in for severity is less or equal than 0 will use {@code BehaviourUpdateReason.REMOVE} and removes the effect </li>
         *     <li> if the effect wasn't on the map and the severity is bigger than 0 will use {@code BehaviourUpdateReason.ADD} and adds it to the map </li>
         * </ul>
         * @param effect the effect whose severity you want to set
         * @param severity the severity you want the effect to be set to
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour setEffect(DiseaseEffect effect, int severity){
            if(warnNullEffect(effect)) return this;

            severity = clampSeverity(severity);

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

        /**
         * This method lets you quickly check if a effect is contained within a DiseaseBehaviour
         * @param effect the effect you want to check for
         * @return true if the effect is contained in this DiseaseBehaviour
         */
        public boolean containsEffect(DiseaseEffect effect){
            return effects.containsKey(effect);
        }

        /**
         * This method lets you quickly get the severity of effect
         * @param effect the effect whose severity you want to get
         * @return the severity of the effect or 0 if it isn't in the map
         */
        public int getEffectSeverity(DiseaseEffect effect){
            return effects.containsKey(effect) ? effects.get(effect) : 0; //if it contains the effect return the severity otherwise return 0
        }

        /**
         * This method allows you to get a copy of the symptoms, severity map
         * @return a copy of the original symptoms, severity map (immutable)
         * 
         * @see com.cellular.cellular.disease.Symptom Symptom
         */
        public Map<Symptom,Integer> getSymptoms(){
            return Map.copyOf(symptoms);
        }

        /**
         * This method allows you to get a copy of the effect, severity map
         * @return a copy of the original effect, severity map (immutable)
         * 
         * @see com.cellular.cellular.disease.DiseaseEffect DiseaseEffect
         */
        public Map<DiseaseEffect,Integer> getEffects(){
            return Map.copyOf(effects);
        }

        /**
         * This method allows you to get the severity of an arbitrary {@link com.cellular.cellular.disease.DiseaseBehaviourComponent DiseaseBehaviourComponent}
         * @param component the DiseaseBehaviourComponent you want to get the severity of 
         * @return the severity of the component or 0 if it isn't in either the Symptoms or Effects map (and also if it's not an effect nor symptom)
         */
        public int getBehaviourComponentSeverity(DiseaseBehaviourComponent component){
            if(component instanceof Symptom symptom){
                return getSymptomSeverity(symptom);
            }else if(component instanceof DiseaseEffect effect){
                return getEffectSeverity(effect);
            }
            return 0;
        }

        /**
         * This method can retrieve a single attribute of this Behaviour
         * @param name the name under which the attribute exists
         * @return the attribute under the given name or {@code null} if there is no attribute registered under that name
         * 
         * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
         * @see com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent (to register attributes)
         */
        @Nullable
        public BehaviourAttribute<?> getAttribute(String name){
            if(!attributes.containsKey(name)) return null;
            return attributes.get(name);
        }

        /**
         * This method can retrieve a single attribute of this Behaviour
         * @param name the name under which the attribute exists
         * @return the attribute under the given name;
         * @throws NullPointerException if the attribute does not exists in the Behaviour (this is probably because it isn't registered)
         * 
         * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
         * @see com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent (to register attributes)
         */
        public BehaviourAttribute<?> getAttributeOrThrow(String name){
            BehaviourAttribute<?> attribute = getAttribute(name);
            if(attribute == null) throw new IllegalStateException("Can not retrieve attribute '"+name+"' as it is not registered");
            return attribute;
        }

        /**
         * This method can retrieve a single attribute of this Behaviour
         * @param name the name under which the attribute exists
         * @return an optional of the attribute under the given name or {@link Optional#empty()} if there is no attribute registered under that name
         * 
         * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
         * @see com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent (to register attributes)
         */
        public Optional<BehaviourAttribute<?>> getOptionalAttribute(String name){
            BehaviourAttribute<?> attribute = getAttribute(name);
            return attribute == null ? Optional.empty() : Optional.of(attribute);
        }

        /**
         * This method returns a copy of this behaviors attributes
         * @return a map where each attribute is stored under it's name
         * 
         * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
         */
        public Map<String,BehaviourAttribute<?>> getAttributes(){
            return Map.copyOf(attributes);
        }

        /**
         * This method lets you see if a DiseaseBehaviour is empty. You will probably not get a true return value as the reference will be removed from the diseaseTracker ASAP if it is true
         * @return {@code true} if both the symptoms map and effects map is empty
         */
        public boolean isEmpty(){
            return symptoms.isEmpty() && effects.isEmpty();
        }

        /**
         * This method resets the DiseaseBehaviour to its "ground state"
         * @return this DiseaseBehaviour object so it can be used like a builder (method chaining)
         */
        public DiseaseBehaviour clear(){
            symptoms.clear();
            effects.clear();
            RESET_ATTRIBUTES_TASK.run();
            return this;
        }

        /**
         * Clears specific parts of this behaviour.
         *
         * <p>The following tasks are available:
         * <ul>
         *     <li>{@link ClearTasks#SYMPTOMS} - clears the symptoms map</li>
         *     <li>{@link ClearTasks#EFFECTS} - clears the effects map</li>
         *     <li>{@link ClearTasks#ATTRIBUTES} - resets all attributes to their ground state (defined by attribute)</li>
         * </ul>
         *
         * <p>Each provided task will be executed. Unknown tasks are ignored.
         *
         * @param tasks the tasks describing what should be cleared
         * @return this DiseaseBehaviour instance for chaining
         */
        public DiseaseBehaviour clear(ClearTasks... tasks){
            for(ClearTasks task : tasks){
                clearTasks.getOrDefault(task, EMPTY_TASK).run();
            }
            return this;
        }

        //SAVING STUFF
        /**
         * This method allows you to serialize this DiseaseBehaviour object onto a Compound tag
         * @param tag the tag you want to save onto
         * @return the tag containing the data of this DiseaseBehaviour object
         * 
         * @see net.minecraft.nbt.CompoundTag CompoundTag
         */
        public CompoundTag save(CompoundTag tag){

            tag.put(SYMPTOMS_TAG_NAME, getSymptomsMapAsTag());
            tag.put(EFFECTS_TAG_NAME, getEffectsMapAsTag());
            tag.put(ATTRIBUTES_TAG_NAME, getAttributesMapAsTag());

            return tag;
        }

        /**
         * This method allows you to deserialize from a CompoundTag
         * @param tag the tag you want to read from
         * @return the DiseaseBEhaviour object which was previously serialized on the tag
         * 
         * @see net.minecraft.nbt.CompoundTag CompoundTag
         */
        public static DiseaseBehaviour fromTag(CompoundTag tag){
            if(!Helpers.TagContains(tag, REQUIRED_BEHAVIOUR_TAGS)) return DiseaseBehaviour.of();
            
            Map<String,Tag> attributes = new HashMap<>();
            if(tag.contains(ATTRIBUTES_TAG_NAME)){
                CompoundTag attributesTag = tag.getCompound(ATTRIBUTES_TAG_NAME);
                //event must be done since deserialization happens during loading or game time
                for(String name : BehaviourAttributeEvent.getPresetOrThrow().keySet()){
                    if(attributesTag.contains(name)) attributes.put(name, attributesTag.get(name));
                }
            }
            
            Map<Symptom,Integer> symptoms = new HashMap<>();
            Map<DiseaseEffect,Integer> effects = new HashMap<>();

            IForgeRegistry<Symptom> symptomRegistry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow();
            IForgeRegistry<DiseaseEffect> diseaseEffectRegistry = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow();

            //Cellular.LOGGER.info("symptomRegistry {}",(symptomRegistry == null ? "null" : symptomRegistry));
            //MapTag symptomsTag = MapTag.load("Symptoms", tag, Tag.TAG_STRING, Tag.TAG_INT);
            //MapTag effectsTag = MapTag.load("Effects", tag, Tag.TAG_STRING, Tag.TAG_INT);

            CompoundTag symptomsTag = tag.getCompound(SYMPTOMS_TAG_NAME);
            CompoundTag effectsTag = tag.getCompound(EFFECTS_TAG_NAME);
            
            symptomsTag.getAllKeys().forEach(symptomString->{
                ResourceLocation symptomID = ResourceLocation.tryParse(symptomString);
                if(symptomID == null) return;
                Symptom symptom = symptomRegistry.getValue(symptomID);
                if(symptom == null) return;

                Tag severityTag = symptomsTag.get(symptomString);
                if(!(severityTag instanceof NumericTag numTag)) return;
                int severity = numTag.getAsInt();

                symptoms.put(symptom, severity);
            });

            effectsTag.getAllKeys().forEach(effectString->{
                ResourceLocation effectID = ResourceLocation.tryParse(effectString);
                if(effectID == null) return;
                DiseaseEffect effect = diseaseEffectRegistry.getValue(effectID);
                if(effect == null) return;

                Tag severityTag = effectsTag.get(effectString);
                if(!(severityTag instanceof NumericTag numTag)) return;
                int severity = numTag.getAsInt();

                effects.put(effect, severity);
            });

            return new DiseaseBehaviour(symptoms, effects, attributes);
        }

        /**
         * This method returns the symptoms map as a MapTag
         * @return the MapTag replica of the symptoms map
         * 
         * @see com.cellular.cellular.helpers.MapTag MapTag
         */
        public CompoundTag getSymptomsMapAsTag(){
            CompoundTag tag = new CompoundTag();
            IForgeRegistry<Symptom> symptomsRegistry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow();

            symptoms.forEach((symptom,severity)->{
                ResourceLocation id = symptomsRegistry.getKey(symptom);
                if(id == null) return;

                tag.put(id.toString(), IntTag.valueOf(severity));
            });

            return tag;
        }

        /**
         * This method returns the effects map as a MapTag
         * @return the MapTag replica of the effects map
         * 
         * @see com.cellular.cellular.helpers.MapTag MapTag
         */
        public CompoundTag getEffectsMapAsTag(){
            CompoundTag tag = new CompoundTag();
            IForgeRegistry<DiseaseEffect> effectsRegistry = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow();

            effects.forEach((effect,severity)->{
                ResourceLocation id = effectsRegistry.getKey(effect);
                if(id == null) return;

                tag.put(id.toString(), IntTag.valueOf(severity));
            });

            return tag;
        }

        /**
         * This method returns all attributes written to a compoundTag
         * @return a CompoundTag containing every attribute value under the attribute's name
         */
        public CompoundTag getAttributesMapAsTag(){
            CompoundTag tag = new CompoundTag();

            attributes.forEach((name,attribute)->tag.put(name, attribute.getAsTag()));

            return tag;
        }

        //OVERRIDDEN DEFAULT OBJECT METHODS
        
        /**
         * This equals method only checks if the symptoms and effects key sets are equal on both objects
         * 
         * @see java.util.Set#equals(Object) 
         */
        @Override
        public boolean equals(Object obj) {
            if(this == obj) return true;
            if(!(obj instanceof DiseaseBehaviour behaviour)) return false;
            return symptoms.keySet().equals(behaviour.symptoms.keySet()) && effects.keySet().equals(behaviour.effects.keySet());
        }

        /**
         * This equals method checks if the symptoms and effects maps are equal on both objects
         * @param obj the reference object with which to compare.
         * 
         * @see java.util.Map#equals(Object) 
         */
        public boolean strictEquals(Object obj){
            if(!equals(obj)) return false;
            DiseaseBehaviour behaviour = (DiseaseBehaviour)obj;
            return symptoms.equals(behaviour.symptoms) && effects.equals(behaviour.effects);
        }

        /**
         * This equals method only checks if the symptoms and effects key sets as well as the attribute values are equal on both objects
         * @param obj the reference object with which to compare.
         * 
         * @see java.util.Set#equals(Object) 
         */
        public boolean attributeEquals(Object obj){
            if(!equals(obj)) return false;
            return innerAttributesEqual((DiseaseBehaviour)obj);
        }

        /**
         * This equals method checks if the symptoms and effects maps as well as the attribute values are equal on both objects
         * @param obj the reference object with which to compare.
         * 
         * @see java.util.Map#equals(Object) 
         */
        public boolean strictAttributeEquals(Object obj){
            if(!strictEquals(obj)) return false;
            return innerAttributesEqual((DiseaseBehaviour)obj);
        }

        /** @hidden */
        @Override
        public int hashCode() {
            return Objects.hash(symptoms, effects);
        }

        //TICKING
        /** @hidden */
        public void tick(Level level, DiseaseContext ctx, RandomSource random){
            for(DiseaseEffect effect : effects.keySet()){
                if(effect.getTickingBehaviour().equals(EffectBehaviour.PASSIVE)) continue;
                int severity = effects.getOrDefault(effect,0);
                effect.apply(level, ctx, severity);
            }
        }

        /** @hidden */
        public void passiveEffectTick(Level level, DiseaseContext ctx, RandomSource random, Disease disease){
            for(DiseaseEffect effect : effects.keySet()){
                if(effect.getTickingBehaviour().equals(EffectBehaviour.ACTIVE)) continue;
                int severity = effects.get(effect);
                int min = effect.minRand();
                int max = effect.maxRand();
                int rand = min >= max ? min : random.nextInt(min, max);
                if(effect.canApply(level, ctx, severity, rand)){
                    effect.apply(level, ctx, severity);
                    DiseaseEventController.fire(new PassiveEffectTickEvent(level.getGameTime(), disease, level, effect, severity, ctx));
                }
            }
        }

        /** @hidden */
        public void spreadTick(Level level, DiseaseContext ctx, RandomSource random, Disease disease){
            LivingEntity infected = ctx.entity();
            
            float randomNum = random.nextFloat();
            FloatAttribute spreadModifier = (FloatAttribute)getAttributeOrThrow("spread_chance_modifier");
            if(randomNum >= spreadModifier.get()) return; //skips spreading entirely  if it fails this random check (makes spreading more random)
            
            for(Symptom symptom : symptoms.keySet()){
                int min = symptom.minRand();
                int max = symptom.maxRand();
                int rand = min >= max ? min : random.nextInt(min, max);

                int severity = symptoms.getOrDefault(symptom, 0);
                
                SymptomSpreadType spreadType = symptom.getSpreadType();

                double blockingStrength = symptom.getStrengthFactor(disease, infected, severity);
                if(spreadType.isProtected(level, infected, blockingStrength, symptom, severity, ctx)) { //can't spread since the infected is protected against the symptom they have
                    if(Config.LOG_SPREADING.get()) Cellular.LOGGER.info("overruled spreading from {}, they are wearing protection gainst spreading from {}",Helpers.formatEntityString(infected),symptom.getSpreadTypeID().toString());
                    continue;
                }

                if(spreadType.canApply(level, symptom, severity, rand, ctx)){
                    symptom.onSpread(level, ctx, severity);

                    List<LivingEntity> originalTargets = spreadType.getPossibleTargets(level, symptom, severity, ctx);
                    if(originalTargets.isEmpty()) continue;

                    List<LivingEntity> targets = originalTargets.stream().filter(target->{
                        if(target == null) return false;
                        if(!target.isAlive()) return false;

                        double strengthFactor = symptom.getStrengthFactor(disease, target, severity);
                        if(strengthFactor < 0) return true; //negative value means can not be blocked
                        
                        boolean notProtected = !spreadType.isProtected(level, target, strengthFactor, symptom, severity, ctx);
                        if(Config.LOG_SPREADING.get() && notProtected) Cellular.LOGGER.info("cannot spread from {} to {} they are protected against spreading from {}",Helpers.formatEntityString(infected),Helpers.formatEntityString(target),symptom.getSpreadTypeID().toString()); 
                        
                        return notProtected;
                    }).toList();
                    if(targets.isEmpty()) continue;
                    
                    spreadType.spread(level, symptom, severity, rand, ctx.copy(), disease.softCopy(), targets);
                }
            }
        }

        /** @hidden */
        public void mutationTick(Level level, RandomSource random, long specialTicksPassed, Disease disease){
            float randomNum = random.nextFloat();
            FloatAttribute mutationModifier = (FloatAttribute)getAttributeOrThrow("mutation_chance_modifier"); //default value 0.5f
            if(randomNum >= mutationModifier.get()) return; //skips mutation entirely if it fails this random check (makes mutation more random)
            for(DiseaseEffect effect : new HashSet<>(effects.keySet())){
                int min = effect.minRand();
                int max = effect.maxRand();
                int rand = min >= max ? min : random.nextInt(min, max);
                int severity = effects.getOrDefault(effect, 0);
                long age = disease.getAge();
                if(!(rand <= effect.mutationChance(severity, specialTicksPassed, age))) continue;
                effect.mutate(level, disease, severity, specialTicksPassed, age);
            }
        }

        //Should only be triggered by Attributes
        /**@hidden */
        public void triggerAttributeChangeEvent(String name, BehaviourAttribute<?> attribute){
            if(!acceptAttributeChangedEvent) return; //bridge event (used for cases such as merging behaviour)
            symptoms.forEach((symptom,severity)->symptom.onAttributeChange(this, severity, name, attribute));
            effects.forEach((effect,severity)->effect.onAttributeChange(this, severity, name, attribute));
        }
    }
}