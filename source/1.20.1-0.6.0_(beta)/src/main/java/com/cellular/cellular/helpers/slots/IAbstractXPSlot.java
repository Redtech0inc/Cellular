package com.cellular.cellular.helpers.slots;

/**
 * This is a interface which all my slots who can give XP implement (only {@link com.cellular.cellular.helpers.slots.TakeOnlySlot TakeOnlySlot} because that's the only one that really needs it)
 */
public interface IAbstractXPSlot {
    /**
     * This method sets the xp points the slot has
     * @param xp the xp points the slot will grant
     */
    public void setGrantedXP(int xp);

    /**
     * this method returns the amount of xp points the slot has
     * @return the xp points the slot will grant
     */
    public int getGrantedXP();
}
