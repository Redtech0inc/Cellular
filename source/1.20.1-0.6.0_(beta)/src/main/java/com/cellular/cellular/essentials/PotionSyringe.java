package com.cellular.cellular.essentials;

import java.util.List;

import javax.annotation.Nullable;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.helpers.SyringeItem;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;

public class PotionSyringe extends SyringeItem {
    
    public PotionSyringe(Properties args){
        super(args,
            ctx->{
                if(ctx.isClientSide()) return ctx.stack();

                CompoundTag tag = ctx.stack().getTag();
                LivingEntity user = ctx.user();
                LivingEntity target = SyringeItem.getTargetEntity(ctx, true);

                Potion potion = tag == null ? Potions.EMPTY : PotionUtils.getPotion(tag);
                List<MobEffectInstance> effects = potion.getEffects();
                if(potion == Potions.EMPTY && tag != null) effects = PotionUtils.getCustomEffects(tag);  

                if(target != null){
                    target.hurt(ctx.level().damageSources().mobAttack(user),1.0F);
                    for(MobEffectInstance instance : effects){
                        target.addEffect(new MobEffectInstance(instance)); //!Note to self: COPY ALWAYS
                    }
                    if(user instanceof Player player){
                        if(player.isCreative()) return ctx.stack();
                    }
                    return new ItemStack(AllItems.SYRINGE.get());
                }

                ItemStack offhand = user.getOffhandItem();
                if(offhand.getItem() == Items.GLASS_BOTTLE){
                    ItemStack output = new ItemStack(Items.POTION);
                    if(potion != Potions.EMPTY) PotionUtils.setPotion(output, potion);
                    else {
                        PotionUtils.setCustomEffects(output, effects);
                        if(tag != null && tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR, 99)){
                            output.getTag().putInt(PotionUtils.TAG_CUSTOM_POTION_COLOR, tag.getInt(PotionUtils.TAG_CUSTOM_POTION_COLOR));
                        }
                    }
                    return Syringe.turnIntoSyringe(ctx, offhand, output);
                }

                return ctx.stack();
            }
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag tooltipFlag) {
        CompoundTag tag = stack.getTag();
        if(tag == null) return;
        Potion potion = PotionUtils.getPotion(tag);
        List<MobEffectInstance> effects = potion.getEffects();
        if(potion == Potions.EMPTY) {
            effects = PotionUtils.getCustomEffects(tag);
        }
        PotionUtils.addPotionTooltip(effects, tooltip, 1.0F);
    }
}
