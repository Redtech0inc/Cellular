package com.cellular.cellular.helpers.slots;

import java.util.Optional;

import org.jetbrains.annotations.NotNull;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * This class is used to make slots which can display an item but the stack it contains can only be set and not removed
 */
public class GhostSlot extends SlotItemHandler{
    /**
     * Creates a new Ghost slot
     * @param handler the inventory you want the slot to be added to
     * @param index the index of the slot
     * @param x the x coordinate of the slot
     * @param y the y coordinate of the slot
    */
    public GhostSlot(IItemHandler handler, int index, int x, int y){
        super(handler, index, x, y);
    }

    /** @hidden */
    @Override
    public Optional<ItemStack> tryRemove(int amount, int index, Player player) {
        set(ItemStack.EMPTY);
        return Optional.empty();
    }

    /** @hidden */
    @Override
    public @NotNull ItemStack remove(int amount) {
        return ItemStack.EMPTY;
    }

    /** @hidden */
    @Override
    public void set(@NotNull ItemStack stack) {
        if(stack.isEmpty()){
            super.set(ItemStack.EMPTY);
            return;
        }

        super.set(stack.copyWithCount(1));
    }

    /** @hidden */
    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        set(stack);
        return false;
    }

    /** @hidden */
    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
