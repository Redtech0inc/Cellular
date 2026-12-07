package com.cellular.cellular;

import com.cellular.cellular.bacteria.BacteriaPetriDish;
import com.cellular.cellular.bacteria.CrisprCas;
import com.cellular.cellular.brewing.BrewedItem;
import com.cellular.cellular.brewing.BrewedItem.BeverageBehaviour;
import com.cellular.cellular.brewing.BrewedItem.DrinkingResult;
import com.cellular.cellular.essentials.BloodTestTube;
import com.cellular.cellular.essentials.GeneSequence;
import com.cellular.cellular.essentials.Gloves;
import com.cellular.cellular.essentials.HandheldAnalyzer;
import com.cellular.cellular.essentials.Mask;
import com.cellular.cellular.essentials.PetriDish;
import com.cellular.cellular.essentials.PotionSyringe;
import com.cellular.cellular.essentials.Syringe;
import com.cellular.cellular.essentials.ViralSpray;
import com.cellular.cellular.fungi.black_mold.BlackMoldItem;
import com.cellular.cellular.fungi.color_mushroom.ColorMushroomItem;
import com.cellular.cellular.fungi.cordyceps_fungus.CordycepsFungusItem;
import com.cellular.cellular.fungi.levitating_mushroom.LevitationMushroom;
import com.cellular.cellular.fungi.levitating_mushroom.LevitationMushroomItem;
import com.cellular.cellular.fungi.psychedelic_mushroom.PsychedelicMushroomItem;
import com.cellular.cellular.fungi.recall_mushroom.RecallMushroom;
import com.cellular.cellular.fungi.recall_mushroom.RecallMushroomItem;
import com.cellular.cellular.helpers.SyringeItem;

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

    public static final RegistryObject<Item> APPLE_CIDER = ITEMS.register("apple_cidre", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 2, null, BeverageBehaviour.CIDRE));

    public static final RegistryObject<Item> GOLDEN_APPLE_CIDER = ITEMS.register("golden_apple_cidre", ()-> new BrewedItem(new Item.Properties(),
        4,
        0.3f,
        2,
        (level,entity,stack)->{
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION,400,2,false,false));
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,6000,3,false,false));
            return new BrewedItem.DrinkingResult(0,0);
        },
        BeverageBehaviour.CIDRE, BeverageBehaviour.PRESTIGE
    ));

    public static final RegistryObject<Item> VODKA = ITEMS.register("vodka", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 6, null, BeverageBehaviour.VODKA));

    public static final RegistryObject<Item> CARROT_SCHNAPPS = ITEMS.register("carrot_schnapps", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 4, null, BeverageBehaviour.VODKA));

    public static final RegistryObject<Item> INFERNAL_ALE = ITEMS.register("infernal_ale", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 6, null, BeverageBehaviour.NETHER));

    public static final RegistryObject<Item> BRINE_MEAD = ITEMS.register("brine_mead", ()-> new BrewedItem(new Item.Properties(), 4, 0.3f, 5, null, BeverageBehaviour.SEA));

    public static final RegistryObject<Item> HEINEKEN = ITEMS.register("heineken", ()->new BrewedItem(new Item.Properties(), 4, 0.3f, 0, null, BeverageBehaviour.BEER));
    
    public static final RegistryObject<Item> GOLDEN_HEINEKEN = ITEMS.register("golden_heineken", ()->new BrewedItem(new Item.Properties().fireResistant(), 999, 1f, 64, (level, entity, itemStack)->{
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80400, 255));
        entity.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 80400, 255));
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80400, 255));
        entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 80400, 255));
        entity.addEffect(new MobEffectInstance(AllMobEffects.PSYCHIC_PERCEPTION.get(), 80400, 255));
        entity.addEffect(new MobEffectInstance(AllMobEffects.DRUNK.get(), 80400, 255));
        return new DrinkingResult(1, 1);
    }, BeverageBehaviour.PRESTIGE));

    //END OF ALCOHOLS

    //MACHINES

    public static final RegistryObject<Item> BREWING_BARREL_ITEM = ITEMS.register("brewing_barrel", ()->new BlockItem(AllBlocks.BREWING_BARREL.get(), new Item.Properties()));

    public static final RegistryObject<Item> DISTILLATION_SETUP_ITEM = ITEMS.register("distillation_setup", ()->new BlockItem(AllBlocks.DISTILLATION_SETUP.get(), new Item.Properties()));

    public static final RegistryObject<Item> FUNGI_FARM_ITEM = ITEMS.register("fungi_farm", ()->new BlockItem(AllBlocks.FUNGI_FARM.get(), new Item.Properties()));

    public static final RegistryObject<Item> INCUBATOR_ITEM = ITEMS.register("incubator", ()->new BlockItem(AllBlocks.INCUBATOR.get(), new Item.Properties()));

    public static final RegistryObject<Item> STERILIZER_ITEM = ITEMS.register("sterilizer", ()->new BlockItem(AllBlocks.STERILIZER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CENTRIFUGE_ITEM = ITEMS.register("centrifuge", ()->new BlockItem(AllBlocks.CENTRIFUGE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BASIC_ANALYZER_ITEM = ITEMS.register("basic_analyzer", ()->new BlockItem(AllBlocks.BASIC_ANALYZER.get(), new Item.Properties()));

    public static final RegistryObject<Item> ADVANCED_ANAlYZER_ITEM = ITEMS.register("advanced_analyzer", ()->new BlockItem(AllBlocks.ADVANCED_ANALYZER.get(), new Item.Properties()));

    public static final RegistryObject<Item> GENE_SEQUENCER_ITEM = ITEMS.register("gene_sequencer", ()->new BlockItem(AllBlocks.GENE_SEQUENCER.get(), new Item.Properties()));

    public static final RegistryObject<Item> CRISPR_LAB_ITEM = ITEMS.register("crispr_lab", ()->new BlockItem(AllBlocks.CRISPR_LAB.get(), new Item.Properties()));

    public static final RegistryObject<Item> GENE_SPLICER_ITEM = ITEMS.register("gene_splicer", ()-> new BlockItem(AllBlocks.GENE_SPLICER.get(), new Item.Properties()));
    //BIO MATTER

    public static final RegistryObject<Item> BLACK_MOLD_ITEM = ITEMS.register("black_mold", ()->new BlockItem(
        AllBlocks.BLACK_MOLD.get(),
        new Item.Properties()
    ));

    public static final RegistryObject<Item> PSYCHEDELIC_MUSHROOM_ITEM = ITEMS.register("psychedelic_mushroom", ()->new BlockItem(
        AllBlocks.PSYCHEDELIC_MUSHROOM.get(),
        new Item.Properties()
    ));

    public static final RegistryObject<Item> CORDYCEPS_FUNGUS_ITEM = ITEMS.register("cordyceps_fungus", ()->new BlockItem(
        AllBlocks.CORDYCEPS_FUNGUS.get(),
        new Item.Properties()
    ));

    public static final RegistryObject<Item> LEVITATION_MUSHROOM = ITEMS.register("levitation_mushroom", ()->new LevitationMushroom(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> RECALL_MUSHROOM = ITEMS.register("recall_mushroom", ()->new RecallMushroomItem(new Item.Properties()
        .stacksTo(16)
        .food(new FoodProperties.Builder()
            .fast()
            .alwaysEat()
            .build()
        )
    ));

    //INGREDIENTS

    public static final RegistryObject<Item> NUTRIENT_AGAR = ITEMS.register("nutrient_agar", ()-> new Item(new Item.Properties()
        .food(new FoodProperties.Builder()
            .nutrition(4)
            .saturationMod(0.2f)
            .build()
        )
    ));

    public static final RegistryObject<Item> NUTRIENT_AGAR_NUGGET = ITEMS.register("nutrient_agar_nugget", ()-> new Item(new Item.Properties()
        .food(new FoodProperties.Builder()
            .nutrition(1)
            .saturationMod(0.5f)
            .fast()
            .build()
        )
    ));

    public static final RegistryObject<Item> ETHANOL = ITEMS.register("ethanol", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> DISTILLED_WATER = ITEMS.register("distilled_water", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> KELP_RESIN = ITEMS.register("kelp_resin", ()->new Item(new Item.Properties()
        .food(new FoodProperties.Builder()
            .nutrition(1)
            .saturationMod(0.15f)
            .fast()
            .build()
        )
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> RESIN_FOIL = ITEMS.register("resin_foil", ()->new Item(new Item.Properties()
        .food(new FoodProperties.Builder()
            .nutrition(1)
            .saturationMod(0.01f)
            .fast()
            .build()
        )
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> CIRCUIT_BOARD = ITEMS.register("circuit_board", ()->new Item(new Item.Properties()));

    public static final RegistryObject<Item> GLASS_ROD = ITEMS.register("glass_rod", ()->new Item(new Item.Properties()));

    public static final RegistryObject<Item> BLACK_MOLD_PETRI_DISH = ITEMS.register("black_mold_petri_dish", ()->new BlackMoldItem(new Item.Properties()
        .stacksTo(1)
        .durability(5)
        .defaultDurability(5)
        .setNoRepair()
    ));

    public static final RegistryObject<Item> PSYCHEDELIC_MUSHROOM_PETRI_DISH = ITEMS.register("psychedelic_mushroom_petri_dish", ()->new PsychedelicMushroomItem(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> COLOR_MUSHROOM_PETRI_DISH = ITEMS.register("color_mushroom_petri_dish", ()->new ColorMushroomItem(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> CORDYCEPS_FUNGUS_PETRI_DISH = ITEMS.register("cordyceps_fungus_petri_dish", ()->new CordycepsFungusItem(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> LEVITATION_MUSHROOM_PETRI_DISH = ITEMS.register("levitation_mushroom_petri_dish", ()->new LevitationMushroomItem(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> RECALL_MUSHROOM_PETRI_DISH = ITEMS.register("recall_mushroom_petri_dish", ()->new RecallMushroom(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> BACTERIA_PETRI_DISH = ITEMS.register("bacteria_petri_dish", ()->new BacteriaPetriDish(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> EMPTY_SPRAY = ITEMS.register("empty_spray", ()->new Item(new Item.Properties()
        .stacksTo(8)
    ));

    public static final RegistryObject<Item> CRISPR_PETRI_DISH = ITEMS.register("crispr_petri_dish", ()->new CrisprCas(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> ANCIENT_RESIDUE = ITEMS.register("ancient_residue", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> ANCIENT_ENZYMES = ITEMS.register("ancient_enzymes", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    //EQUIPMENT

    public static final RegistryObject<Item> PETRI_DISH = ITEMS.register("petri_dish", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> PREPARED_PETRI_DISH = ITEMS.register("prepared_petri_dish", ()->new PetriDish(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> TEST_TUBE = ITEMS.register("test_tube", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> BLOOD_TEST_TUBE = ITEMS.register("blood_test_tube", ()->new BloodTestTube(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> BLOOD_SAMPLE = ITEMS.register("blood_sample", ()->new BloodTestTube(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> ETHANOL_TEST_TUBE = ITEMS.register("ethanol_test_tube", ()->new Item(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> SYRINGE = ITEMS.register("syringe", ()->new Syringe(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> BLOOD_SYRINGE = ITEMS.register("blood_syringe", ()->new SyringeItem(new Item.Properties()
        .stacksTo(1),
        AllSyringeBehaviour.BLOOD_SYRINGE
    ));

    public static final RegistryObject<Item> LETHAL_INJECTION = ITEMS.register("lethal_injection", ()->new SyringeItem(new Item.Properties()
        .stacksTo(1),
        AllSyringeBehaviour.LETHAL_INJECTION
    ));

    public static final RegistryObject<Item> POTION_SYRINGE = ITEMS.register("potion_syringe", ()->new PotionSyringe(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> HANDHELD_ANALYZER = ITEMS.register("handheld_analyzer", ()->new HandheldAnalyzer(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> MASK = ITEMS.register("mask", ()->new Mask(new Item.Properties()
        .durability(100)
    ));

    public static final RegistryObject<Item> GLOVES = ITEMS.register("gloves", ()->new Gloves(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> MEMORY_CARD = ITEMS.register("memory_card", ()->new Item(new Item.Properties()
        .stacksTo(16)
    ));

    public static final RegistryObject<Item> GENE_SEQUENCE = ITEMS.register("gene_sequence", ()->new GeneSequence(new Item.Properties()
        .stacksTo(1)
    ));

    public static final RegistryObject<Item> VIRAL_SPRAY = ITEMS.register("viral_spray", ()->new ViralSpray(new Item.Properties()
        .stacksTo(1)
        .durability(10)
        .setNoRepair()
    ));

    //BUILDING BLOCK ITEMS

    public static final RegistryObject<Item> LAB_BLOCK_ITEM = ITEMS.register("lab_block", ()->new BlockItem(AllBlocks.LAB_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> LAB_BLOCK_COLUMN_ITEM = ITEMS.register("lab_block_column", ()->new BlockItem(AllBlocks.LAB_BLOCK_COLUMN.get(), new Item.Properties()));

    public static final RegistryObject<Item> CHISELED_LAB_BLOCK_ITEM = ITEMS.register("chiseled_lab_block", ()->new BlockItem(AllBlocks.CHISELED_LAB_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> HEINEKEN_BOX_ITEM = ITEMS.register("heineken_box", ()->new BlockItem(
        AllBlocks.HEINEKEN_BOX.get(),
        new Item.Properties()
        .fireResistant()
    ));

    public static void register(IEventBus modBus){
        ITEMS.register(modBus);
    }
}