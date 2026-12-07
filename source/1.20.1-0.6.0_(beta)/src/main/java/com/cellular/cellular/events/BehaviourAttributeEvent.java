package com.cellular.cellular.events;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.attributes.BehaviourAttribute;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

/**
 * This class manages the BehaviourAttributeEvent which is an event that happens once upon start of the game.<br>
 * It declares all attributes a DiseaseBehaviour should have. You can register a class via {@link BehaviourAttributeEvent#registerEventListenerProvider(Class) registerEventListenerProvider(Class)} or {@link BehaviourAttributeEvent#registerEventListenerProvider(Object) registerEventListenerProvider(Object)}.<br>
 * upon registration the class will be searched for Listener methods which are methods marked with {@code @BehaviourAttributeInitEvent} who have a single input parameter, that being an object of class {@link BehaviourAttributeEvent.Event}.
 */
public class BehaviourAttributeEvent {

    private BehaviourAttributeEvent(){}

    //LOGGER
    private static final Logger LOGGER = LogUtils.getLogger();

    //ANNOTATION
    /**
     * This annotation is used to signal that a method of a registered class should be used as a Listener to the {@code BehaviourAttributeEvent}
     * 
     * @see BehaviourAttributeEvent#registerEventListenerProvider(Class) registerEventListenerProvider(Class)
     * @see BehaviourAttributeEvent#registerEventListenerProvider(Object) registerEventListenerProvider(Object)
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public static @interface BehaviourAttributeInitEvent{}

    //VARIABLES FOR COORDINATING EVENT
    private static final List<Method> listeners = new ArrayList<>();
    private static boolean fired = false;

    //THE EVENT TARGET
    private static final Map<String,BehaviourAttribute<?>> attributePreset = new HashMap<>();

    //EVENT WRAPPER
    public static class Event{
        private Event(){}

        /**
         * This method allows you to register an attribute at the preset (used by all DiseaseBehaviors) as long as no other attribute exists under that name
         * @param attribute the attribute that you want to register. The value of this attribute will be reset and a copy will be made to prevent outside manipulation or preset values
         * 
         * @see BehaviourAttributeEvent#registerEventListenerProvider(Class) registerEventListenerProvider(Class)
         * @see BehaviourAttributeEvent#registerEventListenerProvider(Object) registerEventListenerProvider(Object)
         * @see BehaviourAttributeEvent.BehaviourAttributeInitEvent @BehaviourAttributeInitEvent
         */
        public void registerAttribute(BehaviourAttribute<?> attribute){
            //check if event fired already
            if(fired) throw new IllegalStateException("BehaviourAttributeEvent event already fired!");

            //check if attribute is valid
            if(attribute == null) throw new NullPointerException("attribute is null");
            
            String name = attribute.getName();
            
            //check if the name already exists in the preset
            if(attributePreset.containsKey(name)) throw new IllegalArgumentException("can not add attribute under name "+name+". already exists!");
            
            //attribute.reset(); //reset as the value of the attribute is arbitrary edit: why tho some  things might want a preset attached
            attributePreset.put(name, attribute.copy()); //add a copy so that the reference can't be manipulated later
        }
    }

    //EVENT DECLARATION
    private static final Event event = new Event();

    //LISTENER SCAVENGER
    /**
     * This method allows you to register a class to provide Listeners to the event. <br>
     * you can add a listener by annotating a method inside the given class with {@code @BehaviourAttributeInitEvent}. <br>
     * this method must have a single input parameter which is an object of the class {@link com.cellular.cellular.events.BehaviourAttributeEvent.Event BehaviourAttributeEvent.Event}
     * @param clazz the class you want to add as a Event Listener provider
     * 
     * @see BehaviourAttributeEvent.BehaviourAttributeInitEvent @BehaviourAttributeInitEvent
     */
    public static void registerEventListenerProvider(Class<?> clazz){
        for(Method method : clazz.getDeclaredMethods()){
            if(method.isAnnotationPresent(BehaviourAttributeInitEvent.class)){

                if(!Modifier.isStatic(method.getModifiers())) {
                    LOGGER.warn("method {}.{} is not static",method.getDeclaringClass().getName(),method.getName());
                    continue;
                }

                Class<?>[] params = method.getParameterTypes();
                if(params.length != 1){
                    LOGGER.warn("method {}.{} has more than one input parameter",method.getDeclaringClass().getName(),method.getName());
                    continue;
                }
                if(!Event.class.isAssignableFrom(params[0])){
                    LOGGER.warn("method {}.{} does not have a BehaviourAttributeEvent.Event as input parameter",method.getDeclaringClass().getName(),method.getName());
                    continue;
                }

                method.setAccessible(true);
                listeners.add(method);
            }
        }
    }

    /**
     * This is a overload method of {@link BehaviourAttributeEvent#registerEventListenerProvider(Class) registerEventListenerProvider(Class)} and works with an object
     * @param obj an object of the class you want to add as a Event Listener provider
     */
    public static void registerEventListenerProvider(Object obj) {
        registerEventListenerProvider(obj.getClass());
    }

    //EVENT EXECUTOR
    //!!!ONLY CELLULAR GETS TO FIRE THIS, ANY OTHER FIRING AFTER THAT WILL CRASH THE GAME!!!
    /** @hidden */
    public static void fire(){
        if(fired) throw new IllegalStateException("Event BehaviourAttributeEvent already fired");
        LOGGER.info("Firing BehaviourAttributeEvent...");
        for(Method method : listeners){
            LOGGER.info("Invoking: {}.{}",method.getDeclaringClass().getSimpleName(),method.getName());
            try{
                method.invoke(null,event);
            }catch (Exception e){
                LOGGER.error("Failed to invoke BehaviourAttributeEvent on method "+method.getDeclaringClass().getName()+"."+method.getName(),e);
            }
        }

        LOGGER.info("BehaviourAttributeEvent done!");
        LOGGER.info("Added {} attributes to preset:",attributePreset.size());
        attributePreset.forEach((name,attribute)->{
            LOGGER.info(attribute.toFormattedString());
        });

        listeners.clear();
        fired = true;
    }

    /**
     * returns the preset after the event finished
     * @return an immutable copy of the preset or {@code null} if the event hasn't finished yet
     */
    @Nullable
    public static Map<String, BehaviourAttribute<?>> getPreset(){
        if(!fired) return null;

        Map<String, BehaviourAttribute<?>> copy = new HashMap<>();

        attributePreset.forEach((name,attribute)->{
            copy.put(name, attribute.copy()); //copy the reference so that other developers can't universally change all attributes
        });

        return Map.copyOf(copy);//make it immutable
    }

    /**
     * returns the preset after the event finished
     * @return an immutable copy of the preset
     * @throws NullPointerException if the event has not fired yet
     */
    @Nullable
    public static Map<String, BehaviourAttribute<?>> getPresetOrThrow(){
        Map<String, BehaviourAttribute<?>> preset = getPreset();
        if(preset == null) throw new NullPointerException("could not retrieve preset");
        return preset;
    }

    /**
     * This method allows you to tell if a attribute is part of the preset i.e any Disease
     * @param name the name under which the attribute was registered
     * @return {@code true} if the attribute is contained withing the preset (always {@code false} if the  event has not fired yet)
     */
    public static boolean isAttributeRegistered(String name){
        if(!fired) return false;
        return attributePreset.containsKey(name);
    }
}