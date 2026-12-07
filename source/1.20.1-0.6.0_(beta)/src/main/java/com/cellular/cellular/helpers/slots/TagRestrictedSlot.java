package com.cellular.cellular.helpers.slots;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * This Slot is the same as RestrictedSlot except instead of it filtering Items it filters for a Tag
 * 
 * @see net.minecraft.tags.TagKey TagKey
 */
public class TagRestrictedSlot extends SlotItemHandler { //only allows items to be put in it with a certain tag
    private TagKey<Item> tag;

    /**
     * Creates a new TagRestrictedSlot
     * @param handler the inventory you want the slot to get added to
     * @param index the index of the slot
     * @param x the x coordinate of the slot
     * @param y the y coordinate of the slot
     * @param tag the tag to filter for
     */
    public TagRestrictedSlot(IItemHandler handler, int index, int x, int y, TagKey<Item> tag) {
        super(handler, index, x, y);
        this.tag = tag;
    }

    /**
     * @hidden
     */
    @Override
    public boolean mayPlace(ItemStack stack){
        return stack.is(tag);
    }
}
