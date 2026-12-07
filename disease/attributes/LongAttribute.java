package com.cellular.cellular.disease.attributes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Longs <br>
 * it saves as LongTag and can be set from any Numeric Tag
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.LongTag LongTag
 */
public class LongAttribute extends BehaviourAttribute<Long> implements NumericAttribute<Long> {

    private final boolean allowNegatives;
    private final boolean arrangedInAscendingOrder;
    
    public LongAttribute(long value, long baseState, String name, boolean allowNegatives, boolean arrangedInAscendingOrder){
        super(value, baseState, name);
        this.allowNegatives = allowNegatives;
        this.arrangedInAscendingOrder = arrangedInAscendingOrder;
    }

    @Override
    public BehaviourAttribute<Long> copy() {
        return new LongAttribute(value, baseState, name, allowNegatives, arrangedInAscendingOrder);
    }

    @Override
    public void reset() {
        value = baseState.longValue();
    }

    @Override
    public Long getBaseValue() {
        return baseState.longValue();
    }

    @Override
    public Tag getAsTag() {
        return LongTag.valueOf(value);
    }

    @Override
    public void setFromTag(Tag tag) throws IllegalArgumentException {
        if(tag instanceof NumericTag numTag){
            set(numTag.getAsLong()); //use set to fire event hook if needed
        }else throw new IllegalArgumentException("Invalid NBT tag for LongAttribute: "+tag.getClass().getSimpleName());
    }

    @Override
    public void setFromNumber(Number number) {
        set(number.longValue());
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.TAG_LONG)) throw new IllegalArgumentException("compoundTag "+data+" does not have a long value for key \"value\"");
        long value = data.getLong("value");
        if(!allowNegatives && value < 0) throw new IllegalArgumentException("value can't be lower than zero");
        set(value);
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof LongAttribute longAttribute && value.equals(longAttribute.get());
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
    public int compareTo(Long o) {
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
