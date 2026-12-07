package com.cellular.cellular;

import com.cellular.cellular.disease.DiseaseBehaviourComponent;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.DiseaseUtils.MutationActionResult;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;
import com.cellular.cellular.disease.attributes.FloatAttribute;
import com.cellular.cellular.disease.attributes.IntegerAttribute;
import com.cellular.cellular.events.disease.MutationEvent;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;

import net.minecraft.data.models.blockstates.PropertyDispatch.TriFunction;
import net.minecraft.util.RandomSource;

public class AllMutationRegistration {
    
    public static void bootStrap(){
        DiseaseUtils.registerMutationAction("mutate_symptom_weight", (random, disease)->{
            DiseaseBehaviour behaviour = disease.getBehaviour();
            boolean addOrRemove = random.nextBoolean();
            int severityChange = DiseaseUtils.getSeverityChange(random,behaviour);
            Symptom symptom = null;
            ImmutableList<DiseaseBehaviourComponent> lockedComponents = DiseaseUtils.MUTATION_LOCKED_DISEASE_COMPONENTS.orElse(ImmutableList.of());
            Cellular.LOGGER.info("Blocked: {}", lockedComponents);
            if(addOrRemove){ //add
                symptom = DiseaseUtils.getRandomGeneratedSymptom(random, disease.getType(), lockedComponents.toArray(new DiseaseBehaviourComponent[]{}));
                if(symptom == null) return null;
                if(!behaviour.containsSymptom(symptom)){
                    behaviour.addSymptom(symptom, severityChange);
                }else{
                    behaviour.increaseSymptomSeverity(symptom, severityChange);
                }
                if(Config.LOG_MUTATION.get()) Cellular.LOGGER.info("modified/added symptom {} with severity change {}",symptom.getName().getString(),severityChange);
            }else{ //remove
                symptom = DiseaseUtils.getRandomSymptomInBehaviour(behaviour, random);
                if(symptom == null) return null;
                behaviour.decreaseSymptomSeverity(symptom, severityChange);
                if(Config.LOG_MUTATION.get()) Cellular.LOGGER.info("modified/removed symptom {} with severity change {}",symptom.getName().getString(),severityChange);
            }
            return new MutationActionResult(MutationEvent.SYMPTOM_MUTATION, severityChange, symptom, null);
        });

        DiseaseUtils.registerMutationAction("mutate_effect_weight", (random, disease)->{
            DiseaseBehaviour behaviour = disease.getBehaviour();
            boolean addOrRemove = random.nextBoolean();
            int severityChange = DiseaseUtils.getSeverityChange(random,behaviour);
            DiseaseEffect effect = null;
            ImmutableList<DiseaseBehaviourComponent> lockedComponents = DiseaseUtils.MUTATION_LOCKED_DISEASE_COMPONENTS.orElse(ImmutableList.of());
            Cellular.LOGGER.info("Blocked: {}", lockedComponents);
            if(addOrRemove){ //add
                effect = DiseaseUtils.getRandomGeneratedEffect(random, disease.getType(), lockedComponents.toArray(new DiseaseBehaviourComponent[]{}));
                if(effect == null) return null;
                if(!behaviour.containsEffect(effect)){
                    behaviour.addEffect(effect, severityChange);
                }else{
                    behaviour.increaseEffectSeverity(effect, severityChange);
                }
                if(Config.LOG_MUTATION.get()) Cellular.LOGGER.info("modified/added effect {} with severity change {}",effect.getName().getString(),severityChange);
            }else{ //remove
                effect = DiseaseUtils.getRandomEffectInBehaviour(behaviour, random);
                if(effect == null) return  null;
                behaviour.decreaseEffectSeverity(effect, severityChange);
                if(Config.LOG_MUTATION.get()) Cellular.LOGGER.info("modified/removed effect {} with severity change {}",effect.getName().getString(),severityChange);
            }
            return new MutationActionResult(MutationEvent.EFFECT_MUTATION, severityChange, effect, null);
        });

        DiseaseUtils.registerMutationAction("mutate_attribute_weight", (random, disease)->{
            DiseaseBehaviour behaviour = disease.getBehaviour();
            int totalCount = DiseaseUtils.getMutableAttributesSize();
            int failCount = 0;
            while(failCount<totalCount){
                Pair<String,TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean>> nameAndMutable = DiseaseUtils.getRandomMutableAttribute(random);
                
                String name = nameAndMutable.getFirst();
                if(name == null) return null;

                BehaviourAttribute<?> attribute = behaviour.getAttribute(name);
                if(attribute == null) return null;

                Integer multiplier = DiseaseUtils.getSeverityChange(random, behaviour);
                boolean addOrRemove = random.nextBoolean();
                if(!addOrRemove) multiplier*=-1;

                TriFunction<Integer,RandomSource,BehaviourAttribute<?>,Boolean> action = nameAndMutable.getSecond();
                if(action == null) return null;

                if(Config.LOG_MUTATION.get()) Cellular.LOGGER.info("mutating {} with multiplier {}",attribute.toFormattedString(),multiplier);
                if(action.apply(multiplier, random, attribute)) {
                    return new MutationActionResult(MutationEvent.ATTRIBUTE_MUTATION, multiplier, null, attribute);
                }
                if(Config.LOG_MUTATION.get()) Cellular.LOGGER.info("failed to mutate, continuing...");
                failCount++;
            }
            return null;
        });

        DiseaseUtils.registerMutableAttribute("activity", (multiplier, random, attribute)->{
            IntegerAttribute activity = (IntegerAttribute)attribute;

            int value = Math.max(1,Math.min(activity.get()+multiplier,4));

            activity.set(value);

            return true;
        });

        DiseaseUtils.registerMutableAttribute("mutation_amount", (multiplier, random, attribute)->{
            IntegerAttribute mutationAmount = (IntegerAttribute)attribute;

            int value = Math.max(1, Math.min(mutationAmount.get()+multiplier, 3));

            mutationAmount.set(value);

            return true;
        });

        DiseaseUtils.registerMutableAttribute("mutation_chance_modifier", (multiplier, random, attribute)->{
            FloatAttribute mutationChanceModifier = (FloatAttribute)attribute;

            float value = Math.max(0f,Math.min(mutationChanceModifier.get()+(multiplier*0.1f), 1f));

            mutationChanceModifier.set(value);

            return true;
        });

        DiseaseUtils.registerMutableAttribute("spread_chance_modifier", (multiplier, random, attribute)->{
            FloatAttribute spreadChanceModifier = (FloatAttribute)attribute;

            float value = Math.max(0f,Math.min(spreadChanceModifier.get()+(multiplier*0.25f), 1f));

            spreadChanceModifier.set(value);

            return true;
        });

        DiseaseUtils.registerMutableAttribute("incubation_time_multiplier", (multiplier, random, attribute)->{
            FloatAttribute incubationTimeMultiplier = (FloatAttribute)attribute;

            float value = Math.max(0f, Math.min(incubationTimeMultiplier.get()+(multiplier*0.2f),Config.MAX_RANDOM_INCUBATION_BASE.get()));

            incubationTimeMultiplier.set(value);

            return true;
        });
    }
}
