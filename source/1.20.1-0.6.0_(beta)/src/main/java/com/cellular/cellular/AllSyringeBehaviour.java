package com.cellular.cellular;

import java.util.List;
import java.util.function.Function;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.essentials.Syringe;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.helpers.UseContext;
import com.mojang.datafixers.util.Pair;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

public class AllSyringeBehaviour {

    public static final Function<UseContext,ItemStack> LETHAL_INJECTION = ctx->{
        if(ctx.isClientSide()) return ctx.stack();

        LivingEntity user = ctx.user();
        LivingEntity target = SyringeItem.getTargetEntity(ctx, true);

        if(target != null){
            target.addEffect(new MobEffectInstance(AllMobEffects.LETHAL_POISON.get(),-1,0,false,false,true));
            target.hurt(ctx.level().damageSources().mobAttack(user), 1.0F);
            if(user instanceof Player player){
                if(player.isCreative()) return ctx.stack();
            }
            return new ItemStack(AllItems.SYRINGE.get());
        }

        ItemStack offhand = user.getOffhandItem();
        if(offhand.getItem() == Items.GLASS_BOTTLE) return Syringe.turnIntoSyringe(ctx, offhand, new ItemStack(AllItems.ETHANOL.get()));
        else if(offhand.getItem() == AllItems.TEST_TUBE.get()) return Syringe.turnIntoSyringe(ctx, offhand, new ItemStack(AllItems.ETHANOL_TEST_TUBE.get()));

        return ctx.stack();
    };

    public static final Function<UseContext,ItemStack> BLOOD_SYRINGE = ctx->{
        if(ctx.isClientSide()) return ctx.stack();

        LivingEntity user = ctx.user();
        LivingEntity target = SyringeItem.getTargetEntity(ctx, true);

        if(target != null){
            target.hurt(ctx.level().damageSources().mobAttack(user), 1.0F);

            List<Disease> diseases = SyringeItem.getDiseaseList(ctx.stack());
            if(!diseases.isEmpty()) {
                DiseaseTracker tracker = DiseaseTracker.get(ctx.level().getServer());
                tracker.infect(target, diseases);
            }

            if(user instanceof Player player){
                if(player.isCreative()) return ctx.stack();
            }
            return new ItemStack(AllItems.SYRINGE.get());
        }

        ItemStack offhand = user.getOffhandItem();
        if(offhand.is(AllItems.TEST_TUBE.get())){
            ItemStack output;
            CompoundTag inputTag = ctx.stack().getTag();

            if(inputTag != null && inputTag.getBoolean("Centrifuged")){
                output = new ItemStack(AllItems.BLOOD_SAMPLE.get());
            }
            else output = new ItemStack(AllItems.BLOOD_TEST_TUBE.get());

            ListTag diseases = SyringeItem.getDiseaseListTagOrNull(ctx.stack());

            if(diseases != null) SyringeItem.setDiseasesListTag(output, diseases);

            //TODO: maybe overwork this feature to only happen wehn it is "fresh blood"
            /*
            CompoundTag tag = output.getOrCreateTag();
            tag.putInt(HeatUtils.TEMP_TAG, HeatUtils.comfortTemp());
            output.setTag(tag);
            */

            return Syringe.turnIntoSyringe(ctx, offhand, output);
        }

        return ctx.stack();
    };

    public static final Function<UseContext,Pair<ItemStack,ItemStack>> TEST_TUBE_TO_BLOOD_SYRINGE = ctx->{
        ItemStack output = new ItemStack(AllItems.BLOOD_SYRINGE.get());

        ItemStack offhand = ctx.user().getOffhandItem();

        if(offhand.is(AllItems.BLOOD_SAMPLE.get())){
            CompoundTag tag = output.getOrCreateTag();
            tag.putBoolean("Centrifuged", true);
        }

        ListTag diseases = SyringeItem.getDiseaseListTagOrNull(offhand);
        
        if(diseases != null) SyringeItem.setDiseasesListTag(output, diseases);

        ItemStack testTube = new ItemStack(AllItems.TEST_TUBE.get());

        Helpers.copyDisplayTag(offhand, testTube); //carry over the name and lore if specified so that it feels like contents changed not container

        return new Pair<ItemStack,ItemStack>(output, testTube);
    };

    public static final Function<UseContext,Pair<ItemStack,ItemStack>> SYRINGE_TO_POTION_SYRINGE = ctx->{
        CompoundTag tag = ctx.user().getOffhandItem().getOrCreateTag();

        Potion potion = PotionUtils.getPotion(tag);
        ItemStack potionSyringe = new ItemStack(AllItems.POTION_SYRINGE.get());

        if(potion != Potions.EMPTY) PotionUtils.setPotion(potionSyringe, potion);
        else {
            PotionUtils.setCustomEffects(potionSyringe, PotionUtils.getCustomEffects(tag));
            if(tag != null && tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR, 99)){
                potionSyringe.getTag().putInt(PotionUtils.TAG_CUSTOM_POTION_COLOR, tag.getInt(PotionUtils.TAG_CUSTOM_POTION_COLOR));
            }
        }

        return new Pair<ItemStack,ItemStack>(potionSyringe, new ItemStack(Items.GLASS_BOTTLE));
    };

    public static void bootStrap(){
        Syringe.registerItemBehaviour(AllItems.ETHANOL.get(), ctx->{
            return new Pair<ItemStack,ItemStack>(new ItemStack(AllItems.LETHAL_INJECTION.get()), new ItemStack(Items.GLASS_BOTTLE));
        });

        Syringe.registerItemBehaviour(AllItems.ETHANOL_TEST_TUBE.get(), ctx->{
            ItemStack testTube = new ItemStack(AllItems.TEST_TUBE.get());

            Helpers.copyDisplayTag(ctx.user().getOffhandItem(), testTube); //carry over the name and lore if specified so that it feels like contents changed not container
            return new Pair<ItemStack,ItemStack>(new ItemStack(AllItems.LETHAL_INJECTION.get()), testTube);
        });
        Syringe.registerItemBehaviour(AllItems.BLOOD_TEST_TUBE.get(), TEST_TUBE_TO_BLOOD_SYRINGE);
        Syringe.registerItemBehaviour(AllItems.BLOOD_SAMPLE.get(), TEST_TUBE_TO_BLOOD_SYRINGE);

        Syringe.registerItemBehaviour(Items.POTION, SYRINGE_TO_POTION_SYRINGE);
        Syringe.registerItemBehaviour(Items.SPLASH_POTION, SYRINGE_TO_POTION_SYRINGE);
        Syringe.registerItemBehaviour(Items.LINGERING_POTION, SYRINGE_TO_POTION_SYRINGE);
    }
}
