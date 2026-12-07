package com.cellular.cellular.disease.attributes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Doubles <br>
 * it saves as DoubleTag and can be set from any Numeric Tag
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.DoubleTag DoubleTag
 */
public class DoubleAttribute extends BehaviourAttribute<Double> implements NumericAttribute<Double> {
    
    private final boolean allowNegatives;
    private final boolean arrangedInAscendingOrder;
    
    public DoubleAttribute(double value, double baseState, String name, boolean allowNegatives, boolean arrangedInAscendingOrder){
        super(value, baseState, name);
        this.allowNegatives = allowNegatives;
        this.arrangedInAscendingOrder = arrangedInAscendingOrder;
    }

    @Override
    public BehaviourAttribute<Double> copy() {
        return new DoubleAttribute(value, baseState, name, allowNegatives, arrangedInAscendingOrder);
    }

    @Override
    public void reset() {
        value = baseState.doubleValue(); //use value to not change direct reference
    }

    @Override
    public Double getBaseValue() {
        return baseState.doubleValue(); //use value to not give direct reference
    }

    @Override
    public Tag getAsTag() {
        return DoubleTag.valueOf(value);
    }

    @Override
    public void setFromTag(Tag tag) throws IllegalArgumentException {
        if(tag instanceof NumericTag numTag){
            set(numTag.getAsDouble()); //use set to fire event hook if needed
        }else throw new IllegalArgumentException("Invalid NBT tag for DoubleAttribute: "+tag.getClass().getSimpleName());
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof DoubleAttribute doubleAttribute && value.equals(doubleAttribute.get());
    }

    @Override
    public void setFromNumber(Number number) {
        set(number.doubleValue());
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.TAG_DOUBLE)) throw new IllegalArgumentException("compoundTag "+data+" does not have a double value for key \"value\"");
        double value =  data.getDouble("value");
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
    public int compareTo(Double o) {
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