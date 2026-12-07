package com.cellular.cellular.disease;

import java.util.List;

import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

public interface DiseaseCarrier {
    public List<Disease> getDiseases(ItemStack stack);

    public ListTag getDiseasesTag(ItemStack stack);

    public boolean hasDisease(ItemStack stack);
}