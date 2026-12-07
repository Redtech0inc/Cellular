package com.cellular.cellular.brewing;

import java.util.Arrays;
import java.util.EnumSet;

import javax.annotation.Nullable;

import com.cellular.cellular.AllMobEffects;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityTeleportEvent.ChorusFruit;
//import net.minecraft.world.item.ChorusFruitItem;

public class BrewedItem extends Item {

    public static enum BeverageBehaviour{
        //general Beverages
        BEER,
        WINE,
        CIDRE,
        VODKA,

        //other tags that enforce special Behaviour
        PRESTIGE,
        GLOW,
        SEA,
        NETHER,
        ENDER
    }

    public static record DrinkingResult(int time, int amplifier){};

    public static interface CustomBeverageEffect {
        public DrinkingResult get(Level level, LivingEntity entity, ItemStack stack);
    }
    
    public final int purity; //this says how much ethanol will be produced when distilling
    public final EnumSet<BeverageBehaviour> types;
    public final CustomBeverageEffect customMethod;
    
    public BrewedItem(Properties args, int nutrition, float saturationMod, int purity , @Nullable CustomBeverageEffect customMethod ,BeverageBehaviour... types){
        super(args
            .food(new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationMod(saturationMod)
                .alwaysEat()
                .build()
            )
            .stacksTo(16)
        );

        this.purity = purity;
        this.types = EnumSet.noneOf(BeverageBehaviour.class);
        this.types.addAll(Arrays.asList(types));
        this.customMethod = customMethod;
    }

    public int getPurity(){return purity;}

    public EnumSet<BeverageBehaviour> getBehaviour(){return types;}

    @Override
    public UseAnim getUseAnimation(ItemStack stack){
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user){
        if(!stack.isEdible()) return stack;

        for(BeverageBehaviour type : types){
            applyBeverageBehaviour(type, level, user, stack);
        }

        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);

        if(user instanceof Player player){
            if(player.isCreative()) {
                return stack;
            }

            stack.shrink(1);
            
            if(!player.getInventory().add(bottle)) player.drop(bottle, false);
        }
        else{
            stack.shrink(1);

            LevelHandler.spawnItemStack(level, user.blockPosition(), bottle);
        }

        user.gameEvent(GameEvent.DRINK);
        return stack;
    }

    protected void applyBeverageBehaviour(BeverageBehaviour type, Level level, LivingEntity entity, ItemStack stack ){
        if(level.isClientSide) return;
        int increaseAmplifier = 0;
        int time = 0;
        switch (type) {
            case BEER->{
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,6000,0,false,false));
                increaseAmplifier += 1;
                time = Math.max(6000, time);
            }
            case WINE->{
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION,12000,0,false,false));
                increaseAmplifier += 1;
                time = Math.max(12000, time);
            }
            case CIDRE->{
                //entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,12000,2,false,false));
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,12000,1,false,false));
                entity.addEffect(new MobEffectInstance(MobEffects.JUMP,12000,0,false,false));
                increaseAmplifier += 1;
                time = Math.max(12000, time);
            }
            case VODKA->{
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,12000,1,false,false));
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,12000,0,false,false));
                increaseAmplifier += 4;
                time = Math.max(12000, time);
            }
            case PRESTIGE->{
                if(customMethod == null) return;
                DrinkingResult result = customMethod.get(level, entity, stack); //allow for a custom method to be used on every Prestige Item
                increaseAmplifier += result.amplifier();
                time = Math.max(result.time(), time);
            }
            case GLOW->{
                entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,12000,0,false,false)); //good news: you can see at night
                entity.addEffect(new MobEffectInstance(MobEffects.GLOWING,12000,0,false,false)); //bad news: you are your light source
                increaseAmplifier += 1;
                time = Math.max(12000, time);
            }
            case SEA->{
                entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 12000, 0,false,false));
                increaseAmplifier += 3;
                time = Math.max(12000, time);
            }
            case NETHER->{
                entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 12000, 0,false,false));
                increaseAmplifier += 3;
                time = Math.max(12000, time);
            }
            case ENDER->{
                double d0 = entity.getX();
                double d1 = entity.getY();
                double d2 = entity.getZ();
                for(int i = 0; i < 16; ++i) {
                    double d3 = entity.getX() + (entity.getRandom().nextDouble() - 0.5D) * 16.0D;
                    double d4 = Mth.clamp(entity.getY() + (double)(entity.getRandom().nextInt(16) - 8), (double)level.getMinBuildHeight(), (double)(level.getMinBuildHeight() + ((ServerLevel)level).getLogicalHeight() - 1));
                    double d5 = entity.getZ() + (entity.getRandom().nextDouble() - 0.5D) * 16.0D;
                    ChorusFruit event = ForgeEventFactory.onChorusFruitTeleport(entity, d3, d4, d5);
                    if (entity.isPassenger()) {
                        entity.stopRiding();
                    }
                    
                    if(event.isCanceled()) return;
                    if(entity.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false)){
                        entity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,240,0,false,false));
                        SoundEvent soundEvent = entity instanceof Fox ? SoundEvents.FOX_TELEPORT : SoundEvents.CHORUS_FRUIT_TELEPORT;
                        level.playSound((Player)null, d0, d1, d2, soundEvent, SoundSource.PLAYERS, 1.0F, 1.0F);
                        entity.playSound(soundEvent, 1.0F, 1.0F);
                        break;
                    }
                }
                
                if(entity instanceof Player player){
                    player.getCooldowns().addCooldown(this, 20);
                }
            }
        }
        if(time > 0){ //if there is no time set then the effect doesn't work
            boolean hasEffect = entity.hasEffect(AllMobEffects.DRUNK.get());
            int currentAmplifier = hasEffect ? entity.getEffect(AllMobEffects.DRUNK.get()).getAmplifier() : 0;

            if(hasEffect) currentAmplifier += increaseAmplifier;
            else currentAmplifier = increaseAmplifier-1;
            currentAmplifier = Math.min(currentAmplifier, 9);

            entity.addEffect(new MobEffectInstance(AllMobEffects.DRUNK.get(),time,currentAmplifier));
        }
    }
}
