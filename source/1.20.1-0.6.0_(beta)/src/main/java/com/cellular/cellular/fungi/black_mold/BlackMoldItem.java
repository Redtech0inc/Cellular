package com.cellular.cellular.fungi.black_mold;

import com.cellular.cellular.AllBlocks;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BlackMoldItem extends Item {

    public final BlackMold moldBlock;
    
    public BlackMoldItem(Properties args){
        super(args);
        moldBlock = (BlackMold)AllBlocks.BLACK_MOLD.get(); //again has to be here cause a static initialization would be to early in the registries lifecycle
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if(level.isClientSide) return InteractionResult.PASS;

        ItemStack stack = ctx.getItemInHand();
        Direction direction = ctx.getClickedFace();
        BlockPos pos = ctx.getClickedPos().relative(direction);

        if(!level.isInWorldBounds(pos) || !canBeReplaced(level.getBlockState(pos)) || level.getBlockState(ctx.getClickedPos()).is(moldBlock)) return InteractionResult.FAIL;
        
        if(canBeReplaced(level.getBlockState(ctx.getClickedPos())))
            level.setBlock(
                ctx.getClickedPos(),
                moldBlock.getWithDirectionModified(moldBlock.defaultBlockState(),direction),
                EAT_DURATION
            )
        ;
        else
            level.setBlock(
                pos,
                moldBlock.getWithDirectionModified(moldBlock.defaultBlockState(),direction),
                3
            )
        ;

        Player player = ctx.getPlayer();
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        if(player != null){
            InteractionHand hand = ctx.getHand();
            stack.hurtAndBreak(1, player, p->{
                p.broadcastBreakEvent(hand);

                if(!p.getInventory().add(bottle)) p.drop(bottle, false);
            });
        }else{
            stack.setDamageValue(stack.getDamageValue()+1);

            if(stack.getDamageValue() >= stack.getMaxDamage()){
                stack.shrink(1);
                
                level.playSound( //play the break sound manual (for dispensers or other mods idk what you want to do)
                    null,
                    pos,
                    SoundEvents.ITEM_BREAK,
                    SoundSource.PLAYERS,
                    1,
                    0.8f+level.getRandom().nextFloat()*0.4f
                );

                LevelHandler.spawnItemStack(level, pos, bottle);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isEnchantable(ItemStack p_41456_) {
        return false;
    }

    private boolean canBeReplaced(BlockState state){
        return 
            state.is(Blocks.AIR) ||
            state.is(Blocks.SNOW) ||
            state.is(Blocks.GRASS) ||
            state.is(Blocks.FERN) ||
            state.is(BlockTags.FLOWERS)
        ;
    }
}
