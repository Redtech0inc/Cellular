package com.cellular.cellular.disease.attributes;

/**
 * This interface binds all Attributes that represent a number together and serves as a generic adapter betweene all attribute classes that implement it
 */
public interface NumericAttribute<U> extends Comparable<U> {
    /** I think I don't have to explain the getAs methods */
    public byte getAsByte();
    public short getAsShort();
    public int getAsInt();
    public float getAsFloat();
    public double getAsDouble();
    public long getAsLong();
    /**
     * this method allows a NumericAttribute to be set form any number
     * @param number any serializable number
     */
    public void setFromNumber(Number number);
    /**
     * This method tells you if this numeric attribute allows negative values
     * @return {@code true} if negative values are allowed
     */
    public boolean allowsNegatives();
    /**
     * This method tells {@link com.cellular.cellular.disease.Disease.DiseaseBehaviour#mergeAttributes(com.cellular.cellular.disease.Disease.DiseaseBehaviour, boolean) DiseaseBehaviour.mergeAttributes(DiseaseBehaviour, boolean)} if a higher value means:<br>
     * - stronger: return {@code true} <br>
     * - weaker: return {@code false}
     */
    public boolean isArrangedInAscendingOrder();
}