package com.cellular.cellular.fungi.color_mushroom;

import java.util.List;
import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

import com.cellular.cellular.essentials.PetriDish;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ColorMushroomItem extends Item {
    
    public ColorMushroomItem(Properties args){
        super(args);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        String hex = Component.translatable("item.cellular.color_mushroom_petri_dish.no_color").getString();
        UnaryOperator<Style> styleOperator = style->style.withColor(ChatFormatting.WHITE);
        String producedItems = "NaN/NaN";

        CompoundTag tag = stack.getTag();
        if(tag != null){
            if(tag.contains("Color")){
                int color = tag.getInt("Color");
                hex = String.format("#%06X", color);
                styleOperator = style->style.withColor(color);
            }

            if(tag.contains("ColorName")){
                hex = tag.getString("ColorName");
            }

            if(tag.contains("CreationTime")){
                Long creationTime = tag.getLong("CreationTime");
                producedItems = ColorMushroomConverting.calculateProducedItems(creationTime)+"/"+ColorMushroomConverting.MAX_PRODUCTION;
            }
        }

        tooltip.add(Component.translatable("item.cellular.color_mushroom_petri_dish.color").append(
            Component.literal(" "+hex).withStyle(styleOperator)
        ));

        tooltip.add(Component.translatable("item.cellular.color_mushroom_petri_dish.produced").append(
            Component.literal(" "+producedItems)
        ));

        tooltip.add(PetriDish.getCrouchToRemoveText().withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int idkInt, boolean somethingBool) {
        CompoundTag tag = stack.getTag();
        if(tag == null) return;

        if(tag.contains("GrowItem") && !tag.contains("CreationTime")){
            tag.putLong("CreationTime", System.currentTimeMillis());
            stack.setTag(tag);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if(!player.isCrouching()) return InteractionResultHolder.pass(stack);
        stack = new ItemStack(Items.GLASS_BOTTLE);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean isEnchantable(ItemStack p_41456_) {
        return false;
    }
}
