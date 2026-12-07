package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelMenu;
import com.cellular.cellular.essentials.AnalyzerGUI.AdvancedAnalyzerMenu;
import com.cellular.cellular.essentials.AnalyzerGUI.BasicAnalyzerMenu;
import com.cellular.cellular.essentials.AnalyzerGUI.HandHeldAnalyzerMenu;
import com.cellular.cellular.fungi.FungiFarm.FungiFarmMenu;
import com.cellular.cellular.machines.Centrifuge.CentrifugeMenu;
import com.cellular.cellular.machines.CrisprLab.CrisprLabMenu;
import com.cellular.cellular.machines.DistillationSetup.DistillationSetupMenu;
import com.cellular.cellular.machines.GeneSequencer.GeneSequencerMenu;
import com.cellular.cellular.machines.GeneSplicer.GeneSplicerMenu;
import com.cellular.cellular.machines.Incubator.IncubatorMenu;
import com.cellular.cellular.machines.Sterilizer.SterilizerMenu;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AllMenus{

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Cellular.MODID);

    public static final RegistryObject<MenuType<BrewingBarrelMenu>> BREWING_BARREL_MENU = MENUS.register("brewing_barrel",
        ()-> IForgeMenuType.create(BrewingBarrelMenu::new)
    );

    public static final RegistryObject<MenuType<DistillationSetupMenu>> DISTILLATION_SETUP_MENU = MENUS.register("distillation_setup",
        ()-> IForgeMenuType.create(DistillationSetupMenu::new)
    );

    public static final RegistryObject<MenuType<FungiFarmMenu>> FUNGI_FARM_MENU = MENUS.register("fungi_farm", 
        ()-> IForgeMenuType.create(FungiFarmMenu::new)
    );

    public static final RegistryObject<MenuType<IncubatorMenu>> INCUBATOR_MENU = MENUS.register("incubator", 
        ()-> IForgeMenuType.create(IncubatorMenu::new)
    );

    public static final RegistryObject<MenuType<SterilizerMenu>> STERILIZER_MENU = MENUS.register("sterilizer",
        ()-> IForgeMenuType.create(SterilizerMenu::new)
    );

    public static final RegistryObject<MenuType<CentrifugeMenu>> CENTRIFUGE_MENU = MENUS.register("centrifuge",
        ()-> IForgeMenuType.create(CentrifugeMenu::new)
    );

    public static final RegistryObject<MenuType<BasicAnalyzerMenu>> BASIC_ANALYZER_MENU = MENUS.register("basic_analyzer",
        ()-> IForgeMenuType.create(BasicAnalyzerMenu::new)
    );

    public static final RegistryObject<MenuType<AdvancedAnalyzerMenu>> ADVANCED_ANALYZER_MENU = MENUS.register("advanced_analyzer",
        ()-> IForgeMenuType.create(AdvancedAnalyzerMenu::new)
    );

    public static final RegistryObject<MenuType<HandHeldAnalyzerMenu>> HANDHELD_ANALYZER_MENU = MENUS.register("handheld_analyzer",
        ()-> IForgeMenuType.create(HandHeldAnalyzerMenu::new)
    );

    public static final RegistryObject<MenuType<GeneSequencerMenu>> GENE_SEQUENCER_MENU = MENUS.register("gene_sequencer_menu",
        ()-> IForgeMenuType.create(GeneSequencerMenu::new)
    );

    public static final RegistryObject<MenuType<CrisprLabMenu>> CRISPR_LAB_MENU = MENUS.register("crispr_lab_menu",
        ()-> IForgeMenuType.create(CrisprLabMenu::new)
    );

    public static final RegistryObject<MenuType<GeneSplicerMenu>> GENE_SPLICER_MENU = MENUS.register("gene_splicer_menu",
        ()-> IForgeMenuType.create(GeneSplicerMenu::new)
    );

    public static void register(IEventBus modBus){
        MENUS.register(modBus);
    }
}