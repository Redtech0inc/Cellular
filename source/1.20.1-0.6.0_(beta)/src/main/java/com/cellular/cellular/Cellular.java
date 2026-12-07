package com.cellular.cellular;

import com.cellular.cellular.brewing.BrewingBarrel.BrewingBarrelScreen;
import com.cellular.cellular.commands.ContaminateCommand;
import com.cellular.cellular.commands.DiseaseAttributeCommand;
import com.cellular.cellular.commands.DiseaseTrackerCommand;
import com.cellular.cellular.commands.InfectionCommand;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.SymptomSpreadType;
import com.cellular.cellular.disease.attributes.FloatAttribute;
import com.cellular.cellular.disease.attributes.IntegerAttribute;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.spreadTypes.SymptomSpreadTypes;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.essentials.AnalyzerGUI;
import com.cellular.cellular.events.BehaviourAttributeEvent;
import com.cellular.cellular.events.BehaviourAttributeEvent.BehaviourAttributeInitEvent;
import com.cellular.cellular.events.disease.DiseaseEventController;
import com.cellular.cellular.events.disease.DiseaseTickEvent;
import com.cellular.cellular.events.disease.MutationEvent;
import com.cellular.cellular.events.disease.PassiveEffectTickEvent;
import com.cellular.cellular.events.disease.SpreadEvent;
import com.cellular.cellular.fungi.FungiFarm.FungiFarmScreen;
import com.cellular.cellular.helpers.CellularArmorModel;
import com.cellular.cellular.helpers.MachineUtils.JsonContainer;
import com.cellular.cellular.helpers.MachineUtils.WeightedMachineOutput.WeightedJsonReader;
import com.cellular.cellular.helpers.MachineUtils.WeightedMachineOutput.WeightedTable;
import com.cellular.cellular.machines.Centrifuge.CentrifugeScreen;
import com.cellular.cellular.machines.CrisprLab.CrisprLabScreen;
import com.cellular.cellular.machines.DistillationSetup.DistillationSetupScreen;
import com.cellular.cellular.machines.GeneSequencer.GeneSequencerScreen;
import com.cellular.cellular.machines.GeneSplicer.GeneSplicerScreen;
import com.cellular.cellular.machines.Incubator.IncubatorScreen;
import com.cellular.cellular.machines.Sterilizer.SterilizerScreen;
import com.cellular.cellular.network.CellularNetwork;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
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

    private final long startTime;

    public Cellular(FMLJavaModLoadingContext context)
    {
        startTime = System.currentTimeMillis();

        //register all global Disease Event !Classes!
        DiseaseEventController.createEventListenerPool(DiseaseTickEvent.class);
        DiseaseEventController.createEventListenerPool(PassiveEffectTickEvent.class);
        DiseaseEventController.createEventListenerPool(SpreadEvent.class);
        DiseaseEventController.createEventListenerPool(MutationEvent.class);

        IEventBus modEventBus = context.getModEventBus();

        modEventBus.addListener(this::createRegistries);

        //NATIVE MINECRAFT STUFF
        AllBlocks.register(modEventBus);
        AllItems.register(modEventBus);
        AllBlockEntities.register(modEventBus);
        AllMobEffects.register(modEventBus);
        AllMenus.register(modEventBus);
        AllRecipeTypes.register(modEventBus);
        AllRecipeSerializers.register(modEventBus);

        //MY STUFF
        DiseaseTypes.register(modEventBus);
        SymptomSpreadTypes.register(modEventBus);
        Symptoms.register(modEventBus);
        DiseaseEffects.register(modEventBus);

        //CREATIVE TABS
        AllCreativeTabs.register(modEventBus);

        //register the network hooks so they exists
        CellularNetwork.registerAll();

        // Register the commonSetup method for mod loading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in
        MinecraftForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        // modEventBus.addListener(this::addCreative);

        // Register our mod's ForgeConfigSpec so that Forge can create and load the config file for us
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        //register this class to the BehaviourAttributeEvent
        BehaviourAttributeEvent.registerEventListenerProvider(this);
    }

    @BehaviourAttributeInitEvent
    public static void onBehaviourAttributeInit(BehaviourAttributeEvent.Event event){
        event.registerAttribute(new IntegerAttribute(1, 1, "activity",false, true)); //special Tick random chance multiplier
        event.registerAttribute(new IntegerAttribute(1, 1, "mutation_amount",false, true)); //this dictates the multiplier given when mutating
        event.registerAttribute(new FloatAttribute(0.25f, 0f, "mutation_chance_modifier",false, true)); //a percentages of success on mutation attempt
        event.registerAttribute(new FloatAttribute(0.5f, 0f, "spread_chance_modifier", false, true)); //a percentage of spread on spread attempt
        event.registerAttribute(new FloatAttribute(1f, 0f, "incubation_time_multiplier", false, false)); //a multiplier for the time it takes to see symptoms and effects do something

        //these don't change via mutation, only change when modified by code/nbt data/command
        event.registerAttribute(new IntegerAttribute(4, 4, "mutate_symptom_weight",false, true)); //weight on mutating a symptom
        event.registerAttribute(new IntegerAttribute(4, 4, "mutate_effect_weight",false, true)); //weight on mutating a disease effect
        event.registerAttribute(new IntegerAttribute(2, 2, "mutate_attribute_weight",false, true)); //weight on mutating an attribute
    }
    
    /*tests:
    @DiseaseEventSubscriber(priority = 50)
    public static void onSpread(SpreadEvent event){
        LOGGER.info("{}(called {}) owner:{} effected- entities:{} items:{}",event.toString(),event.getGameTick(),event.getOwner(),event.getAffectedEntities(),event.getAffectedItems());
    }

    @DiseaseEventSubscriber(priority = 25)
    public static void onSpread2(SpreadEvent event){
        LOGGER.info("{}(called {}) owner:{} effected- entities:{} items:{}",event.toString(),event.getGameTick(),event.getOwner(),event.getAffectedEntities(),event.getAffectedItems());
    }

    @DiseaseEventSubscriber
    public static void onMutation(MutationEvent event){
        LOGGER.info("{}(called {}) mutator:{} multiplier:{} component/attribute:{}/{}",event.toString(),event.getGameTick(),event.getMutator(),event.getMutationMultiplier(),event.getMutatedComponentOrNull(),event.getMutatedAttributeOrNull());
    }

    @DiseaseEventSubscriber
    public static void onPassiveEffectTick(PassiveEffectTickEvent event){
        LOGGER.info("{}(called {}) effect:{} context:{}",event.toString(),event.getGameTick(),event.getEffect(),event.getContext());
    }
    */

    private void commonSetup(final FMLCommonSetupEvent event) {

        final Minecraft mc = Minecraft.getInstance();

        //Add all the custom behaviour for dispensers regarding my stuff
        AllDispenserBehaviors.bootStrap();

        //Add all custom behaviour for the syringe
        AllSyringeBehaviour.bootStrap();

        //register what attributes do what during mutation
        AllMutationRegistration.bootStrap();

        //do all incubator bootStrap actions
        MachineBootStrap.bootStrap();

        LOGGER.info("<========================== {} ==========================>",MODID);
        LOGGER.info("{} started successfully!",MODID);
        LOGGER.info("Hello user: \"{}\".", mc.getUser().getName());
        LOGGER.info("Mod version: {}", ModList.get().getModContainerById(MODID).map(ModContainer::getModInfo).map(IModInfo::getVersion).map(Object::toString).orElse("UNKNOWN"));
        LOGGER.info("Setup side: {}", mc.name());
        LOGGER.info("MC version: {}", mc.getLaunchedVersion());
        LOGGER.info("MC version Type: {}", mc.getVersionType());
        LOGGER.info("EVENTS:");

        //register this class as a DiseaseEvent listener provider
        //DiseaseEventController.registerListenerClass(Cellular.class);

        //fire BehaviourAttributeEvent
        BehaviourAttributeEvent.fire();

        long endTime = System.currentTimeMillis();
        
        LOGGER.info("Finished setup phase in: {} ms",endTime-startTime);
        LOGGER.info("START-EPOCH : {} ms", startTime);
        LOGGER.info("END  -EPOCH : {} ms", endTime);
        LOGGER.info("<========================== {} ==========================>",MODID);
    }

    // Add the example block item to the building blocks tab
    /*private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS)
            event.accept(EXAMPLE_BLOCK_ITEM);
    }*/

    private void createRegistries(NewRegistryEvent event){
        DiseaseTypes.DISEASE_TYPES_REGISTRY.set(
            event.create(new RegistryBuilder<DiseaseType>()
                .setName(CellularRegistries.DISEASE_TYPES.location())
            )
        );

        SymptomSpreadTypes.SPREAD_TYPES_REGISTRY.set(
            event.create(new RegistryBuilder<SymptomSpreadType>()
                .setName(CellularRegistries.SYMPTOM_SPREAD_TYPES.location())
            )
        );

        Symptoms.DISEASE_SYMPTOMS_REGISTRY.set(
            event.create(new RegistryBuilder<Symptom>()
                .setName(CellularRegistries.DISEASE_SYMPTOMS.location())
            )
        );

        DiseaseEffects.DISEASE_EFFECTS_REGISTRY.set(
            event.create(new RegistryBuilder<DiseaseEffect>()
                .setName(CellularRegistries.DISEASE_EFFECTS.location())
            )
        );
    }

    /*@SubscribeEvent
    public void onServerStarting(ServerStartingEvent event){}*/

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            onRegisterScreens(event);
        }

        public static void onRegisterScreens(FMLClientSetupEvent event){
            MenuScreens.register(AllMenus.BREWING_BARREL_MENU.get(), BrewingBarrelScreen::new);
            MenuScreens.register(AllMenus.DISTILLATION_SETUP_MENU.get(), DistillationSetupScreen::new);
            MenuScreens.register(AllMenus.FUNGI_FARM_MENU.get(), FungiFarmScreen::new);
            MenuScreens.register(AllMenus.INCUBATOR_MENU.get(), IncubatorScreen::new);
            MenuScreens.register(AllMenus.STERILIZER_MENU.get(), SterilizerScreen::new);
            MenuScreens.register(AllMenus.CENTRIFUGE_MENU.get(), CentrifugeScreen::new);
            MenuScreens.register(AllMenus.BASIC_ANALYZER_MENU.get(), AnalyzerGUI.BasicAnalyzerScreen::new);
            MenuScreens.register(AllMenus.ADVANCED_ANALYZER_MENU.get(), AnalyzerGUI.AdvancedAnalyzerScreen::new);
            MenuScreens.register(AllMenus.HANDHELD_ANALYZER_MENU.get(), AnalyzerGUI.AdvancedAnalyzerScreen::new);
            MenuScreens.register(AllMenus.GENE_SEQUENCER_MENU.get(), GeneSequencerScreen::new);
            MenuScreens.register(AllMenus.CRISPR_LAB_MENU.get(), CrisprLabScreen::new);
            MenuScreens.register(AllMenus.GENE_SPLICER_MENU.get(), GeneSplicerScreen::new);
        }

        @SubscribeEvent
        public static void registerItemColors(RegisterColorHandlersEvent.Item event){
            event.register(
                (stack, tintIndex)->{
                    if(tintIndex != 1) return -1;
                    CompoundTag tag = stack.getTag();
                    if(tag == null) return -1;
                    return tag.contains("Color", Tag.TAG_INT) ? tag.getInt("Color") : -1;
                },
                AllItems.COLOR_MUSHROOM_PETRI_DISH.get()
            );

            event.register(
                (stack, tintIndex)->{
                    if(tintIndex != 1) return -1;
                    return PotionUtils.getColor(stack);
                },
                AllItems.POTION_SYRINGE.get()
            );

            event.register(
                (stack, tintIndex)->{
                    if(tintIndex != 1) return -1;
                    CompoundTag tag = stack.getTag();
                    if(tag == null) return -1;
                    return tag.contains("Color", Tag.TAG_INT) ? tag.getInt("Color") : -1;
                },
                AllItems.BACTERIA_PETRI_DISH.get()
            );

            event.register(
                (stack, tintIndex)->{
                    if(tintIndex != 1) return -1;
                    CompoundTag tag = stack.getTag();
                    if(tag == null) return -1;
                    return tag.contains("Color", Tag.TAG_INT) ? tag.getInt("Color") : -1;
                },
                AllItems.CRISPR_PETRI_DISH.get()
            );
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(RegisterLayerDefinitions event){
            event.registerLayerDefinition(
                CellularArmorModel.LAYER,
                CellularArmorModel::createBodyLayer
            );
            /*event.registerLayerDefinition(
                CellularArmorModelSlim.LAYER,
                CellularArmorModelSlim::createBodyLayer
            );*/
        }

        /*@SubscribeEvent
        public static void addLayers(EntityRenderersEvent.AddLayers event){
            for(String skin: event.getSkins()){
                LivingEntityRenderer<?, ?> renderer = event.getSkin(skin);

                if(renderer instanceof PlayerRenderer playerRenderer){
                    playerRenderer.addLayer(new RenderUtils.MaskLayer(playerRenderer));
                }
            }
        }*/
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents{
        public static final JsonContainer<WeightedTable> FUNGI_FARM_TABLE = new JsonContainer<>();

        @SubscribeEvent
        public static void addReloadListener(AddReloadListenerEvent event){
            WeightedJsonReader fungiReader = new WeightedJsonReader();
            event.addListener(fungiReader);
            FUNGI_FARM_TABLE.set(fungiReader);
        }

        /*@SubscribeEvent
        public static void onServerStarting(ServerStartedEvent event){
            ModifyDiseaseCommand.initCache(event.getServer());
        }*/

        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event){
            CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
            InfectionCommand.register(dispatcher);
            DiseaseTrackerCommand.register(dispatcher);
            ContaminateCommand.register(dispatcher);
            DiseaseAttributeCommand.register(dispatcher);
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ForgeClientEvents{

        private static boolean loadedShader = false;

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event){
            reverseControls(event);
            shaderApply(event);
        }

        private static void reverseControls(TickEvent.ClientTickEvent event){
            if(event.phase != TickEvent.Phase.END) return;
            //LOGGER.info("Event ticked!");

            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if(player == null) return;
            MobEffectInstance psychicPerception = player.getEffect(AllMobEffects.PSYCHIC_PERCEPTION.get());
            if(psychicPerception == null) return;
            int amplifier = psychicPerception.getAmplifier();

            Input input = player.input;

            Vec3 look = player.getViewVector(1.0F);
            Vec3 right = look.cross(new Vec3(0, 1, 0));

            //LOGGER.info("before {}",input.forwardImpulse, input.leftImpulse);

            double speed = mc.options.keySprint.isDown() ? 0.5 : 0.35;

            double forward = -input.forwardImpulse;
            double strafe = input.leftImpulse*0.9;

            Vec3 motion = look.scale(forward * speed).add(right.scale(strafe * speed));
            if(amplifier>1) {
                double randomNum = mc.level.getRandom().nextInt(1, amplifier)*0.25*(mc.level.getRandom().nextBoolean()?-1:1);
                motion = motion.add(motion.z*randomNum,0,motion.x*randomNum);
            }

            //LOGGER.info("after {}", motion);

            player.setDeltaMovement(
                motion.x,
                player.getDeltaMovement().y,
                motion.z
            );
        }

        //shader is brocken just like it broke me. F**K SHADERS!
        private static void shaderApply(TickEvent.ClientTickEvent event){
            if (event.phase != TickEvent.Phase.END) return;

            Minecraft mc = Minecraft.getInstance();
            if(mc.player == null) return;

            LocalPlayer player = mc.player;

            if(!player.hasEffect(AllMobEffects.PSYCHIC_PERCEPTION.get())) {
                if(loadedShader) {
                    mc.gameRenderer.shutdownEffect();
                    loadedShader = false;
                }
                return;
            }

            if(mc.gameRenderer.currentEffect() == null){
                mc.gameRenderer.loadEffect(
                    ResourceLocation.fromNamespaceAndPath("minecraft", "shaders/post/wobble.json")
                );

                loadedShader = true;
            }
        }
    }
}
