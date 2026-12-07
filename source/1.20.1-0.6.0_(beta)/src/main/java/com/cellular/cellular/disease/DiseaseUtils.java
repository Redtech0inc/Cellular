package com.cellular.cellular.disease;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;
import com.cellular.cellular.disease.attributes.IntegerAttribute;
import com.cellular.cellular.disease.attributes.NumericAttribute;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.events.disease.DiseaseEventController;
import com.cellular.cellular.events.disease.MutationEvent;
import com.cellular.cellular.helpers.Helpers;

import com.google.common.collect.ImmutableList;

import com.mojang.datafixers.util.Pair;

import net.minecraft.data.models.blockstates.PropertyDispatch.TriFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.registries.IForgeRegistry;

public class DiseaseUtils {

    public static final LazyOptional<ImmutableList<DiseaseBehaviourComponent>> MUTATION_LOCKED_DISEASE_COMPONENTS = LazyOptional.of(()->Config.toDiseaseBehaviourComponents(Config.MUTATION_LOCKED_DISEASE_COMPONENTS.get()));

    public record MutationActionResult(String type, int multiplier, @Nullable DiseaseBehaviourComponent component, @Nullable BehaviourAttribute<?> attribute){};

    private static Map<String,BiFunction<RandomSource,Disease,MutationActionResult>> mutationActions = new HashMap<>();
    private static Map<String,TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean>> mutableAttributes = new HashMap<>();

    public static void registerMutationAction(String weightAttributeName, BiFunction<RandomSource,Disease,MutationActionResult> action){
        if(mutationActions.containsKey(weightAttributeName)) return; //make sure an attribute name can only be registered once
        mutationActions.put(weightAttributeName, action);
    }

    public static void registerMutableAttribute(String mutableAttributeName,TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean> mutationAction){
        if(mutableAttributes.containsKey(mutableAttributeName)) return;
        mutableAttributes.put(mutableAttributeName, mutationAction);
    }

    public static int getMutableAttributesSize(){
        return mutableAttributes.size();
    }
    
    public static Collection<Symptom> getSymptoms(){
        return Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow().getValues();
    }

    public static Symptom getRandomSymptom(RandomSource random){
        return Helpers.getRandomInCollection(getSymptoms(), random); //technically can return null practically not as there will always be the Cellular native symptoms
    }

    @Nullable
    public static Symptom getRandomSymptomInBehaviour(DiseaseBehaviour behaviour, RandomSource random){
        return Helpers.getRandomInCollection(behaviour.getSymptoms().keySet(), random);
    }

    public static Collection<DiseaseEffect> getEffects(){
        return DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow().getValues();
    }

    public static DiseaseEffect getRandomEffect(RandomSource random){
        return Helpers.getRandomInCollection(getEffects(), random); //technically can return null practically not as there will always be the Cellular native effects
    }

    @Nullable
    public static DiseaseEffect getRandomEffectInBehaviour(DiseaseBehaviour behaviour, RandomSource random){
        return Helpers.getRandomInCollection(behaviour.getEffects().keySet(), random);
    }

    public static Pair<String,TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean>> getRandomMutableAttribute(RandomSource random){
        String name = Helpers.getRandomInCollection(mutableAttributes.keySet(), random);
        TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean> action = mutableAttributes.getOrDefault(name, (i,r,a)->false);
        return new Pair<String,TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean>>(name,action);
    }

    public static void mutate(Level level, Disease disease, DiseaseEffect mutator){
        if(Config.LOG_MUTATION.get()) Cellular.LOGGER.info("{} attempted to mutate", mutator.getName().getString());
        RandomSource random = level.getRandom();
        DiseaseBehaviour behaviour = disease.getBehaviour();

        //get total and clean registryMap from invalid entries
        int totalActionWeight = 0;
        Iterator<String> nameItr = mutationActions.keySet().iterator();
        while(nameItr.hasNext()){
            String name = nameItr.next();
            BehaviourAttribute<?> attribute = behaviour.getAttribute(name);
            if(attribute == null){
                Cellular.LOGGER.warn("attribute {} is not in attributes preset, this is due to it probably not being registered",name);
                nameItr.remove();
                continue;
            }
            if(!(attribute instanceof NumericAttribute<?> numAttribute)) {
                Cellular.LOGGER.warn("attribute {} does not implement interface NumericAttribute, it there for can not be used for mutation action rolling",attribute);
                nameItr.remove();
                continue;
            }

            totalActionWeight += numAttribute.getAsInt();
        }

        int rolledWeight = random.nextInt(1, totalActionWeight+1);
        for(String name : mutationActions.keySet()){
            BehaviourAttribute<?> attribute = behaviour.getAttribute(name);

            if(!(attribute instanceof NumericAttribute<?> numAttribute)) continue;

            rolledWeight -= numAttribute.getAsInt();
            if(rolledWeight < 1) {
                MutationActionResult result = mutationActions.getOrDefault(name, (r,b)->{return null;}).apply(random, disease);
                if(result != null) DiseaseEventController.fire(new MutationEvent(level.getGameTime(), disease, mutator, behaviour.getEffectSeverity(mutator), result.type(), result.multiplier(), result.component(), result.attribute()));
                return;
            }
        }
    }

