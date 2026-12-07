package com.cellular.cellular.essentials;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.helpers.Helpers;
import com.cellular.cellular.helpers.SyringeItem;
import com.cellular.cellular.helpers.UseContext;
import com.mojang.datafixers.util.Pair;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class Syringe extends SyringeItem {

    private static final Map<Item,Function<UseContext,Pair<ItemStack,ItemStack>>> behaviourMap = new HashMap<>();
    
    /** @hidden */
    public Syringe(Properties args){
        super(args, ctx->{
            LivingEntity target = SyringeItem.getTargetEntity(ctx, true);

            LivingEntity user = ctx.user();

            if(target != null){
                target.hurt(ctx.level().damageSources().mobAttack(user), 1.0F);

                ItemStack output = new ItemStack(AllItems.BLOOD_SYRINGE.get());

                DiseaseTracker tracker = DiseaseTracker.get(ctx.level().getServer());
                Optional<List<Disease>> optionalDiseases = tracker.getDiseases(target);

                if(optionalDiseases.isPresent()){
                    List<Disease> diseases = optionalDiseases.get();
                    for(Disease disease : diseases){
                        addDisease(output, disease.copy());
                    }
                }
                
                return output;
            }
            ItemStack offhand = user.getOffhandItem();

            if(offhand.isEmpty()) return ctx.stack(); //prematurely exit cause empty -> nothing happens

            Pair<ItemStack, ItemStack> result = behaviourMap.getOrDefault(offhand.getItem(), c->new Pair<ItemStack,ItemStack>(c.stack(),null)).apply(ctx);

            if(user instanceof Player player){
                if(player.isCreative()) return result.getFirst();
            }

            if(!ctx.simulated() && result.getSecond() != null) {
                if(offhand.getCount() > 1 && (user instanceof Player player)){
                    if(player.getInventory().add(result.getSecond())) player.drop(result.getSecond(), false);
                    if(!player.isCreative()) offhand.setCount(offhand.getCount()-1);
                }
                else user.setItemInHand(InteractionHand.OFF_HAND, result.getSecond());
            }
            return result.getFirst();
        });
    }

    /**
     * This method allows you to register a Item  to be usable with the syringe (usage in the offhand)
     * @param item the item that should have a special behaviour attached to it
     * @param useAction a lambda that returns a pair consisting of 1. main hand item 2. offhand item after the  action is complete
     */
    public static void registerItemBehaviour(Item item,Function<UseContext,Pair<ItemStack,ItemStack>> useAction){
        if(behaviourMap.containsKey(item)) throw new IllegalStateException(item+" already has a behaviour assigned to it!");
        behaviourMap.put(item, useAction);
    }

    /**
     * This method is sort of a helper method that allows you to turn an item back into a syringe it handles all the item logic<br>
     * for example this is used in a blood syringe to allow the blood to be put into a test tube
     * @param ctx the UseContext given
     * @param offhand the offhand of the user
     * @param result the offhand item (the container) it should change to
     * @return the item stack the syringe turns into (the empty syringe you wanted)
     */
    public static ItemStack turnIntoSyringe(UseContext ctx, ItemStack offhand, ItemStack result){
        LivingEntity user = ctx.user();
        if(!ctx.simulated()) {
            Helpers.copyDisplayTag(offhand, result);  //carry over the name and lore if specified so that it feels like contents changed not container
            if(offhand.getCount() > 1 && (user instanceof Player player)){
                if(!player.getInventory().add(result)) player.drop(result, false);
                if(!player.isCreative()) offhand.setCount(offhand.getCount()-1);
            }
            else user.setItemInHand(InteractionHand.OFF_HAND, result);
        }

        if(user instanceof Player player){
            if(player.isCreative()) return ctx.stack();
        }
        return new ItemStack(AllItems.SYRINGE.get());
    }
}
