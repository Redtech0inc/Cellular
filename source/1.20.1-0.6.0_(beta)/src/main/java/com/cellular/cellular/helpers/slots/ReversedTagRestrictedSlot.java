package com.cellular.cellular.helpers.slots;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * This is the same a TagRestricted slot except that it denys all items of a certain tag
 * 
 * @see net.minecraft.tags.TagKey TagKey
 */
public class ReversedTagRestrictedSlot extends SlotItemHandler { //only allows items to be put in it without a certain tag
    private TagKey<Item> tag;

    /**
     * Creates a new ReversedTagRestrictedSlot
     * @param handler the inventory you want the slot to be added to
     * @param index the index of the slot
     * @param x the x coordinate of the slot
     * @param y the y coordinate of the slot
     * @param tag the tag you want to filter for
     */
    public ReversedTagRestrictedSlot(IItemHandler handler, int index, int x, int y, TagKey<Item> tag) {
        super(handler, index, x, y);
        this.tag = tag;
    }

    /**
     * @hidden
     */
    @Override
    public boolean mayPlace(ItemStack stack){
        return !stack.is(tag);
    }
}
