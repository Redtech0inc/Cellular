package com.cellular.cellular.fungi.levitating_mushroom;

import java.util.List;

import com.cellular.cellular.helpers.EdibleEffectItem;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.gameevent.GameEvent;

public class LevitationMushroom extends EdibleEffectItem {
    
    public LevitationMushroom(Properties args){
        super(
            args,
            0,
            0.0f,
            16,
            UseAnim.EAT,
            GameEvent.EAT,
            List.of(
                ()->new MobEffectInstance(MobEffects.LEVITATION,200,0)
            ),
            null
        );
    }

}
