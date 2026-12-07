package com.cellular.cellular.fungi.recall_mushroom;

import java.util.List;
import java.util.function.BiFunction;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RecallMushroomItem extends Item {
    
    public RecallMushroomItem(Properties args){
        super(args);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if(level.isClientSide) return InteractionResult.PASS;

        if(ctx.getPlayer() == null) return InteractionResult.FAIL;

        if(!ctx.getPlayer().isCrouching()) return InteractionResult.PASS;

        Direction dir = ctx.getClickedFace();
        BlockPos recallPos = ctx.getClickedPos();
        BiFunction<Direction, BlockPos, BlockPos> propagationTask = null;

        if(dir.equals(Direction.DOWN)) propagationTask = (direction, targetPos)->targetPos.below(2);
        else propagationTask = (direction, targetPos)->targetPos.relative(direction);

        while(!level.getBlockState(recallPos).getCollisionShape(level, recallPos).isEmpty() || !level.getBlockState(recallPos.above()).getCollisionShape(level, recallPos).isEmpty()) {
            if(!level.isInWorldBounds(recallPos)) return InteractionResult.FAIL;
            recallPos = propagationTask.apply(dir, recallPos);
        }

        ItemStack stack = ctx.getItemInHand();

        CompoundTag tag = stack.getOrCreateTag();

        tag.putIntArray("RecallPos", new int[]{recallPos.getX(), recallPos.getY(), recallPos.getZ()});

        stack.setTag(tag);

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag tooltipFlag) {
        String coords = Component.translatable("tooltip.cellular.unknown").getString();

        CompoundTag tag = stack.getTag();
        if(tag != null){
            if(tag.contains("RecallPos")){

                int[] recallPos = tag.getIntArray("RecallPos");

                if(recallPos.length >= 3) coords = "X:"+recallPos[0]+",Y:"+recallPos[1]+",Z:"+recallPos[2];
                else {
                    tag.remove("RecallPos");
                    stack.setTag(tag);
                }
            }
        }

        tooltip.add(
            Component.translatable("item.cellular.recall_mushroom.position").append(
                Component.literal(" "+coords).withStyle(ChatFormatting.AQUA)
            )
        );
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 16;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        
        //if(user instanceof Player player && player.isCrouching()) return stack;

        CompoundTag tag = stack.getTag();
        if(tag != null){
            if(tag.contains("RecallPos")){
                int[] recallPos = tag.getIntArray("RecallPos");
                if(recallPos.length >= 3){
                    Vec3 pos = new BlockPos(recallPos[0], recallPos[1], recallPos[2]).getCenter();
                    user.teleportTo(pos.x, pos.y, pos.z);
                }
            }
        }

        return super.finishUsingItem(stack, level, user);
    }
}
