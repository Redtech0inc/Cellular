package com.cellular.cellular.disease.effects;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.advancements.Advancement;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

public class Forgor extends DiseaseEffect {
    
    public Forgor(){
        super(EffectBehaviour.PASSIVE);
    }

    @Override
    public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum) {
        /*chance of forgetting a recipe or advancement for each severity:
        1->5%
        2->10%
        3->15%
        4->20%
        5->25%
        6->30%
        7->35%
        8->40%
        9->45%
        10->50%
        (why did i make this table this is linear math meaning very simple ?? well it's here now so idc)*/
        return randNum < 5*severity;
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        if(ctx.entity() == null) return;
        LivingEntity entity = ctx.entity();

        if(!(entity instanceof ServerPlayer player)) return;
        boolean aOrB = player.getRandom().nextBoolean();
        Cellular.LOGGER.info("Applied Forgor to {} and attempted to lose a{}",player.getName().getString(),(aOrB ? " Recipe" : "n Advancement"));
        if(aOrB){//attempt to forget a Recipe if it can't attempt to forget an Advancement
            if(forgorRecipe(player)) return;
            else if(forgorAdvancement(player)) return;
        }else{//the same as above reversed
            if(forgorAdvancement(player)) return;
            else if(forgorRecipe(player)) return;
        }
    }

    @Override
    public void mutate(Level level, DiseaseBehaviour behaviour, int severity, long specialTicksPassed, long age) {
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.LIGHT_MINDED.getId();
    }

    @Override
    public Component getName() {
        return Component.literal("Light Minded");
    }

    private boolean forgorRecipe(ServerPlayer player){
        Recipe<?> randomUnlock = Helpers.getRandomRecipe(player);
        if(randomUnlock == null) return false;

        Cellular.LOGGER.info("Forgor Recipe: {}",randomUnlock.getId().toString());
        player.getRecipeBook().remove(randomUnlock);

        Helpers.sendActionBarTitle(player, Component.literal("You feel like you forgot something"));
        return true;
    }

    private boolean forgorAdvancement(ServerPlayer player){
        Advancement randomUnlock = Helpers.getRandomAdvancement(player,false);
        if(randomUnlock == null) return false;

        Cellular.LOGGER.info("Forgor Advancement: {}({})",randomUnlock.getDisplay().getTitle().getString(),randomUnlock.getId().toString());
        for(String criteria : randomUnlock.getCriteria().keySet()){
            if(criteria == null) continue;
            player.getAdvancements().revoke(randomUnlock, criteria);
        }
        Helpers.sendActionBarTitle(player, Component.literal("You feel like you forgot something"));
        return true;
    }
}
