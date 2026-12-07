package com.cellular.cellular.essentials;

import java.util.List;

import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class PsychosisMobEffect extends MobEffect {
    
    public PsychosisMobEffect(){
        super(MobEffectCategory.HARMFUL, 0x891818);
    }

    @Override
    public void applyEffectTick(LivingEntity target, int amplifier) {
        Level level = target.level();

        List<Entity> targets = LevelHandler.getEntitiesInRadius(level, target.blockPosition(), 1.0D, target);
        List<LivingEntity> possibleTargets = targets.stream().map(e->{
            if(e instanceof LivingEntity le) return le;
            return null;
        }).filter(e->e!=null).toList();

        for(LivingEntity attackTarget : possibleTargets){
            attackTarget.hurt(level.damageSources().mobAttack(target), 1.0F);
        }

        //has to have this effect otherwise this method wouldn't execute
        if(target.getEffect(this).getDuration() == 1){
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,-1,2));
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        /*int i = 40 >> amplifier;
        if(i > 0) return duration % i == 0;
        else return true;*/
        return true;
    }
}
