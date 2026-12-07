package com.cellular.cellular.essentials;

import java.util.List;

import javax.annotation.Nullable;

import com.cellular.cellular.AllItems;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class PetriDish extends Item {

    public static final Component INCUBATION_DISPLAY = Component.translatable("tooltip.cellular.petri_dish.incubating");

    public static final int LINES_SHOWN = 20;
    
    public PetriDish(Properties args){
        super(args);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(getCrouchToRemoveText().withStyle(ChatFormatting.GRAY));

        CompoundTag tag = stack.getTag();
        if(tag == null) return;
        if(!tag.contains("TicksIncubated") || !tag.contains("IncubationPeriod")) return;

        int incubationPeriod = tag.getInt("IncubationPeriod");
        int ticksIncubated = tag.getInt("TicksIncubated");

        double linesPerTick = LINES_SHOWN / (double)incubationPeriod;

        int linesColored = (int)Math.floor(linesPerTick * ticksIncubated);

        String litLines = "";
        for(int i=0;i<linesColored;i++){
            litLines+="|";
        }
        String restLines = "";
        for(int i=0;i<(20-litLines.length());i++){
            restLines+="|";
        }

        tooltip.add(
            INCUBATION_DISPLAY.copy().append(
                Component.literal("[").withStyle(ChatFormatting.GRAY).append(
                    Component.literal(litLines).withStyle(ChatFormatting.WHITE).append(
                        Component.literal(restLines).withStyle(ChatFormatting.GRAY).append(
                            Component.literal("]").withStyle(ChatFormatting.GRAY)
                        )
                    )
                )
            )
        );
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if(level.isClientSide) return InteractionResultHolder.pass(stack);
        if(!player.isCrouching()) return InteractionResultHolder.pass(stack);

        for(int i=0;i<stack.getCount();i++){
            if(level.getRandom().nextFloat() < 0.1){ //10% chance
                ItemStack nugget = new ItemStack(AllItems.NUTRIENT_AGAR_NUGGET.get());
                if(!player.getInventory().add(nugget)) player.drop(nugget, false);
            }
        }

        return InteractionResultHolder.success(new ItemStack(Items.GLASS_BOTTLE));
    }

    public static void incubate(ItemStack stack, int incubationAmount){
        CompoundTag tag = stack.getTag();
        if(tag == null) return;
        if(!tag.contains("TicksIncubated") || !tag.contains("IncubationPeriod")) return;

        int ticksIncubated = tag.getInt("TicksIncubated");

        tag.putInt("TicksIncubated", ticksIncubated+=incubationAmount);
        stack.setTag(tag);
    }

    public static MutableComponent getCrouchToRemoveText(){
        Minecraft mc = Minecraft.getInstance();
        String crouchKey = mc.options.keyShift.getTranslatedKeyMessage().getString();
        String useKey = mc.options.keyUse.getTranslatedKeyMessage().getString();
        
        return Component.literal("["+crouchKey+"] + ["+useKey+"] ").append(Component.translatable("tooltip.cellular.petri_dish.remove_text"));
    }
}
