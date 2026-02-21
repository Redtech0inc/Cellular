package com.cellular.cellular.helpers;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class Slots {
    public interface AbstractXPSlot {
            public void setGrantedXP(int xp);
            public int getGrantedXP();
        }

        public static class RestrictedSlot extends SlotItemHandler { //allows only Items on allowedItems List
            private Item[] allowedItems;

            public RestrictedSlot(IItemHandler handler, int index, int x, int y, Item[] allowedItems) {
                super(handler, index, x, y);
                this.allowedItems = allowedItems.clone();
            }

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

        public static class ReverseRestrictedSlot extends SlotItemHandler { //allows all Items except the ones on the allowedItems List
            private Item[] excludedItems;

            public ReverseRestrictedSlot(IItemHandler handler, int index, int x, int y, Item[] excludedItems) {
                super(handler, index, x, y);
                this.excludedItems = excludedItems.clone();
            }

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
        
        public static class TakeOnlySlot extends SlotItemHandler implements AbstractXPSlot { //doesn't allow for items to be put in it
            private int xpGranted = 0;

            public TakeOnlySlot(IItemHandler handler, int index, int x, int y, int xpGranted) {
                super(handler, index, x, y);
                this.xpGranted = xpGranted;
            }

            public TakeOnlySlot(IItemHandler handler, int index, int x, int y) {
                super(handler, index, x, y);
            }

            public void setGrantedXP(int xp) {
                this.xpGranted = xp;
            }

            public int getGrantedXP(){
                return this.xpGranted;
            }

            @Override
            public boolean mayPlace(ItemStack stack){
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                this.setChanged();
                player.giveExperiencePoints(xpGranted);
                xpGranted = 0;
            }

        }

        public static class TagRestrictedSlot extends SlotItemHandler { //only allows items to be put in it with a certain tag
            private TagKey<Item> tag;

            public TagRestrictedSlot(IItemHandler handler, int index, int x, int y, TagKey<Item> tag) {
                super(handler, index, x, y);
                this.tag = tag;
            }

            @Override
            public boolean mayPlace(ItemStack stack){
                return stack.is(tag);
            }
        }

        public static class ReversedTagRestrictedSlot extends SlotItemHandler { //only allows items to be put in it without a certain tag
            private TagKey<Item> tag;

            public ReversedTagRestrictedSlot(IItemHandler handler, int index, int x, int y, TagKey<Item> tag) {
                super(handler, index, x, y);
                this.tag = tag;
            }

            @Override
            public boolean mayPlace(ItemStack stack){
                return !stack.is(tag);
            }
        }
}
