package com.cellular.cellular.helpers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public class MapTag {
    
    private final ListTag keys;
    private final ListTag values;

    private final String name;

    public MapTag(String name){
        this.name = name;
        this.keys = new ListTag();
        this.values = new ListTag();
    }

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

    public void put(Tag key, Tag value){
        int index = getIndex(keys, key);
        if(index == -1){
            keys.add(key);
            values.add(value);
        }else{
            values.set(index, value);
        }
    }

    public Tag getValue(Tag key){
        int index = getIndex(keys, key);
        if(index == -1) return null;
        return values.get(index);
    }

    public boolean containsKey(Tag key){
        return keys.contains(key);
    }

    public int size(){
        return keys.size();
    }

    //named this way because of recognition!
    public ListTag keySet(){
        return keys.copy();
    }

    public ListTag valueSet(){
        return values.copy();
    }

    public CompoundTag save(CompoundTag tag){
        tag.put(name+"Keys", keys);
        tag.put(name+"Values", values);
        return tag;
    }

    public static MapTag load(String name, CompoundTag tag, int keyTagType, int valueTagType){
        ListTag keys = tag.getList(name+"Keys", keyTagType);
        ListTag values = tag.getList(name+"Values", valueTagType);
        return new MapTag(name, keys, values);
    }

    public static boolean isTagValid(CompoundTag tag, String name){
        return tag.contains(name+"Keys") && tag.contains(name+"Values");
    }
}
