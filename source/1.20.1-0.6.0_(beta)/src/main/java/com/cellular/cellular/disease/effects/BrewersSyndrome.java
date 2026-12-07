package com.cellular.cellular.disease.effects;

import com.cellular.cellular.AllMobEffects;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class BrewersSyndrome extends DiseaseEffect {
    
    public BrewersSyndrome(){
        super(EffectBehaviour.PASSIVE);
    }

    @Override
    public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum) {
        return randNum < 50+5*(severity-1);//min: 25, max(default config):65, max(possible): 95
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        LivingEntity infected = ctx.entity();

        MobEffectInstance drunkEffect = infected.getEffect(AllMobEffects.DRUNK.get());

        if(drunkEffect == null){
            infected.addEffect(new MobEffectInstance(AllMobEffects.DRUNK.get(), 600, 0, true, false, true));
            return;
        }

        infected.addEffect(new MobEffectInstance(
            AllMobEffects.DRUNK.get(), drunkEffect.getDuration()+600, 
            drunkEffect.getAmplifier()+1 > 10 ? 10 : drunkEffect.getAmplifier()+1, 
            true, false, true
        ));
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        if(type == DiseaseTypes.VIRUS.get()) return 0;
        return 10;
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.brewer_syndrome").withStyle(s->s.withColor(0xFECE0B));
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.BREWER_SYNDROME.getId();
    }
}
