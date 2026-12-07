package com.cellular.cellular.disease.attributes;

import java.util.Objects;
import java.util.regex.Pattern;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;


/**
 * This Class is used to store a value of any type as a attribute of a DiseaseBehaviour. <br>
 * if it is changed it notifies all Symptoms and DiseaseEffects associated with it's "owner"(the DiseaseBehaviour it is on) <br>
 * native sub classes are listed under See Also arranged from smallest to biggest
 * 
 * @see com.cellular.cellular.disease.attributes.BooleanAttribute BooleanAttribute
 * @see com.cellular.cellular.disease.attributes.ByteAttribute ByteAttribute
 * @see com.cellular.cellular.disease.attributes.ShortAttribute ShortAttribute
 * @see com.cellular.cellular.disease.attributes.CharAttribute CharAttribute (this one is more or less a joke)
 * @see com.cellular.cellular.disease.attributes.IntegerAttribute IntegerAttribute
 * @see com.cellular.cellular.disease.attributes.FloatAttribute FloatAttribute
 * @see com.cellular.cellular.disease.attributes.DoubleAttribute DoubleAttribute
 * @see com.cellular.cellular.disease.attributes.LongAttribute LongAttribute
 * @see com.cellular.cellular.disease.attributes.StringAttribute StringAttribute (use this instead of char)
 * 
 */
public abstract class BehaviourAttribute<T> {

    //PATTERN TO MAKE NAMES VALID
    private static final Pattern NAME_PATTERN = Pattern.compile("[a-z0-9_\\-]+");

    protected T value = null;
    protected T baseState = null;
    protected String name = null;
    protected transient DiseaseBehaviour owner = null; //when null -> no owner assigned

    /**
     * Creates a new Attribute with a set value
     * @param value the value this attribute should have. if handed {@code null} will set to base value gotten from {@link BehaviourAttribute#getBaseValue()}
     * @param name the name of the attribute. Must consist of standard english ASCII symbols (regex used: {@code [a-z0-9_\\-]+}) and can not be blank
     */
    public BehaviourAttribute(T value, T baseState, String name){

        //check if name is valid
        if(name == null) throw new IllegalArgumentException("Name cannot be null");
        if(name.isBlank()) throw new IllegalArgumentException("Name cannot be empty");
        if(!NAME_PATTERN.matcher(name).matches()) throw new IllegalArgumentException("Name must consist of standard english ASCII: " + name + " (does not match regex [a-z0-9_\\-]+)");

        this.value = value == null ? getBaseValue() : value;
        this.baseState = baseState;
        this.name = name;
    }

    /**
     * This method sets the attribute to the given value
     * @param value the value you want the attribute to have
     */
    public void set(T value){
        this.value = value;
        if(owner != null) owner.triggerAttributeChangeEvent(name,this);
    }

    /**
     * This method returns the Attributes value
     * @return the current value of the attribute
     */
    public T get(){
        return value;
    }

    /** @hidden */
    public void setOwner(DiseaseBehaviour owner){
        if(this.owner != null) return;
        this.owner = owner;
    }

    /**
     * This method can check if the Attribute was validated yet (accepted by a DiseaseBehaviour)
     * @return {@code true} if the Attribute is part of a DiseaseBehaviour
     */
    public boolean hasOwner(){
        return owner != null;
    }

    /**
     * This method returns the name of the attribute
     * @return the name under which the attribute is registered
     */
    @Nullable
    public String getName(){
        return name;
    }

    /**
     * This method copies this attribute
     * @return a copy of this attribute which carries the same value and name but does not use the same references
     */
    public abstract BehaviourAttribute<T> copy();
    /**
     * This method resets the attribute to its "ground state"
     */
    public abstract void reset();
    /**
     * This returns the reset value
     * @return the value this attribute is set to when {@link com.cellular.cellular.disease.attributes.BehaviourAttribute#reset() reset()} is called
     */
    public abstract T getBaseValue();

    /**
     * This method allows you to get the value of the attribute as a tag
     * @return
     */
    public abstract Tag getAsTag();
    /**
     * This method allows you to set the value of this attribute from a tag
     * @param tag the tag from which the value should come (should be of the same type as the attribute)
     * @throws IllegalArgumentException if the tag is not a valid type for this attribute
     */
    public abstract void setFromTag(Tag tag) throws IllegalArgumentException;

    /**
     * This method allows you to set the value of this attribute form a compoundTag (used for DiseaseAttributeCommand)
     * @param data the data encoded as a compoundTag
     * @throws IllegalArgumentException if the compoundTag does not contain the required data
     */
    public abstract void setFromCompound(CompoundTag data) throws IllegalArgumentException;

    /**
     * This method allows you to see if two attributes are equal, no matter what equality means for the value behind it.<br>
     * this abstracts the object method {@link Object#equals(Object) equals()}<br>
     * note for implementors: the hash of an attribute is the hash of just the value
     * @param attribute the attribute you want to check if this attribute is equal with
     * @return {@code true} if this and the other attribute you passed in are equal
     */
    public abstract boolean equals(BehaviourAttribute<?> attribute);

    /**
     * This method is used for a more readable style and gives the name too unlike {@link BehaviourAttribute#toString() toString()}
     * @return a formatted version of the toString string
     */
    public String toFormattedString(){
        return name+"->"+toString()+(value == null ? "(Object)" : "("+value.getClass().getSimpleName()+")");
    }

    /** @hidden */
    @Override
    public String toString() {
        if(value == null) return "null";
        return value.toString();
    }

    /** @hidden */
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    /** @hidden */
    @Override
    public boolean equals(Object obj) {
        return obj instanceof BehaviourAttribute<?> attribute && equals(attribute);
    }
}