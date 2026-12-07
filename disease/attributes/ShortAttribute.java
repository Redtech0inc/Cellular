package com.cellular.cellular.disease.attributes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Shorts <br>
 * it saves as ShortTag and can be set from any Numeric Tag
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.ShortTag ShortTag
 */
public class ShortAttribute extends BehaviourAttribute<Short> implements NumericAttribute<Short> {

    private final boolean allowNegatives;
    private final boolean arrangedInAscendingOrder;

    public ShortAttribute(short value, short baseState, String name, boolean allowNegatives, boolean arrangedInAscendingOrder){
        super(value, baseState, name);
        this.allowNegatives = allowNegatives;
        this.arrangedInAscendingOrder = arrangedInAscendingOrder;
    }

    @Override
    public BehaviourAttribute<Short> copy() {
        return new ShortAttribute(value, baseState, name, allowNegatives, arrangedInAscendingOrder);
    }

    @Override
    public void reset() {
        value = baseState.shortValue(); //use value to not change direct reference
    }

    @Override
    public Short getBaseValue() {
        return baseState.shortValue(); //use value to not give direct reference
    }

    @Override
    public Tag getAsTag() {
        return ShortTag.valueOf(value);
    }

    @Override
    public void setFromTag(Tag tag) throws IllegalArgumentException {
        if(tag instanceof NumericTag numTag){
            set(numTag.getAsShort()); //use set to fire event hook if needed
        }else throw new IllegalArgumentException("Invalid NBT tag for ShortAttribute: "+tag.getClass().getSimpleName());
    }

    @Override
    public void setFromNumber(Number number) {
        set(number.shortValue());
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.TAG_SHORT)) throw new IllegalArgumentException("compoundTag "+data+" does not have a short value for key \"value\"");
        short value = data.getShort("value");
        if(!allowNegatives && value < 0) throw new IllegalArgumentException("value can't be lower than zero");
        set(value);
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof ShortAttribute shortAttribute && value.equals(shortAttribute.get());
    }

    @Override
    public byte getAsByte() {
        return value.byteValue();
    }

    @Override
    public short getAsShort() {
        return value.shortValue();
    }

    @Override
    public int getAsInt() {
        return value.intValue();
    }

    @Override
    public float getAsFloat() {
        return value.floatValue();
    }

    @Override
    public double getAsDouble() {
        return value.doubleValue();
    }

    @Override
    public long getAsLong() {
        return  value.longValue();
    }

    @Override
    public int compareTo(Short o) {
        return value.compareTo(o);
    }

    @Override
    public boolean allowsNegatives() {
        return allowNegatives;
    }

    @Override
    public boolean isArrangedInAscendingOrder() {
        return arrangedInAscendingOrder;
    }
}