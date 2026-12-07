package com.cellular.cellular.fungi.cordyceps_fungus;

import com.cellular.cellular.AllBlocks;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CordycepsFungusItem extends Item {
    
    public CordycepsFungusItem(Properties args){
        super(args);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();

        if(!canBeReplaced(level.getBlockState(pos))) {
            if(!ctx.getClickedFace().equals(Direction.UP)) return InteractionResult.FAIL;
            pos = pos.above();
            if(!level.getBlockState(pos).is(Blocks.AIR)) return InteractionResult.FAIL;
        }

        if(!level.isInWorldBounds(pos)) return InteractionResult.FAIL;
        BlockState state = level.getBlockState(pos.below());

        if(!isSupported(state)) return InteractionResult.FAIL;

        level.setBlock(pos, AllBlocks.CORDYCEPS_FUNGUS.get().defaultBlockState(), 3);

        level.playSound(
            null,
            pos,
            SoundEvents.CROP_PLANTED,
            SoundSource.BLOCKS
        );

        ctx.getItemInHand().shrink(1);

        Player player = ctx.getPlayer();
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        if(player != null){
            if(player.isCreative()) return InteractionResult.SUCCESS;
            if(!player.getInventory().add(bottle)) player.drop(bottle, false);
        }else{
            LevelHandler.spawnItemStack(level, pos, bottle);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isEnchantable(ItemStack p_41456_) {
        return false;
    }

    public static boolean isSupported(BlockState state){
        return state.is(Blocks.DIRT) ||
            state.is(Blocks.GRASS_BLOCK) ||
            state.is(Blocks.PODZOL) ||
            state.is(Blocks.MYCELIUM);
    }

    public static boolean canBeReplaced(BlockState state){
        return 
            state.is(Blocks.AIR) ||
            state.is(Blocks.SNOW) ||
            state.is(Blocks.GRASS) ||
            state.is(Blocks.FERN) ||
            state.is(BlockTags.FLOWERS)
        ;
    }
}
