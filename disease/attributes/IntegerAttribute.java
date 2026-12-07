package com.cellular.cellular.disease.attributes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Integers <br>
 * it saves as IntTag and can be set from any Numeric Tag
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.IntTag IntTag
 */
public class IntegerAttribute extends BehaviourAttribute<Integer> implements NumericAttribute<Integer> {

    private final boolean allowNegatives;
    private final boolean arrangedInAscendingOrder;
    
    public IntegerAttribute(int value, int baseState, String name, boolean allowNegatives, boolean arrangedInAscendingOrder){
        super(value, baseState, name);
        this.allowNegatives = allowNegatives;
        this.arrangedInAscendingOrder = arrangedInAscendingOrder;
    }

    @Override
    public BehaviourAttribute<Integer> copy() {
        return new IntegerAttribute(value, baseState, name, allowNegatives, arrangedInAscendingOrder);
    }

    @Override
    public void reset() {
        value = baseState.intValue(); //use value to not change direct reference
    }

    @Override
    public Integer getBaseValue() {
        return baseState.intValue(); //use value to not give direct reference
    }

    @Override
    public Tag getAsTag() {
        return IntTag.valueOf(value);
    }

    @Override
    public void setFromTag(Tag tag) throws IllegalArgumentException {
        if(tag instanceof NumericTag numTag){
            set(numTag.getAsInt()); //use set to fire event hook if needed
        }else throw new IllegalArgumentException("Invalid NBT tag for IntegerAttribute: "+tag.getClass().getSimpleName());
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof IntegerAttribute integerAttribute && value.equals(integerAttribute.get());
    }

    @Override
    public void setFromNumber(Number number) {
        set(number.intValue());
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.TAG_INT)) throw new IllegalArgumentException("compoundTag "+data+" does not have a integer value for key \"value\"");
        int value = data.getInt("value");
        if(!allowNegatives && value < 0) throw new IllegalArgumentException("value can't be lower than zero");
        set(value);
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
    public int compareTo(Integer o) {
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