package com.cellular.cellular.disease.effects;

import java.util.List;

import com.cellular.cellular.AllMobEffects;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

public class Psychosis extends DiseaseEffect {
    
    public Psychosis(){
        super(EffectBehaviour.PASSIVE);
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {

        LivingEntity entity = ctx.entity();

        entity.addEffect(new MobEffectInstance(AllMobEffects.PSYCHOSIS.get(), 12000, 0, false, false, false));

        if(!(entity instanceof Mob mob)) return;
        double range = 12+severity*3.6;
        List<Entity> targets = LevelHandler.getEntitiesInRadius(level, entity.blockPosition(), range, entity);
        List<LivingEntity> possibleTargets = targets.stream().map(e->{
            if(e instanceof LivingEntity le) return le;
            return null;
        }).filter(e->e!=null).toList();

        if(possibleTargets.size() == 0) return;

        Path path = mob.getNavigation().createPath(Helpers.getRandomInCollection(possibleTargets, level.getRandom()), (int)(range*10));
        mob.getNavigation().moveTo(path, mob.getSpeed());
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        return 2;
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.psychosis").withStyle(s->s.withColor(0x891818));
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.PSYCHOSIS.getId();
    }
}
