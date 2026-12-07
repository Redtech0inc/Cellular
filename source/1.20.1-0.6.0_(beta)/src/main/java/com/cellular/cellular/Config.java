package com.cellular.cellular;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.cellular.cellular.disease.DiseaseBehaviourComponent;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.google.common.collect.ImmutableList;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

@Mod.EventBusSubscriber(modid = Cellular.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config
{
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ImmutableList<String> DEFAULT_UN_INFECTABLE_ENTITIES = ImmutableList.of(
        "minecraft:armor_stand","minecraft:ghast","minecraft:iron_golem","minecraft:skeleton",
        "minecraft:skeleton_horse","minecraft:slime","minecraft:snow_golem","minecraft:stray",
        "minecraft:wither_skeleton","minecraft:wither","minecraft:magma_cube","minecraft:blaze"
    );

    //*START OF CONFIG DEFINITIONS*

    //FUNGI OPTIONS (idk how to describe it better)

    public static final ForgeConfigSpec.IntValue COLOR_MUSHROOM_PRODUCTION_RATE = BUILDER
        .comment(
            "This is how many seconds it takes for a camouflaging fungus to produce 1 item",
            "default: 180000 (3 minutes)"
        )
        .defineInRange(List.of("fungi","colorMushroomProductionRate"), 180000, 30000, 36000000);

    public static final ForgeConfigSpec.IntValue COLOR_MUSHROOM_MAX_PRODUCTION_AMOUNT = BUILDER
        .comment(
            "This is how many item the camouflaging fungus can maximally create",
            "default: 16"
        )
        .defineInRange(List.of("fungi","colorMushroomMaxItems"), 16, 1, 64);

    public static final ForgeConfigSpec.BooleanValue CORDYCEPS_ZOMBIES_TAKE_ITEMS = BUILDER
        .comment(
            "If this is set to true zombies spawned from dying to the cordyceps fungus",
            "will take your main hand and offhand items for themselves (warning recovery of these items is not guaranteed)",
            "default: false"
        )
        .define(List.of("fungi","cordycepsZombiesTakeItems"), false);

    //HEAT UTILS

    public static final ForgeConfigSpec.IntValue HEAT_FREEZE_TEMP = BUILDER
        .comment(
            "This number says how cold the temperature is when a player starts to freeze in °C",
            "due to floating point errors you have to take the number you want and *10 it (e.g -5 -> -50) (it only accepts one decimal digit)",
            "default: -100"
        )
        .defineInRange(List.of("heatUtilsSettings","heatFreezeTemp"), -100, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.IntValue HEAT_BASE_TEMP = BUILDER
        .comment(
            "This number says how hot the base temperature of a petri dish is in °C",
            "due to floating point errors you have to take the number you want and *10 it (e.g 22.5 -> 225) (it only accepts one decimal digit)",
            "default: 255"
        )
        .defineInRange(List.of("heatUtilsSettings","heatBaseTemp"), 225, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.IntValue HEAT_COMFORT_TEMP = BUILDER
        .comment(
            "This number says how hot the comfort temperature of a petri dish is in °C",
            "due to floating point errors you have to take the number you want and *10 it (e.g 36.5 -> 365) (it only accepts one decimal digit)",
            "default: 365"
        )
        .defineInRange(List.of("heatUtilsSettings","heatComfortTemp"), 365, Integer.MIN_VALUE, Integer.MAX_VALUE);
    
    public static final ForgeConfigSpec.IntValue HEAT_DEATH_TEMP = BUILDER
        .comment(
            "This number says how hot the death temperature of a petri dish is in °C",
            "due to floating point errors you have to take the number you want and *10 it (e.g 69.5 -> 695) (it only accepts one decimal digit)",
            "default: 695"
        )
        .defineInRange(List.of("heatUtilsSettings","heatDeathTemp"), 695, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.IntValue HEAT_BURN_TEMP = BUILDER
        .comment(
            "This number says how hot the temperature is when a player starts to burn in °C",
            "due to floating point errors you have to take the number you want and *10 it (e.g 75 -> 750) (it only accepts one decimal digit)",
            "default: 750"
        )
        .defineInRange(List.of("heatUtilsSettings","heatBurnTemp"), 750, Integer.MIN_VALUE, Integer.MAX_VALUE);
    
    //DISEASES CORE SETTINGS

    public static final ForgeConfigSpec.IntValue MAX_SEVERITY = BUILDER
        .comment(
            "This is the maximum severity a disease component can have",
            "default: 5"
        )
        .defineInRange(List.of("diseaseSim","coreSettings","maxSeverity"),5,1,10);

    public static final ForgeConfigSpec.IntValue MAX_RANDOM_INCUBATION_BASE = BUILDER
        .comment(
            "This is the maximum base multiplier of the incubation period (picked random from 1 to [this value])",
            "default: 10"
        )
        .defineInRange(List.of("diseaseSim","coreSettings","maxRandomIncubationBase"),10,2,25);

	public static final ForgeConfigSpec.IntValue BACTERIA_SPECIAL_TICK_INTERVAL  = BUILDER
		.comment(
            "This is the amount of disease random ticks (with activity set to 1 about once every 2.5 seconds) between checks for possible spread and or mutating",
            "default: 12 (~30 seconds)"
        )
        .defineInRange(List.of("diseaseSim","coreSettings","bacteriaSpecialTickInterval"), 12, 1, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.LongValue BACTERIA_ITEM_SURVIVAL_TIME = BUILDER
        .comment(
            "This is how many milliseconds (1/1000th of a second) a disease of type bacteria can survive on an item",
            "default: 3600000 (1 hour)"
        )
        .defineInRange(List.of("diseaseSim","coreSettings","bacteriaItemSurvivalTime"), 3600000, 5000, Long.MAX_VALUE);


	public static final ForgeConfigSpec.IntValue VIRUS_SPECIAL_TICK_INTERVAL  = BUILDER
		.comment(
            "This is the amount of disease random ticks (with activity set to 1 about once every 2.5 seconds) between checks for possible spread and or mutating",
            "default: 9 (~22.5 seconds)"
        )
		.defineInRange(List.of("diseaseSim","coreSettings","virusSpecialTickInterval"), 9, 1, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.LongValue VIRUS_ITEM_SURVIVAL_TIME = BUILDER
        .comment(
            "This is how many milliseconds (1/1000th of a second) a disease of type virus can survive on an item",
            "default: 1800000 (30 minutes)"
        )
        .defineInRange(List.of("diseaseSim","coreSettings","virusItemSurvivalTime"), 1800000, 5000, Long.MAX_VALUE);
    
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MUTATION_LOCKED_DISEASE_COMPONENTS = BUILDER
        .comment(
            "This list contains all Symptom or/and Effect IDs that",
            "should be locked out from naturally mutating on a Disease",
            "default: []"
        )
        .defineListAllowEmpty(List.of("diseaseSim","coreSettings","mutationLockedDiseaseComponents"),List.of(),i->true);
    //DISEASE TRACKER

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> NOT_INFECTABLE_ENTITIES = BUILDER
        .comment(
            "This List is all entity types that aren't infectable",
            "this will also make biologically based effects useless against them as well as taking the ability to draw their blood",
            "(some functionalities skip checks for type \"minecraft:player\" e.g: syringe targeting system (disease tracker i.e diseases will still respect it tho))",
            "default: "+getDefaultListString()
        )
        .defineListAllowEmpty(List.of("diseaseSim","diseaseTracker","notInfectableEntities"), DEFAULT_UN_INFECTABLE_ENTITIES, Config::validateEntityList);

    public static final ForgeConfigSpec.LongValue DISEASE_IDLE_SURVIVAL_TIME = BUILDER
        .comment(
            "This is how many milliseconds (1/1000th of a second) a disease can exist without being ticked before it is deleted from the tracker",
            "this will only be checked once every reload or manual cleaning of the tracker and is to reduce memory waste",
            "if set to Max value it'll never expire this way",
            "default: 172800000 (2 days)"
        )
        .defineInRange(List.of("diseaseSim","diseaseTracker","diseaseIdleSurvivalTime"),172800000,3600000,Long.MAX_VALUE);

    public static final ForgeConfigSpec.IntValue DISEASE_ENTRY_PERSISTENCE_MULTIPLIER = BUILDER
        .comment(
            "This is by how much the diseaseIdleSurvivalTime value will be multiplied for: players, named mobs, villagers, tamed wolfs and mobs who have their isPersistenceRequired NBT value set to 1",
            "setting it to 0 means disabling the feature (their diseases never get forgotten)",
            "default: 7 -> 1209600000 ms (14 days)"
        )
        .defineInRange(List.of("diseaseSim","diseaseTracker","diseaseEntryPersistenceMultiplier"), 7, 0, 20);

    //DEBUG OPTIONS

    public static final ForgeConfigSpec.BooleanValue SHOW_RAYCASTS = BUILDER
        .comment(
            "*THIS IS FOR DEBUGGING*",
            "If true will show raycast rays as particles",
            "due to using the particle rendering engine a lot, this option can produce lag",
            "default: false"
        )
        .define(List.of("debug","render","showRayCasts"), false);

    public static final ForgeConfigSpec.BooleanValue SHOW_DFS = BUILDER
        .comment(
            "If true will show DFS range outlines as particles",
            "due to using the particle rendering engine a lot, this option can produce lag",
            "default: false"
        )
        .define(List.of("debug","render","showDFS"), false);

    public static final ForgeConfigSpec.BooleanValue LOG_SYMPTOMS = BUILDER
        .comment(
            "*THIS IS FOR DEBUGGING*",
            "If true will show cellular's symptoms applying in the logs",
            "default: false"
        )
        .define(List.of("debug","logging","logSymptomsApplying"), false);

    public static final ForgeConfigSpec.BooleanValue LOG_EFFECTS = BUILDER
        .comment(
            "If true will show cellular's effects applying in the logs (except the ones who apply every tick)",
            "default: false"
        )
        .define(List.of("debug","logging","logEffectApplying"), false);

    public static final ForgeConfigSpec.BooleanValue LOG_MUTATION = BUILDER
        .comment(
            "If true will show mutation attempts and cellular's mutation actions in the logs (only if the default mutation method is used)",
            "default: false"
        )
        .define(List.of("debug","logging","logMutating"), false);

    public static final ForgeConfigSpec.BooleanValue LOG_SPREADING = BUILDER
        .comment(
            "If true will show spreading in the logs",
            "default: false"
        )
        .define(List.of("debug","logging","logSpreading"), false);

    public static final ForgeConfigSpec.BooleanValue LOG_DISEASE_TRACKER = BUILDER
        .comment(
            "If true will show disease tracker activity in the logs",
            "default: false"
        )
        .define(List.of("debug","logging","logDiseaseTracker"), false);

    //DEVELOPER OPTIONS

    public static final ForgeConfigSpec.BooleanValue SHOW_CHAR_ATTRIBUTE_WARNING = BUILDER
        .comment(
            "!THIS IS FOR DEVELOPERS!",
            "If false will no longer warn the use of Char BehaviourAttributes (CharAttribute)",
            "default: true"
        )
        .define(List.of("dev","showCharAttributeWarning"), true);

    public static final ForgeConfigSpec.BooleanValue SHOW_DISEASE_EVENT_LISTENER_REGISTRATION = BUILDER
        .comment(
            "If true will log every listener method registered to te DiseaseEventController",
            "default: false"
        )
        .define(List.of("dev","showDiseaseEventListenerRegistration"), false);

    //*END OF CONFIG DEFINITIONS*

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private static boolean validateEntityList(final Object obj){
        if(!(obj instanceof final String entityName)) return false;

        ResourceLocation id = ResourceLocation.tryParse(entityName);
        if(id == null) return false;

        return  ForgeRegistries.ENTITY_TYPES.containsKey(id);
    }

    private static String getDefaultListString(){
        String output = "[";
        for(int i=0;i<DEFAULT_UN_INFECTABLE_ENTITIES.size();i++){
            output += "\""+DEFAULT_UN_INFECTABLE_ENTITIES.get(i)+"\"";
            if(i+1<DEFAULT_UN_INFECTABLE_ENTITIES.size()) output += ", ";
        }
        output += "]";
        return output;
    }

    public static ImmutableList<EntityType<?>> toEntityTypes(final List<? extends String> names){
        List<EntityType<?>> cache = new ArrayList<>();

        Iterator<? extends String> itr = names.iterator(); //! do not use itr.remove(), names list might be immutable so it could throw an UnsupportedOperationException
        while(itr.hasNext()){
            String name = itr.next();
            ResourceLocation id = ResourceLocation.tryParse(name);
            if(id == null) continue;

            IForgeRegistry<EntityType<?>> entityTypeRegistry = ForgeRegistries.ENTITY_TYPES;
            if(!entityTypeRegistry.containsKey(id)) continue;

            EntityType<?> type = entityTypeRegistry.getValue(id);
            cache.add(type);
        } 
        
        return ImmutableList.copyOf(cache);
    }

    public static ImmutableList<DiseaseBehaviourComponent> toDiseaseBehaviourComponents(final List<? extends String> IDs){
        List<DiseaseBehaviourComponent> output = new ArrayList<>();

        IForgeRegistry<Symptom> symptoms = Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow();
        IForgeRegistry<DiseaseEffect> effects = DiseaseEffects.DISEASE_EFFECTS_REGISTRY.getOrThrow();

        Iterator<? extends String> itr = IDs.iterator();
        while(itr.hasNext()){
            String idString = itr.next();
            ResourceLocation id = ResourceLocation.tryParse(idString);
            if(id == null) continue;

            if(symptoms.containsKey(id)){
                output.add(symptoms.getValue(id));
            }else if(effects.containsKey(id)){
                output.add(effects.getValue(id));
            }
        }

        return ImmutableList.copyOf(output);
    }
}