package com.cellular.cellular.disease.attributes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Strings <br>
 * it saves as StringTag and can be set from any Tag
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.StringTag StringTag
 */
public class StringAttribute extends BehaviourAttribute<String> {
    
    public StringAttribute(String value, String baseState, String name){
        super(value, baseState, name);
    }

    @Override
    public BehaviourAttribute<String> copy() {
        return new StringAttribute(value, baseState, name);
    }

    @Override
    public void reset() {
        value = baseState;
    }

    @Override
    public String getBaseValue() {
        return baseState;
    }
    @Override
    public Tag getAsTag() {
        return StringTag.valueOf(value);
    }

    @Override
    public void setFromTag(Tag tag) {
        value = tag.getAsString();
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.TAG_STRING)) throw new IllegalArgumentException("compoundTag "+data+" does not have a string value for key \"value\"");
        set(data.getString("value"));
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof StringAttribute stringAttribute && value.equals(stringAttribute.get());
    }
}
