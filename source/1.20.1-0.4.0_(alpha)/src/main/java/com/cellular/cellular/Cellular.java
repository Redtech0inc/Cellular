package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelScreen;
import com.cellular.cellular.commands.ContaminateCommand;
import com.cellular.cellular.commands.DiseaseTrackerCommand;
import com.cellular.cellular.commands.ModifyDiseaseCommand;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.distilling.DistillationSetup.DistillationSetupScreen;
import com.cellular.cellular.fungiFarming.FungiFarm.FungiFarmScreen;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.registries.NewRegistryEvent;
import net.minecraftforge.registries.RegistryBuilder;

import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Cellular.MODID)
public class Cellular
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "cellular";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public Cellular(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        modEventBus.addListener(this::createRegistries);

        AllBlocks.register(modEventBus);
        AllItems.register(modEventBus);
        AllBlockEntities.register(modEventBus);
        AllMobEffects.register(modEventBus);
        AllMenus.register(modEventBus);
        AllRecipeTypes.register(modEventBus);
        AllRecipeSerializers.register(modEventBus);
        Symptoms.register(modEventBus);
        DiseaseEffects.register(modEventBus);

        AllCreativeTabs.register(modEventBus);

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        LOGGER.info("<========================== {} ==========================>",Cellular.MODID);
        LOGGER.info("{} started successfully!",Cellular.MODID);
        LOGGER.info("Hello user: \"{}\".", Minecraft.getInstance().getUser().getName());
        LOGGER.info("Mod version: {}", ModList.get().getModContainerById(Cellular.MODID).map(ModContainer::getModInfo).map(IModInfo::getVersion).map(Object::toString).orElse("UNKNOWN"));
        LOGGER.info("Setup side: {}", Minecraft.getInstance().name());
        LOGGER.info("MC version: {}", Minecraft.getInstance().getLaunchedVersion());
        LOGGER.info("MC version Type: {}", Minecraft.getInstance().getVersionType());
        LOGGER.info("<========================== {} ==========================>",Cellular.MODID);

        //CellularNetwork.HeatLevelPacketNetwork.register(); //don't need this anymore as i don't use this packet currently
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        /*if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS)
            event.accept(EXAMPLE_BLOCK_ITEM);*/
    }

    private void createRegistries(NewRegistryEvent event){
        event.create(new RegistryBuilder<Symptom>()
            .setName(CellularRegistries.DISEASE_SYMPTOM.location())
        );

        event.create(new RegistryBuilder<DiseaseEffect>()
            .setName(CellularRegistries.DISEASE_EFFECT.location())
        );
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            // Some client setup code
        }

        @SubscribeEvent
        public static void onRegisterScreens(FMLClientSetupEvent event){
            MenuScreens.register(AllMenus.BREWING_BARREL_MENU.get(), BrewingBarrelScreen::new);
            MenuScreens.register(AllMenus.DISTILLATION_SETUP_MENU.get(), DistillationSetupScreen::new);
            MenuScreens.register(AllMenus.FUNGI_FARM_MENU.get(), FungiFarmScreen::new);
        }
    }

    @Mod.EventBusSubscriber(modid = Cellular.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents{

        /*@SubscribeEvent
        public static void onServerStarting(ServerStartedEvent event){
            ModifyDiseaseCommand.initCache(event.getServer());
        }*/

        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event){
            CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
            ModifyDiseaseCommand.register(dispatcher);
            DiseaseTrackerCommand.register(dispatcher);
            ContaminateCommand.register(dispatcher);
        }
    }
}
