package com.cellular.cellular.disease;

import java.util.HashMap;
import java.util.Map;

import com.cellular.cellular.disease.Disease.DiseaseBehaviour;
import com.cellular.cellular.disease.attributes.BehaviourAttribute;
import com.cellular.cellular.disease.attributes.BooleanAttribute;
import com.cellular.cellular.disease.attributes.ByteAttribute;
import com.cellular.cellular.disease.attributes.CharAttribute;
import com.cellular.cellular.disease.attributes.DoubleAttribute;
import com.cellular.cellular.disease.attributes.FloatAttribute;
import com.cellular.cellular.disease.attributes.IntegerAttribute;
import com.cellular.cellular.disease.attributes.LongAttribute;
import com.cellular.cellular.disease.attributes.NumericAttribute;
import com.cellular.cellular.disease.attributes.ShortAttribute;
import com.cellular.cellular.disease.attributes.StringAttribute;
import com.cellular.cellular.events.BehaviourAttributeEvent;

/**
 * This class is used to make a one way reading gate for attributes so reading is allowed but writing does nothing
 */
public class AttributeGetter {
    private final Map<String,BehaviourAttribute<?>> attributes = new HashMap<>();

    /**
     * This allows you to make a new AttributeGetter it takes the behaviors attributes map and copies it to unbind it from it's owner (write protected)
     * @param attributesIn this is the map retrieved from {@link com.cellular.cellular.disease.Disease.DiseaseBehaviour#getAttributes() DiseaseBehaviour.getAttributes()}
     */
    public AttributeGetter(Map<String,BehaviourAttribute<?>> attributesIn){
        attributesIn.forEach((name,attribute)->attributes.put(name, attribute.copy()));
    }

    /**
     * This allows you to make a new AttributeGetter directly from a {@link com.cellular.cellular.disease.Disease.DiseaseBehaviour DiseaseBehaviour}
     * @param behaviour the disease behaviour to get the attribute values from
     */
    public AttributeGetter(DiseaseBehaviour behaviour){
        this(behaviour.getAttributes());
    }

    /**
     * This method allows you to read out a general DiseaseBehaviourAttribute
     * @param name the name under which the attribute you want to retrieve is registered
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     */
    public BehaviourAttribute<?> getAttribute(String name){
        if(!BehaviourAttributeEvent.isAttributeRegistered(name)) throw new IllegalStateException("Can not retrieve attribute '"+name+"' as it is not registered");
        return attributes.get(name).copy();
    }

    /**
     * This method is used to read out attributes which implement {@link com.cellular.cellular.disease.attributes.NumericAttribute NumericAttribute}
     * @param name the name under which the attribute you want to retrieve is registered
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not an implementor of NumericAttribute
     */
    public NumericAttribute<?> getNumAttribute(String name){
        return (NumericAttribute<?>)getAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.ByteAttribute ByteAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a ByteAttribute
     */
    public ByteAttribute getByteAttribute(String name){
        return (ByteAttribute)getNumAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.ShortAttribute ShortAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a ShortAttribute
     */
    public ShortAttribute getShortAttribute(String name){
        return (ShortAttribute)getNumAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.IntegerAttribute IntegerAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a IntegerAttribute
     */
    public IntegerAttribute getIntAttribute(String name){
        return (IntegerAttribute)getNumAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.FloatAttribute FloatAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a FloatAttribute
     */
    public FloatAttribute getFloatAttribute(String name){
        return (FloatAttribute)getNumAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.DoubleAttribute DoubleAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a DoubleAttribute
     */
    public DoubleAttribute getDoubleAttribute(String name){
        return (DoubleAttribute)getNumAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.LongAttribute LongAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a LongAttribute
     */
    public LongAttribute getLongAttribute(String name){
        return (LongAttribute)getNumAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.CharAttribute CharAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a CharAttribute
     */
    public CharAttribute getCharAttribute(String name){
        return (CharAttribute)getAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.StringAttribute StringAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a StringAttribute
     */
    public StringAttribute getStringAttribute(String name){
        return (StringAttribute)getAttribute(name);
    }

    /**
     * This method allows you to read out a {@link com.cellular.cellular.disease.attributes.BooleanAttribute BooleanAttribute}
     * @param name the name under which the attribute you want to retrieve is registered 
     * @return the attribute under the given name
     * 
     * @throws IllegalStateException if the attribute is not registered at the {@link com.cellular.cellular.events.BehaviourAttributeEvent BehaviourAttributeEvent}
     * @throws ClassCastException if the attribute retrieved is not a BooleanAttribute
     */
    public BooleanAttribute getBoolAttribute(String name){
        return (BooleanAttribute)getAttribute(name);
    }
}

