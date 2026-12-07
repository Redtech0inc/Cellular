package com.cellular.cellular.disease.effects;

import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class SpeedRegeneration extends DiseaseEffect {
    
    public SpeedRegeneration(){
        super(EffectBehaviour.ACTIVE);
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        LivingEntity infected = ctx.entity();

        if(infected.getHealth() < infected.getMaxHealth())
            infected.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, true, true));
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        if(type == DiseaseTypes.VIRUS.get()) return 4;
        return 1;
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.speed_regeneration").withStyle(s->s.withColor(13458603));
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.SPEED_REGENERATION.getId();
    }
}
