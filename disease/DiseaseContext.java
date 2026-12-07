package com.cellular.cellular.disease;


import java.util.Map;

import com.cellular.cellular.disease.attributes.BehaviourAttribute;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
  * This is a record containing:<br>
  * Disease Type<br>
  * Age of the disease<br>
  * SpecialTicksPassed (how often it already tried to spread and or mutate)<br>
  * LivingEntity<br>
  * Entity Type<br>
*/
public record DiseaseContext(DiseaseType type, long age, long specialTicksPassed, LivingEntity entity, Map<String, BehaviourAttribute<?>> attributes) {
    public EntityType<?> entityType(){
        return entity == null ? null : entity.getType();
    }

    public DiseaseContext copy(){
        return new DiseaseContext(type, age, specialTicksPassed, entity, attributes);
    }

    @Override
    public final String toString() {
        String entityString = entity.getType().toShortString()+"("+entity.getUUID().toString()+") named: "+entity.getName().getString();
        return "Disease Context Values: type:"+type.getName().getString()+", age:"+age+", STP:"+specialTicksPassed+", entity:"+entityString;
    }
}
