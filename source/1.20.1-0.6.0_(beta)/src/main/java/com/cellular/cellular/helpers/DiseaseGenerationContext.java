package com.cellular.cellular.helpers;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.DiseaseType;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class DiseaseGenerationContext {

    private final List<DiseaseType> types = new ArrayList<>();
    public final Item outputItem;
    public final int minSeverity;
    public final int maxSeverity;
    private final BiConsumer<ItemStack,RandomSource> generationFinishedAction;

    public DiseaseGenerationContext(Item outputItem, int minSeverity, int maxSeverity, @Nullable BiConsumer<ItemStack,RandomSource> generationFinishedAction){
        this.outputItem = outputItem;
        this.minSeverity = Math.max(minSeverity, 0);
        this.maxSeverity = Math.min(maxSeverity, Config.MAX_SEVERITY.get());
        this.generationFinishedAction = generationFinishedAction;
    }

    public int getRandomSeverity(RandomSource random){
        if(minSeverity - maxSeverity == 1) return random.nextBoolean() ? minSeverity : maxSeverity; //literally just two following numbers so 50/50
        return random.nextInt(minSeverity, maxSeverity+1);
    }

    public void addType(DiseaseType type){
        if(types.contains(type)){
            Cellular.LOGGER.warn("attempted to add type {} twice to the generation context type list",type.getId());
            return;
        }
        types.add(type);
    }

    public DiseaseType getRandomType(RandomSource random){
        return types.get(random.nextInt(types.size()));
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof DiseaseGenerationContext ctx)) return false;
        for(DiseaseType type : List.copyOf(ctx.types)){
            if (!types.contains(type)) return false;
        }
        return true;
    }

    public void finalize(ItemStack stack, RandomSource random){
        if (this.generationFinishedAction != null) this.generationFinishedAction.accept(stack, random);
    }
}
