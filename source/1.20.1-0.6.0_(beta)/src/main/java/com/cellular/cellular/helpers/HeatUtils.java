package com.cellular.cellular.helpers;

import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;
import org.joml.Math;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * These are utilities for ItemStacks and CompoundTags to make them have a semi realistic temperature system
 */
public class HeatUtils {
    /** This is in °C so it is more understandable (cause °F is too incoherent), it is also multiplied by 10 (to avoid using floats due to floating point math problems)<br>
     * for all non °C users:<br>
     * 22.5°C is about room temp <br>
     * 36.5°C is about body temp <br>
     * bigger or equal 69.5°C is sterilization temp <br>
     * NOTE: These values can be changed in the config
     *
    */
    public static final String TEMP_TAG = "Temperature";

    private static Integer freezeTemp = null;
    private static Integer baseTemp = null;
    private static Integer comfortTemp = null;
    private static Integer deathTemp = null;
    private static Integer burnTemp = null;

    public static final Component TEMP_DISPLAY = Component.translatable("tooltip.cellular.heat.temp").append(" ");
    public static final Component SEARING_WARNING = Component.translatable("tooltip.cellular.heat.searing").withStyle(ChatFormatting.RED);
    public static final Component FREEZING_WARNING= Component.translatable("tooltip.cellular.heat.freezing").withStyle(s->s.withColor(0xa8f7ff));

    //make inaccessible so no one can change it's format
    private static final MutableComponent UNSUPPORTED_MESSAGE = Component.literal("This item doesn't support "+Cellular.MODID+"'s temperature system");

    private HeatUtils(){}

    /**
     * This method is for getting the freezing temperature of an object (to get as real °C reading do number/10. e.g: -50/10 = -5 =&gt; -5°C)
     * @return the base temperature as a integer or {@code null} if the value does not yet exist (config is not loaded)
     */
    @Nullable
    public static Integer freezeTemp(){
        if(freezeTemp == null){
            try{
                freezeTemp = Config.HEAT_FREEZE_TEMP.get();
            }catch(Exception e){
                Cellular.LOGGER.error("attempted to get base temp before it was build", e);
            }
        }
        return freezeTemp;
    }

    /**
     * This method is like {@link HeatUtils#freezeTemp()} but it cannot return {@code null}
     * @return an optional of the freezing temperature
     */
    public static Optional<Integer> optionalFreezeTemp(){
        Integer temp =  baseTemp();
        return temp == null ? Optional.empty() : Optional.of(temp);
    }

    /**
     * This method is for getting the base temperature of an object (to get as real °C reading do number/10. e.g: 225/10 = 22.5 =&gt; 22.5°C)
     * @return the base temperature as a integer or {@code null} if the value does not yet exist (config is not loaded)
     */
    @Nullable
    public static Integer baseTemp(){
        if(baseTemp == null){
            try{
                baseTemp = Config.HEAT_BASE_TEMP.get();
            }catch(Exception e){
                Cellular.LOGGER.error("attempted to get base temp before it was build", e);
            }
        }
        return baseTemp;
    }

    /**
     * This method is like {@link HeatUtils#baseTemp()} but it cannot return {@code null}
     * @return an optional of the base temperature
     */
    public static Optional<Integer> optionalBaseTemp(){
        Integer temp =  baseTemp();
        return temp == null ? Optional.empty() : Optional.of(temp);
    }

    /**
     * This method is for getting the comfort temperature of an object (this is the temperature most biological life likes) (to get as real °C reading do number/10. e.g: 365/10 = 36.5 =&gt; 36.5°C)
     * @return the comfort temperature as a integer or {@code null} if the value does not yet exist (config is not loaded)
     */
    @Nullable
    public static Integer comfortTemp(){
        if(comfortTemp == null){
            try{
                comfortTemp = Config.HEAT_COMFORT_TEMP.get();
            }catch(Exception e){
                Cellular.LOGGER.error("attempted to get comfort temp before it was build", e);
            }
        }
        return comfortTemp;
    }

    /**
     * This method is like {@link HeatUtils#comfortTemp()} but it cannot return {@code null}
     * @return an optional of the comfort temperature
     */
    public static Optional<Integer> optionalComfortTemp(){
        Integer temp = comfortTemp();
        return  temp == null ? Optional.empty() : Optional.of(temp);
    }

    /**
     * This method is for getting the death temperature of an object (this is the temperature at most biological life dies) (to get as real °C reading do number/10. e.g: 695/10 = 69.5 =&gt; 69.5°C)
     * @return the death temperature as a integer or {@code null} if the value does not yet exist (config is not loaded)
     */
    @Nullable
    public static Integer deathTemp(){
        if(deathTemp == null){
            try{
                deathTemp = Config.HEAT_DEATH_TEMP.get();
            }catch(Exception e){
                Cellular.LOGGER.error("attempted to get death temp before it was build", e);
            }
        }
        return deathTemp;
    }

