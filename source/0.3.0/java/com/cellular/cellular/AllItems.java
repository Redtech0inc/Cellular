package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewedItem;
import com.cellular.cellular.brewing.BrewedItem.BeverageBehaviour;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllItems {
    
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Cellular.MODID);

    public static final RegistryObject<Item> ETHANOL = ITEMS.register("ethanol", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> NUTRIENT_AGAR = ITEMS.register("nutrient_agar", ()-> new Item(new Item.Properties()
        .food(new FoodProperties.Builder()
            .nutrition(2)
            .saturationMod(0.2f)
            .fast()
            .build()
        )
    ));

    public static final RegistryObject<Item> PETRI_DISH = ITEMS.register("petri_dish", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> PREPARED_PETRI_DISH = ITEMS.register("prepared_petri_dish", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> BREWING_BARREL_ITEM = ITEMS.register("brewing_barrel", ()->new BlockItem(
        AllBlocks.BREWING_BARREL.get(),
        new Item.Properties()
    ));

    //START OF ALCOHOLS

    public static final RegistryObject<Item> BEER = ITEMS.register("beer", ()-> new BrewedItem(new Item.Properties(), 4,0.3f, 1, null, BeverageBehaviour.BEER));

    public static final RegistryObject<Item> DARK_BEER = ITEMS.register("dark_beer", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 2, null, BeverageBehaviour.BEER));

    public static final RegistryObject<Item> BERRY_ALE = ITEMS.register("berry_ale", ()-> new BrewedItem(new Item.Properties() , 4, 0.3f, 3, null, BeverageBehaviour.BEER));

    public static final RegistryObject<Item> BERRY_WINE = ITEMS.register("berry_wine", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 4, null, BeverageBehaviour.WINE));

    public static final RegistryObject<Item> GLOW_WINE = ITEMS.register("glow_wine", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 4, null, BeverageBehaviour.WINE, BeverageBehaviour.GLOW));

    public static final RegistryObject<Item> ENDER_WINE = ITEMS.register("ender_wine", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 4, null, BeverageBehaviour.ENDER));

    public static final RegistryObject<Item> MEAD = ITEMS.register("mead",  ()-> new BrewedItem(new Item.Properties(),
        4,
        0.3f,
        5,
        (level,entity,stack)->{
            entity.addEffect(new MobEffectInstance(MobEffects.SATURATION,6000,0,false,false));
            return new BrewedItem.DrinkingResult(6000, 2);
        },
        BeverageBehaviour.PRESTIGE
    ));

    public static final RegistryObject<Item> APPLE_CIDER = ITEMS.register("apple_cider", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 2, null, BeverageBehaviour.CIDER));

    public static final RegistryObject<Item> GOLDEN_APPLE_CIDER = ITEMS.register("golden_apple_cider", ()-> new BrewedItem(new Item.Properties(),
        4,
        0.3f,
        2,
        (level,entity,stack)->{
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION,400,2,false,false));
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,6000,3,false,false));
            return new BrewedItem.DrinkingResult(0,0);
        },
        BeverageBehaviour.CIDER, BeverageBehaviour.PRESTIGE
    ));

    public static final RegistryObject<Item> VODKA = ITEMS.register("vodka", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 6, null, BeverageBehaviour.VODKA));

    public static final RegistryObject<Item> CARROT_SCHNAPPS = ITEMS.register("carrot_schnapps", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 4, null, BeverageBehaviour.VODKA));

    public static final RegistryObject<Item> INFERNAL_ALE = ITEMS.register("infernal_ale", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 6, null, BeverageBehaviour.NETHER));

    public static final RegistryObject<Item> BRINE_MEAD = ITEMS.register("brine_mead", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 5, null, BeverageBehaviour.SEA));

    //END OF ALCOHOLS

    public static final RegistryObject<Item> DISTILLATION_SETUP_ITEM = ITEMS.register("distillation_setup", ()->new BlockItem(
        AllBlocks.DISTILLATION_SETUP.get(),
        new Item.Properties()
    ));

    public static final RegistryObject<Item> DISTILLED_WATER = ITEMS.register("distilled_water", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> FUNGI_FARM_ITEM = ITEMS.register("fungi_farm", ()->new BlockItem(
        AllBlocks.FUNGI_FARM.get(),
        new Item.Properties()
    ));

    public static void register(IEventBus modBus){
        ITEMS.register(modBus);
    }
}