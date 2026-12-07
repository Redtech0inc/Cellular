package com.cellular.cellular.disease.attributes;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Bytes <br>
 * it saves as ByteTag and can be set from any Numeric Tag
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.ByteTag ByteTag
 */
public class ByteAttribute extends BehaviourAttribute<Byte> implements NumericAttribute<Byte> {

    private final boolean allowNegatives;
    private final boolean arrangedInAscendingOrder;

    public ByteAttribute(byte value, byte baseState, String name, boolean allowNegatives, boolean arrangedInAscendingOrder){
        super(value, baseState, name);
        this.allowNegatives = allowNegatives;
        this.arrangedInAscendingOrder = arrangedInAscendingOrder;
    }

    @Override
    public BehaviourAttribute<Byte> copy() {
        return new ByteAttribute(value, baseState, name, allowNegatives, arrangedInAscendingOrder);
    }

    @Override
    public void reset() {
        value = baseState.byteValue(); //use value to not change direct reference
    }

    @Override
    public Byte getBaseValue() {
        return baseState.byteValue(); //use value to not give direct reference
    }

    @Override
    public Tag getAsTag() {
        return ByteTag.valueOf(value);
    }

    @Override
    public void setFromTag(Tag tag) throws IllegalArgumentException {
        if(tag instanceof NumericTag numTag){
            set(numTag.getAsByte()); //use set to fire event hook if needed
        }else throw new IllegalArgumentException("Invalid NBT tag for ByteAttribute: "+tag.getClass().getSimpleName());
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof ByteAttribute byteAttribute && value.equals(byteAttribute.get());
    }

    @Override
    public void setFromNumber(Number number) {
        set(number.byteValue());
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.TAG_BYTE)) throw new IllegalArgumentException("compoundTag "+data+" does not have a byte value for key \"value\"");
        byte value = data.getByte("value");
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
        return value.longValue();
    }

    @Override
    public int compareTo(Byte o) {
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