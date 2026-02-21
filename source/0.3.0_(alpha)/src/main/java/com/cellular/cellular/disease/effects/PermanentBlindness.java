package com.cellular.cellular.disease.effects;

import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

    @Override
    public void mutate(Level level, DiseaseBehaviour behaviour, int severity, long specialTicksPassed, long age) {
        Cellular.LOGGER.info("PermanentBlindness attempted to mutate");
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.PERMANENT_BLINDNESS.getId();
    }

    @Override
    public Component getName() {
        return Component.literal("Permanent Blindness");
    }
}