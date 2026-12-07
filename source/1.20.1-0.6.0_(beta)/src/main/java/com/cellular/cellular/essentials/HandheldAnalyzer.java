package com.cellular.cellular.essentials;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

    
public class HandheldAnalyzer extends Item {
        
    public HandheldAnalyzer(Properties args){
        super(args);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if(!level.isClientSide && player instanceof ServerPlayer serverPlayer){
            MenuProvider provider = new SimpleMenuProvider(
                (id, inv, p)->new AnalyzerGUI.HandHeldAnalyzerMenu(id, inv, p.getInventory().selected),
                Component.translatable("item.cellular.handheld_analyzer")
            );

            serverPlayer.openMenu(provider);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);

    }
}
