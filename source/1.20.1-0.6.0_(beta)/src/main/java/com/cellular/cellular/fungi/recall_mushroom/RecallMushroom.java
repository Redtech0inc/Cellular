package com.cellular.cellular.fungi.recall_mushroom;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RecallMushroom extends Item {
    
    public RecallMushroom(Properties args){
        super(args);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return Helpers.unpackPetriDish(level, player, hand, new ItemStack(AllItems.RECALL_MUSHROOM.get()));
    }
}
