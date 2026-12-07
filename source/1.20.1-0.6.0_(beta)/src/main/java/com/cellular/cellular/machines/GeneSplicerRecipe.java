package com.cellular.cellular.machines;

import org.jetbrains.annotations.NotNull;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public abstract class GeneSplicerRecipe {
    public static enum GeneSplicerSlot {
        INPUT,
        NUTRIENT,
        MODIFIER
    }

    public abstract boolean matches(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack);

    @NotNull 
    public abstract ItemStack assemble(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack);

    @NotNull
    public abstract int getMaxProgress(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack);

    @NotNull
    public abstract Item getOutputItem(ItemStack inputStack, ItemStack nutrientStack, ItemStack modifierStack);

    public abstract boolean requiredTemp(GeneSplicerSlot slot);

    public int getConsumptionAmount(GeneSplicerSlot slot){
        return 1;
    }

    public ItemStack getResidueStack(GeneSplicerSlot slot, ItemStack stack){
        stack.shrink(1);
        return stack;
    }
}
