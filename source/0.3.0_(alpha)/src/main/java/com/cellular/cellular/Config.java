package com.cellular.cellular;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Forge's config APIs
@Mod.EventBusSubscriber(modid = Cellular.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config
{
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    /*private static final ForgeConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
        .comment("Whether to log the dirt block on common setup")
        .define("logDirtBlock", true);

    private static final ForgeConfigSpec.IntValue MAGIC_NUMBER = BUILDER
        .comment("A magic number")
        .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
        .comment("What you want the introduction message to be for the magic number")
        .define("magicNumberIntroduction", "The magic number is... ");

    // a list of strings that are treated as resource locations for items
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
        .comment("A list of items to log on common setup.")
        .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), Config::validateItemName);*/

    public static final ForgeConfigSpec.IntValue MAX_SEVERITY_SYMPTOMS = BUILDER
        .comment("This is the Maximum severity a symptom can have")
        .comment("default: 5")
        .defineInRange("symptomMaxSeverity",5,1,10);

    public static final ForgeConfigSpec.IntValue MAX_SEVERITY_EFFECTS = BUILDER
        .comment("This is the Maximum severity a effect (disease effect not mob effect) can have")
        .comment("default: 5")
        .defineInRange("effectMaxSeverity",5,1,10);

    public static final ForgeConfigSpec.LongValue DISEASE_IDLE_SURVIVAL_TIME = BUILDER
        .comment("This is how many milliseconds (1/1000th of a second) a disease can exist with out being ticked before it is deleted form the tracker")
        .comment("this will only be checked once every reload or manual cleaning of the tracker and is to reduce memory waste")
        .comment("if set to Max value it'll never expire this way")
        .comment("default: 172800000 (2 days)")
        .defineInRange("diseaseIdleSurvivalTime",172800000,3600000,Long.MAX_VALUE);

    public static final ForgeConfigSpec.IntValue DISEASE_IDLE_SURVIVAL_TIME_PERSISTENCE_MULTIPLIER = BUILDER
        .comment("This is by how much the diseaseIdleSurvivalTime value will be multiplied for: players, named mobs, villagers, tamed wolfs and mobs who have their isPersistenceRequired NBT value set to 1")
        .comment("setting it to 0 means disabling the feature (their disease never gets forgotten)")
        .comment("default: 2 -> 345600000 ms (4 days)")
        .defineInRange("diseaseIdleSurvivalTimePersistenceMultiplier", 2, 0, 10);

	public static final ForgeConfigSpec.IntValue FUNGI_SPECIAL_TICK_INTERVAL  = BUILDER
		.comment("This is the amount of disease random ticks (about once every 2.5 seconds) betweene checks for possible spread")
        .comment("default: 24 (~1 minutes)")
        .defineInRange("fungiSpecialTickInterval", 24, 1, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.LongValue FUNGI_ITEM_SURVIVAL_TIME = BUILDER
        .comment("This is how many milliseconds (1/1000th of a second) a disease of type fungi can survive on an item")
        .comment("default: 7200000 (2 hours)")
        .defineInRange("fungiItemSurvivalTime", 7200000, 5000, Long.MAX_VALUE);
	
	public static final ForgeConfigSpec.IntValue BACTERIA_SPECIAL_TICK_INTERVAL  = BUILDER
		.comment("This is the amount of disease random ticks (about once every 2.5 seconds) betweene checks for possible spread and or mutating")
		.comment("default: 12 (~30 seconds)")
        .defineInRange("bacteriaSpecialTickInterval", 12, 1, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.LongValue BACTERIA_ITEM_SURVIVAL_TIME = BUILDER
        .comment("This is how many milliseconds (1/1000th of a second) a disease of type bacteria can survive on an item")
        .comment("default: 3600000 (1 hour)")
        .defineInRange("bacteriaItemSurvivalTime", 3600000, 5000, Long.MAX_VALUE);


	public static final ForgeConfigSpec.IntValue VIRUS_SPECIAL_TICK_INTERVAL  = BUILDER
		.comment("This is the amount of disease random ticks (about once every 2.5 seconds) betweene checks for possible spread and or mutating")
        .comment("default: 9 (~22.5 seconds)")
		.defineInRange("virusSpecialTickInterval", 9, 1, Integer.MAX_VALUE);

    public static final ForgeConfigSpec.LongValue VIRUS_ITEM_SURVIVAL_TIME = BUILDER
        .comment("This is how many milliseconds (1/1000th of a second) a disease of type virus can survive on an item")
        .comment("default: 1800000 (30 minutes)")
        .defineInRange("virusItemSurvivalTime", 1800000, 5000, Long.MAX_VALUE);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    /*public static boolean logDirtBlock;
    public static int magicNumber;
    public static String magicNumberIntroduction;
    public static Set<Item> items;*/

    /*private static boolean validateItemName(final Object obj)
    {
        return obj instanceof final String itemName && ForgeRegistries.ITEMS.containsKey(ResourceLocation.fromNamespaceAndPath("minecraft",itemName));
    }*/

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event)
    {
    }
}
