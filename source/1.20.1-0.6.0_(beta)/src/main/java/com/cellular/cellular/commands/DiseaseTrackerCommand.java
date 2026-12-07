package com.cellular.cellular.commands;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.disease.diseasetracker.DiseaseTrackerEntry;
import com.cellular.cellular.helpers.Helpers;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

            case COUNT->{
                countCommand(ctx);
            }
        }

        return 0;
    }
    
    public static int clearCommand(CommandContext<CommandSourceStack> ctx, @Nullable LivingEntity entity){
        if(entity != null){
            DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());

            if(!tracker.hasAnyDisease(entity)) {
                ctx.getSource().sendFailure(Component.literal("Cannot cure "+Helpers.formatEntityString(entity)+" as they are not infected"));
                return 0;
            }

            tracker.cure(entity);

            if(ctx.getSource().getEntity() == null) return 1;

            ctx.getSource().getEntity().sendSystemMessage(Component.literal("Cured "+Helpers.formatEntityString(entity)).withStyle(ChatFormatting.GREEN));
        }else{
            DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());

            if(tracker.isEmpty()) {
                ctx.getSource().sendFailure(Component.literal("Disease tracker is empty"));
                return 0;
            }

            tracker.cureAll();

            if(ctx.getSource().getEntity() == null) return 1;

            ctx.getSource().getEntity().sendSystemMessage(Component.literal("Cured All Entities!").withStyle(ChatFormatting.GREEN));
        }
        return 1;
    }

    public static int getCommand(CommandContext<CommandSourceStack> ctx, @Nullable LivingEntity entity){
        if(ctx.getSource().getEntity() == null) return 0; //fail, as i can't show a command block a message which is the only purpose of this command
        DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());
        Map<UUID, DiseaseTrackerEntry> trackerData = tracker.getData();
        MutableComponent trackerDataComponent;
        if(entity != null){
            UUID uuid = entity.getUUID();

            if(!tracker.hasAnyDisease(entity)){
                ctx.getSource().getEntity().sendSystemMessage(Component.literal(Helpers.formatEntityString(entity)+" is not infected!").withStyle(ChatFormatting.RED));
                return 1;
            }

            trackerDataComponent=Component.literal(uuid.toString()).withStyle(ChatFormatting.YELLOW).append(
                Component.literal("={").withStyle(ChatFormatting.WHITE)
            );

            DiseaseTrackerEntry entry = trackerData.get(uuid);
            List<Disease> diseases = List.copyOf(entry.getList());

            for(Disease disease : diseases){
                trackerDataComponent.append(
                    Component.literal("Disease").withStyle(ChatFormatting.AQUA).append(
                        Component.literal(": ").withStyle(ChatFormatting.WHITE).append(
                            NbtUtils.toPrettyComponent(disease.save(new CompoundTag()))
                        )
                    )
                ).append(
                    Component.literal(", ").withStyle(ChatFormatting.WHITE)
                );
            }

            trackerDataComponent.append(
                Helpers.getNBTStyleComponent("Persistent", entry.isPersistenceRequired()?"1":"0", "b", true)
            );

            trackerDataComponent.append(
                Helpers.getNBTStyleComponent("ExpiresAt", ""+entry.getExpiryTimeString(), "UTC", true)
            );
            
            trackerDataComponent.append(
                Helpers.getNBTStyleComponent("IsDirty", entry.isDirty()?"1":"0", "b", false)
            );

            trackerDataComponent.append(
                Component.literal("}").withStyle(ChatFormatting.WHITE)
            );

            ctx.getSource().getEntity().sendSystemMessage(
                Component.literal("DiseaseTracker for "+Helpers.formatEntityString(entity)+":\n").append(
                    trackerDataComponent
                )
            );
        }else{
            trackerDataComponent=Component.literal("{\n");

            for(UUID uuid : trackerData.keySet()){

                trackerDataComponent.append(
                    Component.literal(uuid.toString()).withStyle(ChatFormatting.YELLOW)
                ).append(
                    Component.literal("={").withStyle(ChatFormatting.WHITE)
                );

                DiseaseTrackerEntry entry = trackerData.get(uuid);
                List<Disease> diseases = List.copyOf(entry.getList());

                for(Disease disease : diseases){
                    trackerDataComponent.append(
                        Component.literal("Disease").withStyle(ChatFormatting.AQUA)
                    ).append(
                        Component.literal(": ").withStyle(ChatFormatting.WHITE)
                    ).append(
                        NbtUtils.toPrettyComponent(disease.save(new CompoundTag()))
                    ).append(
                        Component.literal(", ").withStyle(ChatFormatting.WHITE)
                    );
                }

                trackerDataComponent.append(
                    Helpers.getNBTStyleComponent("Persistent", entry.isPersistenceRequired()?"1":"0", "b", true)
                );

                trackerDataComponent.append(
                    Helpers.getNBTStyleComponent("Expires", ""+entry.getExpiryTime(), "UTC", true)
                );
                
                trackerDataComponent.append(
                    Helpers.getNBTStyleComponent("IsDirty", entry.isDirty()?"1":"0", "b", false)
                );
                
                trackerDataComponent.append(
                    Component.literal("}\n").withStyle(ChatFormatting.WHITE)
                );
            }
            trackerDataComponent.append(
                Component.literal("}").withStyle(ChatFormatting.WHITE)
            );

            ctx.getSource().getEntity().sendSystemMessage(
                Component.literal("DiseaseTracker Currently: ").append(trackerDataComponent)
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
        int count = tracker.getUUIDs().size();
        if(count == 1) ctx.getSource().getEntity().sendSystemMessage(Component.literal("There is ").append(Component.literal("1").withStyle(ChatFormatting.AQUA)).append(Component.literal(" entry in the tracker")));
        else ctx.getSource().getEntity().sendSystemMessage(Component.literal("There are ").append(Component.literal(""+count).withStyle(ChatFormatting.AQUA)).append(Component.literal(" entries in the tracker")));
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
    /*private static CompletableFuture<Suggestions> suggestInfected(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder){
        builder.createOffset(7);

        Set<UUID> uuids = DiseaseTracker.get(ctx.getSource().getServer()).getUUIDs();
        for(UUID uuid : uuids){
            builder.suggest(uuid.toString());
        }

        return builder.buildFuture();
    }*/
}
