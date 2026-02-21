package com.cellular.cellular.commands;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.CellularRegistries;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.server.command.EnumArgument;

public class ModifyDiseaseCommand {
    /*private static final Set<String> SYMPTOM_NAMES = new HashSet<>();
    private static final Set<String> EFFECT_NAMES = new HashSet<>();
    public static final String[] suggestedTypes = new String[]{DiseaseType.FUNGI.name(),DiseaseType.BACTERIA.name(),DiseaseType.VIRUS.name()};*/
    
    public static enum Mode{
        ADD,
        REMOVE
    }

    public static enum BehaviourComponentType{
        SYMPTOM,
        EFFECT
    }

    //1 => success; 0 => failed
    public static int command(CommandContext<CommandSourceStack> ctx){
        
        BehaviourComponentType type = ctx.getArgument("behaviourComponentType", BehaviourComponentType.class);
        
        switch (type) {
            case SYMPTOM->{
                return handleSymptom(ctx);
            }

            case EFFECT->{
                return handleEffect(ctx);
            }
        }
        return 0;
    }

    public static int removeOnlyCommand(CommandContext<CommandSourceStack> ctx){
        Entity entity = null;
        try{
            entity = EntityArgument.getEntity(ctx, "entity");
        }catch(Exception e){
            Cellular.LOGGER.error("Encountered error whilst retrieving entity for /infection", e);
        }

        if(entity == null) return 0;
        if(!(entity instanceof LivingEntity livingEntity)) return 0;

        ResourceKey<?> key = ctx.getArgument("symptom|effect", ResourceKey.class);

        BehaviourComponentType type = ctx.getArgument("behaviourComponentType", BehaviourComponentType.class);

        DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());

