package com.cellular.cellular.gene_splicer_recipes;

import java.util.Map;

import org.jetbrains.annotations.NotNull;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.bacteria.BacteriaPetriDish;
import com.cellular.cellular.machines.GeneSplicerRecipe;

import com.google.common.collect.ImmutableMap;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SimpleBioSynthesis extends GeneSplicerRecipe{

    public static final ImmutableMap<Item,Integer> acceptedModifiers = ImmutableMap.ofEntries(
        Map.entry(Items.OAK_LEAVES, 900), Map.entry(Items.BIRCH_LEAVES, 900),
        Map.entry(Items.ACACIA_LEAVES, 900), Map.entry(Items.AZALEA_LEAVES, 900),
        Map.entry(Items.CHERRY_LEAVES, 900), Map.entry(Items.JUNGLE_LEAVES, 900),
        Map.entry(Items.SPRUCE_LEAVES, 900), Map.entry(Items.COAL, 1200),
        Map.entry(Items.CHARCOAL, 1200), Map.entry(Items.COAL_BLOCK, 10800)
    );

    @Override
    public boolean matches(ItemStack input, ItemStack nutrient, ItemStack modifier) {
        if(!input.is(AllItems.BACTERIA_PETRI_DISH.get())) return false;
        if(!nutrient.is(AllItems.NUTRIENT_AGAR.get())) return false;

        return acceptedModifiers.containsKey(modifier.getItem());
    }

    @Override
    public ItemStack assemble(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        
        ItemStack output = inputStack.copyWithCount(1);
        CompoundTag tag = output.getOrCreateTag();

        CompoundTag synthesisTag = new CompoundTag();
        synthesisTag.put(BacteriaPetriDish.BIO_SYNTHESIS_ITEM_TAG, modifierStack.copyWithCount(1).serializeNBT());
        synthesisTag.putInt(BacteriaPetriDish.BIO_SYNTHESIS_TIME_TAG, acceptedModifiers.get(modifierStack.getItem()));

        tag.put(BacteriaPetriDish.BIO_SYNTHESIS_TAG, synthesisTag);

        output.setTag(tag);
        return output;
    }

    @Override
    public @NotNull int getMaxProgress(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        return acceptedModifiers.getOrDefault(modifierStack.getItem(), -1);
    }

    @Override
    public @NotNull Item getOutputItem(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack) {
        return AllItems.BACTERIA_PETRI_DISH.get();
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