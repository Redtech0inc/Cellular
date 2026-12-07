package com.cellular.cellular.disease.attributes;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * This is a sub class of BehaviourAttribute which is configured to work with Characters <br>
 * it saves as StringTag and can be set from any Tag but will only use the first Character of the String representation of the Tag<br>
 * NOTE: THIS IS STUPID
 * 
 * @see com.cellular.cellular.disease.attributes.BehaviourAttribute BehaviourAttribute (base class)
 * @see net.minecraft.nbt.Tag Tag
 * @see net.minecraft.nbt.StringTag StringTag
 * @see com.cellular.cellular.disease.attributes.StringAttribute StringAttribute (use this instead since it's way cleaner and better)
 */
public class CharAttribute extends BehaviourAttribute<Character> {

    private static Boolean warnCharUsage;
    
    public CharAttribute(char value, char baseState, String name){
        super(value, baseState, name);
        if(warnCharUsage == null) warnCharUsage = Config.SHOW_CHAR_ATTRIBUTE_WARNING.get();
        warnCharUsage();
    }

    @Override
    public BehaviourAttribute<Character> copy() {
        return new CharAttribute(value,baseState, name);
    }

    @Override
    public void reset() {
        value = baseState.charValue(); //use value to not change direct reference
    }

    @Override
    public Character getBaseValue() {
        return baseState.charValue(); //use value to not give direct reference
    }

    @Override
    public Tag getAsTag() {
        return StringTag.valueOf(value.toString());
    }

    @Override
    public void setFromTag(Tag tag) throws IllegalArgumentException {
        String tagString = tag.getAsString();
        if(tagString.length() == 0) throw new IllegalArgumentException("The string representation of the given tag was 0 characters long (has to be >0)");

        set(tagString.charAt(0)); //use set to fire event hook if needed
    }

    @Override
    public void setFromCompound(CompoundTag data) throws IllegalArgumentException {
        if(!data.contains("value", Tag.STRING_SIZE)) throw new IllegalArgumentException("compoundTag "+data+" does not have a string value for key \"value\"");
        String value = data.getString("value");
        if(value.length() == 0) throw new IllegalArgumentException("cannot set a char value from an empty string");
        set(value.charAt(0));
    }

    @Override
    public boolean equals(BehaviourAttribute<?> attribute) {
        return attribute instanceof CharAttribute charAttribute && value.equals(charAttribute.get());
    }

    private void warnCharUsage(){
        if(warnCharUsage) Cellular.LOGGER.warn("WARNING: The use of CharAttribute is discouraged, use StringAttribute instead!");
    }
}
