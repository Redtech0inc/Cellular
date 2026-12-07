package com.cellular.cellular.fungi.cordyceps_fungus;

import java.util.List;

import com.cellular.cellular.AllDamageTypes;
import com.cellular.cellular.Config;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CordycepsSpores extends MobEffect {

    private Holder<DamageType> damageTypeHolder = null;
    private static final InteractionHand[] overrideHands = {InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND};
    
    public CordycepsSpores(){
        super(MobEffectCategory.HARMFUL, 0xEE8A11);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if(entity.isDeadOrDying()) return;

        entity.addEffect(new MobEffectInstance(MobEffects.HUNGER,110,amplifier,false,false,false));

        if(amplifier < 4) return;

        /* 
        //!WARNING: THIS IS THE DUMBEST CODE EVER MADE BUT IS THE ONLY WAY I CAN GET MY SH*T TO WORK
        MobEffectInstance instance = entity.getEffect(this);
        if(instance == null) return; //HOW?
        int duration = instance.getDuration();
        */

        Level level = entity.level();

        if (damageTypeHolder == null) damageTypeHolder = entity.level().registryAccess()
        .registryOrThrow(Registries.DAMAGE_TYPE)
        .getHolderOrThrow(AllDamageTypes.CORDYCEPS_FUNGUS_DAMAGE);

        entity.hurt(new DamageSource(damageTypeHolder), 1);

        float hp = entity.getHealth();
        //Cellular.LOGGER.info("hp for {} currently {}",Helpers.formatEntityString(entity),hp);

        if(hp <= 0.5){
            Husk zombie = new Husk(EntityType.HUSK,level);
            
            zombie.setPos(entity.position());
            
            zombie.setXRot(entity.getXRot());
            zombie.setYRot(entity.getYRot());
            zombie.setYHeadRot(entity.getYHeadRot());
            zombie.setYBodyRot(entity.yBodyRot);

            zombie.setBaby(entity.isBaby());

            if(Config.CORDYCEPS_ZOMBIES_TAKE_ITEMS.get()){
                List<ItemStack> hands = Helpers.getHandSlots(entity);
                for(int i = 0; i < 2; i++){
                    zombie.setItemInHand(overrideHands[i], hands.get(i));
                    entity.setItemInHand(overrideHands[i], ItemStack.EMPTY);
                }
            }

            level.addFreshEntity(zombie);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
