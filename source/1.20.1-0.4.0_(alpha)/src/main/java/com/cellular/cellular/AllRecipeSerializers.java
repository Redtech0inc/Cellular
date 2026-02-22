package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelRecipe;
import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelRecipeSerializer;
import com.cellular.cellular.distilling.DistillationSetup.DistillationSetupRecipe;
import com.cellular.cellular.distilling.DistillationSetup.DistillationSetupSerializer;

import net.minecraft.world.item.crafting.RecipeSerializer;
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

    public static void register(IEventBus moBus){
        SERIALIZERS.register(moBus);
    }
}