    public static int getSeverityChange(RandomSource random, DiseaseBehaviour behaviour){
        IntegerAttribute mutationAmountAttribute = (IntegerAttribute)behaviour.getAttributeOrThrow("mutation_amount");
        return random.nextInt(1, mutationAmountAttribute.get()+1); //get by how much this behaviour can change from 1 to n (attribute of behaviour)
    }

    public static List<Symptom> getNaturallyGeneratingSymptoms(DiseaseBehaviourComponent... exclude){
        return Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow().getValues()
        .stream().filter(s->{
            if(!s.canNaturallyGenerate()) return false; //quick skip to minimize for loop calls
            for(DiseaseBehaviourComponent component : exclude){
                if(s.equals(component)) return false;
            }
            return true;
        }).toList();
    }

    public static List<Symptom> getNaturallyGeneratingSymptoms(){
        return getNaturallyGeneratingSymptoms(new DiseaseBehaviourComponent[]{});
    }

    @Nullable
    public static Symptom getRandomGeneratedSymptom(RandomSource random, DiseaseType type, DiseaseBehaviourComponent... exclude){
        List<Symptom> symptoms = getNaturallyGeneratingSymptoms(exclude);
        if(symptoms.isEmpty()) return null;

        int totalSymptomWeight = 0;
        for(Symptom symptom : symptoms){
            totalSymptomWeight += symptom.getGenerationWeight(type);
        }

        int randomNum = random.nextInt(totalSymptomWeight+1);
        for(Symptom symptom : symptoms){ //use weighted system
            randomNum -= symptom.getGenerationWeight(type);
            if(randomNum < 1){
                return symptom;
            }
        }

        return symptoms.get(symptoms.size()-1); //can technically only happen with excludes given
    }

    public static List<DiseaseEffect> getNaturallyGeneratingEffects(DiseaseBehaviourComponent... exclude){
        return DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow().getValues()
        .stream().filter(e->{
            if(!e.canNaturallyGenerate()) return false; //quick skip to minimize for loop calls
            for(DiseaseBehaviourComponent component : exclude){
                if(e.equals(component)) return false;
            }
            return true;
        }).toList();
    }

    public static List<DiseaseEffect> getNaturallyGeneratingEffects(){
        return  getNaturallyGeneratingEffects(new DiseaseBehaviourComponent[]{});
    }

    @Nullable
    public static DiseaseEffect getRandomGeneratedEffect(RandomSource random, DiseaseType type, DiseaseBehaviourComponent... exclude){
        List<DiseaseEffect> effects = getNaturallyGeneratingEffects(exclude);
        if(effects.isEmpty()) return null;

        int totalEffectWeight = 0;
        for(DiseaseEffect effect : effects){
            totalEffectWeight += effect.getGenerationWeight(type); 
        }

        int randomNum = random.nextInt(totalEffectWeight+1);
        for(DiseaseEffect effect : effects){ //use weighted system
            randomNum -= effect.getGenerationWeight(type);
            if(randomNum < 1){
                return effect;
            }
        }

        return effects.get(effects.size()-1); //can technically only happen with excludes given
    }

    public static Disease generateDisease(RandomSource random, DiseaseType type, int componentAmount, int maxSeverity){
        return generateDisease(random, type, componentAmount, maxSeverity, new DiseaseBehaviourComponent[]{});
    }

