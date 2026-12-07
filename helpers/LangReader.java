package com.cellular.cellular.helpers;

import java.util.LinkedList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class LangReader{
    
    public static List<MutableComponent> getComponentByKey(String itemKey,int amountToIterateOver, @Nullable String unableToFindText, @Nullable Boolean bindInKey) {
        if (unableToFindText == null) unableToFindText = "Unable to find json tag: ";
        if(bindInKey == null) bindInKey = true;
        List<MutableComponent> list = new LinkedList<MutableComponent>();
        for (int i=0; i<amountToIterateOver; i++) {
            String newKey = itemKey + "." + i;
            if (Language.getInstance().has(newKey)) {
                list.add(Component.translatable(newKey));
            }else {
                if(bindInKey) list.add(Component.literal(unableToFindText+newKey));
                else list.add(Component.literal(unableToFindText));
            }
        }
        return list;
    }

    public static MutableComponent getComponentByKey(String itemKey, @Nullable String unableToFindText, @Nullable Boolean bindInKey){
        if (unableToFindText == null) unableToFindText = "Unable to find json tag: ";
        if(bindInKey == null) bindInKey = true;
        if (Language.getInstance().has(itemKey)) {
            return Component.translatable(itemKey);
        }else{
            if(bindInKey) return Component.literal(unableToFindText+itemKey);
            else return Component.literal(unableToFindText);
        }
    }
}
