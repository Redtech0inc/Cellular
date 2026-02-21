package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelMenu;
import com.cellular.cellular.distilling.DistillationSetup.DistillationSetupMenu;
import com.cellular.cellular.fungiFarming.FungiFarm.FungiFarmMenu;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllMenus{

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Cellular.MODID);

    public static final RegistryObject<MenuType<BrewingBarrelMenu>> BREWING_BARREL_MENU = MENUS.register("brewing_barrel",
        () -> IForgeMenuType.create(BrewingBarrelMenu::new)
    );

    public static final RegistryObject<MenuType<DistillationSetupMenu>> DISTILLATION_SETUP_MENU = MENUS.register("distillation_setup",
        () -> IForgeMenuType.create(DistillationSetupMenu::new)
    );

    public static final RegistryObject<MenuType<FungiFarmMenu>> FUNGI_FARM_MENU = MENUS.register("fungi_farm", 
        ()-> IForgeMenuType.create(FungiFarmMenu::new)
    );

    public static void register(IEventBus modBus){
        MENUS.register(modBus);
    }
}