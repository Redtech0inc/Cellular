package com.cellular.cellular.helpers.slots;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * This slot only allows to ake items but not place them it also can grant XP to the player taking the item
 */
public class TakeOnlySlot extends SlotItemHandler implements IAbstractXPSlot { //doesn't allow for items to be put in it
    private int xpGranted = 0;

    /**
     * Creates a new TakeOnlySlot with the given xp already stored
     * @param handler the inventory that the slot should get added to
     * @param index the index of the slot
     * @param x the x coordinate of the lost
     * @param y the y coordinate of the slot
     * @param xpGranted the xp that should already be stored in the slot (in points)
     */
    public TakeOnlySlot(IItemHandler handler, int index, int x, int y, int xpGranted) {
        super(handler, index, x, y);
        this.xpGranted = xpGranted;
    }

    /**
     * Creates a new TakeOnlySlot with no xp stored
     * @param handler the inventory that the slot should get added to
     * @param index the index of the slot
     * @param x the x coordinate of the lost
     * @param y the y coordinate of the slot
     */
    public TakeOnlySlot(IItemHandler handler, int index, int x, int y) {
        super(handler, index, x, y);
    }

    /**
     * This method allows you to set the xp that the slot should grant to a player when taking an item
     * @param xp the xp it should grant in points
     */
    public void setGrantedXP(int xp) {
        this.xpGranted = xp;
    }

    /**
     * Gets the x p points that should be granted whn a item is taken
     * @return the points of xp that should be granted
     */
    public int getGrantedXP(){
        return this.xpGranted;
    }

    /**
     * @hidden
     */
    @Override
    public boolean mayPlace(ItemStack stack){
        return false;
    }

    /**
     * @hidden
     */
    @Override
    public void onTake(Player player, ItemStack stack) {
        this.setChanged();
        player.giveExperiencePoints(xpGranted);
        xpGranted = 0;
    }
}