    /**
     * This method is like {@link HeatUtils#deathTemp()} but it cannot return {@code null}
     * @return an optional of the death temperature
     */
    public static Optional<Integer> optionalDeathTemp(){
        Integer temp = deathTemp();
        return temp == null ? Optional.empty() : Optional.of(temp);
    }

    /**
     * This method is for getting the temperature at which players burn when holding an object (to get as real °C reading do number/10. e.g: 750/10 = 75 =&gt; 75°C)
     * @return the comfort temperature as a integer or {@code null} if the value does not yet exist (config is not loaded)
     */
    @Nullable
    public static Integer burnTemp(){
        if(burnTemp == null){
            try{
                burnTemp = Config.HEAT_BURN_TEMP.get();
            }catch(Exception e){
                Cellular.LOGGER.error("attempted to get burn temp before it was build", e);
            }
        }
        return burnTemp;
    }

    /**
     * This method is like {@link HeatUtils#burnTemp()} but it cannot return {@code null}
     * @return an optional of the burn temperature
     */
    public static Optional<Integer> optionalBurnTemp(){
        Integer temp = burnTemp();
        return temp == null ? Optional.empty() : Optional.of(temp);
    }

    /**
     * This method makes a ItemStack compatible with this Temperature system it will create a tag if needed
     * @param stack the stack you want to make compatible
     */
    public static void addTempIfMissing(ItemStack stack){
        CompoundTag tag = stack.getOrCreateTag();
        if(!tag.contains(TEMP_TAG, Tag.TAG_INT)) { //add temperature if it has none
            Optional<Integer> temp = optionalBaseTemp();
            if(!temp.isPresent()) {
                Cellular.LOGGER.warn("was unable to provide temperature support for {} due to base temp not being initialized",stack);
                tag.putInt(TEMP_TAG, 0);
                stack.setTag(tag);
                return;
            }
            tag.putInt(TEMP_TAG, temp.get());
            stack.setTag(tag);
        }
    }

    /**
     * This method makes a ItemStack compatible with this Temperature system <br>
     * this is for methods that already use a tag so that i don't call getOrCreateTag() multiple times (it just modifies  the given tag)
     * @param tag the tag of the stack you want to make compatible. <b>IT SHOULD BE THE GIVEN STACK'S TAG OTHERWISE THE GIVEN STACK WILL HAVE THAT TAG AFTERWARDS</b>
     * @param stack the stack you want to make compatible
     */
    public static void addTempIfMissing(@NotNull CompoundTag tag, ItemStack stack){
        if(stack == null) throw new NullPointerException("Can not modify null stack");
        if(tag == null) throw new NullPointerException("Can not add tag to "+stack+" as the given tag was null");
        if(!tag.contains(TEMP_TAG, Tag.TAG_INT)) { //add temperature if it has none
            Optional<Integer> temp = optionalBaseTemp();
            if(!temp.isPresent()) {
                Cellular.LOGGER.warn("was unable to provide temperature support for {} due to base temp not being initialized",stack);
                tag.putInt(TEMP_TAG, 0);
                stack.setTag(tag);
                return;
            }
            tag.putInt(TEMP_TAG, temp.get());
            stack.setTag(tag);
        }
    }

