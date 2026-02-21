package com.cellular.cellular.helpers;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LevelHandler {
        public static void spawnItemStack(Level level, BlockPos pos, ItemStack stack) {
            if (level.isClientSide) return;
            if(stack.isEmpty()) return;

            ItemEntity itemStack = new ItemEntity(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack.copy()
            );

            itemStack.setDefaultPickUpDelay();
            level.addFreshEntity(itemStack);
        }

        public static void spawnItem(Level level, BlockPos pos, Item item) {
            if (level.isClientSide) return;
            ItemStack stack = new ItemStack(item);

            ItemEntity itemStack = new ItemEntity(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack.copy()
            );

            itemStack.setDefaultPickUpDelay();
            level.addFreshEntity(itemStack);
        }
    }
