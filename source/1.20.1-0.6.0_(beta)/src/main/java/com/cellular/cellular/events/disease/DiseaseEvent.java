package com.cellular.cellular.events.disease;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.Disease.DiseaseBehaviour;

import net.minecraft.nbt.CompoundTag;

/**
 * This is the base class for all disease bound events
 */
public abstract class DiseaseEvent {

    /**
     * This interface is the annotation used to mark methods for the DiseaseEventController <br>
     * (why it is here? i though  it would be more natural for the DiseaseEventSubscriber annotation to be in the DiseaseEvent class)<br>
     * PRIORITY: use of input priority, the higher this number is the further back it is in the listener pool (i.e it executes later)
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public static @interface DiseaseEventSubscriber{ //just here for the controller class
        int priority() default 0;
    }
    
    private boolean canceled = false;
    private final long gameTick;
    private final Disease disease;

    /**
     * @param gameTick the game tick the event was called on (should be a value retrieved from {@link net.minecraft.world.level.Level#getGameTime() Level.getGameTime})
     * @param disease the disease that called the event (is connected to it)
     */
    public DiseaseEvent(long gameTick, Disease disease){
        this.gameTick = gameTick;
        this.disease = disease;
    }

    /**
     * This method will make the {@link com.cellular.cellular.events.disease.DiseaseEventController DiseaseEventController} stop calling anymore listeners after te method that called it <br>
     * WARNING: do not use this method unless you know what you are doing
     */
    public void cancel(){
        canceled = true;
    }

    /**
     * This method is mostly just used by the {@link com.cellular.cellular.events.disease.DiseaseEventController DiseaseEventController} to get if the event was canceled
     * @return {@code true} if the event was canceled (unless you store the event object somewhere you will probably not get a {@code true} reading)
     */
    public boolean isCanceled(){
        return canceled;
    }

    /**
     * This method allows you to get the Disease that caused the event
     * @return the {@link com.cellular.cellular.disease.Disease Disease} linked to this event
     */
    public Disease getDisease(){
        return disease;
    }

    /**
     * This method allows you to get the behaviour of the Disease that caused the event (this is just a wrapper)
     * @return the {@link com.cellular.cellular.disease.Disease.DiseaseBehaviour DiseaseBehaviour} from the Disease linked to this event
     */
    public DiseaseBehaviour getBehaviour(){
        return disease.getBehaviour();
    }

    /**
     * This method allows you to get the type of the Disease that caused the event (this is just a wrapper)
     * @return the {@link com.cellular.cellular.disease.DiseaseType DiseaseType} from the Disease linked to this event
     */
    public DiseaseType getType(){
        return disease.getType();
    }

    /**
     * This method allows you to get a CompoundTag version of the Disease that caused the event
     * @return a serialized version of the Disease linked to this event
     */
    public CompoundTag getTag(){
        return disease.save(new CompoundTag());
    }

    /**
     * This method allows you to save the Disease that caused the event
     * @param tag the tag you want to save it onto
     * @return the given tag with the Disease linked to this event serialized on to it
     */
    public CompoundTag getTag(CompoundTag tag){
        return disease.save(tag);
    }

    /**
     * This method tells you the game tick it was called on
     * @return the game tick as a long (should be a value retrieved from {@link net.minecraft.world.level.Level#getGameTime() Level.getGameTime})
     */
    public long getGameTick(){
        return gameTick;
    }

    /** @hidden */
    @Override
    public abstract String toString();
}