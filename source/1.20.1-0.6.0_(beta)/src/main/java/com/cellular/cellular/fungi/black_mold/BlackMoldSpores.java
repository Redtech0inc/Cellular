package com.cellular.cellular.fungi.black_mold;

import com.cellular.cellular.AllDamageTypes;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class BlackMoldSpores extends MobEffect {

    private Holder<DamageType> damageTypeHolder = null;
    
    public BlackMoldSpores(){
        super(MobEffectCategory.HARMFUL,0x101010);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if(!DiseaseTracker.isEntityInfectable(entity)) return; //sees if the entity is infectable (has logically biology that can get sick)

        if(damageTypeHolder == null) damageTypeHolder = entity.level().registryAccess()
        .registryOrThrow(Registries.DAMAGE_TYPE)
        .getHolderOrThrow(AllDamageTypes.BLACK_MOLD_DAMAGE);

        entity.hurt(new DamageSource(damageTypeHolder), 0.5f);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        if(amplifier < 9) return false;
        int i = 50 >> (amplifier-8);
        if (i > 0) {
        return duration % i == 0;
        } else {
        return true;
        }
    }
}
