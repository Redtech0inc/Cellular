package com.cellular.cellular.commands;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseBehaviourComponent;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.disease.diseasetracker.DiseaseTrackerEntry;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.helpers.Helpers;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.server.command.EnumArgument;

public class InfectionCommand {
    
    public static enum Mode{
        ADD,
        REMOVE
    }

    public static enum ComponentType{
        SYMPTOM,
        EFFECT
    }

    public static int indexedCommand(CommandContext<CommandSourceStack> ctx, boolean isRemoveCall, boolean severityParsed){
        Integer index = IntegerArgumentType.getInteger(ctx, "index");
        return command(ctx, isRemoveCall, severityParsed, index);
    }

    public static int command(CommandContext<CommandSourceStack> ctx, boolean isRemoveCall, boolean severityParsed, @Nullable Integer index){
        Entity target = null;
        try{
            target = EntityArgument.getEntity(ctx, "target");
        }catch(Exception e){
            ctx.getSource().sendFailure(Component.literal("Couldn't find target"));
            Cellular.LOGGER.error("couldn't find target for /infection command", e);
        }

        if(target == null){
            ctx.getSource().sendFailure(Component.literal("something went wrong whilst retrieving the target"));
            return 0;
        }
        if(!(target instanceof LivingEntity livingEntity)) {
            ctx.getSource().sendFailure(Component.literal("target is not \"alive\""));
            return 0;
        }
        if(!DiseaseTracker.isEntityInfectable(livingEntity)) {
            ctx.getSource().sendFailure(Component.literal("target is not infectable"));
            return 0;
        }

        DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());

        if(isRemoveCall && !tracker.hasAnyDisease(livingEntity)){
            ctx.getSource().sendFailure(Component.literal("cannot remove disease from "+Helpers.formatEntityString(livingEntity)+" as they are not infected"));
            return 0;
        }

        ComponentType componentType = ctx.getArgument("componentType", ComponentType.class);
        ResourceLocation id = ResourceLocationArgument.getId(ctx, "component");
        IForgeRegistry<? extends DiseaseBehaviourComponent> registry = null;

        if(componentType.equals(ComponentType.SYMPTOM)) registry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow();
        else registry = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow();

        DiseaseBehaviourComponent component = registry.getValue(id);
        if(component == null){
            ctx.getSource().sendFailure(Component.literal("could not find disease behaviour component under id "+id));
            return 0;
        }

        Integer severity = null;

        if(severityParsed) severity = IntegerArgumentType.getInteger(ctx, "severity");

