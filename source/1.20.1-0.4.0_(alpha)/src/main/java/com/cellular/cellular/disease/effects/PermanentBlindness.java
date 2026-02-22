package com.cellular.cellular.disease.effects;

import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class PermanentBlindness extends DiseaseEffect{

    public PermanentBlindness(){
        super(EffectBehaviour.ACTIVE);
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        if(ctx.entity() == null) return;
        LivingEntity entity = ctx.entity();
        entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,40,severity,false,false));
    }

    //! this is the first draft of how mutation might work and it will definitively be changed in the future as disease behaviour gets more attributes
    @Override
    public void mutate(Level level, DiseaseBehaviour behaviour, int severity, long specialTicksPassed, long age) {
        Cellular.LOGGER.info("PermanentBlindness attempted to mutate");
        RandomSource random = level.getRandom();
        boolean addOrRemove = random.nextBoolean(); //pick if it should add or remove severity/DiseaseBehaviourComponent
        boolean symptomOrEffect = random.nextBoolean(); //pick if it should be a symptom or effect
        int severityChange = random.nextBoolean() ? 2 : 1; //randomly pick 1 or 2
        if(addOrRemove && symptomOrEffect){ //add symptom
            Symptom symptom = DiseaseUtils.getRandomSymptom(level.getRandom());
            if(!behaviour.containsSymptom(symptom)){
                behaviour.addSymptom(symptom, severityChange);
            }else{
                behaviour.increaseSymptomSeverity(symptom, severityChange);
            }
            Cellular.LOGGER.info("modified/added symptom {} with severity change {}",symptom.getName().getString(),severityChange);
        }else if(addOrRemove && !symptomOrEffect){ //add Effect
            DiseaseEffect effect = DiseaseUtils.getRandomEffect(level.getRandom());
            if(!behaviour.containsEffect(effect)){
                behaviour.addEffect(effect, severityChange);
            }else{
                behaviour.increaseEffectSeverity(effect, severityChange);
            }
            Cellular.LOGGER.info("modified/added effect {} with severity change {}",effect.getName().getString(),severityChange);
        }else if(!addOrRemove && symptomOrEffect){ //remove symptom
            Symptom symptom = DiseaseUtils.getRandomSymptomInBehaviour(behaviour, level.getRandom());
            if(symptom == null) return;
            behaviour.decreaseSymptomSeverity(symptom, severityChange);
            Cellular.LOGGER.info("modified/removed symptom {} with severity change {}",symptom.getName().getString(),severityChange);
        }else{ //remove effect (also default behaviour)
            DiseaseEffect effect = DiseaseUtils.getRandomEffectInBehaviour(behaviour, level.getRandom());
            if(effect == null) return;
            behaviour.decreaseEffectSeverity(effect, severityChange);
            Cellular.LOGGER.info("modified/removed effect {} with severity change {}",effect.getName().getString(),severityChange);
        }
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.PERMANENT_BLINDNESS.getId();
    }

    @Override
    public Component getName() {
        return Component.literal("Permanent Blindness").withStyle(ChatFormatting.DARK_GRAY);
    }
}