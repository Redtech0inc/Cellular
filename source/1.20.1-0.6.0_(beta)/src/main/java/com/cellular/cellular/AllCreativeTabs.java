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
            output.accept(AllItems.HEINEKEN_BOX_ITEM.get());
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
            output.accept(AllItems.HEINEKEN.get());
        }).build()
    );

    public static final RegistryObject<CreativeModeTab> CELLULAR_INGREDIENTS_TAB = CREATIVE_MODE_TABS.register("cellular_ingredients_tab", ()->CreativeModeTab.builder()
        .icon(()->AllItems.ETHANOL.get().getDefaultInstance())
        .title(Component.literal("Cellular Ingredients"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.NUTRIENT_AGAR.get());
            output.accept(AllItems.NUTRIENT_AGAR_NUGGET.get());
            output.accept(AllItems.ETHANOL.get());
            output.accept(AllItems.DISTILLED_WATER.get());
            output.accept(AllItems.ANCIENT_RESIDUE.get());
            output.accept(AllItems.ANCIENT_ENZYMES.get());
            output.accept(AllItems.KELP_RESIN.get());
            output.accept(AllItems.RESIN_FOIL.get());
            output.accept(AllItems.CIRCUIT_BOARD.get());
            output.accept(AllItems.GLASS_ROD.get());
            output.accept(AllItems.BLACK_MOLD_PETRI_DISH.get());
            output.accept(AllItems.PSYCHEDELIC_MUSHROOM_PETRI_DISH.get());
            output.accept(AllItems.COLOR_MUSHROOM_PETRI_DISH.get());
            output.accept(AllItems.CORDYCEPS_FUNGUS_PETRI_DISH.get());
            output.accept(AllItems.LEVITATION_MUSHROOM_PETRI_DISH.get());
            output.accept(AllItems.RECALL_MUSHROOM_PETRI_DISH.get());
            output.accept(AllItems.BACTERIA_PETRI_DISH.get());
            output.accept(AllItems.CRISPR_PETRI_DISH.get());
            output.accept(AllItems.EMPTY_SPRAY.get());
        }).build()
    );

    public static final RegistryObject<CreativeModeTab> CELLULAR_EQUIPMENT_TAB = CREATIVE_MODE_TABS.register("cellular_equipment_tab", ()->CreativeModeTab.builder()
        .icon(()->AllItems.PREPARED_PETRI_DISH.get().getDefaultInstance())
        .title(Component.literal("Cellular Equipment"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.PETRI_DISH.get());
            output.accept(AllItems.PREPARED_PETRI_DISH.get());
            output.accept(AllItems.TEST_TUBE.get());
            output.accept(AllItems.BLOOD_TEST_TUBE.get());
            output.accept(AllItems.BLOOD_SAMPLE.get());
            output.accept(AllItems.ETHANOL_TEST_TUBE.get());
            output.accept(AllItems.SYRINGE.get());
            output.accept(AllItems.BLOOD_SYRINGE.get());
            output.accept(AllItems.LETHAL_INJECTION.get());
            output.accept(AllItems.POTION_SYRINGE.get());
            output.accept(AllItems.VIRAL_SPRAY.get());
            output.accept(AllItems.MEMORY_CARD.get());
            output.accept(AllItems.GENE_SEQUENCE.get());
            output.accept(AllItems.MASK.get());
            output.accept(AllItems.GLOVES.get());
            output.accept(AllItems.HANDHELD_ANALYZER.get());
        }).build()
    );

    public static final RegistryObject<CreativeModeTab> CELLULAR_MACHINES = CREATIVE_MODE_TABS.register("cellular_machines_tab", ()->CreativeModeTab.builder()
        .icon(()->AllItems.DISTILLATION_SETUP_ITEM.get().getDefaultInstance())
        .title(Component.literal("Cellular Blocks"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.DISTILLATION_SETUP_ITEM.get());
            output.accept(AllItems.FUNGI_FARM_ITEM.get());
            output.accept(AllItems.INCUBATOR_ITEM.get());
            output.accept(AllItems.STERILIZER_ITEM.get());
            output.accept(AllItems.CENTRIFUGE_ITEM.get());
            output.accept(AllItems.BASIC_ANALYZER_ITEM.get());
            output.accept(AllItems.ADVANCED_ANAlYZER_ITEM.get());
            output.accept(AllItems.GENE_SEQUENCER_ITEM.get());
            output.accept(AllItems.CRISPR_LAB_ITEM.get());
            output.accept(AllItems.GENE_SPLICER_ITEM.get());
            output.accept(AllItems.LAB_BLOCK_ITEM.get());
            output.accept(AllItems.LAB_BLOCK_COLUMN_ITEM.get());
            output.accept(AllItems.CHISELED_LAB_BLOCK_ITEM.get());
        }).build()
    );

    public static final RegistryObject<CreativeModeTab> CELLULAR_BIO_MATTER = CREATIVE_MODE_TABS.register("cellular_bio_matter", ()->CreativeModeTab.builder()
        .icon(()->AllItems.PSYCHEDELIC_MUSHROOM_ITEM.get().getDefaultInstance())
        .title(Component.literal("Cellular Bio Matter"))
        .displayItems((parameters, output)->{
            output.accept(AllItems.BLACK_MOLD_ITEM.get());
            output.accept(AllItems.PSYCHEDELIC_MUSHROOM_ITEM.get());
            output.accept(AllItems.CORDYCEPS_FUNGUS_ITEM.get());
            output.accept(AllItems.LEVITATION_MUSHROOM.get());
            output.accept(AllItems.RECALL_MUSHROOM.get());
        }).build()
    );

    public static void register(IEventBus modBus){
        CREATIVE_MODE_TABS.register(modBus);
    }
}
