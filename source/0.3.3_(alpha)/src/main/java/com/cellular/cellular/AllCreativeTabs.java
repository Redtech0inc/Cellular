package com.cellular.cellular;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class AllCreativeTabs {
    
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Cellular.MODID);

    public static final RegistryObject<CreativeModeTab>  CELLULAR_BREWING_TAB = CREATIVE_MODE_TABS.register("cellular_brewing_tab", ()->CreativeModeTab.builder()
        .icon(()->AllItems.BREWING_BARREL_ITEM.get().getDefaultInstance())
        .title(Component.literal("Cellular Brewing"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.BREWING_BARREL_ITEM.get());
            output.accept(AllItems.BEER.get());
            output.accept(AllItems.DARK_BEER.get());
            output.accept(AllItems.BERRY_ALE.get());
            output.accept(AllItems.BERRY_WINE.get());
            output.accept(AllItems.GLOW_WINE.get());
            output.accept(AllItems.ENDER_WINE.get());
            output.accept(AllItems.MEAD.get());
            output.accept(AllItems.APPLE_CIDER.get());
            output.accept(AllItems.GOLDEN_APPLE_CIDER.get());
            output.accept(AllItems.VODKA.get());
            output.accept(AllItems.CARROT_SCHNAPPS.get());
            output.accept(AllItems.INFERNAL_ALE.get());
            output.accept(AllItems.BRINE_MEAD.get());
        }).build()
    );

    public static final RegistryObject<CreativeModeTab> CELLULAR_INGREDIENTS_TAB = CREATIVE_MODE_TABS.register("cellular_ingredients_tab", ()->CreativeModeTab.builder()
        .icon(()->AllItems.ETHANOL.get().getDefaultInstance())
        .title(Component.literal("Cellular Ingredients"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.NUTRIENT_AGAR.get());
            output.accept(AllItems.ETHANOL.get());
            output.accept(AllItems.DISTILLED_WATER.get());
        }).build()
    );

    public static final RegistryObject<CreativeModeTab> CELLULAR_EQUIPMENT_TAB = CREATIVE_MODE_TABS.register("cellular_equipment_tab", ()->CreativeModeTab.builder()
        .icon(()->AllItems.PREPARED_PETRI_DISH.get().getDefaultInstance())
        .title(Component.literal("Cellular Equipment"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.PETRI_DISH.get());
            output.accept(AllItems.PREPARED_PETRI_DISH.get());
        }).build()
    );

    public static final RegistryObject<CreativeModeTab> CELLULAR_MACHINES = CREATIVE_MODE_TABS.register("cellular_machines_tab", ()->CreativeModeTab.builder()
        .icon(()->AllItems.DISTILLATION_SETUP_ITEM.get().getDefaultInstance())
        .title(Component.literal("Cellular Machines"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.DISTILLATION_SETUP_ITEM.get());
            output.accept(AllItems.FUNGI_FARM_ITEM.get());
        }).build()
    );

    public static void register(IEventBus modBus){
        CREATIVE_MODE_TABS.register(modBus);
    }
}
