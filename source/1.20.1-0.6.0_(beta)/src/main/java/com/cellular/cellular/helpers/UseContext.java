package com.cellular.cellular.helpers;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public record UseContext(Level level, LivingEntity user, ItemStack stack, boolean simulated) {
    //note to dev: simulated means just checking what would happen and not making it actually happen
    
    public boolean isClientSide(){
        return level.isClientSide;
    }

    public EntityType<?> entityType(){
        return user.getType();
    }

    public Item item(){
        return stack.getItem();
    }

    public List<ItemStack> getUserHands(){
        return Helpers.getHandSlots(user);
    }

    @Nullable
    public EntityHitResult getEntityUserIsLookingAt(double reach){ //note to self: omg i'am just as trash at naming stuff as forge
        Vec3 eyePos = user.getEyePosition(1.0F);
        Vec3 lookVec = user.getViewVector(1.0F);

        Vec3 endVec = eyePos.add(lookVec.scale(reach));

        AABB bb = user.getBoundingBox().expandTowards(lookVec.scale(reach)).inflate(1);

        return ProjectileUtil.getEntityHitResult(level, user, eyePos, endVec, bb, (entity)-> entity != user &&  entity.isPickable());
    }
}