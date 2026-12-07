package com.cellular.cellular.bacteria;

import java.util.List;

import javax.annotation.Nullable;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseCarrier;
import com.cellular.cellular.essentials.PetriDish;
import com.cellular.cellular.helpers.HeatUtils;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.SyringeItem;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class BacteriaPetriDish extends Item implements DiseaseCarrier {

    public static final String BIO_SYNTHESIS_TAG = "BioSynthesis";
    public static final byte BIO_SYNTHESIS_TAG_TYPE = Tag.TAG_COMPOUND;

    public static final String BIO_SYNTHESIS_ITEM_TAG = "Item";
    public static final byte BIO_SYNTHESIS_ITEM_TAG_TYPE = Tag.TAG_COMPOUND;

    public static final String BIO_SYNTHESIS_TIME_TAG = "MaxTicksSynthesized";
    public static final byte BIO_SYNTHESIS_TIME_TAG_TYPE = Tag.TAG_INT;

    public static final int LINES_SHOWN = 20;
    
    public BacteriaPetriDish(Properties args){
        super(args);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag tooltipFlag) {
        CompoundTag tag = stack.getOrCreateTag();
        ListTag diseaseList = SyringeItem.getDiseaseListTagOrNull(tag);
        if(diseaseList == null || diseaseList.isEmpty()) {
            if(HeatUtils.isDead(stack)){
                tooltip.add(Component.translatable("item.cellular.bacteria_petri_dish.dead").withStyle(ChatFormatting.GRAY));
                tooltip.add(PetriDish.getCrouchToRemoveText().withStyle(ChatFormatting.GRAY));
                
            }else tooltip.add(Component.translatable("item.cellular.bacteria_petri_dish.inactive").withStyle(ChatFormatting.GRAY));
        }
        //tag can't be null other wise getDiseaseOrNull returns null
        HeatUtils.addTempIfMissing(tag, stack);
        int temp = HeatUtils.getTemp(tag);
        
        tooltip.add(
            HeatUtils.TEMP_DISPLAY.copy().append(
                HeatUtils.getTempComponent(tag).withStyle(ChatFormatting.AQUA,ChatFormatting.BOLD)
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

        if(tag.contains("BioSynthesis")){
            CompoundTag synthesisTag = tag.getCompound("BioSynthesis");
            
            int maxTicksSynthesized = synthesisTag.getInt("MaxTicksSynthesized");
            int ticksSynthesized = synthesisTag.getInt("TicksSynthesized");

            maxTicksSynthesized = maxTicksSynthesized == 0 ? 1 : maxTicksSynthesized;

            ItemStack encodedStack = ItemStack.of(synthesisTag.getCompound("Item"));
            if(encodedStack.isEmpty()) {
                tag.remove("BioSynthesis");
                stack.setTag(tag);
                return;
            }

            double linesPerTick = LINES_SHOWN / (double)maxTicksSynthesized;

            int linesColored = (int)Math.floor(linesPerTick * ticksSynthesized);

            String litLines = "";
            for(int i=0;i<linesColored;i++){
                litLines+="|";
            }
            String restLines = "";
            for(int i=0;i<(20-litLines.length());i++){
                restLines+="|";
            }

            tooltip.add(
                Component.translatable("item.cellular.bacteria_petri_dish.synthesizing").withStyle(ChatFormatting.BOLD).append(
                    Component.literal(encodedStack.getCount()+"x"+encodedStack.getDisplayName().getString()).append(
                        Component.literal(": ")
                    )
                )
            );
            tooltip.add(
                Component.literal("[").withStyle(ChatFormatting.GRAY).append(
                    Component.literal(litLines).withStyle(ChatFormatting.WHITE).append(
                        Component.literal(restLines).withStyle(ChatFormatting.GRAY).append(
                            Component.literal("]").withStyle(ChatFormatting.GRAY)
                        )
                    )
                )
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

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
        return itemStack;
    }

    public static boolean canBiosynthesis(ItemStack stack){
        if(stack.isEmpty()) return false;
        CompoundTag tag = stack.getOrCreateTag();
        HeatUtils.addTempIfMissing(tag, stack);
        int temp = HeatUtils.getTemp(tag);
        
        if(temp >= HeatUtils.deathTemp()) HeatUtils.die(tag, stack);
        else if(temp >= HeatUtils.comfortTemp()) return true;
        return false;
    }

    @Override
    public List<Disease> getDiseases(ItemStack stack) {
        return SyringeItem.getDiseaseList(stack);
    }

    @Override
    public ListTag getDiseasesTag(ItemStack stack) {
        return SyringeItem.getDiseaseListTag(stack);
    }

    @Override
    public boolean hasDisease(ItemStack stack) {
        return SyringeItem.getDiseaseListTagOrNull(stack) == null;
    }
}
