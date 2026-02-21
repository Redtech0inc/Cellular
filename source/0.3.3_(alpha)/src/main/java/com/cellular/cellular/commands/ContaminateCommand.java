package com.cellular.cellular.commands;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.helpers.Helpers;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.server.command.EnumArgument;

public class ContaminateCommand {

    public static enum Mode{
        ADD,
        REMOVE
    }
    
    public static int command(CommandContext<CommandSourceStack> ctx){
        Mode mode = ctx.getArgument("mode", Mode.class);
        switch (mode) {
            case REMOVE->{
                if(ctx.getSource().getEntity() == null) return 0;
                Entity executor = ctx.getSource().getEntity();
                
                List<ItemStack> hands = Helpers.getHandSlots(executor);
                if(hands.isEmpty()) return 0;

                ItemStack mainhand = hands.get(0);
                CompoundTag tag = mainhand.getTag();
                if(tag == null) return 0;
                if(!tag.contains("Infected")) return 0;
                tag.remove("Infected");
                mainhand.setTag(tag);
            }

            case ADD->{
                if(ctx.getSource().getEntity() == null) return 0;
                Entity executor = ctx.getSource().getEntity();

                Entity entity = null;
                try{
                    entity = EntityArgument.getEntity(ctx, "entityToCopyFrom");
                }catch(Exception e){
                    Cellular.LOGGER.error("Encountered error whilst retrieving entity for /contamination", e);
                }
                if(!(entity instanceof LivingEntity livingEntity)) return 0;

                DiseaseTracker tracker = DiseaseTracker.get(executor.getServer());
                Optional<List<Disease>> diseasesOptional = tracker.getDiseases(livingEntity);
                if(diseasesOptional.isEmpty()) return 0;
                List<Disease> diseases = diseasesOptional.get();
                if(diseases.isEmpty()) return 0;
                ListTag diseasesTag = new ListTag();
                for(Disease disease : diseases){
                    CompoundTag diseaseTag = disease.softCopy().save(new CompoundTag());

                    long expiryTime = System.currentTimeMillis()+Disease.getItemSurvivalTime(disease.getType(), null);
                    diseaseTag.putLong("ExpiryMillis", expiryTime);
        
                    diseasesTag.add(diseaseTag);
                }
                                
                List<ItemStack> hands = Helpers.getHandSlots(executor);
                if(hands.isEmpty()) return 0;
                ItemStack mainhand = hands.get(0);
                CompoundTag tag = mainhand.getOrCreateTag();

                tag.put("Infected", diseasesTag); //TODO: make it so it merges on and doesn't replace

                mainhand.setTag(tag);
            }        
        }

        return 0;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(
            Commands.literal("contamination")
            .then(Commands.argument("mode", EnumArgument.enumArgument(Mode.class))
                .executes(ctx->{
                    if(!ctx.getArgument("mode", Mode.class).equals(Mode.REMOVE)) return 0;
                    return command(ctx);
                })
                .then(Commands.argument("entityToCopyFrom",EntityArgument.entity())
                    .executes(ctx->command(ctx))
                )
            )
        );
    }
}
