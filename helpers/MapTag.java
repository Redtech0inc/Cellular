package com.cellular.cellular.helpers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * The Map Tag is a Custom way to save maps as NBT tags. Although it is not a tag in the conventional way
 * as it saves like SaveData and not like normal tags (i was to dumb to make it like an actual tag)
 * 
 * due to the fact of it being a map it shares most functions of a map
 * @see java.util.Map
 */
public class MapTag {
    
    private final ListTag keys;
    private final ListTag values;

    private final String name;

    /** create a new empty MapTag */
    public MapTag(String name){
        this.name = name;
        this.keys = new ListTag();
        this.values = new ListTag();
    }

    /** 
     * create a new MapTag with set values (keep in mind that key and value list must equal in length)
     * @throws IllegalStateException if the length of both maps is not the same
    */
    public MapTag(String name, ListTag keys, ListTag values){
        if(keys.size() != values.size()) throw new IllegalStateException("MapTag "+name+" attempted to load Key and Value set of different length");
        this.name = name;
        this.keys = keys.copy();
        this.values = values.copy();
    }

    private static boolean tagsEqual(Tag tag1, Tag tag2){
        return tag1.getId()==tag2.getId()
            && tag1.getAsString().equals(tag2.getAsString());
    }

    private static int getIndex(ListTag list ,Tag searchedTag){
        for(int i = 0; i<list.size(); i++){
            Tag tag = list.get(i);
            if(tagsEqual(tag, searchedTag)){
                return i;
            }
        }

        return -1; //-1 means not there
    }

    /**
     * put a new value under a key in the map
     * @param key the tag under which to put it
     * @param value the value you want to put under the given key
     */
    public void put(Tag key, Tag value){
        int index = getIndex(keys, key);
        if(index == -1){
            keys.add(key);
            values.add(value);
        }else{
            values.set(index, value);
        }
    }

    /**
     * gets a value for a key in the map
     * @param key the tag whose value to look for
     * @return the value registered under this tag
     */
    public Tag getValue(Tag key){
        int index = getIndex(keys, key);
        if(index == -1) return null;
        return values.get(index);
    }

    /**
     * this checks if a key is contained within the map
     * @param key the tag under which to look for
     * @return {@code true} if the given key is contained in the map
     */
    public boolean containsKey(Tag key){
        return keys.contains(key);
    }

    /**
     * returns the size of the map 
     * @return the size of the keys list -> size of the map
     */
    public int size(){
        return keys.size();
    }

    /**
     * gets a copy of the keys ListTag (named this way because of recognition!)
     * @return a copy of the {@code ListTag} of the key values
     */
    public ListTag keySet(){
        return keys.copy();
    }

    /** gets a copy of the values ListTag
     * (named this way because of recognition!)*/
    public ListTag valueSet(){
        return values.copy();
    }

    /** 
     * This method saves on to a compoundTag and then returns it
     * @param tag a tag that is should write it's self to
     * @return {@code tag net.minecraft.nbt.CompoundTag} the tag wit the data saved on it
     */
    public CompoundTag save(CompoundTag tag){
        tag.put(name+"Keys", keys);
        tag.put(name+"Values", values);
        return tag;
    }
    
    /**
     * this method loads a MapTag from a CompoundTag
     * @param name the name under which the tag was saved (te name given in thew constructor)
     * @param tag the tag to read from
     * @param keyTagType the type of the key TagList (will be empty if not the right tag type -> IllegalStateException)
     * @param valueTagType the type of the value TagList (will be empty if not the right tag type -> IllegalStateException)
     * @return {@code MapTag} the deserialized MapTag
     */
    public static MapTag load(String name, CompoundTag tag, int keyTagType, int valueTagType){
        ListTag keys = tag.getList(name+"Keys", keyTagType);
        ListTag values = tag.getList(name+"Values", valueTagType);
        return new MapTag(name, keys, values);
    }

    /**
     * this method can check if a MapTag under the given name has save data on the CompoundTag (does not check for equal length or right type under the expected namespaces just if the namespaces exist)
     * @param tag the Compound tag to read from
     * @param name the name of te MapTag to check for
     * @return {@code true} if the required namespaces exist
     */
    public static boolean isTagValid(CompoundTag tag, String name){
        return tag.contains(name+"Keys") && tag.contains(name+"Values");
    }
}
