package com.cellular.cellular.gene_splicer_recipes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.NotNull;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseCarrier;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.symptoms.Symptoms;
import com.cellular.cellular.essentials.GeneSequence;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.machines.GeneSplicerRecipe;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.IForgeRegistry;

public class ComponentAdding extends GeneSplicerRecipe {
    private static Map<ResourceLocation,Integer> diseaseComponentTimes = new HashMap<>();

    @Override
    public boolean requiredTemp(GeneSplicerSlot slot) {
        switch (slot) {
            case INPUT:
                return true;
            default:
                return false;
        }
    }

    public static void registerSequenceID(ResourceLocation id, int maxProgress){
        if(id == null){
            Cellular.LOGGER.warn("cannot register null gene sequence");
            return;
        }else if(diseaseComponentTimes.containsKey(id)){
            Cellular.LOGGER.warn("{} is already a registered gene sequence",id);
            return;
        }else if(maxProgress < 1){
            Cellular.LOGGER.warn("given max progress cannot be smaller than 1");
        }

        diseaseComponentTimes.put(id, maxProgress);
    }

    @Override
    public @NotNull int getMaxProgress(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        CompoundTag tag = modifierStack.getTag();
        if(tag==null) return -1;

        ResourceLocation id = ResourceLocation.tryParse(
            tag.getString(GeneSequence.SEQUENCE_TAG_NAME)
        );

        return diseaseComponentTimes.getOrDefault(id, -1);
    }

    @Override
    public @NotNull Item getOutputItem(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        return inputStack.getItem();
    }

    @Override
    public boolean matches(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        Item item = inputStack.getItem();

        if(!(item instanceof DiseaseCarrier diseaseCarrier)) return false;

        if(!modifierStack.is(AllItems.GENE_SEQUENCE.get()) || !nutrientStack.is(AllItems.ANCIENT_ENZYMES.get())) return false;

        if(!diseaseCarrier.hasDisease(modifierStack)) return false;

        CompoundTag tag = modifierStack.getTag();
        if(tag==null) return false;

        ResourceLocation id = ResourceLocation.tryParse(
            tag.getString(GeneSequence.SEQUENCE_TAG_NAME)
        );

        return diseaseComponentTimes.containsKey(id);
    }

    @Override
    public @NotNull ItemStack assemble(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        ListTag diseases = SyringeItem.getDiseaseListTagOrNull(inputStack);
        if(diseases == null) return inputStack;

        CompoundTag tag = modifierStack.getTag();
        if(tag==null) return inputStack;

        ResourceLocation id = ResourceLocation.tryParse(
            tag.getString(GeneSequence.SEQUENCE_TAG_NAME)
        );
        if(id==null) return inputStack;

        final IForgeRegistry<Symptom> symptomRegistry = Symptoms.DISEASE_SYMPTOMS_REGISTRY.getOrThrow();

        diseases.forEach(dTag->{
            if(!(dTag instanceof CompoundTag diseaseTag)) return;

            CompoundTag componentMap = diseaseTag.getCompound((symptomRegistry.containsKey(id) ? DiseaseBehaviour.SYMPTOMS_TAG_NAME : DiseaseBehaviour.EFFECTS_TAG_NAME));
            componentMap.putInt(id.toString(), DiseaseBehaviour.clampSeverity(componentMap.getInt(id.toString())+1));
        });

        SyringeItem.setDiseasesListTag(inputStack, diseases);

        return inputStack;
    }
}