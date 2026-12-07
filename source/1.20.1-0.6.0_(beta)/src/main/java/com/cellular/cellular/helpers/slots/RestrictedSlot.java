package com.cellular.cellular.helpers.slots;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * This Slot will only allow a set list of items
 */
public class RestrictedSlot extends SlotItemHandler { //allows only Items on allowedItems List
    private Item[] allowedItems;

    /**
     * Create a new RestrictedSlot
     * @param handler the inventory(menu) to add the slot to
     * @param index the index of the slot
     * @param x the x coordinate of the slot
     * @param y the y coordinate of the slot
     * @param allowedItems a array consisting of all Items allowed in this slot
     * 
     * @see net.minecraft.world.item.Items Items
     */
    public RestrictedSlot(IItemHandler handler, int index, int x, int y, Item... allowedItems) {
        super(handler, index, x, y);
        this.allowedItems = allowedItems.clone();
    }

    /**
     * @hidden
     */
    @Override
    public boolean mayPlace(ItemStack stack){
        if (stack.isEmpty()) return false; //quicker than checking every item in list
        Item item = stack.getItem();
        for(Item i : allowedItems){
            if(i.equals(item)) return true;
        }
        return false;
    }
}
