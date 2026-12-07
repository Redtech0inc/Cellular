package com.cellular.cellular.events.disease;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;

import com.cellular.cellular.Config;
import com.cellular.cellular.events.disease.DiseaseEvent.DiseaseEventSubscriber;
import com.cellular.cellular.helpers.Helpers;
import com.mojang.logging.LogUtils;

/**
 * This class orchestrates all disease events and is the main driver for most of cellulars events
 */
public class DiseaseEventController {
    private DiseaseEventController(){}

    private static record DiseaseEventListener(MethodHandle handle, Class<?>declaringClass ,String methodName, int priority) {}

    private static final Logger LOGGER = LogUtils.getLogger();

    private static boolean ready = false;

    private static Optional<Boolean> logListeners = Optional.empty();

    static void markReady(){  //!NOTE TO SELF: ONLY USE IN DiseaseEventControllerFMLListener NEVER USE ELSE WHERE
        if(!ready) LOGGER.info("DiseaseEventController can now fire events");
        ready = true;
    }
    
    private static final Map<Class<? extends DiseaseEvent>,List<DiseaseEventListener>> listenersMap = new HashMap<>(); //stores what methods listen to what event
    //private static boolean done = false;

    /**
     * This method allows you to create a new pool of listeners for a specified event <br>
     * TIMING: this method should be called before the commonSetup phase since all listener pools should exist by then (main class constructor is fine)
     * @param eventClass the class of the event you want to create a listener pool for
     */
    public static void createEventListenerPool(Class<? extends DiseaseEvent> eventClass){
        if(eventClass == null) throw new NullPointerException("argument parsed can not be null");
        if(listenersMap.containsKey(eventClass)) throw new IllegalStateException("Cannot register a event class twice "+eventClass.getName()+" is already registered");
        
        listenersMap.put(eventClass, new ArrayList<>()); //add a new listener pool

        LOGGER.info("added event class {}",eventClass.getSimpleName());
    }

    /**
     * This allows you to register a class as a provider of listeners <br>
     * NOTE: all listeners must be public, static and have only one input parameter that is a sub class of {@link com.cellular.cellular.events.disease.DiseaseEvent DiseaseEvent} <br>
     * which also has been registered at {@link DiseaseEventController#createEventListenerPool(Class) createEventListenerPool(Class)} otherwise the listener can not find its listener pool<br>
     * TIMING: This method is best called during or after the commonSetup phase although listeners can be registered at any time
     * @param clazz the class that has methods annotated with {@link com.cellular.cellular.events.disease.DiseaseEvent.DiseaseEventSubscriber @DiseaseEventSubscriber}
     */
    public static void registerListenerClass(Class<?> clazz){
        //if(done) throw new IllegalStateException("registration finished you can no longer register any listener classes");
        if(clazz == null) throw new NullPointerException("can not use null as listener provider");

        if(!logListeners.isPresent()){
            logListeners = Optional.of(Config.SHOW_DISEASE_EVENT_LISTENER_REGISTRATION.get());
        }

        MethodHandles.Lookup lookup = MethodHandles.lookup();
        int methodsRegistered = 0;
        for(Method method : clazz.getDeclaredMethods()){
            if(!method.isAnnotationPresent(DiseaseEventSubscriber.class)) continue;

            if(!Modifier.isStatic(method.getModifiers())){
                LOGGER.warn("Cannot add {}.{} - Needs to support static access",method.getDeclaringClass().getName(),method.getName());
                continue;
            }

            if(method.getParameterCount() != 1) { //put here so it makes sense for a method to be told no (other wise programmer gets warnings for non annotated methods)
                LOGGER.warn("Cannot add {}.{} - Needs to have only one parameter",method.getDeclaringClass().getName(),method.getName());
                continue;
            }

            DiseaseEventListener listener = null;
            try{
                MethodHandle handle = lookup.unreflect(method).asType(MethodType.methodType(void.class, DiseaseEvent.class));
                listener = new DiseaseEventListener(handle, method.getDeclaringClass(), method.getName(), method.getAnnotation(DiseaseEventSubscriber.class).priority()); //has to have the annotation (otherwise won#t get flagged)
                methodsRegistered++;
            }catch(Exception e){
                LOGGER.error("an unexpected error occurred whilst attempting to create a MethodHandle for "+method.getDeclaringClass().getName()+"."+method.getName(),e);
            }

            if(listener == null) {
                LOGGER.warn("an unknown error occurred whilst attempting to create a Listener object for {}.{}",method.getDeclaringClass().getName(),method.getName());
                continue;
            }

            Class<?> paramClass = method.getParameterTypes()[0];
            List<DiseaseEventListener> list = listenersMap.get(paramClass);
            if(list != null) {
                int i = 0;
                while(i < list.size() && list.get(i).priority() <= listener.priority()){
                    i++;
                }
                list.add(i,listener);
                if(logListeners.isPresent() && logListeners.get()) LOGGER.info("added method {}.{} to listener pool {} ({} priority inserted at {} index)",method.getDeclaringClass().getSimpleName(),method.getName(),paramClass.getSimpleName(),Helpers.getGrammaticallyCorrectNumberSuffix(listener.priority()),Helpers.getGrammaticallyCorrectNumberSuffix(i));
            }else{
                LOGGER.warn("could not find a fitting listener pool for {}.{} (existing listener pools:{})", method.getDeclaringClass().getName(), method.getName(), listenersMap.keySet());
            }
        }
        if(methodsRegistered == 0) LOGGER.warn("class {} did not register any DiseaseEvent subscribers (check logs or remove the DiseaseEventController.registerListenerClass call)", clazz.getName());
        else LOGGER.info("{} registered {} DiseaseEvent listener(s)",clazz.getSimpleName(),methodsRegistered);
    }

    /**
     * This method allows you to fire and alarm all listeners connected to the given event
     * @param eventObj a event object that extends {@link com.cellular.cellular.events.disease.DiseaseEvent DiseaseEvent}
     * @throws IllegalStateException if the controller has not been marked ready yet (this is done with the FMLLoadComplete phase to insure that everyone had time to register events and listeners)
     */
    public static synchronized void fire(DiseaseEvent eventObj){ //! note to me: make sure that "synchronized" does not create a problem here
        if(!ready) throw new IllegalStateException("Controller not ready yet (wait until FMLLoadingCompleteEvent fired)");

        if(eventObj == null) throw new NullPointerException("can not parse null event");

        Class<?> eventClass = eventObj.getClass();
        if(!listenersMap.containsKey(eventClass)) throw new IllegalStateException("cannot find listener pool for "+eventClass.getName()+" as it has not been registered as a callable event");

        List<DiseaseEventListener> listeners = listenersMap.get(eventClass);

        for(DiseaseEventListener listener : listeners){
            if(eventObj.isCanceled()) {
                LOGGER.info("event {}(called at {}) was canceled",eventClass.getSimpleName(),eventObj.getGameTick());
                break;
            }

            try{
                listener.handle().invokeExact(eventObj);
            }catch(Throwable t){
                LOGGER.error("encountered an error whilst invoking {}.{}", listener.declaringClass().getSimpleName(), listener.methodName, t);
            }
        }
    }

    /**
     * This method tells you if the DiseaseEventController is marked as ready
     * @return {@code true} if the FMLLoadComplete phase has finished
     */
    public static boolean canFireEvent(){
        return ready;
    }
}