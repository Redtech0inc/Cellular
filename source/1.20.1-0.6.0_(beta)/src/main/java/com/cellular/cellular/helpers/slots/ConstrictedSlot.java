package com.cellular.cellular.helpers.slots;

import org.jetbrains.annotations.NotNull;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * This slot is built to have a set stack size
 */
public class ConstrictedSlot extends SlotItemHandler{

    private final int stackSize;

    /**
     * Creates a new Constricted slot
     * @param handler the inventory you want the slot to be added to
     * @param index the index of the slot
     * @param x the x coordinate of the slot
     * @param y the y coordinate of the slot
     * @param stackSize the maximum amount of items that can fit in this slot
     */
    public ConstrictedSlot(IItemHandler handler, int index, int x, int y, int stackSize){
        super(handler, index, x, y);
        this.stackSize = Math.min(Math.max(stackSize, 1), 64);
    }

    /** @hidden */
    @Override
    public int getMaxStackSize() {
        return stackSize;
    }

    /** @hidden */
    @Override
    public int getMaxStackSize(@NotNull ItemStack stack) {
        return stackSize;
    }

    /** @hidden */
    public int getStackSize() {
        return stackSize;
    }
}
