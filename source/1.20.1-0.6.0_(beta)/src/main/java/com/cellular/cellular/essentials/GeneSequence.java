package com.cellular.cellular.essentials;

import java.util.List;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.DiseaseBehaviourComponent;
import com.cellular.cellular.disease.DiseaseUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class GeneSequence extends Item {

    public static final String SEQUENCE_TAG_NAME = "SequenceID";
    public static final byte SEQUENCE_TAG_TYPE = Tag.TAG_STRING;

    public GeneSequence(Properties args){
        super(args);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag tooltipFlag) {
        CompoundTag tag = stack.getTag();
        MutableComponent output = Component.literal("").withStyle(ChatFormatting.RESET).append(
            Component.literal("Sequence: ").withStyle(ChatFormatting.AQUA)
        );

        if(tag == null || !tag.contains(SEQUENCE_TAG_NAME, SEQUENCE_TAG_TYPE)) {
            tooltip.add(output.append(Component.literal("EMPTY").withStyle(ChatFormatting.GRAY,ChatFormatting.ITALIC)));
            return;
        }

        ResourceLocation id = ResourceLocation.tryParse(tag.getString(SEQUENCE_TAG_NAME));
        if(id == null){ //invalid id -> reset id tag
            removeSequenceID(stack, tag);
            return;
        }

        Component sequence = DiseaseUtils.getDiseaseComponentNameFromID(id);

        if (sequence == null){
            removeSequenceID(stack, tag); //invalid because i couldn't find it as a DiseaseBehaviour Component
            return;
        }

        tooltip.add(output.append(sequence.copy().withStyle(ChatFormatting.BOLD)));
    }

    public static void setSequence(ItemStack stack, DiseaseBehaviourComponent component){
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(SEQUENCE_TAG_NAME, component.getId().toString());
    }

    public static void setSequence(ItemStack stack, ResourceLocation componentID){
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(SEQUENCE_TAG_NAME, componentID.toString());
    }

    public static void removeSequenceID(ItemStack stack){
        if(stack.getTag() == null) return;
        removeSequenceID(stack, stack.getTag());
    }

    private static void removeSequenceID(ItemStack stack, CompoundTag tag){
        tag.remove(SEQUENCE_TAG_NAME);
        stack.setTag(tag);
    }
}