    /**
     * This tells you wether a stack supports this temperature system or not
     * @param stack the ItemStack you want to check for
     * @return {@code true} if the ItemStack supports this system
     */
    public static boolean supportsTemp(ItemStack stack){
        if(stack == null) return false;
        if(stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        return supportsTemp(tag);
    }

    /**
     * This tells you wether a stack supports this temperature system or not
     * @param tag the tag of the ItemStack
     * @return {@code true} if the ItemStack supports this system
     */
    public static boolean supportsTemp(CompoundTag tag){
        if(tag == null) return false;
        if(!tag.contains(TEMP_TAG, Tag.TAG_INT)) return false;

        return true;
    }

    /**
     * This will flag a stack as dead (will create a tag if not provided)
     * @param stack the stack you want to flag
     */
    public static void die(ItemStack stack){
        if(stack == null) return;
        if(stack.isEmpty()) return;
        CompoundTag tag = stack.getOrCreateTag();
        die(tag, stack);
    }

    /**
     * This will flag a stack as dead but doesn't need to look up the tag
     * @param tag that tag of the ItemStack
     * @param stack the ItemStack you want to flag (can't be null)
     */
    public static void die(CompoundTag tag, @NotNull ItemStack stack){
        if(stack == null) throw new NullPointerException("Can not modify null stack");
        if(stack.isEmpty() || tag == null) return;
        if(!tag.getBoolean("Sterile")){
            tag.remove("Disease"); //delete disease (it died of overheating)
            tag.remove("BioSynthesis"); //delete BioSynthesis (it can't produce anything if it's dead)
            tag.putBoolean("Sterile", true); //tell the thing it is dead
            stack.setTag(tag);
        }
    }

    /**
     * This method tells you if a stack is dead aka sterile
     * @param stack the stack you want to check
     * @return {@code true} if the stack has a boolean value under "Sterile" which is true
     */
    public static boolean isDead(ItemStack stack){
        return isDead(stack.getTag());
    }

    /**
     * This method tells you if a stack is dead aka sterile
     * @param tag the tag of the stack you want to check
     * @return {@code true} if the stack has a boolean value under "Sterile" which is true
     */
    public static boolean isDead(CompoundTag tag){
        if(!supportsTemp(tag)) return false;
        if(!tag.contains("Sterile")) return false;
        return tag.getBoolean("Sterile");
    }

    /**
     * This method allows you to check manually if a stack should be dead and if so put it down <br>
     * it uses {@link HeatUtils#deathTemp()} as a death temperature
     * @param stack the itemstack you want to check and make dead if needed
     */
    public static void checkDeath(ItemStack stack){
        if(stack == null) return;
        if(stack.isEmpty()) return;
        CompoundTag tag = stack.getOrCreateTag();
        Optional<Integer> temp = optionalBurnTemp();
        if(!temp.isPresent()) {
            Cellular.LOGGER.warn("was unable to check death for {} due to death temp not being initialized",stack);
            return;
        }
        checkDeath(tag, stack, temp.get());
    }

    /**
     * This method allows you to check manually if a stack should be dead and if so put it down
     * @param stack the itemstack you want to check and make dead if needed
     * @param deathTemp the temperature at which it should die
     */
    public static void checkDeath(ItemStack stack, int deathTemp){
        if(stack == null) return;
        if(stack.isEmpty()) return;
        CompoundTag tag = stack.getOrCreateTag();
        checkDeath(tag, stack, deathTemp);
    }

    /**
     * This method allows you to check manually if a stack should be dead and if so put it down
     * @param tag the tag of the stack you want to check for (and modify)
     * @param stack the itemstack you want to check and make dead if needed
     * @param deathTemp the temperature at which it should die
    */
    public static void checkDeath(CompoundTag tag, @NotNull ItemStack stack, int deathTemp){
        if(stack == null) throw new NullPointerException("Can not modify null stack");
        if(stack.isEmpty() || tag == null) return;
        int temp = getTemp(tag);
        if(temp >= deathTemp){
            die(tag, stack);
        }
    }

    /**
     * This method is going to simulate the temperature returning to it's ground state (here {@link HeatUtils#baseTemp()}) whilst also changing tags on the item <br>
     * WARNING: This method has to be called as a part of a ticking method to work properly
     * @param stack the stack you want to simulate the temperature change for
     * @param level the level of where the itemStack exists
     * @param holder the entity who is holding the itemStack (can be null)
     * @return {@code true} if the temperature changed (nbt data)
     */
    public static boolean simulateTemp(ItemStack stack, Level level, @Nullable Entity holder){
        Integer freezeTemp = freezeTemp();
        Integer baseTemp = baseTemp();
        Integer deathTemp = deathTemp();
        Integer burnTemp = burnTemp();
        if(freezeTemp == null || baseTemp == null || deathTemp == null || burnTemp == null){
            Cellular.LOGGER.warn("cannot simulate temperature for {} since the config temps haven not yet initialized",stack);
            return false;
        }
        return simulateTemp(stack, level, holder, freezeTemp, baseTemp, deathTemp, burnTemp);
    }

    /**
     * This method is going to simulate the temperature returning to it's ground state
     * WARNING: This method has to be called as a part of a ticking method to work properly
     * @param stack the stack you want to simulate the temperature change for
     * @param level the level of where the itemStack exists
     * @param holder the entity who is holding the itemStack (can be null)
     * @param baseTemp this sets the base temperature of the item
     * @param deathTemp this is the temperature at which the item will have the Sterile tag set to true
     * @param burnTemp this is the temperature at which a older will get burnt when holding the item
     * @return {@code true} if the temperature changed (nbt data)
     */
    public static boolean simulateTemp(ItemStack stack, Level level, @Nullable Entity holder, int freezeTemp, int baseTemp, int deathTemp, int burnTemp){
        if(level.isClientSide || stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        if(!supportsTemp(tag)) return false;
        int temp = tag.getInt(TEMP_TAG);

        if(holder != null && (temp >= burnTemp || temp <= freezeTemp)) {
            List<ItemStack> hands = Helpers.getHandSlots(holder);
            for(ItemStack hand : hands){
                CompoundTag handTag = hand.getTag();
                if(handTag == null) continue;
                if(!handTag.contains(TEMP_TAG, Tag.TAG_INT)) continue;

                int handTemp = handTag.getInt(TEMP_TAG);

                if(handTemp >= burnTemp) holder.setSecondsOnFire(2);
                else if(handTemp <= freezeTemp && holder.getTicksFrozen() < holder.getTicksRequiredToFreeze()+40) {
                    int freezeTicks = Math.abs(temp/freezeTemp);
                    freezeTicks = freezeTicks < 5 ? 5 : freezeTicks;
                    holder.setTicksFrozen(holder.getTicksFrozen()+freezeTicks);
                }
            }
        }
        if(temp >= deathTemp || temp <= freezeTemp) die(tag, stack);
        long lastTempChange = tag.getLong("LastTempChange");
        if((temp > baseTemp || temp < baseTemp) && (level.getGameTime()-lastTempChange) > 30){

            int randomNum = level.getRandom().nextInt(5, 11);
            if(temp > baseTemp){
                int newTemp = temp-randomNum;
                tag.putInt(TEMP_TAG, newTemp < baseTemp ? baseTemp : newTemp);
            } else if(temp < baseTemp){
                int newTemp = temp+randomNum;
                tag.putInt(TEMP_TAG, newTemp > baseTemp ? baseTemp : newTemp);
            }

            tag.putLong("LastTempChange", level.getGameTime());
            stack.setTag(tag);
            return true;
        }
        return false;
    }

    /**
     * This method sets the temperature of a ItemStack
     * @param stack the stack whose temperature you want to set
     * @param temp the temperature you want the stack to have formatted as an integer (due to floating point errors you have to take the number you want and *10 it (e.g 25.5 -> 255) (it only accepts one decimal digit))
     */
    public static void setTemp(ItemStack stack, int temp){
        if(stack == null ||stack.isEmpty()) return;

        CompoundTag tag = stack.getTag();
        setTemp(tag, stack, temp);
    }

    /**
     * This method sets the temperature of a ItemStack using the tag
     * @param tag the tag of the stack whose temperature you want to set
     * @param stack the ItemStack the tag belongs to (might cause unexpected behaviour if the tag does not belong to the stack)
     * @param temp the temperature you want the stack to have formatted as an integer (due to floating point errors you have to take the number you want and *10 it (e.g 25.5 -> 255) (it only accepts one decimal digit))
     */
    public static void setTemp(CompoundTag tag, ItemStack stack, int temp){
        if(tag == null) return;
        if(stack == null ||stack.isEmpty()) return;

        tag.putInt(TEMP_TAG, temp);
        stack.setTag(tag);
    }

    /**
     * This method retrieves the temperature of a ItemStack
     * @param stack the stack whose temperature you want to get
     * @return the temperature of the given itemStack or {@link Integer#MIN_VALUE} if the stack doesn't support temperature
     */
    public static int getTemp(ItemStack stack){
        CompoundTag tag = stack.getTag();
        return getTemp(tag);
    }

    /**
     * This method retrieves the temperature of a Component tag
     * @param tag the tag of the stack whose temperature you want to get
     * @return the temperature of the given itemStack or {@link Integer#MIN_VALUE} if the tag doesn't support temperature
     */
    public static int getTemp(CompoundTag tag){
        if(tag == null) return Integer.MIN_VALUE;
        if(!supportsTemp(tag)) return Integer.MIN_VALUE;

        return tag.getInt(TEMP_TAG);
    }

    /**
     * This method retrieves the temperature on a ItemStack no matter if it is compatible or not <br>
     * WARNING: only use this on items you want to make compatible (creates tags that might not be reversible)
     * @param stack the stack whose temperature you want to get
     * @return the temperature of the given itemStack or {@link HeatUtils#baseTemp()} if the stack was just made compatible
     */
    public static int getOrCreateTemp(ItemStack stack){
        CompoundTag tag = stack.getTag();
        if(!supportsTemp(tag)) addTempIfMissing(tag ,stack);

        return tag.getInt(TEMP_TAG);
    }

    //TODO: MAKE it work with negative temperatures >.-
    /**
     * This method allows you to heat your items <br>
     * DOESN'T WORK WITH NEGATIVE VALUES
     * @param stack the stack you want to heat up
     * @param amount the amount you want the item to heat up by
     * @param limit the limit at which is should stop
     */
    public static void heat(ItemStack stack, int amount, int limit){
        CompoundTag tag = stack.getTag();
        if(!supportsTemp(tag)) return;

        int temp = tag.getInt(TEMP_TAG);
        if(temp >= limit) return;

        tag.putInt(TEMP_TAG, temp+amount > limit ? limit : temp+amount);
        stack.setTag(tag);
    }

    /**
     * THis method allows you to heat up a item slowly <br>
     * WARNING: This method has to be called as a part of a ticking method to work properly
     * @param stack the item stack you want to heat up
     * @param level the level the stack exists on
     * @param amount the amount you want to heat it up by
     * @param limit the maximum heat it can have (from this method)
     * @param interval the amount of times you have to call this method for it to heat up once
     * @return {@code true} if the temperature has changed on this call
     */
    public static boolean heatInIntervals(ItemStack stack, Level level, int amount, int limit, int interval){
        if(stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        if(!supportsTemp(tag)) return false;

        int temp = tag.getInt(TEMP_TAG);
        if(temp >= limit) return false;

        long lastTempChange = tag.getLong("LastTempChange");
        if(level.getGameTime()-lastTempChange < interval ) return false;

        tag.putLong("LastTempChange",level.getGameTime());

        tag.putInt(TEMP_TAG, temp+amount > limit ? limit : temp+amount);
        stack.setTag(tag);

        return true;
    }

    /**
     * This method gives you a displayable temperature
     * @param tag the CompoundTag whose temperature you want to display
     * @return a blank Chat Component telling you the temperature (format: [temp]°C)
     * 
     * @see com.cellular.cellular.helpers.HeatUtils#getTemp(ItemStack) getTemperature(ItemStack)
     * @see com.cellular.cellular.helpers.HeatUtils#getTemp(CompoundTag) getTemp(CompoundTag)
     */
    public static MutableComponent getTempComponent(CompoundTag tag){
        if(tag == null) return UNSUPPORTED_MESSAGE.copy();
        if(!supportsTemp(tag)) return UNSUPPORTED_MESSAGE.copy();
        int temp = getTemp(tag);
        return Component.literal((temp/10f)+"°C");
    }
    
    /**
     * This method gives you a displayable temperature
     * @param stack the ItemStack whose temperature you want to display
     * @return a blank Chat Component telling you the temperature (format: [temp]°C)
     * 
     * @see com.cellular.cellular.helpers.HeatUtils#getTempComponent(CompoundTag) getTempComponent(CompoundTag)
     */
    public static MutableComponent getTempComponent(ItemStack stack){
        CompoundTag tag = stack.getTag();
        return getTempComponent(tag);
    }

    /**
     * This method gives you a formatted displayable temperature
     * @param tag the CompoundTag whose temperature you want to display
     * @return a Chat Component with {@link net.minecraft.ChatFormatting ChatFormatting} AQUA and BOLD telling you the temperature (format: [temp]°C)
     * 
     * @see com.cellular.cellular.helpers.HeatUtils#getTempComponent(ItemStack) getTempComponent(ItemStack)
     * @see com.cellular.cellular.helpers.HeatUtils#getTempComponent(CompoundTag) getTempComponent(CompoundTag)
     * @see net.minecraft.network.chat.MutableComponent#withStyle(net.minecraft.ChatFormatting) MutableComponent.withStyle(ChatFormatting)
     */
    public static MutableComponent getPrettyTempComponent(CompoundTag tag){
        return getTempComponent(tag).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD);
    }
    
    /**
     * This method gives you a formatted displayable temperature
     * @param stack the ItemStack whose temperature you want to display
     * @return a Chat Component with {@link net.minecraft.ChatFormatting ChatFormatting} AQUA and BOLD telling you the temperature (format: [temp]°C)
     * 
     * @see com.cellular.cellular.helpers.HeatUtils#getPrettyTempComponent(CompoundTag) getPrettyTempComponent(CompoundTag)
     */
    public static MutableComponent getPrettyTempComponent(ItemStack stack){
        CompoundTag tag = stack.getTag();
        return getPrettyTempComponent(tag);
    }

    /**
     * This method can turn a temperature like 0.5 into a valid temperature for this system <br>
     * Note: i advise you to just do the conversion yourself. This is only for lazy devs
     * @param temp the temperature you want to be converted
     * @return the temperature cut to 1 decimal digit and then multiplied by ten
     */
    public static int toValidTemp(double temp){
        return (int)(temp*10);
    }
}