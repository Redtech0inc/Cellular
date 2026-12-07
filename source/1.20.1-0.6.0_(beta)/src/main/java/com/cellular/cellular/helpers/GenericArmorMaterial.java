package com.cellular.cellular.helpers;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public class GenericArmorMaterial implements ArmorMaterial{
        private final int knockbackResistance;
        private final int defense;
        private final int enchnatmentValue;
        private final String typeName;
        private final int toughness;
        private final Ingredient repairItem;

        public GenericArmorMaterial(int knockbackResistance, int defense, int enchnatmentValue, String typeName, int toughness, Ingredient repairItem){
            this.knockbackResistance = knockbackResistance;
            this.defense = defense;
            this.enchnatmentValue = enchnatmentValue;
            this.typeName = typeName;
            this.toughness = toughness;
            this.repairItem = repairItem;
        }

        public GenericArmorMaterial(int knockbackResistance, int defense, int enchnatmentValue, String typeName, int toughness){
            this(knockbackResistance, defense, enchnatmentValue, typeName, toughness, Ingredient.EMPTY);
        }

        public GenericArmorMaterial(int enchnatmentValue ,String typeName){
            this(0, 0, enchnatmentValue, typeName, 0);
        }

        public GenericArmorMaterial(String typeName){
            this(3, typeName);
        }

        @Override
        public int getDurabilityForType(Type type) {
            return 1;
        }
        @Override
        public float getKnockbackResistance() {
            return knockbackResistance;
        }
        @Override
        public int getDefenseForType(Type type) {
            return defense;
        }
        @Override
        public int getEnchantmentValue() {
            return enchnatmentValue;
        }
        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_GENERIC;
        }
        @Override
        public String getName() {
            return typeName;
        }
        @Override
        public float getToughness() {
            return toughness;
        }
        @Override
        public Ingredient getRepairIngredient() {
            return repairItem;
        }
    }