package com.cellular.cellular.brewing;


import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class DrunkEffect extends MobEffect {

    //public final Integer triggerDuration;
    
    public DrunkEffect(){
        super(MobEffectCategory.NEUTRAL,0xFECE0B);
    }

    /*public DrunkEffect(int triggerDuration){
        super(MobEffectCategory.NEUTRAL,0xFECE0B);
        this.triggerDuration = triggerDuration;
    }*/

    

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        super.applyEffectTick(entity, amplifier);

        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,600*(1+amplifier),2+amplifier,false,false));
        entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,300*(1+amplifier),1+amplifier,false,false));
        entity.addEffect(new MobEffectInstance(MobEffects.HUNGER,300*(1+amplifier),amplifier,false,false));
        entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION,100*(1+amplifier),amplifier));
        
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration == 1;
    }
}
