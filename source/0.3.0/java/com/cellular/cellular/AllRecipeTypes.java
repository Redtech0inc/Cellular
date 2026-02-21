package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelRecipe;
import com.cellular.cellular.distilling.DistillationSetup.DistillationSetupRecipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllRecipeTypes {
    
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, Cellular.MODID);

    public static final RegistryObject<RecipeType<BrewingBarrelRecipe>> BREWING_BARREL_RECIPE = RECIPE_TYPES.register("brewing_barrel", ()->RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "brewing_barrel")
    ));

    public  static final RegistryObject<RecipeType<DistillationSetupRecipe>> DISTILLATION_SETUP_RECIPE = RECIPE_TYPES.register("distilling", ()->RecipeType.simple(
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "distilling")
    ));

    public static void register(IEventBus modBus){
        RECIPE_TYPES.register(modBus);
    }
}
