package com.cellular.cellular.disease.effects;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

public class BioMarker extends DiseaseEffect {
    
    public BioMarker(){
        super(EffectBehaviour.ACTIVE);
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        if(ctx.entity() == null) return;
        ctx.entity().addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,300,0,false,false,true));
        ctx.entity().addEffect(new MobEffectInstance(MobEffects.GLOWING,300,0,false,false,true));
    }

    @Override
    public double mutationChance(int severity, long specialTicksPassed, long age) {
        return 5*severity+Math.min(specialTicksPassed, 10); //can at max reach 60% with default settings stops at 35%
    }

    @Override
    public void mutate(Level level, Disease disease, int severity, long specialTicksPassed, long age) {
        DiseaseUtils.mutate(level, disease, this);
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        return type.equals(DiseaseTypes.BACTERIA.get()) ? 15 : super.getGenerationWeight(type);
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.BIO_MARKER.getId();
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.bio_marker").withStyle(ChatFormatting.WHITE);
    }
}
