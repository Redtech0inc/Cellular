package com.cellular.cellular.helpers;

import java.util.List;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class EdibleEffectItem extends Item {

    private final int duration;
    private final List<Supplier<MobEffectInstance>> effects;
    private final ItemStack remainder;
    private final UseAnim anim;
    private final GameEvent event;
    
    public EdibleEffectItem(Properties args, int nutrition, float saturationMod, int useDuration, UseAnim useAnimation, GameEvent useEvent, List<Supplier<MobEffectInstance>> effects, @Nullable ItemStack remainder){
        super(
            args.food(new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationMod(saturationMod)
                .alwaysEat()
                .build()
            )
        );

        this.duration = useDuration;
        this.effects = List.copyOf(effects);
        this.remainder = remainder == null ? null : remainder.copy();
        this.anim = useAnimation;
        this.event = useEvent;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack){
        return this.anim;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return this.duration;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if(!stack.isEdible()) return stack;

        for(Supplier<MobEffectInstance> effect : effects){
            MobEffectInstance instance = effect.get();
            if(instance == null) continue;

            MobEffectInstance activeInstance =  user.getEffect(instance.getEffect());

            if(activeInstance != null) {
                int activeDuration = activeInstance.getDuration();

                user.addEffect(
                    new MobEffectInstance(
                        instance.getEffect(),
                        instance.getDuration()+activeDuration,
                        instance.getAmplifier(),
                        instance.isAmbient(),
                        instance.isVisible(),
                        instance.showIcon()
                    )
                );

            }
            else user.addEffect(instance);

        }

        ItemStack remainder = this.remainder == null ? null : this.remainder.copy();

        if(user instanceof Player player){
            if(player.isCreative()) return stack;

            stack.shrink(1);

            if(remainder != null){
                if(player.getInventory().add(remainder)) player.drop(remainder, false);
            }
        }
        else {
            stack.shrink(1);

            if(remainder != null){
                LevelHandler.spawnItemStack(level, user.position(), stack, 0.5);
            }
        }

        user.gameEvent(this.event);
        return stack;
    }
}
