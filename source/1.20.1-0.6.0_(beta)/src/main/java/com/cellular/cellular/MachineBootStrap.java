package com.cellular.cellular;

import com.cellular.cellular.disease.attributes.FloatAttribute;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;
import com.cellular.cellular.disease.effects.DiseaseEffects;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.essentials.AnalyzerGUI;
import com.cellular.cellular.essentials.AnalyzerGUI.AttributeDisplayInfo;
import com.cellular.cellular.helpers.DiseaseGenerationContext;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.machines.Centrifuge.CentrifugeEntity;
import com.cellular.cellular.machines.GeneSplicer.GeneSplicerEntity;
import com.cellular.cellular.machines.Incubator.IncubatorEntity;
import com.cellular.cellular.gene_splicer_recipes.EthanolBioSynthesis;
import com.cellular.cellular.gene_splicer_recipes.ComponentAdding;
import com.cellular.cellular.gene_splicer_recipes.SimpleBioSynthesis;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class MachineBootStrap {
    
    public static void bootStrap(){
        DiseaseGenerationContext dishCtx = new DiseaseGenerationContext(AllItems.BACTERIA_PETRI_DISH.get(), 1, 2, (output, random)->{
            CompoundTag outputTag = output.getOrCreateTag();
            outputTag.putInt("Color", Helpers.getRandomColor(random));
            output.setTag(outputTag);
        });

        dishCtx.addType(DiseaseTypes.BACTERIA.get());

        DiseaseGenerationContext bloodCtx = new DiseaseGenerationContext(AllItems.BLOOD_TEST_TUBE.get(), 1, 2, (output,random)->{});
        
        bloodCtx.addType(DiseaseTypes.BACTERIA.get());
        bloodCtx.addType(DiseaseTypes.VIRUS.get());

        IncubatorEntity.addDiseaseGenerationContext(AllItems.PREPARED_PETRI_DISH.get(),dishCtx);
        IncubatorEntity.addDiseaseGenerationContext(AllItems.BLOOD_TEST_TUBE.get(),bloodCtx);

        CentrifugeEntity.registerItemCentrifugingAction(AllItems.BLOOD_TEST_TUBE.get(), testTube->{
            CompoundTag testTubeTag = testTube.getTag();

            ItemStack sample = new ItemStack(AllItems.BLOOD_SAMPLE.get());

            ListTag testTubeDiseases = SyringeItem.getDiseaseListTagOrNull(testTube);

            if(testTubeTag != null && testTubeDiseases != null){
                SyringeItem.setDiseasesListTag(sample, testTubeDiseases);
            }

            return sample;
        });

        AnalyzerGUI.registerDisplayableAttribute(
            "activity",
            (a,g)->AnalyzerGUI.NUMERIC_ATTRIBUTE_DISPLAY_CODE.apply(a, Component.translatable("disease.attribute.cellular.acitvity").withStyle(ChatFormatting.YELLOW))
        );

        AnalyzerGUI.registerDisplayableAttribute(
            "mutation_amount",
            (a,g)->AnalyzerGUI.NUMERIC_ATTRIBUTE_DISPLAY_CODE.apply(a, Component.translatable("disease.attribute.cellular.mutation_amount").withStyle(ChatFormatting.BLUE))
        );

        AnalyzerGUI.registerDisplayableAttribute(
            "mutation_chance_modifier",
            (a,g)->{
                FloatAttribute attribute = (FloatAttribute)a;
                int percentage = (int)(attribute.get()*100.0f);
                return new AttributeDisplayInfo(Component.translatable("disease.attribute.cellular.mutation_chance_modifier").withStyle(ChatFormatting.GOLD), Component.literal(percentage+"%"));
            }
        );

        AnalyzerGUI.registerDisplayableAttribute(
            "spread_chance_modifier",
            (a,g)->{
                FloatAttribute attribute = (FloatAttribute)a;
                int percentage = (int)(attribute.get()*100.0f);
                return new AttributeDisplayInfo(Component.translatable("disease.attribute.cellular.spread_chance_modifier").withStyle(ChatFormatting.GREEN), Component.literal(percentage+"%"));
            }
        );

        AnalyzerGUI.registerDisplayableAttribute(
            "incubation_time_multiplier",
            (a,g)->{
                FloatAttribute attribute = (FloatAttribute)a;
                return new AttributeDisplayInfo(Component.translatable("disease.attribute.cellular.incubation_time_multiplier").withStyle(ChatFormatting.AQUA), Component.literal(attribute.toString()+"x"));
            }
        );

        ComponentAdding.registerSequenceID(Symptoms.COUGHING.getId(), 600);
        ComponentAdding.registerSequenceID(Symptoms.SNEEZING.getId(), 600);

        ComponentAdding.registerSequenceID(DiseaseEffects.BIO_MARKER.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.BLOATEDNESS.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.BREWER_SYNDROME.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.CARDIAC_ARREST.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.FLASH_HUNGER.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.LIGHT_MINDED.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.PERMANENT_BLINDNESS.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.PSYCHOSIS.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.SPEED_REGENERATION.getId(), 600);
        ComponentAdding.registerSequenceID(DiseaseEffects.TOUGH_SKIN.getId(), 600);

        GeneSplicerEntity.registerRecipe(new SimpleBioSynthesis());
        GeneSplicerEntity.registerRecipe(new EthanolBioSynthesis());
        GeneSplicerEntity.registerRecipe(new ComponentAdding());
    }
}