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
import net.minecraft.world.level.Level;

public class ToughSkin extends DiseaseEffect {
    
    public ToughSkin(){
        super(EffectBehaviour.ACTIVE);
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        ctx.entity().addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 1, true, false, false));
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        if(type == DiseaseTypes.VIRUS.get()) return 4;
        return 1;
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.tough_skin").withStyle(s->s.withColor(9520880));
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.TOUGH_SKIN.getId();
    }
}