    public static Disease generateDisease(RandomSource random, DiseaseType type, int componentAmount, int maxSeverity, DiseaseBehaviourComponent... exclude){
        int severityBound = maxSeverity+1; //+1 to work with random.nextInt
        Map<Symptom,Integer> symptoms = new HashMap<>();
        Map<DiseaseEffect,Integer> effects = new HashMap<>();
        for(int i=0; i<componentAmount; i++){
            boolean symptomOrEffect = random.nextBoolean();
            if(symptomOrEffect){//symptom
                Symptom symptom = getRandomGeneratedSymptom(random, type, exclude);
                if(symptom == null) continue; //this shouldn't be possible (unless you exclude all symptoms)
                symptoms.put(symptom, random.nextInt(severityBound));
            }else{//effect
                DiseaseEffect effect = getRandomGeneratedEffect(random, type, exclude);
                if(effect == null) continue; //this shouldn't be possible (unless you exclude all effects)
                effects.put(effect, random.nextInt(severityBound));
            }
        }
        DiseaseBehaviour behaviour = DiseaseBehaviour.of(symptoms, effects);
        Disease disease = new Disease(type, behaviour);
        //fiddles with attributes with a 50% percent chance
        for(int i=0; i<componentAmount; i++){
            if(random.nextDouble() < 0.5) continue;
            mutationActions.get("mutate_attribute_weight").apply(random, disease);
            /*Pair<String,TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean>> action = getRandomMutableAttribute(random);
            action.getSecond().apply(1, random, behaviour.getAttribute(action.getFirst()));*/
        }
        return disease;
    }

    public static boolean isEntityProtected(LivingEntity target, Disease disease, @Nullable Vec3 origin){
        if(target == null) return true;
        if(!target.isAlive()) return true;

        if (origin != null){
            if(target.position().distanceToSqr(origin) < 1) return false;
            Vec3 targetPos = target.position();
            Vec3 end = new Vec3(targetPos.x, target.getEyeY(), targetPos.z);

            BlockHitResult result = target.level().clip(new ClipContext(
                origin,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                null
            ));

            if (!result.getType().equals(HitResult.Type.MISS)) return true;
        }

        DiseaseBehaviour behaviour = disease.getBehaviour();

        DiseaseContext ctx = new DiseaseContext(disease.getType(), disease.getAge(), disease.getSpecialTicksPassed(), target, behaviour.getAttributes());

        Map<Symptom, Integer> symptoms = behaviour.getSymptoms();

        for(Symptom symptom : symptoms.keySet()){
            int severity = symptoms.get(symptom);

            double strengthFactor = symptom.getStrengthFactor(disease, target, severity);
            if(strengthFactor < 0) return false;

            if (symptom.getSpreadType().isProtected(
                target.level(),
                target,
                strengthFactor,
                symptom,
                severity,
                ctx
            )) return true;
        }
        return false;
    }

    public static List<LivingEntity> filterProtectedEntities(List<LivingEntity> targets, Disease disease, @Nullable Vec3 origin){
        DiseaseBehaviour behaviour = disease.getBehaviour();

        Map<Symptom, Integer> symptoms = behaviour.getSymptoms();

        List<LivingEntity> output = List.copyOf(targets);

        output = output.stream().filter(target->{
                if(target == null) return false;
                if(!target.isAlive()) return false;

                if (origin != null){
                    if(target.position().distanceToSqr(origin) >= 1){
                        Vec3 targetPos = target.position();
                        Vec3 end = new Vec3(targetPos.x, target.getEyeY(), targetPos.z);

                        BlockHitResult result = target.level().clip(new ClipContext(
                            origin,
                            end,
                            ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.ANY,
                            null
                        ));

                        if (!result.getType().equals(HitResult.Type.MISS)) return false;
                    }
                }
                boolean canPass = false;
                for(Symptom symptom : symptoms.keySet()){
                    int severity = symptoms.get(symptom);

                    DiseaseContext ctx = new DiseaseContext(disease.getType(), disease.getAge(), disease.getSpecialTicksPassed(), target, behaviour.getAttributes());

                    double strengthFactor = symptom.getStrengthFactor(disease, target, severity);
                    if(strengthFactor < 0) return true;

                    canPass = !symptom.getSpreadType().isProtected(
                        target.level(),
                        target,
                        strengthFactor,
                        symptom,
                        severity,
                        ctx
                    );
                    if (canPass) return true;
                }
                return false;
            })
            .toList();

        return output;
    }

    public static Component getDiseaseComponentNameFromID(ResourceLocation id){
        IForgeRegistry<Symptom> symptomRegistry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow();
        if(symptomRegistry.containsKey(id)){
            Symptom symptom = symptomRegistry.getValue(id);
            return symptom.getName();
        }

        IForgeRegistry<DiseaseEffect> effectRegistry = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow();
        if(effectRegistry.containsKey(id)){
            DiseaseEffect effect = effectRegistry.getValue(id);
            return effect.getName();
        }

        return null;
    }
}