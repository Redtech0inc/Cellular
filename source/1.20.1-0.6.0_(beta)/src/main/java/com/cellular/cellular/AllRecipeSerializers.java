package com.cellular.cellular;

import com.cellular.cellular.bacteria.BacteriaSyringeRecipe;
import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelRecipe;
import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelRecipeSerializer;
import com.cellular.cellular.essentials.ViralSprayCrafting;
import com.cellular.cellular.fungi.color_mushroom.ColorMushroomConverting;
import com.cellular.cellular.fungi.color_mushroom.ColorMushroomCrafting;
import com.cellular.cellular.machines.DistillationSetup.DistillationSetupRecipe;
import com.cellular.cellular.machines.DistillationSetup.DistillationSetupSerializer;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllRecipeSerializers {
    
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Cellular.MODID);

    public static final RegistryObject<RecipeSerializer<BrewingBarrelRecipe>> BREWING_BARREL_RECIPE_SERIALIZER = SERIALIZERS.register(
        "brewing_barrel",
        BrewingBarrelRecipeSerializer::new
    );

    public static final RegistryObject<RecipeSerializer<DistillationSetupRecipe>> DISTILLATION_SETUP_RECIPE_SERIALIZER = SERIALIZERS.register(
        "distilling",
        DistillationSetupSerializer::new
    );

    public static final RegistryObject<RecipeSerializer<ColorMushroomCrafting>> COLOR_MUSHROOM_CRAFTING = SERIALIZERS.register(
        "color_mushroom_crafting",
        ()->new SimpleCraftingRecipeSerializer<>(ColorMushroomCrafting::new)
    );

    public static final RegistryObject<RecipeSerializer<ColorMushroomConverting>> COLOR_MUSHROOM_CONVERTING = SERIALIZERS.register(
        "color_mushroom_converting",
        ()->new SimpleCraftingRecipeSerializer<>(ColorMushroomConverting::new)
    );

    public static final RegistryObject<RecipeSerializer<BacteriaSyringeRecipe>> BACTERIA_SYRINGE_RECIPE = SERIALIZERS.register(
        "bacteria_syringe_recipe",
        ()->new SimpleCraftingRecipeSerializer<>(BacteriaSyringeRecipe::new)
    );

    public static final RegistryObject<RecipeSerializer<ViralSprayCrafting>> VIRAL_SPRAY_RECIPE = SERIALIZERS.register(
        "viral_spray_recipe",
        ()->new SimpleCraftingRecipeSerializer<>(ViralSprayCrafting::new)
    );

    public static void register(IEventBus modBus){
        SERIALIZERS.register(modBus);
    }
}