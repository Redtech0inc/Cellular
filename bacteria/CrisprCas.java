package com.cellular.cellular.bacteria;

import java.util.List;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.essentials.PetriDish;
import com.cellular.cellular.helpers.HeatUtils;
import com.cellular.cellular.helpers.Helpers;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class CrisprCas extends Item {

    public static final String SEQUENCE_A_TAG = "SequenceA";
    public static final String SEQUENCE_B_TAG = "SequenceB";

    public static final Component NO_SEQUENCE_DISPLAY = Component.translatable("item.cellular.crispr_petri_dish.no_sequence");
    
    public CrisprCas(Properties args){
        super(args);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag nbt = stack.getTag();

        Component sequenceA = NO_SEQUENCE_DISPLAY.copy().withStyle(ChatFormatting.GRAY,ChatFormatting.BOLD);
        Component sequenceB = NO_SEQUENCE_DISPLAY.copy().withStyle(ChatFormatting.GRAY,ChatFormatting.BOLD);

        if (nbt == null) {
            tooltip.add(assembleCrisprInfoComponent(sequenceA, sequenceB));
            tooltip.add(HeatUtils.TEMP_DISPLAY.copy().append(Component.literal("22.5°C").withStyle(ChatFormatting.AQUA,ChatFormatting.BOLD)));
            return;
        }

        boolean isSterile = HeatUtils.isDead(nbt);

        if(!isSterile){
            if (nbt.contains(SEQUENCE_A_TAG, Tag.TAG_STRING)){
                String strID = nbt.getString(SEQUENCE_A_TAG);
                ResourceLocation id = ResourceLocation.tryParse(strID);
                if (id != null) sequenceA = DiseaseUtils.getDiseaseComponentNameFromID(id).copy().withStyle(ChatFormatting.BOLD);
                else {
                    nbt.remove(SEQUENCE_A_TAG);
                    stack.setTag(nbt);
                }
            }
            if (nbt.contains(SEQUENCE_B_TAG, Tag.TAG_STRING)){
                String strID = nbt.getString(SEQUENCE_B_TAG);
                ResourceLocation id = ResourceLocation.tryParse(strID);
                if (id != null) sequenceB = DiseaseUtils.getDiseaseComponentNameFromID(id).copy().withStyle(ChatFormatting.BOLD);
                else {
                    nbt.remove(SEQUENCE_B_TAG);
                    stack.setTag(nbt);
                }
            }

            tooltip.add(assembleCrisprInfoComponent(sequenceA, sequenceB));

            if (sequenceA.equals(sequenceB)) {
                tooltip.add(Component.translatable("item.cellular.crispr_petri_dish.matching").withStyle(ChatFormatting.GRAY));
            }
        }

        HeatUtils.addTempIfMissing(nbt, stack);
        int temp = HeatUtils.getTemp(nbt);
        
        tooltip.add(
            HeatUtils.TEMP_DISPLAY.copy().append(
                HeatUtils.getTempComponent(nbt).withStyle(ChatFormatting.AQUA,ChatFormatting.BOLD)
            )
        );

        if(temp >= HeatUtils.burnTemp()){
            tooltip.add(
                HeatUtils.SEARING_WARNING.copy().withStyle(ChatFormatting.BOLD)
            );
        }else if(temp <= HeatUtils.freezeTemp()){
            tooltip.add(
                HeatUtils.FREEZING_WARNING.copy().withStyle(ChatFormatting.BOLD)
            );
        }

        if(isSterile){
            tooltip.add(Component.translatable("item.cellular.bacteria_petri_dish.dead").withStyle(ChatFormatting.GRAY));
            tooltip.add(
                PetriDish.getCrouchToRemoveText().withStyle(ChatFormatting.GRAY)
            );
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int index, boolean selectedIsVanillaIndex) {
        HeatUtils.addTempIfMissing(stack);
        HeatUtils.simulateTemp(stack, level, owner);
        CompoundTag tag = stack.getOrCreateTag();
        if(!tag.contains("Color",Tag.TAG_INT)){
            tag.putInt("Color", Helpers.getRandomColor(level.getRandom()));
            stack.setTag(tag);
        }
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if(!player.isCrouching()) return InteractionResultHolder.pass(stack);

        CompoundTag tag = stack.getOrCreateTag();

        if(!tag.getBoolean("Sterile")) return InteractionResultHolder.pass(stack);

        return InteractionResultHolder.success(new ItemStack(Items.GLASS_BOTTLE));
    }

    private Component assembleCrisprInfoComponent(Component seqA, Component seqB){
        return Component.literal("").withStyle(ChatFormatting.RESET).append(
            seqA
        ).append(
            Component.literal(" 8< ")
        ).append(
            seqB
        );
    }
}