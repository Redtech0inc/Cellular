package com.cellular.cellular.disease.attributes;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Booleans <br>
 * it saves as ByteTag and can be set from any NumericTag
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.ByteTag ByteTag
 */
public class BooleanAttribute extends BehaviourAttribute<Boolean> implements Comparable<Boolean> {
    
    public BooleanAttribute(boolean value, boolean baseState, String name){
        super(value, baseState, name);
    }

    @Override
    public BehaviourAttribute<Boolean> copy() {
        return new BooleanAttribute(value, baseState, name);
    }

    @Override
    public void reset() {
        value = baseState.booleanValue(); //use value to not change direct reference
    }

    @Override
    public Boolean getBaseValue() {
        return baseState.booleanValue(); //use value to not give direct reference
    }

    @Override
    public Tag getAsTag() {
        return ByteTag.valueOf(value);
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof BooleanAttribute boolAttribute && value.equals(boolAttribute.get());
    }

    @Override
    public void setFromTag(Tag tag) throws IllegalArgumentException {
        if(tag instanceof NumericTag numTag){
            set((numTag.getAsByte() & 1) == 1); //use set to fire event hook if needed
        }else throw new IllegalArgumentException("Invalid NBT tag for BooleanAttribute: "+tag.getClass().getSimpleName()+" (expects ByteTag)");
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.TAG_BYTE)) throw new IllegalArgumentException("compoundTag "+data+" does not have a byte value for key \"value\"");
        set(data.getBoolean("value"));
    }

    @Override
    public int compareTo(Boolean o) {
        return value.compareTo(o);
    }
}