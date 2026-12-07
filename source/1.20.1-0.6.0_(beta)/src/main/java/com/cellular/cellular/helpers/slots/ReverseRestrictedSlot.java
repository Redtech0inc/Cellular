package com.cellular.cellular.helpers.slots;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * This Slot will do the behavior of the RestrictedSlot in reverse meaning all items except for a set list
 */
public class ReverseRestrictedSlot extends SlotItemHandler { //allows all Items except the ones on the allowedItems List
    private Item[] excludedItems;

    /**
     * Creates a new ReverseRestrictedSlot
     * @param handler the inventory to add the slot to
     * @param index the index of the slot
     * @param x the x coordinate of the slot
     * @param y the y coordinate of the slot
     * @param excludedItems an array of Items to deny
     * 
     * @see net.minecraft.world.item.Items Items
     */
    public ReverseRestrictedSlot(IItemHandler handler, int index, int x, int y, Item... excludedItems) {
        super(handler, index, x, y);
        this.excludedItems = excludedItems.clone();
    }

    /**
     * @hidden
     */
    @Override
    public boolean mayPlace(ItemStack stack){
        if (stack.isEmpty()) return false; //quicker than checking every item in list
        Item item = stack.getItem();
        for(Item i : excludedItems){
            if(i.equals(item)) return false;
        }
        return true;
    }
}
