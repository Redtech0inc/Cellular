package com.cellular.cellular.essentials;

import java.util.List;

import javax.annotation.Nullable;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseCarrier;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;
import com.cellular.cellular.helpers.HeatUtils;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.SyringeItem;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class BloodTestTube extends Item implements DiseaseCarrier{

    public static final int LINES_SHOWN = 20;

    private static Advancement cachedBacteriaAdvancement = null;
    private static Advancement cachedVirusAdvancement = null;
    
    public BloodTestTube(Properties args){
        super(args);
    }

    public static boolean initAdvancementCache(MinecraftServer server){
        if(cachedBacteriaAdvancement == null) cachedBacteriaAdvancement = Helpers.getAdvancement(
            server, ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "bacteria_test_tube")
        );

        if(cachedVirusAdvancement == null) cachedVirusAdvancement = Helpers.getAdvancement(
            server, ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "virus_test_tube")
        );

        return cachedBacteriaAdvancement != null && cachedVirusAdvancement != null;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int index, boolean selectedIsVanillaIndex) {
        if(level.isClientSide()) return;

        CompoundTag tag = stack.getTag();
        if(tag == null) return;

        HeatUtils.addTempIfMissing(tag, stack);
        HeatUtils.simulateTemp(stack, level, owner);

        if(HeatUtils.isDead(tag)){
            stack.removeTagKey(SyringeItem.DISEASE_LIST_TAG);
        }

        if(tag.contains(SyringeItem.DISEASE_LIST_TAG, Tag.TAG_LIST) && (owner instanceof ServerPlayer player)){
            if(!initAdvancementCache(player.server)) return;
            
            if(
                player.getAdvancements().getOrStartProgress(cachedBacteriaAdvancement).isDone() &&
                player.getAdvancements().getOrStartProgress(cachedVirusAdvancement).isDone()
            ) return;

            SyringeItem.getDiseaseListTag(tag).forEach(dlt->{
                if(dlt instanceof CompoundTag diseaseTag){
                    if(diseaseTag.getString("Type").equals(DiseaseTypes.BACTERIA.getId().toString())){
                        player.getAdvancements().award(cachedBacteriaAdvancement, "bacteria_test_tube");
                    }else if(diseaseTag.getString("Type").equals(DiseaseTypes.VIRUS.getId().toString())){
                        player.getAdvancements().award(cachedVirusAdvancement, "virus_test_tube");
                    }
                }
            });
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag tag = stack.getOrCreateTag();
        if(HeatUtils.isDead(stack)){
            tooltip.add(Component.translatable("item.cellular.bacteria_petri_dish.dead").withStyle(ChatFormatting.GRAY));
            tooltip.add(getCrouchToRemoveText().withStyle(ChatFormatting.GRAY));
        }else{
            //if(SyringeItem.getDiseaseListTagOrNull(stack) != null) tooltip.add(Component.literal("It seems to be alive").withStyle(ChatFormatting.GRAY));
            HeatUtils.addTempIfMissing(tag, stack);
        }

        tooltip.add(HeatUtils.TEMP_DISPLAY.copy().append(HeatUtils.getPrettyTempComponent(tag)));

        int temp = HeatUtils.getTemp(tag);
        
        if(temp >= HeatUtils.burnTemp()){
            tooltip.add(
                HeatUtils.SEARING_WARNING.copy().withStyle(ChatFormatting.BOLD)
            );
        }else if(temp <= HeatUtils.freezeTemp()){
            tooltip.add(
                HeatUtils.FREEZING_WARNING.copy().withStyle(ChatFormatting.BOLD)
            );
        }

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
            PetriDish.INCUBATION_DISPLAY.copy().append(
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

        if(!player.isCrouching()) return InteractionResultHolder.pass(stack);

        CompoundTag tag = stack.getOrCreateTag();

        if(!tag.getBoolean("Sterile")) return InteractionResultHolder.pass(stack);

        return InteractionResultHolder.success(new ItemStack(Items.GLASS_BOTTLE));
    }

    public static MutableComponent getCrouchToRemoveText(){
        return PetriDish.getCrouchToRemoveText();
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
