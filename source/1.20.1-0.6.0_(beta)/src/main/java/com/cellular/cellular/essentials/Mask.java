package com.cellular.cellular.essentials;

import java.util.function.Consumer;

import org.jetbrains.annotations.NotNull;

import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseProtection;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.spreadTypes.SymptomSpreadTypes;
import com.cellular.cellular.helpers.CellularArmorModel;
import com.cellular.cellular.helpers.GenericArmorMaterial;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class Mask extends ArmorItem implements DiseaseProtection{

    public static final int usageIntervals = 1200;

    public Mask(Properties args){
        super(new GenericArmorMaterial("sanitary"),ArmorItem.Type.HELMET,args);
    }

    @Override
    public double protectionFactor(ItemStack stack, Level level, Symptom symptom, int severity, DiseaseContext ctx) {
        int durability = stack.getMaxDamage()-stack.getDamageValue();
        if(!symptom.getSpreadType().equals(SymptomSpreadTypes.AIR_BORN.get())) return 0;
        if((durability) < 2) return 0;
        return 10+durability*0.25; //100% health -> 35 protection (base(10)+durability(100-1)*0.25)
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slotIndex, boolean isSelected) {
        if(level.isClientSide) return;
        if(!(owner instanceof Player player)) return;
        if(player.isCreative() || player.isSpectator()) return;
        if(slotIndex == 39){ //39 == head slot
            CompoundTag tag = stack.getOrCreateTag();
            if(!tag.contains("NextUse",Tag.TAG_LONG)){
                tag.putLong("NextUse", level.getGameTime()+calculateNextUseTick(stack));
                stack.setTag(tag);
            }else if((stack.getMaxDamage()-stack.getDamageValue())>1){
                long nextUse = tag.getLong("NextUse");
                if(nextUse < level.getGameTime()){
                    stack.hurtAndBreak(1, player, p->p.broadcastBreakEvent(EquipmentSlot.HEAD));
                    tag.putLong("NextUse", level.getGameTime()+calculateNextUseTick(stack));
                    stack.setTag(tag);
                }
            }
        }
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        inventoryTick(stack, level, player, 39, false);
    }

    /*@Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        super.onArmorTick(stack, level, player);
    }*/

    private int calculateNextUseTick(ItemStack stack){
        int unbreakingLvl = stack.getEnchantmentLevel(Enchantments.UNBREAKING);
        return unbreakingLvl > 0 ? usageIntervals*(unbreakingLvl+1) : usageIntervals;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CellularArmorModel armorRig = null;

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if(armorRig == null){
                    armorRig = new CellularArmorModel(
                        Minecraft.getInstance().getEntityModels().bakeLayer(CellularArmorModel.LAYER)
                    );
                }

                return armorRig;
            }
        });
    }
}