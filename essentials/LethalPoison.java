package com.cellular.cellular.essentials;

import com.cellular.cellular.AllDamageTypes;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class LethalPoison extends MobEffect {

    private Holder<DamageType> damageTypeHolder = null;
    
    public LethalPoison(){
        super(MobEffectCategory.HARMFUL,0x76DB4C);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        entity.addEffect(new MobEffectInstance(MobEffects.POISON,1200,amplifier,false,false,false));
        if(damageTypeHolder == null) damageTypeHolder = entity.level().registryAccess()
        .registryOrThrow(Registries.DAMAGE_TYPE)
        .getHolderOrThrow(AllDamageTypes.LETHAL_POISON);

        entity.hurt(new DamageSource(damageTypeHolder), 1.0F);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        //used the poison code (if it works, don't fix it!)
        int j = 12 >> amplifier;
        if (j > 0) {
            return duration % j == 0;
        } else {
            return true;
        }
    }
}