        switch (type) {
            case SYMPTOM ->{
                IForgeRegistry<Symptom> registrySymptoms = Symptoms.DISEASE_SYMPTOMS_REGISTRY.get();
                Symptom symptom = registrySymptoms.getValue(key.location());

                if(symptom == null) {
                    Cellular.LOGGER.warn("Couldn't find Symptom: {}",key);
                    return 0;
                }

                tracker.removeBehaviour(
                    livingEntity,
                    DiseaseBehaviour.of(
                        Map.of(symptom, 1),
                        Map.of()
                    )
                );
            }

            case EFFECT ->{
                IForgeRegistry<DiseaseEffect> registryEffects = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.get();
                DiseaseEffect effect = registryEffects.getValue(key.location());

                if(effect == null) {
                    Cellular.LOGGER.warn("Couldn't find Effect: {}",key);
                    return 0;
                }

                tracker.removeBehaviour(
                    livingEntity,
                    DiseaseBehaviour.of(
                        Map.of(),
                        Map.of(effect, 1)
                    )
                );
            }
        }
        return 0;
    }

    private static int handleSymptom(CommandContext<CommandSourceStack> ctx){
        Entity entity = null;
        try{
            entity = EntityArgument.getEntity(ctx, "entity");
        }catch(Exception e){
            Cellular.LOGGER.error("Encountered error whilst retrieving entity for /infection", e);
        }
        Mode mode = ctx.getArgument("mode", Mode.class);

        DiseaseType fallBackType = ctx.getArgument("fallbackDiseaseType", DiseaseType.class);

        int severity = DiseaseBehaviour.clampSeveritySymptom(IntegerArgumentType.getInteger(ctx, "severity"));
        
        ResourceKey<?> key = ctx.getArgument("symptom|effect", ResourceKey.class);
        IForgeRegistry<Symptom> registrySymptoms = Symptoms.DISEASE_SYMPTOMS_REGISTRY.get();
        Symptom symptom = registrySymptoms.getValue(key.location());

        DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());
        
        if(entity == null) return 0;
        if(!(entity instanceof LivingEntity livingEntity)) return 0;
        if(symptom == null) {
            Cellular.LOGGER.warn("Couldn't find Symptom: {}",key);
            return 0;
        }

        switch (mode) {
            case ADD->{
                tracker.AddBehaviourOrInfect(
                    livingEntity,
                    new Disease(
                        fallBackType,
                        DiseaseBehaviour.of(
                            Map.of(symptom, severity),
                            Map.of()
                        )
                    )
                );
            }
                
            case REMOVE->{
                tracker.removeBehaviour(
                    livingEntity,
                    DiseaseBehaviour.of(
                        Map.of(symptom, 1),
                        Map.of()
                    )
                );
            }
        }
        return 1;
    }

    private static int handleEffect(CommandContext<CommandSourceStack> ctx){
        Entity entity = null;
        try{
            entity = EntityArgument.getEntity(ctx, "entity");
        }catch(Exception e){
            Cellular.LOGGER.error("Encountered error whilst retrieving entity for /infection", e);
        }
        
        Mode mode = ctx.getArgument("mode", Mode.class);

        DiseaseType fallBackType = ctx.getArgument("fallbackDiseaseType", DiseaseType.class);
        int severity = DiseaseBehaviour.clampSeveritySymptom(IntegerArgumentType.getInteger(ctx, "severity"));

        ResourceKey<?> key = ctx.getArgument("symptom|effect", ResourceKey.class);
        IForgeRegistry<DiseaseEffect> registryEffects = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.get(); //ctx.getSource().getServer().registryAccess().registryOrThrow(CellularRegistries.DISEASE_EFFECT);
        DiseaseEffect effect = registryEffects.getValue(key.location());

        DiseaseTracker tracker = DiseaseTracker.get(ctx.getSource().getServer());

        if(entity == null) return 0;
        if(!(entity instanceof LivingEntity livingEntity)) return 0;
        if(effect == null) {
            Cellular.LOGGER.warn("Couldn't find Effect: {}",key);
            return 0;
        }

        switch (mode) {
            case ADD->{
                tracker.AddBehaviourOrInfect(
                    livingEntity,
                    new Disease(
                        fallBackType,
                        DiseaseBehaviour.of(
                            Map.of(),
                            Map.of(effect,severity)
                        )
                    )
                );
            }
                
            case REMOVE->{
                tracker.removeBehaviour(
                    livingEntity,
                    DiseaseBehaviour.of(
                        Map.of(),
                        Map.of(effect,1)
                    )
                );
            }
        }
        return 1;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher){
        dispatcher.register(
            Commands.literal("infection")

            .then(Commands.argument("entity", EntityArgument.entity())

                .then(Commands.argument("mode", EnumArgument.enumArgument(Mode.class))

                    .then(Commands.argument("behaviourComponentType", EnumArgument.enumArgument(BehaviourComponentType.class))

                        .then(Commands.argument("symptom|effect", ResourceKeyArgument.key(CellularRegistries.DISEASE_SYMPTOM))
                                .suggests((ctx, builder)->suggestRegistryEntries(ctx, builder))
                                .then(Commands.argument("severity", IntegerArgumentType.integer(1))

                                    .then(Commands.argument("fallbackDiseaseType", EnumArgument.enumArgument(DiseaseType.class))

                                        .executes(ctx -> command(ctx))
                                    )
                                )
                                .executes(ctx -> {
                                    if(ctx.getArgument("mode", Mode.class).equals(Mode.REMOVE)) return removeOnlyCommand(ctx);
                                    else return 0;
                                })
                            )
                        )
                    )
                )
            );
    }

    private static CompletableFuture<Suggestions> suggestRegistryEntries(CommandContext<CommandSourceStack> ctx, SuggestionsBuilder builder){
        BehaviourComponentType type = ctx.getArgument("behaviourComponentType", BehaviourComponentType.class);
        if(type.equals(BehaviourComponentType.SYMPTOM)){
            IForgeRegistry<Symptom> symptomRegistry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.get();
            for(Symptom symptom : symptomRegistry.getValues()){
                builder.suggest(symptom.getId().toString());
            }
        }else if(type.equals(BehaviourComponentType.EFFECT)){
            IForgeRegistry<DiseaseEffect> effectRegistry = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.get();
            for(DiseaseEffect effect : effectRegistry.getValues()){
                builder.suggest(effect.getId().toString());
            }
        }

        return builder.buildFuture();
    }

    /*public static void initCache(MinecraftServer server) {
        // Populate symptom names
        server.registryAccess()
            .registry(CellularRegistries.DISEASE_SYMPTOM)
            .ifPresent(registry -> registry.holders()
                .forEach(holder ->
                    SYMPTOM_NAMES.add(holder.key().location().toString())
                )
            );

        // Populate effect names
        server.registryAccess()
            .registry(CellularRegistries.DISEASE_EFFECT)
            .ifPresent(registry -> registry.holders()
                .forEach(holder ->
                    EFFECT_NAMES.add(holder.key().location().toString())
                )
            );

        if(SYMPTOM_NAMES.isEmpty()) Cellular.LOGGER.warn("EMPTY NAMES LIST FOR SYMPTOMS");
        if(EFFECT_NAMES.isEmpty()) Cellular.LOGGER.warn("EMPTY NAMES LIST FOR EFFECTS");
    }

    private static CompletableFuture<Suggestions> suggestRegistryEntries(
        CommandContext<CommandSourceStack> ctx,
        SuggestionsBuilder builder,
        ResourceKey<? extends Registry<?>> key
    ) {
        Set<String> sourceSet;
        if (key == CellularRegistries.DISEASE_SYMPTOM) {
            sourceSet = SYMPTOM_NAMES;
        } else if (key == CellularRegistries.DISEASE_EFFECT) {
            sourceSet = EFFECT_NAMES;
        } else {
            Cellular.LOGGER.warn("Key {} is unknown",key);
            return builder.buildFuture(); // unknown key
        }

        sourceSet.forEach(builder::suggest);
        return builder.buildFuture();
    }
        
    private static CompletableFuture<Suggestions> suggestRegistryEntries(
        CommandContext<CommandSourceStack> ctx,
        SuggestionsBuilder builder,
        ResourceKey<? extends Registry<?>> key
    ) {
        Optional<? extends Registry<?>> registryOpt = ctx.getSource().getServer().registryAccess().registry(key);

        if (registryOpt.isEmpty()) {
            Cellular.LOGGER.warn("Registry {} not present yet!", key);
            Cellular.LOGGER.info("NAMES: SYMPTOMS: {} EFFECT: {}",SYMPTOM_NAMES,EFFECT_NAMES);
            return builder.buildFuture();
        }

        registryOpt.get().holders().forEach(holder -> builder.suggest(holder.key().location().toString()));

        return builder.buildFuture();
    }*/
}
