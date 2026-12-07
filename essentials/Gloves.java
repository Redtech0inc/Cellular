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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class Gloves extends ArmorItem implements DiseaseProtection {

    public Gloves(Properties args){
        super(new GenericArmorMaterial("sanitary"),ArmorItem.Type.CHESTPLATE,args);
    }
    
    @Override
    public double protectionFactor(ItemStack stack, Level level, Symptom symptom, int severity, DiseaseContext ctx) {
        if(!symptom.getSpreadType().equals(SymptomSpreadTypes.TOUCH_BORN.get())) return 0;
        if((stack.getMaxDamage() - stack.getDamageValue()) < 2) return 0;
        return 10+(stack.getMaxDamage()-stack.getDamageValue())*0.25; //100% health -> 35 protection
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