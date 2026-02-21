package com.cellular.cellular.commands;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.helpers.Helpers;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.server.command.EnumArgument;

public class DiseaseTrackerCommand {

    public static enum Mode{
        CURE,
        GET,
        CLEAN,
        COUNT
    }

    public static int command(CommandContext<CommandSourceStack> ctx,@Nullable Entity entity){
        Mode mode = ctx.getArgument("mode", Mode.class);
        
        LivingEntity livingEntity = null;
        if(entity instanceof LivingEntity) livingEntity = (LivingEntity)entity;

        switch (mode) {
            case CURE->{
                return clearCommand(ctx, livingEntity);
            }

            case GET->{
                return getCommand(ctx, livingEntity);
            }

            case CLEAN->{
                cleanCommand(ctx);
            }

            case  COUNT->{
                countCommand(ctx);
            }
        }

        return 0;
    }
    
    public static int clearCommand(CommandContext<CommandSourceStack> ctx, @Nullable LivingEntity entity){
        if(entity != null){
            DiseaseTracker.get(ctx.getSource().getServer()).cure(entity);
            if(ctx.getSource().getEntity() == null) return 1;
            ctx.getSource().getEntity().sendSystemMessage(Component.literal("Cured "+Helpers.formatEntityString(entity)).withStyle(ChatFormatting.GREEN));
        }else{
            DiseaseTracker.get(ctx.getSource().getServer()).cureAll();
            if(ctx.getSource().getEntity() == null) return 1;
            ctx.getSource().getEntity().sendSystemMessage(Component.literal("Cured All Entities!").withStyle(ChatFormatting.GREEN));
        }
        return 1;
    }

    public static int getCommand(CommandContext<CommandSourceStack> ctx, @Nullable LivingEntity entity){
        if(ctx.getSource().getEntity() == null) return 0; //fail, as i can't show a command block a message which is the only purpose of this command
        Map<UUID,Set<Disease>> trackerData = DiseaseTracker.get(ctx.getSource().getServer()).getData();
        String trackerDataString;
        if(entity != null){
            UUID uuid = entity.getUUID();
            trackerDataString =uuid+"=[\n";
            Set<Disease> diseases =  new HashSet<>(trackerData.get(uuid));
            for(Disease disease : diseases){
                trackerDataString+="  "+disease.toJsonStyleString()+",\n";
            }
            trackerDataString += "]";

            if(ctx.getSource().getEntity() == null) return 1;
            ctx.getSource().getEntity().sendSystemMessage(
                Component.literal("DiseaseTracker for "+Helpers.formatEntityString(entity)+":\n"+trackerDataString)
            );
        }else{
            trackerDataString="{\n";
            for(UUID uuid : trackerData.keySet()){
                trackerDataString+="  "+uuid+"=[\n";
                Set<Disease> diseases =  new HashSet<>(trackerData.get(uuid));
                for(Disease disease : diseases){
                    trackerDataString+="    "+disease.toJsonStyleString()+",\n";
                }
                trackerDataString+="  ],\n";
            }
            trackerDataString+="}";

            if(ctx.getSource().getEntity() == null) return 1;
            ctx.getSource().getEntity().sendSystemMessage(
                Component.literal("DiseaseTracker Currently:\n"+trackerDataString)
            );
        }
        return 1;
    }

    public static int cleanCommand(CommandContext<CommandSourceStack> ctx){
        
        if(ctx.getSource().getEntity() == null) {
            DiseaseTracker.get(ctx.getSource().getServer()).clean();
        }else{
            DiseaseTracker.get(ctx.getSource().getServer()).clean(); //.cleanAndMessage(ctx.getSource().getEntity());

            ctx.getSource().getEntity().sendSystemMessage(
                Component.literal("Cleaned Entries For All Entities").withStyle(ChatFormatting.AQUA)
            );
        }
        return 1;
    }

    public static int countCommand(CommandContext<CommandSourceStack> ctx){
        if(ctx.getSource().getEntity() == null) return 0;
        DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());
        ctx.getSource().getEntity().sendSystemMessage(Component.literal("There are "+tracker.getUUIDs().size()+" entries in the tracker").withStyle(ChatFormatting.AQUA));
        return 1;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(
            Commands.literal("diseaseTracker")
            .then(Commands.argument("mode", EnumArgument.enumArgument(Mode.class))
                .then(Commands.argument("entity", EntityArgument.entity())
                    .executes(ctx -> {
                        Entity entity = null;
                        try{
                            entity = EntityArgument.getEntity(ctx, "entity");
                        }catch(Exception e){
                            Cellular.LOGGER.error("Encountered error whilst retrieving entity for /DiseaseTracker", e);
                        }
                        return command(ctx,entity);
                    })
                )
                /*.then(Commands.argument("infected", StringArgumentType.string())
                    .suggests((ctx,builder)->suggestInfected(ctx, builder))
                )*/
                .executes(ctx -> command(ctx,null))
            )
        );
    }

    private static CompletableFuture<Suggestions> suggestInfected(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder){
        builder.createOffset(7);

        Set<UUID> uuids = DiseaseTracker.get(ctx.getSource().getServer()).getUUIDs();
        for(UUID uuid : uuids){
            builder.suggest(uuid.toString());
        }

        return builder.buildFuture();
    }
}
