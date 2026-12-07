package com.cellular.cellular.gene_splicer_recipes;

import org.jetbrains.annotations.NotNull;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.bacteria.BacteriaPetriDish;
import com.cellular.cellular.machines.GeneSplicerRecipe;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class EthanolBioSynthesis extends GeneSplicerRecipe {

    @Override
    public boolean matches(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        if(
            !modifierStack.is(AllItems.ETHANOL.get()) &&
            !modifierStack.is(AllItems.ETHANOL_TEST_TUBE.get())
        ) return false;

        return inputStack.is(AllItems.BACTERIA_PETRI_DISH.get()) && nutrientStack.getItem().equals(AllItems.NUTRIENT_AGAR.get());
    }

    @Override
    public @NotNull ItemStack assemble(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        
        ItemStack output = inputStack.copyWithCount(1);
        CompoundTag tag = inputStack.getOrCreateTag();

        CompoundTag synthesisTag = new CompoundTag();
        synthesisTag.put(BacteriaPetriDish.BIO_SYNTHESIS_ITEM_TAG, AllItems.ETHANOL.get().getDefaultInstance().serializeNBT());
        synthesisTag.putInt(BacteriaPetriDish.BIO_SYNTHESIS_TIME_TAG, 2400);

        tag.put(BacteriaPetriDish.BIO_SYNTHESIS_TAG, synthesisTag);

        output.setTag(tag);
        return output;
    }

    @Override
    public @NotNull Item getOutputItem(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        return AllItems.BACTERIA_PETRI_DISH.get();
    }
    
    @Override
    public @NotNull int getMaxProgress(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        return 2400;
    }
    
    @Override
    public boolean requiredTemp(GeneSplicerSlot slot) {
        switch (slot) {
            case INPUT:
                return true;
        
            default:
                return false;
        }
    }
}
