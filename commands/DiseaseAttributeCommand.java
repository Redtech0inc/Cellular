package com.cellular.cellular.commands;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.events.BehaviourAttributeEvent;
import com.cellular.cellular.helpers.Helpers;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class DiseaseAttributeCommand {

    private static Set<String> attributeNames;

    public static int command(CommandContext<CommandSourceStack> ctx, boolean useIndex){
        //Entity sourceEntity = ctx.getSource().getEntity();

        Entity target = null;
        try{
            target = EntityArgument.getEntity(ctx, "target");
        }catch(Exception e){
            String message = e.getMessage();
            ctx.getSource().sendFailure(Component.literal(message == null ? "unknown error" : message));
        }
        if(target == null){
            ctx.getSource().sendFailure(Component.literal("unknown target"));
            return 0;
        }

        if(!(target instanceof LivingEntity livingEntity)){
            ctx.getSource().sendFailure(Component.literal("target is not infectable"));
            return 0;
        }

        String name = StringArgumentType.getString(ctx, "attributeName");
        if(!attributeNames.contains(name)) throw new IllegalArgumentException(name+" is not a valid attribute"); //invalid name

        CompoundTag valueCompound = CompoundTagArgument.getCompoundTag(ctx, "valueCompound");

        
        Optional<List<Disease>> optionalDiseaseList = DiseaseTracker.get(ctx.getSource().getServer()).getDiseases(livingEntity);

        if(!optionalDiseaseList.isPresent()){
            ctx.getSource().sendFailure(Component.literal(Helpers.formatEntityString(livingEntity)+" currently is not infected"));
            return 0;
        }

        List<Disease> diseaseList = optionalDiseaseList.get();

        int index = useIndex ? IntegerArgumentType.getInteger(ctx, "index") : 0;

        if(diseaseList.size() == 0){
            ctx.getSource().sendFailure(Component.literal(index+" is out of bounds of entries for "+Helpers.formatEntityString(livingEntity)));
            return 0;
        }

        Disease targetDisease = diseaseList.get(index);

        BehaviourAttribute<?> attribute = targetDisease.getBehaviour().getAttributeOrThrow(name);

        attribute.setFromCompound(valueCompound);

        String entityName = livingEntity.getDisplayName().getString();

        ctx.getSource().sendSystemMessage(
            Component.literal(
                "attribute of "+Helpers.getGrammaticallyCorrectPropertyFormat(entityName)+" disease now: "+attribute.toFormattedString()
            )
        );

        return 1;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(
            Commands.literal("diseaseAttribute")
            .then(Commands.argument("target", EntityArgument.entity())
                .then(Commands.argument("attributeName", StringArgumentType.string())
                    .suggests((ctx, builder)->suggestAttributeNames(ctx, builder))
                    .then(Commands.argument("valueCompound", CompoundTagArgument.compoundTag())
                        .executes((ctx)->command(ctx, false))
                        .then(Commands.argument("index", IntegerArgumentType.integer())
                            .executes(ctx->command(ctx, true))
                        )
                    )
                )
            )
        );
    }

    private static CompletableFuture<Suggestions> suggestAttributeNames(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder){
        if(attributeNames == null) attributeNames = BehaviourAttributeEvent.getPresetOrThrow().keySet(); //by the time you use this command the behaviour attribute preset should already exist
        for(String name : attributeNames){
            builder.suggest(name);
        }
        return builder.buildFuture();
    }
}