        if(isRemoveCall) return removeComponent(ctx.getSource() ,tracker, livingEntity, component, severity, index);
        else if(tracker.hasAnyDisease(livingEntity)){
            ResourceLocation typeId = ResourceLocationArgument.getId(ctx, "disease_type");

            DiseaseType type = DiseaseTypes.DISEASE_TYPES_REGISTRY.getOrThrow().getValue(typeId);
            if(type == null) {
                ctx.getSource().sendFailure(Component.literal("cannot find disease type"));
                return 0;
            }

            return modifyDisease(tracker, livingEntity, component, severity, type, index); //severity can't be null other wise isRemoveCall will 100% be true
        }
        else {
            ResourceLocation typeId = ResourceLocationArgument.getId(ctx, "disease_type");

            DiseaseType type = DiseaseTypes.DISEASE_TYPES_REGISTRY.getOrThrow().getValue(typeId);
            if(type == null) {
                ctx.getSource().sendFailure(Component.literal("cannot find disease type"));
                return 0;
            }

            return addDisease(tracker, livingEntity, component, severity, type); //severity can't be null other wise isRemoveCall will 100% be true
        }
    }

    public static int removeComponent(CommandSourceStack source, DiseaseTracker tracker, LivingEntity target, DiseaseBehaviourComponent component, @Nullable Integer severity, @Nullable Integer index){
        if(index != null){
            DiseaseTrackerEntry entry = tracker.getEntryOrThrow(target);
            List<Disease> diseases = entry.getList();
            while (index >= diseases.size()) {
                index--;
            }

            DiseaseBehaviour diseaseBehaviour = diseases.get(index).getBehaviour();

            if(component instanceof Symptom symptom){
                if(severity != null) diseaseBehaviour.decreaseSymptomSeverity(symptom, severity);
                else diseaseBehaviour.removeSymptom(symptom);
            }else if(component instanceof DiseaseEffect effect){
                if(severity != null) diseaseBehaviour.decreaseEffectSeverity(effect, severity);
                else diseaseBehaviour.removeEffect(effect);
            }

            entry.setDirty();
            return 1;
        }else{
            DiseaseTrackerEntry entry = tracker.getEntryOrThrow(target);
            DiseaseBehaviour diseaseBehaviour = entry.get(0).getBehaviour();

            if(component instanceof Symptom symptom){
                if(severity != null) diseaseBehaviour.decreaseSymptomSeverity(symptom, severity);
                else diseaseBehaviour.removeSymptom(symptom);
            }else if(component instanceof DiseaseEffect effect){
                if(severity != null) diseaseBehaviour.decreaseEffectSeverity(effect, severity);
                else diseaseBehaviour.removeEffect(effect);
            }

            entry.setDirty();
            return 1;
        }
    }

    public static int modifyDisease(DiseaseTracker tracker, LivingEntity target, DiseaseBehaviourComponent component, int severity, DiseaseType fallBackType, @Nullable Integer index){
        //Cellular.LOGGER.info("used modify");
        if(index != null){
            DiseaseTrackerEntry entry = tracker.getEntryOrThrow(target);
            List<Disease> diseases = entry.getList();
            if(index >= diseases.size()) return addDisease(tracker, target, component, severity, fallBackType); //add disease since index out of bounds for entity

            DiseaseBehaviour diseaseBehaviour = diseases.get(index).getBehaviour();

            if(component instanceof Symptom symptom){
                diseaseBehaviour.addSymptom(symptom, severity);
            }else if(component instanceof DiseaseEffect effect){
                diseaseBehaviour.addEffect(effect, severity);
            }

            entry.setDirty();
            return 1;
        }else{
            DiseaseTrackerEntry entry = tracker.getEntryOrThrow(target);
            DiseaseBehaviour diseaseBehaviour = entry.get(0).getBehaviour();

            if(component instanceof Symptom symptom){
                diseaseBehaviour.addSymptom(symptom, severity);
            }else if(component instanceof DiseaseEffect effect){
                diseaseBehaviour.addEffect(effect, severity);
            }

            entry.setDirty();
            return 1;
        }
    }

    public static int addDisease(DiseaseTracker tracker, LivingEntity target, DiseaseBehaviourComponent component, int severity, DiseaseType type){
        //Cellular.LOGGER.info("used add");
        if(component instanceof Symptom symptom){
            tracker.infectUnchecked(target, new Disease(type, DiseaseBehaviour.of(Map.of(symptom, severity), Map.of())));
            return 1;
        }else if(component instanceof DiseaseEffect effect){
            tracker.infectUnchecked(target, new Disease(type, DiseaseBehaviour.of(Map.of(), Map.of(effect, severity))));
            return 1;
        }
        return 0;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(
            Commands.literal("infection")
            .then(Commands.argument("mode", EnumArgument.enumArgument(Mode.class))

                .then(Commands.argument("target", EntityArgument.entity())

                    .then(Commands.argument("componentType", EnumArgument.enumArgument(ComponentType.class))

                        .then(Commands.argument("component", ResourceLocationArgument.id())
                            .suggests((ctx,builder)->{
                                if(ctx.getArgument("componentType", ComponentType.class).equals(ComponentType.SYMPTOM)) return suggestRegistryEntries(ctx, builder, Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow());
                                else return suggestRegistryEntries(ctx, builder, DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow());
                            })
                            .then(Commands.argument("severity", IntegerArgumentType.integer(1))
                                .executes(ctx->{
                                    if(ctx.getArgument("mode", Mode.class).equals(Mode.REMOVE)) return command(ctx, true, true, null);
                                    ctx.getSource().sendFailure(Component.literal("command is incomplete. Cannot execute with given arguments, needs the disease type"));
                                    return 0;
                                })
                                .then(Commands.argument("disease_type", ResourceLocationArgument.id())

                                    .suggests((ctx, builder)->suggestRegistryEntries(ctx, builder, DiseaseTypes.DISEASE_TYPES_REGISTRY.getOrThrow()))
                                    .executes(ctx->command(ctx, ctx.getArgument("mode", Mode.class).equals(Mode.REMOVE), true, null))
                                    .then(Commands.argument("index", IntegerArgumentType.integer(0))

                                        .executes(ctx->indexedCommand(ctx, ctx.getArgument("mode", Mode.class).equals(Mode.REMOVE), true))
                                    )
                                )
                            )
                            .executes(ctx->{
                                if(ctx.getArgument("mode", Mode.class).equals(Mode.REMOVE)) return command(ctx, true, false, null);
                                ctx.getSource().sendFailure(Component.literal("command is incomplete. Cannot execute with given arguments as the mode is not REMOVE"));
                                return 0;
                            })
                            /*.then(Commands.argument("index", IntegerArgumentType.integer(0))

                                .executes(ctx->{
                                    if(ctx.getArgument("mode", Mode.class).equals(Mode.REMOVE)) return indexedCommand(ctx, true, false);
                                    ctx.getSource().sendFailure(Component.literal("command is incomplete. Cannot execute with given arguments as the mode is not REMOVE"));
                                    return 0;
                                })
                            )*/
                        )
                    )
                )
            )
        );
    }

    public static CompletableFuture<Suggestions> suggestRegistryEntries(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder, IForgeRegistry<?> registry){
        for(ResourceLocation location : registry.getKeys()){
            builder.suggest(location.toString());
        }

        return builder.buildFuture();
    }
}
