package com.cellular.cellular.disease.effects;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.ChatFormatting;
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

        boolean showInLog = Config.LOG_EFFECTS.get();
        boolean aOrB = player.getRandom().nextBoolean();

        if(showInLog) Cellular.LOGGER.info("Applied Forgor to {} and attempted to lose a {}",player.getName().getString(),(aOrB ? " Recipe" : "n Advancement"));
        
        if(aOrB){//attempt to forget a Recipe if it can't attempt to forget an Advancement
            if(forgorRecipe(player, showInLog)) return;
            else if(forgorAdvancement(player, showInLog)) return;

        }else{//the same as above reversed
            if(forgorAdvancement(player, showInLog)) return;
            else if(forgorRecipe(player, showInLog)) return;
        }
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        return type.equals(DiseaseTypes.VIRUS.get()) ? 8 : 4;
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.LIGHT_MINDED.getId();
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.forgor").withStyle(ChatFormatting.GRAY);
    }

    private boolean forgorRecipe(ServerPlayer player, boolean showInLog){
        Recipe<?> randomUnlock = Helpers.getRandomRecipe(player);
        if(randomUnlock == null) return false;

        if(showInLog) Cellular.LOGGER.info("Forgor Recipe: {}",randomUnlock.getId().toString());
        player.getRecipeBook().remove(randomUnlock);

        Helpers.sendActionBarTitle(player, Component.literal("You feel like you forgot something"));
        return true;
    }

    private boolean forgorAdvancement(ServerPlayer player, boolean showInLog){
        Advancement randomUnlock = Helpers.getRandomAdvancement(player,false);
        if(randomUnlock == null) return false;

        if(showInLog) Cellular.LOGGER.info("Forgor Advancement: {}({})",randomUnlock.getDisplay().getTitle().getString(),randomUnlock.getId().toString());
        for(String criteria : randomUnlock.getCriteria().keySet()){
            if(criteria == null) continue;
            player.getAdvancements().revoke(randomUnlock, criteria);
        }
        Helpers.sendActionBarTitle(player, Component.literal("You feel like you forgot something"));
        return true;
    }
}
