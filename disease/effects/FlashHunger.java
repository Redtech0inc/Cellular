package com.cellular.cellular.disease.effects;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class FlashHunger extends DiseaseEffect{
    
    public FlashHunger(){
        super(EffectBehaviour.PASSIVE);
    }

    @Override
    public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum) {
        return randNum < severity*5+15; //linear function
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        if(ctx.entity() == null) return;
        LivingEntity entity = ctx.entity();
        entity.addEffect(new MobEffectInstance(MobEffects.HUNGER,100*severity,severity-1,false,true));
        
        if(Config.LOG_EFFECTS.get()) Cellular.LOGGER.info("Applied FlashHunger with severity {} to {}",severity,Helpers.formatEntityString(entity));
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.FLASH_HUNGER.getId();
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        return 15;
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.flash_hunger").withStyle(ChatFormatting.DARK_GREEN);
    }
}
